/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.hud;

/**
 * FabiClient build of Velo's HudAutoLayout: auto-stacking layout for HUD elements.
 * FabiClient HUD modules position themselves, so this is a no-op shim that keeps the
 * drawer's calls compiling.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class HudAutoLayout {

    private HudAutoLayout() {
    }

    public static void update(int screenWidth, int screenHeight) {
    }
}
