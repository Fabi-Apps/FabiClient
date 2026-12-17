/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

public final class WallPush {
    public static final float NO_WALL = Float.MAX_VALUE;
    static final float FOLLOW_PER_SECOND = 10.0f;
    static final float MAX_STEP_SECONDS = 0.1f;
    static final float SETTLED = 0.001f;
    private float amount;
    private long lastNanos;

    public static float target(float distance, float reach) {
        if (reach <= 0.0f || distance >= reach) {
            return 0.0f;
        }
        float t = 1.0f - Math.max(0.0f, distance) / reach;
        return t * t * (3.0f - 2.0f * t);
    }

    public float follow(float target, long nanos) {
        float seconds = this.lastNanos == 0L ? 0.1f : Math.min(0.1f, (float)(nanos - this.lastNanos) / 1.0E9f);
        this.lastNanos = nanos;
        if (seconds <= 0.0f) {
            return this.amount;
        }
        float keep = (float)Math.exp(-10.0f * seconds);
        this.amount = target + (this.amount - target) * keep;
        if (Math.abs(this.amount - target) < 0.001f) {
            this.amount = target;
        }
        return this.amount;
    }

    public static boolean pose(float push, int side, float[] out) {
        if (push <= 0.0f) {
            return false;
        }
        out[0] = (float)side * 0.04f * push;
        out[1] = -0.1f * push;
        out[2] = 0.32f * push;
        out[3] = (float)side * -12.0f * push;
        out[4] = (float)side * -10.0f * push;
        out[5] = 28.0f * push;
        out[6] = 0.0f;
        return true;
    }
}

