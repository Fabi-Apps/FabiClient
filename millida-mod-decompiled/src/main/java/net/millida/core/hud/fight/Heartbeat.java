/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.fight;

public final class Heartbeat {
    static final long SLOWEST_MILLIS = 1000L;
    static final long FASTEST_MILLIS = 450L;
    private static final float[] KEYS = new float[]{0.0f, 0.25f, 0.45f, 1.0f};
    private static final float[] LEVELS = new float[]{0.85f, 0.35f, 0.7f, 0.25f};

    private Heartbeat() {
    }

    public static long period(float danger) {
        float d = Math.max(0.0f, Math.min(1.0f, danger));
        return Math.round(1000.0f - 550.0f * d);
    }

    public static float level(float phase) {
        float p = phase - (float)Math.floor(phase);
        for (int i = 1; i < KEYS.length; ++i) {
            if (!(p <= KEYS[i])) continue;
            float share = (p - KEYS[i - 1]) / (KEYS[i] - KEYS[i - 1]);
            return LEVELS[i - 1] + (LEVELS[i] - LEVELS[i - 1]) * share;
        }
        return LEVELS[LEVELS.length - 1];
    }

    public static float at(long now, float danger) {
        long period = Heartbeat.period(danger);
        return Heartbeat.level((float)(now % period) / (float)period) / LEVELS[0];
    }
}

