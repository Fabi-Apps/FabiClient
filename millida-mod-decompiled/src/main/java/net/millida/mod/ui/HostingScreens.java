/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import net.millida.core.hosting.HostingLinks;
import net.millida.core.hosting.HostingPanel;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.menu.MenuEntries;
import net.millida.mod.ui.GuiBlit;
import net.millida.mod.ui.HostingScreen;
import net.minecraft.class_310;
import net.minecraft.class_437;

public final class HostingScreens {
    private static boolean registered;

    private HostingScreens() {
    }

    public static void register() {
    }

    public static boolean available() {
        return false;
    }

    public static void open(class_437 parent) {
    }

    private static HostingPanel panel() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.hosting();
    }
}

