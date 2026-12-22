/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

/** FabiClient shim for Velo's StoreClient (Velo Online store; no backend). */
public final class StoreClient {

    private StoreClient() {
    }

    /** Velo+ membership check: FabiClient has no membership, all look features stay enabled. */
    public static boolean plus() {
        return false;
    }
}
