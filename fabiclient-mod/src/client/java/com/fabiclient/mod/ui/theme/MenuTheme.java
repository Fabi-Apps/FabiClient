package com.fabiclient.mod.ui.theme;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;

/**
 * Resuelve el tema y estilo activos de los menus Velo de FabiClient.
 */
public final class MenuTheme {
    private MenuTheme() {}

    public static ThemeSpec theme(FabiConfig cfg) {
        String key = cfg == null ? "fabiclient_dark" : cfg.menuTheme();
        if ("fabiclient".equalsIgnoreCase(key)) {
            return ThemeLibrary.fabiClient(cfg.accentColor());
        }
        return ThemeLibrary.byKey(key);
    }

    public static MenuStyle style(FabiConfig cfg) {
        boolean glass = cfg == null || !"solid".equalsIgnoreCase(cfg.menuStyle());
        return new MenuStyle(theme(cfg), glass);
    }

    public static MenuStyle currentStyle() {
        return style(FabiClientMod.config());
    }

    public static ThemeSpec currentTheme() {
        return theme(FabiClientMod.config());
    }
}
