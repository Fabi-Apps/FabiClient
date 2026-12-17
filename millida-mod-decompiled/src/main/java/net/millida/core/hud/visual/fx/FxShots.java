/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxImpacts;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.hud.visual.fx.FxTrail;

public final class FxShots {
    public static final int NONE = -1;
    public static final int ARROW = 0;
    public static final int TRIDENT = 1;
    public static final int PEARL = 2;
    public static final int SNOWBALL = 3;
    public static final int MAX = 16;
    public static final int MAX_LABELS = 8;
    public static final long LABEL_MS = 4000L;
    static final int FRESH_TICKS = 3;
    static final double OWN_REACH = 3.0;
    static final double STILL = 0.004;
    static final double FAR = 96.0;
    static final int TICK_MS = 50;
    static final int MIN_TRAIL_MS = 300;
    private static final FxShots CLIENT = new FxShots(new Random());
    private final FxImpacts impacts;
    private final FxLook trailLook = new FxLook();
    private final FxLook hitLook = new FxLook();
    private final FxPool.Spec spec = new FxPool.Spec();
    private final int[] id = new int[16];
    private final int[] kind = new int[16];
    private final double[] x = new double[16];
    private final double[] y = new double[16];
    private final double[] z = new double[16];
    private final double[] px = new double[16];
    private final double[] py = new double[16];
    private final double[] pz = new double[16];
    private final double[] ox = new double[16];
    private final double[] oy = new double[16];
    private final double[] oz = new double[16];
    private final float[] vx = new float[16];
    private final float[] vy = new float[16];
    private final float[] vz = new float[16];
    private final int[] ticks = new int[16];
    private final boolean[] seen = new boolean[16];
    private final boolean[] landed = new boolean[16];
    private int count;
    private double eyeX;
    private double eyeY;
    private double eyeZ;
    private final double[] labelX = new double[8];
    private final double[] labelY = new double[8];
    private final double[] labelZ = new double[8];
    private final float[] labelDistance = new float[8];
    private final long[] labelAt = new long[8];
    private int labels;

    FxShots(Random random) {
        this.impacts = new FxImpacts(random);
    }

    public static FxShots client() {
        return CLIENT;
    }

    public static boolean wanted() {
        return FxShots.trailsOn() || FxShots.hitsOn();
    }

    static boolean trailsOn() {
        return HudHooks.active("trails") && HudHooks.bool("trails", "projectiles");
    }

    static boolean hitsOn() {
        return HudHooks.active("hit_particles") && (HudHooks.bool("hit_particles", "projectiles") || HudHooks.bool("hit_particles", "arrowLabel"));
    }

    public void reset() {
        this.count = 0;
        this.labels = 0;
    }

    public void begin(double eyesX, double eyesY, double eyesZ) {
        this.eyeX = eyesX;
        this.eyeY = eyesY;
        this.eyeZ = eyesZ;
        for (int i = 0; i < this.count; ++i) {
            this.seen[i] = false;
        }
    }

    public void see(int entityId, int shotKind, double ex, double ey, double ez, int age) {
        if (shotKind == -1) {
            return;
        }
        for (int i = 0; i < this.count; ++i) {
            if (this.id[i] != entityId) continue;
            this.seen[i] = true;
            this.x[i] = ex;
            this.y[i] = ey;
            this.z[i] = ez;
            return;
        }
        if (this.count >= 16 || age > 3) {
            return;
        }
        double dx = ex - this.eyeX;
        double dy = ey - this.eyeY;
        double dz = ez - this.eyeZ;
        if (dx * dx + dy * dy + dz * dz > 9.0) {
            return;
        }
        int i = this.count++;
        this.id[i] = entityId;
        this.kind[i] = shotKind;
        this.x[i] = ex;
        this.y[i] = ey;
        this.z[i] = ez;
        this.px[i] = ex;
        this.py[i] = ey;
        this.pz[i] = ez;
        this.ox[i] = ex;
        this.oy[i] = ey;
        this.oz[i] = ez;
        this.vx[i] = 0.0f;
        this.vy[i] = 0.0f;
        this.vz[i] = 0.0f;
        this.ticks[i] = 0;
        this.seen[i] = true;
        this.landed[i] = false;
    }

    public void end(long wall) {
        ModuleState hits;
        FxScene scene = FxScene.client();
        long clock = scene.now();
        boolean trails = FxShots.trailsOn();
        ModuleState moduleState = hits = HudHooks.active("hit_particles") ? HudHooks.state("hit_particles") : null;
        if (trails) {
            FxShots.read(this.trailLook, HudHooks.state("trails"));
            this.trailLook.size = HudHooks.integer("trails", "width", 4);
            this.trailLook.length = HudHooks.integer("trails", "length", 2);
            this.trailLook.opacity = (float)HudHooks.integer("trails", "opacity", 100) / 100.0f;
        }
        if (hits != null) {
            FxShots.read(this.hitLook, hits);
            this.hitLook.size = hits.integer("size");
            this.hitLook.count = hits.integer("count");
            this.hitLook.speed = hits.integer("speed");
        }
        int i = 0;
        while (i < this.count) {
            if (!this.seen[i]) {
                if (!this.landed[i]) {
                    this.impact(scene, i, hits, this.x[i] + (double)this.vx[i] * 0.5, this.y[i] + (double)this.vy[i] * 0.5, this.z[i] + (double)this.vz[i] * 0.5, wall, clock);
                }
                this.move(--this.count, i);
                continue;
            }
            double dx = this.x[i] - this.px[i];
            double dy = this.y[i] - this.py[i];
            double dz = this.z[i] - this.pz[i];
            double moved = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (!this.landed[i]) {
                if (this.ticks[i] > 0 && moved < 0.004) {
                    this.landed[i] = true;
                    this.impact(scene, i, hits, this.x[i], this.y[i], this.z[i], wall, clock);
                } else if (moved >= 0.004) {
                    this.vx[i] = (float)dx;
                    this.vy[i] = (float)dy;
                    this.vz[i] = (float)dz;
                    if (trails && this.ticks[i] > 0) {
                        this.trail(scene, i, clock);
                    }
                }
            }
            int n = i;
            this.ticks[n] = this.ticks[n] + 1;
            this.px[i] = this.x[i];
            this.py[i] = this.y[i];
            this.pz[i] = this.z[i];
            ++i;
        }
    }

