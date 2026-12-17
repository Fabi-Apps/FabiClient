/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

public final class HudInertia {
    static final float STIFFNESS = 90.0f;
    static final float DAMPING = 11.0f;
    static final float STEP = 0.004166667f;
    static final long MAX_STEP_MILLIS = 100L;
    static final float GAIN_X = 10.0f;
    static final float GAIN_Y = 7.0f;
    static final float LIMIT_X = 6.0f;
    static final float LIMIT_Y = 4.0f;
    static final float TELEPORT_DEGREES = 90.0f;
    static final float REST_OFFSET = 0.02f;
    static final float REST_SPEED = 0.1f;
    private final float[] horizontal = new float[2];
    private final float[] vertical = new float[2];
    private boolean seen;
    private float lastYaw;
    private float lastPitch;
    private long lastAt;

    public void follow(boolean on, float yaw, float pitch, float strength, long now) {
        if (!on || Float.isNaN(yaw) || Float.isNaN(pitch)) {
            this.reset();
            return;
        }
        float power = Math.max(0.0f, Math.min(1.0f, strength));
        if (!this.seen) {
            this.seen = true;
            this.lastYaw = yaw;
            this.lastPitch = pitch;
            this.lastAt = now;
            return;
        }
        float turned = HudInertia.wrap(yaw - this.lastYaw);
        float tilted = pitch - this.lastPitch;
        long elapsed = Math.max(0L, Math.min(100L, now - this.lastAt));
        this.lastYaw = yaw;
        this.lastPitch = pitch;
        this.lastAt = now;
        if (Math.abs(turned) < 90.0f && Math.abs(tilted) < 90.0f) {
            this.horizontal[1] = this.horizontal[1] - turned * 10.0f * power;
            this.vertical[1] = this.vertical[1] - tilted * 7.0f * power;
        }
        float seconds = (float)elapsed / 1000.0f;
        HudInertia.step(this.horizontal, seconds, Math.max(1.0f, 6.0f * power));
        HudInertia.step(this.vertical, seconds, Math.max(1.0f, 4.0f * power));
    }

    public float x() {
        return this.horizontal[0];
    }

    public float y() {
        return this.vertical[0];
    }

    public void reset() {
        this.seen = false;
        this.horizontal[0] = 0.0f;
        this.horizontal[1] = 0.0f;
        this.vertical[0] = 0.0f;
        this.vertical[1] = 0.0f;
    }

    static void step(float[] spring, float seconds, float limit) {
        float left;
        float f = left = Float.isNaN(seconds) ? 0.0f : Math.max(0.0f, Math.min(0.1f, seconds));
        while (left > 0.0f) {
            float dt = Math.min(0.004166667f, left);
            spring[1] = spring[1] + (-90.0f * spring[0] - 11.0f * spring[1]) * dt;
            spring[0] = spring[0] + spring[1] * dt;
            if (spring[0] > limit || spring[0] < -limit) {
                spring[0] = Math.max(-limit, Math.min(limit, spring[0]));
                if (spring[0] * spring[1] > 0.0f) {
                    spring[1] = 0.0f;
                }
            }
            left -= dt;
        }
        if (spring[0] > limit || spring[0] < -limit) {
            spring[0] = Math.max(-limit, Math.min(limit, spring[0]));
        }
        if (Math.abs(spring[0]) < 0.02f && Math.abs(spring[1]) < 0.1f) {
            spring[0] = 0.0f;
            spring[1] = 0.0f;
        }
    }

    static float wrap(float degrees) {
        float turned = degrees % 360.0f;
        if (turned > 180.0f) {
            turned -= 360.0f;
        } else if (turned < -180.0f) {
            turned += 360.0f;
        }
        return turned;
    }
}

