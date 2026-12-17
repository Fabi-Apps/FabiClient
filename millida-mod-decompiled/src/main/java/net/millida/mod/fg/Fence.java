/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

public interface Fence
extends AutoCloseable {
    public boolean signalled();

    public boolean await(long var1);

    @Override
    public void close();
}

