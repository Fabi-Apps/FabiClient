/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo;

import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** FabiClient replacement for Velo's FriendsScreen (no social backend yet). */
public final class FriendsScreen extends Screen {

    private final Screen parent;

    public FriendsScreen(Screen parent) {
        super(Component.literal("Friends"));
        this.parent = parent;
    }

    public static void openParty() {
        net.minecraft.client.Minecraft.getInstance().setScreen(new FriendsScreen(null));
    }

    public static void openChat(String uuid) {
        net.minecraft.client.Minecraft.getInstance().setScreen(new FriendsScreen(null));
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int w = 320;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 44;
        VeloDraw.fillRounded(context, x, y, w, 88, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(context, x, y, w, 88, VeloStyle.RADIUS_WINDOW, 1, VeloStyle.border());
        context.drawCenteredString(this.font, "Friends", x + w / 2, y + 14, VeloStyle.text());
        context.drawCenteredString(this.font, "El sistema de amigos y party llega en una", x + w / 2, y + 36, VeloStyle.textMuted());
        context.drawCenteredString(this.font, "futura versión de FabiClient.", x + w / 2, y + 48, VeloStyle.textMuted());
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
