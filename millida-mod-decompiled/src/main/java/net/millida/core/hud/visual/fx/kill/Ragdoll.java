/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxDebris;
import net.millida.core.hud.visual.fx.kill.RagdollPose;

public final class Ragdoll {
    public static final int PARTS = 6;
    public static final int FLOATS = 1296;
    static final int BODY = 0;
    static final float SKIN = 64.0f;
    static final float STEP = 0.008333334f;
    static final float GRAVITY = -24.0f;
    static final float LINEAR_DAMP = 0.996f;
    static final float ANGULAR_DAMP = 0.985f;
    static final float BOUNCE = 0.2f;
    static final float FRICTION = 0.8f;
    static final int ITERATIONS = 4;
    static final long MAX_CATCH_UP_MS = 250L;
    public static final int LIFE_MS = 2000;
    public static final int CRUMBLE_MS = 500;
    static final float[][] SIZE = new float[][]{{8.0f, 12.0f, 4.0f}, {8.0f, 8.0f, 8.0f}, {4.0f, 12.0f, 4.0f}, {4.0f, 12.0f, 4.0f}, {4.0f, 12.0f, 4.0f}, {4.0f, 12.0f, 4.0f}};
    static final float[][] CENTRE = new float[][]{{0.0f, 18.0f, 0.0f}, {0.0f, 28.0f, 0.0f}, {-6.0f, 18.0f, 0.0f}, {6.0f, 18.0f, 0.0f}, {-2.0f, 6.0f, 0.0f}, {2.0f, 6.0f, 0.0f}};
    static final int[][] UV = new int[][]{{16, 16}, {0, 0}, {40, 16}, {32, 48}, {0, 16}, {16, 48}};
    static final float[][] JOINT = new float[][]{{0.0f, 0.0f, 0.0f}, {0.0f, -4.0f, 0.0f}, {0.0f, 4.0f, 0.0f}, {0.0f, 4.0f, 0.0f}, {0.0f, 6.0f, 0.0f}, {0.0f, 6.0f, 0.0f}};
    static final float[][] ANCHOR = new float[][]{{0.0f, 0.0f, 0.0f}, {0.0f, 6.0f, 0.0f}, {-6.0f, 4.0f, 0.0f}, {6.0f, 4.0f, 0.0f}, {-2.0f, -6.0f, 0.0f}, {2.0f, -6.0f, 0.0f}};
    static final float[] INVERSE_MASS = new float[]{0.35f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f};
    static final int[][] FACE = new int[][]{{-1, 1, 1, 1, 1, 1, 1, -1, 1, -1, -1, 1}, {1, 1, -1, -1, 1, -1, -1, -1, -1, 1, -1, -1}, {1, 1, 1, 1, 1, -1, 1, -1, -1, 1, -1, 1}, {-1, 1, -1, -1, 1, 1, -1, -1, 1, -1, -1, -1}, {-1, 1, -1, 1, 1, -1, 1, 1, 1, -1, 1, 1}, {-1, -1, 1, 1, -1, 1, 1, -1, -1, -1, -1, -1}};
    static final int[] WINDING = new int[]{0, 3, 2, 1};
    static final float[][] FACE_NORMAL = new float[][]{{0.0f, 0.0f, 1.0f}, {0.0f, 0.0f, -1.0f}, {1.0f, 0.0f, 0.0f}, {-1.0f, 0.0f, 0.0f}, {0.0f, 1.0f, 0.0f}, {0.0f, -1.0f, 0.0f}};
    private final double[] px = new double[6];
    private final double[] py = new double[6];
    private final double[] pz = new double[6];
    private final double[] lastX = new double[6];
    private final double[] lastY = new double[6];
    private final double[] lastZ = new double[6];
    private final float[] wx = new float[6];
    private final float[] wy = new float[6];
    private final float[] wz = new float[6];
    private final float[][] turn = new float[6][9];
    private final float[] vertices = new float[1296];
    private final float[] corner = new float[3];
    private final RagdollPose script = new RagdollPose();
    private int motion = 0;
    private double feetX;
    private double feetZ;
    private float faceX;
    private float faceZ = 1.0f;
    private float push;
    private float tintRed = 1.0f;
    private float tintGreen = 1.0f;
    private float tintBlue = 1.0f;
    private float tintAlpha = 1.0f;
    private float scale;
    private double floor;
    private long born;
    private long simulated;
    private boolean active;
    private final float[] rect = new float[4];

