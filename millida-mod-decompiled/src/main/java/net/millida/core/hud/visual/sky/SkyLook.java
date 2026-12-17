/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

import net.millida.core.hud.visual.sky.SkyFigures;
import net.millida.core.hud.visual.sky.SkyTone;

public final class SkyLook {
    public static final String NEBULA = "nebula";
    public static final String AURORA = "aurora";
    public static final String VORTEX = "vortex";
    public static final String GALAXY = "galaxy";
    public static final String CLOUDS = "clouds";
    public static final String GRADIENT = "gradient";
    public String style = "nebula";
    public int base = -4748033;
    public int accent = -10566401;
    public float strength = 0.7f;
    public float speed = 0.4f;
    public int stars = 450;
    public boolean meteors = true;
    public float dayKeep = 0.3f;
    public float night = 1.0f;
    public SkyFigures figures;
    public boolean friendStars;
    final float[] baseRgb = new float[3];
    final float[] accentRgb = new float[3];
    final float[] deepRgb = new float[3];

    public SkyLook colors(int baseArgb, int accentArgb) {
        this.base = baseArgb;
        this.accent = accentArgb;
        SkyLook.unpack(baseArgb, this.baseRgb);
        SkyLook.unpack(accentArgb, this.accentRgb);
        SkyLook.unpack(SkyTone.deep(baseArgb), this.deepRgb);
        return this;
    }

    public float brightness() {
        return this.strength * (this.dayKeep + (1.0f - this.dayKeep) * this.night);
    }

    static void unpack(int argb, float[] out) {
        out[0] = (float)(argb >> 16 & 0xFF) / 255.0f;
        out[1] = (float)(argb >> 8 & 0xFF) / 255.0f;
        out[2] = (float)(argb & 0xFF) / 255.0f;
    }
}

