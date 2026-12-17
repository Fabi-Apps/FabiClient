/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;

public final class FxPool {
    public static final int SPRITE = 0;
    public static final int GROUND = 1;
    public static final int STREAK = 2;
    public static final int SEGMENT = 3;
    public static final int CUBE = 4;
    public static final int TORUS = 5;
    public static final int TWINKLE = 1;
    public static final int WOBBLE = 2;
    public static final int FLICKER = 4;
    public static final int POP = 8;
    public static final int HOLD = 16;
    public static final int LAND = 32;
    static final float HALO_SCALE = 2.6f;
    static final float HALO_ALPHA = 0.45f;
    static final float FADE_IN = 0.08f;
    static final float MIN_ANGULAR_SIZE = 3.6E-5f;
    static final int TORUS_STEPS = 32;
    private final int capacity;
    private final byte[] kind;
    private final byte[] cell;
    private final double[] x;
    private final double[] y;
    private final double[] z;
    private final float[] vx;
    private final float[] vy;
    private final float[] vz;
    private final float[] gravity;
    private final float[] drag;
    private final long[] born;
    private final int[] life;
    private final float[] size;
    private final float[] sizeEnd;
    private final int[] color;
    private final int[] colorEnd;
    private final float[] alpha;
    private final float[] glow;
    private final float[] angle;
    private final float[] spin;
    private final float[] swirlRadius;
    private final float[] swirlSpeed;
    private final float[] fadeFrom;
    private final byte[] flags;
    private int count;
    private int dropped;
    private final float[] corner = new float[24];

    public FxPool(int capacity) {
        int n = this.capacity = Math.max(1, capacity);
        this.kind = new byte[n];
        this.cell = new byte[n];
        this.x = new double[n];
        this.y = new double[n];
        this.z = new double[n];
        this.vx = new float[n];
        this.vy = new float[n];
        this.vz = new float[n];
        this.gravity = new float[n];
        this.drag = new float[n];
        this.born = new long[n];
        this.life = new int[n];
        this.size = new float[n];
        this.sizeEnd = new float[n];
        this.color = new int[n];
        this.colorEnd = new int[n];
        this.alpha = new float[n];
        this.glow = new float[n];
        this.angle = new float[n];
        this.spin = new float[n];
        this.swirlRadius = new float[n];
        this.swirlSpeed = new float[n];
        this.fadeFrom = new float[n];
        this.flags = new byte[n];
    }

    public int size() {
        return this.count;
    }

    public int capacity() {
        return this.capacity;
    }

    public int dropped() {
        return this.dropped;
    }

    public void clear() {
        this.count = 0;
    }

    public boolean spawn(Spec spec, int limit) {
        if (this.count >= Math.min(this.capacity, limit)) {
            ++this.dropped;
            return false;
        }
        int i = this.count++;
        this.kind[i] = (byte)spec.kind;
        this.cell[i] = (byte)spec.cell;
        this.x[i] = spec.x;
        this.y[i] = spec.y;
        this.z[i] = spec.z;
        this.vx[i] = spec.vx;
        this.vy[i] = spec.vy;
        this.vz[i] = spec.vz;
        this.gravity[i] = spec.gravity;
        this.drag[i] = spec.drag;
        this.born[i] = spec.born;
        this.life[i] = Math.max(1, spec.lifeMs);
        this.size[i] = spec.size;
        this.sizeEnd[i] = spec.sizeEnd;
        this.color[i] = spec.color;
        this.colorEnd[i] = spec.colorEnd;
        this.alpha[i] = spec.alpha;
        this.glow[i] = spec.glow;
        this.angle[i] = spec.angle;
        this.spin[i] = spec.spin;
        this.swirlRadius[i] = spec.swirlRadius;
        this.swirlSpeed[i] = spec.swirlSpeed;
        this.fadeFrom[i] = spec.fadeFrom;
        this.flags[i] = (byte)spec.flags;
        return true;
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
        this.kind[to] = this.kind[from];
        this.cell[to] = this.cell[from];
        this.x[to] = this.x[from];
        this.y[to] = this.y[from];
        this.z[to] = this.z[from];
        this.vx[to] = this.vx[from];
        this.vy[to] = this.vy[from];
        this.vz[to] = this.vz[from];
        this.gravity[to] = this.gravity[from];
        this.drag[to] = this.drag[from];
        this.born[to] = this.born[from];
        this.life[to] = this.life[from];
        this.size[to] = this.size[from];
        this.sizeEnd[to] = this.sizeEnd[from];
        this.color[to] = this.color[from];
        this.colorEnd[to] = this.colorEnd[from];
        this.alpha[to] = this.alpha[from];
        this.glow[to] = this.glow[from];
        this.angle[to] = this.angle[from];
        this.spin[to] = this.spin[from];
        this.swirlRadius[to] = this.swirlRadius[from];
        this.swirlSpeed[to] = this.swirlSpeed[from];
        this.fadeFrom[to] = this.fadeFrom[from];
        this.flags[to] = this.flags[from];
    }

