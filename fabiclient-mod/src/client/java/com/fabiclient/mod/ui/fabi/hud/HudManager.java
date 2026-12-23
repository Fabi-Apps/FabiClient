/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.hud;

import net.minecraft.client.gui.GuiGraphics;

/** FabiClient shim for Velo's HUD manager (drawer preview path only). */
public final class HudManager {

    private HudManager() {
    }

    /** Renders one HUD element at its configured position. FabiClient HUD modules are drawn by their own system. */
    public static void renderScaled(GuiGraphics context, HudModule hud, int screenWidth, int screenHeight, float tickDelta) {
        try {
            HudPosition pos = hud.position();
            int x;
            int y;
            if (hud instanceof com.fabiclient.mod.ui.fabi.compat.FabiModulesBridge.HudAdapter ha) {
                x = Math.round(ha.fabi().normX() * screenWidth);
                y = Math.round(ha.fabi().normY() * screenHeight);
            } else {
                int scaledWidth = Math.round(hud.width() * pos.scale());
                int scaledHeight = Math.round(hud.height() * pos.scale());
                x = pos.resolveX(screenWidth, scaledWidth);
                y = pos.resolveY(screenHeight, scaledHeight);
            }
            hud.render(context, x, y, tickDelta);
        } catch (RuntimeException ignored) {
        }
    }
}
