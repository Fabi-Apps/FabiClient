/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.cinema;

public final class TiltMotion {
    public static final String SOFT = "soft";
    public static final String NORMAL = "normal";
    public static final String STRONG = "strong";
    public static final String CUSTOM = "custom";
    static final float STRAFE_FULL_SPEED = 0.28f;
    static final float STRAFE_MAX_ROLL = 6.0f;
    static final float TURN_GAIN = 0.012f;
    static final float TURN_DECAY_PER_SECOND = 6.0f;
    static final float TURN_MAX_ROLL = 5.0f;
    static final float LAND_START_SPEED = 0.3f;
    static final float LAND_DEGREES_PER_SPEED = 8.0f;
    static final float LAND_MAX_PITCH = 6.0f;
    static final float LANDED_SPEED = 0.05f;
    static final float LAND_RISE_MS = 40.0f;
    static final float LAND_FALL_MS = 220.0f;
    static final long LAND_LIFE_MS = 1200L;
    static final double TELEPORT_PER_TICK = 4.0;
    static final float MAX_FRAME_SECONDS = 0.25f;
    static final float SETTLED = 0.001f;
    private boolean known;
    private double lastX;
    private double lastY;
    private double lastZ;
    private float lastYaw;
    private float lastVy;
    private float turnStore;
    private long turnAt = Long.MIN_VALUE;
    private float rollTarget;
    private float landAmplitude;
    private long landAt = Long.MIN_VALUE;
    private float roll;
    private long frameNanos = Long.MIN_VALUE;
    private int smoothing = 5;

    public synchronized void observe(boolean moving, double x, double y, double z, float yaw, Strength strength, long now) {
        this.smoothing = strength.smoothing;
        if (!moving) {
            this.known = false;
            this.rollTarget = 0.0f;
            this.turnStore = 0.0f;
            return;
        }
        if (!this.known) {
            this.remember(x, y, z, yaw);
            this.known = true;
            this.turnAt = now;
            return;
        }
        double dx = x - this.lastX;
        double dy = y - this.lastY;
        double dz = z - this.lastZ;
        if (dx * dx + dy * dy + dz * dz > 16.0) {
            this.remember(x, y, z, yaw);
            this.lastVy = 0.0f;
            return;
        }
        double yawRadians = Math.toRadians(yaw);
        float right = (float)(dx * -Math.cos(yawRadians) + dz * -Math.sin(yawRadians));
        float strafe = TiltMotion.clamp(right / 0.28f, -1.0f, 1.0f) * 6.0f * strength.strafe;
        float seconds = this.turnAt == Long.MIN_VALUE ? 0.0f : Math.min(0.25f, (float)(now - this.turnAt) / 1000.0f);
        this.turnAt = now;
        this.turnStore *= (float)Math.exp(-6.0f * seconds);
        this.turnStore = TiltMotion.clamp(this.turnStore + TiltMotion.wrap(yaw - this.lastYaw) * 0.012f, -1.0f, 1.0f);
        float eased = 1.0f - (1.0f - Math.abs(this.turnStore)) * (1.0f - Math.abs(this.turnStore));
        float turn = Math.signum(this.turnStore) * eased * 5.0f * strength.turn;
        this.rollTarget = strafe + turn;
        float vy = (float)dy;
        if (this.lastVy < -0.3f && vy > -0.05f && strength.landing > 0.0f) {
            this.landAmplitude = Math.min(6.0f, (-this.lastVy - 0.3f) * 8.0f) * strength.landing;
            this.landAt = now;
        }
        this.lastVy = vy;
        this.remember(x, y, z, yaw);
    }

    public synchronized float roll(long nanos) {
        float seconds = this.frameNanos == Long.MIN_VALUE ? 0.0f : Math.max(0.0f, Math.min(0.25f, (float)(nanos - this.frameNanos) / 1.0E9f));
        this.frameNanos = nanos;
        float rate = 4.0f + (float)(10 - Math.max(1, Math.min(10, this.smoothing))) * 2.0f;
        this.roll += (this.rollTarget - this.roll) * (1.0f - (float)Math.exp(-rate * seconds));
        if (Math.abs(this.roll) < 0.001f && Math.abs(this.rollTarget) < 0.001f) {
            this.roll = 0.0f;
        }
        return this.roll;
    }

    public synchronized float pitch(long now) {
        return TiltMotion.landing(this.landAmplitude, now - this.landAt, this.landAt != Long.MIN_VALUE);
    }

    static float landing(float amplitude, long age, boolean started) {
        if (!started || age < 0L || age > 1200L || amplitude <= 0.0f) {
            return 0.0f;
        }
        float rise = 1.0f - (float)Math.exp((float)(-age) / 40.0f);
        float fall = (float)Math.exp((float)(-age) / 220.0f);
        return amplitude * rise * fall;
    }

    public synchronized void reset() {
        this.known = false;
        this.rollTarget = 0.0f;
        this.roll = 0.0f;
        this.turnStore = 0.0f;
        this.landAt = Long.MIN_VALUE;
        this.landAmplitude = 0.0f;
        this.frameNanos = Long.MIN_VALUE;
        this.lastVy = 0.0f;
    }

    private void remember(double x, double y, double z, float yaw) {
        this.lastX = x;
        this.lastY = y;
        this.lastZ = z;
        this.lastYaw = yaw;
    }

    static float wrap(float degrees) {
        float value = degrees % 360.0f;
        if (value >= 180.0f) {
            value -= 360.0f;
        }
        if (value < -180.0f) {
            value += 360.0f;
        }
        return value;
    }

    static float clamp(float value, float min, float max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static final class Strength {
        public float strafe;
        public float turn;
        public float landing;
        public int smoothing = 5;

        public void preset(String id, int customStrafe, int customTurn, int customLanding) {
            if (TiltMotion.SOFT.equals(id)) {
                this.set(0.4f, 0.3f, 0.4f);
            } else if (TiltMotion.STRONG.equals(id)) {
                this.set(1.0f, 1.0f, 1.0f);
            } else if (TiltMotion.CUSTOM.equals(id)) {
                this.set((float)customStrafe / 100.0f, (float)customTurn / 100.0f, (float)customLanding / 100.0f);
            } else {
                this.set(0.7f, 0.6f, 0.7f);
            }
        }

        void set(float strafe, float turn, float landing) {
            this.strafe = strafe;
            this.turn = turn;
            this.landing = landing;
        }
    }
}

