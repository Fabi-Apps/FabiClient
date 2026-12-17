/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

public interface DioramaProbe {
    public static final int NONE = Integer.MIN_VALUE;
    public static final int OVERWORLD = 0;
    public static final int NETHER = 1;
    public static final int END = 2;

    public int world();

    public String place();

    public int dimension();

    public long dayTime();

    public boolean loaded(int var1, int var2);

    public int top(int var1, int var2);

    public Object block(int var1, int var2, int var3);

    public boolean air(Object var1);

    public boolean opaque(Object var1);

    public String name(Object var1);
}

