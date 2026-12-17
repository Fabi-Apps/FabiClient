/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.hud;

import net.millida.core.hud.HudHooks;

public final class HudOverlaysSeen {
    private static boolean seen;

    private HudOverlaysSeen() {
    }

    public static void seen() {
        if (!seen && HudHooks.started()) {
            seen = true;
            HudHooks.provide("titles", "action_bar");
        }
    }
}

