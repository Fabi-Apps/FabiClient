package com.fabiclient.mod.ui;

import com.fabiclient.mod.platform.EraGuiBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class FabiDrawerScreen extends Screen {
    private final MultiMenuView view;

    public FabiDrawerScreen(MultiMenuView view) {
        super(Component.literal("FabiClient"));
        this.view = view;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx) {
        view.render(new EraGuiBridge(gfx, font), width, height, gfx.mouseX(), gfx.mouseY());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx) {
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (view.mouseClicked(event.x(), event.y(), event.button())) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (view.keyPressed(event.key())) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (view.charTyped((char) event.codepoint())) {
            return true;
        }
        return super.charTyped(event);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().gui.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
