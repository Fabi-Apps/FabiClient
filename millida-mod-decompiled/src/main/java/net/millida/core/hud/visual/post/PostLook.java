/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.post;

public final class PostLook {
    public static final String NONE = "none";
    public static final String WARM = "warm";
    public static final String COLD = "cold";
    public static final String NOIR = "noir";
    public static final String DREAM = "dreamcore";
    public static final String FILM = "film";
    public static final String AUTO = "auto";
    public static final int SATURATION = 0;
    public static final int TEMPERATURE = 1;
    public static final int TINT = 2;
    public static final int CONTRAST = 3;
    public static final int LIFT_RED = 4;
    public static final int LIFT_GREEN = 5;
    public static final int LIFT_BLUE = 6;
    public static final int VIGNETTE = 7;
    public static final int GRAIN = 8;
    public static final int EXPOSURE = 9;
    public static final int SIZE = 10;
    static final float TEMPERATURE_RED = 0.14f;
    static final float TEMPERATURE_BLUE = 0.16f;
    static final float TINT_GREEN = 0.08f;
    static final float LUMA_RED = 0.2126f;
    static final float LUMA_GREEN = 0.7152f;
    static final float LUMA_BLUE = 0.0722f;
    private static final float[] NEUTRAL = new float[]{1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f};
    private static final float[] WARM_LOOK = new float[]{1.22f, 1.6f, 0.12f, 1.1f, 0.04f, 0.015f, 0.0f, 0.22f, 0.0f, 1.05f};
    private static final float[] COLD_LOOK = new float[]{1.02f, -1.5f, -0.08f, 1.12f, 0.0f, 0.02f, 0.06f, 0.22f, 0.0f, 1.0f};
    private static final float[] NOIR_LOOK = new float[]{0.0f, 0.0f, 0.0f, 1.55f, 0.03f, 0.03f, 0.03f, 0.55f, 0.3f, 1.02f};
    private static final float[] DREAM_LOOK = new float[]{1.4f, -0.4f, -0.7f, 0.78f, 0.15f, 0.06f, 0.2f, 0.15f, 0.06f, 1.1f};
    private static final float[] FILM_LOOK = new float[]{0.78f, 0.55f, 0.12f, 1.18f, 0.07f, 0.055f, 0.08f, 0.4f, 0.38f, 1.0f};
    static final float[] DAY = new float[]{1.05f, 0.1f, 0.0f, 1.02f, 0.0f, 0.0f, 0.0f, 0.05f, 0.0f, 1.02f};
    static final float[] SUNSET = new float[]{1.15f, 0.75f, 0.1f, 1.05f, 0.03f, 0.01f, 0.0f, 0.15f, 0.0f, 1.03f};
    static final float[] NIGHT = new float[]{0.85f, -0.7f, 0.0f, 1.06f, 0.0f, 0.01f, 0.04f, 0.25f, 0.0f, 0.98f};
    static final float[] HOT = new float[]{1.08f, 0.55f, 0.02f, 1.04f, 0.03f, 0.015f, 0.0f, 0.12f, 0.03f, 1.03f};
    static final float[] FROZEN = new float[]{0.9f, -0.55f, -0.03f, 1.03f, 0.0f, 0.015f, 0.04f, 0.1f, 0.0f, 1.02f};
    static final float[] MARSH = new float[]{0.82f, 0.05f, 0.25f, 0.98f, 0.01f, 0.03f, 0.0f, 0.2f, 0.04f, 0.97f};
    static final float[] LUSH = new float[]{1.2f, 0.05f, 0.08f, 1.03f, 0.0f, 0.0f, 0.0f, 0.08f, 0.0f, 1.01f};
    static final float[] MAGIC = new float[]{1.15f, -0.2f, -0.3f, 0.92f, 0.06f, 0.02f, 0.08f, 0.12f, 0.02f, 1.03f};
    static final float[] NETHER = new float[]{1.1f, 0.85f, 0.0f, 1.08f, 0.04f, 0.0f, 0.0f, 0.3f, 0.05f, 1.0f};
    static final float[] END = new float[]{0.95f, -0.3f, -0.35f, 1.06f, 0.04f, 0.0f, 0.06f, 0.3f, 0.05f, 1.0f};
    private static final String[] HOT_BIOMES = new String[]{"desert", "badlands", "eroded_badlands", "wooded_badlands", "savanna", "savanna_plateau", "windswept_savanna"};
    private static final String[] FROZEN_BIOMES = new String[]{"snowy_plains", "ice_spikes", "frozen_peaks", "snowy_slopes", "jagged_peaks", "grove", "snowy_taiga", "frozen_ocean", "deep_frozen_ocean", "frozen_river", "snowy_beach"};
    private static final String[] MARSH_BIOMES = new String[]{"swamp", "mangrove_swamp", "pale_garden", "dark_forest"};
    private static final String[] LUSH_BIOMES = new String[]{"jungle", "sparse_jungle", "bamboo_jungle", "lush_caves", "flower_forest", "meadow"};
    private static final String[] MAGIC_BIOMES = new String[]{"cherry_grove", "mushroom_fields"};
    private static final String[] NETHER_BIOMES = new String[]{"nether_wastes", "soul_sand_valley", "crimson_forest", "warped_forest", "basalt_deltas"};
    private static final String[] END_BIOMES = new String[]{"the_end", "end_highlands", "end_midlands", "small_end_islands", "end_barrens"};

