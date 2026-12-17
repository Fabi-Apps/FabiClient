/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.GpuBuffer$MappedView
 *  com.mojang.blaze3d.buffers.GpuFence
 *  com.mojang.blaze3d.buffers.Std140Builder
 *  com.mojang.blaze3d.opengl.GlStateManager
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTexture
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.textures.TextureFormat
 *  net.minecraft.class_1044
 *  net.minecraft.class_10868
 *  net.minecraft.class_12134
 *  net.minecraft.class_12136
 *  net.minecraft.class_12137
 *  net.minecraft.class_276
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_6367
 *  org.joml.Matrix4fc
 *  org.lwjgl.opengl.GL33
 */
package net.millida.mod.fg;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuFence;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.nio.ByteBuffer;
import java.util.OptionalInt;
import java.util.function.Supplier;
import net.millida.mod.fg.ApiCompat;
import net.millida.mod.fg.Encoder;
import net.millida.mod.fg.Fence;
import net.millida.mod.fg.Filter;
import net.millida.mod.fg.MappedBuffer;
import net.millida.mod.fg.Pass;
import net.millida.mod.fg.Pipeline;
import net.millida.mod.fg.PipelineCompat;
import net.millida.mod.fg.Sampler;
import net.millida.mod.fg.Std140;
import net.millida.mod.fg.Tex;
import net.millida.mod.fg.TexFmt;
import net.millida.mod.fg.TexView;
import net.millida.mod.fg.Ubo;
import net.millida.mod.mixin.FgSamplerCacheAccessor;
import net.minecraft.class_1044;
import net.minecraft.class_10868;
import net.minecraft.class_12134;
import net.minecraft.class_12136;
import net.minecraft.class_12137;
import net.minecraft.class_276;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_6367;
import org.joml.Matrix4fc;
import org.lwjgl.opengl.GL33;

public final class GpuCompat {
    private static final int TEXTURE_USAGE = 12;
    private static final int COPY_TEXTURE_USAGE = 15;
    private static final int BUFFER_USAGE = 130;
    private static final int TEXTURE_LOD_BIAS = 34049;
    private static final int TEXTURE_MAX_ANISOTROPY = 34046;
    private static final class_2960 VIGNETTE_TEXTURE = class_2960.method_60656((String)"textures/misc/vignette.png");

    private GpuCompat() {
    }

    public static boolean hasTenBitTargets() {
        return false;
    }

    public static boolean deviceReady() {
        return RenderSystem.tryGetDevice() != null;
    }

    public static String rendererName() {
        return RenderSystem.getDevice().getRenderer();
    }

    public static boolean onRenderThread() {
        return RenderSystem.isOnRenderThread();
    }

    public static Tex createTexture(Supplier<String> name, TexFmt format, int width, int height) {
        return new TexHandle(RenderSystem.getDevice().createTexture(name, 12, GpuCompat.format(format), width, height, 1, 1));
    }

    public static Tex createCopyTexture(Supplier<String> name, TexFmt format, int width, int height) {
        return new TexHandle(RenderSystem.getDevice().createTexture(name, 15, GpuCompat.format(format), width, height, 1, 1));
    }

    public static void copyTexture(Encoder encoder, Tex source, Tex destination, int width, int height) {
        GpuCompat.unwrap(encoder).copyTextureToTexture(GpuCompat.unwrap(source), GpuCompat.unwrap(destination), 0, 0, 0, 0, 0, width, height);
    }

    public static TexView view(Tex texture) {
        return new ViewHandle(RenderSystem.getDevice().createTextureView(GpuCompat.unwrap(texture)), true);
    }

    private static TextureFormat format(TexFmt format) {
        return switch (format) {
            default -> throw new MatchException(null, null);
            case TexFmt.RGBA8, TexFmt.RGB10A2 -> TextureFormat.RGBA8;
            case TexFmt.RED8 -> TextureFormat.RED8;
            case TexFmt.DEPTH32 -> TextureFormat.DEPTH32;
        };
    }

    public static Sampler sampler(Filter filter) {
        FilterMode mode = filter == Filter.LINEAR ? FilterMode.LINEAR : FilterMode.NEAREST;
        return new SamplerHandle(RenderSystem.getSamplerCache().method_75294(mode));
    }

