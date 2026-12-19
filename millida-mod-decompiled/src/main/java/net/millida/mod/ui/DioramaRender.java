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
import java.util.OptionalDouble;
import java.util.OptionalInt;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.map.diorama.DioramaStage;
import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.platform.ModLogger;
import net.millida.mod.ui.DioramaTexture;
import net.millida.mod.ui.SceneJob;
import net.millida.mod.ui.SceneMesher;
import net.minecraft.class_1044;
import net.minecraft.class_1059;
import net.minecraft.class_10789;
import net.minecraft.class_276;
import net.minecraft.class_290;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_6367;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.system.MemoryStack;

final class DioramaRender
implements DioramaStage {
    private static final String NAMESPACE = "millida";
    private static final class_2960 TEXTURE = class_2960.method_60655((String)"millida", (String)"hud/diorama");
    private static final int SCENE_INFO_BYTES = 224;
    private static final float DISTANCE = 256.0f;
    private static final float NEAR = 1.0f;
    private static final float FAR = 640.0f;
    private static final float SOLID_CUTOUT = 0.5f;
    private static final float CLEAR_CUTOUT = 0.01f;
    private final DioramaTexture texture = new DioramaTexture();
    private RenderPipeline solidPipeline;
    private RenderPipeline clearPipeline;
    private boolean checked;
    private boolean broken;
    private boolean registered;
    private SceneJob job;
    private BlockScene builtFor;
    private Object builtKey;
    private GpuBuffer solid;
    private GpuBuffer clear;
    private int solidIndices;
    private int clearIndices;
    private class_6367 target;
    private GpuBuffer sceneInfo;

    DioramaRender() {
    }

    @Override
    public int prepare(BlockScene wanted) {
        if (this.broken || !RenderSystem.isOnRenderThread()) {
            return 2;
        }
        if (!this.checked) {
            this.checked = true;
            if (!this.pipelines()) {
                return this.fail("Minimap diorama shaders did not compile", null);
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
            return this.fail("Minimap diorama could not be meshed", finished.error());
        }
        SceneMesher.Meshes meshes = finished.meshes();
        if (meshes == null) {
            return 1;
        }
        try (SceneMesher.Meshes owned = meshes;){
            if (finished.scene != wanted || finished.key != key) {
                int n = 1;
                return n;
            }
            this.upload(owned);
        }
        this.builtFor = wanted;
        this.builtKey = key;
        return 0;
    }

    @Override
    public Object render(DioramaStage.View view) {
        if (this.broken || this.solid == null || this.solidIndices <= 0 || this.builtFor == null) {
            return null;
        }
        boolean resized = this.target(view.pixels);
        if (view.redraw || resized) {
            this.draw(this.builtFor, view);
        }
        this.texture.show((class_276)this.target, RenderSystem.getSamplerCache().method_75294(FilterMode.LINEAR));
        if (!this.registered) {
            class_310.method_1551().method_1531().method_4616(TEXTURE, (class_1044)this.texture);
            this.registered = true;
        }
        return TEXTURE;
    }

    @Override
    public void release() {
        DioramaRender.releaseBuffer(this.solid);
        DioramaRender.releaseBuffer(this.clear);
        this.solid = null;
        this.clear = null;
        this.solidIndices = 0;
        this.clearIndices = 0;
        this.builtFor = null;
        this.builtKey = null;
        if (this.target != null) {
            this.target.method_1238();
            this.target = null;
        }
        this.texture.close();
    }

    private int fail(String reason, Throwable cause) {
        this.broken = true;
        this.release();
        ModLogger log = HudHooks.logger();
        if (log != null) {
            log.warn(reason + (String)(cause == null ? "" : ": " + String.valueOf(cause)) + ", the flat minimap is back");
        }
        return 2;
    }

    private boolean pipelines() {
        this.solidPipeline = DioramaRender.blocks("solid", false);
        this.clearPipeline = DioramaRender.blocks("translucent", true);
        GpuDevice device = RenderSystem.getDevice();
        return device.precompilePipeline(this.solidPipeline).isValid() && device.precompilePipeline(this.clearPipeline).isValid();
    }

    private static RenderPipeline blocks(String name, boolean translucent) {
        RenderPipeline.Builder builder = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(class_2960.method_60655((String)NAMESPACE, (String)("pipeline/diorama_" + name))).withVertexShader(class_2960.method_60655((String)NAMESPACE, (String)"core/scene/blocks")).withFragmentShader(class_2960.method_60655((String)NAMESPACE, (String)"core/scene/blocks")).withSampler("Sampler0").withUniform("SceneInfo", class_10789.field_60031).withShaderDefine("ALPHA_CUTOUT", translucent ? 0.01f : 0.5f).withVertexFormat(class_290.field_1590, VertexFormat.class_5596.field_27382).withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST).withCull(false).withDepthWrite(!translucent);
        builder = translucent ? builder.withBlend(BlendFunction.TRANSLUCENT) : builder.withoutBlend();
        return builder.build();
    }

    private void upload(SceneMesher.Meshes meshes) {
        DioramaRender.releaseBuffer(this.solid);
        DioramaRender.releaseBuffer(this.clear);
        this.solid = null;
        this.clear = null;
        this.solidIndices = 0;
        this.clearIndices = 0;
        GpuDevice device = RenderSystem.getDevice();
        if (meshes.solid != null) {
            this.solid = device.createBuffer(() -> "FabiClient minimap diorama solid", 32, meshes.solid.method_60818());
            this.solidIndices = meshes.solid.method_60822().comp_751();
        }
        if (meshes.clear != null) {
            this.clear = device.createBuffer(() -> "FabiClient minimap diorama translucent", 32, meshes.clear.method_60818());
            this.clearIndices = meshes.clear.method_60822().comp_751();
        }
    }

    private boolean target(int pixels) {
        if (this.sceneInfo == null) {
            this.sceneInfo = RenderSystem.getDevice().createBuffer(() -> "FabiClient minimap diorama info", 136, 224L);
        }
        if (this.target != null && this.target.field_1482 == pixels && this.target.field_1481 == pixels) {
            return false;
        }
        if (this.target != null) {
            this.target.method_1238();
        }
        this.target = new class_6367("FabiClient minimap diorama", pixels, pixels, true);
        return true;
    }

    private void draw(BlockScene built, DioramaStage.View view) {
        float eyeX = view.targetX - view.forwardX * 256.0f;
        float eyeY = view.targetY - view.forwardY * 256.0f;
        float eyeZ = view.targetZ - view.forwardZ * 256.0f;
        Matrix4f viewProjection = new Matrix4f().ortho(-view.half, view.half, view.half, -view.half, 1.0f, 640.0f).lookAt(eyeX, eyeY, eyeZ, view.targetX, view.targetY, view.targetZ, 0.0f, 1.0f, 0.0f);
        float rightX = -view.forwardZ;
        float rightZ = view.forwardX;
        float length = (float)Math.sqrt(rightX * rightX + rightZ * rightZ);
        float upX = -view.forwardY * (rightZ /= Math.max(1.0E-6f, length));
        float upY = rightZ * view.forwardX - (rightX /= Math.max(1.0E-6f, length)) * view.forwardZ;
        float upZ = rightX * view.forwardY;
        int fog = built.fogColor;
        int horizon = built.skyHorizon;
        try (MemoryStack stack = MemoryStack.stackPush();){
            Std140Builder info = Std140Builder.onStack((MemoryStack)stack, (int)224).putMat4f((Matrix4fc)viewProjection).putVec4(eyeX, eyeY, eyeZ, view.seconds).putVec4(DioramaRender.red(fog), DioramaRender.green(fog), DioramaRender.blue(fog), 1.0f).putVec4(built.fogStart, built.fogEnd, built.flicker, 0.0f).putVec4(DioramaRender.red(built.skyTop), DioramaRender.green(built.skyTop), DioramaRender.blue(built.skyTop), 0.0f).putVec4(DioramaRender.red(horizon), DioramaRender.green(horizon), DioramaRender.blue(horizon), 0.0f).putVec4(built.sun[0], built.sun[1], built.sun[2], built.sunStrength).putVec4(view.forwardX, view.forwardY, view.forwardZ, 1.0f).putVec4(rightX, 0.0f, rightZ, 1.0f).putVec4(upX, upY, upZ, 0.0f).putVec4(0.0f, 0.0f, 0.0f, 0.0f);
            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.writeToBuffer(this.sceneInfo.slice(), info.get());
            encoder.clearColorAndDepthTextures(this.target.method_30277(), 0, this.target.method_30278(), 1.0);
            RenderSystem.class_5590 sequence = RenderSystem.getSequentialBuffer((VertexFormat.class_5596)VertexFormat.class_5596.field_27382);
            GpuBuffer indices = sequence.method_68274(Math.max(this.solidIndices, this.clearIndices));
            class_1044 atlas = class_310.method_1551().method_1531().method_4619(class_1059.field_5275);
            try (RenderPass pass = encoder.createRenderPass(() -> "FabiClient minimap diorama", this.target.method_71639(), OptionalInt.empty(), this.target.method_71640(), OptionalDouble.empty());){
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
    }

    private static void releaseBuffer(GpuBuffer buffer) {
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

