/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.fight;

public final class CritWatch {
    public static final long LAND_WINDOW_MILLIS = 1000L;
    static final long SAME_TICK_MILLIS = 50L;
    static final float FULL_CHARGE = 0.9f;
    private static final CritWatch CLIENT = new CritWatch();
    private boolean readyBefore;
    private long swingAt = -1L;
    private boolean swingCrit;

    public static CritWatch client() {
        return CLIENT;
    }

    public synchronized void tick(long now, boolean swingStarted, double fallDistance, boolean inFluid, boolean sprinting, float attackStrength) {
        if (swingStarted) {
            this.swingAt = now;
            this.swingCrit = this.readyBefore;
        }
        this.readyBefore = CritWatch.ready(fallDistance, inFluid, sprinting, attackStrength);
    }

    static boolean ready(double fallDistance, boolean inFluid, boolean sprinting, float attackStrength) {
        if (!(fallDistance > 0.0) || inFluid) {
            return false;
        }
        boolean chargeless = attackStrength < 0.0f;
        return chargeless || attackStrength > 0.9f && !sprinting;
    }

    public synchronized boolean crit(long landedAt) {
        return this.swingCrit && this.swingAt >= 0L && landedAt + 50L >= this.swingAt && landedAt - this.swingAt <= 1000L;
    }

    public synchronized void reset() {
        this.readyBefore = false;
        this.swingAt = -1L;
        this.swingCrit = false;
    }
}