    private PostLook() {
    }

    public static String[] choices() {
        return new String[]{NONE, "\u0411\u0435\u0437 \u043e\u0431\u0440\u0430\u0437\u0430", WARM, "\u0422\u0451\u043f\u043b\u044b\u0439", COLD, "\u0425\u043e\u043b\u043e\u0434\u043d\u044b\u0439", NOIR, "\u041d\u0443\u0430\u0440", DREAM, "Dreamcore", FILM, "\u041f\u043b\u0451\u043d\u043a\u0430", AUTO, "\u041f\u043e \u043c\u0438\u0440\u0443 \u0438 \u0432\u0440\u0435\u043c\u0435\u043d\u0438"};
    }

    public static String[] plusChoices() {
        return new String[]{NOIR, DREAM, FILM, AUTO};
    }

    public static void neutral(float[] out) {
        System.arraycopy(NEUTRAL, 0, out, 0, 10);
    }

    public static void fixed(String id, float[] out) {
        System.arraycopy(PostLook.table(id), 0, out, 0, 10);
    }

    static float[] table(String id) {
        if (WARM.equals(id)) {
            return WARM_LOOK;
        }
        if (COLD.equals(id)) {
            return COLD_LOOK;
        }
        if (NOIR.equals(id)) {
            return NOIR_LOOK;
        }
        if (DREAM.equals(id)) {
            return DREAM_LOOK;
        }
        if (FILM.equals(id)) {
            return FILM_LOOK;
        }
        return NEUTRAL;
    }

    public static void world(String biome, float daylight, float twilight, float[] out) {
        float[] place;
        String path = PostLook.path(biome);
        if (PostLook.contains(NETHER_BIOMES, path)) {
            PostLook.fixedArray(NETHER, out);
            return;
        }
        if (PostLook.contains(END_BIOMES, path)) {
            PostLook.fixedArray(END, out);
            return;
        }
        float day = PostLook.clamp01(daylight);
        PostLook.mix(NIGHT, DAY, day, out);
        float dusk = PostLook.clamp01(twilight) * day;
        if (dusk > 0.0f) {
            PostLook.mixInto(out, SUNSET, dusk);
        }
        if ((place = PostLook.place(path)) != null) {
            PostLook.mixInto(out, place, 0.5f);
        }
    }

    static float[] place(String path) {
        if (PostLook.contains(HOT_BIOMES, path)) {
            return HOT;
        }
        if (PostLook.contains(FROZEN_BIOMES, path)) {
            return FROZEN;
        }
        if (PostLook.contains(MARSH_BIOMES, path)) {
            return MARSH;
        }
        if (PostLook.contains(LUSH_BIOMES, path)) {
            return LUSH;
        }
        if (PostLook.contains(MAGIC_BIOMES, path)) {
            return MAGIC;
        }
        return null;
    }

