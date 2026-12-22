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

    /** Readable label for a GLFW key code (handles modifier, function and navigation keys that glfwGetKeyName returns null for). */
    public static String keyName(int key) {
        if (key <= 0) {
            return "NONE";
        }
        return switch (key) {
            case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCTRL";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_CONTROL -> "LCTRL";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_ALT -> "RALT";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_ALT -> "LALT";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SUPER -> "RSUPER";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT_SUPER -> "LSUPER";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE -> "SPACE";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_TAB -> "TAB";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER, org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER -> "ENTER";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE -> "ESC";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_BACKSPACE -> "BACKSPACE";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_DELETE -> "DEL";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_INSERT -> "INS";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_HOME -> "HOME";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_END -> "END";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_UP -> "PGUP";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_PAGE_DOWN -> "PGDN";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_UP -> "UP";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN -> "DOWN";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT -> "LEFT";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT -> "RIGHT";
            case org.lwjgl.glfw.GLFW.GLFW_KEY_CAPS_LOCK -> "CAPS";
            default -> {
                if (key >= org.lwjgl.glfw.GLFW.GLFW_KEY_F1 && key <= org.lwjgl.glfw.GLFW.GLFW_KEY_F25) {
                    yield "F" + (key - org.lwjgl.glfw.GLFW.GLFW_KEY_F1 + 1);
                }
                String name = org.lwjgl.glfw.GLFW.glfwGetKeyName(key, 0);
                yield name != null && !name.isEmpty() ? name.toUpperCase(java.util.Locale.ROOT) : "KEY " + key;
            }
        };
    }

    /** Handle shape SettingsTabScreen reads for the menu key row. */
    public static final MenuKeyHandle OPEN_MOD_MENU = new MenuKeyHandle();

    public static final class MenuKeyHandle {
        public net.minecraft.network.chat.Component getBoundKeyLocalizedText() {
            return net.minecraft.network.chat.Component.literal(keyName(menuKeyCode()));
        }
    }
}
