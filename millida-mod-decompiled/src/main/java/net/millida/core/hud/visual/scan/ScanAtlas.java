/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scan;

public final class ScanAtlas {
    public static final int CELL = 32;
    public static final int WIDTH = 64;
    public static final int HEIGHT = 32;
    static final float FRAME_U0 = 0.0078125f;
    static final float FRAME_U1 = 0.4921875f;
    static final float V0 = 0.015625f;
    static final float V1 = 0.984375f;
    static final float FLAT_U = 0.75f;
    static final float FLAT_V = 0.5f;
    static final float EDGE = 0.16f;
    static final float SOFT = 0.07f;
    private static int[] pixels;

    private ScanAtlas() {
    }

    public static synchronized int[] pixels() {
        if (pixels == null) {
            pixels = ScanAtlas.build();
        }
        return pixels;
    }

    static int[] build() {
        int[] out = new int[2048];
        for (int py = 0; py < 32; ++py) {
            for (int px = 0; px < 64; ++px) {
                float alpha = px < 32 ? ScanAtlas.frame(((float)px + 0.5f) / 32.0f, ((float)py + 0.5f) / 32.0f) : 1.0f;
                int a = Math.round(Math.max(0.0f, Math.min(1.0f, alpha)) * 255.0f);
                out[py * 64 + px] = a << 24 | a << 16 | a << 8 | a;
            }
        }
        return out;
    }

    static float frame(float u, float v) {
        float edge = Math.min(Math.min(u, 1.0f - u), Math.min(v, 1.0f - v));
        if (edge <= 0.16f) {
            return 1.0f;
        }
        return (float)Math.exp(-(edge - 0.16f) / 0.07f) * 0.85f + 0.08f;
    }
}

