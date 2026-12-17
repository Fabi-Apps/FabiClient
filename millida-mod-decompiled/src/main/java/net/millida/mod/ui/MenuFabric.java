/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.fabricmc.fabric.api.client.screen.v1.Screens
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.millida.mod.ui.MenuButton;
import net.millida.mod.ui.MenuPanel;
import net.millida.mod.ui.MenuV23;
import net.millida.mod.ui.VanillaSettings;
import net.minecraft.class_4185;
import net.minecraft.class_437;

public final class MenuFabric {
    private MenuFabric() {
    }

    public static void panel() {
        MenuPanel.ownWidgets(MenuButton::ours);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> ScreenEvents.afterRender((class_437)screen).register((rendered, graphics, mouseX, mouseY, delta) -> MenuPanel.draw(rendered, graphics, mouseX, mouseY)));
    }

    public static void v23() {
        MenuV23.vanillaSettings(true);
        MenuV23.install();
        ClientTickEvents.END_CLIENT_TICK.register(MenuV23::tick);
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            class_4185 back = MenuV23.backToMillida(screen);
            if (back != null) {
                Screens.getButtons((class_437)screen).add(back);
            }
        });
        VanillaSettings.register();
    }
}

