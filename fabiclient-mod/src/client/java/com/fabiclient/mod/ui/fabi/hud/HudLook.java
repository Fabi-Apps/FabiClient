/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.hud;

import net.minecraft.network.chat.Component;

/** FabiClient shim for Velo's HudLook (only the dropdown preview path is used). */
public final class HudLook {

    private HudLook() {
    }

    public static Component preview(String font, String fallback) {
        return Component.literal(fallback == null ? font : fallback);
    }
}
