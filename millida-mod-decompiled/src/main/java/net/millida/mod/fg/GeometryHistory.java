/*
 * Decompiled with CFR 0.152.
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

public final class GeometryHistory {
    private static final int GEOM_INFO_BYTES = 16;
    private static Tex textureA;
    private static TexView viewA;
    private static Tex textureB;
    private static TexView viewB;
    private static int width;
    private static int height;
    private static boolean writingA;
    private static boolean hasPrevious;
    private static UboRing infoBuffer;

    private GeometryHistory() {
    }

    public static TexView capture(TexView depthView, TexView colorView, int lowWidth, int lowHeight, float handMax) {
        if (depthView == null) {
            GeometryHistory.release();
            return null;
        }
        boolean resized = GeometryHistory.ensure(lowWidth, lowHeight);
        GeometryHistory.ensureBuffer();
        TexView write = writingA ? viewA : viewB;
        TexView read = writingA ? viewB : viewA;
        Encoder encoder = GpuCompat.encoder();
        Sampler nearest = GpuCompat.sampler(Filter.NEAREST);
        try (MappedBuffer mapped = GpuCompat.map(encoder, infoBuffer.next());){
            GpuCompat.std140(mapped.data()).putVec4(lowWidth, lowHeight, handMax, DepthConvention.reversed() ? 1.0f : 0.0f);
        }
        GpuTimer.begin(3);
        try (Pass pass = GpuCompat.pass(encoder, () -> "FabiClient FG geometry history", write);){
            pass.setPipeline(FgPipelines.GEOM);
            pass.bindTexture("DepthSampler", depthView, nearest);
            pass.bindTexture("ColorSampler", colorView, nearest);
            pass.setUniform("GeomInfo", infoBuffer.current());
            GpuCompat.draw(pass, 3);
        }
        GpuTimer.end(3);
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
        if (textureA != null) {
            viewA.close();
            textureA.close();
            viewB.close();
            textureB.close();
        }
        textureA = GpuCompat.createTexture(() -> "millida_fg_geom_a", TexFmt.RGBA8, w, h);
        viewA = GpuCompat.view(textureA);
        textureB = GpuCompat.createTexture(() -> "millida_fg_geom_b", TexFmt.RGBA8, w, h);
        viewB = GpuCompat.view(textureB);
        width = w;
        height = h;
        writingA = true;
        hasPrevious = false;
        return true;
    }

    private static void ensureBuffer() {
        if (infoBuffer == null) {
            infoBuffer = new UboRing(() -> "millida_fg_geom_info", 16);
        }
    }

    static {
        width = -1;
        height = -1;
        writingA = true;
    }
}

