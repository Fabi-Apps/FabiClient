/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.Glow;

public final class FxAtlas {
    public static final String TEXTURE = "fx/atlas";
    public static final int CELL = 128;
    public static final int COLUMNS = 4;
    public static final int ROWS = 2;
    public static final int WIDTH = 512;
    public static final int HEIGHT = 256;
    public static final int GLOW = 0;
    public static final int RING = 1;
    public static final int STAR = 2;
    public static final int HEART = 3;
    public static final int BUBBLE = 4;
    public static final int BEAM = 5;
    public static final int SQUARE = 6;
    public static final int PETAL = 7;
    public static final int CELLS = 8;
    private static final float INSET = 0.00390625f;
    private static final float[] U0 = new float[8];
    private static final float[] V0 = new float[8];
    private static final float[] U1 = new float[8];
    private static final float[] V1 = new float[8];
    private static int[] pixels;
    private static int[] straight;

    private FxAtlas() {
    }

    public static float u0(int cell) {
        return U0[cell];
    }

    public static float u1(int cell) {
        return U1[cell];
    }

    public static float v0(int cell) {
        return V0[cell];
    }

    public static float v1(int cell) {
        return V1[cell];
    }

    public static synchronized int[] pixels() {
        if (pixels == null) {
            pixels = FxAtlas.build();
        }
        return pixels;
    }

    public static synchronized int[] straightPixels() {
        if (straight == null) {
            straight = Glow.straight(FxAtlas.pixels());
        }
        return straight;
    }

    static int[] build() {
        int[] out = new int[131072];
        for (int cell = 0; cell < 8; ++cell) {
            int left = cell % 4 * 128;
            int top = cell / 4 * 128;
            for (int py = 0; py < 128; ++py) {
                for (int px = 0; px < 128; ++px) {
                    float x = ((float)px + 0.5f) / 128.0f * 2.0f - 1.0f;
                    float y = ((float)py + 0.5f) / 128.0f * 2.0f - 1.0f;
                    boolean edge = px == 0 || py == 0 || px == 127 || py == 127;
                    float alpha = edge ? 0.0f : FxAtlas.clamp(FxAtlas.shape(cell, x, y));
                    int a = Math.round(alpha * 255.0f);
                    out[(top + py) * 512 + left + px] = a << 24 | a << 16 | a << 8 | a;
                }
            }
        }
        return out;
    }

    static float shape(int cell, float x, float y) {
        float r = (float)Math.sqrt(x * x + y * y);
        switch (cell) {
            case 0: {
                return FxAtlas.glow(r, 4.5f);
            }
            case 1: {
                return FxAtlas.gauss(r - 0.74f, 0.07f) + 0.35f * FxAtlas.gauss(r - 0.74f, 0.2f) * FxAtlas.fadeEdge(r);
            }
            case 2: {
                return FxAtlas.star(x, y, r);
            }
            case 3: {
                return FxAtlas.heart(x, y, r);
            }
            case 4: {
                return FxAtlas.bubble(x, y, r);
            }
            case 5: {
                return FxAtlas.beam(x);
            }
            case 6: {
                return FxAtlas.square(x, y);
            }
        }
        return FxAtlas.petal(x, y);
    }

    static float glow(float r, float sharpness) {
        if (r >= 1.0f) {
            return 0.0f;
        }
        float floor = (float)Math.exp(-sharpness);
        return ((float)Math.exp(-sharpness * r * r) - floor) / (1.0f - floor);
    }

    private static float gauss(float d, float width) {
        return (float)Math.exp(-(d * d) / (2.0f * width * width));
    }

    private static float fadeEdge(float r) {
        return r >= 1.0f ? 0.0f : 1.0f - FxAtlas.smooth(0.8f, 1.0f, r);
    }

