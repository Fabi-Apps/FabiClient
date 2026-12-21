/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

/** FabiClient shim for Velo's devbuild AccountSwitcher (single account). */
public final class AccountSwitcher {

    private AccountSwitcher() {
    }

    /** Velo toggles its account menu; FabiClient has one account, so nothing to open. */
    public static boolean toggle() {
        return false;
    }
}
