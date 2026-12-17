/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class MenuBlur {
    public static final int MAX_RADIUS = 10;
    static final long FADE_NANOS = 200000000L;
    static final long IDLE_NANOS = 250000000L;
    static final long BACKDROP_NANOS = 150000000L;
    private boolean shown;
    private long shownAt;
    private long askedAt;
    private boolean backdropSeen;
    private long backdropAt;

    public void backdrop(long nanos) {
        this.backdropSeen = true;
        this.backdropAt = nanos;
    }

    public boolean wanted(boolean open, boolean container, boolean own, boolean inventory, long nanos) {
        if (!open) {
            return false;
        }
        if (own) {
            return this.backdropSeen && nanos - this.backdropAt <= 150000000L;
        }
        return inventory || !container;
    }

    public float radius(int strength, boolean wanted, long nanos) {
        if (!wanted) {
            this.shown = false;
            return 0.0f;
        }
        if (!this.shown || nanos - this.askedAt > 250000000L) {
            this.shown = true;
            this.shownAt = nanos;
        }
        this.askedAt = nanos;
        float progress = Math.max(0.0f, Math.min(1.0f, (float)(nanos - this.shownAt) / 2.0E8f));
        return MenuBlur.ceiling(strength) * progress * (2.0f - progress);
    }

    public static float ceiling(int strength) {
        return (float)(10 * Math.max(0, Math.min(100, strength))) / 100.0f;
    }
}

