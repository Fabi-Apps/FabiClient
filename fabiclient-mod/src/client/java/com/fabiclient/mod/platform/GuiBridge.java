package com.fabiclient.mod.platform;

/**
 * Rendering primitive contract separating UI code from era-specific Minecraft APIs
 * (LWJGL2 OpenGL in 1.7-1.12, PoseStack/GuiGraphics in 1.16-1.21, matrix GuiGraphics in 1.21.11-26.4.1).
 */
public interface GuiBridge {

    void fillRect(int x1, int y1, int x2, int y2, int argb);

    void drawText(String text, int x, int y, int argb, boolean shadow);

    int textWidth(String text);

    void pushMatrix();

    void popMatrix();

    void translate(float x, float y);

    void scale(float sx, float sy);

    void enableScissor(int x1, int y1, int x2, int y2);

    void disableScissor();
}
