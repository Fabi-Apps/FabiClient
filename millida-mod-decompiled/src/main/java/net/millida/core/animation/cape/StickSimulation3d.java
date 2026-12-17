/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation.cape;

import net.millida.core.animation.cape.CapeSimulation;

public final class StickSimulation3d
extends CapeSimulation {
    private static final float MAX_BEND = 20.0f;
    private static final int SELF_CLIP_RUNS = 32;

    public StickSimulation3d() {
        super(3);
    }

    @Override
    public void layOut() {
        for (int i = 0; i < this.x.length; ++i) {
            this.x[i] = -i;
            this.y[i] = -i;
            this.z[i] = 0.0f;
        }
        this.copyToPrevious();
    }

    @Override
    public void simulate() {
        this.applyGravity();
        this.preventClipping();
        this.preventSelfClipping(32);
        this.applyMotion();
        this.preventSelfClipping(32);
        for (int i = 1; i < this.x.length - 2; ++i) {
            this.preventHardBend(i, 20.0f);
        }
        this.limitLength();
    }
}

