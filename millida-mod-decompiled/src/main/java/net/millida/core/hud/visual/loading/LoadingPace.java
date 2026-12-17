/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

final class LoadingPace {
    static final long STEP_CAP_MS = 33L;
    private long last = Long.MIN_VALUE;
    private float clock;

    LoadingPace() {
    }

    float step(long now) {
        if (this.last == Long.MIN_VALUE) {
            this.last = now;
            return 0.0f;
        }
        long step = now - this.last;
        if (step <= 0L) {
            return 0.0f;
        }
        this.last = now;
        float paced = Math.min(step, 33L);
        this.clock += paced;
        return paced;
    }

    float clock() {
        return this.clock;
    }
}

