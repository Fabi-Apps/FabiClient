/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.ui;

import net.millida.core.hud.HudCanvas;

public interface Paint
extends HudCanvas {
    @Override
    public void fill(int var1, int var2, int var3, int var4, int var5);

    public void text(String var1, int var2, int var3, int var4, int var5, boolean var6);

    public int width(String var1, boolean var2);

    @Override
    public boolean image(Object var1, int var2, int var3, int var4, int var5);

    public boolean imageTinted(Object var1, int var2, int var3, int var4, int var5, int var6);

    public Object texture(String var1);

    public void openLink(String var1);
}

