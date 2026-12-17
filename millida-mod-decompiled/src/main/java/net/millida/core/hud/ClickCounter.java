/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

public final class ClickCounter {
    static final long WINDOW_MILLIS = 1000L;
    static final int CAPACITY = 64;
    private final long[] presses = new long[64];
    private int head;
    private int size;
    private boolean down;

    public void sample(boolean buttonDown, long nowMillis) {
        if (buttonDown && !this.down) {
            this.press(nowMillis);
        }
        this.down = buttonDown;
    }

    public void press(long nowMillis) {
        this.presses[this.head] = nowMillis;
        this.head = (this.head + 1) % 64;
        this.size = Math.min(64, this.size + 1);
    }

    public int perSecond(long nowMillis) {
        long at;
        int count = 0;
        for (int i = 0; i < this.size && nowMillis - (at = this.presses[(this.head - 1 - i + 64) % 64]) < 1000L && at <= nowMillis; ++i) {
            ++count;
        }
        return count;
    }

    public boolean down() {
        return this.down;
    }
}

