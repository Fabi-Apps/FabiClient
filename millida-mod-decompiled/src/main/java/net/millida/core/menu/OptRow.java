/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

public interface OptRow {
    public static final int TOGGLE = 0;
    public static final int SLIDER = 1;
    public static final int KEY = 2;
    public static final int INFO = 3;

    public String section();

    public String name();

    default public String id() {
        return "";
    }

    public String value();

    public int kind();

    public float fraction();

    public void set(float var1);

    public void click();

    public boolean on();

    public boolean listening();
}

