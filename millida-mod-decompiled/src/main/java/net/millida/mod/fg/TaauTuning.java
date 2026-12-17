/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

public record TaauTuning(int kernelShape, float kernelWidth, float accumStrength, float clampGammaStatic, float clampGammaMotion, float motionFullPx, boolean dither, float clampFloor, boolean adaptiveTrust, float motionAccumScale, boolean errorFeedback, boolean disocclusion, float shadingChange, boolean entityMotion, float coverageReactive) {
    public static final TaauTuning DEFAULT = new TaauTuning(2, 1.13f, 4.0f, 1.5f, 0.75f, 1.0f, true, 0.25f, true, 0.4f, true, true, 0.5f, true, 0.0f);

    public boolean needsGeometryHistory() {
        return this.disocclusion || this.shadingChange > 0.0f || this.coverageReactive > 0.0f;
    }
}

