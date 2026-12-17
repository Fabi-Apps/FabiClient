/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.Palette;

public final class FxColor {
    public static final String SOLID = "solid";
    public static final String GRADIENT = "gradient";
    public static final String CHROMA = "chroma";

    private FxColor() {
    }

    public static int pick(String mode, int first, int second, float t, long now) {
        return Palette.pick(mode, first, second, t, now);
    }

    public static int lerp(int from, int to, float t) {
        return from == to ? from : Palette.lerp(from, to, t);
    }

    public static int hot(int argb, float share) {
        return Palette.lerp(argb, -1, share);
    }

    public static float red(int argb) {
        return (float)(argb >> 16 & 0xFF) / 255.0f;
    }

    public static float green(int argb) {
        return (float)(argb >> 8 & 0xFF) / 255.0f;
    }

    public static float blue(int argb) {
        return (float)(argb & 0xFF) / 255.0f;
    }
}

