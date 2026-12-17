/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

public final class BlockBox {
    static final float EPSILON = 0.001f;
    private final float[] min = new float[3];
    private final float[] max = new float[3];

    public BlockBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        this.min[0] = (float)Math.min(minX, maxX);
        this.min[1] = (float)Math.min(minY, maxY);
        this.min[2] = (float)Math.min(minZ, maxZ);
        this.max[0] = (float)Math.max(minX, maxX);
        this.max[1] = (float)Math.max(minY, maxY);
        this.max[2] = (float)Math.max(minZ, maxZ);
    }

    public float min(int axis) {
        return this.min[axis];
    }

    public float max(int axis) {
        return this.max[axis];
    }

    public float length(int axis) {
        return this.max[axis] - this.min[axis];
    }

    public float center(int axis) {
        return (this.min[axis] + this.max[axis]) * 0.5f;
    }

    boolean sameAlong(BlockBox other, int axis) {
        return Math.abs(this.min[axis] - other.min[axis]) < 0.001f && Math.abs(this.max[axis] - other.max[axis]) < 0.001f;
    }

    int touchedFace() {
        int found = -1;
        for (int axis = 0; axis < 3; ++axis) {
            boolean high;
            boolean low = Math.abs(this.min[axis]) < 0.001f;
            boolean bl = high = Math.abs(this.max[axis] - 1.0f) < 0.001f;
            if (low == high) continue;
            if (found >= 0) {
                return -1;
            }
            found = low ? axis * 2 : axis * 2 + 1;
        }
        return found;
    }
}

