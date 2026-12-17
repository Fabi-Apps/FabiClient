/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.visual.loading.LoadingEase;

final class LoadingCue {
    static final float NOT_YET = -1000000.0f;
    static final float BUILD_RATE = 1.25f;
    private final float buildEnd;
    private final boolean fixed;
    private float[] marks = new float[64];
    private float[] times = new float[64];
    private int count;
    private float reached;
    private float paced;
    private float lastPaced;

    private LoadingCue(float buildEnd, boolean fixed, float clock) {
        this.buildEnd = buildEnd;
        this.fixed = fixed;
        this.reached = clock;
        this.paced = clock;
        this.mark(0.0f, 0.0f);
    }

    static LoadingCue live(float buildEnd) {
        return new LoadingCue(buildEnd, false, 0.0f);
    }

    static LoadingCue fixed(float clock) {
        return new LoadingCue(0.0f, true, clock);
    }

    void advance(float step, float progress, boolean done) {
        if (this.fixed || !(step > 0.0f)) {
            return;
        }
        this.lastPaced = this.paced;
        this.paced += step;
        float target = done ? this.buildEnd : this.buildEnd * LoadingEase.clamp(progress);
        float next = Math.min(target, this.reached + step * 1.25f);
        if (next <= this.reached) {
            return;
        }
        if (this.times[this.count - 1] < this.lastPaced) {
            this.mark(this.reached, this.lastPaced);
        }
        this.reached = next;
        this.mark(this.reached, this.paced);
    }

    float since(float at) {
        if (this.fixed) {
            return this.paced - at;
        }
        float start = this.start(at);
        return start == Float.MAX_VALUE ? -1000000.0f : this.paced - start;
    }

    float reached() {
        if (this.fixed || this.reached < this.buildEnd) {
            return this.reached;
        }
        return this.buildEnd + this.paced - this.start(this.buildEnd);
    }

    float paced() {
        return this.paced;
    }

    boolean built() {
        return this.fixed || this.reached >= this.buildEnd;
    }

    private float start(float at) {
        if (at <= 0.0f) {
            return this.times[0];
        }
        if (at > this.buildEnd) {
            return this.reached < this.buildEnd ? Float.MAX_VALUE : this.start(this.buildEnd) + (at - this.buildEnd);
        }
        if (at > this.reached) {
            return Float.MAX_VALUE;
        }
        int low = 0;
        int high = this.count - 1;
        while (high - low > 1) {
            int middle = low + high >>> 1;
            if (this.marks[middle] < at) {
                low = middle;
                continue;
            }
            high = middle;
        }
        float span = this.marks[high] - this.marks[low];
        float k = span <= 0.0f ? 1.0f : (at - this.marks[low]) / span;
        return this.times[low] + (this.times[high] - this.times[low]) * LoadingEase.clamp(k);
    }

    private void mark(float at, float time) {
        if (this.count == this.marks.length) {
            float[] grownMarks = new float[this.count * 2];
            float[] grownTimes = new float[this.count * 2];
            System.arraycopy(this.marks, 0, grownMarks, 0, this.count);
            System.arraycopy(this.times, 0, grownTimes, 0, this.count);
            this.marks = grownMarks;
            this.times = grownTimes;
        }
        this.marks[this.count] = at;
        this.times[this.count] = time;
        ++this.count;
    }
}

