package com.fabiclient.mod.platform;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;

public final class EraGuiBridge implements GuiBridge {
    private final PoseStack poseStack;
    private final Font font;

    public EraGuiBridge(PoseStack poseStack, Font font) {
        this.poseStack = poseStack;
        this.font = font;
    }

    @Override
    public void fillRect(int x1, int y1, int x2, int y2, int argb) {
        GuiComponent.fill(poseStack, x1, y1, x2, y2, argb);
    }

    @Override
    public void drawText(String text, int x, int y, int argb, boolean shadow) {
        if (text == null || font == null) return;
        if (shadow) {
            font.drawShadow(poseStack, text, x, y, argb);
        } else {
            font.draw(poseStack, text, x, y, argb);
        }
    }

    @Override
    public int textWidth(String text) {
        return (text == null || font == null) ? 0 : font.width(text);
    }

    @Override
    public void pushMatrix() {
        poseStack.pushPose();
    }

    @Override
    public void popMatrix() {
        poseStack.popPose();
    }

    @Override
    public void translate(float x, float y) {
        poseStack.translate(x, y, 0.0);
    }

    @Override
    public void scale(float sx, float sy) {
        poseStack.scale(sx, sy, 1.0f);
    }

    @Override
    public void enableScissor(int x1, int y1, int x2, int y2) {
    }

    @Override
    public void disableScissor() {
    }
}
