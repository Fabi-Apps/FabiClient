/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.totem;

public final class TotemSpot {
    public double x;
    public double y;
    public double z;
    public float height;
    public float forwardX;
    public float forwardZ = 1.0f;
    public float rightX = -1.0f;
    public float rightZ;
    public float grow;
    public long now;

    public TotemSpot set(double feetX, double feetY, double feetZ, float bodyHeight, float bodyYawDegrees, int size, long time) {
        this.x = feetX;
        this.y = feetY;
        this.z = feetZ;
        this.height = Math.max(0.3f, bodyHeight);
        double turn = Math.toRadians(bodyYawDegrees);
        this.forwardX = (float)(-Math.sin(turn));
        this.forwardZ = (float)Math.cos(turn);
        this.rightX = (float)(-Math.cos(turn));
        this.rightZ = (float)(-Math.sin(turn));
        this.grow = 0.7f + (float)Math.max(1, Math.min(10, size)) * 0.06f;
        this.now = time;
        return this;
    }
}

