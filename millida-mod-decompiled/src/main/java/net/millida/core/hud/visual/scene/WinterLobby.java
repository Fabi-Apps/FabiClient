/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.BlockSceneBuilder;
import net.millida.core.hud.visual.scene.CaveScene;
import net.millida.core.hud.visual.scene.Lobby;
import net.millida.core.hud.visual.scene.SceneNoise;
import net.millida.core.hud.visual.scene.SceneShot;

final class WinterLobby
extends Lobby {
    static final int SX = 96;
    static final int SY = 64;
    static final int SZ = 96;
    static final int ICE_Y = 14;
    static final int BED_Y = 11;
    static final float[] LAKE = new float[]{54.0f, 42.0f};
    static final float LAKE_RADIUS = 12.0f;
    static final float[] CAMP = new float[]{26.0f, 60.0f};
    static final float[] SNOWMAN = new float[]{72.0f, 68.0f};
    static final float[] CENTER = new float[]{48.0f, 48.0f};
    private static final float SWAY = 0.3f;
    static final float ORBIT = 20.0f;
    private static final String LEAVES = "minecraft:spruce_leaves[persistent=true]";
    private static final int[] TIERS = new int[]{0, 1, 2, 1, 2, 3, 2, 3, 4, 3, 4};

    WinterLobby() {
        super(WinterLobby.build());
    }

    @Override
    float[] frame(SceneShot shot, float seconds) {
        switch (shot) {
            case WORLDS: {
                return WinterLobby.sway(WinterLobby.eye(CAMP[0] - 11.0f, CAMP[1] + 13.0f, 3.5f, CAMP[0], (float)WinterLobby.ground((int)CAMP[0], (int)CAMP[1]) + 2.0f, CAMP[1], 58.0f), seconds, 0.3f);
            }
            case SERVERS: {
                return WinterLobby.sway(WinterLobby.eye(LAKE[0] - 25.0f, LAKE[1] + 12.0f, 4.5f, LAKE[0] + 3.0f, 17.0f, LAKE[1], 58.0f), seconds, 0.3f);
            }
            case OPTIONS: {
                return WinterLobby.sway(WinterLobby.eye(SNOWMAN[0] - 10.0f, SNOWMAN[1] + 9.0f, 3.0f, SNOWMAN[0], (float)WinterLobby.ground((int)SNOWMAN[0], (int)SNOWMAN[1]) + 3.0f, SNOWMAN[1], 60.0f), seconds, 0.3f);
            }
        }
        return WinterLobby.orbit(CENTER[0], 18.0f, CENTER[1], 20.0f, 9.0f + (float)Math.sin(seconds * 0.12f) * 0.4f, 0.6f + seconds * 0.025f, 2.0f, 64.0f);
    }

    private static float[] eye(float x, float z, float above, float tx, float ty, float tz, float fov) {
        return WinterLobby.shot(x, (float)WinterLobby.ground((int)x, (int)z) + 1.0f + above, z, tx, ty, tz, fov);
    }

    @Override
    float[] intro() {
        return WinterLobby.shot(CENTER[0], 52.0f, CENTER[1] + 42.0f, CENTER[0], 14.0f, CENTER[1], 70.0f);
    }

    @Override
    float[] hub() {
        return new float[]{CENTER[0], 62.0f, CENTER[1]};
    }

    static float lake(int x, int z) {
        float edge = 12.0f * (0.85f + 0.3f * SceneNoise.fbm((float)x * 0.12f, 4.0f, (float)z * 0.12f));
        return CaveScene.distance(x, z, LAKE) - edge;
    }

    static int ground(int x, int z) {
        float rim = Math.min(Math.min(x, 95 - x), Math.min(z, 95 - z));
        float hills = 15.0f + 8.0f * SceneNoise.fbm((float)x * 0.04f, 2.0f, (float)z * 0.04f) + 9.0f * Math.max(0.0f, 1.0f - rim / 20.0f);
        float away = WinterLobby.lake(x, z);
        if (away < 0.0f) {
            return 11;
        }
        float blend = Math.min(1.0f, away / 7.0f);
        return Math.min(54, (int)(14.0f + (hills - 14.0f) * blend));
    }

    static BlockScene build() {
        BlockSceneBuilder b = new BlockSceneBuilder(96, 64, 96);
        b.light("minecraft:lantern", 16758123);
        b.light("minecraft:campfire", 16754784);
        b.sway("minecraft:spruce_leaves", 0.08f);
        WinterLobby.terrain(b);
        WinterLobby.camp(b);
        WinterLobby.snowman(b);
        WinterLobby.trees(b);
        WinterLobby.cover(b);
        BlockScene.Look look = new BlockScene.Look();
        look.openSky = true;
        look.ambient = new float[]{0.16f, 0.18f, 0.24f};
        look.skyLight = new float[]{0.6f, 0.66f, 0.8f};
        look.skyGradient = true;
        look.skyTop = 6194880;
        look.skyHorizon = 14543088;
        look.fogColor = 13228262;
        look.sun = new float[]{-0.6f, 0.35f, 0.4f};
        look.sunStrength = 0.55f;
        look.clouds = 0.6f;
        look.fogStart = 40.0f;
        look.fogEnd = 130.0f;
        look.far = 260.0f;
        look.flicker = 0.04f;
        look.bloomThreshold = 0.8f;
        look.bloomStrength = 0.35f;
        look.vignette = 0.3f;
        return b.build(look);
    }

    private static void terrain(BlockSceneBuilder b) {
        for (int x = 0; x < 96; ++x) {
            for (int z = 0; z < 96; ++z) {
                int y;
                int top = WinterLobby.ground(x, z);
                boolean bed = WinterLobby.lake(x, z) < 0.0f;
                for (y = 0; y <= top; ++y) {
                    b.set(x, y, z, y < top - 3 ? "minecraft:stone" : (y < top ? "minecraft:dirt" : (bed ? "minecraft:gravel" : "minecraft:snow_block")));
                }
                if (!bed) continue;
                for (y = top + 1; y < 14; ++y) {
                    b.set(x, y, z, "minecraft:water");
                }
                b.set(x, 14, z, SceneNoise.unit(x, 5, z) < 0.12f ? "minecraft:packed_ice" : "minecraft:ice");
            }
        }
    }

    private static void flatten(BlockSceneBuilder b, float[] at, int radius, int level) {
        int cx = (int)at[0];
        int cz = (int)at[1];
        for (int x = cx - radius; x <= cx + radius; ++x) {
            for (int z = cz - radius; z <= cz + radius; ++z) {
                int y;
                if (CaveScene.distance(x, z, at) > (float)radius + 0.5f) continue;
                for (y = level + 1; y < 64; ++y) {
                    b.set(x, y, z, "minecraft:air");
                }
                for (y = level - 3; y <= level; ++y) {
                    b.set(x, y, z, y == level ? "minecraft:snow_block" : "minecraft:dirt");
                }
            }
        }
    }

    private static void camp(BlockSceneBuilder b) {
        int cx = (int)CAMP[0];
        int cz = (int)CAMP[1];
        int level = b.top(cx, cz);
        WinterLobby.flatten(b, CAMP, 6, level);
        b.set(cx, level, cz, "minecraft:dirt");
        b.set(cx, level + 1, cz, "minecraft:campfire[lit=true]");
        b.set(cx - 2, level + 1, cz, "minecraft:spruce_log[axis=z]");
        b.set(cx + 2, level + 1, cz + 1, "minecraft:spruce_log[axis=z]");
        b.set(cx - 1, level + 1, cz + 3, "minecraft:spruce_log[axis=x]");
        b.set(cx + 3, level + 1, cz - 3, "minecraft:barrel[facing=up]");
        b.set(cx - 4, level + 1, cz - 2, "minecraft:spruce_fence");
        b.set(cx - 4, level + 2, cz - 2, "minecraft:spruce_fence");
        b.set(cx - 4, level + 3, cz - 2, "minecraft:lantern[hanging=false]");
    }

    private static void snowman(BlockSceneBuilder b) {
        int cx = (int)SNOWMAN[0];
        int cz = (int)SNOWMAN[1];
        int level = b.top(cx, cz);
        WinterLobby.flatten(b, SNOWMAN, 4, level);
        b.set(cx, level + 1, cz, "minecraft:snow_block");
        b.set(cx, level + 2, cz, "minecraft:snow_block");
        b.set(cx, level + 3, cz, "minecraft:carved_pumpkin[facing=north]");
        b.set(cx + 2, level + 1, cz + 1, "minecraft:spruce_fence");
        b.set(cx + 2, level + 2, cz + 1, "minecraft:spruce_fence");
        b.set(cx + 2, level + 3, cz + 1, "minecraft:lantern[hanging=false]");
        b.set(cx - 2, level + 1, cz - 1, "minecraft:cobblestone");
        b.set(cx - 2, level + 2, cz - 1, "minecraft:snow[layers=2]");
    }

    private static void trees(BlockSceneBuilder b) {
        for (int x = 6; x < 90; ++x) {
            for (int z = 6; z < 90; ++z) {
                int top;
                if (SceneNoise.unit(x * 11, 71, z * 7) > 0.012f || WinterLobby.lake(x, z) < 6.0f || WinterLobby.reserved(x, z) || !b.is(x, top = b.top(x, z), z, "minecraft:snow_block")) continue;
                WinterLobby.spruce(b, x, top + 1, z, 6 + (int)(SceneNoise.unit(x, 72, z) * 5.0f));
            }
        }
    }

    private static boolean reserved(int x, int z) {
        return CaveScene.distance(x, z, CAMP) < 9.0f || CaveScene.distance(x, z, SNOWMAN) < 7.0f || CaveScene.distance(x, z, CENTER) < 6.0f || Math.abs(CaveScene.distance(x, z, CENTER) - 20.0f) < 4.0f || WinterLobby.near(x, z, CAMP[0] - 11.0f, CAMP[1] + 13.0f) || WinterLobby.near(x, z, LAKE[0] - 25.0f, LAKE[1] + 12.0f) || WinterLobby.near(x, z, SNOWMAN[0] - 10.0f, SNOWMAN[1] + 9.0f);
    }

    private static boolean near(int x, int z, float px, float pz) {
        return CaveScene.distance(x, z, new float[]{px, pz}) < 8.0f;
    }

    private static void spruce(BlockSceneBuilder b, int x, int y, int z, int height) {
        for (int i = 0; i <= height; ++i) {
            b.set(x, y + i, z, "minecraft:spruce_log[axis=y]");
        }
        for (int k = 0; k < TIERS.length && k < height; ++k) {
            int radius = TIERS[k];
            int level = y + height + 1 - k;
            for (int dx = -radius; dx <= radius; ++dx) {
                for (int dz = -radius; dz <= radius; ++dz) {
                    if (dx * dx + dz * dz > radius * radius + 1 || radius == 0 && k > 0 || !b.place(x + dx, level, z + dz, LEAVES) || !(SceneNoise.unit(x + dx, level, z + dz) < 0.55f) || !b.air(x + dx, level + 1, z + dz)) continue;
                    b.set(x + dx, level + 1, z + dz, "minecraft:snow[layers=1]");
                }
            }
        }
    }

    private static void cover(BlockSceneBuilder b) {
        for (int x = 1; x < 95; ++x) {
            for (int z = 1; z < 95; ++z) {
                int top = b.top(x, z);
                if (!b.is(x, top, z, "minecraft:snow_block") || !b.air(x, top + 1, z)) continue;
                float roll = SceneNoise.unit(x, 81, z);
                float drift = SceneNoise.fbm((float)x * 0.12f + 9.0f, 2.0f, (float)z * 0.12f);
                if (!(drift > 0.55f) || !(roll < 0.6f)) continue;
                b.set(x, top + 1, z, "minecraft:snow[layers=" + (1 + (int)((drift - 0.55f) * 6.0f)) + "]");
            }
        }
    }
}

