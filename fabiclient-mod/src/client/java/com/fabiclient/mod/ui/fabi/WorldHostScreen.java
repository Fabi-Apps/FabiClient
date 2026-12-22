/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi;

import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** FabiClient replacement for Velo's WorldHostScreen / Discover (no world hosting backend). */
public final class WorldHostScreen extends Screen {

    private final Screen parent;

    public WorldHostScreen(Screen parent) {
        super(Component.literal("Discover"));
        this.parent = parent;
    }

    public static Screen discover(Screen parent) {
        return new WorldHostScreen(parent);
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int w = 320;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 40;
        FabiDraw.fillRounded(context, x, y, w, 80, FabiStyle.RADIUS_WINDOW, FabiStyle.window());
        FabiDraw.strokeRounded(context, x, y, w, 80, FabiStyle.RADIUS_WINDOW, 1, FabiStyle.border());
        context.drawCenteredString(this.font, "Discover", x + w / 2, y + 14, FabiStyle.text());
        context.drawCenteredString(this.font, "El descubrimiento de servidores y world hosting", x + w / 2, y + 36, FabiStyle.textMuted());
        context.drawCenteredString(this.font, "llegan en una futura version de FabiClient.", x + w / 2, y + 48, FabiStyle.textMuted());
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
