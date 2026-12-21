package com.fabiclient.mod.ui.theme;

/**
 * Utilidades de animacion deterministicas y portables (MenuAnim.java de Velo Client, MIT).
 */
public final class MenuAnim {
    public static final float RATE = 12f;

    private MenuAnim() {}

    /** Interpolacion exponencial independiente del framerate. */
    public static float step(float current, float target, float dt) {
        if (dt <= 0f) return current;
        float t = 1f - (float) Math.exp(-RATE * dt);
        return current + (target - current) * t;
    }

    public static float easeOutCubic(float t) {
        t = clamp01(t);
        float inv = 1f - t;
        return 1f - inv * inv * inv;
    }

    public static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    public static float frameDelta(long lastNanos, long nowNanos) {
        if (lastNanos <= 0L) return 0.016f;
        float dt = (nowNanos - lastNanos) / 1_000_000_000f;
        if (dt < 0f) dt = 0f;
        return Math.min(0.1f, dt);
    }
}
