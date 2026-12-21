/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo;

import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** FabiClient replacement for Velo's ProfileScreen (profiles live in Fabi's config). */
public final class ProfileScreen extends Screen {

    private final Screen parent;

    public ProfileScreen(Screen parent) {
        super(Component.literal("Profile"));
        this.parent = parent;
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int w = 320;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 40;
        VeloDraw.fillRounded(context, x, y, w, 80, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(context, x, y, w, 80, VeloStyle.RADIUS_WINDOW, 1, VeloStyle.border());
        context.drawCenteredString(this.font, "Profile", x + w / 2, y + 14, VeloStyle.text());
        var profile = Minecraft.getInstance().getGameProfile();
        String name = profile != null && profile.name() != null ? profile.name() : "Player";
        context.drawCenteredString(this.font, name, x + w / 2, y + 38, VeloStyle.textMuted());
        context.drawCenteredString(this.font, "Los perfiles de configuracion usan FabiConfig.", x + w / 2, y + 50, VeloStyle.textMuted());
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
