/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.visual.loading.LoadingEase;

final class LoadingProgress {
    static final float LOADING_MS = 160.0f;
    static final float FINISHING_MS = 90.0f;
    static final long LONGEST_STEP_MS = 250L;
    private float shown;
    private long last = Long.MIN_VALUE;

    LoadingProgress() {
    }

    float advance(float actual, boolean done, long now) {
        float target;
        float f = target = done ? 1.0f : LoadingEase.clamp(actual);
        if (this.last == Long.MIN_VALUE) {
            this.last = now;
            return this.shown;
        }
        long step = Math.max(0L, Math.min(250L, now - this.last));
        this.last = now;
        float keep = (float)Math.exp((float)(-step) / (done ? 90.0f : 160.0f));
        this.shown = target + (this.shown - target) * keep;
        if (this.shown > target) {
            this.shown = target;
        }
        return this.shown;
    }
}

