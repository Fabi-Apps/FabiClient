/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

public interface SlotView {
    public int size();

    public boolean own(int var1);

    public boolean empty(int var1);

    public int count(int var1);

    public int limit(int var1);

    public String kind(int var1);

    public String id(int var1);

    public String label(int var1);

    public int traits(int var1);

    public boolean takes(int var1);

    public boolean accepts(int var1, int var2);

    public int handCount();

    public String handKind();

    public boolean acceptsHand(int var1);

    public int[] region(int var1);

    public int[] buttonAt(int[] var1);
}

