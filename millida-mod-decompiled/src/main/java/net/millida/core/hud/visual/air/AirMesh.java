/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.air;

public final class AirMesh {
    public static final int STRIDE = 9;
    static final int QUAD_FLOATS = 36;
    private final float[] vertices;
    private final int capacity;
    private int quads;

    public AirMesh(int capacity) {
        this.capacity = Math.max(1, capacity);
        this.vertices = new float[this.capacity * 36];
    }

    public void begin() {
        this.quads = 0;
    }

    public int quads() {
        return this.quads;
    }

    public int capacity() {
        return this.capacity;
    }

    public boolean full() {
        return this.quads >= this.capacity;
    }

    public float[] vertices() {
        return this.vertices;
    }

    void corner(int corner, float x, float y, float z, float u, float v, float r, float g, float b, float a) {
        int at = this.quads * 36 + corner * 9;
        this.vertices[at] = x;
        this.vertices[at + 1] = y;
        this.vertices[at + 2] = z;
        this.vertices[at + 3] = u;
        this.vertices[at + 4] = v;
        this.vertices[at + 5] = r;
        this.vertices[at + 6] = g;
        this.vertices[at + 7] = b;
        this.vertices[at + 8] = a;
    }

    void close() {
        ++this.quads;
    }
}

