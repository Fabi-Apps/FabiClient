/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

public final class BiteTimeline {
    public static final float LIFT = 0.2f;
    public static final long SETTLE_NANOS = 90000000L;
    public static final long PULSE_NANOS = 220000000L;

    private BiteTimeline() {
    }

    public static float progress(int remaining, int total) {
        if (total <= 0) {
            return 0.0f;
        }
        return BiteTimeline.clamp01(1.0f - (float)remaining / (float)total);
    }

    public static int taken(float progress, int bites) {
        if (bites <= 0 || progress <= 0.2f) {
            return 0;
        }
        float share = (progress - 0.2f) / 0.8f;
        return Math.max(0, Math.min(bites, (int)Math.floor(share * (float)(bites + 1))));
    }

    public static float size(int taken, int bites, float shrink) {
        if (bites <= 0) {
            return 1.0f;
        }
        float eaten = (float)Math.max(0, Math.min(bites, taken)) / (float)bites;
        return 1.0f - BiteTimeline.clamp01(shrink) * eaten;
    }

    public static float settle(long sinceBite) {
        if (sinceBite <= 0L) {
            return 0.0f;
        }
        float t = BiteTimeline.clamp01((float)sinceBite / 9.0E7f);
        return t * t * (3.0f - 2.0f * t);
    }

    public static float pulse(long sinceBite) {
        if (sinceBite < 0L || sinceBite >= 220000000L) {
            return 0.0f;
        }
        float t = (float)sinceBite / 2.2E8f;
        return (float)Math.sin(Math.PI * (double)t) * (1.0f - t);
    }

    static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }
}

