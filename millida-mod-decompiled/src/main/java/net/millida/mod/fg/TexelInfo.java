/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package net.millida.mod.fg;

import net.millida.mod.fg.DepthConvention;
import net.millida.mod.fg.Encoder;
import net.millida.mod.fg.FgPipelines;
import net.millida.mod.fg.Filter;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.GpuTimer;
import net.millida.mod.fg.MappedBuffer;
import net.millida.mod.fg.Pass;
import net.millida.mod.fg.Sampler;
import net.millida.mod.fg.Tex;
import net.millida.mod.fg.TexFmt;
import net.millida.mod.fg.TexView;
import net.millida.mod.fg.UboRing;
import net.millida.mod.fg.WorldRenderHook;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class TexelInfo {
    private static final int INFO_BYTES = 112;
    private static Tex textureA;
    private static TexView viewA;
    private static Tex textureB;
    private static TexView viewB;
    private static int width;
    private static int height;
    private static boolean writingA;
    private static boolean hasPrevious;
    private static UboRing infoBuffer;

    private TexelInfo() {
    }

    public static TexView capture(TexView depthView, int lowWidth, int lowHeight, Matrix4f invViewProj, float jitterX, float jitterY, float camFracX, float camFracY, float camFracZ, float handMax) {
        if (depthView == null) {
            TexelInfo.release();
            return null;
        }
        boolean resized = TexelInfo.ensure(lowWidth, lowHeight);
        if (infoBuffer == null) {
            infoBuffer = new UboRing(() -> "millida_fg_texel_info", 112);
        }
        TexView write = writingA ? viewA : viewB;
        TexView read = writingA ? viewB : viewA;
        Encoder encoder = GpuCompat.encoder();
        Sampler nearest = GpuCompat.sampler(Filter.NEAREST);
        try (MappedBuffer mapped = GpuCompat.map(encoder, infoBuffer.next());){
            GpuCompat.std140(mapped.data()).putMat4f((Matrix4fc)invViewProj).putVec4(lowWidth, lowHeight, handMax, DepthConvention.reversed() ? 1.0f : 0.0f).putVec4(jitterX, jitterY, DepthConvention.zeroToOne() ? 1.0f : 0.0f, WorldRenderHook.jitterRotM00()).putVec4(camFracX, camFracY, camFracZ, WorldRenderHook.jitterRotM11());
        }
        GpuTimer.begin(9);
        try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG texel info", write);){
            pass.setPipeline(FgPipelines.TEXINFO);
            pass.bindTexture("DepthSampler", depthView, nearest);
            pass.setUniform("TexelInfo", infoBuffer.current());
            GpuCompat.draw(pass, 3);
        }
        GpuTimer.end(9);
        writingA = !writingA;
        boolean usable = hasPrevious && !resized;
        hasPrevious = true;
        return usable ? read : null;
    }

    public static TexView current() {
        if (textureA == null) {
            return null;
        }
        return writingA ? viewB : viewA;
    }

    public static void release() {
        if (textureA != null) {
            viewA.close();
            textureA.close();
            viewB.close();
            textureB.close();
            textureA = null;
            viewA = null;
            textureB = null;
            viewB = null;
            width = -1;
            height = -1;
        }
        hasPrevious = false;
    }

    private static boolean ensure(int w, int h) {
        if (textureA != null && width == w && height == h) {
            return false;
        }
        TexelInfo.release();
        textureA = GpuCompat.createTexture(() -> "millida_fg_texel_a", TexFmt.RED8, w, h);
        viewA = GpuCompat.view(textureA);
        textureB = GpuCompat.createTexture(() -> "millida_fg_texel_b", TexFmt.RED8, w, h);
        viewB = GpuCompat.view(textureB);
        width = w;
        height = h;
        writingA = true;
        hasPrevious = false;
        return true;
    }

    static {
        width = -1;
        height = -1;
        writingA = true;
    }
}

