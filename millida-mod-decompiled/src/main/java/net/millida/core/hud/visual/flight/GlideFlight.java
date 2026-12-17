/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.flight;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.budget.EffectBudget;

public final class GlideFlight {
    public static final float MAX_ROLL = 30.0f;
    public static final float ROLL_PER_TURN = 0.18f;
    public static final float ROLL_FOLLOW = 5.0f;
    public static final float TURN_SMOOTHING = 0.35f;
    public static final float SPEED_SMOOTHING = 0.4f;
    public static final long MIN_STEP_MS = 20L;
    public static final long MAX_STEP_MS = 250L;
    public static final long SHOWN_GRACE_MS = 600L;
    public static final double WING_SPAN = 0.9;
    public static final double WING_HEIGHT = 0.35;
    public static final double LEAP_BLOCKS = 16.0;
    private static final GlideFlight CLIENT = new GlideFlight();
    private boolean gliding;
    private boolean placed;
    private double x;
    private double y;
    private double z;
    private float yaw;
    private long at;
    private float speed;
    private float turnRate;
    private float vx;
    private float vy;
    private float vz;
    private long glidedAt = Long.MIN_VALUE;
    private float roll;
    private long rollNanos = Long.MIN_VALUE;
    private final double[] tips = new double[6];

    public static GlideFlight client() {
        return CLIENT;
    }

    public void observe(boolean flying, double px, double py, double pz, float yawDegrees, long now) {
        if (this.placed) {
            long step = Math.max(20L, Math.min(250L, now - this.at));
            double dx = px - this.x;
            double dy = py - this.y;
            double dz = pz - this.z;
            if (dx * dx + dy * dy + dz * dz > 256.0) {
                this.speed = 0.0f;
                this.turnRate = 0.0f;
            } else {
                float perSecond = 1000.0f / (float)step;
                this.vx = (float)dx * perSecond;
                this.vy = (float)dy * perSecond;
                this.vz = (float)dz * perSecond;
                float measured = (float)Math.sqrt(this.vx * this.vx + this.vy * this.vy + this.vz * this.vz);
                this.speed += (measured - this.speed) * 0.4f;
                float turn = GlideFlight.wrap(yawDegrees - this.yaw) * perSecond;
                this.turnRate += ((flying ? turn : 0.0f) - this.turnRate) * 0.35f;
            }
        }
        this.x = px;
        this.y = py;
        this.z = pz;
        this.yaw = yawDegrees;
        this.at = now;
        this.placed = true;
        this.gliding = flying;
        if (flying) {
            this.glidedAt = now;
        }
    }

    static float wrap(float degrees) {
        float d = degrees % 360.0f;
        if (d >= 180.0f) {
            d -= 360.0f;
        } else if (d < -180.0f) {
            d += 360.0f;
        }
        return d;
    }

    public boolean gliding() {
        return this.gliding;
    }

    public float speed() {
        return this.speed;
    }

    public double altitude() {
        return this.y;
    }

    public float turnRate() {
        return this.turnRate;
    }

    public float vx() {
        return this.vx;
    }

    public float vy() {
        return this.vy;
    }

    public float vz() {
        return this.vz;
    }

    public boolean recentlyGliding(long now) {
        return this.glidedAt != Long.MIN_VALUE && now - this.glidedAt <= 600L;
    }

    public static float targetRoll(float turnRate, float strength) {
        float target = turnRate * 0.18f * strength;
        float limit = 30.0f * Math.max(0.0f, Math.min(1.5f, strength));
        return Math.max(-limit, Math.min(limit, target));
    }

    public float roll(long nanos, boolean allowed, float strength) {
        return this.roll(nanos, allowed, strength, 5.0f);
    }

    public float roll(long nanos, boolean allowed, float strength, float follow) {
        float target;
        float f = target = allowed && this.gliding ? GlideFlight.targetRoll(this.turnRate, strength) : 0.0f;
        if (this.rollNanos == Long.MIN_VALUE || nanos < this.rollNanos) {
            this.rollNanos = nanos;
            this.roll = allowed ? this.roll : 0.0f;
        }
        float dt = Math.min(0.25f, (float)(nanos - this.rollNanos) / 1.0E9f);
        this.rollNanos = nanos;
        this.roll += (target - this.roll) * (1.0f - (float)Math.exp(-follow * dt));
        if (!allowed && Math.abs(this.roll) < 0.01f) {
            this.roll = 0.0f;
        }
        return this.roll;
    }

    public float roll(long nanos) {
        boolean allowed;
        boolean bl = allowed = EffectBudget.cameraAllowed("elytra_effects") && HudHooks.bool("elytra_effects", "roll");
        if (!allowed && this.roll == 0.0f) {
            this.rollNanos = nanos;
            return 0.0f;
        }
        float smoothing = HudHooks.integer("elytra_effects", "rollSmoothing", 5);
        return this.roll(nanos, allowed, (float)HudHooks.integer("elytra_effects", "rollStrength", 50) / 100.0f, 5.0f * smoothing / 5.0f);
    }

    public float currentRoll() {
        return this.roll;
    }

    public double[] wingTips() {
        double radians = Math.toRadians(this.yaw);
        double rightX = -Math.cos(radians);
        double rightZ = -Math.sin(radians);
        double tilt = Math.sin(Math.toRadians(this.roll)) * 0.9;
        double height = this.y + 0.35;
        this.tips[0] = this.x - rightX * 0.9;
        this.tips[1] = height + tilt;
        this.tips[2] = this.z - rightZ * 0.9;
        this.tips[3] = this.x + rightX * 0.9;
        this.tips[4] = height - tilt;
        this.tips[5] = this.z + rightZ * 0.9;
        return this.tips;
    }

    public static boolean islandShown(long now) {
        if (!HudHooks.active("elytra_effects")) {
            return false;
        }
        ModuleState state = HudHooks.state("elytra_effects");
        return state != null && state.bool("island") && CLIENT.recentlyGliding(now);
    }

    public void reset() {
        this.gliding = false;
        this.placed = false;
        this.speed = 0.0f;
        this.turnRate = 0.0f;
        this.vx = 0.0f;
        this.vy = 0.0f;
        this.vz = 0.0f;
        this.glidedAt = Long.MIN_VALUE;
        this.roll = 0.0f;
        this.rollNanos = Long.MIN_VALUE;
    }
}

