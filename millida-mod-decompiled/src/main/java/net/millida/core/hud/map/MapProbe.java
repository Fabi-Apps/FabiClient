/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map;

public interface MapProbe {
    public static final int COLOR = 0;
    public static final int HEIGHT = 1;
    public static final int DEPTH = 2;
    public static final int FIELDS = 3;
    public static final int NO_COLOR = 0;

    public boolean loaded(int var1, int var2);

    public void column(int var1, int var2, int[] var3);
}

