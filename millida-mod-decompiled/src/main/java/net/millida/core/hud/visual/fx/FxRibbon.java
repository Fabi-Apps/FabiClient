/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxMesh;

public final class FxRibbon {
    private final int capacity;
    private final float[] x;
    private final float[] y;
    private final float[] z;
    private final float[] width;
    private final float[] red;
    private final float[] green;
    private final float[] blue;
    private final float[] alpha;
    private int count;

    public FxRibbon(int capacity) {
        this.capacity = Math.max(2, capacity);
        this.x = new float[this.capacity];
        this.y = new float[this.capacity];
        this.z = new float[this.capacity];
        this.width = new float[this.capacity];
        this.red = new float[this.capacity];
        this.green = new float[this.capacity];
        this.blue = new float[this.capacity];
        this.alpha = new float[this.capacity];
    }

    public FxRibbon begin() {
        this.count = 0;
        return this;
    }

    public int capacity() {
        return this.capacity;
    }

    public int size() {
        return this.count;
    }

    public boolean full() {
        return this.count >= this.capacity;
    }

    public boolean add(FxMesh mesh, double px, double py, double pz, float halfWidth, int argb, float a) {
        if (this.count >= this.capacity) {
            return false;
        }
        this.x[this.count] = (float)(px - mesh.originX);
        this.y[this.count] = (float)(py - mesh.originY);
        this.z[this.count] = (float)(pz - mesh.originZ);
        this.width[this.count] = halfWidth;
        this.red[this.count] = FxColor.red(argb);
        this.green[this.count] = FxColor.green(argb);
        this.blue[this.count] = FxColor.blue(argb);
        this.alpha[this.count] = a;
        ++this.count;
        return true;
    }

    public int flush(FxMesh mesh, float widthScale, float alphaScale, boolean upright) {
        if (this.count < 2) {
            return 0;
        }
        int laid = 0;
        float psx = 0.0f;
        float psy = 0.0f;
        float psz = 0.0f;
        for (int i = 0; i < this.count; ++i) {
            int j;
            float sz;
            float sy;
            float sx;
            if (upright) {
                sx = 0.0f;
                sy = 1.0f;
                sz = 0.0f;
            } else {
                float tx;
                float tz;
                int before = Math.max(0, i - 1);
                int after = Math.min(this.count - 1, i + 1);
                float ty = this.y[after] - this.y[before];
                sx = ty * this.z[i] - (tz = this.z[after] - this.z[before]) * this.y[i];
                float length = (float)Math.sqrt(sx * sx + (sy = tz * this.x[i] - (tx = this.x[after] - this.x[before]) * this.z[i]) * sy + (sz = tx * this.y[i] - ty * this.x[i]) * sz);
                if (length < 1.0E-6f) {
                    sx = psx;
                    sy = psy;
                    sz = psz;
                } else {
                    sx /= length;
                    sy /= length;
                    sz /= length;
                    if (i > 0 && sx * psx + sy * psy + sz * psz < 0.0f) {
                        sx = -sx;
                        sy = -sy;
                        sz = -sz;
                    }
                }
            }
            if (i > 0 && mesh.piece(this.x[j = i - 1], this.y[j], this.z[j], psx, psy, psz, this.width[j] * widthScale, this.red[j], this.green[j], this.blue[j], this.alpha[j] * alphaScale, this.x[i], this.y[i], this.z[i], sx, sy, sz, this.width[i] * widthScale, this.red[i], this.green[i], this.blue[i], this.alpha[i] * alphaScale)) {
                ++laid;
            }
            psx = sx;
            psy = sy;
            psz = sz;
        }
        return laid;
    }

    static void line(FxMesh mesh, float ax, float ay, float az, float bx, float by, float bz, float halfWidth, float r, float g, float b, float alphaA, float alphaB) {
        float ty = by - ay;
        float mz = (az + bz) * 0.5f;
        float tz = bz - az;
        float my = (ay + by) * 0.5f;
        float sx = ty * mz - tz * my;
        float mx = (ax + bx) * 0.5f;
        float tx = bx - ax;
        float sy = tz * mx - tx * mz;
        float sz = tx * my - ty * mx;
        float length = (float)Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (length < 1.0E-6f) {
            return;
        }
        mesh.piece(ax, ay, az, sx /= length, sy /= length, sz /= length, halfWidth, r, g, b, alphaA, bx, by, bz, sx, sy, sz, halfWidth * 0.6f, r, g, b, alphaB);
    }
}

