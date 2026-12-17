/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

public final class DioramaCamera {
    public static final float NORTH_UP = 180.0f;
    static final float FIT = 1.06f;
    static final float DIAGONAL = 1.42f;
    static final float EDGE = 1.5f;
    private float forwardX;
    private float forwardY;
    private float forwardZ;
    private float rightX;
    private float rightZ;
    private float upX;
    private float upY;
    private float upZ;
    private float half = 1.0f;

    public void set(float yawDegrees, float elevationDegrees, float half) {
        double yaw = Math.toRadians(yawDegrees);
        double elevation = Math.toRadians(Math.max(5.0f, Math.min(85.0f, elevationDegrees)));
        float flatX = (float)(-Math.sin(yaw));
        float flatZ = (float)Math.cos(yaw);
        float cos = (float)Math.cos(elevation);
        float sin = (float)Math.sin(elevation);
        this.forwardX = flatX * cos;
        this.forwardY = -sin;
        this.forwardZ = flatZ * cos;
        this.rightX = -flatZ;
        this.rightZ = flatX;
        this.upX = -this.forwardY * this.rightZ;
        this.upY = this.rightZ * this.forwardX - this.rightX * this.forwardZ;
        this.upZ = this.rightX * this.forwardY;
        this.half = Math.max(0.5f, half);
    }

    public static float half(int radius, boolean round, boolean rotate) {
        float reach = (float)radius + 1.5f;
        return reach * 1.06f * (!round && rotate ? 1.42f : 1.0f);
    }

    public void project(double dx, double dy, double dz, double[] out) {
        out[0] = (dx * (double)this.rightX + dz * (double)this.rightZ) / (double)this.half;
        out[1] = -(dx * (double)this.upX + dy * (double)this.upY + dz * (double)this.upZ) / (double)this.half;
    }

    public float forwardX() {
        return this.forwardX;
    }

    public float forwardY() {
        return this.forwardY;
    }

    public float forwardZ() {
        return this.forwardZ;
    }

    public float half() {
        return this.half;
    }
}

