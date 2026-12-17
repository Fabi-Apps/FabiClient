/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

final class LoadingEase {
    private static final float BACK = 1.35f;

    private LoadingEase() {
    }

    static float clamp(float value) {
        return value <= 0.0f ? 0.0f : (value >= 1.0f ? 1.0f : value);
    }

    static float outCubic(float t) {
        float u = 1.0f - LoadingEase.clamp(t);
        return 1.0f - u * u * u;
    }

    static float outBack(float t) {
        float x = LoadingEase.clamp(t) - 1.0f;
        return 1.0f + 2.35f * x * x * x + 1.35f * x * x;
    }

    static float inOutSine(float t) {
        return (float)(0.5 - 0.5 * Math.cos(Math.PI * (double)LoadingEase.clamp(t)));
    }

    static float smooth(float t) {
        float x = LoadingEase.clamp(t);
        return x * x * (3.0f - 2.0f * x);
    }

    static float bell(float t) {
        return (float)Math.sin(Math.PI * (double)LoadingEase.clamp(t));
    }

    static float bezier(float x1, float y1, float x2, float y2, float t) {
        float at;
        float x = LoadingEase.clamp(t);
        if (x == 0.0f || x == 1.0f) {
            return x;
        }
        float low = 0.0f;
        float high = 1.0f;
        float u = x;
        for (int i = 0; i < 24 && !(Math.abs((at = LoadingEase.curve(x1, x2, u)) - x) < 1.0E-5f); ++i) {
            if (at < x) {
                low = u;
            } else {
                high = u;
            }
            u = (low + high) / 2.0f;
        }
        return LoadingEase.curve(y1, y2, u);
    }

    private static float curve(float a, float b, float u) {
        float v = 1.0f - u;
        return 3.0f * v * v * u * a + 3.0f * v * u * u * b + u * u * u;
    }

    static float easeOut(float t) {
        return LoadingEase.bezier(0.0f, 0.0f, 0.58f, 1.0f, t);
    }

    static float easeInOut(float t) {
        return LoadingEase.bezier(0.42f, 0.0f, 0.58f, 1.0f, t);
    }
}

