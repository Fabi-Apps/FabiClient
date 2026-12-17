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

final class NewYearLobby
extends Lobby {
    static final int SX = 96;
    static final int SY = 64;
    static final int SZ = 96;
    static final int ICE_Y = 14;
    static final int BED_Y = 11;
    static final int BASE = 15;
    static final float[] PLAZA = new float[]{46.0f, 50.0f};
    static final float PLAZA_RADIUS = 10.0f;
    static final float[] LAKE = new float[]{71.0f, 63.0f};
    static final float LAKE_RADIUS = 8.0f;
    static final float[] CENTER = new float[]{52.0f, 60.0f};
    static final float[] TREE = new float[]{38.0f, 44.0f};
    static final float[] SNOWMAN = new float[]{30.0f, 63.0f};
    static final float[] EYE = new float[]{64.0f, 86.0f};
    static final int TREE_HEIGHT = 24;
    static final int[][] HOUSES = new int[][]{{7, 30, 11, 9}, {21, 13, 10, 8}, {43, 11, 11, 9}, {61, 17, 10, 8}, {75, 31, 10, 9}, {10, 54, 10, 9}};
    static final int[][] LAMPS = new int[][]{{29, 56}, {57, 41}, {50, 33}, {30, 33}, {62, 55}, {40, 66}};
    private static final float SWAY = 0.3f;
    private static final String LEAVES = "minecraft:spruce_leaves[persistent=true]";
    private static final String PATH = "minecraft:cobblestone";
    private static final String[] WALLS = new String[]{"spruce_planks", "oak_planks", "dark_oak_planks", "spruce_planks", "oak_planks", "dark_oak_planks"};
    private static final String[] LOGS = new String[]{"spruce_log", "oak_log", "dark_oak_log", "spruce_log", "oak_log", "dark_oak_log"};
    private static final String[] GARLAND = new String[]{"minecraft:ochre_froglight[axis=y]", "minecraft:pearlescent_froglight[axis=y]", "minecraft:sea_lantern", "minecraft:verdant_froglight[axis=y]", "minecraft:redstone_lamp[lit=true]", "minecraft:shroomlight"};
    private static final String[] GIFTS = new String[]{"red_wool", "green_wool", "blue_wool", "white_wool", "yellow_wool", "purple_wool", "red_wool", "lime_wool"};

    NewYearLobby() {
        super(NewYearLobby.build());
    }

    @Override
    float[] frame(SceneShot shot, float seconds) {
        switch (shot) {
            case WORLDS: {
                return NewYearLobby.sway(NewYearLobby.eye(49.0f, 68.0f, 2.0f, TREE[0], 28.0f, TREE[1], 64.0f), seconds, 0.3f);
            }
            case SERVERS: {
                return NewYearLobby.sway(NewYearLobby.eye(54.0f, 70.0f, 4.0f, 76.0f, 19.0f, 36.0f, 60.0f), seconds, 0.3f);
            }
            case OPTIONS: {
                return NewYearLobby.sway(NewYearLobby.eye(41.0f, 75.0f, 3.0f, SNOWMAN[0], 18.0f, SNOWMAN[1], 60.0f), seconds, 0.3f);
            }
        }
        return NewYearLobby.sway(NewYearLobby.eye(EYE[0], EYE[1], 6.0f, 56.0f, 24.0f, 50.0f, 62.0f), seconds, 0.3f);
    }

    private static float[] eye(float x, float z, float above, float tx, float ty, float tz, float fov) {
        return NewYearLobby.shot(x, (float)NewYearLobby.ground((int)x, (int)z) + 1.0f + above, z, tx, ty, tz, fov);
    }

    @Override
    float[] intro() {
        return NewYearLobby.shot(EYE[0] + 6.0f, 50.0f, EYE[1] + 8.0f, PLAZA[0], 15.0f, PLAZA[1], 70.0f);
    }

    @Override
    float[] hub() {
        return new float[]{50.0f, 25.0f, 72.0f};
    }

    static float lake(int x, int z) {
        float edge = 8.0f * (0.85f + 0.3f * SceneNoise.fbm((float)x * 0.12f, 4.0f, (float)z * 0.12f));
        return CaveScene.distance(x, z, LAKE) - edge;
    }

    static int ground(int x, int z) {
        float away = NewYearLobby.lake(x, z);
        if (away < 0.0f) {
            return 11;
        }
        float rise = SeasonKit.smooth((CaveScene.distance(x, z, PLAZA) - 28.0f) / 22.0f);
        float hills = 15.0f + rise * (4.0f + 7.0f * SceneNoise.fbm((float)x * 0.05f, 2.0f, (float)z * 0.05f));
        float rim = Math.min(Math.min(x, 95 - x), Math.min(z, 95 - z));
        float blend = Math.min(1.0f, away / 4.0f);
        return Math.min(54, Math.round(14.0f + ((hills += 6.0f * Math.max(0.0f, 1.0f - rim / 16.0f)) - 14.0f) * blend));
    }

    static BlockScene build() {
        BlockSceneBuilder b = new BlockSceneBuilder(96, 64, 96);
        b.light("minecraft:lantern", 16758123);
        b.light("minecraft:glowstone", 16753724);
        b.light("minecraft:ochre_froglight", 16765024);
        b.light("minecraft:pearlescent_froglight", 16740544);
        b.light("minecraft:verdant_froglight", 7405456);
        b.light("minecraft:sea_lantern", 8440063);
        b.light("minecraft:redstone_lamp", 0xFF4848);
        b.light("minecraft:shroomlight", 16748608);
        b.light("minecraft:jack_o_lantern", 16752704);
        b.sway("minecraft:spruce_leaves", 0.08f);
        NewYearLobby.terrain(b);
        for (int i = 0; i < HOUSES.length; ++i) {
            NewYearLobby.house(b, HOUSES[i], i);
        }
        NewYearLobby.paths(b);
        NewYearLobby.bigSpruce(b);
        NewYearLobby.snowman(b);
        NewYearLobby.lamps(b);
        NewYearLobby.forest(b);
        NewYearLobby.drifts(b);
        BlockScene.Look look = new BlockScene.Look();
        look.openSky = true;
        look.ambient = new float[]{0.045f, 0.055f, 0.1f};
        look.skyLight = new float[]{0.16f, 0.2f, 0.36f};
        look.skyGradient = true;
        look.skyTop = 198688;
        look.skyHorizon = 2373226;
        look.fogColor = 1845842;
        look.sun = new float[]{0.5f, 0.19f, -0.84f};
        look.sunStrength = 0.12f;
        look.stars = 0.8f;
        look.clouds = 0.35f;
        look.fogStart = 34.0f;
        look.fogEnd = 128.0f;
        look.far = 260.0f;
        look.flicker = 0.04f;
        look.bloomThreshold = 0.5f;
        look.bloomStrength = 0.95f;
        look.vignette = 0.34f;
        return b.build(look);
    }

    private static void terrain(BlockSceneBuilder b) {
        for (int x = 0; x < 96; ++x) {
            for (int z = 0; z < 96; ++z) {
                int y;
                int top = NewYearLobby.ground(x, z);
                boolean bed = NewYearLobby.lake(x, z) < 0.0f;
                for (y = 0; y <= top; ++y) {
                    b.set(x, y, z, y < top - 6 ? "minecraft:stone" : (y < top - 3 ? "minecraft:dirt" : (bed ? "minecraft:gravel" : "minecraft:snow_block")));
                }
                if (!bed) continue;
                for (y = top + 1; y < 14; ++y) {
                    b.set(x, y, z, "minecraft:water");
                }
                b.set(x, 14, z, SceneNoise.unit(x, 5, z) < 0.12f ? "minecraft:packed_ice" : "minecraft:ice");
            }
        }
    }

    private static void paths(BlockSceneBuilder b) {
        for (int x = 0; x < 96; ++x) {
            for (int z = 0; z < 96; ++z) {
                float r = CaveScene.distance(x, z, PLAZA);
                if (!(r >= 10.0f) || !(r < 11.6f)) continue;
                NewYearLobby.pave(b, x, z);
            }
        }
        NewYearLobby.walk(b, EYE[0] - 6.0f, 95.0f);
    }

    private static void walk(BlockSceneBuilder b, float fromX, float fromZ) {
        float dx = PLAZA[0] - fromX;
        float dz = PLAZA[1] - fromZ;
        float length = (float)Math.sqrt(dx * dx + dz * dz);
        for (float t = 0.0f; t <= length - 10.0f; t += 0.4f) {
            float x = fromX + dx / length * t;
            float z = fromZ + dz / length * t;
            NewYearLobby.pave(b, Math.round(x), Math.round(z));
            NewYearLobby.pave(b, Math.round(x + dz / length), Math.round(z - dx / length));
        }
    }

    private static void pave(BlockSceneBuilder b, int x, int z) {
        if (x < 0 || z < 0 || x >= 96 || z >= 96 || NewYearLobby.lake(x, z) < 1.0f) {
            return;
        }
        int top = b.top(x, z);
        if (b.is(x, top, z, "minecraft:snow_block")) {
            b.set(x, top, z, SceneNoise.unit(x, 17, z) < 0.3f ? "minecraft:andesite" : PATH);
        }
    }

    private static void house(BlockSceneBuilder b, int[] h, int style) {
        int y;
        int x0 = h[0];
        int z0 = h[1];
        int w = h[2];
        int d = h[3];
        int level = b.top(x0 + w / 2, z0 + d / 2);
        SeasonKit.level(b, x0 - 2, z0 - 2, x0 + w + 1, z0 + d + 1, level, "minecraft:snow_block", "minecraft:dirt", level + 14);
        String wall = "minecraft:" + WALLS[style];
        int doorX = x0 + w / 2;
        for (int x = x0; x < x0 + w; ++x) {
            for (int z = z0; z < z0 + d; ++z) {
                boolean lit;
                boolean xe = x == x0 || x == x0 + w - 1;
                boolean ze = z == z0 || z == z0 + d - 1;
                b.set(x, level, z, "minecraft:spruce_planks");
                if (!xe && !ze) continue;
                for (int y2 = level + 1; y2 <= level + 4; ++y2) {
                    String state = xe && ze ? "minecraft:" + LOGS[style] + "[axis=y]" : (y2 == level + 1 ? "minecraft:stone_bricks" : wall);
                    b.set(x, y2, z, state);
                }
                boolean bl = lit = !(xe && ze || !NewYearLobby.window(x, z, x0, z0, w, d) || z == z0 + d - 1 && x == doorX);
                if (!lit) continue;
                b.set(x, level + 2, z, "minecraft:glowstone");
                b.set(x, level + 3, z, "minecraft:glowstone");
            }
        }
        b.set(doorX, level + 1, z0 + d - 1, "minecraft:spruce_door[facing=south,half=lower,hinge=left,open=false]");
        b.set(doorX, level + 2, z0 + d - 1, "minecraft:spruce_door[facing=south,half=upper,hinge=left,open=false]");
        b.set(doorX, level, z0 + d, "minecraft:stone_brick_slab");
        int j = 0;
        while (true) {
            int x;
            int zn = z0 - 1 + j;
            int zs = z0 + d - j;
            y = level + 5 + j;
            if (zn > zs) break;
            for (x = x0 - 1; x <= x0 + w; ++x) {
                b.set(x, y, zn, "minecraft:snow_block");
                b.set(x, y, zs, "minecraft:snow_block");
            }
            for (int z = zn + 1; z < zs; ++z) {
                for (int x2 = x0; x2 < x0 + w; ++x2) {
                    b.set(x2, y, z, wall);
                }
            }
            if (zn >= zs - 1) {
                for (x = x0 - 1; x <= x0 + w; ++x) {
                    b.set(x, y + 1, (zn + zs) / 2, "minecraft:snow[layers=4]");
                }
            }
            ++j;
        }
        int cx = x0 + w - 3;
        int cz = z0 + 2;
        int roof = level + 5 + Math.min(cz - (z0 - 1), z0 + d - cz);
        for (y = level + 1; y <= roof + 3; ++y) {
            b.set(cx, y, cz, "minecraft:bricks");
        }
        b.set(cx, roof + 4, cz, "minecraft:snow[layers=2]");
        for (int side = -1; side <= 1; side += 2) {
            int px = doorX + 2 * side;
            int pz = z0 + d + 1;
            int top = b.top(px, pz);
            b.set(px, top + 1, pz, "minecraft:spruce_fence");
            b.set(px, top + 2, pz, "minecraft:spruce_fence");
            b.set(px, top + 3, pz, "minecraft:lantern[hanging=false]");
        }
    }

    private static boolean window(int x, int z, int x0, int z0, int w, int d) {
        if (z == z0 || z == z0 + d - 1) {
            int rel = x - x0;
            return rel == 2 || rel == w - 3 || z == z0 && rel == w / 2;
        }
        return z - z0 == d / 2;
    }

    private static void bigSpruce(BlockSceneBuilder b) {
        int k;
        int x = (int)TREE[0];
        int z = (int)TREE[1];
        int level = b.top(x, z);
        int height = 24;
        for (int i = 0; i <= height; ++i) {
            b.set(x, level + 1 + i, z, "minecraft:spruce_log[axis=y]");
        }
        int[] radii = new int[height];
        for (k = 0; k < height; ++k) {
            int r = Math.round(1.0f + 7.0f * (float)k / ((float)height - 1.0f));
            radii[k] = k == 0 ? 0 : (k % 4 == 3 ? Math.max(1, r - 1) : r);
            int y = level + 1 + height + 1 - k;
            int rr = radii[k];
            for (int dx = -rr; dx <= rr; ++dx) {
                for (int dz = -rr; dz <= rr; ++dz) {
                    if (dx * dx + dz * dz > rr * rr + rr / 2 + 1 || rr == 0 && k > 0 || !b.place(x + dx, y, z + dz, LEAVES) || !(SceneNoise.unit(x + dx, y, z + dz) < 0.5f) || !b.air(x + dx, y + 1, z + dz) || k % 4 == 0) continue;
                    b.set(x + dx, y + 1, z + dz, "minecraft:snow[layers=1]");
                }
            }
        }
        for (k = 2; k < height - 1; ++k) {
            int y = level + 1 + height + 1 - k;
            for (int strand = 0; strand < 2; ++strand) {
                double angle = (double)k * 1.05 + (double)strand * Math.PI;
                int lx = x + (int)Math.round(Math.cos(angle) * (double)radii[k]);
                int lz = z + (int)Math.round(Math.sin(angle) * (double)radii[k]);
                b.set(lx, y, lz, GARLAND[(k + strand * 3) % GARLAND.length]);
            }
        }
        int top = level + height + 3;
        b.set(x, top, z, "minecraft:ochre_froglight[axis=y]");
        b.set(x, top + 1, z, "minecraft:ochre_froglight[axis=y]");
        b.set(x, top + 2, z, "minecraft:glowstone");
        b.set(x + 1, top + 1, z, "minecraft:glowstone");
        b.set(x - 1, top + 1, z, "minecraft:glowstone");
        b.set(x, top + 1, z + 1, "minecraft:glowstone");
        b.set(x, top + 1, z - 1, "minecraft:glowstone");
        NewYearLobby.gifts(b, x, z, radii[height - 1] + 1);
    }

    private static void gifts(BlockSceneBuilder b, int x, int z, int radius) {
        for (int i = 0; i < GIFTS.length; ++i) {
            int gz;
            int gy;
            double angle = 0.35 + (double)i * 0.32;
            int gx = x + (int)Math.round(Math.cos(angle) * (double)radius);
            if (!b.air(gx, (gy = NewYearLobby.ground(gx, gz = z + (int)Math.round(Math.sin(angle) * (double)radius))) + 1, gz)) continue;
            b.set(gx, gy + 1, gz, "minecraft:" + GIFTS[i]);
            if (i % 3 != 0 || !b.air(gx, gy + 2, gz)) continue;
            b.set(gx, gy + 2, gz, "minecraft:" + GIFTS[(i + 3) % GIFTS.length]);
        }
    }

    private static void snowman(BlockSceneBuilder b) {
        int cx = (int)SNOWMAN[0];
        int cz = (int)SNOWMAN[1];
        int level = b.top(cx, cz);
        b.set(cx, level + 1, cz, "minecraft:snow_block");
        b.set(cx, level + 2, cz, "minecraft:snow_block");
        b.set(cx, level + 3, cz, "minecraft:jack_o_lantern[facing=south]");
        b.set(cx + 2, level + 1, cz + 1, "minecraft:spruce_fence");
        b.set(cx + 2, level + 2, cz + 1, "minecraft:spruce_fence");
        b.set(cx + 2, level + 3, cz + 1, "minecraft:lantern[hanging=false]");
    }

    private static void lamps(BlockSceneBuilder b) {
        for (int[] lamp : LAMPS) {
            int top = b.top(lamp[0], lamp[1]);
            b.set(lamp[0], top + 1, lamp[1], "minecraft:spruce_fence");
            b.set(lamp[0], top + 2, lamp[1], "minecraft:spruce_fence");
            b.set(lamp[0], top + 3, lamp[1], "minecraft:lantern[hanging=false]");
        }
    }

    private static void forest(BlockSceneBuilder b) {
        for (int x = 6; x < 90; ++x) {
            for (int z = 6; z < 90; ++z) {
                int top;
                float chance;
                float r = CaveScene.distance(x, z, PLAZA);
                float f = r < 30.0f ? 0.004f : (chance = r < 38.0f ? 0.02f : 0.045f);
                if (SceneNoise.unit(x * 11, 71, z * 7) > chance || NewYearLobby.lake(x, z) < 4.0f || NewYearLobby.reserved(x, z) || !b.is(x, top = b.top(x, z), z, "minecraft:snow_block") || !NewYearLobby.clear(b, x, top, z)) continue;
                NewYearLobby.spruce(b, x, top + 1, z, 7 + (int)(SceneNoise.unit(x, 72, z) * 6.0f));
            }
        }
    }

    private static boolean clear(BlockSceneBuilder b, int x, int top, int z) {
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dz = -3; dz <= 3; ++dz) {
                for (int y = top + 1; y <= top + 3; ++y) {
                    if (!b.is(x + dx, y, z + dz, "minecraft:spruce_log")) continue;
                    return false;
                }
            }
        }
        return true;
    }

    private static boolean reserved(int x, int z) {
        for (int[] house : HOUSES) {
            if (!SeasonKit.inBox(x, z, house, 4)) continue;
            return true;
        }
        return CaveScene.distance(x, z, TREE) < 12.0f || CaveScene.distance(x, z, PLAZA) < 15.0f || (float)z > PLAZA[1] + 4.0f && Math.abs((float)x - PLAZA[0] - 4.0f) < 36.0f;
    }

    private static void spruce(BlockSceneBuilder b, int x, int y, int z, int height) {
        for (int i = 0; i <= height; ++i) {
            b.set(x, y + i, z, "minecraft:spruce_log[axis=y]");
        }
        int[] tiers = new int[]{0, 1, 2, 1, 2, 3, 2, 3, 4, 3, 4, 4};
        for (int k = 0; k < tiers.length && k < height; ++k) {
            int radius = tiers[k];
            int level = y + height + 1 - k;
            for (int dx = -radius; dx <= radius; ++dx) {
                for (int dz = -radius; dz <= radius; ++dz) {
                    if (dx * dx + dz * dz > radius * radius + 1 || radius == 0 && k > 0 || !b.place(x + dx, level, z + dz, LEAVES) || !(SceneNoise.unit(x + dx, level, z + dz) < 0.55f) || !b.air(x + dx, level + 1, z + dz)) continue;
                    b.set(x + dx, level + 1, z + dz, "minecraft:snow[layers=1]");
                }
            }
        }
    }

    private static void drifts(BlockSceneBuilder b) {
        int[] depth = new int[]{6, 4, 2};
        for (int x = 1; x < 95; ++x) {
            for (int z = 1; z < 95; ++z) {
                int near;
                int top = b.top(x, z);
                if (!b.is(x, top, z, "minecraft:snow_block") || !b.air(x, top + 1, z) || NewYearLobby.yard(x, z) || NewYearLobby.covered(b, x, top, z) || (near = NewYearLobby.shelter(b, x, top, z)) <= 0) continue;
                int layers = depth[near - 1] - (SceneNoise.unit(x, 81, z) < 0.4f ? 1 : 0);
                b.set(x, top + 1, z, "minecraft:snow[layers=" + layers + "]");
            }
        }
    }

    private static int shelter(BlockSceneBuilder b, int x, int top, int z) {
        for (int ring = 1; ring <= 3; ++ring) {
            for (int dx = -ring; dx <= ring; ++dx) {
                for (int dz = -ring; dz <= ring; ++dz) {
                    String state;
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != ring || (state = b.get(x + dx, top + 1, z + dz)) == null || !state.contains("planks") && !state.contains("_log") && !state.contains("brick")) continue;
                    return ring;
                }
            }
        }
        return 0;
    }

    private static boolean covered(BlockSceneBuilder b, int x, int top, int z) {
        for (int y = top + 2; y < Math.min(64, top + 12); ++y) {
            String state = b.get(x, y, z);
            if (state == null || !state.contains("leaves")) continue;
            return true;
        }
        return false;
    }

    private static boolean yard(int x, int z) {
        for (int[] house : HOUSES) {
            int doorX = house[0] + house[2] / 2;
            int doorZ = house[1] + house[3];
            if (Math.abs(x - doorX) > 2 || z < doorZ - 1 || z > doorZ + 2) continue;
            return true;
        }
        return CaveScene.distance(x, z, PLAZA) < 11.6f;
    }
}

