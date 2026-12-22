/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import java.util.List;

/** FabiClient shim for Velo's EmoteCatalog store listing (no store backend). */
public final class EmoteCatalog {

    /** Store emote shape read by the ported title screen store card. */
    public record EmoteInfo(String id, int accent, String name) {
    }

    private EmoteCatalog() {
    }

    public static List<EmoteInfo> forSale() {
        return List.of();
    }
}