    private static void read(FxLook look, ModuleState state) {
        if (state == null) {
            return;
        }
        look.set(state.text("style"), state.text("colorMode"), state.integer("color"), state.integer("color2"));
        look.glow = (float)state.integer("glow") / 100.0f;
    }

    private void move(int from, int to) {
        if (from == to) {
            return;
        }
        this.id[to] = this.id[from];
        this.kind[to] = this.kind[from];
        this.x[to] = this.x[from];
        this.y[to] = this.y[from];
        this.z[to] = this.z[from];
        this.px[to] = this.px[from];
        this.py[to] = this.py[from];
        this.pz[to] = this.pz[from];
        this.ox[to] = this.ox[from];
        this.oy[to] = this.oy[from];
        this.oz[to] = this.oz[from];
        this.vx[to] = this.vx[from];
        this.vy[to] = this.vy[from];
        this.vz[to] = this.vz[from];
        this.ticks[to] = this.ticks[from];
        this.seen[to] = this.seen[from];
        this.landed[to] = this.landed[from];
    }

    private void trail(FxScene scene, int i, long clock) {
        FxPool pool = scene.pool();
        int limit = scene.limit();
        int life = Math.max(300, FxTrail.durationMs(this.trailLook.length) + 150);
        long born = clock + 25L;
        float t = (float)(this.ticks[i] % 20) / 20.0f;
        int color = this.trailLook.pick(t < 0.5f ? t * 2.0f : (1.0f - t) * 2.0f, clock);
        float width = FxTrail.halfWidth(this.trailLook.size) * 0.45f;
        this.spec.reset(3, 5, born, life).at(this.px[i], this.py[i], this.pz[i]).velocity(this.vx[i], this.vy[i], this.vz[i]).size(width, width * 0.2f).colors(color, this.trailLook.pick(1.0f, clock));
        this.spec.alpha = this.trailLook.opacity;
        this.spec.glow = this.trailLook.glow;
        this.spec.fadeFrom = 0.15f;
        pool.spawn(this.spec, limit);
        boolean stars = this.trailLook.is("stars") || this.trailLook.is("crystals");
        int cell = stars ? 2 : 0;
        this.spec.reset(0, cell, born, life).at(this.px[i] + (double)this.vx[i] * 0.5, this.py[i] + (double)this.vy[i] * 0.5, this.pz[i] + (double)this.vz[i] * 0.5).size(width * 2.2f, width * 0.6f).colors(FxColor.hot(color, 0.3f), color);
        this.spec.alpha = this.trailLook.opacity;
        this.spec.glow = this.trailLook.glow;
        this.spec.spin = stars ? 4.0f : 0.0f;
        this.spec.fadeFrom = 0.3f;
        this.spec.flags = 1;
        pool.spawn(this.spec, limit);
    }

    private void impact(FxScene scene, int i, ModuleState hits, double hx, double hy, double hz, long wall, long clock) {
        double fx = hx - this.eyeX;
        double fy = hy - this.eyeY;
        double fz = hz - this.eyeZ;
        if (fx * fx + fy * fy + fz * fz > 9216.0 || this.ticks[i] == 0 || hits == null) {
            return;
        }
        if (hits.bool("projectiles")) {
            this.impacts.projectile(scene.pool(), scene.limit(), this.hitLook, hx, hy, hz, this.vx[i], this.vy[i], this.vz[i], clock);
        }
        if (hits.bool("arrowLabel") && (this.kind[i] == 0 || this.kind[i] == 1)) {
            double dx = hx - this.ox[i];
            double dy = hy - this.oy[i];
            double dz = hz - this.oz[i];
            this.label(hx, hy, hz, (float)Math.sqrt(dx * dx + dy * dy + dz * dz), wall);
        }
    }

    private void label(double lx, double ly, double lz, float distance, long wall) {
        if (this.labels == 8) {
            for (int n = 1; n < 8; ++n) {
                this.labelX[n - 1] = this.labelX[n];
                this.labelY[n - 1] = this.labelY[n];
                this.labelZ[n - 1] = this.labelZ[n];
                this.labelDistance[n - 1] = this.labelDistance[n];
                this.labelAt[n - 1] = this.labelAt[n];
            }
            --this.labels;
        }
        this.labelX[this.labels] = lx;
        this.labelY[this.labels] = ly;
        this.labelZ[this.labels] = lz;
        this.labelDistance[this.labels] = distance;
        this.labelAt[this.labels] = wall;
        ++this.labels;
    }

    int tracked() {
        return this.count;
    }

    public int labels() {
        return this.labels;
    }

    public double labelX(int n) {
        return this.labelX[n];
    }

    public double labelY(int n) {
        return this.labelY[n];
    }

    public double labelZ(int n) {
        return this.labelZ[n];
    }

    public float labelDistance(int n) {
        return this.labelDistance[n];
    }

    public long labelAt(int n) {
        return this.labelAt[n];
    }
}

