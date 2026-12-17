/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.anim;

import net.millida.core.hud.theme.Curves;

public final class Tween {
    private final boolean travel;
    private float from;
    private float to;
    private long start;
    private long duration;

    public Tween(float initial, boolean travel) {
        this.travel = travel;
        this.from = initial;
        this.to = initial;
    }

    public float value(long now) {
        float t = Tween.progress(this.start, now, this.duration);
        if (t >= 1.0f) {
            return this.to;
        }
        return this.from + (this.to - this.from) * Tween.ease(t, this.travel);
    }

    public float target() {
        return this.to;
    }

    public boolean running(long now) {
        return Tween.progress(this.start, now, this.duration) < 1.0f;
    }

    public void to(float target, long now, long length) {
        if (target == this.to) {
            return;
        }
        this.from = this.value(now);
        this.to = target;
        this.start = now;
        this.duration = Math.max(0L, length);
    }

    public void jump(float target) {
        this.from = target;
        this.to = target;
        this.duration = 0L;
    }

    public static float progress(long start, long now, long duration) {
        if (duration <= 0L || now - start >= duration) {
            return 1.0f;
        }
        if (now <= start) {
            return 0.0f;
        }
        return (float)(now - start) / (float)duration;
    }

    public static float ease(float t, boolean travel) {
        return travel ? Curves.easeMove(t) : Curves.easeOut(t);
    }
}

