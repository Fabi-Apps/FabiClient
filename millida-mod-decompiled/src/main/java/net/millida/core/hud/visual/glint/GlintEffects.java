/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.glint;

import java.util.Random;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.Palette;

public final class GlintEffects {
    public static final int SIZE = 128;
    static final long FRAME_MS = 50L;
    static final double TAU = Math.PI * 2;
    public static final String CLASSIC = "classic";
    public static final String SPARKLE = "sparkle";
    public static final String PULSE = "pulse";
    public static final String SHINE = "shine";
    public static final String STARS = "stars";
    public static final String FIRE = "fire";
    public static final String FOIL_ENCHANTED = "enchanted";
    public static final String FOIL_WEAPONS = "weapons";
    public static final String FOIL_ALL = "all";
    static final long PULSE_PERIOD_MS = 1600L;
    static final long SHINE_PERIOD_MS = 2200L;
    static final long FIRE_PERIOD_MS = 1800L;
    static final double SPARK_PERIOD_MS = 900.0;
    static final double STAR_PERIOD_MS = 2600.0;
    static final int SPARKLES = 46;
    static final int STAR_COUNT = 14;
    static final float SHINE_WIDTH = 0.004f;
    private static final int[] PIXELS = new int[16384];
    private static long builtAt;
    private static int builtKey;
    private static boolean built;
    private static final float[] STREAKS;
    private static final float[] FLAMES;
    private static final float[] SHINE_BUFFER;
    private static final int[] BAND;
    private static final float[][] SPARKLE_SPOTS;
    private static final float[][] STAR_SPOTS;

    private GlintEffects() {
    }

    public static boolean active() {
        return HudHooks.active("custom_glint");
    }

    public static int[] pixels(long now) {
        boolean moving;
        ModuleState state;
        ModuleState moduleState = state = HudHooks.active("custom_glint") ? HudHooks.state("custom_glint") : null;
        if (state == null) {
            built = false;
            return null;
        }
        String mode = state.text("colorMode");
        String stored = state.text("pattern");
        String pattern = stored == null || stored.isEmpty() ? CLASSIC : stored;
        int first = state.integer("color");
        int second = state.integer("color2");
        int strength = state.integer("strength");
        int key = (((mode.hashCode() * 31 + first) * 31 + second) * 31 + strength) * 31 + pattern.hashCode();
        boolean bl = moving = "chroma".equals(mode) || GlintEffects.animated(pattern);
        if (built && key == builtKey && (!moving || now - builtAt < 50L)) {
            return null;
        }
        GlintEffects.paint(PIXELS, pattern, mode, first, second, (float)strength / 100.0f, now);
        built = true;
        builtKey = key;
        builtAt = now;
        return PIXELS;
    }

    public static String[] patterns() {
        return new String[]{CLASSIC, "\u041f\u0435\u0440\u0435\u043b\u0438\u0432\u044b", SPARKLE, "\u0418\u0441\u043a\u0440\u044b", PULSE, "\u041f\u0443\u043b\u044c\u0441\u0430\u0446\u0438\u044f", SHINE, "\u0411\u043b\u0438\u043a", STARS, "\u0417\u0432\u0451\u0437\u0434\u044b", FIRE, "\u041e\u0433\u043e\u043d\u044c"};
    }

    public static String[] foilTargets() {
        return new String[]{FOIL_ENCHANTED, "\u0422\u043e\u043b\u044c\u043a\u043e \u0437\u0430\u0447\u0430\u0440\u043e\u0432\u0430\u043d\u043d\u044b\u0435", FOIL_WEAPONS, "\u0418 \u043c\u0435\u0447\u0438 \u0432 \u0440\u0443\u043a\u0430\u0445", FOIL_ALL, "\u0412\u0441\u0435 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b"};
    }

    static boolean animated(String pattern) {
        return SPARKLE.equals(pattern) || PULSE.equals(pattern) || SHINE.equals(pattern) || STARS.equals(pattern) || FIRE.equals(pattern);
    }

    public static boolean foil(boolean vanilla, boolean heldSword) {
        if (vanilla || !HudHooks.active("custom_glint")) {
            return vanilla;
        }
        ModuleState state = HudHooks.state("custom_glint");
        if (state == null) {
            return false;
        }
        String target = state.text("foilOn");
        return FOIL_ALL.equals(target) || heldSword && FOIL_WEAPONS.equals(target);
    }

    public static boolean widened() {
        if (!HudHooks.active("custom_glint")) {
            return false;
        }
        ModuleState state = HudHooks.state("custom_glint");
        return state != null && (FOIL_ALL.equals(state.text("foilOn")) || FOIL_WEAPONS.equals(state.text("foilOn")));
    }

