/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

public final class FrameCounter {
    static final long SECOND_NANOS = 1000000000L;
    private long windowStart = -1L;
    private int frames;
    private int shown = -1;

    public void frame(long nanos) {
        if (this.windowStart < 0L || nanos < this.windowStart) {
            this.windowStart = nanos;
            this.frames = 0;
            return;
        }
        ++this.frames;
        long elapsed = nanos - this.windowStart;
        if (elapsed >= 1000000000L) {
            this.shown = (int)Math.round((double)this.frames * 1.0E9 / (double)elapsed);
            this.windowStart = nanos;
            this.frames = 0;
        }
    }

    public int perSecond() {
        return this.shown;
    }
}

