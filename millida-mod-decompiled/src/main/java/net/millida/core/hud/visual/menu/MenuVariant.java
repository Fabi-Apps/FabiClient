/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.menu;

public final class MenuVariant {
    public final int bigWidth = 200;
    public final int bigHeight = 20;
    public final int bigGap = 4;
    public final boolean bigIcons = false;
    public final int square = 20;
    public final int squareGap = 4;
    public final int rowAir = 8;
    public final int labelHeight = 0;
    public final int cut = 2;
    public final int ring = 1;
    public final int plate = 136;
    public final int glow = 0;
    public final int vignette = 2;
    public final int cardHeight = 18;
    private static final MenuVariant LOOK = new MenuVariant();

    private MenuVariant() {
    }

    public static MenuVariant current() {
        return LOOK;
    }
}

