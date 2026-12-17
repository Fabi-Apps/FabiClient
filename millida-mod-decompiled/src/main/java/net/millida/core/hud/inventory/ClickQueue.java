/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

public final class ClickQueue {
    public static final int PICKUP = 0;
    public static final int QUICK_MOVE = 1;
    public static final int LEFT = 0;
    public static final int RIGHT = 1;
    public static final int CAPACITY = 160;
    public static final int MIN_GAP_MS = 80;
    public static final int MAX_GAP_MS = 400;
    public static final int DEFAULT_GAP_MS = 100;
    public static final int ANY = 0;
    public static final int FULL = 1;
    public static final int EMPTY = 2;
    private final Click[] ring = new Click[160];
    private int head;
    private int size;
    private long lastSent = Long.MIN_VALUE;
    private int groups;

    public synchronized boolean push(int slot, int button, int type) {
        return this.push(slot, button, type, 0, 0);
    }

    public synchronized boolean push(int slot, int button, int type, int hand, int group) {
        if (this.size >= 160) {
            return false;
        }
        this.ring[(this.head + this.size) % 160] = new Click(slot, button, type, hand, group);
        ++this.size;
        return true;
    }

    public synchronized int group() {
        this.groups = this.groups == Integer.MAX_VALUE ? 1 : this.groups + 1;
        return this.groups;
    }

    public synchronized void abandon(int group) {
        if (group == 0) {
            return;
        }
        int kept = 0;
        Click[] left = new Click[160];
        for (int i = 0; i < this.size; ++i) {
            Click click = this.ring[(this.head + i) % 160];
            if (click.group == group) continue;
            left[kept++] = click;
        }
        System.arraycopy(left, 0, this.ring, 0, 160);
        this.head = 0;
        this.size = kept;
    }

    public synchronized int size() {
        return this.size;
    }

    public synchronized boolean isEmpty() {
        return this.size == 0;
    }

    public synchronized Click poll(long nowMs, int gapMs) {
        if (this.size == 0) {
            return null;
        }
        int gap = Math.max(80, Math.min(400, gapMs));
        if (this.lastSent != Long.MIN_VALUE && nowMs >= this.lastSent && nowMs - this.lastSent < (long)gap) {
            return null;
        }
        Click click = this.ring[this.head];
        this.ring[this.head] = null;
        this.head = (this.head + 1) % 160;
        --this.size;
        this.lastSent = nowMs;
        return click;
    }

    public synchronized void clear() {
        for (int i = 0; i < 160; ++i) {
            this.ring[i] = null;
        }
        this.head = 0;
        this.size = 0;
    }

    public static final class Click {
        public final int slot;
        public final int button;
        public final int type;
        public final int hand;
        public final int group;

        Click(int slot, int button, int type, int hand, int group) {
            this.slot = slot;
            this.button = button;
            this.type = type;
            this.hand = hand;
            this.group = group;
        }

        public boolean fits(boolean holding) {
            return this.hand == 0 || this.hand == 1 == holding;
        }
    }
}

