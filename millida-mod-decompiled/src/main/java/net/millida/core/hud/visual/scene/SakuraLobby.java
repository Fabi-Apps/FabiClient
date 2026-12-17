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

final class SakuraLobby
extends Lobby {
    static final int SX = 96;
    static final int SY = 64;
    static final int SZ = 96;
    static final int RIVER_Y = 14;
    static final int BRIDGE_Z = 50;
    static final float[] TORII = new float[]{34.0f, 50.0f};
    static final float[] SHRINE = new float[]{64.0f, 44.0f};
    static final float[] GROVE = new float[]{22.0f, 74.0f};
    static final float[] CENTER = new float[]{48.0f, 50.0f};
    static final int SPRING_Z = 13;
    static final float SPRING_RADIUS = 3.8f;
    static final int CLIFF_HEIGHT = 9;
    static final int LAKE_Z = 83;
    static final float LAKE_RADIUS = 7.5f;
    static final int TREE_MARGIN = 7;
    private static final float SWAY = 0.3f;
    private static final String LEAVES = "minecraft:cherry_leaves[persistent=true]";
    private final int shrineFloor;

    SakuraLobby() {
        this(new int[1]);
    }

    private SakuraLobby(int[] marks) {
        super(SakuraLobby.build(marks));
        this.shrineFloor = marks[0];
    }

    @Override
    float[] frame(SceneShot shot, float seconds) {
        switch (shot) {
            case WORLDS: {
                return SakuraLobby.sway(SakuraLobby.shot(SHRINE[0] - 13.0f, Math.max((float)this.shrineFloor + 5.0f, (float)SakuraLobby.ground((int)SHRINE[0] - 13, (int)SHRINE[1] + 15) + 3.0f), SHRINE[1] + 15.0f, SHRINE[0], (float)this.shrineFloor + 2.5f, SHRINE[1], 56.0f), seconds, 0.3f);
            }
            case SERVERS: {
                return SakuraLobby.sway(SakuraLobby.eye(TORII[0] - 13.0f, TORII[1] + 4.0f, 2.6f, TORII[0] + 6.0f, (float)SakuraLobby.ground((int)TORII[0] + 6, (int)TORII[1]) + 4.0f, TORII[1], 58.0f), seconds, 0.3f);
            }
            case OPTIONS: {
                return SakuraLobby.sway(SakuraLobby.eye(SakuraLobby.river(70) + 7.0f, 70.0f, 3.5f, SakuraLobby.river(50) + 0.5f, 17.0f, 50.5f, 60.0f), seconds, 0.3f);
            }
        }
        return SakuraLobby.orbit(CENTER[0], 16.0f, CENTER[1], 30.0f, 24.0f + (float)Math.sin(seconds * 0.12f) * 0.5f, 2.6f + seconds * 0.025f, 2.0f, 62.0f);
    }

    private static float[] eye(float x, float z, float above, float tx, float ty, float tz, float fov) {
        return SakuraLobby.shot(x, (float)SakuraLobby.ground((int)x, (int)z) + 1.0f + above, z, tx, ty, tz, fov);
    }

    @Override
    float[] intro() {
        return SakuraLobby.shot(CENTER[0], 50.0f, CENTER[1] + 40.0f, CENTER[0], 14.0f, CENTER[1], 70.0f);
    }

    @Override
    float[] hub() {
        return new float[]{CENTER[0], 36.0f, CENTER[1]};
    }

    static float river(int z) {
        return 48.0f + 6.0f * (float)Math.sin((float)z * 0.075f);
    }

    static int ground(int x, int z) {
        float water = SakuraLobby.water(x, z);
        if (water < 0.0f) {
            return 12;
        }
        if (water < 1.6f) {
            return 14;
        }
        float fromRiver = Math.abs((float)x + 0.5f - SakuraLobby.river(z));
        float valley = Math.max(0.0f, fromRiver - 8.0f);
        float rim = Math.min(Math.min(x, 95 - x), Math.min(z, 95 - z));
        float hills = valley * valley * 0.012f + 12.0f * Math.max(0.0f, 1.0f - rim / 18.0f);
        float bumps = 4.0f * SceneNoise.fbm((float)x * 0.07f, 3.0f, (float)z * 0.07f) * Math.min(1.0f, water / 6.0f);
        return Math.min(56, (int)(15.0f + hills + bumps));
    }

    static float water(int x, int z) {
        float best = Float.MAX_VALUE;
        if (z >= 13 && z <= 83) {
            best = Math.abs((float)x + 0.5f - SakuraLobby.river(z)) - 2.6f;
        }
        best = Math.min(best, CaveScene.distance(x, z, new float[]{SakuraLobby.river(13), 13.0f}) - 3.8f);
        best = Math.min(best, CaveScene.distance(x, z, new float[]{SakuraLobby.river(83), 83.0f}) - 7.5f);
        return best;
    }

    static BlockScene build(int[] marks) {
        int floor;
        BlockSceneBuilder b = new BlockSceneBuilder(96, 64, 96);
        b.light("minecraft:lantern", 16758123);
        b.light("minecraft:campfire", 16754784);
        b.sway("minecraft:cherry_leaves", 0.12f);
        b.sway("minecraft:short_grass", 0.45f);
        b.sway("minecraft:tall_grass", 0.45f);
        b.sway("minecraft:bamboo", 0.15f);
        SakuraLobby.terrain(b);
        marks[0] = floor = SakuraLobby.shrine(b);
        SakuraLobby.bridge(b);
        SakuraLobby.torii(b);
        SakuraLobby.path(b);
        SakuraLobby.grove(b);
        SakuraLobby.trees(b);
        SakuraLobby.flowers(b);
        BlockScene.Look look = new BlockScene.Look();
        look.openSky = true;
        look.ambient = new float[]{0.15f, 0.13f, 0.16f};
        look.skyLight = new float[]{0.78f, 0.62f, 0.5f};
        look.skyGradient = true;
        look.skyTop = 4876456;
        look.skyHorizon = 15243868;
        look.fogColor = 13146748;
        look.sun = new float[]{-0.85f, 0.16f, 0.3f};
        look.sunStrength = 0.7f;
        look.clouds = 0.35f;
        look.fogStart = 45.0f;
        look.fogEnd = 140.0f;
        look.far = 260.0f;
        look.flicker = 0.05f;
        look.bloomThreshold = 0.82f;
        look.bloomStrength = 0.38f;
        look.vignette = 0.32f;
        return b.build(look);
    }

    private static void terrain(BlockSceneBuilder b) {
        for (int x = 0; x < 96; ++x) {
            for (int z = 0; z < 96; ++z) {
                int y;
                int top = SakuraLobby.ground(x, z);
                float water = SakuraLobby.water(x, z);
                for (y = 0; y <= top; ++y) {
                    String state = y < top - 3 ? "minecraft:stone" : (y < top ? "minecraft:dirt" : (water < 1.6f ? "minecraft:sand" : "minecraft:grass_block"));
                    b.set(x, y, z, state);
                }
                if (!(water < 0.0f)) continue;
                for (y = top + 1; y <= 14; ++y) {
                    b.set(x, y, z, "minecraft:water");
                }
            }
        }
        SakuraLobby.spring(b);
    }

    private static void spring(BlockSceneBuilder b) {
        int sx = Math.round(SakuraLobby.river(13) - 0.5f);
        int top = 23;
        int fallZ = 10;
        for (int x = sx - 5; x <= sx + 5; ++x) {
            for (int z = fallZ - 8; z < fallZ; ++z) {
                int side = Math.abs(x - sx);
                int height = top + (side <= 1 ? 0 : 1) - Math.max(0, side - 3) * 2 - Math.max(0, fallZ - 6 - z);
                for (int y = b.top(x, z) + 1; y <= height; ++y) {
                    b.set(x, y, z, SceneNoise.unit(x, y, z) < 0.35f ? "minecraft:mossy_cobblestone" : "minecraft:stone");
                }
            }
        }
        for (int z = fallZ - 6; z < fallZ; ++z) {
            b.set(sx, top, z, "minecraft:water");
            b.set(sx, top - 1, z, "minecraft:stone");
            for (int y = top + 1; y <= top + 2; ++y) {
                b.set(sx, y, z, "minecraft:air");
            }
        }
        for (int y = 15; y <= top; ++y) {
            b.set(sx, y, fallZ, "minecraft:water[level=8]");
        }
        b.set(sx, top, fallZ - 7, "minecraft:mossy_cobblestone");
        b.set(sx, top + 1, fallZ - 7, "minecraft:mossy_cobblestone");
    }

    private static int shrine(BlockSceneBuilder b) {
        int cx = (int)SHRINE[0];
        int cz = (int)SHRINE[1];
        int level = b.top(cx, cz);
        for (int x = cx - 7; x <= cx + 7; ++x) {
            for (int z = cz - 6; z <= cz + 6; ++z) {
                int y;
                for (y = level + 1; y < 64; ++y) {
                    b.set(x, y, z, "minecraft:air");
                }
                for (y = level - 3; y <= level; ++y) {
                    b.set(x, y, z, y == level ? "minecraft:grass_block" : "minecraft:dirt");
                }
            }
        }
        int floor = level + 1;
        b.fill(cx - 4, level, cz - 3, cx + 4, level, cz + 3, "minecraft:stone_bricks");
        b.fill(cx - 4, floor, cz - 3, cx + 4, floor, cz + 3, "minecraft:cherry_planks");
        int x0 = cx - 3;
        int x1 = cx + 3;
        int z0 = cz - 2;
        int z1 = cz + 2;
        for (int y = floor + 1; y <= floor + 4; ++y) {
            for (int x = x0; x <= x1; ++x) {
                for (int z = z0; z <= z1; ++z) {
                    boolean window;
                    boolean wall;
                    boolean corner = !(x != x0 && x != x1 || z != z0 && z != z1);
                    boolean bl = wall = x == x0 || x == x1 || z == z0 || z == z1;
                    if (corner || wall && x == cx && z != z1) {
                        b.set(x, y, z, "minecraft:dark_oak_log[axis=y]");
                        continue;
                    }
                    if (!wall) continue;
                    boolean open = z == z1 && Math.abs(x - cx) <= 1 && y <= floor + 2;
                    boolean bl2 = window = y == floor + 2 && (x == x0 || x == x1) && z == cz;
                    b.set(x, y, z, open ? "minecraft:air" : (window ? "minecraft:glass" : "minecraft:birch_planks"));
                }
            }
        }
        for (int step = 0; step <= 3; ++step) {
            int y = floor + 5 + step;
            for (int x = x0 - 2; x <= x1 + 2; ++x) {
                int north = z0 - 2 + step;
                int south = z1 + 2 - step;
                if (north > south) continue;
                b.set(x, y, north, "minecraft:deepslate_tile_stairs[facing=south,half=bottom,shape=straight]");
                b.set(x, y, south, "minecraft:deepslate_tile_stairs[facing=north,half=bottom,shape=straight]");
                for (int z = north + 1; z < south; ++z) {
                    if (x == x0 - 2 || x == x1 + 2) continue;
                    b.set(x, y, z, "minecraft:deepslate_tiles");
                }
            }
        }
        b.set(cx - 2, floor + 4, z1 + 1, "minecraft:lantern[hanging=true]");
        b.set(cx + 2, floor + 4, z1 + 1, "minecraft:lantern[hanging=true]");
        b.set(cx, floor + 4, cz, "minecraft:lantern[hanging=true]");
        b.set(cx - 4, floor + 1, z1 + 2, "minecraft:stone_brick_wall");
        b.set(cx - 4, floor + 2, z1 + 2, "minecraft:lantern");
        b.set(cx + 4, floor + 1, z1 + 2, "minecraft:stone_brick_wall");
        b.set(cx + 4, floor + 2, z1 + 2, "minecraft:lantern");
        b.set(cx + 6, floor, cz + 4, "minecraft:campfire[lit=true]");
        b.set(cx + 5, floor, cz + 5, "minecraft:barrel[facing=up]");
        return floor;
    }

    private static void bridge(BlockSceneBuilder b) {
        int center = (int)SakuraLobby.river(50);
        for (int x = center - 5; x <= center + 5; ++x) {
            int arch = 2 - Math.abs(x - center) / 2;
            int deck = 15 + Math.max(0, arch);
            for (int z = 49; z <= 51; ++z) {
                for (int y = deck + 1; y <= deck + 3; ++y) {
                    b.set(x, y, z, "minecraft:air");
                }
                b.set(x, deck, z, "minecraft:cherry_planks");
            }
            b.set(x, deck + 1, 48, "minecraft:cherry_fence");
            b.set(x, deck + 1, 52, "minecraft:cherry_fence");
            b.set(x, deck, 48, "minecraft:cherry_planks");
            b.set(x, deck, 52, "minecraft:cherry_planks");
            if (Math.abs(x - center) != 5) continue;
            for (int y = 12; y < deck; ++y) {
                for (int z = 48; z <= 52; ++z) {
                    b.set(x, y, z, "minecraft:stone_bricks");
                }
            }
            b.set(x, deck + 2, 48, "minecraft:lantern");
            b.set(x, deck + 2, 52, "minecraft:lantern");
        }
    }

    private static void torii(BlockSceneBuilder b) {
        int cx = (int)TORII[0];
        int cz = (int)TORII[1];
        int base = Math.min(b.top(cx, cz - 3), b.top(cx, cz + 3));
        for (int dz : new int[]{-3, 3}) {
            for (int y = b.top(cx, cz + dz) + 1; y <= base + 6; ++y) {
                b.set(cx, y, cz + dz, "minecraft:mangrove_log[axis=y]");
            }
        }
        for (int dz = -4; dz <= 4; ++dz) {
            b.set(cx, base + 5, cz + dz, "minecraft:mangrove_planks");
            b.set(cx, base + 7, cz + dz, "minecraft:dark_oak_planks");
        }
        b.set(cx, base + 6, cz, "minecraft:mangrove_planks");
        b.set(cx, base + 7, cz - 5, "minecraft:dark_oak_slab[type=bottom]");
        b.set(cx, base + 7, cz + 5, "minecraft:dark_oak_slab[type=bottom]");
        b.set(cx, base + 4, cz, "minecraft:lantern[hanging=true]");
    }

    private static void path(BlockSceneBuilder b) {
        int west = (int)SakuraLobby.river(50) - 6;
        int east = (int)SakuraLobby.river(50) + 6;
        for (int x = 4; x < 92; ++x) {
            int post;
            if (x >= west && x <= east) continue;
            int z = 50 + (x > east ? Math.round((SHRINE[1] - 50.0f) * Math.min(1.0f, (float)(x - east) / 10.0f)) : 0);
            for (int dz = -1; dz <= 1; ++dz) {
                int top = b.top(x, z + dz);
                if (!b.is(x, top, z + dz, "minecraft:grass_block") || !b.air(x, top + 1, z + dz)) continue;
                b.set(x, top, z + dz, "minecraft:dirt_path");
            }
            if (x % 6 != 0 || x >= (int)SHRINE[0] - 8 || !b.air(x, (post = b.top(x, z + 2)) + 1, z + 2) || !b.air(x, post + 2, z + 2)) continue;
            b.set(x, post + 1, z + 2, "minecraft:cherry_fence");
            b.set(x, post + 2, z + 2, "minecraft:lantern");
        }
    }

    private static void grove(BlockSceneBuilder b) {
        int gx = (int)GROVE[0];
        int gz = (int)GROVE[1];
        for (int x = gx - 8; x <= gx + 8; ++x) {
            for (int z = gz - 8; z <= gz + 8; ++z) {
                int top;
                if (CaveScene.distance(x, z, GROVE) > 8.0f || SceneNoise.unit(x * 7, 61, z) > 0.3f || !b.is(x, top = b.top(x, z), z, "minecraft:grass_block")) continue;
                int height = 6 + (int)(SceneNoise.unit(x, 62, z) * 7.0f);
                for (int i = 1; i <= height && b.place(x, top + i, z, "minecraft:bamboo[age=1,leaves=" + (i > height - 2 ? "large" : (i > height - 4 ? "small" : "none")) + ",stage=0]"); ++i) {
                }
            }
        }
    }

    private static void trees(BlockSceneBuilder b) {
        for (int x = 7; x < 89; ++x) {
            for (int z = 7; z < 89; ++z) {
                int top;
                if (SceneNoise.unit(x * 13, 71, z * 5) > 0.022f || !b.is(x, top = b.top(x, z), z, "minecraft:grass_block") || SakuraLobby.reserved(x, z)) continue;
                SakuraLobby.cherry(b, x, top + 1, z, 4 + (int)(SceneNoise.unit(x, 72, z) * 3.0f));
            }
        }
    }

    private static boolean reserved(int x, int z) {
        return SakuraLobby.water(x, z) < 5.0f || Math.abs((float)x + 0.5f - SakuraLobby.river(z)) < 7.0f && z >= 13 || Math.abs(z - 50) < 4 || CaveScene.distance(x, z, SHRINE) < 11.0f || CaveScene.distance(x, z, TORII) < 7.0f || CaveScene.distance(x, z, GROVE) < 9.0f || CaveScene.distance(x, z, CENTER) < 14.0f && Math.abs(z - 50) < 9 || SakuraLobby.near(x, z, TORII[0] - 13.0f, TORII[1] + 4.0f) || SakuraLobby.near(x, z, SHRINE[0] - 13.0f, SHRINE[1] + 15.0f) || SakuraLobby.near(x, z, SakuraLobby.river(70) + 7.0f, 70.0f);
    }

    private static boolean near(int x, int z, float px, float pz) {
        return CaveScene.distance(x, z, new float[]{px, pz}) < 7.0f;
    }

    static void cherry(BlockSceneBuilder b, int x, int y, int z, int height) {
        int dx;
        int lean = SceneNoise.unit(x, 73, z) < 0.5f ? 1 : -1;
        int tx = x;
        for (int i = 0; i < height; ++i) {
            if (i == height - 2) {
                tx += lean;
            }
            b.set(tx, y + i, z, "minecraft:cherry_log[axis=y]");
        }
        int cy = y + height;
        for (dx = -4; dx <= 4; ++dx) {
            for (int dy = -2; dy <= 2; ++dy) {
                for (int dz = -4; dz <= 4; ++dz) {
                    float shape = (float)(dx * dx) / 16.0f + (float)(dy * dy) / 3.2f + (float)(dz * dz) / 16.0f;
                    if (shape > 1.0f || SceneNoise.unit(tx + dx, cy + dy, z + dz) < shape * 0.35f) continue;
                    b.place(tx + dx, cy + dy, z + dz, LEAVES);
                }
            }
        }
        for (dx = -3; dx <= 3; ++dx) {
            for (int dz = -3; dz <= 3; ++dz) {
                int under = cy - 3;
                if (!b.is(tx + dx, under + 1, z + dz, "minecraft:cherry_leaves") || !b.air(tx + dx, under, z + dz) || !(SceneNoise.unit(tx + dx, 74, z + dz) < 0.2f)) continue;
                b.set(tx + dx, under, z + dz, LEAVES);
                if (!(SceneNoise.unit(tx + dx, 75, z + dz) < 0.25f)) continue;
                b.place(tx + dx, under - 1, z + dz, "minecraft:lantern[hanging=true]");
            }
        }
    }

    private static void flowers(BlockSceneBuilder b) {
        String[] facings = new String[]{"north", "east", "south", "west"};
        for (int x = 1; x < 95; ++x) {
            for (int z = 1; z < 95; ++z) {
                int top = b.top(x, z);
                if (!b.is(x, top, z, "minecraft:grass_block") || !b.air(x, top + 1, z)) continue;
                float petals = SceneNoise.fbm((float)x * 0.18f + 40.0f, 2.0f, (float)z * 0.18f);
                float roll = SceneNoise.unit(x, 81, z);
                if (petals > 0.56f && roll < 0.55f) {
                    b.set(x, top + 1, z, "minecraft:pink_petals[facing=" + facings[(int)(roll * 40.0f) % 4] + ",flower_amount=" + (1 + (int)(roll * 7.0f) % 4) + "]");
                    continue;
                }
                if (roll < 0.16f) {
                    b.set(x, top + 1, z, "minecraft:short_grass");
                    continue;
                }
                if (roll < 0.19f && b.air(x, top + 2, z)) {
                    b.set(x, top + 1, z, "minecraft:tall_grass[half=lower]");
                    b.set(x, top + 2, z, "minecraft:tall_grass[half=upper]");
                    continue;
                }
                if (!(roll < 0.205f)) continue;
                b.set(x, top + 1, z, roll < 0.2f ? "minecraft:allium" : "minecraft:oxeye_daisy");
            }
        }
    }
}

