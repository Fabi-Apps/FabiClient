/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.world;

import java.util.Random;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.fx.FxDebris;
import net.millida.core.hud.visual.fx.FxScene;

public final class BlockActions {
    public static final int NONE = 0;
    public static final int WAX_COLOR = -15539;
    public static final int SCRAPE_COLOR = -7347201;
    static final double REACH = 24.0;
    static final int MAX_PER_TICK = 6;
    static final int BREAK_PIECES = 10;
    static final int BREAK_PIECES_LOW = 5;
    static final int STRIP_PIECES = 6;
    static final float VOXEL_MIN = 0.045f;
    static final float VOXEL_MAX = 0.075f;
    static final float PIXEL_MIN = 0.0625f;
    static final float PIXEL_MAX = 0.1875f;
    static final int BREAK_LIFE_MS = 1500;
    private static final Random RANDOM = new Random();
    private static final FxDebris.Spec PIECE = new FxDebris.Spec();
    private static long tickAt = Long.MIN_VALUE;
    private static int thisTick;

    private BlockActions() {
    }

    public static boolean breaksWanted() {
        return BlockActions.state("voxel_particles") != null;
    }

    public static boolean replaceBreaks() {
        ModuleState state = BlockActions.state("voxel_particles");
        return state != null && state.bool("replace");
    }

    public static boolean changesWanted() {
        ModuleState state = BlockActions.state("effect_particles");
        return state != null && (state.bool("place") || state.bool("wax") || state.bool("strip"));
    }

    public static boolean near(double x, double y, double z, double playerX, double playerY, double playerZ) {
        double dx = x - playerX;
        double dy = y - playerY;
        double dz = z - playerZ;
        return dx * dx + dy * dy + dz * dz <= 576.0;
    }

    public static int kind(String oldId, boolean oldOpen, String newId, boolean newOpen) {
        String after;
        String before = oldId == null ? "" : oldId;
        String string = after = newId == null ? "" : newId;
        if (oldOpen && !newOpen) {
            return 1;
        }
        if (oldOpen || newOpen || before.equals(after)) {
            return 0;
        }
        if (!before.contains("waxed") && after.contains("waxed")) {
            return 2;
        }
        if (before.contains("waxed") && !after.contains("waxed") || BlockActions.oxidation(before) > BlockActions.oxidation(after)) {
            return 3;
        }
        if (!before.contains("stripped") && after.contains("stripped")) {
            return 4;
        }
        return 0;
    }

    static int oxidation(String id) {
        if (id.contains("oxidized")) {
            return 3;
        }
        if (id.contains("weathered")) {
            return 2;
        }
        return id.contains("exposed") ? 1 : 0;
    }

    public static void changed(int what, double blockX, double blockY, double blockZ, int tint, float u0, float v0, float u1, float v1, int light) {
        ModuleState state = BlockActions.state("effect_particles");
        if (state == null || what == 0 || !BlockActions.budget()) {
            return;
        }
        FxScene scene = FxScene.client();
        long now = scene.now();
        double cx = blockX + 0.5;
        double cy = blockY + 0.5;
        double cz = blockZ + 0.5;
        if (what == 1 && state.bool("place")) {
            scene.ambient().actions.spawn(what, cx, cy, cz, 0xFF000000 | BlockActions.brighten(tint), now);
        } else if (what == 2 && state.bool("wax")) {
            scene.ambient().actions.spawn(what, cx, cy, cz, -15539, now);
        } else if (what == 3 && state.bool("wax")) {
            scene.ambient().actions.spawn(what, cx, cy, cz, -7347201, now);
        } else if (what == 4 && state.bool("strip")) {
            BlockActions.pieces(scene, cx, cy, cz, blockY, u0, v0, u1, v1, tint, light, 6, 0.55f, true);
        }
    }

