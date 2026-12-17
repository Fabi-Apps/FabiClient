/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;

final class WdScroll {
    static final float STEP = 64.0f;
    static final float BAR = 6.0f;
    private static final float GRAB = 16.0f;
    private static final float EASE_PER_SECOND = 16.0f;
    private float pos;
    private float target;
    private float max;
    private float view;
    private float content;
    private long clock;
    private boolean dragging;
    private float grab;
    private float trackX;
    private float trackY;
    private float trackH;

    WdScroll() {
    }

    float max() {
        return this.max;
    }

    float target() {
        return this.target;
    }

    void reset() {
        this.pos = 0.0f;
        this.target = 0.0f;
    }

    void measure(float contentHeight, float viewHeight) {
        this.content = contentHeight;
        this.view = viewHeight;
        this.max = Math.max(0.0f, contentHeight - viewHeight);
        this.pos = this.clamp(this.pos);
        this.target = this.clamp(this.target);
    }

    void wheel(float notches) {
        this.target = this.clamp(this.target - notches * 64.0f);
    }

    void step(boolean smooth) {
        long now = System.nanoTime();
        float dt = this.clock == 0L ? 0.0f : Math.min(0.05f, (float)(now - this.clock) / 1.0E9f);
        this.clock = now;
        if (!smooth || this.dragging) {
            this.pos = this.target;
            return;
        }
        this.pos += (this.target - this.pos) * (1.0f - (float)Math.exp(-dt * 16.0f));
        if (Math.abs(this.target - this.pos) < 0.25f) {
            this.pos = this.target;
        }
    }

    float offset(float u) {
        return (float)Math.round(this.pos * u) / u;
    }

    void bar(Ds d, Hits hits, float right, float top, float height) {
        this.trackX = right - 6.0f;
        this.trackY = top;
        this.trackH = height;
        if (this.max <= 0.0f) {
            return;
        }
        float thumb = this.thumbHeight();
        float at = top + (height - thumb) * (this.pos / this.max);
        boolean hot = this.dragging || hits.over(right - 16.0f, top, 16.0f, height);
        d.rect(this.trackX, top, 6.0f, height, Integer.MIN_VALUE);
        d.rect(this.trackX, at, 6.0f, thumb, hot ? -3619648 : -7633019);
        d.rect(this.trackX, at, 5.0f, 1.0f, -987928);
        d.rect(this.trackX, at, 1.0f, thumb - 1.0f, -987928);
        d.rect(this.trackX + 6.0f - 1.0f, at, 1.0f, thumb, -12961994);
        d.rect(this.trackX, at + thumb - 1.0f, 6.0f, 1.0f, -12961994);
    }

    boolean press(float x, float y) {
        if (this.max <= 0.0f || x < this.trackX + 6.0f - 16.0f || x >= this.trackX + 6.0f + 4.0f || y < this.trackY || y >= this.trackY + this.trackH) {
            return false;
        }
        float thumb = this.thumbHeight();
        float at = this.trackY + (this.trackH - thumb) * (this.pos / this.max);
        this.grab = y >= at && y < at + thumb ? y - at : thumb / 2.0f;
        this.dragging = true;
        this.drag(y);
        return true;
    }

    boolean drag(float y) {
        if (!this.dragging) {
            return false;
        }
        float room = this.trackH - this.thumbHeight();
        float fraction = room <= 0.0f ? 0.0f : (y - this.grab - this.trackY) / room;
        this.pos = this.target = this.clamp(fraction * this.max);
        return true;
    }

    void release() {
        this.dragging = false;
    }

    boolean dragging() {
        return this.dragging;
    }

    private float thumbHeight() {
        return Math.max(28.0f, Math.min(this.trackH, this.trackH * this.view / Math.max(this.view, this.content)));
    }

    private float clamp(float v) {
        return Math.max(0.0f, Math.min(this.max, v));
    }
}

