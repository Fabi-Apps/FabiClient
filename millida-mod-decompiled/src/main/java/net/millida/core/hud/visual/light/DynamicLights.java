/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.light;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.light.LightField;
import net.millida.core.hud.visual.light.LightQuality;
import net.millida.core.hud.visual.light.LightSources;
import net.millida.core.hud.visual.light.LightTable;
import net.millida.core.hud.visual.light.LightTint;

public final class DynamicLights {
    public static final int HELD = 0;
    public static final int DROPPED = 1;
    public static final int MOBS = 2;
    private static final String[] KIND_OPTIONS = new String[]{"held", "dropped", "mobs"};
    public static final double RANGE = 48.0;
    public static final String FIRE = "fire";
    public static final String TINT_OFF = "off";
    public static final int MAX_TINTS = 24;
    private static final double[] TINT_X = new double[24];
    private static final double[] TINT_FEET = new double[24];
    private static final double[] TINT_Y = new double[24];
    private static final double[] TINT_Z = new double[24];
    private static final int[] TINT_LEVEL = new int[24];
    private static final int[] TINT_COLOR = new int[24];
    private static int tints;
    private static final LightSources SOURCES;
    private static volatile LightField field;
    private static ModuleState round;
    private static LightQuality quality;

    private DynamicLights() {
    }

    private static ModuleState on() {
        Hud hud = HudHooks.hud();
        return hud != null && hud.active("dynamic_light") ? hud.state("dynamic_light") : null;
    }

    public static boolean lit() {
        return field != null;
    }

    public static int block(int packed, int x, int y, int z) {
        LightField lights = field;
        return lights == null ? packed : lights.blend(packed, x, y, z);
    }

    public static int entity(int level, int x, int y, int z) {
        LightField lights = field;
        return lights == null ? level : lights.level(level, x, y, z);
    }

    public static boolean begin(long tick) {
        round = null;
        ModuleState state = DynamicLights.on();
        if (state == null) {
            tints = 0;
            if (field != null || SOURCES.tracked() > 0) {
                SOURCES.begin(1);
                field = SOURCES.commit(0.0);
            }
            return false;
        }
        quality = LightQuality.of(state.text("quality"));
        if (tick % (long)DynamicLights.quality.intervalTicks != 0L) {
            return false;
        }
        round = state;
        tints = 0;
        SOURCES.begin(DynamicLights.quality.sources);
        return true;
    }

    public static boolean tinting() {
        return round != null && !TINT_OFF.equals(round.text("tint")) && !round.text("tint").isEmpty();
    }

    public static void tint(String source, double x, double feet, double eyes, double z, int luminance) {
        int color = LightTint.of(source);
        if (round == null || tints >= 24 || color == 0 || luminance <= 0) {
            return;
        }
        DynamicLights.TINT_X[DynamicLights.tints] = x;
        DynamicLights.TINT_FEET[DynamicLights.tints] = feet;
        DynamicLights.TINT_Y[DynamicLights.tints] = eyes;
        DynamicLights.TINT_Z[DynamicLights.tints] = z;
        DynamicLights.TINT_LEVEL[DynamicLights.tints] = Math.min(15, luminance);
        DynamicLights.TINT_COLOR[DynamicLights.tints] = color;
        ++tints;
    }

    public static int tints(double[] out, int[] colors) {
        int shown = Math.min(tints, Math.min(colors.length, out.length / 5));
        for (int i = 0; i < shown; ++i) {
            int at = i * 5;
            out[at] = TINT_X[i];
            out[at + 1] = TINT_FEET[i];
            out[at + 2] = TINT_Y[i];
            out[at + 3] = TINT_Z[i];
            out[at + 4] = TINT_LEVEL[i];
            colors[i] = TINT_COLOR[i];
        }
        return shown;
    }

    public static boolean wants(int kind) {
        return round != null && kind >= 0 && kind < KIND_OPTIONS.length && round.bool(KIND_OPTIONS[kind]);
    }

    public static int item(String translationId, boolean underwater) {
        return round == null ? 0 : LightTable.item(translationId, underwater, round.bool("underwater"));
    }

    public static int mob(String translationId, boolean onFire) {
        return LightTable.entity(translationId, onFire);
    }

    public static void offer(long key, int luminance, double x, double y, double z, double distanceSq) {
        if (round == null || luminance <= 0 || distanceSq > 2304.0) {
            return;
        }
        SOURCES.offer(key, x, y, z, LightTable.scaled(luminance, round.integer("level")), distanceSq);
    }

    public static void commit() {
        if (round != null) {
            field = SOURCES.commit(DynamicLights.quality.moveThreshold);
            round = null;
        }
    }

    public static int drain(long[] out) {
        return SOURCES.drain(DynamicLights.quality.sectionsPerTick, out);
    }

    public static void reset() {
        tints = 0;
        SOURCES.reset();
        field = null;
        round = null;
    }

    static {
        SOURCES = new LightSources();
        quality = LightQuality.MEDIUM;
    }
}

