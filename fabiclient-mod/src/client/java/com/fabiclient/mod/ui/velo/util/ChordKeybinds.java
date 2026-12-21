/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

import java.util.List;

/** FabiClient shim for Velo's chord keybind recorder (display side only). */
public final class ChordKeybinds {

    private ChordKeybinds() {
    }

    public static String displayText(List<Integer> keys) {
        if (keys == null || keys.isEmpty()) {
            return "Unbound";
        }
        StringBuilder sb = new StringBuilder();
        for (int k : keys) {
            if (sb.length() > 0) {
                sb.append('+');
            }
            sb.append(org.lwjgl.glfw.GLFW.glfwGetKeyName(k, 0) != null
                    ? org.lwjgl.glfw.GLFW.glfwGetKeyName(k, 0).toUpperCase()
                    : "Key" + k);
        }
        return sb.toString();
    }
}
