/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation.cape;

import net.millida.core.animation.cape.CapeSimulation;

public final class StickSimulationDungeons
extends CapeSimulation {
    private static final float MAX_BEND = 20.0f;
    private static final int SELF_CLIP_RUNS = 10;

    public StickSimulationDungeons() {
        super(30);
    }

    @Override
    public void simulate() {
        this.applyGravity();
        this.preventClipping();
        this.applyMotion();
        for (int i = 1; i < this.x.length - 1; ++i) {
            this.preventHardBend(i, i == this.x.length / 2 ? 20.0f : 0.0f);
        }
        this.preventSelfClipping(10);
        this.limitLength();
    }
}

