/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.visual.loading.LoadingEase;

final class LoadingFinale {
    static final float MS_PER_FADE_OUT = 1000.0f;
    static final float BREATH_UP_MS = 250.0f;
    static final float BREATH_END_MS = 600.0f;
    static final float BREATH_PEAK = 1.03f;
    static final float HALO_IN_MS = 250.0f;
    static final float HALO_OUT_END_MS = 600.0f;
    static final float HALO_ALPHA = 0.22f;
    static final float HALO_FROM_SCALE = 0.92f;
    static final float HALO_TO_SCALE = 1.08f;
    static final float HALO_WIDTH = 8.196721f;
    static final float HALO_HEIGHT = 1.9672132f;
    static final int HALO_COLOUR = 12580296;
    static final int HALO_RINGS = 10;
    static final int SPARKS = 6;
    static final float SPARK_FIRST_MS = 50.0f;
    static final float SPARK_STAGGER_MS = 45.0f;
    static final float SPARK_RISE_MS = 120.0f;
    static final float SPARK_END_MS = 520.0f;
    static final float SPARK_ALPHA = 0.9f;
    static final float SPARK_LIFT_1 = 0.06557377f;
    static final float SPARK_LIFT_2 = 0.27868852f;
    static final float SPARK_SIZE = 0.07377049f;
    static final int SPARK_COLOUR = 15007721;
    private static final float[] SPARK_X = new float[]{210.0f, 420.0f, 690.0f, 930.0f, 1090.0f, 160.0f};
    private static final float[] SPARK_Y = new float[]{238.0f, 232.0f, 236.0f, 244.0f, 252.0f, 415.0f};
    private static final float CENTRE_X = 640.0f;
    private static final float CENTRE_Y = 330.0f;
    private static final float MARK = 122.0f;

    private LoadingFinale() {
    }

    static float clock(float fadeOut) {
        return fadeOut * 1000.0f;
    }

    static float breath(float ms) {
        if (ms <= 0.0f || ms >= 600.0f) {
            return 1.0f;
        }
        if (ms < 250.0f) {
            return 1.0f + 0.029999971f * LoadingEase.bezier(0.45f, 0.0f, 0.2f, 1.0f, ms / 250.0f);
        }
        return 1.03f + -0.029999971f * LoadingEase.bezier(0.4f, 0.0f, 0.3f, 1.0f, (ms - 250.0f) / 350.0f);
    }

    static float haloOpacity(float ms) {
        if (ms <= 0.0f || ms >= 600.0f) {
            return 0.0f;
        }
        if (ms < 250.0f) {
            return LoadingEase.bezier(0.3f, 0.6f, 0.3f, 1.0f, ms / 250.0f);
        }
        return 1.0f - LoadingEase.easeInOut((ms - 250.0f) / 350.0f);
    }

    static float haloScale(float ms) {
        if (ms <= 0.0f) {
            return 0.92f;
        }
        if (ms < 250.0f) {
            return 0.92f + 0.07999998f * LoadingEase.bezier(0.3f, 0.6f, 0.3f, 1.0f, ms / 250.0f);
        }
        if (ms < 600.0f) {
            return 1.0f + 0.08000004f * LoadingEase.easeInOut((ms - 250.0f) / 350.0f);
        }
        return 1.08f;
    }

    static float sparkStart(int index) {
        return 50.0f + (float)index * 45.0f;
    }

    static float sparkOpacity(int index, float ms) {
        float local = ms - LoadingFinale.sparkStart(index);
        if (local <= 0.0f || local >= 520.0f) {
            return 0.0f;
        }
        if (local < 120.0f) {
            return 0.9f * LoadingEase.easeOut(local / 120.0f);
        }
        return 0.9f * (1.0f - LoadingEase.easeOut((local - 120.0f) / 400.0f));
    }

    static float sparkLift(int index, float ms) {
        float local = ms - LoadingFinale.sparkStart(index);
        if (local <= 0.0f) {
            return 0.0f;
        }
        if (local < 120.0f) {
            return 0.06557377f * LoadingEase.easeOut(local / 120.0f);
        }
        if (local < 520.0f) {
            return 0.06557377f + 0.21311475f * LoadingEase.easeOut((local - 120.0f) / 400.0f);
        }
        return 0.27868852f;
    }

    static float sparkX(int index) {
        return (SPARK_X[index] - 640.0f) / 122.0f;
    }

    static float sparkY(int index) {
        return (SPARK_Y[index] - 330.0f) / 122.0f;
    }

    static boolean active(float ms) {
        return ms > 0.0f && ms < 795.0f;
    }

    static void halo(HudCanvas canvas, float centreX, float centreY, float side, float alpha, float ms) {
        float opacity = LoadingFinale.haloOpacity(ms) * alpha;
        if (opacity <= 0.0f) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        float rx = 8.196721f * side * (float)scale / 2.0f * LoadingFinale.haloScale(ms);
        float ry = 1.9672132f * side * (float)scale / 2.0f * LoadingFinale.haloScale(ms);
        float cx = centreX * (float)scale;
        float cy = centreY * (float)scale;
        int step = Math.max(1, (int)Math.ceil(ry * 2.0f / 90.0f));
        int a = Math.round(255.0f * LoadingEase.clamp(0.22f * opacity / 10.0f * 1.0f));
        if (a <= 0) {
            return;
        }
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        for (int ring = 10; ring >= 1; --ring) {
            float k = (float)ring / 10.0f;
            int rows = Math.max(1, (int)(ry * k * 2.0f / (float)step));
            for (int row = 0; row < rows; ++row) {
                float y0 = cy - ry * k + (float)(row * step);
                float mid = (y0 + (float)step / 2.0f - cy) / (ry * k);
                float half = rx * k * (float)Math.sqrt(Math.max(0.0f, 1.0f - mid * mid));
                if (!(half >= 1.0f)) continue;
                canvas.fill(Math.round(cx - half), Math.round(y0), Math.round(cx + half), Math.round(y0 + (float)step), a << 24 | 0xBFF5C8);
            }
        }
        canvas.pop();
    }

    static void sparks(HudCanvas canvas, float centreX, float centreY, float side, float alpha, float ms) {
        int scale = Math.max(1, canvas.guiScale());
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        int size = Math.max(2, Math.round(0.07377049f * side * (float)scale));
        for (int i = 0; i < 6; ++i) {
            int a = Math.round(255.0f * LoadingEase.clamp(LoadingFinale.sparkOpacity(i, ms) * alpha));
            if (a <= 0) continue;
            float x = (centreX + LoadingFinale.sparkX(i) * side) * (float)scale - (float)size / 2.0f;
            float y = (centreY + (LoadingFinale.sparkY(i) - LoadingFinale.sparkLift(i, ms)) * side) * (float)scale - (float)size / 2.0f;
            canvas.fill(Math.round(x), Math.round(y), Math.round(x) + size, Math.round(y) + size, a << 24 | 0xE4FFE9);
        }
        canvas.pop();
    }
}