    static void paint(int[] out, String pattern, String mode, int first, int second, float strength, long now) {
        int i;
        if (!GlintEffects.animated(pattern)) {
            GlintEffects.paint(out, mode, first, second, strength, now);
            return;
        }
        if (FIRE.equals(pattern)) {
            GlintEffects.paintFire(out, mode, first, second, strength, now);
            return;
        }
        float[] shine = SHINE_BUFFER;
        if (PULSE.equals(pattern)) {
            float beat = 0.5f + 0.5f * (float)Math.sin(Math.PI * 2 * (double)Math.floorMod(now, 1600L) / 1600.0);
            float level = 0.3f + 0.7f * beat * beat;
            for (i = 0; i < shine.length; ++i) {
                shine[i] = STREAKS[i] * level;
            }
        } else if (SHINE.equals(pattern)) {
            float phase = (float)Math.floorMod(now, 2200L) / 2200.0f;
            for (int py = 0; py < 128; ++py) {
                for (int px = 0; px < 128; ++px) {
                    float d = GlintEffects.fraction((float)(px + py + 1) / 128.0f - phase) - 0.5f;
                    float band = (float)Math.exp(-d * d / 0.004f);
                    shine[py * 128 + px] = Math.min(1.0f, 0.08f + STREAKS[py * 128 + px] * 0.15f + band);
                }
            }
        } else {
            boolean stars = STARS.equals(pattern);
            float base = stars ? 0.12f : 0.2f;
            for (i = 0; i < shine.length; ++i) {
                shine[i] = STREAKS[i] * base;
            }
            GlintEffects.stamp(shine, stars ? STAR_SPOTS : SPARKLE_SPOTS, now, stars);
        }
        for (int step = 0; step < 128; ++step) {
            GlintEffects.BAND[step] = Palette.pick(mode, first, second, (float)step / 128.0f, now);
        }
        for (int py = 0; py < 128; ++py) {
            for (int px = 0; px < 128; ++px) {
                out[py * 128 + px] = GlintEffects.shade(BAND[(px + py + 1) % 128], shine[py * 128 + px] * strength);
            }
        }
    }

    static void paintFire(int[] out, String mode, int first, int second, float strength, long now) {
        int rise = Math.round((float)Math.floorMod(now, 1800L) / 1800.0f * 128.0f);
        long swayPeriod = 3600L;
        int sway = Math.round((float)Math.sin(Math.PI * 2 * (double)Math.floorMod(now, swayPeriod) / (double)swayPeriod) * 6.0f);
        for (int py = 0; py < 128; ++py) {
            for (int px = 0; px < 128; ++px) {
                float rising = FLAMES[Math.floorMod(py + rise, 128) * 128 + Math.floorMod(px + sway, 128)];
                float drifting = FLAMES[py * 128 + Math.floorMod(px - sway, 128)];
                float heat = rising * (0.6f + 0.4f * drifting);
                float shaped = (float)Math.pow(Math.min(1.0f, heat * 1.25f), 1.8f);
                int color = Palette.pick(mode, first, second, 1.0f - shaped, now);
                out[py * 128 + px] = GlintEffects.shade(color, Math.min(1.0f, 0.15f + shaped * 1.3f) * strength);
            }
        }
    }

    static void stamp(float[] shine, float[][] spots, long now, boolean stars) {
        int reach = stars ? 5 : 2;
        double period = stars ? 2600.0 : 900.0;
        for (float[] spot : spots) {
            double wave = Math.sin(Math.PI * 2 * ((double)now / period * (double)spot[3] + (double)spot[2]));
            float twinkle = (float)Math.pow(Math.max(0.0, wave), stars ? 3.0 : 6.0);
            if (twinkle < 0.02f) continue;
            int cx = (int)spot[0];
            int cy = (int)spot[1];
            for (int dy = -reach; dy <= reach; ++dy) {
                for (int dx = -reach; dx <= reach; ++dx) {
                    float light;
                    float f = light = stars ? GlintEffects.starLight(dx, dy, reach) : GlintEffects.sparkLight(dx, dy);
                    if (light <= 0.0f) continue;
                    int at = Math.floorMod(cy + dy, 128) * 128 + Math.floorMod(cx + dx, 128);
                    shine[at] = Math.min(1.0f, shine[at] + light * twinkle);
                }
            }
        }
    }

