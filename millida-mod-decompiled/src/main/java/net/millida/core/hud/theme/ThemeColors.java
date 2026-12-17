/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.theme;

import net.millida.core.hud.theme.ModernTheme;

public final class ThemeColors {
    public final int scrim;
    public final int window;
    public final int windowEdge;
    public final int card;
    public final int cardHover;
    public final int cardOn;
    public final int cardEdge;
    public final int cardEdgeOn;
    public final int inset;
    public final int fg;
    public final int fgDim;
    public final int fgMuted;
    public final int accent;
    public final int accentSoft;
    public final int onAccent;
    public final int knobOn;
    public final int trackOff;
    public final int knobOff;
    public final int plate;
    public final int plateEdge;
    public final int grid;
    public final int background;

    private ThemeColors(Builder from) {
        this.scrim = from.scrim;
        this.window = from.window;
        this.windowEdge = from.windowEdge;
        this.card = from.card;
        this.cardHover = from.cardHover;
        this.cardOn = from.cardOn;
        this.cardEdge = from.cardEdge;
        this.cardEdgeOn = from.cardEdgeOn;
        this.inset = from.inset;
        this.fg = from.fg;
        this.fgDim = from.fgDim;
        this.fgMuted = from.fgMuted;
        this.accent = from.accent;
        this.accentSoft = from.accentSoft;
        this.onAccent = from.onAccent;
        this.knobOn = from.knobOn;
        this.trackOff = from.trackOff;
        this.knobOff = from.knobOff;
        this.plate = from.plate;
        this.plateEdge = from.plateEdge;
        this.grid = from.grid;
        this.background = from.background;
    }

    public static Builder modern() {
        Builder base = new Builder();
        base.scrim = -1341716727;
        base.window = -15987696;
        base.windowEdge = 0x14FFFFFF;
        base.card = -15592937;
        base.cardHover = -15329764;
        base.cardOn = -15395811;
        base.cardEdge = 0xDFFFFFF;
        base.cardEdgeOn = 0x1AFFFFFF;
        base.inset = -15790316;
        base.fg = -855305;
        base.fgDim = -7697767;
        base.fgMuted = -11842728;
        base.accent = -10566067;
        base.accentSoft = -8660885;
        base.onAccent = -16375794;
        base.knobOn = -720910;
        base.trackOff = -14671830;
        base.knobOff = -11908520;
        base.plate = -670299120;
        base.plateEdge = 0x12FFFFFF;
        base.grid = 0xCFFFFFF;
        base.background = -15987696;
        return base;
    }

    public Builder edit() {
        Builder copy = new Builder();
        copy.scrim = this.scrim;
        copy.window = this.window;
        copy.windowEdge = this.windowEdge;
        copy.card = this.card;
        copy.cardHover = this.cardHover;
        copy.cardOn = this.cardOn;
        copy.cardEdge = this.cardEdge;
        copy.cardEdgeOn = this.cardEdgeOn;
        copy.inset = this.inset;
        copy.fg = this.fg;
        copy.fgDim = this.fgDim;
        copy.fgMuted = this.fgMuted;
        copy.accent = this.accent;
        copy.accentSoft = this.accentSoft;
        copy.onAccent = this.onAccent;
        copy.knobOn = this.knobOn;
        copy.trackOff = this.trackOff;
        copy.knobOff = this.knobOff;
        copy.plate = this.plate;
        copy.plateEdge = this.plateEdge;
        copy.grid = this.grid;
        copy.background = this.background;
        return copy;
    }

    public ThemeColors withAccent(int argb) {
        return this.edit().accent(argb).build();
    }

    public int accentAlpha(int alpha) {
        return Math.max(0, Math.min(255, alpha)) << 24 | this.accent & 0xFFFFFF;
    }

    static int lighter(int argb, float amount) {
        return ModernTheme.mix(argb | 0xFF000000, -1, amount);
    }

    static int luminance(int argb) {
        int r = argb >> 16 & 0xFF;
        int g = argb >> 8 & 0xFF;
        int b = argb & 0xFF;
        return (r * 299 + g * 587 + b * 114) / 1000;
    }

    static int readableOn(int argb) {
        return ThemeColors.luminance(argb) > 150 ? ModernTheme.mix(argb | 0xFF000000, -16777216, 0.82f) : -1;
    }

    public static final class Builder {
        int scrim;
        int window;
        int windowEdge;
        int card;
        int cardHover;
        int cardOn;
        int cardEdge;
        int cardEdgeOn;
        int inset;
        int fg;
        int fgDim;
        int fgMuted;
        int accent;
        int accentSoft;
        int onAccent;
        int knobOn;
        int trackOff;
        int knobOff;
        int plate;
        int plateEdge;
        int grid;
        int background;

        private Builder() {
        }

        public Builder accent(int argb) {
            this.accent = argb | 0xFF000000;
            this.accentSoft = ThemeColors.lighter(this.accent, 0.22f);
            this.onAccent = ThemeColors.readableOn(this.accent);
            this.knobOn = ModernTheme.mix(this.accent, -1, 0.9f);
            return this;
        }

        public ThemeColors build() {
            return new ThemeColors(this);
        }
    }
}

