/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;

public final class FxContrails {
    public static final int POINTS = 48;
    public static final long MIN_LIFE_MS = 400L;
    public static final long LIFE_PER_STEP_MS = 260L;
    public static final float WIDTH = 0.07f;
    public static final long TICK_MS = 50L;
    public static final double CAMERA_CLEARANCE = 1.5;
    static final int SIDES = 2;
    private final double[][] px = new double[2][48];
    private final double[][] py = new double[2][48];
    private final double[][] pz = new double[2][48];
    private final long[] born = new long[48];
    private final float[] vx = new float[2];
    private final float[] vy = new float[2];
    private final float[] vz = new float[2];
    private int head = -1;
    private int count;
    private boolean flying;
    private long headAt;
    public int color = -1510145;
    public float opacity = 0.8f;
    public int length = 5;
    public boolean firstPerson;

    public static long lifeMs(int length) {
        return 400L + (long)Math.max(0, Math.min(10, length)) * 260L;
    }

    public void add(double[] tips, float speedX, float speedY, float speedZ, long now) {
        this.head = (this.head + 1) % 48;
        for (int side = 0; side < 2; ++side) {
            this.px[side][this.head] = tips[side * 3];
            this.py[side][this.head] = tips[side * 3 + 1];
            this.pz[side][this.head] = tips[side * 3 + 2];
            this.vx[side] = speedX;
            this.vy[side] = speedY;
            this.vz[side] = speedZ;
        }
        this.born[this.head] = now;
        this.headAt = now;
        this.count = Math.min(48, this.count + 1);
        this.flying = true;
    }

    public void landed() {
        this.flying = false;
    }

    public void reset() {
        this.head = -1;
        this.count = 0;
        this.flying = false;
    }

    public int points() {
        return this.count;
    }

    public boolean showing(long now) {
        return this.count > 0 && now - this.born[this.head] < FxContrails.lifeMs(this.length);
    }

    public void draw(FxMesh mesh, FxRibbon ribbon, long now, float share) {
        if (!this.showing(now) || share <= 0.0f) {
            return;
        }
        long life = FxContrails.lifeMs(this.length);
        float behind = this.flying ? (float)(-(50L - Math.min(50L, Math.max(0L, now - this.headAt)))) / 1000.0f : 0.0f;
        int first = this.flying ? 1 : 0;
        for (int side = 0; side < 2; ++side) {
            int i;
            long age;
            double hz;
            double hy;
            double hx;
            ribbon.begin();
            if (this.flying && !this.nearCamera(mesh, hx = this.px[side][this.head] + (double)(this.vx[side] * behind), hy = this.py[side][this.head] + (double)(this.vy[side] * behind), hz = this.pz[side][this.head] + (double)(this.vz[side] * behind))) {
                ribbon.add(mesh, hx, hy, hz, 0.07f, this.color, this.opacity);
            }
            int step = share >= 0.99f ? 1 : (share >= 0.6f ? 2 : 3);
            for (int n = first; n < this.count && !ribbon.full() && (age = now - this.born[i = (this.head - n + 48) % 48]) < life; n += step) {
                if (this.nearCamera(mesh, this.px[side][i], this.py[side][i], this.pz[side][i])) continue;
                float fade = 1.0f - (float)age / (float)life;
                ribbon.add(mesh, this.px[side][i], this.py[side][i], this.pz[side][i], 0.07f * (0.4f + 0.6f * fade), this.color, this.opacity * fade * fade);
            }
            ribbon.flush(mesh, 1.0f, 1.0f, false);
        }
    }

    boolean nearCamera(FxMesh mesh, double x, double y, double z) {
        double dz;
        double dy;
        if (!this.firstPerson) {
            return false;
        }
        double dx = x - mesh.cameraX();
        return dx * dx + (dy = y - mesh.cameraY()) * dy + (dz = z - mesh.cameraZ()) * dz < 2.25;
    }
}

