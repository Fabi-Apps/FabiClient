/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.widget;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;

/**
 * FabiClient build of Velo's EntityPreviewWidget: the draggable 3D player figure used by
 * cosmetic module previews. FabiClient renders its own cosmetics system, so this build keeps
 * the widget API (constructor, noStage, spin, hurtPulse) but draws the calm Velo placeholder
 * instead of a live entity.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class EntityPreviewWidget extends AbstractWidget {

    public EntityPreviewWidget(int x, int y, int width, int height) {
        super(x, y, width, height, net.minecraft.network.chat.Component.empty());
    }

    public EntityPreviewWidget noStage() {
        return this;
    }

    /** {@code yaw} fixed offset, {@code speed} degrees per second. */
    public EntityPreviewWidget spin(float yaw, float speed) {
        return this;
    }

    public EntityPreviewWidget hurtPulse() {
        return this;
    }

    @Override
    protected void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        // Placeholder: the module preview backdrop stays visible behind this box.
    }

    @Override
    protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {
    }

    public static void drawPreviewDoll(GuiGraphics context, int x, int y, int w, int h, boolean hurt) {
        // Placeholder doll: FabiClient cosmetics render in-game; the drawer preview stays a calm box.
    }
}