    void start(double x, double y, double z, float height, float towardX, float towardZ, float push, long now, Random random) {
        this.scale = Math.max(0.3f, height) / 32.0f;
        this.floor = y;
        this.born = now;
        this.simulated = now;
        this.active = true;
        this.motion = 0;
        this.tint(1.0f, 1.0f, 1.0f, 1.0f);
        float faceX = -towardX;
        float faceZ = -towardZ;
        for (int p = 0; p < 6; ++p) {
            float[] r = this.turn[p];
            r[0] = faceZ;
            r[1] = 0.0f;
            r[2] = faceX;
            r[3] = 0.0f;
            r[4] = 1.0f;
            r[5] = 0.0f;
            r[6] = -faceX;
            r[7] = 0.0f;
            r[8] = faceZ;
            float lx = CENTRE[p][0] * this.scale;
            float ly = CENTRE[p][1] * this.scale;
            float lz = CENTRE[p][2] * this.scale;
            this.px[p] = x + (double)(r[0] * lx) + (double)(r[1] * ly) + (double)(r[2] * lz);
            this.py[p] = y + (double)ly;
            this.pz[p] = z + (double)(r[6] * lx) + (double)(r[7] * ly) + (double)(r[8] * lz);
            float vx = towardX * push * (0.8f + 0.4f * random.nextFloat()) + (random.nextFloat() - 0.5f) * 0.6f;
            float vy = 1.4f + random.nextFloat() * 0.8f;
            float vz = towardZ * push * (0.8f + 0.4f * random.nextFloat()) + (random.nextFloat() - 0.5f) * 0.6f;
            this.lastX[p] = this.px[p] - (double)(vx * 0.008333334f);
            this.lastY[p] = this.py[p] - (double)(vy * 0.008333334f);
            this.lastZ[p] = this.pz[p] - (double)(vz * 0.008333334f);
            float spin = p == 0 ? 3.5f : 2.0f + random.nextFloat() * 4.0f;
            this.wx[p] = towardZ * spin + (random.nextFloat() - 0.5f) * 2.0f;
            this.wy[p] = (random.nextFloat() - 0.5f) * 2.0f;
            this.wz[p] = -towardX * spin + (random.nextFloat() - 0.5f) * 2.0f;
        }
    }

    void script(int scripted, double x, double y, double z, float height, float lookX, float lookZ, float reach, long now) {
        this.scale = Math.max(0.3f, height) / 32.0f;
        this.floor = y;
        this.feetX = x;
        this.feetZ = z;
        float length = (float)Math.sqrt(lookX * lookX + lookZ * lookZ);
        this.faceX = length > 1.0E-4f ? lookX / length : 0.0f;
        this.faceZ = length > 1.0E-4f ? lookZ / length : 1.0f;
        this.push = reach;
        this.born = now;
        this.simulated = now;
        this.active = true;
        this.motion = scripted;
        this.tint(1.0f, 1.0f, 1.0f, 1.0f);
        this.posed(0.0f);
    }

    void tint(float red, float green, float blue, float alpha) {
        this.tintRed = red;
        this.tintGreen = green;
        this.tintBlue = blue;
        this.tintAlpha = alpha;
    }

    int motion() {
        return this.motion;
    }

    long lifetime() {
        return this.motion == 5 ? 1500L : 2500L;
    }

    private void posed(float ms) {
        this.script.pose(this.motion, ms, this.scale, this.push);
        for (int p = 0; p < 6; ++p) {
            float[] local = this.script.rotation[p];
            float[] r = this.turn[p];
            for (int col = 0; col < 3; ++col) {
                r[col] = this.faceZ * local[col] + this.faceX * local[6 + col];
                r[3 + col] = local[3 + col];
                r[6 + col] = -this.faceX * local[col] + this.faceZ * local[6 + col];
            }
            float lx = this.script.centre[p][0] * this.scale;
            float ly = this.script.centre[p][1] * this.scale;
            float lz = this.script.centre[p][2] * this.scale;
            this.px[p] = this.feetX + (double)(this.faceZ * lx) + (double)(this.faceX * lz);
            this.py[p] = this.floor + (double)ly;
            this.pz[p] = this.feetZ - (double)(this.faceX * lx) + (double)(this.faceZ * lz);
        }
    }

    boolean active() {
        return this.active;
    }

    void stop() {
        this.active = false;
    }

    long born() {
        return this.born;
    }

    double floorY() {
        return this.floor;
    }

    double partX(int part) {
        return this.px[part];
    }

