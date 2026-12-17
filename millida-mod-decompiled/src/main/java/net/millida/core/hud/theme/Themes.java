/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.theme;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.theme.ModernTheme;
import net.millida.core.hud.theme.PixelTheme;
import net.millida.core.hud.theme.Theme;

public final class Themes {
    public static final int OWN_ACCENT = 0;
    public static final int CORNERS_MIN = 0;
    public static final int CORNERS_MAX = 200;
    public static final int CORNERS_STEP = 10;
    public static final int CORNERS_DEFAULT = 100;
    public static final int[] ACCENTS = new int[]{-10566067, -12604939, -7643914, -49499, -34235, -15043, -13773633, -1644822};
    private static final Map<String, Theme> KNOWN = new LinkedHashMap<String, Theme>();
    private static final Theme FALLBACK = new PixelTheme();
    private static volatile int accentOverride = 0;
    private static volatile float cornerScale = 1.0f;

    private Themes() {
    }

    public static synchronized void register(Theme theme) {
        if (theme != null && theme.id() != null) {
            KNOWN.put(theme.id(), theme);
        }
    }

    public static synchronized Theme get(String id) {
        Theme theme = id == null ? null : KNOWN.get(id);
        return theme == null ? FALLBACK : theme;
    }

    public static synchronized boolean known(String id) {
        return id != null && KNOWN.containsKey(id);
    }

    public static synchronized List<Theme> all() {
        return Collections.unmodifiableList(new ArrayList<Theme>(KNOWN.values()));
    }

    public static String fallbackId() {
        return FALLBACK.id();
    }

    public static int accent(int argb) {
        return argb == 0 ? 0 : argb | 0xFF000000;
    }

    public static int corners(int percent) {
        int stepped = Math.round((float)percent / 10.0f) * 10;
        return Math.max(0, Math.min(200, stepped));
    }

    public static void tune(int accent, int corners) {
        accentOverride = Themes.accent(accent);
        cornerScale = (float)Themes.corners(corners) / 100.0f;
    }

    public static int accentOverride() {
        return accentOverride;
    }

    public static float cornerScale() {
        return cornerScale;
    }

    static {
        Themes.register(FALLBACK);
        Themes.register(new ModernTheme());
    }
}

