/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

final class HitTiming {
    static final int WINDOW = 20;
    static final float SWING_DROP = 0.3f;
    static final float FULL_CHARGE = 0.9f;
    static final long SWING_MATCH_MILLIS = 700L;
    private final boolean[] timed = new boolean[20];
    private int count;
    private int next;
    private float lastStrength = -1.0f;
    private float swingCharge = -1.0f;
    private long swingAt = Long.MIN_VALUE;
    private long seenHitAt = Long.MIN_VALUE;
    private long landedAt = Long.MIN_VALUE;

    HitTiming() {
    }

    void observe(float strength, long hitAt, long now) {
        if (strength >= 0.0f && this.lastStrength >= 0.0f && strength < this.lastStrength - 0.3f) {
            this.swingCharge = this.lastStrength;
            this.swingAt = now;
        }
        if (strength >= 0.0f) {
            this.lastStrength = strength;
        }
        if (hitAt <= 0L || hitAt == this.seenHitAt) {
            return;
        }
        this.seenHitAt = hitAt;
        this.landedAt = now;
        boolean matched = this.swingAt != Long.MIN_VALUE && hitAt - this.swingAt <= 700L;
        float charge = matched ? this.swingCharge : this.lastStrength;
        this.timed[this.next] = charge >= 0.9f;
        this.next = (this.next + 1) % 20;
        this.count = Math.min(20, this.count + 1);
    }

    int hits() {
        return this.count;
    }

    float accuracy() {
        if (this.count == 0) {
            return 0.0f;
        }
        int good = 0;
        for (int i = 0; i < this.count; ++i) {
            if (!this.timed[i]) continue;
            ++good;
        }
        return (float)good / (float)this.count;
    }

    long landedAt() {
        return this.landedAt;
    }

    void reset() {
        this.count = 0;
        this.next = 0;
    }
}

