/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.cinema;

import java.util.Random;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;

public final class Overlays {
    public static final int VIGNETTE_SIZE = 64;
    public static final int LINES_SIZE = 128;
    public static final int LINE_FRAMES = 3;
    public static final int LINES = 46;
    public static final long LINE_FRAME_MS = 70L;
    static final int EDGE_LAYERS = 10;
    static final float VISIBLE = 0.004f;
    private static int[] vignette;
    private static int[][] lines;

    private Overlays() {
    }

    public static synchronized int[] vignettePixels() {
        if (vignette == null) {
            int[] out = new int[4096];
            float half = 31.5f;
            for (int y = 0; y < 64; ++y) {
                for (int x = 0; x < 64; ++x) {
                    float dx = ((float)x - half) / half;
                    float dy = ((float)y - half) / half;
                    float d = (float)Math.sqrt(dx * dx + dy * dy) / 1.4142f;
                    float k = Overlays.smooth((d - 0.3f) / 0.7f);
                    out[y * 64 + x] = Math.round(k * 255.0f) << 24;
                }
            }
            vignette = out;
        }
        return vignette;
    }

    public static synchronized int[] linePixels(int frame) {
        if (lines == null) {
            lines = new int[3][];
            for (int f = 0; f < 3; ++f) {
                Overlays.lines[f] = Overlays.streaks(new Random(24301L + (long)f * 7919L));
            }
        }
        return lines[Math.max(0, Math.min(2, frame))];
    }

    static int[] streaks(Random random) {
        int size = 128;
        float[] alpha = new float[size * size];
        float half = (float)(size - 1) / 2.0f;
        block0: for (int n = 0; n < 46; ++n) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            float from = 0.55f + random.nextFloat() * 0.3f;
            float strength = 0.35f + random.nextFloat() * 0.65f;
            float cos = (float)Math.cos(angle);
            float sin = (float)Math.sin(angle);
            for (float r = from; r <= 1.45f; r += 0.5f / (float)size) {
                int x = Math.round(half + cos * r * half);
                int y = Math.round(half + sin * r * half);
                if (x < 0 || y < 0 || x >= size || y >= size) continue block0;
                float along = Overlays.smooth((r - from) / 0.35f);
                int i = y * size + x;
                alpha[i] = Math.max(alpha[i], along * strength);
            }
        }
        int[] out = new int[size * size];
        for (int i = 0; i < out.length; ++i) {
            out[i] = Math.round(Math.min(1.0f, alpha[i]) * 255.0f) << 24 | 0xFFFFFF;
        }
        return out;
    }

    public static void fill(HudCanvas canvas, int width, int height, int rgb, float alpha) {
        int a = Math.round(Overlays.clamp(alpha) * 255.0f);
        if (a <= 0) {
            return;
        }
        canvas.fill(0, 0, width, height, a << 24 | rgb & 0xFFFFFF);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void vignette(HudCanvas canvas, int width, int height, float alpha) {
        boolean drawn;
        if (alpha <= 0.004f) {
            return;
        }
        Gfx.pushAlpha(alpha);
        try {
            drawn = Gfx.image(canvas, "cinema.vignette", Overlays.vignettePixels(), 64, 64, 0.0f, 0.0f, width, height);
        }
        finally {
            Gfx.popAlpha();
        }
        if (!drawn) {
            Overlays.edges(canvas, width, height, alpha);
        }
    }

    static void edges(HudCanvas canvas, int width, int height, float alpha) {
        int depth = Math.max(8, Math.min(width, height) / 5);
        int step = Math.max(1, depth / 10);
        for (int i = 0; i < 10; ++i) {
            int a = Math.round(alpha * 120.0f * (1.0f - (float)i / 10.0f));
            if (a <= 0) continue;
            int color = a << 24;
            int inset = i * step;
            canvas.fill(inset, inset, width - inset, inset + step, color);
            canvas.fill(inset, height - inset - step, width - inset, height - inset, color);
            canvas.fill(inset, inset + step, inset + step, height - inset - step, color);
            canvas.fill(width - inset - step, inset + step, width - inset, height - inset - step, color);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void speedLines(HudCanvas canvas, int width, int height, float alpha, long now) {
        if (alpha <= 0.004f) {
            return;
        }
        int frame = (int)(now / 70L % 3L);
        Gfx.pushAlpha(alpha);
        try {
            Gfx.image(canvas, "elytra.lines." + frame, Overlays.linePixels(frame), 128, 128, 0.0f, 0.0f, width, height);
        }
        finally {
            Gfx.popAlpha();
        }
    }

    static float smooth(float value) {
        float t = Overlays.clamp(value);
        return t * t * (3.0f - 2.0f * t);
    }

    static float clamp(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }
}

