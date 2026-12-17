/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.theme;

public final class Curves {
    public static final long FAST = 120L;
    public static final long BASE = 200L;
    public static final long SLOW = 300L;
    public static final long PAGE = 180L;
    public static final long PRESS = 100L;
    public static final int PIXEL_STEPS = 4;

    private Curves() {
    }

    public static float clamp01(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }

    public static float easeOut(float t) {
        return Curves.bezier(0.16f, 1.0f, 0.3f, 1.0f, t);
    }

    public static float easeMove(float t) {
        return Curves.bezier(0.32f, 0.72f, 0.0f, 1.0f, t);
    }

    public static float bezier(float x1, float y1, float x2, float y2, float t) {
        float value;
        float x = Curves.clamp01(t);
        if (x == 0.0f || x == 1.0f) {
            return x;
        }
        float low = 0.0f;
        float high = 1.0f;
        float u = x;
        for (int i = 0; i < 24 && !(Math.abs((value = Curves.cubic(x1, x2, u)) - x) < 5.0E-4f); ++i) {
            if (value < x) {
                low = u;
            } else {
                high = u;
            }
            u = (low + high) / 2.0f;
        }
        return Curves.cubic(y1, y2, u);
    }

    private static float cubic(float p1, float p2, float u) {
        float v = 1.0f - u;
        return 3.0f * v * v * u * p1 + 3.0f * v * u * u * p2 + u * u * u;
    }

    public static float steps(float t, int count) {
        float x = Curves.clamp01(t);
        if (x >= 1.0f) {
            return 1.0f;
        }
        return Math.min(1.0f, (float)(Math.floor(x * (float)count) + 1.0) / (float)count);
    }

    public static float snap(float value, int count) {
        return (float)Math.round(value * (float)count) / (float)count;
    }
}

