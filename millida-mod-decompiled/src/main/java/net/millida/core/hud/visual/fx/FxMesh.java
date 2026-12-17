/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxAtlas;
import net.millida.core.hud.visual.fx.FxColor;

public final class FxMesh {
    public static final int STRIDE = 9;
    static final int QUAD_FLOATS = 36;
    private final float[] vertices;
    private final int capacity;
    private int limit;
    private int quads;
    private int dropped;
    double originX;
    double originY;
    double originZ;
    float rightX;
    float rightY;
    float rightZ;
    float upX;
    float upY;
    float upZ;
    float forwardX;
    float forwardY;
    float forwardZ;

    public FxMesh(int capacity) {
        this.capacity = Math.max(1, capacity);
        this.vertices = new float[this.capacity * 36];
        this.limit = this.capacity;
    }

    public void begin(double cameraX, double cameraY, double cameraZ, float yawDegrees, float pitchDegrees, int maxQuads) {
        this.originX = cameraX;
        this.originY = cameraY;
        this.originZ = cameraZ;
        double yaw = Math.toRadians(yawDegrees);
        double pitch = Math.toRadians(pitchDegrees);
        float sy = (float)Math.sin(yaw);
        float cy = (float)Math.cos(yaw);
        float sp = (float)Math.sin(pitch);
        float cp = (float)Math.cos(pitch);
        this.forwardX = -sy * cp;
        this.forwardY = -sp;
        this.forwardZ = cy * cp;
        this.rightX = -cy;
        this.rightY = 0.0f;
        this.rightZ = -sy;
        this.upX = this.rightY * this.forwardZ - this.rightZ * this.forwardY;
        this.upY = this.rightZ * this.forwardX - this.rightX * this.forwardZ;
        this.upZ = this.rightX * this.forwardY - this.rightY * this.forwardX;
        this.limit = Math.max(0, Math.min(this.capacity, maxQuads));
        this.quads = 0;
        this.dropped = 0;
    }

    public int quads() {
        return this.quads;
    }

    public int dropped() {
        return this.dropped;
    }

    public float[] vertices() {
        return this.vertices;
    }

    public boolean full() {
        return this.quads >= this.limit;
    }

    public double cameraX() {
        return this.originX;
    }

    public double cameraY() {
        return this.originY;
    }

    public double cameraZ() {
        return this.originZ;
    }

    public void screenAxes(float[] out) {
        out[0] = this.rightX;
        out[1] = this.rightY;
        out[2] = this.rightZ;
        out[3] = this.upX;
        out[4] = this.upY;
        out[5] = this.upZ;
    }

    float depth(float x, float y, float z) {
        return x * this.forwardX + y * this.forwardY + z * this.forwardZ;
    }

    public boolean sprite(double x, double y, double z, float half, float angle, int cell, float r, float g, float b, float a) {
        if (this.full()) {
            ++this.dropped;
            return false;
        }
        float px = (float)(x - this.originX);
        float py = (float)(y - this.originY);
        float pz = (float)(z - this.originZ);
        if (this.depth(px, py, pz) < -half) {
            return false;
        }
        float c = (float)Math.cos(angle) * half;
        float s = (float)Math.sin(angle) * half;
        float ax = this.rightX * c + this.upX * s;
        float ay = this.rightY * c + this.upY * s;
        float az = this.rightZ * c + this.upZ * s;
        float bx = this.upX * c - this.rightX * s;
        float by = this.upY * c - this.rightY * s;
        float bz = this.upZ * c - this.rightZ * s;
        int at = this.quads * 36;
        float u0 = FxAtlas.u0(cell);
        float u1 = FxAtlas.u1(cell);
        float v0 = FxAtlas.v0(cell);
        float v1 = FxAtlas.v1(cell);
        at = this.put(at, px - ax - bx, py - ay - by, pz - az - bz, u0, v1, r, g, b, a);
        at = this.put(at, px + ax - bx, py + ay - by, pz + az - bz, u1, v1, r, g, b, a);
        at = this.put(at, px + ax + bx, py + ay + by, pz + az + bz, u1, v0, r, g, b, a);
        this.put(at, px - ax + bx, py - ay + by, pz - az + bz, u0, v0, r, g, b, a);
        this.finish();
        return true;
    }

    public boolean ground(double x, double y, double z, float half, float angle, int cell, float r, float g, float b, float a) {
        if (this.full()) {
            ++this.dropped;
            return false;
        }
        float px = (float)(x - this.originX);
        float py = (float)(y - this.originY);
        float pz = (float)(z - this.originZ);
        if (this.depth(px, py, pz) < -half * 1.5f) {
            return false;
        }
        float c = (float)Math.cos(angle) * half;
        float s = (float)Math.sin(angle) * half;
        int at = this.quads * 36;
        float u0 = FxAtlas.u0(cell);
        float u1 = FxAtlas.u1(cell);
        float v0 = FxAtlas.v0(cell);
        float v1 = FxAtlas.v1(cell);
        at = this.put(at, px - c + s, py, pz - s - c, u0, v1, r, g, b, a);
        at = this.put(at, px + c + s, py, pz + s - c, u1, v1, r, g, b, a);
        at = this.put(at, px + c - s, py, pz + s + c, u1, v0, r, g, b, a);
        this.put(at, px - c - s, py, pz - s + c, u0, v0, r, g, b, a);
        this.finish();
        return true;
    }

