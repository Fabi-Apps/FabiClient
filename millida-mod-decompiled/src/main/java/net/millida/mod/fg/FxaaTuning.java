/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

public record FxaaTuning(float edgeThreshold, float subpixelQuality) {
    public static final FxaaTuning DEFAULT = new FxaaTuning(0.125f, 0.4f);
}

