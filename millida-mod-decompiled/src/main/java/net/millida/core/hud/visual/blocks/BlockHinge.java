/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

import net.millida.core.hud.visual.blocks.BlockBox;

public final class BlockHinge {
    private static final float[] TURNS = new float[]{90.0f, -90.0f};
    private final int axis;
    private final float[] pivot;
    private final float degrees;

    BlockHinge(int axis, float[] pivot, float degrees) {
        this.axis = axis;
        this.pivot = pivot;
        this.degrees = degrees;
    }

    public int axis() {
        return this.axis;
    }

    public float pivot(int index) {
        return this.pivot[index];
    }

    public float degrees() {
        return this.degrees;
    }

    public static BlockHinge solve(BlockBox from, BlockBox to) {
        if (from == null || to == null || from.sameAlong(to, 0) && from.sameAlong(to, 1) && from.sameAlong(to, 2)) {
            return null;
        }
        for (int axis = 0; axis < 3; ++axis) {
            if (!from.sameAlong(to, axis)) continue;
            int u = (axis + 1) % 3;
            int v = (axis + 2) % 3;
            float lowU = Math.max(from.min(u), to.min(u));
            float highU = Math.min(from.max(u), to.max(u));
            float lowV = Math.max(from.min(v), to.min(v));
            float highV = Math.min(from.max(v), to.max(v));
            if (highU < lowU - 0.001f || highV < lowV - 0.001f) continue;
            float pivotU = (lowU + highU) * 0.5f;
            float pivotV = (lowV + highV) * 0.5f;
            for (float turn : TURNS) {
                if (!BlockHinge.matches(from, to, u, v, pivotU, pivotV, turn)) continue;
                float[] pivot = new float[3];
                pivot[axis] = from.center(axis);
                pivot[u] = pivotU;
                pivot[v] = pivotV;
                return new BlockHinge(axis, pivot, turn);
            }
        }
        return null;
    }

    private static boolean matches(BlockBox from, BlockBox to, int u, int v, float pivotU, float pivotV, float turn) {
        float sign = turn > 0.0f ? 1.0f : -1.0f;
        float aU = -sign * (from.min(v) - pivotV) + pivotU;
        float bU = -sign * (from.max(v) - pivotV) + pivotU;
        float aV = sign * (from.min(u) - pivotU) + pivotV;
        float bV = sign * (from.max(u) - pivotU) + pivotV;
        return BlockHinge.close(Math.min(aU, bU), to.min(u)) && BlockHinge.close(Math.max(aU, bU), to.max(u)) && BlockHinge.close(Math.min(aV, bV), to.min(v)) && BlockHinge.close(Math.max(aV, bV), to.max(v));
    }

    private static boolean close(float a, float b) {
        return Math.abs(a - b) < 0.001f;
    }
}