    public static boolean hot(String biome) {
        String path = PostLook.path(biome);
        return PostLook.contains(HOT_BIOMES, path) || PostLook.contains(NETHER_BIOMES, path);
    }

    public static boolean frozen(String biome) {
        return PostLook.contains(FROZEN_BIOMES, PostLook.path(biome));
    }

    public static void mix(float[] from, float[] to, float share, float[] out) {
        float t = PostLook.clamp01(share);
        for (int i = 0; i < 10; ++i) {
            out[i] = from[i] + (to[i] - from[i]) * t;
        }
    }

    public static void mixInto(float[] target, float[] toward, float share) {
        PostLook.mix(target, toward, share, target);
    }

    public static void matrix(float[] look, float[] out, int at) {
        float[] a = new float[]{1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f};
        float[] b = new float[]{0.0f, 0.0f, 0.0f};
        float s = look[0];
        float[] saturation = new float[]{0.2126f * (1.0f - s) + s, 0.7152f * (1.0f - s), 0.0722f * (1.0f - s), 0.2126f * (1.0f - s), 0.7152f * (1.0f - s) + s, 0.0722f * (1.0f - s), 0.2126f * (1.0f - s), 0.7152f * (1.0f - s), 0.0722f * (1.0f - s) + s};
        PostLook.apply(saturation, 0.0f, 0.0f, 0.0f, a, b);
        float t = look[1];
        float exposure = look[9];
        float red = (1.0f + 0.14f * t) * exposure;
        float green = (1.0f + 0.08f * look[2]) * exposure;
        float blue = (1.0f - 0.16f * t) * exposure;
        PostLook.apply(new float[]{red, 0.0f, 0.0f, 0.0f, green, 0.0f, 0.0f, 0.0f, blue}, 0.0f, 0.0f, 0.0f, a, b);
        float c = look[3];
        float centre = 0.5f * (1.0f - c);
        PostLook.apply(new float[]{c, 0.0f, 0.0f, 0.0f, c, 0.0f, 0.0f, 0.0f, c}, centre, centre, centre, a, b);
        float lr = look[4];
        float lg = look[5];
        float lb = look[6];
        PostLook.apply(new float[]{1.0f - lr, 0.0f, 0.0f, 0.0f, 1.0f - lg, 0.0f, 0.0f, 0.0f, 1.0f - lb}, lr, lg, lb, a, b);
        System.arraycopy(a, 0, out, at, 9);
        System.arraycopy(b, 0, out, at + 9, 3);
    }

    private static void apply(float[] p, float q0, float q1, float q2, float[] a, float[] b) {
        float[] next = new float[9];
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 3; ++column) {
                next[row * 3 + column] = p[row * 3] * a[column] + p[row * 3 + 1] * a[3 + column] + p[row * 3 + 2] * a[6 + column];
            }
        }
        float b0 = p[0] * b[0] + p[1] * b[1] + p[2] * b[2] + q0;
        float b1 = p[3] * b[0] + p[4] * b[1] + p[5] * b[2] + q1;
        float b2 = p[6] * b[0] + p[7] * b[1] + p[8] * b[2] + q2;
        System.arraycopy(next, 0, a, 0, 9);
        b[0] = b0;
        b[1] = b1;
        b[2] = b2;
    }

    static String path(String biome) {
        if (biome == null) {
            return "";
        }
        int colon = biome.indexOf(58);
        return colon < 0 ? biome : biome.substring(colon + 1);
    }

    private static void fixedArray(float[] look, float[] out) {
        System.arraycopy(look, 0, out, 0, 10);
    }

    private static boolean contains(String[] list, String value) {
        for (String each : list) {
            if (!each.equals(value)) continue;
            return true;
        }
        return false;
    }

    static float clamp01(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }
}

