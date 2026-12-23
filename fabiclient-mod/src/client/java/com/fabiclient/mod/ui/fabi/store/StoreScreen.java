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
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Pantalla informativa de la tienda de cosméticos de FabiClient.
 */
public final class StoreScreen extends Screen {

    private final Screen parent;

    public StoreScreen(Screen parent) {
        super(Component.literal("Tienda"));
        this.parent = parent;
    }

    public static void showEmotes() {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        if (mc != null) {
            mc.setScreen(new WardrobeScreen(mc.screen));
        }
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int w = 320;
        int h = 116;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;
        FabiDraw.fillRounded(context, x, y, w, h, FabiStyle.RADIUS_WINDOW, FabiStyle.window());
        FabiDraw.strokeRounded(context, x, y, w, h, FabiStyle.RADIUS_WINDOW, 1f, FabiStyle.border());
        context.drawCenteredString(this.font, "Tienda de cosméticos", x + w / 2, y + 16, FabiStyle.text());
        context.drawCenteredString(this.font, "El catálogo de cosméticos de FabiClient se gestiona", x + w / 2, y + 40, FabiStyle.textMuted());
        context.drawCenteredString(this.font, "desde tu Armario y el launcher oficial.", x + w / 2, y + 52, FabiStyle.textMuted());

        int bw = 110;
        int bh = 22;
        int bx = x + (w - bw) / 2;
        int by = y + h - 34;
        boolean hov = mouseX >= bx && mouseX < bx + bw && mouseY >= by && mouseY < by + bh;
        FabiDraw.fillRounded(context, bx, by, bw, bh, 6, hov ? 0x30FFFFFF : 0x1AFFFFFF);
        FabiDraw.strokeRounded(context, bx, by, bw, bh, 6, 1f, FabiStyle.border());
        context.drawCenteredString(this.font, "Volver", bx + bw / 2, by + 7, FabiStyle.text());
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent evt, boolean doubled) {
        int w = 320;
        int h = 116;
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;
        int bw = 110;
        int bh = 22;
        int bx = x + (w - bw) / 2;
        int by = y + h - 34;
        if (evt.button() == 0 && evt.x() >= bx && evt.x() < bx + bw && evt.y() >= by && evt.y() < by + bh) {
            onClose();
            return true;
        }
        return super.mouseClicked(evt, doubled);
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
