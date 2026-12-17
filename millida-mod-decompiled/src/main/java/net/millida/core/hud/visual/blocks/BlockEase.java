/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

public final class BlockEase {
    private BlockEase() {
    }

    public static float clamp(float t) {
        return t < 0.0f ? 0.0f : (t > 1.0f ? 1.0f : t);
    }

    public static float swing(float t) {
        float x = BlockEase.clamp(t);
        return (float)(0.5 - 0.5 * Math.cos(Math.PI * (double)x));
    }

    public static float out(float t) {
        float x = 1.0f - BlockEase.clamp(t);
        return 1.0f - x * x * x;
    }

    public static float in(float t) {
        float x = BlockEase.clamp(t);
        return x * x * x;
    }

    public static float pulse(float t) {
        return (float)Math.sin(Math.PI * (double)BlockEase.clamp(t));
    }
}

