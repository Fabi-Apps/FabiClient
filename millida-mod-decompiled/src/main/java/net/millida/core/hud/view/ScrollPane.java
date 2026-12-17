/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.view.Scroller;

final class ScrollPane {
    private final Scroller scroller = new Scroller();
    private int offset;
    private int max;
    private boolean placed;
    private int left;
    private int top;
    private int right;
    private int bottom;
    private boolean barShown;
    private int barLeft;
    private int barRight;
    private int barTop;
    private int barHeight;
    private int thumbTop;
    private int thumbHeight;
    private int barRange;
    private boolean held;
    private int grab;

    ScrollPane() {
    }

    int offset() {
        return this.offset;
    }

    int max() {
        return this.max;
    }

    void frame(long now) {
        this.offset = this.scroller.frame(this.offset, now, false);
        this.placed = false;
        if (!this.held) {
            this.barShown = false;
        }
    }

    void measure(int content, int visible) {
        this.max = Math.max(0, content - visible);
        this.offset = Math.max(0, Math.min(this.offset, this.max));
        this.scroller.drew(this.offset, this.max);
    }

    void area(int left, int top, int right, int bottom) {
        this.left = left;
        this.top = top;
        this.right = right;
        this.bottom = bottom;
        this.placed = true;
    }

    boolean over(int x, int y) {
        return this.placed && x >= this.left && x < this.right && y >= this.top && y < this.bottom;
    }

    int wheelStep(int x, int y) {
        if (!this.over(x, y)) {
            return -1;
        }
        return this.max > 0 ? 24 : 0;
    }

    boolean wheel(int x, int y, double amount) {
        if (!this.over(x, y)) {
            return false;
        }
        this.scroller.wheel(amount > 0.0 ? -24 : 24, this.max);
        return true;
    }

    void bar(int left, int right, int top, int height, int thumbTop, int thumbHeight, int range) {
        this.barShown = true;
        this.barLeft = left;
        this.barRight = right;
        this.barTop = top;
        this.barHeight = height;
        this.thumbTop = thumbTop;
        this.thumbHeight = thumbHeight;
        this.barRange = range;
    }

    boolean onBar(int x, int y) {
        return this.barShown && this.max > 0 && x >= this.barLeft && x < this.barRight && y >= this.barTop && y < this.barTop + this.barHeight;
    }

    boolean press(int x, int y) {
        if (!this.onBar(x, y)) {
            return false;
        }
        this.held = true;
        this.grab = y >= this.thumbTop && y < this.thumbTop + this.thumbHeight ? y - this.thumbTop : this.thumbHeight / 2;
        this.drag(y);
        return true;
    }

    boolean drag(int y) {
        if (!this.held) {
            return false;
        }
        int room = Math.max(1, this.barHeight - this.thumbHeight);
        float along = Math.max(0.0f, Math.min(1.0f, (float)(y - this.grab - this.barTop) / (float)room));
        this.offset = Math.max(0, Math.min(this.max, Math.round(along * (float)this.barRange)));
        this.thumbTop = this.barTop + Math.round(along * (float)(this.barHeight - this.thumbHeight));
        return true;
    }

    int thumbTop() {
        return this.thumbTop;
    }

    boolean held() {
        return this.held;
    }

    void release() {
        this.held = false;
    }

    void reset() {
        this.offset = 0;
        this.held = false;
    }
}

