/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import net.millida.core.hud.visual.Palette;

public final class HealthColor {
    public static final int FULL = -11151782;
    public static final int HALF = -863941;
    public static final int LOW = -1750977;

    private HealthColor() {
    }

    public static int gradient(float fraction) {
        float f = HealthColor.clamp(fraction);
        if (f >= 0.5f) {
            return Palette.lerp(-863941, -11151782, (f - 0.5f) * 2.0f);
        }
        return Palette.lerp(-1750977, -863941, f * 2.0f);
    }

    public static float clamp(float fraction) {
        if (fraction != fraction) {
            return 0.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, fraction));
    }
}

