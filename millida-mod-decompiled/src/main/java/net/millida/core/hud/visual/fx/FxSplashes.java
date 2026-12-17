/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxSites;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class FxSplashes {
    static final int BODIES = 24;
    static final float BODY_RADIUS = 16.0f;
    static final int BODY_MS = 100;
    static final float STALE_S = 0.5f;
    static final float PLUNGE_SPEED = 2.5f;
    static final float PLUNGE_FULL = 12.0f;
    static final float WADE_SPEED = 1.4f;
    static final float FAST_SPEED = 4.0f;
    static final float WARP_SPEED = 40.0f;
    static final int WAKE_MS = 220;
    static final int RADIUS = 12;
    static final int ROWS = 25;
    static final int RAIN_TRIES = 10;
    static final int RAIN_UP = 3;
    static final int RAIN_DOWN = 5;
    static final int FALL_UP = 5;
    static final int FALL_DOWN = 5;
    static final int FEET = 16;
    static final int FEET_LOW = 6;
    static final float LIFT = 0.02f;
    static final int WATER = -3151361;
    static final int FOAM = -1;
    public boolean on;
    public int amount = 100;
    public boolean ripples = true;
    public boolean waterfalls = true;
    private final Random random;
    private final FxPool.Spec spec = new FxPool.Spec();
    private final double[] seen = new double[120];
    private final int[] id = new int[24];
    private final double[] lastX = new double[24];
    private final double[] lastY = new double[24];
    private final double[] lastZ = new double[24];
    private final boolean[] wet = new boolean[24];
    private final boolean[] kept = new boolean[24];
    private final long[] wakeAt = new long[24];
    private final int[] footX = new int[16];
    private final int[] footY = new int[16];
    private final int[] footZ = new int[16];
    private final boolean[] footWet = new boolean[16];
    private int tracked;
    private int feet;
    private int row;
    private long bodiesAt = -4611686018427387904L;
    static final int QUIET = 0;
    static final int PLUNGE = 1;
    static final int WAKE = 2;

    FxSplashes(Random random) {
        this.random = random;
    }

    void reset() {
        this.tracked = 0;
        this.feet = 0;
        this.row = 0;
        this.bodiesAt = -4611686018427387904L;
    }

    int tracked() {
        return this.tracked;
    }

    int feet() {
        return this.feet;
    }

    static int verdict(boolean wasWet, boolean isWet, float fallSpeed, float speed) {
        if (!isWet || speed > 40.0f) {
            return 0;
        }
        if (!wasWet && fallSpeed >= 2.5f) {
            return 1;
        }
        return speed >= 1.4f ? 2 : 0;
    }

    void bodies(WorldProbe probe, FxPool pool, int limit, double px, double py, double pz, long now, boolean low) {
        int i;
        if (!this.on) {
            this.reset();
            return;
        }
        if (now - this.bodiesAt < 100L) {
            return;
        }
        float dt = (float)(now - this.bodiesAt) / 1000.0f;
        boolean stale = dt > 0.5f;
        this.bodiesAt = now;
        float share = this.share(low);
        int count = Math.min(24, probe.bodies(px, py, pz, 16.0, this.seen));
        for (i = 0; i < this.tracked; ++i) {
            this.kept[i] = false;
        }
        for (int n = 0; n < count; ++n) {
            int at = n * 5;
            int body = (int)this.seen[at];
            double bx = this.seen[at + 1];
            double by = this.seen[at + 2];
            double bz = this.seen[at + 3];
            float width = (float)this.seen[at + 4];
            double surface = FxSites.bodySurface(probe, bx, by, bz);
            boolean inWater = !Double.isNaN(surface);
            int slot = this.find(body);
            if (slot < 0) {
                if (this.tracked == 24) continue;
                slot = this.tracked++;
                this.id[slot] = body;
                this.wakeAt[slot] = now;
            } else if (!stale) {
                float fallSpeed = (float)((this.lastY[slot] - by) / (double)dt);
                double dx = bx - this.lastX[slot];
                double dz = bz - this.lastZ[slot];
                float speed = (float)(Math.sqrt(dx * dx + dz * dz) / (double)dt);
                int verdict = FxSplashes.verdict(this.wet[slot], inWater, fallSpeed, speed);
                if (verdict == 1) {
                    this.plunge(pool, limit, bx, surface, bz, width, FxEase.clamp(fallSpeed / 12.0f), share, now);
                    this.wakeAt[slot] = now;
                } else if (verdict == 2 && (float)(now - this.wakeAt[slot]) >= 220.0f / Math.max(0.25f, share)) {
                    this.wake(pool, limit, bx, surface, bz, width, speed >= 4.0f, now);
                    this.wakeAt[slot] = now;
                }
            }
            this.lastX[slot] = bx;
            this.lastY[slot] = by;
            this.lastZ[slot] = bz;
            this.wet[slot] = inWater;
            this.kept[slot] = true;
        }
        for (i = 0; i < this.tracked; ++i) {
            if (this.kept[i]) continue;
            int last = --this.tracked;
            this.id[i] = this.id[last];
            this.lastX[i] = this.lastX[last];
            this.lastY[i] = this.lastY[last];
            this.lastZ[i] = this.lastZ[last];
            this.wet[i] = this.wet[last];
            this.kept[i] = this.kept[last];
            this.wakeAt[i] = this.wakeAt[last];
            --i;
        }
    }

    private int find(int body) {
        for (int i = 0; i < this.tracked; ++i) {
            if (this.id[i] != body) continue;
            return i;
        }
        return -1;
    }

    private float share(boolean low) {
        return (low ? 0.5f : 1.0f) * (float)this.amount / 100.0f;
    }

    void sample(WorldProbe probe, FxPool pool, int limit, double px, double py, double pz, boolean raining, long now, int periodMs, boolean low) {
        if (!this.on) {
            return;
        }
        int bx = FxSites.floor(px);
        int by = FxSites.floor(py);
        int bz = FxSites.floor(pz);
        float share = this.share(low);
        if (this.ripples && raining) {
            int tries = Math.round(10.0f * share);
            for (int attempt = 0; attempt < tries; ++attempt) {
                int cz;
                double sx = px + (this.random.nextDouble() * 2.0 - 1.0) * 12.0;
                double sz = pz + (this.random.nextDouble() * 2.0 - 1.0) * 12.0;
                int cx = FxSites.floor(sx);
                int top = FxSites.waterTop(probe, cx, cz = FxSites.floor(sz), by + 3, by - 5);
                if (top == -2147483647 || !probe.rainsAt(cx, top + 1, cz)) continue;
                this.ripple(pool, limit, sx, (double)top + 0.8888888888888888 + (double)0.02f, sz, now + (long)this.random.nextInt(periodMs));
            }
        }
        if (!this.waterfalls) {
            this.feet = 0;
            return;
        }
        this.sweep(probe, bx, by, bz, low ? 6 : 16);
        for (int i = 0; i < this.feet; ++i) {
            this.spray(pool, limit, (double)this.footX[i] + 0.5, FxSites.restingHeight(this.footWet[i] ? 2 : 1, this.footY[i]) + (double)0.02f, (double)this.footZ[i] + 0.5, this.footWet[i], share, now, periodMs);
        }
    }

    private void sweep(WorldProbe probe, int bx, int by, int bz, int cap) {
        int z = bz - 12 + this.row;
        this.row = (this.row + 1) % 25;
        for (int i = 0; i < this.feet; ++i) {
            if (this.footZ[i] != z && Math.abs(this.footX[i] - bx) <= 12 && Math.abs(this.footZ[i] - bz) <= 12) continue;
            int last = --this.feet;
            this.footX[i] = this.footX[last];
            this.footY[i] = this.footY[last];
            this.footZ[i] = this.footZ[last];
            this.footWet[i] = this.footWet[last];
            --i;
        }
        for (int x = bx - 12; x <= bx + 12 && this.feet < cap; ++x) {
            int foot = FxSites.waterfallFoot(probe, x, z, by + 5, by - 5);
            if (foot == -2147483647) continue;
            this.footX[this.feet] = x;
            this.footY[this.feet] = foot;
            this.footZ[this.feet] = z;
            this.footWet[this.feet] = FxSites.wet(probe.kind(x, foot, z));
            ++this.feet;
        }
    }

    private void plunge(FxPool pool, int limit, double x, double surface, double z, float width, float power, float share, long now) {
        float reach = Math.max(0.3f, width);
        double level = surface + (double)0.02f;
        for (int ring = 0; ring < 2; ++ring) {
            this.spec.reset(1, 1, now + (long)(ring * 130), 720).at(x, level + (double)ring * 0.004, z).size(reach * 0.4f, reach * 0.7f + 0.5f + power * (1.0f - (float)ring * 0.35f)).colors(-1, -3151361);
            this.spec.alpha = 0.85f - (float)ring * 0.25f;
            this.spec.fadeFrom = 0.3f;
            pool.spawn(this.spec, limit);
        }
        this.spec.reset(0, 0, now, 320).at(x, level + 0.1, z).size(reach * 0.3f, reach * 0.6f + 0.4f * power).colors(-1, -3151361);
        this.spec.alpha = 0.3f;
        this.spec.fadeFrom = 0.15f;
        pool.spawn(this.spec, limit);
        int drops = Math.round((4.0f + 10.0f * power) * share);
        for (int n = 0; n < drops; ++n) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            float out = (0.8f + this.random.nextFloat() * 1.4f) * (0.5f + power);
            this.drop(pool, limit, x + Math.cos(angle) * (double)reach * 0.3, level, z + Math.sin(angle) * (double)reach * 0.3, (float)Math.cos(angle) * out, (2.5f + this.random.nextFloat() * 2.0f) * (0.6f + power * 0.6f), (float)Math.sin(angle) * out, now);
        }
    }

    private void wake(FxPool pool, int limit, double x, double surface, double z, float width, boolean fast, long now) {
        float reach = Math.max(0.3f, width);
        double level = surface + (double)0.02f;
        this.spec.reset(1, 1, now, 850).at(x, level, z).size(reach * 0.35f, reach * 0.6f + 0.45f).colors(-1, -3151361);
        this.spec.alpha = 0.55f;
        this.spec.fadeFrom = 0.25f;
        pool.spawn(this.spec, limit);
        if (!fast) {
            return;
        }
        for (int n = 0; n < 2; ++n) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            this.drop(pool, limit, x, level, z, (float)Math.cos(angle) * 0.9f, 1.6f + this.random.nextFloat(), (float)Math.sin(angle) * 0.9f, now);
        }
    }

    private void ripple(FxPool pool, int limit, double x, double level, double z, long at) {
        this.spec.reset(1, 1, at, 560).at(x, level, z).size(0.04f, 0.26f + this.random.nextFloat() * 0.1f).colors(-1, -3151361);
        this.spec.alpha = 0.6f;
        this.spec.fadeFrom = 0.3f;
        pool.spawn(this.spec, limit);
        this.drop(pool, limit, x, level, z, 0.0f, 1.3f + this.random.nextFloat() * 0.6f, 0.0f, at);
    }

    private void spray(FxPool pool, int limit, double x, double level, double z, boolean water, float share, long now, int periodMs) {
        this.spec.reset(0, 0, now + (long)this.random.nextInt(periodMs), 1100).at(x + (this.random.nextDouble() - 0.5) * 0.6, level + 0.15, z + (this.random.nextDouble() - 0.5) * 0.6).velocity((this.random.nextFloat() - 0.5f) * 0.3f, 0.3f + this.random.nextFloat() * 0.2f, (this.random.nextFloat() - 0.5f) * 0.3f).size(0.22f, 0.75f).colors(-1, -3151361);
        this.spec.alpha = 0.16f;
        this.spec.fadeFrom = 0.2f;
        pool.spawn(this.spec, limit);
        if (water) {
            this.spec.reset(1, 1, now + (long)this.random.nextInt(periodMs), 800).at(x, level, z).size(0.25f, 0.8f).colors(-1, -3151361);
            this.spec.alpha = 0.4f;
            this.spec.fadeFrom = 0.25f;
            pool.spawn(this.spec, limit);
        }
        int drops = Math.round(2.0f * share);
        for (int n = 0; n < drops; ++n) {
            double angle = this.random.nextDouble() * Math.PI * 2.0;
            float out = 0.6f + this.random.nextFloat() * 0.8f;
            this.drop(pool, limit, x, level, z, (float)Math.cos(angle) * out, 1.2f + this.random.nextFloat() * 1.2f, (float)Math.sin(angle) * out, now + (long)this.random.nextInt(periodMs));
        }
    }

    private void drop(FxPool pool, int limit, double x, double level, double z, float vx, float vy, float vz, long at) {
        this.spec.reset(0, 0, at, 420 + this.random.nextInt(260)).at(x, level, z).velocity(vx, vy, vz).size(0.04f, 0.018f).colors(-1, -3151361);
        this.spec.gravity = -11.0f;
        this.spec.alpha = 0.8f;
        this.spec.flags = 32;
        pool.spawn(this.spec, limit);
    }
}

