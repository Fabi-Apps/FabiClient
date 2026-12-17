/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

import net.millida.core.hud.visual.Palette;

public final class SkyTone {
    static final float DEEP_HUE = -0.05f;
    static final float DEEP_SATURATION = 0.06f;
    static final float DEEP_BRIGHTNESS = -0.52f;
    static final float DAY_BASE = 0.8f;
    static final float NIGHT_DEPTH = 0.45f;
    static final float DAY_SHARE = 0.7f;
    static final float TONE_SHARE = 0.8f;
    static final float DUSK = 0.06f;
    static final float NOON = 0.42f;

    private SkyTone() {
    }

    public static int shift(int argb, float hue, float saturation, float brightness) {
        float r = (float)(argb >> 16 & 0xFF) / 255.0f;
        float g = (float)(argb >> 8 & 0xFF) / 255.0f;
        float b = (float)(argb & 0xFF) / 255.0f;
        float max = Math.max(r, Math.max(g, b));
        float min = Math.min(r, Math.min(g, b));
        float range = max - min;
        float h = 0.0f;
        if (range > 0.0f) {
            h = max == r ? (g - b) / range / 6.0f : (max == g ? ((b - r) / range + 2.0f) / 6.0f : ((r - g) / range + 4.0f) / 6.0f);
        }
        float s = max <= 0.0f ? 0.0f : range / max;
        int shifted = Palette.hsv(h + hue, SkyTone.clamp(s + saturation), SkyTone.clamp(max + brightness));
        return argb & 0xFF000000 | shifted & 0xFFFFFF;
    }

    public static int deep(int base) {
        return SkyTone.shift(base, -0.05f, 0.06f, -0.52f);
    }

    public static float luminance(int rgb) {
        return (0.2126f * (float)(rgb >> 16 & 0xFF) + 0.7152f * (float)(rgb >> 8 & 0xFF) + 0.0722f * (float)(rgb & 0xFF)) / 255.0f;
    }

    public static float night(float light) {
        return 1.0f - SkyTone.smooth(0.06f, 0.42f, light);
    }

    public static int toned(int vanilla, int base, float night) {
        int day = SkyTone.scale(base, 0.8f);
        int dark = SkyTone.scale(0xFF000000 | SkyTone.deep(base), 0.45f);
        int target = Palette.lerp(dark, 0xFF000000 | day, (1.0f - night) * 0.7f);
        return Palette.lerp(0xFF000000 | vanilla, target, 0.8f) & 0xFFFFFF;
    }

    static int scale(int rgb, float factor) {
        int r = Math.min(255, Math.round((float)(rgb >> 16 & 0xFF) * factor));
        int g = Math.min(255, Math.round((float)(rgb >> 8 & 0xFF) * factor));
        int b = Math.min(255, Math.round((float)(rgb & 0xFF) * factor));
        return rgb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    static float smooth(float from, float to, float value) {
        float t = SkyTone.clamp((value - from) / (to - from));
        return t * t * (3.0f - 2.0f * t);
    }

    static float clamp(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }
}

