/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

public final class MeshQuad {
    public static final int VERTEX_STRIDE = 5;
    public static final int VERTICES = 4;
    private final float[] data;
    private final float normalX;
    private final float normalY;
    private final float normalZ;

    public MeshQuad(float[] data, float normalX, float normalY, float normalZ) {
        if (data == null || data.length != 20) {
            throw new IllegalArgumentException("quad needs 20 numbers");
        }
        this.data = data;
        this.normalX = normalX;
        this.normalY = normalY;
        this.normalZ = normalZ;
    }

    public float x(int vertex) {
        return this.data[vertex * 5];
    }

    public float y(int vertex) {
        return this.data[vertex * 5 + 1];
    }

    public float z(int vertex) {
        return this.data[vertex * 5 + 2];
    }

    public float u(int vertex) {
        return this.data[vertex * 5 + 3];
    }

    public float v(int vertex) {
        return this.data[vertex * 5 + 4];
    }

    public float normalX() {
        return this.normalX;
    }

    public float normalY() {
        return this.normalY;
    }

    public float normalZ() {
        return this.normalZ;
    }
}

