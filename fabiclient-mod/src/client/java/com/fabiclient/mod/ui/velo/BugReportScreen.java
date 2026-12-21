/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo;

import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
import com.fabiclient.mod.ui.velo.widget.VeloUi;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** FabiClient replacement for Velo's BugReportScreen: opens the GitHub issue tracker. */
public final class BugReportScreen extends Screen {

    private final Screen parent;

    public BugReportScreen(Screen parent) {
        super(Component.literal("Report a bug"));
        this.parent = parent;
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int w = 340;
        int x = (this.width - w) / 2;
        int y = this.height / 2 - 40;
        VeloDraw.fillRounded(context, x, y, w, 80, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(context, x, y, w, 80, VeloStyle.RADIUS_WINDOW, 1, VeloStyle.border());
        context.drawCenteredString(this.font, "Report a bug", x + w / 2, y + 12, VeloStyle.text());
        context.drawCenteredString(this.font, "Reporta problemas en:", x + w / 2, y + 32, VeloStyle.textMuted());
        context.drawCenteredString(this.font, "github.com/Fabi-Apps/FabiClient/issues", x + w / 2, y + 44, VeloStyle.textMuted());
        int bw = 160;
        int bx = x + (w - bw) / 2;
        int by = y + 58;
        VeloUi.pill(context, bx, by, bw, 16, "Abrir en el navegador", 1, mouseX, mouseY,
                () -> VeloUi.openUrl("https://github.com/Fabi-Apps/FabiClient/issues"));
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
