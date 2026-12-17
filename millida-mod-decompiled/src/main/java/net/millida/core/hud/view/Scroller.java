/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

public final class Scroller {
    private static final float RATE = 26.0f;
    private static final float MAX_STEP_SECONDS = 0.1f;
    private float goal;
    private float position;
    private int drawn;
    private long at;
    private boolean known;

    public int frame(int current, long now, boolean instant) {
        if (!this.known || current != this.drawn) {
            this.known = true;
            this.goal = current;
            this.position = current;
            this.drawn = current;
            this.at = now;
            return current;
        }
        float seconds = Math.max(0.0f, Math.min(0.1f, (float)(now - this.at) / 1000.0f));
        this.at = now;
        if (instant) {
            this.position = this.goal;
        } else {
            this.position += (this.goal - this.position) * (1.0f - (float)Math.exp(-26.0f * seconds));
            if (Math.abs(this.goal - this.position) < 0.5f) {
                this.position = this.goal;
            }
        }
        this.drawn = Math.round(this.position);
        return this.drawn;
    }

    public void drew(int current, int max) {
        this.goal = Math.max(0.0f, Math.min(this.goal, (float)max));
        if (current != this.drawn) {
            this.goal = current;
            this.position = current;
        }
        this.drawn = current;
    }

    public void wheel(int step, int max) {
        this.goal = Math.max(0.0f, Math.min(this.goal + (float)step, (float)max));
    }

    public boolean moving() {
        return Math.abs(this.goal - this.position) >= 0.5f;
    }
}

