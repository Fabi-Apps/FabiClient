/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.impact;

public final class HitStop {
    public static final int MIN_MS = 100;
    public static final int MAX_MS = 300;
    static final float RISE = 0.12f;
    static final float HOLD = 0.38f;
    static final float MAX_ZOOM = 0.07f;
    static final float MAX_JITTER_DEGREES = 1.2f;
    static final float FLASH_SHARE = 0.4f;
    static final float JITTER_HZ = 38.0f;
    private static final HitStop CLIENT = new HitStop();
    private long startedAt = Long.MIN_VALUE;
    private long duration = 100L;
    private float strength = 1.0f;
    private float flashPower;

    public static HitStop client() {
        return CLIENT;
    }

    public synchronized void trigger(long now, int durationMs, float strength, float flash) {
        this.startedAt = now;
        this.duration = Math.max(100, Math.min(300, durationMs));
        this.strength = HitStop.clamp(strength);
        this.flashPower = HitStop.clamp(flash);
    }

    public synchronized void reset() {
        this.startedAt = Long.MIN_VALUE;
    }

    public synchronized float progress(long now) {
        if (this.startedAt == Long.MIN_VALUE || now < this.startedAt || now - this.startedAt >= this.duration) {
            return -1.0f;
        }
        return (float)(now - this.startedAt) / (float)this.duration;
    }

    public boolean active(long now) {
        return this.progress(now) >= 0.0f;
    }

    static float shape(float progress) {
        if (progress < 0.0f || progress >= 1.0f) {
            return 0.0f;
        }
        if (progress < 0.12f) {
            float t = progress / 0.12f;
            return 1.0f - (1.0f - t) * (1.0f - t);
        }
        if (progress < 0.5f) {
            return 1.0f;
        }
        float t = (progress - 0.12f - 0.38f) / 0.5f;
        float eased = t * t * (3.0f - 2.0f * t);
        return 1.0f - eased;
    }

    public float zoom(long now) {
        float progress = this.progress(now);
        return progress < 0.0f ? 0.0f : HitStop.shape(progress) * this.strengthNow() * 0.07f;
    }

    public float yaw(long now) {
        return this.jitter(now, 0.0f);
    }

    public float pitch(long now) {
        return this.jitter(now, 1.7f);
    }

    private float jitter(long now, float phase) {
        float progress = this.progress(now);
        if (progress < 0.0f) {
            return 0.0f;
        }
        float decay = (1.0f - progress) * (1.0f - progress);
        double angle = (double)(now - this.startedAtNow()) / 1000.0 * 38.0 + (double)phase;
        return (float)Math.sin(angle) * decay * this.strengthNow() * 1.2f;
    }

    public float flash(long now) {
        float progress = this.progress(now);
        float power = this.flashNow();
        if (progress < 0.0f || power <= 0.0f || progress >= 0.4f) {
            return 0.0f;
        }
        float left = 1.0f - progress / 0.4f;
        return left * left * power;
    }

    private synchronized long startedAtNow() {
        return this.startedAt;
    }

    private synchronized float strengthNow() {
        return this.strength;
    }

    private synchronized float flashNow() {
        return this.flashPower;
    }

    private static float clamp(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}