    double partY(int part) {
        return this.py[part];
    }

    double partZ(int part) {
        return this.pz[part];
    }

    void advance(long now) {
        if (!this.active) {
            return;
        }
        if (now - this.born >= this.lifetime()) {
            this.active = false;
            return;
        }
        if (this.motion != 0) {
            this.posed(now - this.born);
            return;
        }
        long from = Math.max(this.simulated, now - 250L);
        long steps = (long)((float)(now - from) / 8.333334f);
        for (long s = 0L; s < steps; ++s) {
            this.step();
        }
        this.simulated = from + (long)((float)steps * 0.008333334f * 1000.0f);
    }

    private void step() {
        int p;
        for (p = 0; p < 6; ++p) {
            double vx = (this.px[p] - this.lastX[p]) * (double)0.996f;
            double vy = (this.py[p] - this.lastY[p]) * (double)0.996f + -0.0016666669398546219;
            double vz = (this.pz[p] - this.lastZ[p]) * (double)0.996f;
            this.lastX[p] = this.px[p];
            this.lastY[p] = this.py[p];
            this.lastZ[p] = this.pz[p];
            int n = p;
            this.px[n] = this.px[n] + vx;
            int n2 = p;
            this.py[n2] = this.py[n2] + vy;
            int n3 = p;
            this.pz[n3] = this.pz[n3] + vz;
            int n4 = p;
            this.wx[n4] = this.wx[n4] * 0.985f;
            int n5 = p;
            this.wy[n5] = this.wy[n5] * 0.985f;
            int n6 = p;
            this.wz[n6] = this.wz[n6] * 0.985f;
            Ragdoll.rotate(this.turn[p], this.wx[p] * 0.008333334f, this.wy[p] * 0.008333334f, this.wz[p] * 0.008333334f);
        }
        for (int i = 0; i < 4; ++i) {
            for (int p2 = 1; p2 < 6; ++p2) {
                this.joint(p2);
            }
        }
        for (p = 0; p < 6; ++p) {
            this.ground(p);
        }
    }

    private void joint(int p) {
        float[] body = this.turn[0];
        float[] limb = this.turn[p];
        float ax = ANCHOR[p][0] * this.scale;
        float ay = ANCHOR[p][1] * this.scale;
        float az = ANCHOR[p][2] * this.scale;
        double anchorX = this.px[0] + (double)(body[0] * ax) + (double)(body[1] * ay) + (double)(body[2] * az);
        double anchorY = this.py[0] + (double)(body[3] * ax) + (double)(body[4] * ay) + (double)(body[5] * az);
        double anchorZ = this.pz[0] + (double)(body[6] * ax) + (double)(body[7] * ay) + (double)(body[8] * az);
        float jx = JOINT[p][0] * this.scale;
        float jy = JOINT[p][1] * this.scale;
        float jz = JOINT[p][2] * this.scale;
        float rx = limb[0] * jx + limb[1] * jy + limb[2] * jz;
        float ry = limb[3] * jx + limb[4] * jy + limb[5] * jz;
        float rz = limb[6] * jx + limb[7] * jy + limb[8] * jz;
        double dx = anchorX - (this.px[p] + (double)rx);
        double dy = anchorY - (this.py[p] + (double)ry);
        double dz = anchorZ - (this.pz[p] + (double)rz);
        float share = INVERSE_MASS[p] / (INVERSE_MASS[p] + INVERSE_MASS[0]);
        int n = p;
        this.px[n] = this.px[n] + dx * (double)share * 0.5;
        int n2 = p;
        this.py[n2] = this.py[n2] + dy * (double)share * 0.5;
        int n3 = p;
        this.pz[n3] = this.pz[n3] + dz * (double)share * 0.5;
        this.px[0] = this.px[0] - dx * (double)(1.0f - share) * 0.5;
        this.py[0] = this.py[0] - dy * (double)(1.0f - share) * 0.5;
        this.pz[0] = this.pz[0] - dz * (double)(1.0f - share) * 0.5;
        float lever = rx * rx + ry * ry + rz * rz;
        if (lever > 1.0E-6f) {
            float cx = (float)((double)ry * dz - (double)rz * dy) / lever * 0.5f;
            float cy = (float)((double)rz * dx - (double)rx * dz) / lever * 0.5f;
            float cz = (float)((double)rx * dy - (double)ry * dx) / lever * 0.5f;
            Ragdoll.rotate(limb, cx, cy, cz);
            int n4 = p;
            this.wx[n4] = this.wx[n4] + cx / 0.008333334f * 0.15f;
            int n5 = p;
            this.wy[n5] = this.wy[n5] + cy / 0.008333334f * 0.15f;
            int n6 = p;
            this.wz[n6] = this.wz[n6] + cz / 0.008333334f * 0.15f;
        }
    }