    public void draw(FxMesh mesh, long now, boolean halos, float lodDistance) {
        float lodSquared = lodDistance * lodDistance;
        block7: for (int i = 0; i < this.count && !mesh.full(); ++i) {
            float scale;
            boolean fixed;
            long age = now - this.born[i];
            if (age < 0L) continue;
            float t = (float)age / 1000.0f;
            float k = Math.min(1.0f, (float)age / (float)this.life[i]);
            boolean bl = fixed = this.kind[i] == 3 || this.kind[i] == 5;
            float damp = fixed ? 0.0f : (this.drag[i] > 0.0f ? (1.0f - (float)Math.exp(-this.drag[i] * t)) / this.drag[i] : t);
            double px = this.x[i] + (double)(this.vx[i] * damp);
            double py = this.y[i] + (double)(this.vy[i] * damp) + (double)(0.5f * this.gravity[i] * t * t);
            double pz = this.z[i] + (double)(this.vz[i] * damp);
            if ((this.flags[i] & 0x20) != 0 && py < this.y[i]) {
                py = this.y[i];
            }
            if (this.swirlRadius[i] > 0.0f) {
                double turn = this.angle[i] + this.swirlSpeed[i] * t;
                px += Math.cos(turn) * (double)this.swirlRadius[i];
                pz += Math.sin(turn) * (double)this.swirlRadius[i];
            }
            float rx = (float)(px - mesh.originX);
            float ry = (float)(py - mesh.originY);
            float rz = (float)(pz - mesh.originZ);
            float distanceSquared = rx * rx + ry * ry + rz * rz;
            float f = scale = (this.flags[i] & 0x10) != 0 ? this.sizeEnd[i] * FxEase.popHold(k) : this.size[i] + (this.sizeEnd[i] - this.size[i]) * FxEase.outCubic(k);
            if (distanceSquared > lodSquared && scale * scale < 3.6E-5f * distanceSquared) continue;
            float a = this.alpha[i] * FxPool.envelope(k, this.fadeFrom[i]);
            byte f2 = this.flags[i];
            if ((f2 & 1) != 0) {
                a *= 0.55f + 0.45f * (float)Math.sin(t * 9.0f + this.angle[i] * 3.0f);
            }
            if ((f2 & 4) != 0) {
                a *= (age / 40L & 1L) == 0L ? 1.0f : 0.45f;
            }
            if ((f2 & 8) != 0 && k > 0.85f) {
                scale *= 1.0f + (k - 0.85f) * 3.0f;
            }
            if ((f2 & 2) != 0) {
                px += Math.sin(t * 7.0f + this.angle[i]) * (double)0.04f;
                pz += Math.cos(t * 6.0f + this.angle[i]) * (double)0.04f;
            }
            if (a <= 0.003f) continue;
            int c = FxColor.lerp(this.color[i], this.colorEnd[i], k);
            float r = FxColor.red(c);
            float g = FxColor.green(c);
            float b = FxColor.blue(c);
            float turn = this.angle[i] + this.spin[i] * t;
            switch (this.kind[i]) {
                case 1: {
                    if (halos && this.glow[i] > 0.0f) {
                        mesh.ground(px, py, pz, scale * 1.15f, turn, 0, r, g, b, a * this.glow[i] * 0.3f);
                    }
                    mesh.ground(px, py, pz, scale, turn, this.cell[i], r, g, b, a);
                    continue block7;
                }
                case 2: {
                    this.streak(mesh, i, px, py, pz, t, scale, r, g, b, a, halos);
                    continue block7;
                }
                case 3: {
                    this.segment(mesh, i, px, py, pz, scale, r, g, b, a, halos);
                    continue block7;
                }
                case 4: {
                    this.cube(mesh, i, px, py, pz, scale, turn, r, g, b, a, halos);
                    continue block7;
                }
                case 5: {
                    this.torus(mesh, i, px, py, pz, k, r, g, b, a, halos);
                    continue block7;
                }
                default: {
                    if (halos && this.glow[i] > 0.0f) {
                        mesh.sprite(px, py, pz, scale * 2.6f, 0.0f, 0, r, g, b, a * this.glow[i] * 0.45f);
                    }
                    mesh.sprite(px, py, pz, scale, turn, this.cell[i], r, g, b, a);
                }
            }
        }
    }

