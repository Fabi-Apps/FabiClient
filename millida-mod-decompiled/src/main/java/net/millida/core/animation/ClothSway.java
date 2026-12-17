/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import net.millida.core.cosmetics.CosmeticSlot;

public final class ClothSway {
    public static final float REST_PITCH = 6.0f;
    public static final float VERTICAL_GAIN = 24.0f;
    public static final float MAX_PITCH = 68.0f;
    public static final float MAX_ROLL = 18.0f;

    private ClothSway() {
    }

    public static boolean hangs(CosmeticSlot slot) {
        return slot != null && slot.hangs();
    }

    public static void angles(float flap, float lean, float lean2, float strength, float[] out) {
        float pitch = (6.0f + lean / 2.0f + flap) * strength;
        out[0] = ClothSway.clamp(pitch, -68.0f, 68.0f);
        out[1] = 0.0f;
        out[2] = ClothSway.clamp(lean2 / 2.0f * strength, -18.0f, 18.0f);
    }

    public static void lag(double lagX, double lagY, double lagZ, float bodyYawDegrees, float walkDistance, float bob, boolean crouching, float[] out) {
        double radians = Math.toRadians(bodyYawDegrees);
        double sin = Math.sin(radians);
        double cos = -Math.cos(radians);
        float flap = ClothSway.clamp((float)(lagY * 24.0), -18.0f, 40.0f);
        float lean = ClothSway.clamp((float)((lagX * sin + lagZ * cos) * 100.0), 0.0f, 150.0f);
        float lean2 = ClothSway.clamp((float)((lagX * cos - lagZ * sin) * 100.0), -20.0f, 20.0f);
        flap += (float)Math.sin(walkDistance * 6.0f) * 32.0f * bob;
        if (crouching) {
            flap += 25.0f;
        }
        out[0] = flap;
        out[1] = lean;
        out[2] = lean2;
    }

    static float clamp(float value, float min, float max) {
        if (Float.isNaN(value)) {
            return 0.0f;
        }
        return Math.max(min, Math.min(max, value));
    }
}

