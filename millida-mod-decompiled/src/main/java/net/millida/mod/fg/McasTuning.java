/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

public record McasTuning(float edgeLow, float edgeHigh, float edgeSuppression, float noiseLow, float noiseHigh, float noiseSuppression) {
    public static final McasTuning DEFAULT = new McasTuning(0.08f, 0.35f, 0.9f, 0.01f, 0.06f, 0.85f);
}

