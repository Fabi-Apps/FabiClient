/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import com.fabiclient.mod.FabiClientMod;

/** FabiClient shim for Velo's FabiKeybinds (menu key state used by the drawer). */
public final class FabiKeybinds {

    private static boolean waiting;
    private static boolean toggled;

    private FabiKeybinds() {
    }

    /** The GLFW key code that opens the FabiClient menu (Velo uses R-Shift). */
    public static int menuKeyCode() {
        try {
            return FabiClientMod.config().menuKey();
        } catch (Throwable t) {
            return org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT;
        }
    }

    /** True while the menu key is still physically held (avoids an open/close flapping loop). */
    public static boolean waitingForRelease() {
        return waiting;
    }

    public static void markToggled() {
        toggled = true;
        waiting = true;
    }

    /** Called by the mod tick when the menu key is no longer held. */
    public static void clearRelease() {
        waiting = false;
    }

    public static boolean consumeToggled() {
        boolean t = toggled;
        toggled = false;
        return t;
    }

    /** Handle shape SettingsTabScreen reads for the menu key row. */
    public static final MenuKeyHandle OPEN_MOD_MENU = new MenuKeyHandle();

    public static final class MenuKeyHandle {
        public net.minecraft.network.chat.Component getBoundKeyLocalizedText() {
            int key = menuKeyCode();
            String name = org.lwjgl.glfw.GLFW.glfwGetKeyName(key, 0);
            return net.minecraft.network.chat.Component.literal(name != null && !name.isEmpty() ? name.toUpperCase() : "Key" + key);
        }
    }
}
