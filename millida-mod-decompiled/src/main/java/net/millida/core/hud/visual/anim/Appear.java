/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.anim;

import net.millida.core.hud.visual.anim.Tween;

public final class Appear {
    private long start = Long.MIN_VALUE;
    private long duration;

    public void start(long now, long length) {
        this.start = now;
        this.duration = Math.max(0L, length);
    }

    public void finish() {
        this.start = Long.MIN_VALUE;
    }

    public float progress(long now) {
        if (this.start == Long.MIN_VALUE) {
            return 1.0f;
        }
        return Tween.ease(Tween.progress(this.start, now, this.duration), false);
    }

    public float linear(long now) {
        if (this.start == Long.MIN_VALUE) {
            return 1.0f;
        }
        return Tween.progress(this.start, now, this.duration);
    }

    public boolean running(long now) {
        return this.start != Long.MIN_VALUE && Tween.progress(this.start, now, this.duration) < 1.0f;
    }
}

