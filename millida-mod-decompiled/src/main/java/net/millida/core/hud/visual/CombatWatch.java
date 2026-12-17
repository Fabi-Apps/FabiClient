/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import net.millida.core.hud.visual.VisualFrame;

public final class CombatWatch {
    static final long HIT_WINDOW_MS = 700L;
    static final long KILL_WINDOW_MS = 3000L;
    public static final long MARKER_MS = 4000L;
    static final int FRESH_HURT = 8;
    private int targetId = -1;
    private boolean swingPending;
    private long swingAt;
    private boolean everHit;
    private long hitAt;
    private int lastHurt = -1;
    private boolean killed;
    private boolean hit;
    private boolean kill;
    private boolean swingFresh;
    private boolean blockingAtSwing;
    private boolean shield;

    public void swing(boolean started, int aimedId, long now) {
        if (!started || aimedId == -1) {
            return;
        }
        if (aimedId != this.targetId) {
            this.targetId = aimedId;
            this.lastHurt = -1;
            this.everHit = false;
            this.killed = false;
        }
        this.swingPending = true;
        this.swingAt = now;
        this.swingFresh = true;
        this.blockingAtSwing = false;
    }

    public int watchedId() {
        return this.targetId;
    }

    public void observe(VisualFrame.Target target, long now) {
        this.hit = false;
        this.kill = false;
        this.shield = false;
        if (this.targetId == -1) {
            return;
        }
        if (this.swingFresh && target.present) {
            this.blockingAtSwing = target.blocking;
            this.swingFresh = false;
        }
        if (this.swingPending && now - this.swingAt > 700L) {
            this.swingPending = false;
        }
        if (!target.present) {
            if (!(this.swingPending || this.everHit && now - this.hitAt <= 3000L)) {
                this.reset();
            }
            return;
        }
        boolean fresh = this.lastHurt < 0 ? target.hurtTime >= 8 : target.hurtTime > this.lastHurt;
        this.lastHurt = target.hurtTime;
        if (fresh && this.swingPending) {
            this.hit = true;
            this.everHit = true;
            this.hitAt = now;
            this.swingPending = false;
        }
        if (this.swingPending && this.blockingAtSwing && target.present && !target.blocking && !this.hit) {
            this.shield = true;
            this.blockingAtSwing = false;
        }
        if (target.dead && !this.killed && this.everHit && now - this.hitAt <= 3000L) {
            this.kill = true;
            this.killed = true;
        }
    }

    public boolean hit() {
        return this.hit;
    }

    public boolean kill() {
        return this.kill;
    }

    public boolean shieldDown() {
        return this.shield;
    }

    public boolean marked(VisualFrame.Target target, long now) {
        return this.targetId != -1 && this.everHit && now - this.hitAt <= 4000L && target.present && !target.dead && target.inSight;
    }

    public void reset() {
        this.targetId = -1;
        this.swingPending = false;
        this.everHit = false;
        this.lastHurt = -1;
        this.killed = false;
        this.hit = false;
        this.kill = false;
        this.swingFresh = false;
        this.blockingAtSwing = false;
        this.shield = false;
    }
}