    private void streak(FxMesh mesh, int i, double px, double py, double pz, float t, float width, float r, float g, float b, float a, boolean halos) {
        float fade = this.drag[i] > 0.0f ? (float)Math.exp(-this.drag[i] * t) : 1.0f;
        float sx = this.vx[i] * fade;
        float sy = this.vy[i] * fade + this.gravity[i] * t;
        float sz = this.vz[i] * fade;
        float speed = (float)Math.sqrt(sx * sx + sy * sy + sz * sz);
        float length = Math.min(1.2f, 0.05f + speed * 0.06f);
        if (speed < 0.001f) {
            mesh.sprite(px, py, pz, width * 1.5f, 0.0f, 0, r, g, b, a);
            return;
        }
        float tx = (float)(px - mesh.originX);
        float ty = (float)(py - mesh.originY);
        float tz = (float)(pz - mesh.originZ);
        float ex = tx - sx / speed * length;
        float ey = ty - sy / speed * length;
        float ez = tz - sz / speed * length;
        FxRibbon.line(mesh, tx, ty, tz, ex, ey, ez, width, r, g, b, a, 0.0f);
        if (halos && this.glow[i] > 0.0f) {
            FxRibbon.line(mesh, tx, ty, tz, ex, ey, ez, width * 3.0f, r, g, b, a * this.glow[i] * 0.35f, 0.0f);
        }
    }

    private void segment(FxMesh mesh, int i, double px, double py, double pz, float width, float r, float g, float b, float a, boolean halos) {
        float ax = (float)(px - mesh.originX);
        float ay = (float)(py - mesh.originY);
        float az = (float)(pz - mesh.originZ);
        float bx = ax + this.vx[i];
        float by = ay + this.vy[i];
        float bz = az + this.vz[i];
        if (halos && this.glow[i] > 0.0f) {
            FxRibbon.line(mesh, ax, ay, az, bx, by, bz, width * 4.0f, r, g, b, a * this.glow[i] * 0.4f, a * this.glow[i] * 0.4f);
        }
        FxRibbon.line(mesh, ax, ay, az, bx, by, bz, width, 1.0f - (1.0f - r) * 0.4f, 1.0f - (1.0f - g) * 0.4f, 1.0f - (1.0f - b) * 0.4f, a, a);
    }

