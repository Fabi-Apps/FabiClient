package com.fabiclient.mod.ui.theme;

/**
 * Tema visual portable (sin dependencias de Minecraft ni de Java moderno).
 * Portado de Velo Client (MIT) - Theme.java. Los colores van en ARGB.
 */
public final class ThemeSpec {
    private final String key;
    private final String displayName;
    private final int background;
    private final int surface;
    private final int accentStart;
    private final int accentEnd;
    private final int text;
    private final int cornerRadius;
    private final float blurIntensity;
    private final float animationSpeed;
    private final float panelOpacity;

    public ThemeSpec(String key, String displayName, int background, int surface,
                     int accentStart, int accentEnd, int text, int cornerRadius,
                     float blurIntensity, float animationSpeed, float panelOpacity) {
        this.key = key;
        this.displayName = displayName;
        this.background = background;
        this.surface = surface;
        this.accentStart = accentStart;
        this.accentEnd = accentEnd;
        this.text = text;
        this.cornerRadius = clamp(cornerRadius, 0, 16);
        this.blurIntensity = clamp(blurIntensity, 0f, 1f);
        this.animationSpeed = clamp(animationSpeed, 0f, 2f);
        this.panelOpacity = clamp(panelOpacity, 0f, 1f);
    }

    public String key() { return key; }
    public String displayName() { return displayName; }
    public int background() { return background; }
    public int surface() { return surface; }
    public int accentStart() { return accentStart; }
    public int accentEnd() { return accentEnd; }
    public int text() { return text; }
    public int cornerRadius() { return cornerRadius; }
    public float blurIntensity() { return blurIntensity; }
    public float animationSpeed() { return animationSpeed; }
    public float panelOpacity() { return panelOpacity; }

    public int surfaceWithOpacity() {
        int alpha = Math.round(panelOpacity * 255f) << 24;
        return alpha | (surface & 0x00FFFFFF);
    }

    public int onAccent() {
        double l = luminance(accentStart());
        double contrast = 1.05 / (l + 0.05);
        return contrast >= 3.0 ? 0xFFFFFFFF : 0xFF15171C;
    }

    public static double luminance(int rgb) {
        double r = linear((rgb >> 16) & 0xFF);
        double g = linear((rgb >> 8) & 0xFF);
        double b = linear(rgb & 0xFF);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linear(int channel) {
        double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    private static int clamp(int v, int min, int max) {
        return v < min ? min : (v > max ? max : v);
    }

    private static float clamp(float v, float min, float max) {
        return v < min ? min : (v > max ? max : v);
    }
}
