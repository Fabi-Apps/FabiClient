/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.store;

import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * FabiClient replacement for Velo's StoreScreen: the ported title/pause menus keep their
 * Store buttons, and this screen explains that the store is a Velo Online feature.
 */
public final class StoreScreen extends Screen {

    private final Screen parent;

    public StoreScreen(Screen parent) {
        super(Component.literal("Store"));
        this.parent = parent;
    }

    public static void showEmotes() {
        // Velo Online feature - not available in FabiClient.
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int w = 320;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 44;
        FabiDraw.fillRounded(context, x, y, w, 88, FabiStyle.RADIUS_WINDOW, FabiStyle.window());
        FabiDraw.strokeRounded(context, x, y, w, 88, FabiStyle.RADIUS_WINDOW, 1, FabiStyle.border());
        context.drawCenteredString(this.font, "Store", x + w / 2, y + 14, FabiStyle.text());
        context.drawCenteredString(this.font, "La tienda de cosméticos es una función", x + w / 2, y + 36, FabiStyle.textMuted());
        context.drawCenteredString(this.font, "de Velo Online. FabiClient usa su propio", x + w / 2, y + 48, FabiStyle.textMuted());
        context.drawCenteredString(this.font, "catálogo de cosméticos.", x + w / 2, y + 60, FabiStyle.textMuted());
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
