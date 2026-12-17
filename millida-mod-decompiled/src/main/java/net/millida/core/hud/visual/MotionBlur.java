/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class MotionBlur {
    static final float FULL_SPEED = 240.0f;
    static final float CEILING_BASE = 0.2f;
    static final float CEILING_STEP = 0.05f;
    static final float SMOOTHING = 18.0f;
    static final long MAX_GAP_NANOS = 250000000L;
    public static final int LEVELS = 10;
    private boolean started;
    private float lastYaw;
    private float lastPitch;
    private long lastNanos;
    private float speed;

    public float keep(int strength, float yaw, float pitch, long nanos) {
        if (!this.started) {
            this.started = true;
            this.lastYaw = yaw;
            this.lastPitch = pitch;
            this.lastNanos = nanos;
            return 0.0f;
        }
        long gap = nanos - this.lastNanos;
        float yawStep = MotionBlur.wrap(yaw - this.lastYaw);
        float pitchStep = pitch - this.lastPitch;
        this.lastYaw = yaw;
        this.lastPitch = pitch;
        this.lastNanos = nanos;
        if (gap <= 0L || gap > 250000000L) {
            this.speed = 0.0f;
            return 0.0f;
        }
        float seconds = (float)gap / 1.0E9f;
        float now = (float)Math.sqrt(yawStep * yawStep + pitchStep * pitchStep) / seconds;
        float follow = Math.min(1.0f, 18.0f * seconds);
        this.speed += (now - this.speed) * follow;
        return MotionBlur.ceiling(strength) * Math.min(1.0f, this.speed / 240.0f);
    }

    public static float ceiling(int strength) {
        int clamped = Math.max(1, Math.min(10, strength));
        return 0.2f + 0.05f * (float)clamped;
    }

    public static int level(float keep) {
        return Math.max(0, Math.min(10, Math.round(keep / MotionBlur.levelStep())));
    }

    public static float levelStep() {
        return MotionBlur.ceiling(10) / 10.0f;
    }

    static float wrap(float degrees) {
        float value = degrees % 360.0f;
        if (value > 180.0f) {
            value -= 360.0f;
        } else if (value < -180.0f) {
            value += 360.0f;
        }
        return value;
    }
}