    private void cube(FxMesh mesh, int i, double px, double py, double pz, float half, float turn, float r, float g, float b, float a, boolean halos) {
        float cx = (float)(px - mesh.originX);
        float cy = (float)(py - mesh.originY);
        float cz = (float)(pz - mesh.originZ);
        float c1 = (float)Math.cos(turn);
        float s1 = (float)Math.sin(turn);
        float c2 = (float)Math.cos(turn * 0.63f + this.angle[i]);
        float s2 = (float)Math.sin(turn * 0.63f + this.angle[i]);
        for (int n = 0; n < 8; ++n) {
            float x0 = (n & 1) == 0 ? -half : half;
            float y0 = (n & 2) == 0 ? -half : half;
            float z0 = (n & 4) == 0 ? -half : half;
            float x1 = x0 * c1 - z0 * s1;
            float z1 = x0 * s1 + z0 * c1;
            float y1 = y0 * c2 - z1 * s2;
            float z2 = y0 * s2 + z1 * c2;
            this.corner[n * 3] = cx + x1;
            this.corner[n * 3 + 1] = cy + y1;
            this.corner[n * 3 + 2] = cz + z2;
        }
        float width = half * 0.09f;
        for (int n = 0; n < 8; ++n) {
            for (int bit = 1; bit <= 4; bit <<= 1) {
                int m = n | bit;
                if (m == n) continue;
                int p = n * 3;
                int q = m * 3;
                if (halos && this.glow[i] > 0.0f) {
                    FxRibbon.line(mesh, this.corner[p], this.corner[p + 1], this.corner[p + 2], this.corner[q], this.corner[q + 1], this.corner[q + 2], width * 4.0f, r, g, b, a * this.glow[i] * 0.35f, a * this.glow[i] * 0.35f);
                }
                FxRibbon.line(mesh, this.corner[p], this.corner[p + 1], this.corner[p + 2], this.corner[q], this.corner[q + 1], this.corner[q + 2], width, 1.0f - (1.0f - r) * 0.5f, 1.0f - (1.0f - g) * 0.5f, 1.0f - (1.0f - b) * 0.5f, a, a);
            }
        }
        if (halos && this.glow[i] > 0.0f) {
            mesh.sprite(px, py, pz, half * 2.2f, 0.0f, 0, r, g, b, a * this.glow[i] * 0.5f);
        }
    }

    static float torusRadius(float scale, float k) {
        return scale * (0.6f + 2.0f * FxEase.outCubic(k));
    }

    static float torusTube(float scale, float k) {
        return scale * 0.4f * (1.0f - k * k * k);
    }

