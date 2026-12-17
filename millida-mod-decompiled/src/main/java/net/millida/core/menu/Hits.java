/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.List;

final class Hits {
    private final List<Hit> hits = new ArrayList<Hit>();
    private float mouseX = -1.0f;
    private float mouseY = -1.0f;
    private boolean clipped;
    private float clipLeft;
    private float clipTop;
    private float clipRight;
    private float clipBottom;

    Hits() {
    }

    void begin(float mx, float my) {
        this.hits.clear();
        this.mouseX = mx;
        this.mouseY = my;
        this.clipped = false;
    }

    void clip(float x, float y, float w, float h) {
        this.clipped = true;
        this.clipLeft = x;
        this.clipTop = y;
        this.clipRight = x + w;
        this.clipBottom = y + h;
    }

    void unclip() {
        this.clipped = false;
    }

    boolean add(float x, float y, float w, float h, Runnable action) {
        float bottom;
        float left = this.clipped ? Math.max(x, this.clipLeft) : x;
        float top = this.clipped ? Math.max(y, this.clipTop) : y;
        float right = this.clipped ? Math.min(x + w, this.clipRight) : x + w;
        float f = bottom = this.clipped ? Math.min(y + h, this.clipBottom) : y + h;
        if (right <= left || bottom <= top) {
            return false;
        }
        this.hits.add(new Hit(left, top, right - left, bottom - top, action, null));
        return this.mouseX >= left && this.mouseX < right && this.mouseY >= top && this.mouseY < bottom;
    }

    List<float[]> rects() {
        ArrayList<float[]> out = new ArrayList<float[]>();
        for (Hit hit : this.hits) {
            out.add(new float[]{hit.x, hit.y, hit.w, hit.h});
        }
        return out;
    }

    float mouseX() {
        return this.mouseX;
    }

    boolean over(float x, float y, float w, float h) {
        if (this.clipped && (this.mouseX < this.clipLeft || this.mouseX >= this.clipRight || this.mouseY < this.clipTop || this.mouseY >= this.clipBottom)) {
            return false;
        }
        return this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + h;
    }

    boolean click(float px, float py) {
        for (int i = this.hits.size() - 1; i >= 0; --i) {
            Hit hit = this.hits.get(i);
            if (!hit.covers(px, py)) continue;
            if (hit.action != null) {
                hit.action.run();
            }
            return true;
        }
        return false;
    }

    private static final class Hit {
        final float x;
        final float y;
        final float w;
        final float h;
        final Runnable action;
        final String tip;

        Hit(float x, float y, float w, float h, Runnable action, String tip) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.action = action;
            this.tip = tip;
        }

        boolean covers(float px, float py) {
            return px >= this.x && px < this.x + this.w && py >= this.y && py < this.y + this.h;
        }
    }
}

