/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.hud;

import net.minecraft.client.gui.GuiGraphics;

/** FabiClient shim for Velo's HUD manager (drawer preview path only). */
public final class HudManager {

    private HudManager() {
    }

    /** Renders one HUD element at its configured position. FabiClient HUD modules are drawn by their own system. */
    public static void renderScaled(GuiGraphics context, HudModule hud, int screenWidth, int screenHeight, float tickDelta) {
        try {
            HudPosition pos = hud.position();
            int scaledWidth = Math.round(hud.width() * pos.scale());
            int scaledHeight = Math.round(hud.height() * pos.scale());
            int x = pos.resolveX(screenWidth, scaledWidth);
            int y = pos.resolveY(screenHeight, scaledHeight);
            hud.render(context, x, y, tickDelta);
        } catch (RuntimeException ignored) {
        }
    }
}
