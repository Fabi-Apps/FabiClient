/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

import net.millida.core.wardrobe.DragTurn;

public final class HeadFollow {
    public static final float LIMIT = 70.0f;
    public static final float SPEED = 220.0f;
    public static final float BACK_TURN = 90.0f;
    private static final float LONGEST_STEP_SECONDS = 0.1f;
    private float head;
    private long lastNanos;

    public static float wanted(float bodyTurn, float follow) {
        if (Math.abs(DragTurn.wrap(bodyTurn)) > 90.0f) {
            return 0.0f;
        }
        float wrapped = DragTurn.wrap(follow - bodyTurn);
        return wrapped < -70.0f ? -70.0f : (wrapped > 70.0f ? 70.0f : wrapped);
    }

    public float next(float bodyTurn, float follow, long nowNanos) {
        float seconds = this.lastNanos == 0L ? 0.0f : Math.min(0.1f, (float)(nowNanos - this.lastNanos) / 1.0E9f);
        this.lastNanos = nowNanos;
        float step = 220.0f * seconds;
        float difference = HeadFollow.wanted(bodyTurn, follow) - this.head;
        this.head += Math.abs(difference) <= step ? difference : Math.signum(difference) * step;
        return this.head;
    }
}

