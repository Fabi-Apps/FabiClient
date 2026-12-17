/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.cinema;

import net.millida.core.hud.visual.fx.FxEase;

public final class Ramp {
    public static final int SINE = 0;
    public static final int OUT = 1;
    public static final int IN = 2;
    private float from;
    private float to;
    private long start;
    private long duration;
    private int curve;

    public float value(long now) {
        if (this.duration <= 0L || now >= this.start + this.duration) {
            return this.to;
        }
        if (now <= this.start) {
            return this.from;
        }
        float k = (float)(now - this.start) / (float)this.duration;
        return this.from + (this.to - this.from) * Ramp.shape(this.curve, k);
    }

    static float shape(int curve, float k) {
        float t = FxEase.clamp(k);
        switch (curve) {
            case 1: {
                return FxEase.outCubic(t);
            }
            case 2: {
                return FxEase.inQuad(t);
            }
        }
        return FxEase.inOutSine(t);
    }

    public void to(float target, long now, long durationMs, int shape) {
        this.from = this.value(now);
        this.to = target;
        this.start = now;
        this.duration = Math.max(0L, durationMs);
        this.curve = shape;
    }

    public void jump(float value, long now) {
        this.from = value;
        this.to = value;
        this.start = now;
        this.duration = 0L;
    }

    public void lift(float atLeast, long now) {
        if (this.value(now) < atLeast) {
            this.jump(atLeast, now);
        }
    }

    public boolean settled(long now) {
        return this.duration <= 0L || now >= this.start + this.duration;
    }

    public float target() {
        return this.to;
    }
}

