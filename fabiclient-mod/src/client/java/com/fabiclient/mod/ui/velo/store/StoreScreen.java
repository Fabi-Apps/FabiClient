/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.store;

import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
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
        VeloDraw.fillRounded(context, x, y, w, 88, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(context, x, y, w, 88, VeloStyle.RADIUS_WINDOW, 1, VeloStyle.border());
        context.drawCenteredString(this.font, "Store", x + w / 2, y + 14, VeloStyle.text());
        context.drawCenteredString(this.font, "La tienda de cosméticos es una función", x + w / 2, y + 36, VeloStyle.textMuted());
        context.drawCenteredString(this.font, "de Velo Online. FabiClient usa su propio", x + w / 2, y + 48, VeloStyle.textMuted());
        context.drawCenteredString(this.font, "catálogo de cosméticos.", x + w / 2, y + 60, VeloStyle.textMuted());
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
