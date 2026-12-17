/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

import net.millida.core.hud.visual.blocks.BlockBox;
import net.millida.core.hud.visual.blocks.BlockMatrix;

public final class BlockSplit {
    public static final int FIXED = 0;
    public static final int GROUPS = 3;
    static final float PIXEL = 0.0625f;
    static final float LEVER_BASE = 0.21875f;
    static final float GATE_POST = 0.125f;
    static final float GATE_BAND = 0.15625f;
    private final boolean gate;
    private final int axis;
    private final boolean low;
    private final float[][] pivots = new float[3][];
    private final float[][] axes = new float[3][];
    private final float[] degrees = new float[3];

    private BlockSplit(boolean gate, int axis, boolean low) {
        this.gate = gate;
        this.axis = axis;
        this.low = low;
    }

    public static BlockSplit lever(BlockBox outline, float[] oldCentroids, float[] newCentroids) {
        int face;
        int n = face = outline == null ? -1 : outline.touchedFace();
        if (face < 0) {
            return null;
        }
        BlockSplit split = new BlockSplit(false, face / 2, face % 2 == 0);
        float[] pivot = new float[]{0.5f, 0.5f, 0.5f};
        pivot[split.axis] = split.low ? 0.0625f : 0.9375f;
        float[] from = split.mean(oldCentroids, 1);
        float[] to = split.mean(newCentroids, 1);
        return split.turn(1, pivot, from, to) ? split : null;
    }

    public static BlockSplit gate(BlockBox outline, float[] oldCentroids, float[] newCentroids) {
        if (outline == null) {
            return null;
        }
        int along = outline.length(0) >= outline.length(2) ? 0 : 2;
        BlockSplit split = new BlockSplit(true, along, true);
        for (int side = 1; side <= 2; ++side) {
            float s = side == 1 ? 0.0625f : 0.9375f;
            float[] pivot = new float[]{0.5f, 0.5f, 0.5f};
            pivot[along] = s;
            float[] from = split.mean(oldCentroids, side);
            float[] to = split.mean(newCentroids, side);
            if (from == null || to == null) {
                return null;
            }
            from[1] = pivot[1];
            to[1] = pivot[1];
            if (split.turn(side, pivot, from, to)) continue;
            return null;
        }
        return split;
    }

    public int group(float x, float y, float z) {
        if (!this.gate) {
            float distance = this.low ? BlockSplit.coordinate(this.axis, x, y, z) : 1.0f - BlockSplit.coordinate(this.axis, x, y, z);
            return distance > 0.21875f ? 1 : 0;
        }
        int across = this.axis == 0 ? 2 : 0;
        float s = BlockSplit.coordinate(this.axis, x, y, z);
        float off = Math.abs(BlockSplit.coordinate(across, x, y, z) - 0.5f);
        if (off > 0.15625f || s > 0.125f && s < 0.875f) {
            return s < 0.5f ? 1 : 2;
        }
        return 0;
    }

    public boolean moves(int group) {
        return group > 0 && group < 3 && this.axes[group] != null;
    }

    public float degrees(int group) {
        return this.moves(group) ? this.degrees[group] : 0.0f;
    }

    public float[] pose(int group, float amount, float[] out) {
        if (!this.moves(group)) {
            return BlockMatrix.identity(out);
        }
        float[] pivot = this.pivots[group];
        float[] turn = this.axes[group];
        return BlockMatrix.rotationAbout(out, pivot[0], pivot[1], pivot[2], turn[0], turn[1], turn[2], this.degrees[group] * amount);
    }

    private float[] mean(float[] centroids, int group) {
        if (centroids == null) {
            return null;
        }
        float[] sum = new float[3];
        int count = 0;
        int i = 0;
        while (i + 2 < centroids.length) {
            if (this.group(centroids[i], centroids[i + 1], centroids[i + 2]) == group) {
                sum[0] = sum[0] + centroids[i];
                sum[1] = sum[1] + centroids[i + 1];
                sum[2] = sum[2] + centroids[i + 2];
                ++count;
            }
            i += 3;
        }
        if (count == 0) {
            return null;
        }
        sum[0] = sum[0] / (float)count;
        sum[1] = sum[1] / (float)count;
        sum[2] = sum[2] / (float)count;
        return sum;
    }

    private boolean turn(int group, float[] pivot, float[] from, float[] to) {
        if (from == null || to == null) {
            return false;
        }
        float ax = from[0] - pivot[0];
        float ay = from[1] - pivot[1];
        float az = from[2] - pivot[2];
        float bx = to[0] - pivot[0];
        float by = to[1] - pivot[1];
        float bz = to[2] - pivot[2];
        float cx = ay * bz - az * by;
        float cy = az * bx - ax * bz;
        float cz = ax * by - ay * bx;
        float cross = (float)Math.sqrt(cx * cx + cy * cy + cz * cz);
        float dot = ax * bx + ay * by + az * bz;
        if (cross < 1.0E-5f) {
            return false;
        }
        this.pivots[group] = pivot;
        this.axes[group] = new float[]{cx / cross, cy / cross, cz / cross};
        this.degrees[group] = (float)Math.toDegrees(Math.atan2(cross, dot));
        return true;
    }

    private static float coordinate(int axis, float x, float y, float z) {
        return axis == 0 ? x : (axis == 1 ? y : z);
    }
}

