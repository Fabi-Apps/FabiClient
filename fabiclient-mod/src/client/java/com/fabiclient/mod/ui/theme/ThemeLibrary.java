package com.fabiclient.mod.ui.theme;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Presets de tema portados de Velo Client (ThemePresets.java, MIT) mas un preset FabiClient.
 */
public final class ThemeLibrary {
    private static final Map<String, ThemeSpec> THEMES;

    static {
        Map<String, ThemeSpec> map = new LinkedHashMap<>();
        register(map, new ThemeSpec("fabiclient_dark", "FabiClient Dark",
                0xF00F0A0A, 0xE01E1212, 0xFFFF4444, 0xFFB71C1C, 0xFFFFFFFF,
                8, 0.6f, 1.0f, 0.85f));
        register(map, new ThemeSpec("midnight", "Midnight",
                0xF0000010, 0xE0101025, 0xFF3B5BFF, 0xFF7A5CFF, 0xFFE8E8FF,
                6, 0.5f, 1.0f, 0.85f));
        register(map, new ThemeSpec("nord", "Nord",
                0xF02E3440, 0xE03B4252, 0xFF88C0D0, 0xFF81A1C1, 0xFFECEFF4,
                6, 0.4f, 1.0f, 0.85f));
        register(map, new ThemeSpec("monochrome", "Monochrome",
                0xF0111111, 0xE01E1E1E, 0xFFBBBBBB, 0xFFFFFFFF, 0xFFFFFFFF,
                4, 0.3f, 0.8f, 0.85f));
        register(map, new ThemeSpec("emerald", "Emerald",
                0xF0071311, 0xE00F2420, 0xFF2ECC71, 0xFF13A08A, 0xFFE6FFF2,
                8, 0.5f, 1.0f, 0.85f));
        register(map, new ThemeSpec("sunset", "Sunset",
                0xF0150A10, 0xE0281520, 0xFFFF8040, 0xFFE0457B, 0xFFF0E8,
                8, 0.5f, 1.0f, 0.85f));
        THEMES = Collections.unmodifiableMap(map);
    }

    private ThemeLibrary() {}

    private static void register(Map<String, ThemeSpec> map, ThemeSpec spec) {
        map.put(spec.key(), spec);
    }

    public static ThemeSpec byKey(String key) {
        if (key == null || key.isBlank()) return THEMES.get("fabiclient_dark");
        String normalized = key.trim().toLowerCase();
        ThemeSpec spec = THEMES.get(normalized);
        return spec != null ? spec : THEMES.get("fabiclient_dark");
    }

    /** Tema FabiClient derivado del acento configurado por el usuario. */
    public static ThemeSpec fabiClient(int accentColor) {
        int accent = accentColor | 0xFF000000;
        int hi = mix(accent, 0xFFFFFFFF, 0.20f);
        int lo = mix(accent, 0xFF000000, 0.42f);
        return new ThemeSpec("fabiclient", "FabiClient",
                0xF0070A08, 0xE0121714, accent, lo, 0xFFF4F7F5,
                8, 0.55f, 1.0f, 0.85f);
    }

    public static Map<String, ThemeSpec> all() {
        return THEMES;
    }

    public static int mix(int a, int b, float t) {
        t = clamp01(t);
        int aa = (a >>> 24) & 0xFF;
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        int ra = Math.round(aa + (ba - aa) * t);
        int rr = Math.round(ar + (br - ar) * t);
        int rg = Math.round(ag + (bg - ag) * t);
        int rb = Math.round(ab + (bb - ab) * t);
        return (ra << 24) | (rr << 16) | (rg << 8) | rb;
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }
}
