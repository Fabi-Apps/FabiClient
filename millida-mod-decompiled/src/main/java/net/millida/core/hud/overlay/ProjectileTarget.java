/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.overlay;

import net.millida.core.hud.overlay.EntityBoxes;
import net.millida.core.hud.overlay.MarkMesh;

public final class ProjectileTarget
implements EntityBoxes.Visitor {
    static final long STALE_MS = 150L;
    static final double REACH = 0.3;
    static final int EDGES = 12;
    private static final double[] POINTS = new double[483];
    private static int count;
    private static int color;
    private static int size;
    private static long aimedAt;
    private double pathMinX;
    private double pathMinY;
    private double pathMinZ;
    private double pathMaxX;
    private double pathMaxY;
    private double pathMaxZ;
    private double best;
    private final double[] box = new double[6];
    private double low;
    private double high;

    public static void aim(double[] points, int pointCount, int argb, int thickness, long wall) {
        int length = Math.max(0, Math.min(pointCount, POINTS.length / 3));
        System.arraycopy(points, 0, POINTS, 0, length * 3);
        count = length;
        color = argb;
        size = thickness;
        aimedAt = wall;
    }

    void build(MarkMesh mesh, double cameraX, double cameraY, double cameraZ, float partial, long now, EntityBoxes source) {
        if (count < 2 || aimedAt == Long.MIN_VALUE || now < aimedAt || now - aimedAt > 150L) {
            return;
        }
        this.bounds();
        this.best = Double.MAX_VALUE;
        source.each(partial, this);
        if (this.best == Double.MAX_VALUE) {
            return;
        }
        float x0 = (float)(this.box[0] - cameraX);
        float y0 = (float)(this.box[1] - cameraY);
        float z0 = (float)(this.box[2] - cameraZ);
        float x1 = (float)(this.box[3] - cameraX);
        float y1 = (float)(this.box[4] - cameraY);
        float z1 = (float)(this.box[5] - cameraZ);
        float half = (float)Math.max(1, size) * 0.0011f;
        int argb = color | 0xFF000000;
        mesh.edge(x0, y0, z0, x1, y0, z0, half, 0.003f, argb, 1.0f);
        mesh.edge(x0, y0, z1, x1, y0, z1, half, 0.003f, argb, 1.0f);
        mesh.edge(x0, y1, z0, x1, y1, z0, half, 0.003f, argb, 1.0f);
        mesh.edge(x0, y1, z1, x1, y1, z1, half, 0.003f, argb, 1.0f);
        mesh.edge(x0, y0, z0, x0, y0, z1, half, 0.003f, argb, 1.0f);
        mesh.edge(x1, y0, z0, x1, y0, z1, half, 0.003f, argb, 1.0f);
        mesh.edge(x0, y1, z0, x0, y1, z1, half, 0.003f, argb, 1.0f);
        mesh.edge(x1, y1, z0, x1, y1, z1, half, 0.003f, argb, 1.0f);
        mesh.edge(x0, y0, z0, x0, y1, z0, half, 0.003f, argb, 1.0f);
        mesh.edge(x1, y0, z0, x1, y1, z0, half, 0.003f, argb, 1.0f);
        mesh.edge(x0, y0, z1, x0, y1, z1, half, 0.003f, argb, 1.0f);
        mesh.edge(x1, y0, z1, x1, y1, z1, half, 0.003f, argb, 1.0f);
    }

    private void bounds() {
        this.pathMinZ = Double.MAX_VALUE;
        this.pathMinY = Double.MAX_VALUE;
        this.pathMinX = Double.MAX_VALUE;
        this.pathMaxZ = -1.7976931348623157E308;
        this.pathMaxY = -1.7976931348623157E308;
        this.pathMaxX = -1.7976931348623157E308;
        for (int i = 0; i < count; ++i) {
            double x = POINTS[i * 3];
            double y = POINTS[i * 3 + 1];
            double z = POINTS[i * 3 + 2];
            this.pathMinX = Math.min(this.pathMinX, x);
            this.pathMinY = Math.min(this.pathMinY, y);
            this.pathMinZ = Math.min(this.pathMinZ, z);
            this.pathMaxX = Math.max(this.pathMaxX, x);
            this.pathMaxY = Math.max(this.pathMaxY, y);
            this.pathMaxZ = Math.max(this.pathMaxZ, z);
        }
    }

    @Override
    public void box(int kind, boolean own, boolean hidden, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        if (own || hidden || kind != 0 && kind != 1) {
            return;
        }
        double ax = minX - 0.3;
        double ay = minY - 0.3;
        double az = minZ - 0.3;
        double bx = maxX + 0.3;
        double by = maxY + 0.3;
        double bz = maxZ + 0.3;
        if (bx < this.pathMinX || ax > this.pathMaxX || by < this.pathMinY || ay > this.pathMaxY || bz < this.pathMinZ || az > this.pathMaxZ) {
            return;
        }
        double along = this.along(ax, ay, az, bx, by, bz);
        if (along < this.best) {
            this.best = along;
            this.box[0] = minX;
            this.box[1] = minY;
            this.box[2] = minZ;
            this.box[3] = maxX;
            this.box[4] = maxY;
            this.box[5] = maxZ;
        }
    }

    private double along(double ax, double ay, double az, double bx, double by, double bz) {
        int i = 0;
        while (i + 1 < count && (double)i < this.best) {
            double t = this.enter(POINTS[i * 3], POINTS[i * 3 + 1], POINTS[i * 3 + 2], POINTS[i * 3 + 3], POINTS[i * 3 + 4], POINTS[i * 3 + 5], ax, ay, az, bx, by, bz);
            if (t >= 0.0) {
                return (double)i + t;
            }
            ++i;
        }
        return Double.MAX_VALUE;
    }

    private double enter(double px, double py, double pz, double qx, double qy, double qz, double ax, double ay, double az, double bx, double by, double bz) {
        this.low = 0.0;
        this.high = 1.0;
        if (!(this.slab(px, qx - px, ax, bx) && this.slab(py, qy - py, ay, by) && this.slab(pz, qz - pz, az, bz))) {
            return -1.0;
        }
        return this.low;
    }

    private boolean slab(double start, double delta, double min, double max) {
        if (Math.abs(delta) < 1.0E-12) {
            return start >= min && start <= max;
        }
        double t0 = (min - start) / delta;
        double t1 = (max - start) / delta;
        this.low = Math.max(this.low, Math.min(t0, t1));
        this.high = Math.min(this.high, Math.max(t0, t1));
        return this.low <= this.high;
    }

    static {
        aimedAt = Long.MIN_VALUE;
    }
}

