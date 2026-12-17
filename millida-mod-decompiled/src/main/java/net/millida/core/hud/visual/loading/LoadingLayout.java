/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

final class LoadingLayout {
    static final float BAR_LENGTH = 0.62f;
    final float centreX;
    final float centreY;
    final float logoHeight;
    final float logoWidth;
    final float barY;
    final float barLength;
    final float barThickness;

    private LoadingLayout(int width, int height) {
        this.centreX = (int)((double)width * 0.5);
        this.centreY = (int)((double)height * 0.5);
        this.logoHeight = (float)(Math.min((double)width * 0.75, (double)height) * 0.25);
        this.logoWidth = this.logoHeight * 4.0f;
        this.barY = (int)((double)height * 0.8325);
        this.barLength = this.logoWidth * 0.62f;
        this.barThickness = Math.max(2.0f, Math.min(4.0f, (float)Math.round(this.logoHeight * 0.06f)));
    }

    static LoadingLayout of(int width, int height) {
        return new LoadingLayout(Math.max(1, width), Math.max(1, height));
    }
}

