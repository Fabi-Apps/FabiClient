/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import java.util.Optional;

/** FabiClient shim for Velo's WingsManager (cosmetic wings; FabiClient uses its own cosmetics). */
public final class WingsManager {

    private WingsManager() {
    }

    /** The featured store collection shape the title screen reads. */
    public static final class WingsCollection {
        public String name() {
            return "Wings, cloaks and auras";
        }
    }

    /** The featured store collection name; FabiClient has no store. */
    public static Optional<WingsCollection> featured() {
        return Optional.empty();
    }
}
