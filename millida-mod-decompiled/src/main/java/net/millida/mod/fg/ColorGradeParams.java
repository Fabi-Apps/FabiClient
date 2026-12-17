/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

public record ColorGradeParams(float saturation, float contrast, float brightness, float tintR, float tintG, float tintB, float shadowTintR, float shadowTintG, float shadowTintB, float sCurve, float highlightTintR, float highlightTintG, float highlightTintB, float filmic, float glowStrength, float glowThreshold) {
    public static final ColorGradeParams IDENTITY = ColorGradeParams.simple(1.0f, 1.0f, 0.0f, 1.0f, 1.0f, 1.0f);

    public static ColorGradeParams simple(float saturation, float contrast, float brightness, float tintR, float tintG, float tintB) {
        return new ColorGradeParams(saturation, contrast, brightness, tintR, tintG, tintB, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f);
    }
}