    private void torus(FxMesh mesh, int i, double px, double py, double pz, float k, float r, float g, float b, float a, boolean halos) {
        float nx = this.vx[i];
        float ny = this.vy[i];
        float nz = this.vz[i];
        float length = (float)Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (length < 1.0E-4f) {
            nx = 0.0f;
            ny = 0.0f;
            nz = 1.0f;
        } else {
            nx /= length;
            ny /= length;
            nz /= length;
        }
        float ax = Math.abs(ny) < 0.9f ? 0.0f : 1.0f;
        float ay = Math.abs(ny) < 0.9f ? 1.0f : 0.0f;
        float ux = ay * nz;
        float uy = -ax * nz;
        float uz = ax * ny - ay * nx;
        float ul = (float)Math.sqrt(ux * ux + uy * uy + uz * uz);
        float wx = ny * (uz /= ul) - nz * (uy /= ul);
        float wy = nz * (ux /= ul) - nx * uz;
        float wz = nx * uy - ny * ux;
        float radius = FxPool.torusRadius(this.size[i], k);
        float tube = FxPool.torusTube(this.size[i], k);
        if (tube < 0.004f) {
            return;
        }
        float cx = (float)(px - mesh.originX);
        float cy = (float)(py - mesh.originY);
        float cz = (float)(pz - mesh.originZ);
        float hr = 1.0f - (1.0f - r) * 0.55f;
        float hg = 1.0f - (1.0f - g) * 0.55f;
        float hb = 1.0f - (1.0f - b) * 0.55f;
        float turn = this.angle[i] + this.spin[i] * k;
        float lastX = 0.0f;
        float lastY = 0.0f;
        float lastZ = 0.0f;
        for (int s = 0; s <= 32 && !mesh.full(); ++s) {
            double around = (double)turn + Math.PI * 2 * (double)s / 32.0;
            float c = (float)Math.cos(around);
            float sn = (float)Math.sin(around);
            float x = cx + (ux * c + wx * sn) * radius;
            float y = cy + (uy * c + wy * sn) * radius;
            float z = cz + (uz * c + wz * sn) * radius;
            if (s > 0) {
                float shine = 0.75f + 0.25f * (float)Math.sin(around * 3.0 + (double)(k * 9.0f));
                if (halos && this.glow[i] > 0.0f) {
                    FxRibbon.line(mesh, lastX, lastY, lastZ, x, y, z, tube * 2.2f, r, g, b, a * this.glow[i] * 0.25f, a * this.glow[i] * 0.25f);
                }
                FxRibbon.line(mesh, lastX, lastY, lastZ, x, y, z, tube, r, g, b, a * 0.4f, a * 0.4f);
                FxRibbon.line(mesh, lastX, lastY, lastZ, x, y, z, tube * 0.3f, hr, hg, hb, a * shine, a * shine);
            }
            lastX = x;
            lastY = y;
            lastZ = z;
        }
    }

    static float envelope(float k, float fadeFrom) {
        float in;
        float f = in = k < 0.08f ? FxEase.outQuad(k / 0.08f) : 1.0f;
        if (k <= fadeFrom) {
            return in;
        }
        float out = (k - fadeFrom) / Math.max(0.001f, 1.0f - fadeFrom);
        return in * (1.0f - FxEase.inQuad(Math.min(1.0f, out)));
    }

    public static final class Spec {
        public int kind = 0;
        public int cell = 0;
        public double x;
        public double y;
        public double z;
        public float vx;
        public float vy;
        public float vz;
        public float gravity;
        public float drag;
        public long born;
        public int lifeMs = 500;
        public float size = 0.2f;
        public float sizeEnd = 0.2f;
        public int color = -1;
        public int colorEnd = -1;
        public float alpha = 1.0f;
        public float glow;
        public float angle;
        public float spin;
        public float swirlRadius;
        public float swirlSpeed;
        public float fadeFrom = 0.5f;
        public int flags;

        public Spec reset(int pieceKind, int atlasCell, long time, int life) {
            this.kind = pieceKind;
            this.cell = atlasCell;
            this.born = time;
            this.lifeMs = life;
            this.vx = 0.0f;
            this.vy = 0.0f;
            this.vz = 0.0f;
            this.gravity = 0.0f;
            this.drag = 0.0f;
            this.size = 0.2f;
            this.sizeEnd = 0.2f;
            this.color = -1;
            this.colorEnd = -1;
            this.alpha = 1.0f;
            this.glow = 0.0f;
            this.angle = 0.0f;
            this.spin = 0.0f;
            this.swirlRadius = 0.0f;
            this.swirlSpeed = 0.0f;
            this.fadeFrom = 0.5f;
            this.flags = 0;
            return this;
        }

        public Spec at(double px, double py, double pz) {
            this.x = px;
            this.y = py;
            this.z = pz;
            return this;
        }

        public Spec velocity(float mx, float my, float mz) {
            this.vx = mx;
            this.vy = my;
            this.vz = mz;
            return this;
        }

        public Spec size(float from, float to) {
            this.size = from;
            this.sizeEnd = to;
            return this;
        }

        public Spec colors(int from, int to) {
            this.color = from;
            this.colorEnd = to;
            return this;
        }
    }
}

