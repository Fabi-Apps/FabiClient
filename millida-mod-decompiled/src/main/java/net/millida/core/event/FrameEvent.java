/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.event;

public final class FrameEvent {
    public final long nanos;
    public final long millis;

    public FrameEvent(long nanos, long millis) {
        this.nanos = nanos;
        this.millis = millis;
    }
}

