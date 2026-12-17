/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import net.millida.core.hud.HudSnapshot;

public final class FoodPreview {
    public static final int MAX_FOOD = 20;
    public final int food;
    public final float saturation;
    public final int foodGain;
    public final float saturationGain;

    private FoodPreview(int food, float saturation, int foodGain, float saturationGain) {
        this.food = food;
        this.saturation = saturation;
        this.foodGain = foodGain;
        this.saturationGain = saturationGain;
    }

    public static float saturationByModifier(int nutrition, float modifier) {
        return (float)nutrition * modifier * 2.0f;
    }

    public static FoodPreview after(int food, float saturation, HudSnapshot.Food held) {
        if (held == null || food == Integer.MIN_VALUE) {
            return null;
        }
        int before = Math.max(0, Math.min(20, food));
        float stored = Math.max(0.0f, saturation);
        int eaten = Math.min(20, before + held.nutrition);
        float filled = Math.max(stored, Math.min((float)eaten, stored + held.saturation));
        return new FoodPreview(eaten, filled, eaten - before, filled - stored);
    }
}

