/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

public final class MarkerPose {
    public double x;
    public double y;
    public double z;
    public float width;
    public float height;
    public float radius;
    public float alpha;
    public float appear;
    public float hot;
    public float boost;
    public float flash;
    public float grow;
    public float detail;
    public double phase;
    public long now;
    public boolean halos;

    public double middle() {
        return this.y + (double)this.height * 0.5;
    }

    public int scaled(int count, int least) {
        return Math.max(least, Math.round((float)count * this.detail));
    }
}

