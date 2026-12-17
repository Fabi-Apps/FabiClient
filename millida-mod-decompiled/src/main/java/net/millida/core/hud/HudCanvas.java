/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

public interface HudCanvas {
    public static final int LINE_HEIGHT = 9;

    public void fill(int var1, int var2, int var3, int var4, int var5);

    public void text(String var1, int var2, int var3, int var4);

    public int textWidth(String var1);

    public void push();

    public void translate(float var1, float var2);

    public void scale(float var1);

    public void pop();

    public boolean item(Object var1, int var2, int var3);

    default public boolean image(Object texture, int x, int y, int width, int height) {
        return false;
    }

    default public Object itemStack(String resourceId) {
        return null;
    }

    public boolean blur(int var1, int var2, int var3, int var4);

    default public int guiScale() {
        return 1;
    }

    default public Object texture(String key, int width, int height, int[] argb) {
        return null;
    }

    default public boolean image(Object texture, int x, int y, int width, int height, int argb) {
        return false;
    }

    default public boolean imageRegion(Object texture, int x, int y, int width, int height, int textureWidth, int textureHeight, int u, int v, int regionWidth, int regionHeight, int argb) {
        return false;
    }

    default public boolean textureUpdate(Object texture, String key, int width, int height, int[] argb) {
        return false;
    }

    default public boolean face(Object skin, int x, int y, int size) {
        return false;
    }

    default public boolean entityHead(Object entity, int x, int y, int size) {
        return false;
    }

    default public boolean effectIcon(String effectId, int x, int y, int size) {
        return false;
    }

    default public void clip(int left, int top, int right, int bottom) {
    }

    default public void unclip() {
    }
}

