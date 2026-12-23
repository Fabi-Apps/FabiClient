package com.fabiclient.mod.ui;

import com.fabiclient.mod.ui.fabi.drawer.FabiDrawerScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Acceso legado a la configuración de módulos: redirige al menú completo de FabiClient.
 */
public final class ModuleConfigScreen extends Screen {

    public ModuleConfigScreen() {
        super(Component.literal("Configuración de Módulos"));
    }

    @Override
    protected void init() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new FabiDrawerScreen().full());
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
