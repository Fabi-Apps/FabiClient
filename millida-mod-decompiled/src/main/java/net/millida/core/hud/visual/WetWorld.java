/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import net.millida.core.hud.HudHooks;

public final class WetWorld {
    public static final String WET = "wet";
    public static final String STRENGTH = "wet_strength";
    public static final String FINISH = "wet_finish";
    public static final String FINISH_PUDDLES = "puddles";
    public static final String FINISH_GLOSS = "gloss";
    public static final String PUDDLES = "wet_puddles";
    public static final String WATER = "water_reflections";
    public static final String WATER_STRENGTH = "water_strength";
    public static final int DEFAULT_STRENGTH = 60;
    public static final int DEFAULT_PUDDLES = 50;
    public static final int DEFAULT_WATER_STRENGTH = 70;
    public static final int INVERSE_PROJECTION = 0;
    public static final int PROJECTION = 16;
    public static final int WORLD_FROM_VIEW = 32;
    public static final int CAMERA = 41;
    public static final int HORIZON = 44;
    public static final int AMOUNT = 47;
    public static final int COVERAGE = 48;
    public static final int WATER_AMOUNT = 49;
    public static final int SECONDS = 50;
    public static final int GLOSS = 51;
    public static final int VALUES = 52;
    public static final int TEXELS = 64;
    public static final double PATTERN_PERIOD = 4096.0;
    public static final long RIPPLE_PERIOD_MILLIS = 3600000L;

    private WetWorld() {
    }

    public static float amount() {
        if (!HudHooks.active("weather") || !HudHooks.bool("weather", WET)) {
            return 0.0f;
        }
        return WetWorld.clamp01((float)HudHooks.integer("weather", STRENGTH, 60) / 100.0f);
    }

    public static float waterAmount() {
        if (!HudHooks.active("weather") || !HudHooks.bool("weather", WATER)) {
            return 0.0f;
        }
        return WetWorld.clamp01((float)HudHooks.integer("weather", WATER_STRENGTH, 70) / 100.0f);
    }

    public static float rippleSeconds(long millis) {
        long wrapped = millis % 3600000L;
        return (float)(wrapped < 0L ? wrapped + 3600000L : wrapped) / 1000.0f;
    }

    public static float coverage() {
        return WetWorld.clamp01((float)HudHooks.integer("weather", PUDDLES, 50) / 100.0f);
    }

    private static boolean active() {
        return HudHooks.active("weather") && HudHooks.state("weather") != null;
    }

    public static float gloss() {
        return WetWorld.active() && FINISH_GLOSS.equals(HudHooks.state("weather").text(FINISH)) ? 1.0f : 0.0f;
    }

    public static float patternOffset(double coordinate) {
        double wrapped = coordinate % 4096.0;
        return (float)(wrapped < 0.0 ? wrapped + 4096.0 : wrapped);
    }

    public static void pack(float[] values, int[] argb) {
        int i;
        if (values.length > argb.length) {
            throw new IllegalArgumentException("wet world data needs " + values.length + " texels, has " + argb.length);
        }
        for (i = 0; i < values.length; ++i) {
            argb[i] = Float.floatToRawIntBits(values[i]);
        }
        for (i = values.length; i < argb.length; ++i) {
            argb[i] = 0;
        }
    }

    private static float clamp01(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }
}

