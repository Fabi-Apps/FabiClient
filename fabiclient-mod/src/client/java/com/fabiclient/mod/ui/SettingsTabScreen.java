package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class SettingsTabScreen extends Screen {

    public SettingsTabScreen() {
        super(Component.literal("Ajustes · " + FabiClientMod.BRAND_NAME));
    }

    @Override
    public void init() {
        // TODO: cargar pestañas de ajustes (Velo settings style)
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        gfx.fill(0, 0, width, height, 0xAA070A0D);
        // TODO: dibujar pestañas de ajustes (Velo style)
        if (font != null) {
            MenuKit.text(gfx, font, "Pantalla de ajustes (pendiente de implementación)", width / 2, height / 2, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean keyPressed(KeyEvent evt) {
        if (evt.key() == GLFW.GLFW_KEY_ESCAPE) {
            minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(evt);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
