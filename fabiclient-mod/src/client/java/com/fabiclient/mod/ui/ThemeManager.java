package com.fabiclient.mod.ui;

import com.fabiclient.mod.core.FabiConfig;

public final class ThemeManager {
    public static final int[] ACCENTS = {
        0xFF5EC46D, // Esmeralda FabiClient
        0xFF3FA9F5, // Azul cielo
        0xFF8B5CF6, // Violeta neón
        0xFFFF3E85, // Rosa carmesí
        0xFFFF7A45, // Ámbar naranja
        0xFFFFC53D, // Oro solar
        0xFF2DD4BF, // Turquesa cian
        0xFFE4E7EC  // Platino claro
    };

    public record Palette(
        boolean pixel,
        float cornerRadius,
        int accent,
        int accentHi,
        int accentLo,
        int accentEdge,
        int accentHover,
        int onAccent,
        int windowBg,
        int panelBg,
        int cardBg,
        int cardHover,
        int border,
        int text,
        int muted,
        int switchOff
    ) {}

    private ThemeManager() {}

    public static Palette current(FabiConfig config) {
        boolean pixel = "pixel".equalsIgnoreCase(config.themeId());
        int accent = config.accentColor() | 0xFF000000;
        float cornerScale = Math.max(0f, Math.min(2.0f, config.cornerScale() / 100f));
        float baseRadius = pixel ? 0f : 7f * cornerScale;

        int accentHi = mix(accent, 0xFFFFFFFF, 0.25f);
        int accentLo = mix(accent, 0xFF000000, 0.35f);
        int accentEdge = mix(accent, 0xFF000000, 0.50f);
        int accentHover = mix(accent, 0xFFFFFFFF, 0.14f);
        int onAccent = luminance(accent) > 0.56f ? 0xFF0E1318 : 0xFFF7FAFC;

        return new Palette(
            pixel,
            baseRadius,
            accent,
            accentHi,
            accentLo,
            accentEdge,
            accentHover,
            onAccent,
            pixel ? 0xEE101216 : 0xE6111419,
            pixel ? 0xF0171A20 : 0xE6171B22,
            pixel ? 0xFF1E222A : 0xD91E232C,
            pixel ? 0xFF272C37 : 0xE6262C37,
            pixel ? 0xFF333946 : 0x4DFFFFFF,
            0xFFF1F4F8,
            0xFF949DAD,
            0xFF2D333E
        );
    }

    public static int mix(int a, int b, float t) {
        float k = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 0xFF, ar = (a >>> 16) & 0xFF, ag = (a >>> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >>> 16) & 0xFF, bg = (b >>> 8) & 0xFF, bb = b & 0xFF;
        int oa = Math.round(aa + (ba - aa) * k);
        int or = Math.round(ar + (br - ar) * k);
        int og = Math.round(ag + (bg - ag) * k);
        int ob = Math.round(ab + (bb - ab) * k);
        return (oa << 24) | (or << 16) | (og << 8) | ob;
    }

    public static int withAlpha(int argb, float alpha) {
        int a = Math.max(0, Math.min(255, Math.round(((argb >>> 24) & 0xFF) * alpha)));
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    public static float luminance(int argb) {
        float r = ((argb >>> 16) & 0xFF) / 255f;
        float g = ((argb >>> 8) & 0xFF) / 255f;
        float b = (argb & 0xFF) / 255f;
        return 0.2126f * r + 0.7152f * g + 0.0722f * b;
    }
}
