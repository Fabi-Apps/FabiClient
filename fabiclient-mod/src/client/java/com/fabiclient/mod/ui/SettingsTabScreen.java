package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Acceso legado a la pantalla de ajustes: redirige a la interfaz completa de FabiClient.
 */
public final class SettingsTabScreen extends Screen {

    public SettingsTabScreen() {
        super(Component.literal("Ajustes · " + FabiClientMod.BRAND_NAME));
    }

    @Override
    protected void init() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new com.fabiclient.mod.ui.fabi.SettingsTabScreen(null));
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
