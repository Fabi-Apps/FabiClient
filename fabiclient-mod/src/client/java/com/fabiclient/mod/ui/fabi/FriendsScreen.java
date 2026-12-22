/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The old Friends menu now opens the launcher-synced Account Switcher. */
public final class FriendsScreen extends Screen {

    private final Screen parent;

    public FriendsScreen(Screen parent) {
        super(Component.literal("Cuentas"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        Minecraft.getInstance().setScreen(new AccountSwitcherScreen(parent));
    }

    public static void openParty() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new AccountSwitcherScreen(mc.screen));
    }

    public static void openChat(String uuid) {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new AccountSwitcherScreen(mc.screen));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
