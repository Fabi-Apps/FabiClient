/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.world;

import net.millida.core.hud.visual.Palette;

public final class SeasonAir {
    static final float FADE_MS = 2500.0f;
    static final long MAX_STEP_MS = 250L;
    static final float DAY_BRIGHT = 0.8f;
    static final float NIGHT_FLOOR = 0.12f;
    static final float WHITEOUT_END = 36.0f;
    static final float WHITEOUT_START = 2.0f;
    static final float HIDES_SKY = 0.5f;
    private static final SeasonAir CLIENT = new SeasonAir();
    private volatile int shown = 0;
    private volatile float weight;
    private long lastTick;

    public static SeasonAir client() {
        return CLIENT;
    }

    public synchronized void tick(int wanted, long now) {
        long step = this.lastTick == 0L ? 0L : Math.max(0L, Math.min(250L, now - this.lastTick));
        this.lastTick = now;
        float change = (float)step / 2500.0f;
        if (wanted == this.shown && wanted != 0) {
            this.weight = Math.min(1.0f, this.weight + change);
            return;
        }
        this.weight = Math.max(0.0f, this.weight - change);
        if (this.weight <= 0.0f) {
            this.shown = wanted;
        }
    }

    public int sky(int rgb) {
        int season = this.shown;
        float share = this.weight * SeasonAir.skyStrength(season);
        if (share <= 0.0f) {
            return rgb;
        }
        return Palette.lerp(rgb | 0xFF000000, SeasonAir.lit(season, SeasonAir.skyColor(season), rgb), share) & 0xFFFFFF;
    }

    public int fog(int rgb) {
        int season = this.shown;
        float share = this.weight * SeasonAir.fogStrength(season);
        if (share <= 0.0f) {
            return rgb;
        }
        return Palette.lerp(rgb | 0xFF000000, SeasonAir.lit(season, SeasonAir.fogColor(season), rgb), share) & 0xFFFFFF;
    }

    public float veil() {
        return this.shown == 1 ? this.weight : 0.0f;
    }

    public boolean hidesSky() {
        return this.veil() > 0.5f;
    }

    public float fogEnd(float end) {
        return this.closer(end, 36.0f);
    }

    public float fogStart(float start) {
        return this.closer(start, 2.0f);
    }

    public int sunrise(int argb) {
        float clear = 1.0f - this.veil();
        if (clear >= 1.0f) {
            return argb;
        }
        int alpha = Math.round((float)(argb >>> 24 & 0xFF) * clear);
        return alpha << 24 | argb & 0xFFFFFF;
    }

    public int clouds(int argb) {
        return this.sunrise(argb);
    }

    float closer(float vanilla, float whiteout) {
        float share = this.veil();
        if (share <= 0.0f || vanilla <= whiteout) {
            return vanilla;
        }
        return vanilla + (whiteout - vanilla) * share;
    }

    public float distance() {
        return 1.0f - this.weight * (1.0f - SeasonAir.distance(this.shown));
    }

    public float start() {
        return 1.0f - this.weight * (1.0f - SeasonAir.start(this.shown));
    }

    static int lit(int season, int color, int vanilla) {
        if (season == 2) {
            return color;
        }
        int top = season == 1 ? SeasonAir.luma(vanilla) : Math.max(vanilla >> 16 & 0xFF, Math.max(vanilla >> 8 & 0xFF, vanilla & 0xFF));
        float bright = Math.max(0.12f, Math.min(1.0f, (float)top / 255.0f / 0.8f));
        return Palette.lerp(-16777216, color, bright);
    }

    static int luma(int rgb) {
        return Math.round((float)(rgb >> 16 & 0xFF) * 0.3f + (float)(rgb >> 8 & 0xFF) * 0.59f + (float)(rgb & 0xFF) * 0.11f);
    }

    static int skyColor(int season) {
        return season == 1 ? -3550758 : (season == 2 ? -13954496 : -998790);
    }

    static float skyStrength(int season) {
        return season == 1 ? 1.0f : (season == 2 ? 0.85f : (season == 3 ? 0.2f : 0.0f));
    }

    static int fogColor(int season) {
        return season == 1 ? -3550758 : (season == 2 ? -3652066 : -1661350);
    }

    static float fogStrength(int season) {
        return season == 1 ? 1.0f : (season == 2 ? 0.75f : (season == 3 ? 0.45f : 0.0f));
    }

    static float distance(int season) {
        return season == 1 ? 0.2f : (season == 2 ? 0.55f : (season == 3 ? 0.8f : 1.0f));
    }

    static float start(int season) {
        return season == 1 ? 0.1f : (season == 2 ? 0.25f : (season == 3 ? 0.6f : 1.0f));
    }
}

