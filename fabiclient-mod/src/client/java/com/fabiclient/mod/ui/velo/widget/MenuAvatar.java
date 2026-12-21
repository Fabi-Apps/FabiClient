/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;

/**
 * Your player as a bare render state, for 3D previews where there's no world yet.
 * FabiClient build: uses the local player's own skin (no Locker / try-on backend).
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class MenuAvatar extends AbstractWidget {

    /** The render state id of the menu avatar (never a real entity id). */
    public static final int ID = -1_337_042;

    /** The avatar's height in blocks (a standing player). */
    public static final float HEIGHT = 1.8f;

    public MenuAvatar(int x, int y, int width, int height) {
        super(x, y, width, height, net.minecraft.network.chat.Component.empty());
    }

    public MenuAvatar noStage() {
        return this;
    }

    /** {@code yaw} fixed offset, {@code speed} degrees per second. */
    public MenuAvatar spin(float yaw, float speed) {
        return this;
    }

    public MenuAvatar hurtPulse() {
        return this;
    }

    @Override
    protected void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
        // Placeholder: the module preview backdrop stays visible behind this box.
    }

    @Override
    protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {
    }

    public static boolean is(int stateId) {
        return stateId == ID;
    }

    private static float ageTicks() {
        return (System.currentTimeMillis() % 3_600_000L) / 50f;
    }

    public static AvatarRenderState build() {
        var state = new AvatarRenderState();
        state.id = ID;
        state.skin = skin();
        state.showCape = true;
        state.eyeHeight = 1.62f;
        state.boundingBoxWidth = 0.6f;
        state.boundingBoxHeight = 1.8f;
        state.ageInTicks = ageTicks();
        state.lightCoords = 0xF000F0;
        return state;
    }

    public static void drawPreviewDoll(GuiGraphics context, int x, int y, int w, int h, boolean hurt) {
        // Placeholder doll: FabiClient cosmetics render in-game; the drawer preview stays a calm box.
    }

    private static PlayerSkin skin() {
        try {
            var mc = Minecraft.getInstance();
            var profile = mc.getGameProfile();
            if (profile != null) {
                return mc.getSkinManager().createLookup(profile, true).get();
            }
        } catch (Throwable ignored) {
        }
        Identifier tex = Identifier.withDefaultNamespace("textures/entity/player/wide/default.png");
        ClientAsset.Texture asset = new ClientAsset.ResourceTexture(tex, tex);
        return PlayerSkin.insecure(asset, asset, asset, net.minecraft.world.entity.player.PlayerModelType.WIDE);
    }
}
