/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import net.millida.mod.fg.ColorGradeParams;
import net.millida.mod.fg.FgConfig;

public final class ColorGrader {
    private static final ColorGradeParams FANTASY = ColorGradeParams.simple(1.15f, 0.97f, 0.03f, 1.05f, 1.02f, 0.95f);
    private static final ColorGradeParams REALISTIC = ColorGradeParams.simple(0.92f, 1.12f, 0.0f, 0.97f, 0.99f, 1.05f);
    private static final ColorGradeParams CINEMATIC = new ColorGradeParams(0.95f, 1.08f, 0.0f, 1.0f, 1.0f, 1.0f, -0.05f, 0.02f, 0.08f, 0.3f, 0.05f, 0.02f, -0.03f, 0.35f, 0.0f, 1.0f);
    private static final ColorGradeParams NEON = new ColorGradeParams(1.2f, 1.05f, 0.0f, 1.0f, 1.0f, 1.0f, 0.1f, 0.0f, 0.2f, 0.0f, 0.0f, 0.2f, 0.2f, 0.0f, 0.35f, 0.55f);
    private static final ColorGradeParams NIGHT = new ColorGradeParams(1.08f, 0.98f, 0.0f, 1.0f, 1.0f, 1.0f, 0.05f, 0.055f, 0.07f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f);
    private static final ColorGradeParams WARM = new ColorGradeParams(1.06f, 1.04f, 0.0f, 1.05f, 1.0f, 0.94f, 0.0f, 0.0f, 0.0f, 0.12f, 0.03f, 0.015f, 0.0f, 0.15f, 0.0f, 1.0f);

    private ColorGrader() {
    }

    public static ColorGradeParams paramsFor(FgConfig.ColorGradingPreset preset) {
        return switch (preset) {
            case FgConfig.ColorGradingPreset.FANTASY -> FANTASY;
            case FgConfig.ColorGradingPreset.REALISTIC -> REALISTIC;
            case FgConfig.ColorGradingPreset.CINEMATIC -> CINEMATIC;
            case FgConfig.ColorGradingPreset.NEON -> NEON;
            case FgConfig.ColorGradingPreset.NIGHT -> NIGHT;
            case FgConfig.ColorGradingPreset.WARM -> WARM;
            default -> ColorGradeParams.IDENTITY;
        };
    }
}