    static float sparkLight(int dx, int dy) {
        int far = Math.abs(dx) + Math.abs(dy);
        if (far == 0) {
            return 1.0f;
        }
        if (far == 1) {
            return 0.55f;
        }
        return far == 2 && (dx == 0 || dy == 0) ? 0.2f : 0.0f;
    }

    static float starLight(int dx, int dy, int reach) {
        if (dx == 0 && dy == 0) {
            return 1.0f;
        }
        if (dx == 0 || dy == 0) {
            return 1.0f - (float)(Math.abs(dx) + Math.abs(dy)) / (float)(reach + 1);
        }
        return Math.abs(dx) == 1 && Math.abs(dy) == 1 ? 0.35f : 0.0f;
    }

    static float[][] spots(int count, long seed) {
        Random random = new Random(seed);
        float[][] spots = new float[count][4];
        for (int i = 0; i < count; ++i) {
            spots[i][0] = random.nextInt(128);
            spots[i][1] = random.nextInt(128);
            spots[i][2] = random.nextFloat();
            spots[i][3] = 0.6f + random.nextFloat() * 0.8f;
        }
        return spots;
    }

    public static float flame(float u, float v) {
        double a = Math.sin(Math.PI * 2 * ((double)(2.0f * u) + 0.35 * Math.sin(Math.PI * 2 * (double)(v + u))));
        double b = Math.sin(Math.PI * 2 * ((double)(3.0f * v) + 0.5 * Math.sin(Math.PI * 4 * (double)u)) + 0.9);
        double c = Math.sin(Math.PI * 2 * (double)(5.0f * u + 4.0f * v) + 2.1);
        double value = 0.5 + 0.5 * (0.45 * a + 0.4 * b + 0.15 * c);
        return (float)Math.max(0.0, Math.min(1.0, value));
    }

    static int shade(int color, float shine) {
        int r = GlintEffects.light((float)(color >> 16 & 0xFF) * shine);
        int g = GlintEffects.light((float)(color >> 8 & 0xFF) * shine);
        int b = GlintEffects.light((float)(color & 0xFF) * shine);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    static int light(float value) {
        float share = Math.max(0.0f, Math.min(255.0f, value)) / 255.0f;
        return GlintEffects.channel((float)Math.sqrt(share) * 255.0f);
    }

    static void paint(int[] out, String mode, int first, int second, float strength, long now) {
        for (int step = 0; step < 128; ++step) {
            GlintEffects.BAND[step] = Palette.pick(mode, first, second, (float)step / 128.0f, now);
        }
        for (int py = 0; py < 128; ++py) {
            for (int px = 0; px < 128; ++px) {
                float shine = STREAKS[py * 128 + px] * strength;
                int color = BAND[(px + py + 1) % 128];
                int r = GlintEffects.channel((float)(color >> 16 & 0xFF) * shine);
                int g = GlintEffects.channel((float)(color >> 8 & 0xFF) * shine);
                int b = GlintEffects.channel((float)(color & 0xFF) * shine);
                out[py * 128 + px] = 0xFF000000 | r << 16 | g << 8 | b;
            }
        }
    }

    public static float streak(float u, float v) {
        double wide = Math.sin(Math.PI * 2 * (double)(u + v));
        double thin = Math.sin(Math.PI * 2 * (double)(3.0f * u + v) + 1.3);
        double fine = Math.sin(Math.PI * 2 * (double)(5.0f * u - 2.0f * v) + 0.7);
        double band = 0.5 + 0.5 * (0.55 * wide + 0.3 * thin + 0.15 * fine);
        double shaped = Math.pow(Math.max(0.0, band), 2.4);
        return (float)Math.min(1.0, 0.12 + shaped * 1.1);
    }

    static float fraction(float value) {
        return value - (float)Math.floor(value);
    }

    private static int channel(float value) {
        return Math.max(0, Math.min(255, Math.round(value)));
    }

    static {
        STREAKS = new float[16384];
        FLAMES = new float[16384];
        SHINE_BUFFER = new float[16384];
        BAND = new int[128];
        SPARKLE_SPOTS = GlintEffects.spots(46, 20903L);
        STAR_SPOTS = GlintEffects.spots(14, 22434L);
        for (int py = 0; py < 128; ++py) {
            for (int px = 0; px < 128; ++px) {
                float u = ((float)px + 0.5f) / 128.0f;
                float v = ((float)py + 0.5f) / 128.0f;
                GlintEffects.STREAKS[py * 128 + px] = GlintEffects.streak(u, v);
                GlintEffects.FLAMES[py * 128 + px] = GlintEffects.flame(u, v);
            }
        }
    }
}