    private static float star(float x, float y, float r) {
        float core = FxAtlas.glow(r, 9.0f) * 0.9f + FxAtlas.glow(r, 3.0f) * 0.35f;
        float rays = FxAtlas.ray(x, y) + FxAtlas.ray(y, x);
        float dx = (x + y) * 0.7071f;
        float dy = (x - y) * 0.7071f;
        float diagonal = (FxAtlas.ray(dx, dy) + FxAtlas.ray(dy, dx)) * 0.35f;
        return (core + rays + diagonal) * FxAtlas.fadeEdge(r);
    }

    private static float ray(float along, float across) {
        float length = Math.abs(along);
        if (length >= 1.0f) {
            return 0.0f;
        }
        float width = 0.012f + 0.05f * (1.0f - length);
        float falloff = (1.0f - length) * (1.0f - length);
        return FxAtlas.gauss(across, width) * falloff;
    }

    private static float heart(float x, float y, float r) {
        float d = FxAtlas.heartDistance(Math.abs(x) * 0.72f, -y * 0.72f + 0.52f);
        float body = 1.0f - FxAtlas.smooth(-0.015f, 0.015f, d);
        float halo = d > 0.0f ? 0.45f * (float)Math.exp(-d * 9.0f) : 0.0f;
        float shine = FxAtlas.glow((float)Math.sqrt((x + 0.3f) * (x + 0.3f) + (y + 0.3f) * (y + 0.3f)) / 0.35f, 3.0f);
        return (body * (0.8f + 0.2f * shine) + halo) * FxAtlas.fadeEdge(r);
    }

    static float heartDistance(float px, float py) {
        if (px + py > 1.0f) {
            float dx = px - 0.25f;
            float dy = py - 0.75f;
            return (float)Math.sqrt(dx * dx + dy * dy) - 0.35355338f;
        }
        float ax = px;
        float ay = py - 1.0f;
        float m = 0.5f * Math.max(px + py, 0.0f);
        float bx = px - m;
        float by = py - m;
        float near = (float)Math.sqrt(Math.min(ax * ax + ay * ay, bx * bx + by * by));
        return px > py ? near : -near;
    }

    private static float bubble(float x, float y, float r) {
        float rim = FxAtlas.gauss(r - 0.78f, 0.05f);
        float fill = r < 0.78f ? 0.12f + 0.12f * r : 0.0f;
        float spot = FxAtlas.glow((float)Math.sqrt((x + 0.32f) * (x + 0.32f) + (y + 0.32f) * (y + 0.32f)) / 0.3f, 3.0f);
        return (rim + fill + spot * 0.9f) * FxAtlas.fadeEdge(r);
    }

    private static float beam(float x) {
        float d = Math.abs(x);
        if (d >= 1.0f) {
            return 0.0f;
        }
        return FxAtlas.glow(d, 3.5f) * 0.55f + FxAtlas.gauss(d, 0.12f) * 0.6f;
    }

    private static float square(float x, float y) {
        float box = Math.max(Math.abs(x), Math.abs(y));
        float frame = FxAtlas.gauss(box - 0.7f, 0.045f) + 0.35f * FxAtlas.gauss(box - 0.7f, 0.14f);
        return frame * (1.0f - FxAtlas.smooth(0.9f, 1.0f, box));
    }

    private static float petal(float x, float y) {
        float e = x / 0.5f * (x / 0.5f) + y / 0.88f * (y / 0.88f);
        float body = 1.0f - FxAtlas.smooth(0.75f, 1.0f, e);
        return body * (0.65f + 0.35f * (1.0f - e));
    }

    static float smooth(float from, float to, float value) {
        float t = FxAtlas.clamp((value - from) / (to - from));
        return t * t * (3.0f - 2.0f * t);
    }

    static float clamp(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }

    static {
        for (int cell = 0; cell < 8; ++cell) {
            int column = cell % 4;
            int row = cell / 4;
            FxAtlas.U0[cell] = ((float)column + 0.0078125f) / 4.0f;
            FxAtlas.U1[cell] = ((float)(column + 1) - 0.0078125f) / 4.0f;
            FxAtlas.V0[cell] = ((float)row + 0.0078125f) / 2.0f;
            FxAtlas.V1[cell] = ((float)(row + 1) - 0.0078125f) / 2.0f;
        }
    }
}

