package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.modules.ModuleRegistry;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ModuleConfigScreen extends Screen {

    public ModuleConfigScreen() {
        super(Component.literal("Configuración de Módulos · " + FabiClientMod.BRAND_NAME));
    }

    @Override
    public void init() {
        // TODO: poblar lista de módulos y opciones de configuración desde ModuleRegistry
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        gfx.fill(0, 0, width, height, 0xAA070A0D);
        // TODO: dibujar interfaz de configuración de módulos (Velo style)
        if (font != null) {
            MenuKit.text(gfx, font, "Pantalla de configuración de módulos (pendiente de implementación)", width / 2, height / 2, 0xFFFFFFFF);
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
