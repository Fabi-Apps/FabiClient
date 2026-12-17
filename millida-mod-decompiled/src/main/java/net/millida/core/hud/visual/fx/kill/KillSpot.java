/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

public final class KillSpot {
    static final float WIDTH_SHARE = 0.34f;
    public double x;
    public double y;
    public double z;
    public float height;
    public float width;
    public float towardX;
    public float towardZ = 1.0f;
    public float sideX = 1.0f;
    public float sideZ;
    public float grow;
    public long now;
    public int entity = -1;

    public KillSpot set(double feetX, double feetY, double feetZ, float bodyHeight, float viewX, float viewZ, int size, long time) {
        this.x = feetX;
        this.y = feetY;
        this.z = feetZ;
        this.height = Math.max(0.3f, bodyHeight);
        this.width = Math.max(0.25f, this.height * 0.34f);
        float length = (float)Math.sqrt(viewX * viewX + viewZ * viewZ);
        if (length > 1.0E-4f) {
            this.towardX = viewX / length;
            this.towardZ = viewZ / length;
        } else {
            this.towardX = 0.0f;
            this.towardZ = 1.0f;
        }
        this.sideX = -this.towardZ;
        this.sideZ = this.towardX;
        this.grow = 0.75f + (float)Math.max(1, Math.min(10, size)) * 0.05f;
        this.now = time;
        this.entity = -1;
        return this;
    }

    public double middle() {
        return this.y + (double)this.height * 0.5;
    }
}