    private void ground(int p) {
        float[] r = this.turn[p];
        float hx = SIZE[p][0] * 0.5f * this.scale;
        float hy = SIZE[p][1] * 0.5f * this.scale;
        float hz = SIZE[p][2] * 0.5f * this.scale;
        double lowest = Double.MAX_VALUE;
        float lowX = 0.0f;
        float lowY = 0.0f;
        float lowZ = 0.0f;
        for (int n = 0; n < 8; ++n) {
            float lx = (n & 1) == 0 ? -hx : hx;
            float ly = (n & 2) == 0 ? -hy : hy;
            float lz = (n & 4) == 0 ? -hz : hz;
            float cx = r[0] * lx + r[1] * ly + r[2] * lz;
            float cy = r[3] * lx + r[4] * ly + r[5] * lz;
            float cz = r[6] * lx + r[7] * ly + r[8] * lz;
            if (!(this.py[p] + (double)cy < lowest)) continue;
            lowest = this.py[p] + (double)cy;
            lowX = cx;
            lowY = cy;
            lowZ = cz;
        }
        double depth = this.floor - lowest;
        if (depth <= 0.0) {
            return;
        }
        double vy = this.py[p] - this.lastY[p];
        int n = p;
        this.py[n] = this.py[n] + depth;
        this.lastY[p] = this.py[p] + (vy < 0.0 ? vy * (double)0.2f : 0.0);
        this.lastX[p] = this.px[p] - (this.px[p] - this.lastX[p]) * (double)0.8f;
        this.lastZ[p] = this.pz[p] - (this.pz[p] - this.lastZ[p]) * (double)0.8f;
        float lever = lowX * lowX + lowY * lowY + lowZ * lowZ + 1.0E-4f;
        float push = (float)depth * 30.0f;
        this.wx[p] = this.wx[p] * 0.8f - lowZ * push / lever * 0.02f;
        this.wz[p] = this.wz[p] * 0.8f + lowX * push / lever * 0.02f;
        int n2 = p;
        this.wy[n2] = this.wy[n2] * 0.8f;
    }

    static void rotate(float[] r, float ax, float ay, float az) {
        float angle = (float)Math.sqrt(ax * ax + ay * ay + az * az);
        if (angle < 1.0E-7f) {
            return;
        }
        float kx = ax / angle;
        float ky = ay / angle;
        float kz = az / angle;
        float c = (float)Math.cos(angle);
        float s = (float)Math.sin(angle);
        float t = 1.0f - c;
        float m0 = t * kx * kx + c;
        float m1 = t * kx * ky - s * kz;
        float m2 = t * kx * kz + s * ky;
        float m3 = t * kx * ky + s * kz;
        float m4 = t * ky * ky + c;
        float m5 = t * ky * kz - s * kx;
        float m6 = t * kx * kz - s * ky;
        float m7 = t * ky * kz + s * kx;
        float m8 = t * kz * kz + c;
        for (int col = 0; col < 3; ++col) {
            float a = r[col];
            float b = r[3 + col];
            float d = r[6 + col];
            r[col] = m0 * a + m1 * b + m2 * d;
            r[3 + col] = m3 * a + m4 * b + m5 * d;
            r[6 + col] = m6 * a + m7 * b + m8 * d;
        }
        Ragdoll.orthonormalize(r);
    }

    static void orthonormalize(float[] r) {
        float xl = (float)Math.sqrt(r[0] * r[0] + r[3] * r[3] + r[6] * r[6]);
        r[0] = r[0] / xl;
        r[3] = r[3] / xl;
        r[6] = r[6] / xl;
        float dot = r[0] * r[1] + r[3] * r[4] + r[6] * r[7];
        r[1] = r[1] - dot * r[0];
        r[4] = r[4] - dot * r[3];
        r[7] = r[7] - dot * r[6];
        float yl = (float)Math.sqrt(r[1] * r[1] + r[4] * r[4] + r[7] * r[7]);
        r[1] = r[1] / yl;
        r[4] = r[4] / yl;
        r[7] = r[7] / yl;
        r[2] = r[3] * r[7] - r[6] * r[4];
        r[5] = r[6] * r[1] - r[0] * r[7];
        r[8] = r[0] * r[4] - r[3] * r[1];
    }

