package com.fabiclient.mod.platform;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class EraGuiBridge implements GuiBridge {
    private final GuiGraphicsExtractor gfx;
    private final Font font;

    public EraGuiBridge(GuiGraphicsExtractor gfx, Font font) {
        this.gfx = gfx;
        this.font = font;
    }

    @Override
    public void fillRect(int x1, int y1, int x2, int y2, int argb) {
        gfx.fill(x1, y1, x2, y2, argb);
    }

    @Override
    public void drawText(String text, int x, int y, int argb, boolean shadow) {
        if (text == null || font == null) return;
        gfx.text(font, text, x, y, argb, shadow);
    }

    @Override
    public int textWidth(String text) {
        return (text == null || font == null) ? 0 : font.width(text);
    }

    @Override
    public void pushMatrix() {
        gfx.pose().pushMatrix();
    }

    @Override
    public void popMatrix() {
        gfx.pose().popMatrix();
    }

    @Override
    public void translate(float x, float y) {
        gfx.pose().translate(x, y);
    }

    @Override
    public void scale(float sx, float sy) {
        gfx.pose().scale(sx, sy);
    }

    @Override
    public void enableScissor(int x1, int y1, int x2, int y2) {
        gfx.enableScissor(x1, y1, x2, y2);
    }

    @Override
    public void disableScissor() {
        gfx.disableScissor();
    }
}
