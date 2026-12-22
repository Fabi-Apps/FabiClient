/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

/** FabiClient shim for Velo's NameStyles (custom name fonts; FabiClient has none). */
public final class NameStyles {

    private NameStyles() {
    }

    /** The font id (namespace:path) a name marker maps to, or null. */
    public static String markerFont(String path) {
        return null;
    }

    public static boolean isNameTagMarker(String path) {
        return false;
    }
}
