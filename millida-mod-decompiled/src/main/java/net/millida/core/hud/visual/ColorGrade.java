/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class ColorGrade {
    public static final int NEUTRAL = 100;
    public static final int STEP = 10;
    public static final int SATURATION_MIN = 0;
    public static final int SATURATION_MAX = 200;
    public static final int CONTRAST_MIN = 50;
    public static final int CONTRAST_MAX = 150;
    public static final int SATURATION_NEUTRAL_LEVEL = 10;
    public static final int CONTRAST_NEUTRAL_LEVEL = 5;
    public static final int PROBE_LEVEL = 11;

    private ColorGrade() {
    }

    public static int saturationLevel(int percent) {
        return ColorGrade.level(percent, 0, 200);
    }

    public static int contrastLevel(int percent) {
        return ColorGrade.level(percent, 50, 150);
    }

    public static float saturation(int percent) {
        return (float)ColorGrade.clamp(percent, 0, 200) / 100.0f;
    }

    public static float contrast(int percent) {
        return (float)ColorGrade.clamp(percent, 50, 150) / 100.0f;
    }

    public static float offset(float contrast) {
        return 0.5f * (1.0f - contrast);
    }

    private static int level(int percent, int min, int max) {
        return Math.round((float)(ColorGrade.clamp(percent, min, max) - min) / 10.0f);
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}

