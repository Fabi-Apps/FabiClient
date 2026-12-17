/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.visual.scene.SceneQuality;
import net.millida.core.hud.visual.scene.SceneStyle;

final class FlatScene {
    static final int BANDS = 48;
    static final int COLUMN = 3;
    static final int MOTES = 90;
    static final int FLAKES = 220;
    static final float PARALLAX = 14.0f;
    static final int[] WAVES_SKY = new int[]{-16049590, -16314322, -16579050};
    static final int[] SNOW_SKY = new int[]{-16116432, -15456694, -14008734};
    static final int[] DUST_SKY = new int[]{-15986926, -15461863, -13952212};
    static final int DUST_COUNT = 80;
    static final float DUST_FADE_FROM = 0.8f;

    private FlatScene() {
    }

    static void draw(SceneStyle style, HudCanvas canvas, int width, int height, float seconds, float mouseX, float mouseY, float pointerX, float pointerY, float fade, SceneQuality quality) {
        float share = quality == SceneQuality.LOW ? 0.5f : (quality == SceneQuality.HIGH ? 1.4f : 1.0f);
        float shiftX = mouseX * 14.0f;
        float shiftY = mouseY * 14.0f * 0.5f;
        switch (style) {
            case DUST: {
                FlatScene.sky(canvas, width, height, DUST_SKY);
                Gfx.pushAlpha(fade);
                FlatScene.dust(canvas, width, height, seconds, Math.round(80.0f * share), shiftX, shiftY);
                Gfx.popAlpha();
                return;
            }
            case SNOWFALL: {
                FlatScene.sky(canvas, width, height, SNOW_SKY);
                Gfx.pushAlpha(fade);
                FlatScene.hills(canvas, width, height, seconds, shiftX);
                FlatScene.snow(canvas, width, height, seconds, Math.round(220.0f * share), shiftX);
                Gfx.popAlpha();
                return;
            }
        }
        FlatScene.sky(canvas, width, height, WAVES_SKY);
        Gfx.pushAlpha(fade);
        FlatScene.waves(canvas, width, height, seconds, shiftX, shiftY);
        FlatScene.motes(canvas, width, height, seconds, Math.round(90.0f * share), shiftX, shiftY, -3152641);
        Gfx.popAlpha();
    }

    static void sky(HudCanvas canvas, int width, int height, int[] stops) {
        for (int band = 0; band < 48; ++band) {
            int top = band * height / 48;
            int bottom = (band + 1) * height / 48;
            float t = ((float)band + 0.5f) / 48.0f;
            int color = t < 0.5f ? FlatScene.mix(stops[0], stops[1], t * 2.0f) : FlatScene.mix(stops[1], stops[2], (t - 0.5f) * 2.0f);
            canvas.fill(0, top, width, bottom, color);
        }
    }

    static void waves(HudCanvas canvas, int width, int height, float seconds, float shiftX, float shiftY) {
        float[][] layers = new float[][]{{0.58f, 0.075f, 0.0105f, 0.31f, 0.9f}, {0.63f, 0.06f, 0.0082f, -0.23f, 1.4f}, {0.68f, 0.05f, 0.0131f, 0.17f, 0.6f}};
        int[] colors = new int[]{979020031, 780125439, 649519359};
        for (int index = 0; index < layers.length; ++index) {
            float[] layer = layers[index];
            float base = (float)height * layer[0] + shiftY * layer[4];
            float amplitude = (float)height * layer[1];
            int color = colors[index];
            for (int x = 0; x < width; x += 3) {
                float wx = (float)x + shiftX * layer[4];
                float phase = seconds * layer[3];
                float y = base + amplitude * (float)Math.sin(wx * layer[2] + phase * 2.4f) + amplitude * 0.45f * (float)Math.sin(wx * layer[2] * 2.3f - phase * 3.1f);
                float thickness = (float)height * 0.012f * (1.6f + (float)Math.sin(wx * layer[2] * 0.7f + phase * 1.7f));
                FlatScene.glowColumn(canvas, x, y, thickness, color);
            }
        }
    }

    static void glowColumn(HudCanvas canvas, int x, float centre, float thickness, int color) {
        int alpha = color >>> 24 & 0xFF;
        int rgb = color & 0xFFFFFF;
        for (int ring = 3; ring >= 1; --ring) {
            float half = thickness * (float)ring;
            int a = Math.round((float)alpha / (float)(ring * ring));
            canvas.fill(x, Math.round(centre - half), x + 3, Math.round(centre + half), Gfx.fade(a << 24 | rgb));
        }
        canvas.fill(x, Math.round(centre - 0.5f), x + 3, Math.round(centre + 0.5f), Gfx.fade(Math.min(255, alpha * 3) << 24 | 0xFFFFFF));
    }

