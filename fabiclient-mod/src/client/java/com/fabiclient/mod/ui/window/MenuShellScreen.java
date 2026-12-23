package com.fabiclient.mod.ui.window;

import com.fabiclient.mod.ui.fabi.drawer.FabiDrawerScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Acceso legado a la ventana principal de FabiClient: redirige al menú completo.
 */
public final class MenuShellScreen extends Screen {

    public static final int RAIL = 30;

    public MenuShellScreen() {
        super(Component.literal("FabiClient"));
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
