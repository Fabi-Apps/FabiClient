/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.platform;

public interface Scheduler {
    public void runOffThread(Runnable var1);

    public void runOnGameThread(Runnable var1);
}

