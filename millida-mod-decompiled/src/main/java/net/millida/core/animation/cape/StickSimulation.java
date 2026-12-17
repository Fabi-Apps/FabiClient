/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation.cape;

import net.millida.core.animation.cape.CapeSimulation;

public final class StickSimulation
extends CapeSimulation {
    private static final float MAX_BEND = 5.0f;
    private static final double DEGREES = 57.2958;

    public StickSimulation() {
        super(3);
    }

    @Override
    public void setGravityDirection(float gx, float gy, float gz) {
        this.gravityX = gx;
        this.gravityY = gy;
    }

    @Override
    public void applyMovement(float dx, float dy, float dz) {
        this.move(dx, dy, 0.0f);
    }

    @Override
    public void simulate() {
        this.applyGravity();
        this.preventClipping();
        this.preventHardBends();
        this.applyMotion();
        this.limitLength();
    }

    private void preventHardBends() {
        for (int i = this.x.length - 2; i >= 1; --i) {
            double abs;
            double angle = Math.atan2(this.y[i + 1] - this.y[i], this.x[i + 1] - this.x[i]) - Math.atan2(this.y[i - 1] - this.y[i], this.x[i - 1] - this.x[i]);
            if ((angle *= 57.2958) > 360.0) {
                angle -= 360.0;
            }
            if (angle < -360.0) {
                angle += 360.0;
            }
            if ((abs = Math.abs(angle)) < 175.0) {
                this.replace(i, angle, 176.0);
            }
            if (!(abs > 185.0)) continue;
            this.replace(i, angle, 184.0);
        }
    }

    private void replace(int i, double angle, double target) {
        double theta = target / 57.2958;
        float px = this.x[i - 1] - this.x[i];
        float py = this.y[i - 1] - this.y[i];
        if (angle < 0.0) {
            theta *= -1.0;
        }
        double cos = Math.cos(theta);
        double sin = Math.sin(theta);
        this.x[i + 1] = (float)((double)px * cos - (double)py * sin + (double)this.x[i]);
        this.y[i + 1] = (float)((double)px * sin + (double)py * cos + (double)this.y[i]);
    }
}

