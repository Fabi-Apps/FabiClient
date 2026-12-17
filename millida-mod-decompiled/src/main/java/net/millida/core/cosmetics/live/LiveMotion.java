/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics.live;

public final class LiveMotion {
    public static final float WALK_LEAN = 86.0f;
    static final float MOVING_LEAN = 8.0f;
    static final float MOVING_FLAP = 10.0f;
    static final float GLIDE_LEAN = 146.0f;
    static final long GLIDE_HOLD_MILLIS = 400L;
    static final float SMOOTHING = 8.0f;
    static final float MAX_STEP = 0.1f;
    static final float MAX_SPEED = 1.75f;
    private float speed;
    private float vertical;
    private float sideways;
    private float stride;
    private long movedAt = -1L;
    private long fastSince = -1L;
    private long updatedAt = -1L;
    private boolean gliding;

    public void update(float flap, float lean, float lean2, long now) {
        if (now == this.updatedAt) {
            return;
        }
        float step = this.updatedAt < 0L ? 0.0f : Math.max(0.0f, Math.min(0.1f, (float)(now - this.updatedAt) / 1000.0f));
        this.updatedAt = now;
        if (this.movedAt < 0L) {
            this.movedAt = now;
        }
        float target = Math.max(0.0f, Math.min(1.75f, LiveMotion.finite(lean) / 86.0f));
        float blend = Math.min(1.0f, step * 8.0f);
        this.speed += (target - this.speed) * blend;
        this.vertical += (LiveMotion.finite(flap) - this.vertical) * blend;
        this.sideways += (LiveMotion.finite(lean2) - this.sideways) * blend;
        float cadence = (float)Math.PI * 2 * (1.4f + this.speed * 1.2f);
        this.stride += step * cadence * Math.min(1.0f, this.speed * 2.0f);
        if ((double)this.stride > 201.06192982974676) {
            this.stride -= 201.06194f;
        }
        if (LiveMotion.finite(lean) > 8.0f || Math.abs(LiveMotion.finite(flap)) > 10.0f) {
            this.movedAt = now;
        }
        if (LiveMotion.finite(lean) >= 146.0f) {
            if (this.fastSince < 0L) {
                this.fastSince = now;
            }
        } else {
            this.fastSince = -1L;
        }
        this.gliding = this.fastSince >= 0L && now - this.fastSince >= 400L;
    }

    public float speed() {
        return this.speed;
    }

    public float vertical() {
        return this.vertical;
    }

    public float sideways() {
        return this.sideways;
    }

    public float stride() {
        return this.stride;
    }

    public boolean gliding() {
        return this.gliding;
    }

    public boolean moving() {
        return this.speed > 0.093023255f;
    }

    public long idleMillis(long now) {
        return this.movedAt < 0L ? 0L : Math.max(0L, now - this.movedAt);
    }

    public long updatedAt() {
        return this.updatedAt;
    }

    private static float finite(float value) {
        return Float.isNaN(value) || Float.isInfinite(value) ? 0.0f : value;
    }
}

