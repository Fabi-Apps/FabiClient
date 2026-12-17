/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

final class StepCadence {
    static final int NONE = 0;
    static final int WALK = 1;
    static final int RUN = 2;
    static final int LAND = 3;
    static final double WALK_STRIDE = 1.5;
    static final double RUN_STRIDE = 2.0;
    static final double LAND_MIN = 0.6;
    static final double LAND_MAX = 3.0;
    static final double LEAP = 8.0;
    private boolean known;
    private boolean grounded;
    private boolean left;
    private double lastX;
    private double lastY;
    private double lastZ;
    private double travelled;
    private double peak;
    private float strength;

    StepCadence() {
    }

    int advance(double x, double y, double z, boolean ground, boolean sprinting, boolean sneaking) {
        double stride;
        if (!this.known) {
            this.known = true;
            this.grounded = ground;
            this.lastX = x;
            this.lastY = y;
            this.lastZ = z;
            this.peak = y;
            this.travelled = 0.0;
            return 0;
        }
        double dx = x - this.lastX;
        double dz = z - this.lastZ;
        double moved = Math.sqrt(dx * dx + dz * dz);
        double before = this.lastY;
        boolean was = this.grounded;
        this.lastX = x;
        this.lastY = y;
        this.lastZ = z;
        this.grounded = ground;
        if (moved > 8.0 || Math.abs(y - before) > 8.0) {
            this.peak = y;
            this.travelled = 0.0;
            return 0;
        }
        if (!ground) {
            this.peak = was ? Math.max(before, y) : Math.max(this.peak, y);
            return 0;
        }
        if (!was) {
            double fall = this.peak - y;
            this.peak = y;
            if (fall >= 0.6) {
                this.travelled = 0.0;
                if (fall < 3.0) {
                    this.strength = (float)(fall / 3.0);
                    this.left = !this.left;
                    return 3;
                }
                return 0;
            }
        }
        this.travelled += moved;
        double d = stride = sprinting ? 2.0 : 1.5;
        if (this.travelled < stride) {
            return 0;
        }
        this.travelled -= stride;
        if (this.travelled > stride) {
            this.travelled = 0.0;
        }
        boolean bl = this.left = !this.left;
        if (sneaking) {
            return 0;
        }
        return sprinting ? 2 : 1;
    }

    float strength() {
        return this.strength;
    }

    boolean left() {
        return this.left;
    }

    void reset() {
        this.known = false;
        this.travelled = 0.0;
    }
}

