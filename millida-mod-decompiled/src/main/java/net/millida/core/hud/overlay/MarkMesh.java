/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.overlay;

import net.millida.core.hud.overlay.MarkAtlas;

public final class MarkMesh {
    public static final int STRIDE = 9;
    static final int QUAD_FLOATS = 36;
    static final float FLAT = 1.0E-6f;
    private final float[] vertices;
    private final int capacity;
    private int quads;

    public MarkMesh(int capacity) {
        this.capacity = Math.max(1, capacity);
        this.vertices = new float[this.capacity * 36];
    }

    void begin() {
        this.quads = 0;
    }

    public int quads() {
        return this.quads;
    }

    public int capacity() {
        return this.capacity;
    }

    public float[] vertices() {
        return this.vertices;
    }

    boolean full() {
        return this.quads >= this.capacity;
    }

    boolean edge(float ax, float ay, float az, float bx, float by, float bz, float perUnit, float minHalf, int argb, float alpha) {
        if (this.full()) {
            return false;
        }
        float dy = by - ay;
        float dz = bz - az;
        float sx = dy * az - dz * ay;
        float dx = bx - ax;
        float sy = dz * ax - dx * az;
        float sz = dx * ay - dy * ax;
        float length = (float)Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (length < 1.0E-6f) {
            return false;
        }
        sx /= length;
        sy /= length;
        sz /= length;
        float halfA = Math.max(minHalf, (float)Math.sqrt(ax * ax + ay * ay + az * az) * perUnit);
        float halfB = Math.max(minHalf, (float)Math.sqrt(bx * bx + by * by + bz * bz) * perUnit);
        float u = MarkAtlas.midU(16);
        float v = MarkAtlas.midV(16);
        int at = this.quads * 36;
        at = this.put(at, ax - sx * halfA, ay - sy * halfA, az - sz * halfA, u, v, argb, alpha);
        at = this.put(at, ax + sx * halfA, ay + sy * halfA, az + sz * halfA, u, v, argb, alpha);
        at = this.put(at, bx + sx * halfB, by + sy * halfB, bz + sz * halfB, u, v, argb, alpha);
        this.put(at, bx - sx * halfB, by - sy * halfB, bz - sz * halfB, u, v, argb, alpha);
        this.finish();
        return true;
    }

    boolean flat(float x, float y, float z, float half, int quarter, int cell, int argb, float alpha) {
        float fx;
        if (this.full()) {
            return false;
        }
        int turn = quarter & 3;
        float f = turn == 1 ? -1.0f : (fx = turn == 3 ? 1.0f : 0.0f);
        float fz = turn == 0 ? 1.0f : (turn == 2 ? -1.0f : 0.0f);
        float rx = -fz;
        float rz = fx;
        float ax = (rx + fx) * half;
        float az = (rz + fz) * half;
        float bx = (rx - fx) * half;
        float bz = (rz - fz) * half;
        float u0 = MarkAtlas.u0(cell);
        float u1 = MarkAtlas.u1(cell);
        float v0 = MarkAtlas.v0(cell);
        float v1 = MarkAtlas.v1(cell);
        int at = this.quads * 36;
        at = this.put(at, x - ax, y, z - az, u0, v1, argb, alpha);
        at = this.put(at, x + bx, y, z + bz, u1, v1, argb, alpha);
        at = this.put(at, x + ax, y, z + az, u1, v0, argb, alpha);
        this.put(at, x - bx, y, z - bz, u0, v0, argb, alpha);
        this.finish();
        return true;
    }

    boolean rect(float x, float y, float z, float rightX, float rightZ, float halfWidth, float halfHeight, int argb, float alpha) {
        if (this.full()) {
            return false;
        }
        float u = MarkAtlas.midU(16);
        float v = MarkAtlas.midV(16);
        float dx = rightX * halfWidth;
        float dz = rightZ * halfWidth;
        int at = this.quads * 36;
        at = this.put(at, x - dx, y - halfHeight, z - dz, u, v, argb, alpha);
        at = this.put(at, x + dx, y - halfHeight, z + dz, u, v, argb, alpha);
        at = this.put(at, x + dx, y + halfHeight, z + dz, u, v, argb, alpha);
        this.put(at, x - dx, y + halfHeight, z - dz, u, v, argb, alpha);
        this.finish();
        return true;
    }

    public static void premultiply(float[] source, int quads, float[] target) {
        int floats = quads * 36;
        for (int at = 0; at < floats; at += 9) {
            System.arraycopy(source, at, target, at, 5);
            float alpha = source[at + 8];
            target[at + 5] = source[at + 5] * alpha;
            target[at + 6] = source[at + 6] * alpha;
            target[at + 7] = source[at + 7] * alpha;
            target[at + 8] = alpha;
        }
    }

    private int put(int at, float x, float y, float z, float u, float v, int argb, float alpha) {
        this.vertices[at] = x;
        this.vertices[at + 1] = y;
        this.vertices[at + 2] = z;
        this.vertices[at + 3] = u;
        this.vertices[at + 4] = v;
        this.vertices[at + 5] = (float)(argb >> 16 & 0xFF) / 255.0f;
        this.vertices[at + 6] = (float)(argb >> 8 & 0xFF) / 255.0f;
        this.vertices[at + 7] = (float)(argb & 0xFF) / 255.0f;
        this.vertices[at + 8] = (float)(argb >>> 24) / 255.0f * alpha;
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

