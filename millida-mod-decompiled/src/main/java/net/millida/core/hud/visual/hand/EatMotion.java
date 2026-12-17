/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

import net.millida.core.hud.visual.hand.BiteTimeline;

public final class EatMotion {
    public static final int SCALE_X = 7;
    public static final int SCALE_Y = 8;
    public static final int SCALE_Z = 9;
    public static final int SIZE = 10;
    static final long GAP_NANOS = 300000000L;
    static final float CHOMP_WIDEN = 0.08f;
    static final float CHOMP_FLATTEN = 0.18f;
    static final float CHOMP_PULL = 0.03f;
    static final float CHEW_RATE = 2.4f;
    static final float CHEW_LIFT = 0.012f;
    static final float CHEW_ROLL = 2.5f;
    static final float DRINK_TILT = 22.0f;
    static final float GULP_DIP = 0.015f;
    private int total;
    private int lastRemaining = -1;
    private int stackId;
    private long lastSeen = Long.MIN_VALUE;
    private boolean drink;
    private int taken;
    private long biteAt = Long.MIN_VALUE;
    private float eatenBefore;
    private float eatenNow;
    private int stages;
    private float progress;
    private int pending;

    public void observe(int remaining, int stack, boolean drinking, long nanos, Tuning tuning) {
        boolean fresh;
        boolean bl = fresh = this.lastSeen == Long.MIN_VALUE || nanos - this.lastSeen > 300000000L || nanos < this.lastSeen || stack != this.stackId || drinking != this.drink || remaining > this.lastRemaining;
        if (fresh) {
            this.total = Math.max(1, remaining);
            this.stackId = stack;
            this.drink = drinking;
            this.taken = 0;
            this.biteAt = Long.MIN_VALUE;
            this.eatenBefore = 0.0f;
            this.eatenNow = 0.0f;
        }
        this.stages = tuning.bites;
        this.lastSeen = nanos;
        this.lastRemaining = remaining;
        this.progress = BiteTimeline.progress(remaining, this.total);
        int now = BiteTimeline.taken(this.progress, tuning.bites);
        if (now > this.taken) {
            this.eatenBefore = this.shownEaten(nanos);
            this.eatenNow = 1.0f - BiteTimeline.size(now, tuning.bites, 1.0f);
            this.biteAt = nanos;
            if (!this.drink && tuning.crumbs) {
                this.pending += Math.max(0, tuning.crumbAmount);
            }
            this.taken = now;
        }
    }

    float shownEaten(long nanos) {
        if (this.biteAt == Long.MIN_VALUE) {
            return this.eatenNow;
        }
        float t = BiteTimeline.settle(nanos - this.biteAt);
        return this.eatenBefore + (this.eatenNow - this.eatenBefore) * t;
    }

    public int stage(long nanos) {
        return this.lastSeen != Long.MIN_VALUE && nanos - this.lastSeen <= 300000000L && nanos >= this.lastSeen ? this.taken : 0;
    }

    public int stages() {
        return this.stages;
    }

    public boolean drinking() {
        return this.drink;
    }

    public void pose(int side, long nanos, Tuning tuning, float[] out) {
        EatMotion.clear(out);
        long since = this.biteAt == Long.MIN_VALUE ? -1L : nanos - this.biteAt;
        float pulse = BiteTimeline.pulse(since);
        if (this.drink) {
            out[5] = 22.0f * this.progress;
            out[1] = -0.015f * pulse;
            return;
        }
        float size = 1.0f - BiteTimeline.clamp01(tuning.shrink) * this.shownEaten(nanos);
        out[7] = size * (1.0f + 0.08f * pulse);
        out[8] = size * (1.0f - 0.18f * pulse);
        out[9] = size;
        out[2] = 0.03f * pulse;
        if (tuning.chew) {
            float wave = (float)Math.sin((double)nanos / 1.0E9 * Math.PI * 2.0 * (double)2.4f);
            out[1] = out[1] + wave * 0.012f;
            out[4] = out[4] + (float)side * wave * 2.5f;
        }
    }

    public int takeCrumbs() {
        int out = this.pending;
        this.pending = 0;
        return out;
    }

    public int taken() {
        return this.taken;
    }

    public void reset() {
        this.lastSeen = Long.MIN_VALUE;
        this.lastRemaining = -1;
        this.taken = 0;
        this.biteAt = Long.MIN_VALUE;
        this.eatenBefore = 0.0f;
        this.eatenNow = 0.0f;
        this.progress = 0.0f;
        this.pending = 0;
    }

    static void clear(float[] out) {
        for (int i = 0; i < 7; ++i) {
            out[i] = 0.0f;
        }
        out[7] = 1.0f;
        out[8] = 1.0f;
        out[9] = 1.0f;
    }

    public static final class Tuning {
        public int bites = 4;
        public float shrink = 0.6f;
        public boolean crumbs = true;
        public int crumbAmount = 4;
        public boolean chew = true;
    }
}

