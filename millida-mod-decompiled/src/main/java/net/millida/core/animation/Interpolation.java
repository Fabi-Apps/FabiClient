/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import java.util.Locale;

public enum Interpolation {
    LINEAR,
    STEP,
    SMOOTH;


    public static Interpolation parse(String raw) {
        if (raw == null) {
            return LINEAR;
        }
        String value = raw.trim().toLowerCase(Locale.ROOT);
        if (value.equals("step") || value.equals("hold") || value.equals("nearest")) {
            return STEP;
        }
        if (value.equals("smooth") || value.equals("catmullrom") || value.equals("bezier")) {
            return SMOOTH;
        }
        return LINEAR;
    }

    public static float catmullRom(float p0, float p1, float p2, float p3, float t) {
        float t2 = t * t;
        float t3 = t2 * t;
        return 0.5f * (2.0f * p1 + (p2 - p0) * t + (2.0f * p0 - 5.0f * p1 + 4.0f * p2 - p3) * t2 + (3.0f * p1 - p0 - 3.0f * p2 + p3) * t3);
    }

    public float blend(float from, float to, float progress) {
        float t = Math.max(0.0f, Math.min(1.0f, progress));
        if (this == STEP) {
            return t >= 1.0f ? to : from;
        }
        if (this == SMOOTH) {
            return from + (to - from) * (t * t * (3.0f - 2.0f * t));
        }
        return from + (to - from) * t;
    }
}

