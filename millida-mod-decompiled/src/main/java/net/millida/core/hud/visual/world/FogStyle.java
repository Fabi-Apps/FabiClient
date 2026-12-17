/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.world;

import net.millida.core.hud.visual.Palette;

public final class FogStyle {
    public static final String SOLID = "solid";
    public static final String GRADIENT = "gradient";
    public static final String AURORA = "aurora";
    public static final String BLACK_HOLE = "blackhole";
    static final float GRADIENT_PERIOD_MS = 14000.0f;
    static final float AURORA_PERIOD_MS = 22000.0f;
    static final float HOLE_PULSE_MS = 3200.0f;
    static final float HOLE_DISTANCE = 0.55f;
    static final float START_SHARE = 0.8f;
    static final float MIN_START = 0.05f;
    static final int[] AURORA_STOPS = new int[]{-12714072, -13711105, -7578625, -41272};

    private FogStyle() {
    }

    public static String[] plus() {
        return new String[]{GRADIENT, AURORA, BLACK_HOLE};
    }

    public static int target(String style, int first, int second, long wall) {
        if (GRADIENT.equals(style)) {
            float wave = 0.5f + 0.5f * (float)Math.sin((double)((float)wall / 14000.0f) * Math.PI * 2.0);
            return Palette.lerp(first, second, wave * wave * (3.0f - 2.0f * wave));
        }
        if (AURORA.equals(style)) {
            float along = (float)(wall % 22000L) / 22000.0f * (float)AURORA_STOPS.length;
            int from = (int)along;
            float share = along - (float)from;
            share = share * share * (3.0f - 2.0f * share);
            return Palette.lerp(AURORA_STOPS[from % AURORA_STOPS.length], AURORA_STOPS[(from + 1) % AURORA_STOPS.length], share);
        }
        if (BLACK_HOLE.equals(style)) {
            float pulse = 0.5f + 0.5f * (float)Math.sin((double)((float)wall / 3200.0f) * Math.PI * 2.0);
            int rim = Palette.lerp(-16777216, second, 0.18f + 0.22f * pulse * pulse);
            return Palette.lerp(-16646138, rim, 0.6f);
        }
        return first;
    }

    public static float strength(String style, float chosen) {
        return BLACK_HOLE.equals(style) ? Math.max(chosen, 0.85f) : chosen;
    }

    public static float start(String style, float chosen) {
        if (!(GRADIENT.equals(style) || AURORA.equals(style) || BLACK_HOLE.equals(style))) {
            return 1.0f;
        }
        float kept = 1.0f - Math.max(0.0f, Math.min(1.0f, FogStyle.strength(style, chosen)));
        return Math.max(0.05f, kept * kept * 0.8f);
    }

    public static float distance(String style) {
        return BLACK_HOLE.equals(style) ? 0.55f : 1.0f;
    }
}

