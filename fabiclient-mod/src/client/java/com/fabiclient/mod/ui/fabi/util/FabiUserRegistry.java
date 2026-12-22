/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import java.util.Set;

/** FabiClient shim for Velo's FabiUserRegistry (online Velo players; no backend). */
public final class FabiUserRegistry {

    private FabiUserRegistry() {
    }

    public static Set<String> onlineUsernames() {
        return Set.of();
    }
}
