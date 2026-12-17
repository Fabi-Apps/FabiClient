/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

import net.millida.core.hud.visual.blocks.BlockAnimations;
import net.millida.core.hud.visual.blocks.BlockEase;
import net.millida.core.hud.visual.blocks.BlockHinge;
import net.millida.core.hud.visual.blocks.BlockKind;
import net.millida.core.hud.visual.blocks.BlockMatrix;
import net.millida.core.hud.visual.blocks.BlockSplit;
import net.millida.core.hud.visual.blocks.BlockSquash;

public final class BlockMotion {
    static final float SHELL = 1.01f;
    static final float PLACE_BUMP = 0.07f;
    static final float BARREL_BUMP = 0.05f;
    static final float SWAP = 0.5f;
    static final long SETTLE_MILLIS = 80L;
    static final long SETTLE_LIMIT_MILLIS = 450L;
    private final int x;
    private final int y;
    private final int z;
    private final BlockKind kind;
    private final long start;
    private final long millis;
    private final BlockHinge hinge;
    private final BlockSquash squash;
    private final BlockSplit split;
    private long releasedAt = -1L;
    private long meshedAt = -1L;
    private Object from;
    private Object to;

    BlockMotion(int x, int y, int z, BlockKind kind, long start, long millis, BlockHinge hinge, BlockSquash squash, BlockSplit split) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.kind = kind;
        this.start = start;
        this.millis = Math.max(1L, millis);
        this.hinge = hinge;
        this.squash = squash;
        this.split = split;
    }

    public int x() {
        return this.x;
    }

    public int y() {
        return this.y;
    }

    public int z() {
        return this.z;
    }

    public BlockKind kind() {
        return this.kind;
    }

    public BlockSplit split() {
        return this.split;
    }

    public long key() {
        return BlockAnimations.key(this.x, this.y, this.z);
    }

    public Object from() {
        return this.from;
    }

    public Object to() {
        return this.to;
    }

    public Object drawn(long now) {
        if (this.released()) {
            return this.kind == BlockKind.BREAK ? null : this.to;
        }
        return this.kind.drawsOld() && !this.swapped(now) ? this.from : this.to;
    }

    boolean swapped(long now) {
        return this.kind.swaps() && this.progress(now) >= 0.5f;
    }

    void states(Object from, Object to) {
        this.from = from;
        this.to = to;
    }

    public float progress(long now) {
        return BlockEase.clamp((float)(now - this.start) / (float)this.millis);
    }

    long start() {
        return this.start;
    }

    long millis() {
        return this.millis;
    }

    boolean finished(long now) {
        return now - this.start >= this.millis;
    }

    public boolean released() {
        return this.releasedAt >= 0L;
    }

    void release(long now) {
        if (this.releasedAt < 0L) {
            this.releasedAt = now;
        }
    }

    void meshed(long now) {
        if (this.released() && this.meshedAt < 0L) {
            this.meshedAt = now;
        }
    }

    boolean settled(long now) {
        if (!this.released()) {
            return false;
        }
        if (!this.kind.hides()) {
            return true;
        }
        return this.meshedAt >= 0L && now - this.meshedAt >= 80L || now - this.releasedAt >= 450L;
    }

    public float[] pose(int group, long now, float[] out) {
        if (this.released()) {
            return BlockMatrix.identity(out);
        }
        float t = this.progress(now);
        boolean swapped = this.swapped(now);
        switch (this.kind) {
            case DOOR: 
            case TRAPDOOR: {
                if (this.hinge == null) {
                    return BlockMatrix.identity(out);
                }
                float turn = BlockEase.swing(t) - (swapped ? 1.0f : 0.0f);
                return BlockMatrix.axisRotation(out, this.hinge.axis(), this.hinge.pivot(0), this.hinge.pivot(1), this.hinge.pivot(2), this.hinge.degrees() * turn);
            }
            case GATE: 
            case LEVER: {
                if (this.split == null) {
                    return BlockMatrix.identity(out);
                }
                return this.split.pose(group, BlockEase.swing(t) - (swapped ? 1.0f : 0.0f), out);
            }
            case BUTTON: {
                return this.squash(t, swapped, out);
            }
            case PLACE: {
                float grow = 1.01f + 0.07f * BlockEase.pulse(BlockEase.out(t));
                return BlockMatrix.scaleAbout(out, 0.5f, 0.5f, 0.5f, grow, grow, grow);
            }
            case BREAK: {
                float shrink = Math.max(0.001f, 1.0f - BlockEase.in(t));
                return BlockMatrix.scaleAbout(out, 0.5f, 0.5f, 0.5f, shrink, shrink, shrink);
            }
            case BARREL: {
                float bump = 1.01f + 0.05f * BlockEase.pulse(t);
                return BlockMatrix.scaleAbout(out, 0.5f, 0.5f, 0.5f, bump, bump, bump);
            }
        }
        return BlockMatrix.identity(out);
    }

    private float[] squash(float t, boolean swapped, float[] out) {
        if (this.squash == null || this.squash.ratio() <= 0.0f) {
            return BlockMatrix.identity(out);
        }
        float shown = 1.0f + (this.squash.ratio() - 1.0f) * BlockEase.out(t);
        float scale = swapped ? shown / this.squash.ratio() : shown;
        float[] factors = new float[]{1.0f, 1.0f, 1.0f};
        float[] pivot = new float[]{0.5f, 0.5f, 0.5f};
        factors[this.squash.axis()] = scale;
        pivot[this.squash.axis()] = this.squash.anchor();
        return BlockMatrix.scaleAbout(out, pivot[0], pivot[1], pivot[2], factors[0], factors[1], factors[2]);
    }

    boolean continues(BlockMotion earlier) {
        return earlier != null && earlier.kind == this.kind && this.kind != BlockKind.PLACE && this.kind != BlockKind.BREAK && this.kind != BlockKind.BARREL && !earlier.released();
    }
}

