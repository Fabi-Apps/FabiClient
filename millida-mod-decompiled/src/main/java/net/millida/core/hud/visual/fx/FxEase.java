/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

public final class FxEase {
    private FxEase() {
    }

    public static float clamp(float k) {
        return k < 0.0f ? 0.0f : (k > 1.0f ? 1.0f : k);
    }

    public static float inQuad(float k) {
        return k * k;
    }

    public static float outQuad(float k) {
        return 1.0f - (1.0f - k) * (1.0f - k);
    }

    public static float outCubic(float k) {
        float u = 1.0f - k;
        return 1.0f - u * u * u;
    }

    public static float inOutSine(float k) {
        return 0.5f - 0.5f * (float)Math.cos(Math.PI * (double)k);
    }

    public static float outBack(float k) {
        float c = 1.70158f;
        float u = k - 1.0f;
        return 1.0f + (c + 1.0f) * u * u * u + c * u * u;
    }

    public static float outBounce(float k) {
        float n = 7.5625f;
        float d = 2.75f;
        if (k < 1.0f / d) {
            return n * k * k;
        }
        if (k < 2.0f / d) {
            float u = k - 1.5f / d;
            return n * u * u + 0.75f;
        }
        if (k < 2.5f / d) {
            float u = k - 2.25f / d;
            return n * u * u + 0.9375f;
        }
        float u = k - 2.625f / d;
        return n * u * u + 0.984375f;
    }

    public static float popHold(float k) {
        if (k < 0.25f) {
            return FxEase.outBounce((float)Math.pow(k / 0.25f, 0.7));
        }
        if (k < 0.75f) {
            return 1.0f;
        }
        float u = (float)Math.pow(Math.min(1.0f, (k - 0.75f) / 0.25f), 1.3);
        return 0.7f + 0.3f * (1.0f - u);
    }
}

