/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.air;

import java.util.HashMap;
import java.util.Map;

public final class BiomeFog {
    static final float SETTLE_MS = 1600.0f;
    static final long MAX_STEP_MS = 1000L;
    static final Air NEUTRAL = new Air(0xFFFFFF, 1.0f, 0.0f);
    private static final Map<String, Air> TABLE = new HashMap<String, Air>();
    private static final String[] NETHER = new String[]{"nether_wastes", "soul_sand_valley", "crimson_forest", "warped_forest", "basalt_deltas"};
    private static final String[] END = new String[]{"the_end", "end_highlands", "end_midlands", "small_end_islands", "end_barrens"};
    private float red = 1.0f;
    private float green = 1.0f;
    private float blue = 1.0f;
    private float density = 1.0f;
    private float tint;
    private Air target = NEUTRAL;
    private long settledAt = Long.MIN_VALUE;

    private static void put(Air air, String ... biomes) {
        for (String biome : biomes) {
            TABLE.put(biome, air);
        }
    }

    static Air of(String biome) {
        Air air = TABLE.get(BiomeFog.path(biome));
        return air == null ? NEUTRAL : air;
    }

    static String path(String biome) {
        if (biome == null) {
            return "";
        }
        int colon = biome.indexOf(58);
        return colon < 0 ? biome : biome.substring(colon + 1);
    }

    public static boolean overworld(String biome) {
        String path = BiomeFog.path(biome);
        for (String each : NETHER) {
            if (!each.equals(path)) continue;
            return false;
        }
        for (String each : END) {
            if (!each.equals(path)) continue;
            return false;
        }
        return true;
    }

    public void observe(String biome) {
        this.target = BiomeFog.of(biome);
    }

    public void clear() {
        this.target = NEUTRAL;
    }

    public void settle(long now) {
        if (this.settledAt == Long.MIN_VALUE || now < this.settledAt) {
            this.settledAt = now;
            return;
        }
        long step = Math.min(1000L, now - this.settledAt);
        this.settledAt = now;
        float share = 1.0f - (float)Math.exp((float)(-step) / 1600.0f);
        if (this.target.tint > 0.0f) {
            this.red += ((float)(this.target.color >> 16 & 0xFF) / 255.0f - this.red) * share;
            this.green += ((float)(this.target.color >> 8 & 0xFF) / 255.0f - this.green) * share;
            this.blue += ((float)(this.target.color & 0xFF) / 255.0f - this.blue) * share;
        }
        this.density += (this.target.density - this.density) * share;
        this.tint += (this.target.tint - this.tint) * share;
    }

    public void snap() {
        if (this.target.tint > 0.0f) {
            this.red = (float)(this.target.color >> 16 & 0xFF) / 255.0f;
            this.green = (float)(this.target.color >> 8 & 0xFF) / 255.0f;
            this.blue = (float)(this.target.color & 0xFF) / 255.0f;
        }
        this.density = this.target.density;
        this.tint = this.target.tint;
    }

    public int apply(int rgb, float strength) {
        float share = this.tint * BiomeFog.clamp01(strength);
        if (share <= 0.001f) {
            return rgb;
        }
        int r = BiomeFog.mix(rgb >> 16 & 0xFF, this.red, share);
        int g = BiomeFog.mix(rgb >> 8 & 0xFF, this.green, share);
        int b = BiomeFog.mix(rgb & 0xFF, this.blue, share);
        return r << 16 | g << 8 | b;
    }

    public float distance(float strength) {
        float kept = 1.0f - (1.0f - this.density) * BiomeFog.clamp01(strength);
        return Math.max(0.2f, Math.min(1.0f, kept));
    }

    float tint() {
        return this.tint;
    }

    float density() {
        return this.density;
    }

    private static int mix(int channel, float toward, float share) {
        float value = (float)channel + (toward * 255.0f - (float)channel) * share;
        return Math.max(0, Math.min(255, Math.round(value)));
    }

    private static float clamp01(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }

    static {
        BiomeFog.put(new Air(7241564, 0.55f, 0.5f), "swamp", "mangrove_swamp");
        BiomeFog.put(new Air(15125922, 0.75f, 0.45f), "desert");
        BiomeFog.put(new Air(14722170, 0.8f, 0.4f), "badlands", "eroded_badlands", "wooded_badlands");
        BiomeFog.put(new Air(16168662, 0.88f, 0.5f), "cherry_grove");
        BiomeFog.put(new Air(15259560, 0.85f, 0.3f), "savanna", "savanna_plateau", "windswept_savanna");
        BiomeFog.put(new Air(10471322, 0.8f, 0.3f), "jungle", "sparse_jungle", "bamboo_jungle");
        BiomeFog.put(new Air(8821130, 0.72f, 0.4f), "dark_forest");
        BiomeFog.put(new Air(0xC9CDC9, 0.62f, 0.5f), "pale_garden");
        BiomeFog.put(new Air(14543092, 0.8f, 0.35f), "snowy_plains", "ice_spikes", "frozen_peaks", "snowy_slopes", "jagged_peaks", "grove", "snowy_taiga", "frozen_ocean", "deep_frozen_ocean", "frozen_river", "snowy_beach");
        BiomeFog.put(new Air(12113130, 0.95f, 0.2f), "ocean", "deep_ocean", "lukewarm_ocean", "deep_lukewarm_ocean", "warm_ocean", "cold_ocean", "deep_cold_ocean");
        BiomeFog.put(new Air(13218777, 0.85f, 0.3f), "mushroom_fields");
        BiomeFog.put(new Air(11124660, 0.88f, 0.25f), "taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga");
        BiomeFog.put(new Air(1711914, 0.6f, 0.5f), "deep_dark");
        BiomeFog.put(new Air(10275722, 0.9f, 0.25f), "lush_caves");
    }

    static final class Air {
        final int color;
        final float density;
        final float tint;

        Air(int color, float density, float tint) {
            this.color = color;
            this.density = density;
            this.tint = tint;
        }
    }
}

