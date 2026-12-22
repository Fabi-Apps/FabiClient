package com.fabiclient.mod.platform;

import net.minecraft.client.Minecraft;

public final class Era120DebugCheck {
    private Era120DebugCheck() {}

    public static boolean isDebugShown(Minecraft mc) {
        return mc != null && mc.gui != null && mc.gui.getDebugOverlay().showDebugScreen();
    }
}
