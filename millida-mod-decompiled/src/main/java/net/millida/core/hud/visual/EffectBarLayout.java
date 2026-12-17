/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class EffectBarLayout {
    public static final int CELL = 25;
    public static final int SIZE = 24;
    public static final int TOP = 1;
    public static final int NEXT_ROW = 26;
    public static final int ICON_INSET = 3;
    public static final int ICON = 18;

    private EffectBarLayout() {
    }

    public static int tileX(int screenWidth, int index) {
        return screenWidth - 25 * (index + 1);
    }

    public static int tileY(boolean harmful) {
        return harmful ? 27 : 1;
    }

    public static boolean ending(int ticks, int seconds) {
        return ticks >= 0 && ticks <= seconds * 20;
    }

    public static float flash(long now) {
        return 0.5f + 0.5f * (float)Math.cos((double)now / 120.0);
    }
}

