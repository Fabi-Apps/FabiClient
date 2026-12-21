package com.fabiclient.mod.ui.theme;

/**
 * Tokens de estilo calculados a partir de un ThemeSpec (portable, sin Minecraft).
 * Portado de MenuStyle.java / GlassPanel.java de Velo Client (MIT).
 */
public final class MenuStyle {
    public static final int RADIUS_WINDOW = 10;
    public static final int RADIUS_CARD = 8;
    public static final int RADIUS_CONTROL = 6;

    private final ThemeSpec theme;
    private final boolean glass;

    public MenuStyle(ThemeSpec theme, boolean glass) {
        this.theme = theme == null ? ThemeLibrary.byKey("fabiclient_dark") : theme;
        this.glass = glass;
    }

    public ThemeSpec theme() { return theme; }
    public boolean glass() { return glass; }

    public int base() {
        return ThemeLibrary.mix(0xFF0C0A0A, theme.surface() | 0xFF000000, 0.06f);
    }

    public int window() { return theme.surfaceWithOpacity(); }
    public int background() { return theme.background(); }

    public int card() {
        return glass ? 0x14FFFFFF : over(ThemeLibrary.mix(base(), 0xFFFFFFFF, 0.045f));
    }

    public int cardHover() {
        return glass ? 0x24FFFFFF : over(ThemeLibrary.mix(base(), 0xFFFFFFFF, 0.085f));
    }

    public int sunken() {
        return glass ? 0x38000000 : over(ThemeLibrary.mix(base(), 0xFF000000, 0.35f));
    }

    public int border() {
        return glass ? 0x1CFFFFFF : withAlpha(theme.text(), 0x1C);
    }

    public int borderStrong() {
        return glass ? 0x38FFFFFF : withAlpha(theme.text(), 0x30);
    }

    public int text() { return theme.text() | 0xFF000000; }
    public int textMuted() { return withAlpha(text(), 0x9C); }
    public int textFaint() { return withAlpha(text(), 0x66); }
    public int accent() { return theme.accentStart() | 0xFF000000; }
    public int accentEnd() { return theme.accentEnd() | 0xFF000000; }
    public int onAccent() { return theme.onAccent(); }

    public int accentHover() {
        return ThemeLibrary.mix(accent(), 0xFFFFFFFF, 0.14f);
    }

    public int accentSoft(float amount) {
        return ThemeLibrary.mix(card(), accent(), amount);
    }

    public int accentGlow(int alpha) {
        return withAlpha(accent(), alpha);
    }

    public int over(int opaque) {
        int minAlpha = Math.max(0xD8, (theme.surface() >>> 24) & 0xFF);
        int alpha = Math.max(minAlpha, (opaque >>> 24) & 0xFF);
        return (alpha << 24) | (opaque & 0x00FFFFFF);
    }

    public static int withAlpha(int argb, int alpha) {
        int a = alpha < 0 ? 0 : (alpha > 255 ? 255 : alpha);
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    public static int lerpArgb(int a, int b, float t) {
        return ThemeLibrary.mix(a, b, t);
    }
}
