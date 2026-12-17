/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.MenuLook;

final class MenuPalette {
    static final MenuPalette BASE;
    int accent = -10566067;
    int accentHi = -7938954;
    int accentLo = -12939474;
    int accentEdge = -13665756;
    int accentHover = -9382561;
    int onAccent = -16375794;
    int switchOn = -13996512;
    int onRing = -12613068;
    int onRingHover = -11557821;
    String key = "";
    private static volatile MenuPalette cached;

    MenuPalette() {
    }

    static MenuPalette of(Theme theme) {
        if (theme == null) {
            return BASE;
        }
        String key = theme.id() + ":" + Integer.toHexString(theme.accentColor());
        MenuPalette read = cached;
        if (key.equals(read.key)) {
            return read;
        }
        read = MenuPalette.build(theme);
        read.key = key;
        cached = read;
        return read;
    }

    static MenuPalette build(Theme theme) {
        MenuPalette out = new MenuPalette();
        int accent = theme.accentColor() | 0xFF000000;
        if (accent != -10566067) {
            out.accent = accent;
            out.accentHi = MenuLook.mix(accent, -1, 0.28f);
            out.accentLo = MenuLook.mix(accent, -16777216, 0.38f);
            out.accentEdge = MenuLook.mix(accent, -16777216, 0.5f);
            out.accentHover = MenuLook.mix(accent, -1, 0.12f);
            out.onAccent = theme.onAccentColor() | 0xFF000000;
            out.switchOn = MenuLook.mix(accent, -16777216, 0.55f);
            out.onRing = MenuLook.mix(accent, -16777216, 0.33f);
            out.onRingHover = MenuLook.mix(accent, -16777216, 0.2f);
        }
        return out;
    }

    static {
        cached = BASE = new MenuPalette();
    }
}

