/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

public final class FxDebris {
    public static final int MAX = 96;
    public static final int FACES = 6;
    public static final int STRIDE = 9;
    public static final int FLOATS_PER_PIECE = 216;
    public static final float DRAG = 1.4f;
    public static final float SHRINK_FROM = 0.8f;
    public static final int[][] FACE_CORNERS = new int[][]{{1, 3, 7, 5}, {0, 4, 6, 2}, {2, 6, 7, 3}, {0, 1, 5, 4}, {4, 5, 7, 6}, {0, 2, 3, 1}};
    public static final float[][] FACE_NORMALS = new float[][]{{1.0f, 0.0f, 0.0f}, {-1.0f, 0.0f, 0.0f}, {0.0f, 1.0f, 0.0f}, {0.0f, -1.0f, 0.0f}, {0.0f, 0.0f, 1.0f}, {0.0f, 0.0f, -1.0f}};
    private final double[] x = new double[96];
    private final double[] y = new double[96];
    private final double[] z = new double[96];
    private final float[] vx = new float[96];
    private final float[] vy = new float[96];
    private final float[] vz = new float[96];
    private final float[] gravity = new float[96];
    private final float[] land = new float[96];
    private final float[] half = new float[96];
    private final float[] spinX = new float[96];
    private final float[] spinY = new float[96];
    private final float[] turnX = new float[96];
    private final float[] turnY = new float[96];
    private final float[] u0 = new float[96];
    private final float[] v0 = new float[96];
    private final float[] u1 = new float[96];
    private final float[] v1 = new float[96];
    private final int[] tint = new int[96];
    private final int[] light = new int[96];
    private final long[] born = new long[96];
    private final int[] life = new int[96];
    private int count;
    private int dropped;
    private final float[] vertices = new float[20736];
    private final int[] shownLight = new int[96];
    private final float[] corner = new float[24];
    private final float[] normal = new float[3];

    public static float landingSeconds(double y, float vy, float gravity, double floor) {
        double drop = y - floor;
        if (drop <= 0.0 || gravity >= 0.0f) {
            return drop <= 0.0 ? 0.0f : Float.MAX_VALUE;
        }
        double g = -gravity;
        return (float)(((double)vy + Math.sqrt((double)vy * (double)vy + 2.0 * g * drop)) / g);
    }

    public boolean spawn(Spec spec) {
        if (this.count >= 96) {
            ++this.dropped;
            return false;
        }
        int i = this.count++;
        this.x[i] = spec.x;
        this.y[i] = spec.y;
        this.z[i] = spec.z;
        this.vx[i] = spec.vx;
        this.vy[i] = spec.vy;
        this.vz[i] = spec.vz;
        this.gravity[i] = spec.gravity;
        this.land[i] = FxDebris.landingSeconds(spec.y, spec.vy, spec.gravity, spec.floor + (double)spec.half);
        this.half[i] = spec.half;
        this.spinX[i] = spec.spinX;
        this.spinY[i] = spec.spinY;
        this.turnX[i] = spec.turnX;
        this.turnY[i] = spec.turnY;
        this.u0[i] = spec.u0;
        this.v0[i] = spec.v0;
        this.u1[i] = spec.u1;
        this.v1[i] = spec.v1;
        this.tint[i] = spec.tint;
        this.light[i] = spec.light;
        this.born[i] = spec.born;
        this.life[i] = Math.max(1, spec.lifeMs);
        return true;
    }

    public int size() {
        return this.count;
    }

    public int dropped() {
        return this.dropped;
    }

    public void clear() {
        this.count = 0;
    }

    public void expire(long now) {
        int i = 0;
        while (i < this.count) {
            if (now - this.born[i] >= (long)this.life[i]) {
                this.move(--this.count, i);
                continue;
            }
            ++i;
        }
    }

    private void move(int from, int to) {
        if (from == to) {
            return;
        }
        this.x[to] = this.x[from];
        this.y[to] = this.y[from];
        this.z[to] = this.z[from];
        this.vx[to] = this.vx[from];
        this.vy[to] = this.vy[from];
        this.vz[to] = this.vz[from];
        this.gravity[to] = this.gravity[from];
        this.land[to] = this.land[from];
        this.half[to] = this.half[from];
        this.spinX[to] = this.spinX[from];
        this.spinY[to] = this.spinY[from];
        this.turnX[to] = this.turnX[from];
        this.turnY[to] = this.turnY[from];
        this.u0[to] = this.u0[from];
        this.v0[to] = this.v0[from];
        this.u1[to] = this.u1[from];
        this.v1[to] = this.v1[from];
        this.tint[to] = this.tint[from];
        this.light[to] = this.light[from];
        this.born[to] = this.born[from];
        this.life[to] = this.life[from];
    }

