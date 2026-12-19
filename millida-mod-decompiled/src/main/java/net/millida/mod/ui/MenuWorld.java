/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.Std140Builder
 *  com.mojang.blaze3d.pipeline.BlendFunction
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.GpuDevice
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.systems.RenderSystem$class_5590
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.class_1044
 *  net.minecraft.class_1059
 *  net.minecraft.class_10789
 *  net.minecraft.class_12137
 *  net.minecraft.class_276
 *  net.minecraft.class_290
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_6367
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.lwjgl.system.MemoryStack
 */
package net.millida.mod.ui;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.nio.ByteBuffer;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.BlockStage;
import net.millida.core.platform.ModLogger;
import net.millida.mod.ui.SceneJob;
import net.millida.mod.ui.SceneMesher;
import net.minecraft.class_1044;
import net.minecraft.class_1059;
import net.minecraft.class_10789;
import net.minecraft.class_12137;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_6367;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryStack;

public final class MenuWorld
implements BlockStage {
    private static final MenuWorld INSTANCE = new MenuWorld();
    private static final String NAMESPACE = "millida";
    private static final int SCENE_INFO_BYTES = 224;
    private static final int POST_INFO_BYTES = 48;
    private static final int MIN_SIZE = 64;
    private static final int BLOOM_DIVISOR = 4;
    private static final float NEAR = 0.05f;
    private static final float SOLID_CUTOUT = 0.5f;
    private static final float CLEAR_CUTOUT = 0.01f;
    private RenderPipeline solidPipeline;
    private RenderPipeline clearPipeline;
    private RenderPipeline brightPipeline;
    private RenderPipeline blurPipeline;
    private RenderPipeline finalPipeline;
    private RenderPipeline skyPipeline;
    private boolean checked;
    private boolean broken;
    private SceneJob job;
    private BlockScene builtFor;
    private Object builtKey;
    private GpuBuffer solid;
    private GpuBuffer clear;
    private int solidIndices;
    private int clearIndices;
    private class_6367 scene;
    private class_6367 bloomA;
    private class_6367 bloomB;
    private GpuBuffer sceneInfo;
    private GpuBuffer brightInfo;
    private GpuBuffer blurWide;
    private GpuBuffer blurTall;
    private GpuBuffer finalInfo;

    private MenuWorld() {
    }

    public static BlockStage stage() {
        return INSTANCE;
    }

    @Override
    public int prepare(BlockScene wanted) {
        if (this.broken || !RenderSystem.isOnRenderThread()) {
            return 2;
        }
        if (!this.checked) {
            this.checked = true;
            if (!this.pipelines()) {
                return this.fail("Menu block scene shaders did not compile", null);
            }
        }
        Object key = SceneJob.modelKey();
        if (this.builtFor == wanted && this.builtKey == key && this.solid != null) {
            return 0;
        }
        if (this.job == null) {
            this.job = SceneJob.start(wanted, key);
            return 1;
        }
        if (!this.job.done()) {
            return 1;
        }
        SceneJob finished = this.job;
        this.job = null;
        if (finished.error() != null) {
            return this.fail("Menu block scene could not be meshed", finished.error());
        }
        try (SceneMesher.Meshes meshes = finished.meshes();){
            if (finished.scene != wanted || finished.key != key) {
                int n = 1;
                return n;
            }
            if (meshes.solid == null) {
                int n = this.fail("Menu block scene came out empty", null);
                return n;
            }
            this.upload(meshes);
        }
        this.builtFor = wanted;
        this.builtKey = key;
        return 0;
    }

    @Override
    public boolean render(BlockScene built, BlockStage.BlockView view) {
        if (this.broken || this.solid == null || this.builtFor != built) {
            return false;
        }
        class_310 client = class_310.method_1551();
        class_276 main = client.method_1522();
        if (main == null || main.method_71639() == null) {
            return false;
        }
        int width = Math.max(64, Math.round((float)main.field_1482 * view.scale));
        int height = Math.max(64, Math.round((float)main.field_1481 * view.scale));
        boolean resized = this.targets(width, height);
        GpuDevice device = RenderSystem.getDevice();
        CommandEncoder encoder = device.createCommandEncoder();
        if (view.fresh || resized) {
            this.drawScene(client, encoder, built, view);
            this.drawBloom(encoder, built);
        }
        this.drawFinal(encoder, main, built, view);
        return true;
    }

    private int fail(String reason, Throwable cause) {
        this.broken = true;
        ModLogger log = HudHooks.logger();
        if (log != null) {
            log.warn(reason + (String)(cause == null ? "" : ": " + String.valueOf(cause)) + ", the drawn lobby is back");
        }
        return 2;
    }

    private boolean pipelines() {
        this.solidPipeline = MenuWorld.blocks("solid", false);
        this.clearPipeline = MenuWorld.blocks("translucent", true);
        this.brightPipeline = MenuWorld.post("bright", "PostInfo", "InSampler");
        this.blurPipeline = MenuWorld.post("blur", "PostInfo", "InSampler");
        this.finalPipeline = MenuWorld.post("final", "PostInfo", "SceneSampler", "BloomSampler");
        this.skyPipeline = MenuWorld.post("sky", "SceneInfo", new String[0]);
        GpuDevice device = RenderSystem.getDevice();
        for (RenderPipeline pipeline : new RenderPipeline[]{this.solidPipeline, this.clearPipeline, this.brightPipeline, this.blurPipeline, this.finalPipeline, this.skyPipeline}) {
            if (device.precompilePipeline(pipeline).isValid()) continue;
            return false;
        }
        return true;
    }

    private static RenderPipeline blocks(String name, boolean translucent) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)NAMESPACE, (String)("pipeline/menu_scene_" + name))).withVertexShader(class_2960.method_60655((String)NAMESPACE, (String)"core/scene/blocks")).withFragmentShader(class_2960.method_60655((String)NAMESPACE, (String)"core/scene/blocks")).withSampler("Sampler0").withUniform("SceneInfo", class_10789.field_60031).withShaderDefine("ALPHA_CUTOUT", translucent ? 0.01f : 0.5f).withVertexFormat(class_290.field_1590, VertexFormat.class_5596.field_27382).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withCull(true).withDepthWrite(true);
        builder = translucent ? builder.withBlend(BlendFunction.TRANSLUCENT) : builder.withoutBlend();
        return builder.build();
    }

    private static RenderPipeline post(String name, String uniform, String ... samplers) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)NAMESPACE, (String)("pipeline/menu_scene_" + name))).withVertexShader(class_2960.method_60655((String)NAMESPACE, (String)"core/scene/quad")).withFragmentShader(class_2960.method_60655((String)NAMESPACE, (String)("core/scene/" + name))).withUniform(uniform, class_10789.field_60031);
        for (String sampler : samplers) {
            builder = builder.withSampler(sampler);
        }
        return builder.withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).withoutBlend().withColorWrite(true, true).withVertexFormat(class_290.field_60033, VertexFormat.class_5596.field_27379).build();
    }

    private void upload(SceneMesher.Meshes meshes) {
        MenuWorld.release(this.solid);
        MenuWorld.release(this.clear);
        this.solid = null;
        this.clear = null;
        GpuDevice device = RenderSystem.getDevice();
        this.solid = device.createBuffer(() -> "FabiClient menu scene solid", 32, meshes.solid.method_60818());
        this.solidIndices = meshes.solid.method_60822().comp_751();
        if (meshes.clear != null) {
            this.clear = device.createBuffer(() -> "FabiClient menu scene translucent", 32, meshes.clear.method_60818());
            this.clearIndices = meshes.clear.method_60822().comp_751();
        } else {
            this.clearIndices = 0;
        }
    }

    private boolean targets(int width, int height) {
        if (this.sceneInfo == null) {
            GpuDevice device = RenderSystem.getDevice();
            int usage = 136;
            this.sceneInfo = device.createBuffer(() -> "FabiClient menu scene info", usage, 224L);
            this.brightInfo = device.createBuffer(() -> "FabiClient menu scene bright", usage, 48L);
            this.blurWide = device.createBuffer(() -> "FabiClient menu scene blur wide", usage, 48L);
            this.blurTall = device.createBuffer(() -> "FabiClient menu scene blur tall", usage, 48L);
            this.finalInfo = device.createBuffer(() -> "FabiClient menu scene final", usage, 48L);
        }
        if (this.scene != null && this.scene.field_1482 == width && this.scene.field_1481 == height) {
            return false;
        }
        this.destroy();
        int bloomWidth = Math.max(8, width / 4);
        int bloomHeight = Math.max(8, height / 4);
        this.scene = new class_6367("FabiClient menu scene", width, height, true);
        this.bloomA = new class_6367("FabiClient menu scene glow", bloomWidth, bloomHeight, false);
        this.bloomB = new class_6367("FabiClient menu scene glow blur", bloomWidth, bloomHeight, false);
        return true;
    }

    private void drawScene(class_310 client, CommandEncoder encoder, BlockScene built, BlockStage.BlockView view) {
        float aspect = (float)this.scene.field_1482 / (float)this.scene.field_1481;
        float cosPitch = (float)Math.cos(view.pitch);
        float forwardX = (float)Math.sin(view.yaw) * cosPitch;
        float forwardY = (float)Math.sin(view.pitch);
        float forwardZ = (float)Math.cos(view.yaw) * cosPitch;
        Matrix4f viewProjection = new Matrix4f().perspective((float)Math.toRadians(view.fov), aspect, 0.05f, built.far).lookAt(view.x, view.y, view.z, view.x + forwardX, view.y + forwardY, view.z + forwardZ, 0.0f, 1.0f, 0.0f);
        int fog = built.fogColor;
        float[] sky = built.shaderInfo(view, aspect);
        try (MemoryStack stack = MemoryStack.stackPush();){
            Std140Builder info = Std140Builder.onStack((MemoryStack)stack, (int)224).putMat4f((Matrix4fc)viewProjection).putVec4(view.x, view.y, view.z, view.seconds).putVec4(MenuWorld.red(fog), MenuWorld.green(fog), MenuWorld.blue(fog), 1.0f).putVec4(built.fogStart, built.fogEnd, built.flicker, 0.0f);
            for (int i = 0; i < 28; i += 4) {
                info.putVec4(sky[i], sky[i + 1], sky[i + 2], sky[i + 3]);
            }
            encoder.writeToBuffer(this.sceneInfo.slice(), info.get());
        }
        encoder.clearColorAndDepthTextures(this.scene.method_30277(), 0xFF000000 | fog, this.scene.method_30278(), 1.0);
        try (RenderPass pass = encoder.createRenderPass(() -> "FabiClient menu scene sky", this.scene.method_71639(), OptionalInt.empty());){
            pass.setPipeline(this.skyPipeline);
            pass.setUniform("SceneInfo", this.sceneInfo);
            pass.draw(0, 3);
        }
        RenderSystem.class_5590 sequence = RenderSystem.getSequentialBuffer((VertexFormat.class_5596)VertexFormat.class_5596.field_27382);
        GpuBuffer indices = sequence.method_68274(Math.max(this.solidIndices, this.clearIndices));
        class_1044 atlas = client.method_1531().method_4619(class_1059.field_5275);
        try (RenderPass pass = encoder.createRenderPass(() -> "FabiClient menu scene", this.scene.method_71639(), OptionalInt.empty(), this.scene.method_71640(), OptionalDouble.empty());){
            pass.setPipeline(this.solidPipeline);
            pass.setUniform("SceneInfo", this.sceneInfo);
            pass.bindTexture("Sampler0", atlas.method_71659(), atlas.method_75484());
            pass.setVertexBuffer(0, this.solid);
            pass.setIndexBuffer(indices, sequence.method_31924());
            pass.drawIndexed(0, 0, this.solidIndices, 1);
            if (this.clear != null && this.clearIndices > 0) {
                pass.setPipeline(this.clearPipeline);
                pass.setUniform("SceneInfo", this.sceneInfo);
                pass.bindTexture("Sampler0", atlas.method_71659(), atlas.method_75484());
                pass.setVertexBuffer(0, this.clear);
                pass.setIndexBuffer(indices, sequence.method_31924());
                pass.drawIndexed(0, 0, this.clearIndices, 1);
            }
        }
    }

    private void drawBloom(CommandEncoder encoder, BlockScene built) {
        MenuWorld.post(encoder, this.brightInfo, 1.0f / (float)this.scene.field_1482, 1.0f / (float)this.scene.field_1481, 0.0f, 0.0f, built.bloomThreshold, 0.0f, 0.0f, 0.0f, 0);
        MenuWorld.post(encoder, this.blurWide, 0.0f, 0.0f, 1.0f / (float)this.bloomA.field_1482, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0);
        MenuWorld.post(encoder, this.blurTall, 0.0f, 0.0f, 0.0f, 1.0f / (float)this.bloomB.field_1481, 0.0f, 0.0f, 0.0f, 0.0f, 0);
        class_12137 linear = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
        MenuWorld.pass(encoder, "FabiClient menu scene bright", (class_276)this.bloomA, this.brightPipeline, this.brightInfo, new String[]{"InSampler"}, new class_276[]{this.scene}, linear);
        MenuWorld.pass(encoder, "FabiClient menu scene blur wide", (class_276)this.bloomB, this.blurPipeline, this.blurWide, new String[]{"InSampler"}, new class_276[]{this.bloomA}, linear);
        MenuWorld.pass(encoder, "FabiClient menu scene blur tall", (class_276)this.bloomA, this.blurPipeline, this.blurTall, new String[]{"InSampler"}, new class_276[]{this.bloomB}, linear);
    }

    private void drawFinal(CommandEncoder encoder, class_276 main, BlockScene built, BlockStage.BlockView view) {
        MenuWorld.post(encoder, this.finalInfo, 1.0f / (float)this.scene.field_1482, 1.0f / (float)this.scene.field_1481, built.underwater, view.seconds, built.bloomStrength, built.vignette, view.fade, (float)this.scene.field_1482 / (float)main.field_1482, -15396822);
        class_12137 linear = RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR);
        try (RenderPass pass = encoder.createRenderPass(() -> "FabiClient menu scene final", main.method_71639(), OptionalInt.empty());){
            pass.setPipeline(this.finalPipeline);
            pass.setUniform("PostInfo", this.finalInfo);
            pass.bindTexture("SceneSampler", this.scene.method_71639(), linear);
            pass.bindTexture("BloomSampler", this.bloomA.method_71639(), linear);
            pass.draw(0, 3);
        }
    }

    private static void pass(CommandEncoder encoder, String label, class_276 into, RenderPipeline pipeline, GpuBuffer info, String[] names, class_276[] inputs, class_12137 sampler) {
        try (RenderPass pass = encoder.createRenderPass(() -> label, into.method_71639(), OptionalInt.empty());){
            pass.setPipeline(pipeline);
            pass.setUniform("PostInfo", info);
            for (int i = 0; i < names.length; ++i) {
                pass.bindTexture(names[i], inputs[i].method_71639(), sampler);
            }
            pass.draw(0, 3);
        }
    }

    private static void post(CommandEncoder encoder, GpuBuffer into, float texelX, float texelY, float stepX, float stepY, float a, float b, float c, float d, int tint) {
        try (MemoryStack stack = MemoryStack.stackPush();){
            ByteBuffer data = Std140Builder.onStack((MemoryStack)stack, (int)48).putVec4(texelX, texelY, stepX, stepY).putVec4(a, b, c, d).putVec4(MenuWorld.red(tint), MenuWorld.green(tint), MenuWorld.blue(tint), 1.0f).get();
            encoder.writeToBuffer(into.slice(), data);
        }
    }

    private void destroy() {
        for (class_6367 target : new class_6367[]{this.scene, this.bloomA, this.bloomB}) {
            if (target == null) continue;
            target.method_1238();
        }
        this.scene = null;
        this.bloomA = null;
        this.bloomB = null;
    }

    private static void release(GpuBuffer buffer) {
        if (buffer != null && !buffer.isClosed()) {
            buffer.close();
        }
    }

    private static float red(int rgb) {
        return (float)(rgb >> 16 & 0xFF) / 255.0f;
    }

    private static float green(int rgb) {
        return (float)(rgb >> 8 & 0xFF) / 255.0f;
    }

    private static float blue(int rgb) {
        return (float)(rgb & 0xFF) / 255.0f;
    }
}

