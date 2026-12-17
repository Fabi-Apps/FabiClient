/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import net.millida.core.hud.HudSnapshot;

public final class HudTracker {
    static final long COMBO_TIMEOUT_MILLIS = 2000L;
    static final long REACH_SHOWN_MILLIS = 3000L;
    static final int TICKS_PER_SECOND = 20;
    static final int HURT_START = 9;
    public static final long TARGET_MEMORY_MILLIS = 10000L;
    private boolean seen;
    private double lastX;
    private double lastY;
    private double lastZ;
    private double speed;
    private double horizontalSpeed;
    private int combo;
    private long lastHitAt;
    private double reach = -1.0;
    private long reachAt;
    private int lastAimHurt;
    private int lastSelfHurt;
    private long sessionStart = -1L;
    private boolean alive = true;
    private double[] death;
    private String deathDimension;
    private Object lastHit;
    private long lastHitEntityAt;
    private Object landedOn;

    public void tick(HudSnapshot game, long now) {
        boolean living;
        if (!game.inWorld) {
            this.seen = false;
            this.sessionStart = -1L;
            this.combo = 0;
            this.lastHit = null;
            this.landedOn = null;
            return;
        }
        if (this.sessionStart < 0L) {
            this.sessionStart = now;
        }
        if (this.seen) {
            double dx = game.x - this.lastX;
            double dy = game.y - this.lastY;
            double dz = game.z - this.lastZ;
            this.horizontalSpeed = Math.sqrt(dx * dx + dz * dz) * 20.0;
            this.speed = Math.sqrt(dx * dx + dy * dy + dz * dz) * 20.0;
        }
        this.seen = true;
        this.lastX = game.x;
        this.lastY = game.y;
        this.lastZ = game.z;
        boolean landed = game.aimDistance >= 0.0 && game.aimHurtTime >= 9 && this.lastAimHurt < 9;
        Object object = this.landedOn = landed ? game.aimEntity : null;
        if (landed) {
            ++this.combo;
            this.lastHitAt = now;
            this.reach = game.aimDistance;
            this.reachAt = now;
            if (game.aimEntity != null) {
                this.lastHit = game.aimEntity;
                this.lastHitEntityAt = now;
            }
        }
        if (game.hurtTime >= 9 && this.lastSelfHurt < 9) {
            this.combo = 0;
        }
        if (this.combo > 0 && now - this.lastHitAt > 2000L) {
            this.combo = 0;
        }
        boolean bl = living = game.health != 0.0f;
        if (this.alive && !living) {
            this.death = new double[]{game.x, game.y, game.z};
            this.deathDimension = game.dimension;
        }
        this.alive = living;
        this.lastAimHurt = game.aimHurtTime;
        this.lastSelfHurt = game.hurtTime;
    }

    public double speed(boolean horizontalOnly) {
        return horizontalOnly ? this.horizontalSpeed : this.speed;
    }

    public int combo() {
        return this.combo;
    }

    public long comboHitAt() {
        return this.lastHitAt;
    }

    public static long comboWindowMillis() {
        return 2000L;
    }

    public double reach(long now) {
        return this.reach >= 0.0 && now - this.reachAt <= 3000L ? this.reach : -1.0;
    }

    public double[] death() {
        return this.death == null ? null : (double[])this.death.clone();
    }

    public Object lastHit(long now) {
        if (this.lastHit != null && now - this.lastHitEntityAt > 10000L) {
            this.lastHit = null;
        }
        return this.lastHit;
    }

    public Object landedThisTick() {
        return this.landedOn;
    }

    public long lastHitAt() {
        return this.lastHitEntityAt;
    }

    public String deathDimension() {
        return this.deathDimension;
    }

    public long sessionMillis(long now) {
        return this.sessionStart < 0L ? 0L : now - this.sessionStart;
    }
}

