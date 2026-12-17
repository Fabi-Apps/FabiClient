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
import net.millida.core.hud.visual.scene.SeasonKit;

final class SpringLobby
extends Lobby {
    static final int SX = 96;
    static final int SY = 64;
    static final int SZ = 96;
    static final int WATER_Y = 14;
    static final int BASE = 16;
    static final float[] POND = new float[]{68.0f, 68.0f};
    static final float POND_RADIUS = 9.0f;
    static final float[] CENTER = new float[]{48.0f, 50.0f};
    static final float ORBIT = 20.0f;
    private static final float SWAY = 0.3f;
    private static final float[][] HEROES = new float[][]{{20.0f, 66.0f}, {40.0f, 82.0f}, {72.0f, 32.0f}, {16.0f, 32.0f}, {84.0f, 52.0f}, {56.0f, 12.0f}};
    private static final float[][] EYES = new float[][]{{34.0f, 56.0f}, {54.0f, 84.0f}, {66.0f, 40.0f}};
    private static final String CHERRY = "minecraft:cherry_leaves[persistent=true]";
    private static final String OAK = "minecraft:oak_leaves[persistent=true]";
    private static final String BIRCH = "minecraft:birch_leaves[persistent=true]";
    private static final String[] FLOWERS = new String[]{"red_tulip", "pink_tulip", "white_tulip", "orange_tulip", "allium", "dandelion", "cornflower", "poppy", "oxeye_daisy", "pink_tulip"};
    private static final int[][] HEIGHTS = SpringLobby.heights();
    private static final float RING = SeasonKit.ring(SpringLobby::ground, CENTER, 20.0f);

    SpringLobby() {
        super(SpringLobby.build());
    }

    @Override
    float[] frame(SceneShot shot, float seconds) {
        switch (shot) {
            case WORLDS: {
                return SpringLobby.sway(SpringLobby.eye(EYES[0], 3.5f, HEROES[0][0], (float)SpringLobby.ground((int)HEROES[0][0], (int)HEROES[0][1]) + 7.0f, HEROES[0][1], 58.0f), seconds, 0.3f);
            }
            case SERVERS: {
                return SpringLobby.sway(SpringLobby.eye(EYES[1], 4.0f, POND[0], 15.0f, POND[1], 58.0f), seconds, 0.3f);
            }
            case OPTIONS: {
                return SpringLobby.sway(SpringLobby.eye(EYES[2], 3.0f, HEROES[4][0], (float)SpringLobby.ground((int)HEROES[4][0], (int)HEROES[4][1]) + 5.0f, HEROES[4][1], 60.0f), seconds, 0.3f);
            }
        }
        return SpringLobby.orbit(CENTER[0], RING, CENTER[1], 20.0f, 8.0f + (float)Math.sin(seconds * 0.12f) * 0.4f, 0.4f + seconds * 0.025f, 2.0f, 64.0f);
    }

    private static float[] eye(float[] at, float above, float tx, float ty, float tz, float fov) {
        return SpringLobby.shot(at[0], (float)SpringLobby.ground((int)at[0], (int)at[1]) + 1.0f + above, at[1], tx, ty, tz, fov);
    }

    @Override
    float[] intro() {
        return SpringLobby.shot(CENTER[0], 52.0f, CENTER[1] + 42.0f, CENTER[0], 16.0f, CENTER[1], 70.0f);
    }

    @Override
    float[] hub() {
        return new float[]{CENTER[0], 62.0f, CENTER[1]};
    }

    static float pond(int x, int z) {
        float edge = 9.0f * (0.85f + 0.3f * SceneNoise.fbm((float)x * 0.13f, 5.0f, (float)z * 0.13f));
        return CaveScene.distance(x, z, POND) - edge;
    }

    static int ground(int x, int z) {
        return HEIGHTS[Math.max(0, Math.min(95, x))][Math.max(0, Math.min(95, z))];
    }

    private static int[][] heights() {
        float[][] raw = new float[96][96];
        for (int x = 0; x < 96; ++x) {
            for (int z = 0; z < 96; ++z) {
                float rim = Math.min(Math.min(x, 95 - x), Math.min(z, 95 - z));
                float hills = 16.0f + 6.0f * SceneNoise.fbm((float)x * 0.035f, 2.0f, (float)z * 0.035f) + 8.0f * Math.max(0.0f, 1.0f - rim / 22.0f);
                float away = SpringLobby.pond(x, z);
                raw[x][z] = away < 0.0f ? 11.0f : 15.0f + (hills - 14.0f - 1.0f) * SeasonKit.smooth((away - 0.5f) / 7.0f);
            }
        }
        for (int pass = 0; pass < 2; ++pass) {
            float[][] next = new float[96][96];
            for (int x = 0; x < 96; ++x) {
                for (int z = 0; z < 96; ++z) {
                    float sum = 0.0f;
                    int count = 0;
                    for (int dx = -1; dx <= 1; ++dx) {
                        for (int dz = -1; dz <= 1; ++dz) {
                            int nx = Math.max(0, Math.min(95, x + dx));
                            int nz = Math.max(0, Math.min(95, z + dz));
                            sum += raw[nx][nz];
                            ++count;
                        }
                    }
                    next[x][z] = SpringLobby.pondFloor(x, z) ? raw[x][z] : sum / (float)count;
                }
            }
            raw = next;
        }
        int[][] out = new int[96][96];
        for (int x = 0; x < 96; ++x) {
            for (int z = 0; z < 96; ++z) {
                out[x][z] = Math.min(54, Math.max(11, Math.round(raw[x][z])));
            }
        }
        return out;
    }

    private static boolean pondFloor(int x, int z) {
        return SpringLobby.pond(x, z) < 0.0f;
    }

    static BlockScene build() {
        BlockSceneBuilder b = new BlockSceneBuilder(96, 64, 96);
        b.sway("minecraft:cherry_leaves", 0.12f);
        b.sway("minecraft:oak_leaves", 0.1f);
        b.sway("minecraft:birch_leaves", 0.1f);
        b.sway("minecraft:short_grass", 0.45f);
        b.sway("minecraft:tall_grass", 0.45f);
        SpringLobby.terrain(b);
        SpringLobby.pond(b);
        SpringLobby.trees(b);
        SpringLobby.meadow(b);
        BlockScene.Look look = new BlockScene.Look();
        look.openSky = true;
        look.ambient = new float[]{0.34f, 0.36f, 0.44f};
        look.skyLight = new float[]{0.84f, 0.84f, 0.94f};
        look.skyGradient = true;
        look.skyTop = 4425195;
        look.skyHorizon = 14413308;
        look.fogColor = 13494007;
        look.sun = new float[]{0.5f, 0.55f, -0.4f};
        look.sunStrength = 0.65f;
        look.clouds = 0.9f;
        look.fogStart = 42.0f;
        look.fogEnd = 140.0f;
        look.far = 260.0f;
        look.flicker = 0.03f;
        look.bloomThreshold = 0.85f;
        look.bloomStrength = 0.3f;
        look.vignette = 0.22f;
        BlockScene scene = b.build(look);
        SeasonKit.tints(scene, (x, z) -> SeasonKit.mix(9161546, 7323461, SceneNoise.fbm((float)x * 0.06f, 5.0f, (float)z * 0.06f)), (x, z) -> 8438854, (x, z) -> 4892392);
        return scene;
    }

    private static void terrain(BlockSceneBuilder b) {
        for (int x = 0; x < 96; ++x) {
            for (int z = 0; z < 96; ++z) {
                int y;
                int top = SpringLobby.ground(x, z);
                float away = SpringLobby.pond(x, z);
                int low = top;
                for (int[] d : new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    low = Math.min(low, SpringLobby.ground(x + d[0], z + d[1]));
                }
                for (y = 0; y <= top; ++y) {
                    String state = y < top - 3 ? "minecraft:stone" : (away < 0.0f ? (y == top ? "minecraft:sand" : "minecraft:dirt") : (y == top ? (away < 1.8f ? "minecraft:sand" : (low < top || SceneNoise.fbm((float)x * 0.2f, 9.0f, (float)z * 0.2f) > 0.66f ? "minecraft:moss_block" : "minecraft:grass_block")) : (y > low && away > 1.8f ? "minecraft:moss_block" : "minecraft:dirt")));
                    b.set(x, y, z, state);
                }
                for (y = top + 1; y <= 14 && away < 0.0f; ++y) {
                    b.set(x, y, z, "minecraft:water");
                }
            }
        }
    }

    private static void pond(BlockSceneBuilder b) {
        int z = (int)POND[1];
        int i = 0;
        int x = (int)POND[0] - 8;
        while (x <= (int)POND[0] + 8) {
            int zz = z + (i % 2 == 0 ? 0 : 1);
            if (SpringLobby.pond(x, zz) < -0.5f) {
                b.set(x, 14, zz, i % 3 == 0 ? "minecraft:mossy_cobblestone" : "minecraft:stone");
            }
            x += 2;
            ++i;
        }
        for (int x2 = (int)POND[0] - 12; x2 <= (int)POND[0] + 12; ++x2) {
            for (int zz = z - 12; zz <= z + 12; ++zz) {
                float away = SpringLobby.pond(x2, zz);
                int top = b.top(x2, zz);
                if (!(away > 0.3f) || !(away < 1.8f) || !(SceneNoise.unit(x2, 61, zz) < 0.14f) || !b.is(x2, top, zz, "minecraft:sand") || !b.air(x2, top + 1, zz)) continue;
                int tall = 1 + (int)(SceneNoise.unit(x2, 62, zz) * 2.0f);
                for (int i2 = 1; i2 <= tall; ++i2) {
                    b.set(x2, top + i2, zz, "minecraft:sugar_cane");
                }
            }
        }
    }

    private static void trees(BlockSceneBuilder b) {
        for (float[] hero : HEROES) {
            SpringLobby.cherry(b, (int)hero[0], (int)hero[1], 6, 5);
        }
        for (int cx = 0; cx < 12; ++cx) {
            for (int cz = 0; cz < 12; ++cz) {
                int top;
                int x = cx * 8 + 1 + (int)(SceneNoise.unit(cx, 51, cz) * 7.0f);
                int z = cz * 8 + 1 + (int)(SceneNoise.unit(cx, 52, cz) * 7.0f);
                float clump = SceneNoise.fbm((float)x * 0.05f, 14.0f, (float)z * 0.05f);
                if (x < 5 || z < 5 || x > 90 || z > 90 || SceneNoise.unit(cx, 53, cz) > 0.12f + 0.9f * (clump - 0.3f) || SpringLobby.reserved(x, z) || !b.is(x, top = SpringLobby.ground(x, z), z, "minecraft:grass_block") && !b.is(x, top, z, "minecraft:moss_block")) continue;
                float kind = SceneNoise.unit(cx, 54, cz);
                if (kind < 0.62f) {
                    SpringLobby.cherry(b, x, z, 4 + (int)(SceneNoise.unit(cx, 55, cz) * 3.0f), 4);
                    continue;
                }
                if (kind < 0.84f) {
                    SpringLobby.plain(b, x, z, "oak", OAK, 5 + (int)(SceneNoise.unit(cx, 56, cz) * 3.0f), 3);
                    continue;
                }
                SpringLobby.plain(b, x, z, "birch", BIRCH, 6 + (int)(SceneNoise.unit(cx, 57, cz) * 3.0f), 2);
            }
        }
        SpringLobby.petals(b);
    }

    private static boolean reserved(int x, int z) {
        for (float[] hero : HEROES) {
            if (!SeasonKit.near(x, z, hero[0], hero[1], 9.0f)) continue;
            return true;
        }
        for (float[] eye : EYES) {
            if (!SeasonKit.near(x, z, eye[0], eye[1], 8.0f)) continue;
            return true;
        }
        return SpringLobby.pond(x, z) < 4.0f || CaveScene.distance(x, z, CENTER) < 11.0f || Math.abs(CaveScene.distance(x, z, CENTER) - 20.0f) < 9.0f;
    }

    private static void cherry(BlockSceneBuilder b, int x, int z, int trunk, int radius) {
        int[][] limbs;
        int top = SpringLobby.ground(x, z);
        for (int i = 1; i <= trunk; ++i) {
            SeasonKit.log(b, x, top + i, z, "cherry_log", 'y');
        }
        int sign = SceneNoise.unit(x, 58, z) < 0.5f ? 1 : -1;
        for (int[] limb : limbs = new int[][]{{sign, 0}, {-sign, sign}}) {
            int lx = x;
            int lz = z;
            int ly = top + trunk;
            for (int s = 0; s < 3; ++s) {
                SeasonKit.log(b, lx += limb[0], ly += s == 1 ? 0 : 1, lz += limb[1], "cherry_log", 'y');
            }
            SeasonKit.crown(b, lx, ly + 1, lz, radius - 1, 3, CHERRY);
        }
        SeasonKit.crown(b, x, top + trunk + 2, z, radius, 3, CHERRY);
    }

    private static void plain(BlockSceneBuilder b, int x, int z, String wood, String leaves, int height, int radius) {
        int top = SpringLobby.ground(x, z);
        for (int i = 1; i <= height; ++i) {
            SeasonKit.log(b, x, top + i, z, wood + "_log", 'y');
        }
        SeasonKit.crown(b, x, top + height + 1, z, radius, 3, leaves);
    }

    private static void petals(BlockSceneBuilder b) {
        for (int x = 1; x < 95; ++x) {
            for (int z = 1; z < 95; ++z) {
                int top = SpringLobby.ground(x, z);
                if (!b.is(x, top, z, "minecraft:grass_block") && !b.is(x, top, z, "minecraft:moss_block") || !b.air(x, top + 1, z)) continue;
                boolean shaded = false;
                for (int y = top + 3; y <= top + 12 && !shaded; ++y) {
                    shaded = b.is(x, y, z, "minecraft:cherry_leaves");
                }
                if (!shaded || !(SceneNoise.unit(x, 121, z) < 0.45f)) continue;
                b.set(x, top + 1, z, "minecraft:pink_petals[facing=" + SeasonKit.FACES[(int)(SceneNoise.unit(x, 122, z) * 4.0f) % 4] + ",flower_amount=" + (1 + (int)(SceneNoise.unit(x, 123, z) * 4.0f) % 4) + "]");
            }
        }
    }

    private static void meadow(BlockSceneBuilder b) {
        for (int x = 1; x < 95; ++x) {
            for (int z = 1; z < 95; ++z) {
                float roll;
                float density;
                int top = SpringLobby.ground(x, z);
                if (!b.is(x, top, z, "minecraft:grass_block") && !b.is(x, top, z, "minecraft:moss_block") || !b.air(x, top + 1, z)) continue;
                boolean patch = SceneNoise.fbm((float)x * 0.09f, 7.0f, (float)z * 0.09f) > 0.52f;
                float f = density = patch ? 0.42f : 0.1f;
                if (Math.abs((float)x - CENTER[0]) < 8.0f || CaveScene.distance(x, z, CENTER) < 9.0f) {
                    density *= 0.3f;
                }
                if ((roll = SceneNoise.unit(x, 131, z)) < density) {
                    int kind = (int)(SceneNoise.fbm((float)x * 0.22f, 15.0f, (float)z * 0.22f) * 2.2f * (float)FLOWERS.length) % FLOWERS.length;
                    b.set(x, top + 1, z, "minecraft:" + FLOWERS[kind]);
                    continue;
                }
                if (roll < density + 0.12f) {
                    b.set(x, top + 1, z, "minecraft:short_grass");
                    continue;
                }
                if (!(roll < density + 0.16f) || !b.air(x, top + 2, z)) continue;
                b.set(x, top + 1, z, "minecraft:tall_grass[half=lower]");
                b.set(x, top + 2, z, "minecraft:tall_grass[half=upper]");
            }
        }
    }
}

