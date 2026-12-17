/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

public final class SkyMesh {
    public static final int STRIDE = 9;
    static final int QUAD_FLOATS = 36;
    static final float DARK = 0.003921569f;
    private final float[] vertices;
    private final int capacity;
    private int quads;
    private int corner;

    public SkyMesh(int capacity) {
        this.capacity = Math.max(1, capacity);
        this.vertices = new float[this.capacity * 36];
    }

    public void begin() {
        this.quads = 0;
        this.corner = 0;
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

    public boolean full() {
        return this.quads >= this.capacity;
    }

    public void corner(float x, float y, float z, float u, float v, float r, float g, float b) {
        if (this.quads >= this.capacity) {
            return;
        }
        int at = this.quads * 36 + this.corner * 9;
        this.vertices[at] = x;
        this.vertices[at + 1] = y;
        this.vertices[at + 2] = z;
        this.vertices[at + 3] = u;
        this.vertices[at + 4] = v;
        this.vertices[at + 5] = r;
        this.vertices[at + 6] = g;
        this.vertices[at + 7] = b;
        this.vertices[at + 8] = 1.0f;
        ++this.corner;
        if (this.corner == 4) {
            this.corner = 0;
            this.close();
        }
    }

    private void close() {
        int at = this.quads * 36;
        if (this.dark(at)) {
            return;
        }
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

    private boolean dark(int at) {
        for (int i = 0; i < 4; ++i) {
            int c = at + i * 9 + 5;
            if (!(this.vertices[c] > 0.003921569f) && !(this.vertices[c + 1] > 0.003921569f) && !(this.vertices[c + 2] > 0.003921569f)) continue;
            return false;
        }
        return true;
    }
}

