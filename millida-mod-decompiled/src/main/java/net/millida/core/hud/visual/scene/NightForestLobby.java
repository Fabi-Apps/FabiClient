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

final class NightForestLobby
extends Lobby {
    static final int SX = 96;
    static final int SY = 64;
    static final int SZ = 96;
    static final int WATER_Y = 13;
    static final float[] POND = new float[]{62.0f, 38.0f};
    static final float POND_RADIUS = 8.0f;
    static final float[] CAMP = new float[]{28.0f, 62.0f};
    static final float[] BIG = new float[]{70.0f, 70.0f};
    static final float[] CENTER = new float[]{48.0f, 50.0f};
    private static final float SWAY = 0.3f;
    private static final String DARK = "minecraft:dark_oak_leaves[persistent=true]";
    private static final String BIRCH = "minecraft:birch_leaves[persistent=true]";
    private static final String FLY = "minecraft:firefly_bush";

    NightForestLobby() {
        super(NightForestLobby.build());
    }

    @Override
    float[] frame(SceneShot shot, float seconds) {
        switch (shot) {
            case WORLDS: {
                return NightForestLobby.sway(NightForestLobby.eye(CAMP[0] - 10.0f, CAMP[1] + 12.0f, 3.0f, CAMP[0], (float)NightForestLobby.ground((int)CAMP[0], (int)CAMP[1]) + 2.0f, CAMP[1], 58.0f), seconds, 0.3f);
            }
            case SERVERS: {
                return NightForestLobby.sway(NightForestLobby.eye(POND[0] - 22.0f, POND[1] + 10.0f, 4.0f, POND[0], 15.5f, POND[1], 58.0f), seconds, 0.3f);
            }
            case OPTIONS: {
                return NightForestLobby.sway(NightForestLobby.eye(BIG[0] - 12.0f, BIG[1] + 6.0f, 3.0f, BIG[0], (float)NightForestLobby.ground((int)BIG[0], (int)BIG[1]) + 5.0f, BIG[1], 60.0f), seconds, 0.3f);
            }
        }
        return NightForestLobby.orbit(CENTER[0], 15.0f, CENTER[1], 30.0f, 22.0f + (float)Math.sin(seconds * 0.12f) * 0.5f, 3.4f + seconds * 0.025f, 3.0f, 62.0f);
    }

    private static float[] eye(float x, float z, float above, float tx, float ty, float tz, float fov) {
        return NightForestLobby.shot(x, (float)NightForestLobby.ground((int)x, (int)z) + 1.0f + above, z, tx, ty, tz, fov);
    }

    @Override
    float[] intro() {
        return NightForestLobby.shot(CENTER[0], 50.0f, CENTER[1] + 42.0f, CENTER[0], 13.0f, CENTER[1], 70.0f);
    }

    @Override
    float[] hub() {
        return new float[]{CENTER[0], 60.0f, CENTER[1]};
    }

    static float pond(int x, int z) {
        float edge = 8.0f * (0.8f + 0.4f * SceneNoise.fbm((float)x * 0.15f, 6.0f, (float)z * 0.15f));
        return CaveScene.distance(x, z, POND) - edge;
    }

    static int ground(int x, int z) {
        float rim = Math.min(Math.min(x, 95 - x), Math.min(z, 95 - z));
        float hills = 14.0f + 6.0f * SceneNoise.fbm((float)x * 0.05f, 3.0f, (float)z * 0.05f) + 12.0f * Math.max(0.0f, 1.0f - rim / 20.0f);
        float away = NightForestLobby.pond(x, z);
        if (away < 0.0f) {
            return 10;
        }
        return Math.min(54, (int)(14.0f + (hills - 13.0f - 1.0f) * Math.min(1.0f, away / 5.0f)));
    }

    static BlockScene build() {
        BlockSceneBuilder b = new BlockSceneBuilder(96, 64, 96);
        b.light("minecraft:lantern", 16758123);
        b.light("minecraft:campfire", 16754784);
        b.glow(FLY, 13172592, 1.4f, 9);
        b.sway("minecraft:dark_oak_leaves", 0.1f);
        b.sway("minecraft:birch_leaves", 0.12f);
        b.sway("minecraft:short_grass", 0.45f);
        b.sway("minecraft:tall_grass", 0.45f);
        b.sway("minecraft:fern", 0.35f);
        NightForestLobby.terrain(b);
        NightForestLobby.camp(b);
        NightForestLobby.trees(b);
        NightForestLobby.bigTree(b);
        NightForestLobby.pondside(b);
        NightForestLobby.undergrowth(b);
        BlockScene.Look look = new BlockScene.Look();
        look.openSky = true;
        look.ambient = new float[]{0.025f, 0.03f, 0.06f};
        look.skyLight = new float[]{0.07f, 0.09f, 0.18f};
        look.skyGradient = true;
        look.skyTop = 66314;
        look.skyHorizon = 462110;
        look.fogColor = 198158;
        look.sun = new float[]{0.55f, 0.5f, -0.35f};
        look.sunStrength = 0.1f;
        look.stars = 1.0f;
        look.clouds = 0.2f;
        look.fogStart = 24.0f;
        look.fogEnd = 105.0f;
        look.far = 240.0f;
        look.flicker = 0.07f;
        look.bloomThreshold = 0.5f;
        look.bloomStrength = 0.9f;
        look.vignette = 0.42f;
        return b.build(look);
    }

    private static void terrain(BlockSceneBuilder b) {
        for (int x = 0; x < 96; ++x) {
            for (int z = 0; z < 96; ++z) {
                int y;
                int top = NightForestLobby.ground(x, z);
                float away = NightForestLobby.pond(x, z);
                for (y = 0; y <= top; ++y) {
                    String state = y < top - 3 ? "minecraft:stone" : (y < top ? "minecraft:dirt" : (away < 0.0f ? "minecraft:clay" : (away < 1.5f ? "minecraft:mud" : (SceneNoise.fbm((float)x * 0.1f, 8.0f, (float)z * 0.1f) > 0.62f ? "minecraft:podzol" : "minecraft:grass_block"))));
                    b.set(x, y, z, state);
                }
                for (y = top + 1; y <= 13 && away < 0.0f; ++y) {
                    b.set(x, y, z, "minecraft:water");
                }
            }
        }
    }

    private static void camp(BlockSceneBuilder b) {
        int cx = (int)CAMP[0];
        int cz = (int)CAMP[1];
        int level = b.top(cx, cz);
        for (int x = cx - 6; x <= cx + 6; ++x) {
            for (int z = cz - 6; z <= cz + 6; ++z) {
                int y;
                if (CaveScene.distance(x, z, CAMP) > 6.5f) continue;
                for (y = level + 1; y < 64; ++y) {
                    b.set(x, y, z, "minecraft:air");
                }
                for (y = level - 3; y <= level; ++y) {
                    b.set(x, y, z, y == level ? "minecraft:grass_block" : "minecraft:dirt");
                }
            }
        }
        b.set(cx, level, cz, "minecraft:dirt");
        b.set(cx, level + 1, cz, "minecraft:campfire[lit=true]");
        b.set(cx - 2, level + 1, cz, "minecraft:dark_oak_log[axis=z]");
        b.set(cx + 2, level + 1, cz, "minecraft:dark_oak_log[axis=z]");
        b.set(cx, level + 1, cz + 3, "minecraft:dark_oak_log[axis=x]");
        b.set(cx + 3, level + 1, cz - 3, "minecraft:barrel[facing=up]");
        b.set(cx - 4, level + 1, cz - 2, "minecraft:dark_oak_fence");
        b.set(cx - 4, level + 2, cz - 2, "minecraft:dark_oak_fence");
        b.set(cx - 4, level + 3, cz - 2, "minecraft:lantern[hanging=false]");
        b.set(cx + 4, level + 1, cz + 2, "minecraft:red_mushroom");
        b.set(cx + 5, level + 1, cz + 1, "minecraft:brown_mushroom");
    }

    private static void trees(BlockSceneBuilder b) {
        for (int x = 7; x < 89; ++x) {
            for (int z = 7; z < 89; ++z) {
                int top;
                float roll = SceneNoise.unit(x * 13, 71, z * 5);
                if (roll > 0.05f || NightForestLobby.pond(x, z) < 3.0f || NightForestLobby.reserved(x, z) || !b.is(x, top = b.top(x, z), z, "minecraft:grass_block") && !b.is(x, top, z, "minecraft:podzol")) continue;
                if (roll < 0.02f) {
                    NightForestLobby.darkOak(b, x, top + 1, z, 5 + (int)(SceneNoise.unit(x, 72, z) * 3.0f));
                    continue;
                }
                NightForestLobby.birch(b, x, top + 1, z, 6 + (int)(SceneNoise.unit(x, 73, z) * 4.0f));
            }
        }
    }

    private static boolean reserved(int x, int z) {
        return CaveScene.distance(x, z, CAMP) < 9.0f || CaveScene.distance(x, z, BIG) < 10.0f || CaveScene.distance(x, z, CENTER) < 5.0f || NightForestLobby.near(x, z, CAMP[0] - 10.0f, CAMP[1] + 12.0f) || NightForestLobby.near(x, z, POND[0] - 22.0f, POND[1] + 10.0f) || NightForestLobby.near(x, z, BIG[0] - 12.0f, BIG[1] + 6.0f);
    }

    private static boolean near(int x, int z, float px, float pz) {
        return CaveScene.distance(x, z, new float[]{px, pz}) < 8.0f;
    }

    private static void birch(BlockSceneBuilder b, int x, int y, int z, int height) {
        for (int i = 0; i < height; ++i) {
            b.set(x, y + i, z, "minecraft:birch_log[axis=y]");
        }
        NightForestLobby.crown(b, x, y + height, z, 2, 3, BIRCH);
    }

    private static void darkOak(BlockSceneBuilder b, int x, int y, int z, int height) {
        for (int i = 0; i < height; ++i) {
            for (int dx = 0; dx <= 1; ++dx) {
                for (int dz = 0; dz <= 1; ++dz) {
                    b.set(x + dx, y + i, z + dz, "minecraft:dark_oak_log[axis=y]");
                }
            }
        }
        NightForestLobby.crown(b, x, y + height, z, 5, 3, DARK);
    }

    private static void crown(BlockSceneBuilder b, int x, int y, int z, int radius, int tall, String leaves) {
        for (int dx = -radius; dx <= radius; ++dx) {
            for (int dy = -tall + 1; dy <= tall - 1; ++dy) {
                for (int dz = -radius; dz <= radius; ++dz) {
                    float shape = (float)(dx * dx + dz * dz) / (float)(radius * radius + 1) + (float)(dy * dy) / (float)(tall * tall);
                    if (shape > 1.0f || SceneNoise.unit(x + dx, y + dy, z + dz) < shape * 0.3f) continue;
                    b.place(x + dx, y + dy, z + dz, leaves);
                }
            }
        }
    }

    private static void bigTree(BlockSceneBuilder b) {
        int a;
        int x = (int)BIG[0];
        int z = (int)BIG[1];
        int top = b.top(x, z);
        for (int dx = -9; dx <= 9; ++dx) {
            for (int dz = -9; dz <= 9; ++dz) {
                if (dx * dx + dz * dz > 80) continue;
                for (int y = top + 1; y < 52; ++y) {
                    b.set(x + dx, y, z + dz, "minecraft:air");
                }
            }
        }
        int height = 11;
        for (int i = 1; i <= height; ++i) {
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dz = -1; dz <= 1; ++dz) {
                    if (Math.abs(dx) + Math.abs(dz) >= 2 && i <= 4) continue;
                    b.set(x + dx, top + i, z + dz, "minecraft:dark_oak_log[axis=y]");
                }
            }
        }
        NightForestLobby.crown(b, x, top + height + 1, z, 8, 4, DARK);
        block6: for (a = 0; a < 9; ++a) {
            double angle = (double)a * 0.7;
            int lx = x + (int)Math.round(Math.cos(angle) * (double)(3 + a % 3));
            int lz = z + (int)Math.round(Math.sin(angle) * (double)(3 + a % 3));
            for (int y = top + height + 2; y > top + 7; --y) {
                if (!b.is(lx, y + 1, lz, "minecraft:dark_oak_leaves") || !b.air(lx, y, lz)) continue;
                b.set(lx, y, lz, "minecraft:lantern[hanging=true]");
                continue block6;
            }
        }
        for (a = 0; a < 6; ++a) {
            int fx = x - 5 + a * 2;
            int fz = z - 4 + a % 3 * 3;
            int fy = b.top(fx, fz);
            b.place(fx, fy + 1, fz, FLY);
        }
    }

    private static void pondside(BlockSceneBuilder b) {
        for (int x = (int)POND[0] - 14; x <= (int)POND[0] + 14; ++x) {
            for (int z = (int)POND[1] - 14; z <= (int)POND[1] + 14; ++z) {
                float away = NightForestLobby.pond(x, z);
                int top = b.top(x, z);
                if (away > 0.5f && away < 5.0f && SceneNoise.unit(x, 91, z) < 0.12f && b.air(x, top + 1, z) && !b.is(x, top, z, "minecraft:water")) {
                    b.set(x, top + 1, z, FLY);
                    continue;
                }
                if (!(away > 0.5f) || !(away < 3.0f) || !(SceneNoise.unit(x, 92, z) < 0.12f) || !b.air(x, top + 1, z) || !b.is(x, top, z, "minecraft:grass_block")) continue;
                b.set(x, top + 1, z, "minecraft:short_grass");
            }
        }
        int px = (int)POND[0] - 11;
        int pz = (int)POND[1] + 6;
        int top = b.top(px, pz);
        if (b.air(px, top + 1, pz)) {
            b.set(px, top + 1, pz, "minecraft:dark_oak_fence");
            b.set(px, top + 2, pz, "minecraft:dark_oak_fence");
            b.set(px, top + 3, pz, "minecraft:lantern[hanging=false]");
        }
    }

    private static void undergrowth(BlockSceneBuilder b) {
        for (int x = 1; x < 95; ++x) {
            for (int z = 1; z < 95; ++z) {
                int top = b.top(x, z);
                if (!b.is(x, top, z, "minecraft:grass_block") || !b.air(x, top + 1, z)) continue;
                float roll = SceneNoise.unit(x, 101, z);
                if (roll < 0.14f) {
                    b.set(x, top + 1, z, "minecraft:short_grass");
                    continue;
                }
                if (roll < 0.17f && b.air(x, top + 2, z)) {
                    b.set(x, top + 1, z, "minecraft:tall_grass[half=lower]");
                    b.set(x, top + 2, z, "minecraft:tall_grass[half=upper]");
                    continue;
                }
                if (roll < 0.2f) {
                    b.set(x, top + 1, z, "minecraft:fern");
                    continue;
                }
                if (roll < 0.206f) {
                    b.set(x, top + 1, z, FLY);
                    continue;
                }
                if (!(roll < 0.212f)) continue;
                b.set(x, top + 1, z, "minecraft:brown_mushroom");
            }
        }
    }
}