    public int build(double cameraX, double cameraY, double cameraZ, long now) {
        this.expire(now);
        int shown = 0;
        for (int i = 0; i < this.count; ++i) {
            long age = now - this.born[i];
            if (age < 0L || !this.piece(i, (float)age / 1000.0f, Math.min(1.0f, (float)age / (float)this.life[i]), cameraX, cameraY, cameraZ, shown * 216)) continue;
            this.shownLight[shown] = this.light[i];
            ++shown;
        }
        return shown;
    }

    private boolean piece(int i, float seconds, float k, double cameraX, double cameraY, double cameraZ, int at) {
        float t = Math.min(seconds, this.land[i]);
        float damp = (1.0f - (float)Math.exp(-1.4f * t)) / 1.4f;
        double px = this.x[i] + (double)(this.vx[i] * damp);
        double py = this.y[i] + (double)(this.vy[i] * t) + (double)(0.5f * this.gravity[i] * t * t);
        double pz = this.z[i] + (double)(this.vz[i] * damp);
        float size = this.half[i] * (k < 0.8f ? 1.0f : 1.0f - (k - 0.8f) / 0.19999999f);
        if (size <= 0.002f) {
            return false;
        }
        float ax = this.turnX[i] + this.spinX[i] * t;
        float ay = this.turnY[i] + this.spinY[i] * t;
        float cx = (float)Math.cos(ax);
        float sx = (float)Math.sin(ax);
        float cy = (float)Math.cos(ay);
        float sy = (float)Math.sin(ay);
        float ox = (float)(px - cameraX);
        float oy = (float)(py - cameraY);
        float oz = (float)(pz - cameraZ);
        for (int n = 0; n < 8; ++n) {
            float lx = (n & 1) == 0 ? -size : size;
            float ly = (n & 2) == 0 ? -size : size;
            float lz = (n & 4) == 0 ? -size : size;
            FxDebris.rotate(lx, ly, lz, cx, sx, cy, sy, this.corner, n * 3);
            int n2 = n * 3;
            this.corner[n2] = this.corner[n2] + ox;
            int n3 = n * 3 + 1;
            this.corner[n3] = this.corner[n3] + oy;
            int n4 = n * 3 + 2;
            this.corner[n4] = this.corner[n4] + oz;
        }
        int color = this.tint[i];
        float red = (float)(color >>> 16 & 0xFF) / 255.0f;
        float green = (float)(color >>> 8 & 0xFF) / 255.0f;
        float blue = (float)(color & 0xFF) / 255.0f;
        int out = at;
        for (int face = 0; face < 6; ++face) {
            float[] n = FACE_NORMALS[face];
            FxDebris.rotate(n[0], n[1], n[2], cx, sx, cy, sy, this.normal, 0);
            float shade = FxDebris.shade(this.normal[0], this.normal[1], this.normal[2]);
            int[] corners = FACE_CORNERS[face];
            for (int v = 0; v < 4; ++v) {
                int c = corners[v] * 3;
                this.vertices[out] = this.corner[c];
                this.vertices[out + 1] = this.corner[c + 1];
                this.vertices[out + 2] = this.corner[c + 2];
                this.vertices[out + 3] = v == 0 || v == 3 ? this.u0[i] : this.u1[i];
                this.vertices[out + 4] = v < 2 ? this.v0[i] : this.v1[i];
                this.vertices[out + 5] = red * shade;
                this.vertices[out + 6] = green * shade;
                this.vertices[out + 7] = blue * shade;
                this.vertices[out + 8] = 1.0f;
                out += 9;
            }
        }
        return true;
    }

    static void rotate(float lx, float ly, float lz, float cx, float sx, float cy, float sy, float[] into, int at) {
        float y1 = ly * cx - lz * sx;
        float z1 = ly * sx + lz * cx;
        into[at] = lx * cy + z1 * sy;
        into[at + 1] = y1;
        into[at + 2] = -lx * sy + z1 * cy;
    }

    public static float shade(float nx, float ny, float nz) {
        float up = ny > 0.0f ? ny * ny : ny * ny * 0.5f;
        return Math.min(1.0f, nx * nx * 0.6f + nz * nz * 0.8f + up);
    }

    public float[] vertices() {
        return this.vertices;
    }

    public int light(int shown) {
        return this.shownLight[shown];
    }

    public void copy(int shown, float[] into) {
        System.arraycopy(this.vertices, shown * 216, into, 0, 216);
    }

    public static final class Spec {
        public double x;
        public double y;
        public double z;
        public float vx;
        public float vy;
        public float vz;
        public float gravity = -16.0f;
        public double floor;
        public float half = 0.08f;
        public float spinX;
        public float spinY;
        public float turnX;
        public float turnY;
        public float u0;
        public float v0;
        public float u1 = 1.0f;
        public float v1 = 1.0f;
        public int tint = -1;
        public int light;
        public long born;
        public int lifeMs = 1800;
    }
}

