/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class FeatureLook {
    public static final int VANILLA_HURT = -1291911168;
    static final double SHIFT = 0.0018;
    static final float ITEM_LIFT = 0.08f;
    static final long TICKS_PER_DAY = 24000L;
    public static final float ITEM_TILT = 90.0f;
    public static final float ITEM_TILT_RADIANS = (float)Math.toRadians(90.0);
    private static final int[][] DIRECTIONS = new int[][]{{0, 0, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}, {1, 1, 1}, {-1, -1, -1}};

    private FeatureLook() {
    }

    static ModuleState outline() {
        return HudHooks.active("block_outline") ? HudHooks.state("block_outline") : null;
    }

    public static int outlineColor(int vanilla) {
        ModuleState state = FeatureLook.outline();
        return state == null ? vanilla : state.integer("color");
    }

    public static int outlinePasses() {
        ModuleState state = FeatureLook.outline();
        return state == null ? 1 : FeatureLook.passes(state.integer("thickness"));
    }

    static int passes(int thickness) {
        return Math.max(1, Math.min(DIRECTIONS.length, thickness * 2 - 1));
    }

    public static double shiftX(int pass) {
        return (double)DIRECTIONS[pass % DIRECTIONS.length][0] * 0.0018;
    }

    public static double shiftY(int pass) {
        return (double)DIRECTIONS[pass % DIRECTIONS.length][1] * 0.0018;
    }

    public static double shiftZ(int pass) {
        return (double)DIRECTIONS[pass % DIRECTIONS.length][2] * 0.0018;
    }

    public static float outlineWidth(float vanilla) {
        ModuleState state = FeatureLook.outline();
        return state == null ? vanilla : vanilla * (float)state.integer("thickness") / 2.0f;
    }

    public static int hurtColor() {
        return HudHooks.active("hit_color") ? HudHooks.state("hit_color").integer("color") : -1291911168;
    }

    public static boolean itemPhysics() {
        return HudHooks.active("item_physics");
    }

    public static float itemLift(float vanilla) {
        return FeatureLook.itemPhysics() ? 0.08f : vanilla;
    }

    public static float itemSpin(float vanilla) {
        if (!FeatureLook.itemPhysics() || HudHooks.bool("item_physics", "spin")) {
            return vanilla;
        }
        return 0.0f;
    }

    public static long withHour(long total, long timeOfDay) {
        return Math.floorDiv(total, 24000L) * 24000L + Math.floorMod(timeOfDay, 24000L);
    }

    public static int abgr(int argb) {
        return argb & 0xFF00FF00 | argb >> 16 & 0xFF | (argb & 0xFF) << 16;
    }
}

