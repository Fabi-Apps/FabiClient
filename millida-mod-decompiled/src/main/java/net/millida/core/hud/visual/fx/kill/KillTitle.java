/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import net.millida.core.hud.visual.fx.FxEase;

public final class KillTitle {
    static final long HOLD_MS = 1900L;
    static final long IN_MS = 180L;
    static final long OUT_MS = 420L;
    private static final float RISE = 8.0f;
    private static String style = "";
    private static int color;
    private static long shownAt;

    private KillTitle() {
    }

    public static void show(String shownStyle, int argb, long wall) {
        style = shownStyle == null ? "" : shownStyle;
        color = argb;
        shownAt = wall;
    }

    public static String style() {
        return style;
    }

    public static int color() {
        return color;
    }

    public static long shownAt() {
        return shownAt;
    }

    public static float alpha(long age) {
        if (age < 0L || age >= 1900L) {
            return 0.0f;
        }
        if (age < 180L) {
            return (float)age / 180.0f;
        }
        return Math.min(1.0f, (float)(1900L - age) / 420.0f);
    }

    public static float lift(long age) {
        return 8.0f * (1.0f - FxEase.outCubic(FxEase.clamp((float)age / 180.0f)));
    }

    public static float line(long age) {
        return FxEase.outCubic(FxEase.clamp((float)age / 360.0f));
    }

    static {
        shownAt = -4611686018427387904L;
    }
}

