/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import com.fabiclient.mod.FabiClientMod;

import java.util.prefs.Preferences;

/** FabiClient shim for Velo's UiPrefs (interface sounds + title music switches). */
public final class UiPrefs {

    private static final Preferences PREFS = Preferences.userNodeForPackage(UiPrefs.class);

    private UiPrefs() {
    }

    public static boolean sounds() {
        return FabiClientMod.isSoundsEnabled();
    }

    public static void setSounds(boolean on) {
        PREFS.putBoolean("sounds", on);
    }

    public static boolean titleMusic() {
        return PREFS.getBoolean("titleMusic", false);
    }

    public static void setTitleMusic(boolean on) {
        PREFS.putBoolean("titleMusic", on);
    }
}
