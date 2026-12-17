/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

import net.millida.core.hud.visual.sky.SkyTone;

public final class SkyAtlas {
    public static final int CELL = 32;
    public static final int WIDTH = 64;
    public static final int HEIGHT = 32;
    static final float FLAT_U = 0.25f;
    static final float FLAT_V = 0.5f;
    static final float STAR_U0 = 0.5078125f;
    static final float STAR_U1 = 0.9921875f;
    static final float STAR_V0 = 0.015625f;
    static final float STAR_V1 = 0.984375f;
    static final float CORE = 18.0f;
    static final float SPIKE_LENGTH = 9.0f;
    static final float SPIKE_WIDTH = 140.0f;
    private static int[] pixels;

    private SkyAtlas() {
    }

    public static synchronized int[] pixels() {
        if (pixels == null) {
            pixels = SkyAtlas.build();
        }
        return pixels;
    }

    static int[] build() {
        int[] out = new int[2048];
        for (int py = 0; py < 32; ++py) {
            for (int px = 0; px < 64; ++px) {
                float alpha = px < 32 ? 1.0f : SkyAtlas.star(((float)(px - 32) + 0.5f) / 32.0f * 2.0f - 1.0f, ((float)py + 0.5f) / 32.0f * 2.0f - 1.0f);
                int a = Math.round(SkyTone.clamp(alpha) * 255.0f);
                out[py * 64 + px] = a << 24 | a << 16 | a << 8 | a;
            }
        }
        return out;
    }

    static float star(float x, float y) {
        float r2 = x * x + y * y;
        if (r2 >= 1.0f) {
            return 0.0f;
        }
        float core = (float)Math.exp(-r2 * 18.0f);
        float spikes = (float)(Math.exp(-Math.abs(x) * 9.0f) * Math.exp(-y * y * 140.0f) + Math.exp(-Math.abs(y) * 9.0f) * Math.exp(-x * x * 140.0f));
        return (core + spikes * 0.45f) * (1.0f - r2);
    }
}

