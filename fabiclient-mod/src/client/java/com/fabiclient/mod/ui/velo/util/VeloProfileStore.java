/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

/** FabiClient shim for Velo's profile store (single implicit profile). */
public final class VeloProfileStore {

    private VeloProfileStore() {
    }

    public static void saveActive() {
        com.fabiclient.mod.FabiClientMod.saveConfig();
    }

    public static void applyToLive(String profile) {
    }
}
