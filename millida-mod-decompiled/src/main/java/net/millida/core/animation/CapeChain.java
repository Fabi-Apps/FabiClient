/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

public final class CapeChain {
    public static final float LENGTH = 16.0f;
    public static final float STEP = 0.016666668f;
    static final int MAX_STEPS = 4;
    static final float RESTART_AFTER = 0.25f;
    static final float MAX_PITCH = 78.0f;
    static final float MAX_CURL = 150.0f;
    static final float PULL_TOP = 260.0f;
    static final float PULL_HEM = 60.0f;
    static final float TIE = 120.0f;
    static final int FULL_LINKS = 16;
    static final float DAMPING = 0.7f;
    static final float WIND_SWING = 18.0f;
    static final float WIND_RATE = 4.2f;
    static final float WIND_WAVE = 5.5f;
    private final int links;
    private final float maxBend;
    private final float tie;
    private final float[] angle;
    private final float[] last;
    private final float[] speed;
    private float pending;
    private float clock;
    private boolean started;

    public CapeChain(int links) {
        if (links < 1) {
            throw new IllegalArgumentException("a cape needs at least one link");
        }
        this.links = links;
        this.maxBend = 150.0f / (float)links;
        float share = (float)links / 16.0f;
        this.tie = 120.0f * share * share;
        this.angle = new float[links];
        this.last = new float[links];
        this.speed = new float[links];
    }

    public int links() {
        return this.links;
    }

    public void rest(float pitchDegrees) {
        float pitch = CapeChain.clamp(pitchDegrees, 0.0f, 78.0f);
        for (int i = 0; i < this.links; ++i) {
            this.angle[i] = pitch;
            this.last[i] = pitch;
            this.speed[i] = 0.0f;
        }
        this.pending = 0.0f;
        this.started = true;
    }

    public void advance(float seconds, float pitchDegrees, float wind, float phase) {
        if (!this.started || !(seconds <= 0.25f)) {
            this.rest(pitchDegrees);
            return;
        }
        if (!(seconds > 0.0f)) {
            return;
        }
        float target = CapeChain.clamp(pitchDegrees, 0.0f, 78.0f);
        float gusts = CapeChain.clamp(wind, 0.0f, 1.0f);
        float turn = Float.isNaN(phase) || Float.isInfinite(phase) ? 0.0f : phase;
        this.pending += seconds;
        for (int steps = 0; this.pending >= 0.016666668f && steps < 4; ++steps) {
            this.step(target, gusts, turn);
            this.pending -= 0.016666668f;
        }
        if (this.pending >= 0.016666668f) {
            this.pending = 0.0f;
        }
    }

    public void bends(int pieces, float[] out) {
        if (pieces < 1 || this.links % pieces != 0 || out.length < pieces) {
            throw new IllegalArgumentException(this.links + " links do not split into " + pieces + " pieces");
        }
        int span = this.links / pieces;
        float share = this.started ? this.pending / 0.016666668f : 0.0f;
        float above = 0.0f;
        for (int piece = 0; piece < pieces; ++piece) {
            double down = 0.0;
            double back = 0.0;
            for (int i = piece * span; i < (piece + 1) * span; ++i) {
                double radians = Math.toRadians(this.last[i] + (this.angle[i] - this.last[i]) * share);
                down += Math.cos(radians);
                back += Math.sin(radians);
            }
            float pitch = (float)Math.toDegrees(Math.atan2(back, down));
            out[piece] = piece == 0 ? pitch : pitch - above;
            above = pitch;
        }
    }

    private void step(float target, float wind, float phase) {
        this.clock += 0.016666668f;
        float above = target;
        for (int i = 0; i < this.links; ++i) {
            float high;
            float depth = (float)(i + 1) / (float)this.links;
            float wanted = target;
            if (wind > 0.0f) {
                double travel = this.clock * 4.2f - depth * 5.5f + phase;
                wanted += wind * 18.0f * depth * (0.35f + 0.65f * (float)Math.sin(travel) + 0.3f * (float)Math.sin(travel * 0.37 + (double)phase));
            }
            float pull = 260.0f + -200.0f * depth;
            float push = pull * (wanted - this.angle[i]) + this.tie * (above - this.angle[i]) - 1.4f * (float)Math.sqrt(pull) * this.speed[i];
            this.last[i] = this.angle[i];
            int n = i;
            this.speed[n] = this.speed[n] + push * 0.016666668f;
            float next = this.angle[i] + this.speed[i] * 0.016666668f;
            float low = i == 0 ? 0.0f : Math.max(0.0f, above - this.maxBend);
            float f = high = i == 0 ? 78.0f : Math.min(78.0f, above + this.maxBend);
            if (!(next >= low) || !(next <= high)) {
                next = CapeChain.clamp(next, low, high);
                this.speed[i] = 0.0f;
            }
            this.angle[i] = next;
            above = next;
        }
    }

    static float clamp(float value, float min, float max) {
        if (Float.isNaN(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }
}

