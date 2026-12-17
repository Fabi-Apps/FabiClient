/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

final class Spring {
    static final float STIFFNESS = 380.0f;
    static final float DAMPING = 2.0f * (float)Math.sqrt(380.0) * 0.74f;
    static final float STEP = 0.004166667f;
    static final long MAX_STEP_MILLIS = 100L;
    float value;
    float velocity;
    boolean placed;

    Spring() {
    }

    float settle(float target) {
        this.value = target;
        this.velocity = 0.0f;
        this.placed = true;
        return this.value;
    }

    float step(float target, long elapsedMillis) {
        float dt;
        if (!this.placed) {
            return this.settle(target);
        }
        for (float left = (float)Math.min(elapsedMillis, 100L) / 1000.0f; left > 0.0f; left -= dt) {
            dt = Math.min(0.004166667f, left);
            this.velocity += (380.0f * (target - this.value) - DAMPING * this.velocity) * dt;
            this.value += this.velocity * dt;
        }
        if (Math.abs(target - this.value) < 0.05f && Math.abs(this.velocity) < 0.5f) {
            this.settle(target);
        }
        return this.value;
    }
}

