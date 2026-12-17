/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 */
package net.millida.mod.fg;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

public final class LodDepth {
    private static final Matrix4fc IDENTITY = new Matrix4f();

    private LodDepth() {
    }

    public static boolean available() {
        return false;
    }

    public static boolean capture() {
        return false;
    }

    public static String name() {
        return "-";
    }

    public static int depthGlId() {
        return 0;
    }

    public static int depthWidth() {
        return 0;
    }

    public static int depthHeight() {
        return 0;
    }

    public static int depthFramebuffer() {
        return 0;
    }

    public static boolean depthTranslucent() {
        return false;
    }

    public static boolean zeroToOne() {
        return false;
    }

    public static boolean reverseZ() {
        return false;
    }

    public static Matrix4fc mvp() {
        return IDENTITY;
    }

    public static boolean worldDepthMap(Matrix4fc invMain, boolean mainZeroToOne, boolean mainReversed, float[] out) {
        return false;
    }

    public static float effectiveNear(Matrix4fc inverse, boolean clipZeroToOne) {
        Vector4f p = new Vector4f(0.0f, 0.0f, clipZeroToOne ? 0.5f : 0.0f, 1.0f).mul(inverse);
        double z = Math.abs(p.w) < 1.0E-12f ? Double.NaN : 1.0 / (double)p.w;
        return Double.isFinite(z) && z > 0.0 ? 0.5f * (float)z : 0.0f;
    }
}

