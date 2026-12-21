/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

import java.util.List;
import java.util.Optional;

/** FabiClient shim for Velo's profile manager (single implicit profile). */
public final class VeloProfileManager {

    private VeloProfileManager() {
    }

    public static String activeName() {
        return "default";
    }

    public static List<String> listProfileNames() {
        return List.of("default");
    }

    public static Optional<String> loadByName(String name) {
        return "default".equals(name) ? Optional.of("default") : Optional.empty();
    }

    public static void setActiveName(String name) {
    }
}
