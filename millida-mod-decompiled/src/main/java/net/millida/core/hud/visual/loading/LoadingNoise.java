/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.visual.loading.LoadingEase;

final class LoadingNoise {
    private LoadingNoise() {
    }

    static float unit(int seed, int index, int salt) {
        int h = seed * -1640531535 ^ index * -2048144777 ^ salt * -1028477379;
        h ^= h >>> 16;
        h *= 2146121005;
        h ^= h >>> 15;
        h *= -2073254261;
        h ^= h >>> 16;
        return (float)(h >>> 8) / 1.6777216E7f;
    }

    static int shade(int rgb, float factor) {
        int r = Math.min(255, Math.max(0, Math.round((float)(rgb >> 16 & 0xFF) * factor)));
        int g = Math.min(255, Math.max(0, Math.round((float)(rgb >> 8 & 0xFF) * factor)));
        int b = Math.min(255, Math.max(0, Math.round((float)(rgb & 0xFF) * factor)));
        return r << 16 | g << 8 | b;
    }

    static int mix(int from, int to, float t) {
        float k = LoadingEase.clamp(t);
        int r = Math.round((float)(from >> 16 & 0xFF) + (float)((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * k);
        int g = Math.round((float)(from >> 8 & 0xFF) + (float)((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * k);
        int b = Math.round((float)(from & 0xFF) + (float)((to & 0xFF) - (from & 0xFF)) * k);
        return r << 16 | g << 8 | b;
    }

    static int argb(int rgb, float alpha) {
        int a = Math.round(255.0f * LoadingEase.clamp(alpha));
        return a << 24 | rgb & 0xFFFFFF;
    }
}

