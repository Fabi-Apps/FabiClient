/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.air;

import net.millida.core.hud.visual.air.SunPath;

public final class AirAtlas {
    public static final int CELL = 32;
    public static final int WIDTH = 64;
    public static final int HEIGHT = 32;
    static final float PRINT_U0 = 0.0078125f;
    static final float PRINT_U1 = 0.4921875f;
    static final float PUFF_U0 = 0.5078125f;
    static final float PUFF_U1 = 0.9921875f;
    static final float V0 = 0.015625f;
    static final float V1 = 0.984375f;
    static final int PRINT_MARGIN = 2;
    static final int PRINT_PIXELS = 4;
    private static int[] pixels;

    private AirAtlas() {
    }

    public static synchronized int[] pixels() {
        if (pixels == null) {
            int[] out = new int[2048];
            for (int y = 0; y < 32; ++y) {
                for (int x = 0; x < 32; ++x) {
                    out[y * 64 + x] = AirAtlas.white(AirAtlas.print((float)x + 0.5f, (float)y + 0.5f));
                    out[y * 64 + 32 + x] = AirAtlas.white(AirAtlas.puff((float)x + 0.5f, (float)y + 0.5f));
                }
            }
            pixels = out;
        }
        return (int[])pixels.clone();
    }

    static float print(float x, float y) {
        int px = (int)x - 2;
        int py = (int)y - 2;
        int size = 28;
        if (px < 0 || py < 0 || px >= size || py >= size) {
            return 0.0f;
        }
        int block = size / 4;
        int bx = Math.min(3, px / block);
        int by = Math.min(3, py / block);
        boolean rim = bx == 0 || by == 0 || bx == 3 || by == 3;
        return rim ? 0.92f + 0.08f * AirAtlas.hash(bx + 31, by + 17) : 0.66f + 0.14f * AirAtlas.hash(bx + 5, by + 11);
    }

    static float puff(float x, float y) {
        float dx = (x - 16.0f) / 16.0f;
        float dy = (y - 16.0f) / 16.0f;
        float radius = (float)Math.sqrt(dx * dx + dy * dy);
        float wobble = 0.12f * AirAtlas.noise(x * 0.35f, y * 0.35f) + 0.06f * AirAtlas.noise(x * 0.8f + 7.0f, y * 0.8f + 3.0f);
        float edge = 1.0f - SunPath.smooth(0.35f + wobble, 1.0f, radius);
        return Math.max(0.0f, Math.min(1.0f, edge));
    }

    private static float noise(float x, float y) {
        int ix = (int)Math.floor(x);
        int iy = (int)Math.floor(y);
        float fx = x - (float)ix;
        float fy = y - (float)iy;
        float a = AirAtlas.hash(ix, iy);
        float b = AirAtlas.hash(ix + 1, iy);
        float c = AirAtlas.hash(ix, iy + 1);
        float d = AirAtlas.hash(ix + 1, iy + 1);
        float sx = fx * fx * (3.0f - 2.0f * fx);
        float sy = fy * fy * (3.0f - 2.0f * fy);
        return (a + (b - a) * sx + (c - a) * sy + (a - b - c + d) * sx * sy) * 2.0f - 1.0f;
    }

    static float hash(int x, int y) {
        int h = x * 374761393 + y * 668265263;
        h = (h ^ h >>> 13) * 1274126177;
        h ^= h >>> 16;
        return (float)(h & 0xFFFFFF) / 1.6777216E7f;
    }

    private static int white(float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0f)));
        return a << 24 | 0xFFFFFF;
    }
}