    public static Ubo createUbo(Supplier<String> name, int sizeBytes) {
        return new UboHandle(RenderSystem.getDevice().createBuffer(name, 130, (long)sizeBytes));
    }

    public static MappedBuffer map(Encoder encoder, Ubo buffer) {
        final GpuBuffer.MappedView view = GpuCompat.unwrap(encoder).mapBuffer(GpuCompat.unwrap(buffer), false, true);
        return new MappedBuffer(){

            @Override
            public ByteBuffer data() {
                return view.data();
            }

            @Override
            public void close() {
                view.close();
            }
        };
    }

    public static Std140 std140(ByteBuffer into) {
        return new Std140Handle(Std140Builder.intoBuffer((ByteBuffer)into));
    }

    public static Encoder encoder() {
        return new EncoderHandle(RenderSystem.getDevice().createCommandEncoder());
    }

    public static Pass pass(Encoder encoder, Supplier<String> label, TexView target) {
        return new PassHandle(GpuCompat.unwrap(encoder).createRenderPass(label, GpuCompat.unwrap(target), OptionalInt.empty()));
    }

    public static Pass passClearedToZero(Encoder encoder, Supplier<String> label, TexView target) {
        return new PassHandle(GpuCompat.unwrap(encoder).createRenderPass(label, GpuCompat.unwrap(target), OptionalInt.of(0)));
    }

    public static void draw(Pass pass, int vertexCount) {
        ((PassHandle)pass).real.draw(0, vertexCount);
    }

    public static class_276 createTarget(String name, int width, int height, boolean useDepth) {
        return new class_6367(name, width, height, useDepth);
    }

    public static TexView colorView(class_276 target) {
        GpuTextureView view = target.method_71639();
        return view == null ? null : new ViewHandle(view, false);
    }

    public static TexView depthView(class_276 target) {
        GpuTextureView view = target.method_71640();
        return view == null ? null : new ViewHandle(view, false);
    }

    public static TexView vignetteView() {
        try {
            class_1044 texture = class_310.method_1551().method_1531().method_4619(VIGNETTE_TEXTURE);
            GpuTextureView view = texture == null ? null : texture.method_71659();
            return view == null ? null : new ViewHandle(view, false);
        }
        catch (RuntimeException var2) {
            return null;
        }
    }

    public static Tex colorTexture(class_276 target) {
        GpuTexture color = target.method_30277();
        return color == null ? null : new TexHandle(color);
    }

    public static int glTextureId(class_276 target) {
        int n;
        GpuTexture gpuTexture = target.method_30277();
        if (gpuTexture instanceof class_10868) {
            class_10868 gl = (class_10868)gpuTexture;
            n = gl.method_68427();
        } else {
            n = 0;
        }
        return n;
    }

    public static int glTextureIdOf(Tex texture) {
        int n;
        TexHandle h;
        GpuTexture gpuTexture;
        if (texture instanceof TexHandle && (gpuTexture = (h = (TexHandle)texture).real()) instanceof class_10868) {
            class_10868 gl = (class_10868)gpuTexture;
            n = gl.method_68427();
        } else {
            n = 0;
        }
        return n;
    }

    public static Tex depthTexture(class_276 target) {
        GpuTexture depth = target.method_30278();
        return depth == null ? null : new TexHandle(depth);
    }

    public static void copyDepthTexture(Encoder encoder, Tex source, Tex destination, int width, int height) {
        GpuCompat.unwrap(encoder).copyTextureToTexture(GpuCompat.unwrap(source), GpuCompat.unwrap(destination), 0, 0, 0, 0, 0, width, height);
    }

    public static Object samplerSetToken() {
        return RenderSystem.getSamplerCache();
    }

    public static int applyLodBias(float bias, float anisotropy, boolean withAnisotropy) {
        class_12136 cache = RenderSystem.getSamplerCache();
        if (cache == null) {
            return 0;
        }
        class_12137[] samplers = ((FgSamplerCacheAccessor)cache).millida$fgSamplers();
        if (samplers == null) {
            return 0;
        }
        int applied = 0;
        for (class_12137 sampler : samplers) {
            if (!GpuCompat.applyLodBiasToSampler(sampler, bias, anisotropy, withAnisotropy)) continue;
            ++applied;
        }
        return applied;
    }

