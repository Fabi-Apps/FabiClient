/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

import net.millida.core.hud.visual.blocks.BlockBox;

public final class BlockSquash {
    private final int axis;
    private final float anchor;
    private final float ratio;

    BlockSquash(int axis, float anchor, float ratio) {
        this.axis = axis;
        this.anchor = anchor;
        this.ratio = ratio;
    }

    public int axis() {
        return this.axis;
    }

    public float anchor() {
        return this.anchor;
    }

    public float ratio() {
        return this.ratio;
    }

    public static BlockSquash solve(BlockBox from, BlockBox to) {
        if (from == null || to == null) {
            return null;
        }
        int changed = -1;
        for (int axis = 0; axis < 3; ++axis) {
            if (from.sameAlong(to, axis)) continue;
            if (changed >= 0) {
                return null;
            }
            changed = axis;
        }
        if (changed < 0 || from.length(changed) < 0.001f) {
            return null;
        }
        float ratio = to.length(changed) / from.length(changed);
        if (Math.abs(from.min(changed) - to.min(changed)) < 0.001f) {
            return new BlockSquash(changed, from.min(changed), ratio);
        }
        if (Math.abs(from.max(changed) - to.max(changed)) < 0.001f) {
            return new BlockSquash(changed, from.max(changed), ratio);
        }
        return null;
    }
}

