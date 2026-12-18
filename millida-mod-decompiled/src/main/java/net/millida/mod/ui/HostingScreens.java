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
        if (registered) {
            return;
        }
        registered = true;
        MenuEntries.hosting(new Runnable(){

            @Override
            public void run() {
                HostingScreens.open(class_310.method_1551().field_1755);
            }
        });
    }

    public static boolean available() {
        return HostingScreens.panel() != null;
    }

    public static void open(class_437 parent) {
        HostingPanel panel = HostingScreens.panel();
        if (panel == null) {
            GuiBlit.open(HostingLinks.hosting());
            return;
        }
        class_310.method_1551().method_1507((class_437)new HostingScreen(parent, panel));
    }

    private static HostingPanel panel() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.hosting();
    }
}