    float fade(long now) {
        if (this.motion != 5) {
            return this.tintAlpha;
        }
        float age = (float)(now - this.born) / 1500.0f;
        float in = Math.min(1.0f, age / 0.12f);
        float out = age < 0.55f ? 1.0f : Math.max(0.0f, 1.0f - (age - 0.55f) / 0.45f);
        return this.tintAlpha * in * out;
    }

    float shrink(long now) {
        if (this.motion == 5) {
            return 1.0f + 0.12f * Math.min(1.0f, (float)(now - this.born) / 1500.0f);
        }
        long age = now - this.born;
        if (age <= 2000L) {
            return 1.0f;
        }
        return Math.max(0.0f, 1.0f - (float)(age - 2000L) / 500.0f);
    }

    int build(double cameraX, double cameraY, double cameraZ, long now) {
        if (!this.active) {
            return 0;
        }
        float size = this.scale * this.shrink(now);
        if (size <= 0.0f) {
            return 0;
        }
        float alpha = this.fade(now);
        int at = 0;
        for (int p = 0; p < 6; ++p) {
            float[] r = this.turn[p];
            float hx = SIZE[p][0] * 0.5f * size;
            float hy = SIZE[p][1] * 0.5f * size;
            float hz = SIZE[p][2] * 0.5f * size;
            float ox = (float)(this.px[p] - cameraX);
            float oy = (float)(this.py[p] - cameraY);
            float oz = (float)(this.pz[p] - cameraZ);
            for (int face = 0; face < 6; ++face) {
                float[] n = FACE_NORMAL[face];
                float nx = r[0] * n[0] + r[1] * n[1] + r[2] * n[2];
                float ny = r[3] * n[0] + r[4] * n[1] + r[5] * n[2];
                float nz = r[6] * n[0] + r[7] * n[1] + r[8] * n[2];
                float shade = FxDebris.shade(nx, ny, nz);
                float[] rect = this.rect(p, face);
                int[] signs = FACE[face];
                for (int k = 0; k < 4; ++k) {
                    int v = WINDING[k];
                    float lx = (float)signs[v * 3] * hx;
                    float ly = (float)signs[v * 3 + 1] * hy;
                    float lz = (float)signs[v * 3 + 2] * hz;
                    this.vertices[at] = ox + r[0] * lx + r[1] * ly + r[2] * lz;
                    this.vertices[at + 1] = oy + r[3] * lx + r[4] * ly + r[5] * lz;
                    this.vertices[at + 2] = oz + r[6] * lx + r[7] * ly + r[8] * lz;
                    this.vertices[at + 3] = v == 0 || v == 3 ? rect[0] : rect[2];
                    this.vertices[at + 4] = v < 2 ? rect[1] : rect[3];
                    this.vertices[at + 5] = shade * this.tintRed;
                    this.vertices[at + 6] = shade * this.tintGreen;
                    this.vertices[at + 7] = shade * this.tintBlue;
                    this.vertices[at + 8] = alpha;
                    at += 9;
                }
            }
        }
        return 6;
    }

    private float[] rect(int part, int face) {
        float height;
        float width;
        float v0;
        float u0;
        float u = UV[part][0];
        float v = UV[part][1];
        float w = SIZE[part][0];
        float h = SIZE[part][1];
        float d = SIZE[part][2];
        switch (face) {
            case 0: {
                u0 = u + d;
                v0 = v + d;
                width = w;
                height = h;
                break;
            }
            case 1: {
                u0 = u + d + w + d;
                v0 = v + d;
                width = w;
                height = h;
                break;
            }
            case 2: {
                u0 = u + d + w;
                v0 = v + d;
                width = d;
                height = h;
                break;
            }
            case 3: {
                u0 = u;
                v0 = v + d;
                width = d;
                height = h;
                break;
            }
            case 4: {
                u0 = u + d;
                v0 = v;
                width = w;
                height = d;
                break;
            }
            default: {
                u0 = u + d + w;
                v0 = v;
                width = w;
                height = d;
            }
        }
        this.rect[0] = u0 / 64.0f;
        this.rect[1] = v0 / 64.0f;
        this.rect[2] = (u0 + width) / 64.0f;
        this.rect[3] = (v0 + height) / 64.0f;
        return this.rect;
    }

    float[] vertices() {
        return this.vertices;
    }
}