    public static boolean applyLodBiasToSampler(Object sampler, float bias, float anisotropy, boolean setAnisotropy) {
        if (sampler instanceof class_12134) {
            class_12134 glSampler = (class_12134)sampler;
            GL33.glSamplerParameterf((int)glSampler.method_75285(), (int)34049, (float)bias);
            if (setAnisotropy) {
                GL33.glSamplerParameterf((int)glSampler.method_75285(), (int)34046, (float)anisotropy);
            }
            return true;
        }
        return false;
    }

    public static void bindFramebuffer(int target, int framebuffer) {
        GlStateManager._glBindFramebuffer((int)target, (int)framebuffer);
    }

    public static void viewport(int x, int y, int width, int height) {
        GlStateManager._viewport((int)x, (int)y, (int)width, (int)height);
    }

    public static void scissorBox(int x, int y, int width, int height) {
        GlStateManager._scissorBox((int)x, (int)y, (int)width, (int)height);
    }

    public static void scissorTest(boolean enabled) {
        if (enabled) {
            GlStateManager._enableScissorTest();
        } else {
            GlStateManager._disableScissorTest();
        }
    }

    public static void depthMask(boolean enabled) {
        GlStateManager._depthMask((boolean)enabled);
    }

    public static void colorMask(boolean red, boolean green, boolean blue, boolean alpha) {
        ApiCompat.colorMask(red, green, blue, alpha);
    }

    public static void saveVersionState() {
    }

    public static void restoreVersionState() {
    }

    public static Fence fence() {
        return new FenceHandle(RenderSystem.getDevice().createCommandEncoder().createFence());
    }

    static GpuTexture unwrap(Tex texture) {
        return ((TexHandle)texture).real;
    }

    static GpuTextureView unwrap(TexView view) {
        return ((ViewHandle)view).real;
    }

    static class_12137 unwrap(Sampler sampler) {
        return ((SamplerHandle)sampler).real;
    }

    static GpuBuffer unwrap(Ubo buffer) {
        return ((UboHandle)buffer).real;
    }

    static CommandEncoder unwrap(Encoder encoder) {
        return ((EncoderHandle)encoder).real;
    }

    private record TexHandle(GpuTexture real) implements Tex
    {
        @Override
        public void close() {
            this.real.close();
        }
    }

    private record ViewHandle(GpuTextureView real, boolean owned) implements TexView
    {
        @Override
        public void close() {
            if (this.owned) {
                this.real.close();
            }
        }
    }

    private record SamplerHandle(class_12137 real) implements Sampler
    {
    }

    private record UboHandle(GpuBuffer real) implements Ubo
    {
        @Override
        public void close() {
            this.real.close();
        }
    }

    private record Std140Handle(Std140Builder real) implements Std140
    {
        @Override
        public Std140 putVec2(float x, float y) {
            this.real.putVec2(x, y);
            return this;
        }

        @Override
        public Std140 putVec4(float x, float y, float z, float w) {
            this.real.putVec4(x, y, z, w);
            return this;
        }

        @Override
        public Std140 putMat4f(Matrix4fc matrix) {
            this.real.putMat4f(matrix);
            return this;
        }
    }

    private record EncoderHandle(CommandEncoder real) implements Encoder
    {
    }

    private record PassHandle(RenderPass real) implements Pass
    {
        @Override
        public void setPipeline(Pipeline pipeline) {
            this.real.setPipeline(PipelineCompat.unwrap(pipeline));
        }

        @Override
        public void bindTexture(String name, TexView view, Sampler sampler) {
            this.real.bindTexture(name, GpuCompat.unwrap(view), GpuCompat.unwrap(sampler));
        }

        @Override
        public void setUniform(String name, Ubo buffer) {
            this.real.setUniform(name, GpuCompat.unwrap(buffer));
        }

        @Override
        public void close() {
            this.real.close();
        }
    }

    private record FenceHandle(GpuFence real) implements Fence
    {
        @Override
        public boolean signalled() {
            return this.real.awaitCompletion(0L);
        }

        @Override
        public boolean await(long timeoutNanos) {
            if (this.real.awaitCompletion(0L)) {
                return true;
            }
            GL33.glFlush();
            return this.real.awaitCompletion(timeoutNanos);
        }

        @Override
        public void close() {
            this.real.close();
        }
    }
}

