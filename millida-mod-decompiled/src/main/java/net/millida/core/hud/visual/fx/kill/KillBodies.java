/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.hud.visual.fx.kill.KillSpot;

public final class KillBodies {
    static final int SLOTS = 8;
    static final long KEEP_MS = 4000L;
    static final float LYING_SHARE = 0.5f;
    private static final KillBodies CLIENT = new KillBodies();
    private final int[] entity = new int[8];
    private final long[] started = new long[8];
    private final long[] hideAt = new long[8];
    private final double[] originX = new double[8];
    private final double[] originZ = new double[8];
    private final double[] bodyX = new double[8];
    private final double[] bodyZ = new double[8];
    private final boolean[] seen = new boolean[8];
    private final boolean[] used = new boolean[8];

    public static KillBodies client() {
        return CLIENT;
    }

    int take(KillSpot spot, long hideDelayMs) {
        if (spot.entity < 0) {
            return -1;
        }
        int slot = 0;
        for (int i = 0; i < 8; ++i) {
            if (!this.used[i] || spot.now - this.started[i] > 4000L) {
                slot = i;
                break;
            }
            if (this.started[i] >= this.started[slot]) continue;
            slot = i;
        }
        this.used[slot] = true;
        this.entity[slot] = spot.entity;
        this.started[slot] = spot.now;
        this.hideAt[slot] = spot.now + Math.max(0L, hideDelayMs);
        this.originX[slot] = spot.x;
        this.originZ[slot] = spot.z;
        this.seen[slot] = false;
        return slot;
    }

    public void see(int target, double feetX, double feetZ, float bodyYawDegrees, float height) {
        for (int i = 0; i < 8; ++i) {
            if (!this.used[i] || this.entity[i] != target || this.stale(i) || this.seen[i] && FxScene.client().now() >= this.hideAt[i]) continue;
            double yaw = Math.toRadians(bodyYawDegrees);
            double reach = height * 0.5f;
            this.bodyX[i] = feetX + Math.cos(yaw) * reach;
            this.bodyZ[i] = feetZ + Math.sin(yaw) * reach;
            this.seen[i] = true;
        }
    }

    public boolean hides(int target) {
        long now = FxScene.client().now();
        for (int i = 0; i < 8; ++i) {
            if (!this.used[i] || this.entity[i] != target || this.stale(i) || now < this.hideAt[i]) continue;
            return true;
        }
        return false;
    }

    double shiftX(int slot) {
        return this.valid(slot) ? this.bodyX[slot] - this.originX[slot] : 0.0;
    }

    double shiftZ(int slot) {
        return this.valid(slot) ? this.bodyZ[slot] - this.originZ[slot] : 0.0;
    }

    private boolean valid(int slot) {
        return slot >= 0 && slot < 8 && this.used[slot] && this.seen[slot] && !this.stale(slot);
    }

    private boolean stale(int slot) {
        return FxScene.client().now() - this.started[slot] > 4000L;
    }
}

