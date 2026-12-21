/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.widget;

import net.minecraft.client.gui.GuiGraphics;

/** FabiClient shim for Velo's EmoteFigure (store-card dancing figure). */
public final class EmoteFigure {

    private EmoteFigure() {
    }

    public static void draw(GuiGraphics context, Object figureId, String emoteId, float x, float y, float scale, int accent) {
        // Velo Online store visual - not rendered in FabiClient.
    }
}
