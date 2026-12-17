/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

final class FarParticles {
    static final double NEAR = 16.0;
    static final double MIDDLE = 32.0;
    private int middleCount;
    private int farCount;

    FarParticles() {
    }

    synchronized boolean keep(double distanceSquared) {
        if (distanceSquared < 256.0) {
            return true;
        }
        if (distanceSquared < 1024.0) {
            this.middleCount = this.middleCount + 1 & 1;
            return this.middleCount == 0;
        }
        this.farCount = this.farCount + 1 & 3;
        return this.farCount == 0;
    }
}

