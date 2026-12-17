/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.air;

public final class SunPath {
    static final double DAY = 24000.0;

    private SunPath() {
    }

    public static float celestial(long dayTime) {
        double day = SunPath.frac((double)dayTime / 24000.0 - 0.25);
        double eased = 0.5 - Math.cos(day * Math.PI) / 2.0;
        return (float)((day * 2.0 + eased) / 3.0);
    }

    public static void sun(long dayTime, float[] out) {
        double angle = (double)SunPath.celestial(dayTime) * Math.PI * 2.0;
        out[0] = (float)(-Math.sin(angle));
        out[1] = (float)Math.cos(angle);
        out[2] = 0.0f;
    }

    public static float height(long dayTime) {
        return (float)Math.cos((double)SunPath.celestial(dayTime) * Math.PI * 2.0);
    }

    public static float daylight(long dayTime) {
        if (dayTime < 0L) {
            return 1.0f;
        }
        return SunPath.smooth((SunPath.height(dayTime) + 0.1f) / 0.35f);
    }

    public static float twilight(long dayTime) {
        if (dayTime < 0L) {
            return 0.0f;
        }
        float distance = Math.abs(SunPath.height(dayTime) - 0.02f);
        return Math.max(0.0f, 1.0f - distance / 0.22f);
    }

    static float smooth(float value) {
        float t = value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
        return t * t * (3.0f - 2.0f * t);
    }

    static float smooth(float from, float to, float value) {
        return SunPath.smooth((value - from) / (to - from));
    }

    private static double frac(double value) {
        return value - Math.floor(value);
    }
}

