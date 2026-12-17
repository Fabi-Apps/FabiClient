/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.HudCanvas;

public interface MenuPanel {
    public void render(HudCanvas var1, int var2, int var3, int var4, int var5, int var6, int var7, long var8);

    public boolean click(int var1, int var2, int var3);

    public boolean drag(int var1, int var2);

    public void release();

    public boolean scroll(int var1, int var2, double var3);

    public boolean type(char var1);

    public boolean backspace();

    public boolean enter();

    public boolean typing();

    public boolean escape();

    public void hidden();

    default public String query() {
        return null;
    }

    default public void focusSearch() {
    }
}

