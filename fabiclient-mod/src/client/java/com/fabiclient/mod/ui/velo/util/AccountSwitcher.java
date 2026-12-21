/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

import com.fabiclient.mod.ui.velo.AccountSwitcherScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** Opens the in-game account switcher synced with the FabiClient launcher. */
public final class AccountSwitcher {

    private AccountSwitcher() {
    }

    public static boolean toggle() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return false;
        }
        Screen current = mc.screen;
        if (current instanceof AccountSwitcherScreen) {
            current.onClose();
            return false;
        }
        mc.setScreen(new AccountSwitcherScreen(current));
        return true;
    }

    public static void open(Screen parent) {
        Minecraft mc = Minecraft.getInstance();
        if (mc != null) {
            mc.setScreen(new AccountSwitcherScreen(parent));
        }
    }
}
