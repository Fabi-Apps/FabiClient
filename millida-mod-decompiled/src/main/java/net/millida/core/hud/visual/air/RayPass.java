/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.air;

import net.millida.core.hud.visual.air.SunPath;

public final class RayPass {
    public static final int SUN = 0;
    public static final int STRENGTH = 2;
    public static final int TINT = 3;
    public static final int SAMPLES = 6;
    public static final int REACH = 7;
    public static final int ASPECT = 8;
    public static final int DECAY = 9;
    public static final int HALO = 10;
    public static final int HALO_SIZE = 11;
    public static final int SOURCE = 12;
    public static final int VALUES = 13;
    public static final int TEXELS = 16;
    static final int[] SAMPLE_STEPS = new int[]{0, 14, 22, 32};
    static final float[] DECAY_STEPS = new float[]{0.0f, 0.93f, 0.945f, 0.955f};
    static final float STRENGTH_SCALE = 0.45f;
    static final float HALO_SCALE = 0.35f;
    static final float OFF_SCREEN = 0.4f;
    static final float MOON_SHARE = 0.35f;
    static final int SUN_HIGH = 16774364;
    static final int SUN_LOW = 0xFFC88C;
    static final int MOON = 11519231;
    private final float[] sun = new float[3];
    private final float[] screen = new float[2];

    public boolean prepare(float[] view, float[] projection, float aspect, Look look, int quality, float[] out) {
        int tint;
        for (int i = 0; i < 13; ++i) {
            out[i] = 0.0f;
        }
        if (quality <= 0 || look.dayTime < 0L || !look.overworld || look.underwater || look.strength <= 0.0f) {
            return false;
        }
        SunPath.sun(look.dayTime, this.sun);
        float weight = SunPath.smooth(-0.04f, 0.12f, this.sun[1]);
        if (weight > 0.02f) {
            tint = RayPass.mix(0xFFC88C, 16774364, SunPath.smooth(0.05f, 0.5f, this.sun[1]));
        } else if (look.moon && -this.sun[1] > 0.0f) {
            this.sun[0] = -this.sun[0];
            this.sun[1] = -this.sun[1];
            this.sun[2] = -this.sun[2];
            weight = SunPath.smooth(-0.04f, 0.15f, this.sun[1]) * 0.35f;
            tint = 11519231;
        } else {
            return false;
        }
        if (!RayPass.project(view, projection, this.sun, this.screen)) {
            return false;
        }
        float outside = Math.max(Math.max(-this.screen[0], this.screen[0] - 1.0f), Math.max(-this.screen[1], this.screen[1] - 1.0f));
        float onScreen = 1.0f - Math.max(0.0f, outside) / 0.4f;
        float strength = look.strength * weight * (1.0f - 0.85f * RayPass.clamp01(look.rain)) * RayPass.clamp01(onScreen) * 0.45f;
        if (strength <= 0.002f) {
            return false;
        }
        int level = Math.min(3, quality);
        out[0] = this.screen[0];
        out[1] = this.screen[1];
        out[2] = strength;
        out[3] = (float)(tint >> 16 & 0xFF) / 255.0f;
        out[4] = (float)(tint >> 8 & 0xFF) / 255.0f;
        out[5] = (float)(tint & 0xFF) / 255.0f;
        out[6] = SAMPLE_STEPS[level];
        out[7] = 0.85f;
        out[8] = aspect > 0.0f ? aspect : 1.0f;
        out[9] = DECAY_STEPS[level];
        out[10] = look.halo ? strength / 0.45f * 0.35f : 0.0f;
        out[11] = 0.07f;
        out[12] = 0.28f;
        return true;
    }

    public static boolean project(float[] view, float[] projection, float[] direction, float[] out) {
        float x = direction[0];
        float y = direction[1];
        float z = direction[2];
        float vx = view[0] * x + view[4] * y + view[8] * z;
        float vy = view[1] * x + view[5] * y + view[9] * z;
        float vz = view[2] * x + view[6] * y + view[10] * z;
        float cx = projection[0] * vx + projection[4] * vy + projection[8] * vz;
        float cy = projection[1] * vx + projection[5] * vy + projection[9] * vz;
        float cw = projection[3] * vx + projection[7] * vy + projection[11] * vz;
        if (cw <= 1.0E-4f) {
            return false;
        }
        out[0] = cx / cw * 0.5f + 0.5f;
        out[1] = cy / cw * 0.5f + 0.5f;
        return true;
    }

    private static int mix(int from, int to, float share) {
        int r = Math.round((float)(from >> 16 & 0xFF) + (float)((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * share);
        int g = Math.round((float)(from >> 8 & 0xFF) + (float)((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * share);
        int b = Math.round((float)(from & 0xFF) + (float)((to & 0xFF) - (from & 0xFF)) * share);
        return r << 16 | g << 8 | b;
    }

    private static float clamp01(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }

    public static final class Look {
        public float strength = 0.5f;
        public boolean moon = true;
        public boolean halo = true;
        public long dayTime = -1L;
        public float rain;
        public boolean underwater;
        public boolean overworld = true;
    }
}

