/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.hand.ItemInspect;
import net.millida.core.hud.visual.hand.WallPush;

public final class HandMotion {
    public static final String INSPECT_KEY = "inspectKey";
    public static final String INSPECT_STYLE = "inspectStyle";
    public static final String SLEEVE = "sleeve";
    public static final String WALL = "wall";
    public static final String WALL_DISTANCE = "wallDistance";
    static final float CENTIMETRES = 100.0f;
    private static final ItemInspect INSPECT = new ItemInspect();
    private static final WallPush[] WALLS = new WallPush[]{new WallPush(), new WallPush()};
    private static final float[] INSPECT_POSE = new float[7];
    private static final float[] WALL_POSE = new float[7];

    private HandMotion() {
    }

    public static synchronized void inspect(String style) {
        if (INSPECT.running()) {
            INSPECT.stop();
            return;
        }
        INSPECT.start(style, System.nanoTime());
    }

    public static synchronized float[] inspectPose(boolean right, float swing, int heldKey) {
        if (!INSPECT.running()) {
            return null;
        }
        if (HandMotion.state() == null) {
            INSPECT.stop();
            return null;
        }
        return (float[])(INSPECT.pose(right ? 1 : -1, swing, heldKey, System.nanoTime(), INSPECT_POSE) ? INSPECT_POSE : null);
    }

    public static synchronized float[] wallPose(boolean right, float distance) {
        ModuleState state = HandMotion.state();
        WallPush wall = WALLS[right ? 0 : 1];
        float target = state != null && state.bool(WALL) ? WallPush.target(distance, (float)state.integer(WALL_DISTANCE) / 100.0f) : 0.0f;
        float push = wall.follow(target, System.nanoTime());
        return (float[])(WallPush.pose(push, right ? 1 : -1, WALL_POSE) ? WALL_POSE : null);
    }

    public static boolean wallWanted() {
        ModuleState state = HandMotion.state();
        return state != null && state.bool(WALL);
    }

    public static synchronized float inspectProgress() {
        return INSPECT.progress(System.nanoTime());
    }

    public static boolean sleeveWanted() {
        ModuleState state = HandMotion.state();
        return state != null && state.bool(SLEEVE);
    }

    private static ModuleState state() {
        return HudHooks.active("custom_hand") ? HudHooks.state("custom_hand") : null;
    }
}