    public static void broken(double blockX, double blockY, double blockZ, float u0, float v0, float u1, float v1, int tint, int light) {
        ModuleState state = BlockActions.state("voxel_particles");
        if (state == null || !BlockActions.budget()) {
            return;
        }
        int count = FxScene.lowQuality() ? 5 : 10;
        count = Math.max(2, count * state.integer("amount") / 5);
        BlockActions.pieces(FxScene.client(), blockX + 0.5, blockY + 0.5, blockZ + 0.5, blockY, u0, v0, u1, v1, tint, light, count, 0.45f, false);
    }

    private static void pieces(FxScene scene, double cx, double cy, double cz, double floor, float u0, float v0, float u1, float v1, int tint, int light, int count, float spread, boolean outside) {
        FxDebris debris = scene.debris();
        long now = scene.now();
        for (int n = 0; n < count; ++n) {
            float ox = (RANDOM.nextFloat() - 0.5f) * 2.0f * spread;
            float oy = (RANDOM.nextFloat() - 0.5f) * 2.0f * spread;
            float oz = (RANDOM.nextFloat() - 0.5f) * 2.0f * spread;
            if (outside) {
                float side;
                float f = side = RANDOM.nextBoolean() ? 1.0f : -1.0f;
                if (RANDOM.nextBoolean()) {
                    ox = side * 0.55f;
                } else {
                    oz = side * 0.55f;
                }
            }
            BlockActions.PIECE.x = cx + (double)ox;
            BlockActions.PIECE.y = cy + (double)oy;
            BlockActions.PIECE.z = cz + (double)oz;
            BlockActions.PIECE.vx = ox * 3.2f + (RANDOM.nextFloat() - 0.5f) * 0.8f;
            BlockActions.PIECE.vy = 1.6f + RANDOM.nextFloat() * 2.4f;
            BlockActions.PIECE.vz = oz * 3.2f + (RANDOM.nextFloat() - 0.5f) * 0.8f;
            BlockActions.PIECE.gravity = -16.0f;
            BlockActions.PIECE.floor = floor - 0.02;
            BlockActions.PIECE.half = 0.045f + RANDOM.nextFloat() * 0.030000001f;
            BlockActions.PIECE.spinX = (RANDOM.nextFloat() - 0.5f) * 10.0f;
            BlockActions.PIECE.spinY = (RANDOM.nextFloat() - 0.5f) * 10.0f;
            BlockActions.PIECE.turnX = RANDOM.nextFloat() * 6.2832f;
            BlockActions.PIECE.turnY = RANDOM.nextFloat() * 6.2832f;
            float fragment = 0.0625f + RANDOM.nextFloat() * 0.125f;
            float offsetU = RANDOM.nextFloat() * (1.0f - fragment);
            float offsetV = RANDOM.nextFloat() * (1.0f - fragment);
            BlockActions.PIECE.u0 = u0 + (u1 - u0) * offsetU;
            BlockActions.PIECE.u1 = u0 + (u1 - u0) * (offsetU + fragment);
            BlockActions.PIECE.v0 = v0 + (v1 - v0) * offsetV;
            BlockActions.PIECE.v1 = v0 + (v1 - v0) * (offsetV + fragment);
            BlockActions.PIECE.tint = 0xFF000000 | tint;
            BlockActions.PIECE.light = light;
            BlockActions.PIECE.born = now;
            BlockActions.PIECE.lifeMs = 1500 - RANDOM.nextInt(400);
            if (debris.spawn(PIECE)) continue;
            return;
        }
    }

    private static boolean budget() {
        long tick = System.currentTimeMillis() / 50L;
        if (tick != tickAt) {
            tickAt = tick;
            thisTick = 0;
        }
        return thisTick++ < 6;
    }

    static int brighten(int rgb) {
        int r = Math.min(255, (rgb >> 16 & 0xFF) + 60);
        int g = Math.min(255, (rgb >> 8 & 0xFF) + 60);
        int b = Math.min(255, (rgb & 0xFF) + 60);
        return r << 16 | g << 8 | b;
    }

    private static ModuleState state(String id) {
        return HudHooks.active(id) ? HudHooks.state(id) : null;
    }
}

