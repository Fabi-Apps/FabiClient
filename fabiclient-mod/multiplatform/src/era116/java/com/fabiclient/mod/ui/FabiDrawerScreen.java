package com.fabiclient.mod.ui;

import com.fabiclient.mod.platform.EraGuiBridge;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FabiDrawerScreen extends Screen {
    private final MultiMenuView view;

    public FabiDrawerScreen(MultiMenuView view) {
        super(Component.nullToEmpty("FabiClient"));
        this.view = view;
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float delta) {
        view.render(new EraGuiBridge(poseStack, font), width, height, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (view.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (view.keyPressed(keyCode)) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (view.charTyped(chr)) {
            return true;
        }
        return super.charTyped(chr, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
