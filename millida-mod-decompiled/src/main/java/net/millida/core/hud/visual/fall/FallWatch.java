/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fall;

import net.millida.core.hud.visual.VisualFrame;

public final class FallWatch {
    private static final FallWatch CLIENT = new FallWatch();
    private volatile boolean present;
    private volatile double fallDistance;
    private volatile double motionY;
    private volatile boolean inFluid;

    public static FallWatch client() {
        return CLIENT;
    }

    public void observe(VisualFrame frame) {
        this.present = frame.inWorld;
        this.fallDistance = frame.fallDistance;
        this.motionY = frame.motionY;
        this.inFluid = frame.inFluid;
    }

    public boolean falling(double minSpeed) {
        return this.present && !this.inFluid && this.motionY < -minSpeed;
    }

    public double fallDistance() {
        return this.fallDistance;
    }
}