    public boolean piece(float ax, float ay, float az, float asx, float asy, float asz, float aw, float ar, float ag, float ab, float aa, float bx, float by, float bz, float bsx, float bsy, float bsz, float bw, float br, float bg, float bb, float ba) {
        if (this.full()) {
            ++this.dropped;
            return false;
        }
        if (aa <= 0.0f && ba <= 0.0f) {
            return false;
        }
        int at = this.quads * 36;
        float u0 = FxAtlas.u0(5);
        float u1 = FxAtlas.u1(5);
        float v = (FxAtlas.v0(5) + FxAtlas.v1(5)) * 0.5f;
        at = this.put(at, ax - asx * aw, ay - asy * aw, az - asz * aw, u0, v, ar, ag, ab, aa);
        at = this.put(at, ax + asx * aw, ay + asy * aw, az + asz * aw, u1, v, ar, ag, ab, aa);
        at = this.put(at, bx + bsx * bw, by + bsy * bw, bz + bsz * bw, u1, v, br, bg, bb, ba);
        this.put(at, bx - bsx * bw, by - bsy * bw, bz - bsz * bw, u0, v, br, bg, bb, ba);
        this.finish();
        return true;
    }

    public boolean wall(float ax, float az, float ay0, float ay1, int ac0, float aa0, int ac1, float aa1, float bx, float bz, float by0, float by1, int bc0, float ba0, int bc1, float ba1) {
        if (this.full()) {
            ++this.dropped;
            return false;
        }
        if (aa0 <= 0.0f && aa1 <= 0.0f && ba0 <= 0.0f && ba1 <= 0.0f) {
            return false;
        }
        int at = this.quads * 36;
        float u = (FxAtlas.u0(0) + FxAtlas.u1(0)) * 0.5f;
        float v = (FxAtlas.v0(0) + FxAtlas.v1(0)) * 0.5f;
        at = this.put(at, ax, ay0, az, u, v, FxColor.red(ac0), FxColor.green(ac0), FxColor.blue(ac0), aa0);
        at = this.put(at, bx, by0, bz, u, v, FxColor.red(bc0), FxColor.green(bc0), FxColor.blue(bc0), ba0);
        at = this.put(at, bx, by1, bz, u, v, FxColor.red(bc1), FxColor.green(bc1), FxColor.blue(bc1), ba1);
        this.put(at, ax, ay1, az, u, v, FxColor.red(ac1), FxColor.green(ac1), FxColor.blue(ac1), aa1);
        this.finish();
        return true;
    }

    public boolean patch(float ax, float ay, float az, int ac, float aa, float bx, float by, float bz, int bc, float ba, float cx, float cy, float cz, int cc, float ca, float dx, float dy, float dz, int dc, float da) {
        if (this.full()) {
            ++this.dropped;
            return false;
        }
        if (aa <= 0.0f && ba <= 0.0f && ca <= 0.0f && da <= 0.0f) {
            return false;
        }
        int at = this.quads * 36;
        float u = (FxAtlas.u0(0) + FxAtlas.u1(0)) * 0.5f;
        float v = (FxAtlas.v0(0) + FxAtlas.v1(0)) * 0.5f;
        at = this.put(at, ax, ay, az, u, v, FxColor.red(ac), FxColor.green(ac), FxColor.blue(ac), aa);
        at = this.put(at, bx, by, bz, u, v, FxColor.red(bc), FxColor.green(bc), FxColor.blue(bc), ba);
        at = this.put(at, cx, cy, cz, u, v, FxColor.red(cc), FxColor.green(cc), FxColor.blue(cc), ca);
        this.put(at, dx, dy, dz, u, v, FxColor.red(dc), FxColor.green(dc), FxColor.blue(dc), da);
        this.finish();
        return true;
    }

    private int put(int at, float x, float y, float z, float u, float v, float r, float g, float b, float a) {
        this.vertices[at] = x;
        this.vertices[at + 1] = y;
        this.vertices[at + 2] = z;
        this.vertices[at + 3] = u;
        this.vertices[at + 4] = v;
        this.vertices[at + 5] = r * a;
        this.vertices[at + 6] = g * a;
        this.vertices[at + 7] = b * a;
        this.vertices[at + 8] = a;
        return at + 9;
    }

    private void finish() {
        int at = this.quads * 36;
        float ay = this.vertices[at + 1];
        float e1y = this.vertices[at + 18 + 1] - ay;
        float e2z = this.vertices[at + 27 + 2] - this.vertices[at + 9 + 2];
        float az = this.vertices[at + 2];
        float e1z = this.vertices[at + 18 + 2] - az;
        float e2y = this.vertices[at + 27 + 1] - this.vertices[at + 9 + 1];
        float nx = e1y * e2z - e1z * e2y;
        float ax = this.vertices[at];
        float e2x = this.vertices[at + 27] - this.vertices[at + 9];
        float e1x = this.vertices[at + 18] - ax;
        float ny = e1z * e2x - e1x * e2z;
        float nz = e1x * e2y - e1y * e2x;
        if (nx * ax + ny * ay + nz * az > 0.0f) {
            int first = at + 9;
            int third = at + 27;
            for (int i = 0; i < 9; ++i) {
                float keep = this.vertices[first + i];
                this.vertices[first + i] = this.vertices[third + i];
                this.vertices[third + i] = keep;
            }
        }
        ++this.quads;
    }
}