    static void motes(HudCanvas canvas, int width, int height, float seconds, int count, float shiftX, float shiftY, int tint) {
        for (int i = 0; i < count; ++i) {
            float depth = 0.3f + FlatScene.hash01(i, 1) * 0.7f;
            float speed = 4.0f + depth * 10.0f;
            float x = FlatScene.wrap(FlatScene.hash01(i, 2) * (float)width + (float)Math.sin(seconds * 0.3f + (float)i) * 6.0f + shiftX * depth, width);
            float y = FlatScene.wrap(FlatScene.hash01(i, 3) * (float)height - seconds * speed + shiftY * depth, height);
            float twinkle = 0.55f + 0.45f * (float)Math.sin(seconds * (1.2f + FlatScene.hash01(i, 4) * 2.0f) + (float)i * 1.7f);
            float radius = 0.5f + depth * 1.6f;
            int alpha = Math.round(255.0f * twinkle * (0.25f + depth * 0.6f));
            Gfx.circle(canvas, x, y, radius * 2.4f, alpha / 6 << 24 | tint & 0xFFFFFF);
            Gfx.circle(canvas, x, y, radius, alpha << 24 | tint & 0xFFFFFF);
        }
    }

    static void hills(HudCanvas canvas, int width, int height, float seconds, float shiftX) {
        float[][] layers = new float[][]{{0.7f, 0.06f, 0.006f, 0.4f}, {0.78f, 0.05f, 0.011f, 0.8f}, {0.86f, 0.04f, 0.017f, 1.3f}};
        int[] colors = new int[]{-14930350, -13942680, -2299659};
        for (int index = 0; index < layers.length; ++index) {
            float[] layer = layers[index];
            int color = colors[index];
            for (int x = 0; x < width; x += 3) {
                float wx = (float)x + shiftX * layer[3];
                float top = (float)height * layer[0] + (float)height * layer[1] * (float)(Math.sin(wx * layer[2]) + 0.5 * Math.sin(wx * layer[2] * 2.7f + 1.3f));
                canvas.fill(x, Math.round(top), x + 3, height, Gfx.fade(color));
            }
        }
    }

    static void snow(HudCanvas canvas, int width, int height, float seconds, int count, float shiftX) {
        for (int i = 0; i < count; ++i) {
            float depth = 0.25f + FlatScene.hash01(i, 11) * 0.75f;
            float fall = 8.0f + depth * 26.0f;
            float sway = (float)Math.sin(seconds * (0.6f + FlatScene.hash01(i, 12)) + (float)i) * (3.0f + depth * 6.0f);
            float x = FlatScene.wrap(FlatScene.hash01(i, 13) * (float)width + sway + shiftX * depth + seconds * 4.0f * depth, width);
            float y = FlatScene.wrap(FlatScene.hash01(i, 14) * (float)height + seconds * fall, height);
            float radius = 0.4f + depth * 1.3f;
            int alpha = Math.round(255.0f * (0.35f + depth * 0.6f));
            Gfx.circle(canvas, x, y, radius, alpha << 24 | 0xF4FAFF);
        }
    }

    static void dust(HudCanvas canvas, int width, int height, float seconds, int count, float shiftX, float shiftY) {
        for (int i = 0; i < count; ++i) {
            float life = 10.0f + FlatScene.hash01(i, 41) * 10.0f;
            float clock = seconds + FlatScene.hash01(i, 42) * life;
            int lap = (int)Math.floor(clock / life);
            float age = clock - (float)lap * life;
            int seed = i * 977 + lap;
            float vx = (FlatScene.hash01(seed, 43) - 0.5f) * 12.0f;
            float vy = (FlatScene.hash01(seed, 44) - 0.65f) * 12.0f;
            float size = 1.0f + FlatScene.hash01(seed, 45) * 1.6f;
            float alpha = 0.4f + FlatScene.hash01(seed, 46) * 0.45f;
            float fadeIn = Math.min(1.0f, age / 1.5f);
            float tail = life * 0.19999999f;
            float fadeOut = age > life * 0.8f ? 1.0f - (age - life * 0.8f) / tail : 1.0f;
            float x = FlatScene.hash01(seed, 47) * (float)width + vx * age + shiftX * 0.4f;
            float y = FlatScene.hash01(seed, 48) * (float)height + vy * age + shiftY * 0.4f;
            int a = Math.round(255.0f * alpha * fadeIn * Math.max(0.0f, fadeOut));
            int tone = FlatScene.hash01(seed, 49) < 0.5f ? 16770754 : 16774890;
            float halo = size * 3.0f;
            Gfx.circle(canvas, x + size * 0.5f, y + size * 0.5f, halo * 0.5f, Math.round((float)a * 0.18f) << 24 | tone);
            Gfx.circle(canvas, x + size * 0.5f, y + size * 0.5f, size * 0.5f, a << 24 | tone);
        }
    }

    static float wrap(float value, float span) {
        if (span <= 0.0f) {
            return 0.0f;
        }
        float out = value % span;
        return out < 0.0f ? out + span : out;
    }

    static float hash01(int index, int salt) {
        int h = index * 668265261 + salt * 374761393;
        h ^= h >>> 15;
        h *= -2048144789;
        h ^= h >>> 13;
        return (float)(h & 0xFFFFFF) / 1.6777216E7f;
    }

    static int mix(int from, int to, float t) {
        int r = Math.round((float)(from >> 16 & 0xFF) * (1.0f - t) + (float)(to >> 16 & 0xFF) * t);
        int g = Math.round((float)(from >> 8 & 0xFF) * (1.0f - t) + (float)(to >> 8 & 0xFF) * t);
        int b = Math.round((float)(from & 0xFF) * (1.0f - t) + (float)(to & 0xFF) * t);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}

