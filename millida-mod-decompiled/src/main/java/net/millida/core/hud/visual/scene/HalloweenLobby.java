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

final class HalloweenLobby
extends Lobby {
    static final int SX = 96;
    static final int SY = 64;
    static final int SZ = 96;
    static final int BASE = 15;
    static final float[] CENTER = new float[]{48.0f, 50.0f};
    static final float[] HILL = new float[]{20.0f, 72.0f};
    static final float ORBIT = 20.0f;
    static final int[] YARD = new int[]{8, 64, 32, 80};
    static final int[] FIELD = new int[]{62, 64, 88, 84};
    static final int[] MAUSOLEUM = new int[]{14, 66, 7, 6};
    static final int GATE = 20;
    private static final float RING = SeasonKit.ring(HalloweenLobby::ground, CENTER, 20.0f);
    private static final float SWAY = 0.3f;
    private static final float[][] HEROES = new float[][]{{40.0f, 86.0f}, {84.0f, 48.0f}, {12.0f, 40.0f}};
    private static final float[][] EYES = new float[][]{{36.0f, 54.0f}, {54.0f, 60.0f}, {52.0f, 72.0f}};
    private static final String JACK = "minecraft:jack_o_lantern[facing=";

    HalloweenLobby() {
        super(HalloweenLobby.build());
    }

    @Override
    float[] frame(SceneShot shot, float seconds) {
        switch (shot) {
            case WORLDS: {
                return HalloweenLobby.sway(HalloweenLobby.eye(EYES[0], 3.5f, 16.0f, (float)HalloweenLobby.ground(16, 68) + 4.0f, 68.0f, 58.0f), seconds, 0.3f);
            }
            case SERVERS: {
                return HalloweenLobby.sway(HalloweenLobby.eye(EYES[1], 4.0f, 74.0f, (float)HalloweenLobby.ground(74, 74) + 2.0f, 74.0f, 58.0f), seconds, 0.3f);
            }
            case OPTIONS: {
                return HalloweenLobby.sway(HalloweenLobby.eye(EYES[2], 3.0f, HEROES[0][0], (float)HalloweenLobby.ground((int)HEROES[0][0], (int)HEROES[0][1]) + 5.0f, HEROES[0][1], 60.0f), seconds, 0.3f);
            }
        }
        return HalloweenLobby.orbit(CENTER[0], RING, CENTER[1], 20.0f, 8.0f + (float)Math.sin(seconds * 0.12f) * 0.4f, 3.6f + seconds * 0.025f, 2.0f, 64.0f);
    }

    private static float[] eye(float[] at, float above, float tx, float ty, float tz, float fov) {
        return HalloweenLobby.shot(at[0], (float)HalloweenLobby.ground((int)at[0], (int)at[1]) + 1.0f + above, at[1], tx, ty, tz, fov);
    }

    @Override
    float[] intro() {
        return HalloweenLobby.shot(CENTER[0], 52.0f, CENTER[1] + 42.0f, CENTER[0], 15.0f, CENTER[1], 70.0f);
    }

    @Override
    float[] hub() {
        return new float[]{CENTER[0], 62.0f, CENTER[1]};
    }

    static int ground(int x, int z) {
        float rim = Math.min(Math.min(x, 95 - x), Math.min(z, 95 - z));
        float hill = 3.8f * SeasonKit.smooth(1.0f - CaveScene.distance(x, z, HILL) / 15.0f);
        float h = 15.0f + 4.0f * SceneNoise.fbm((float)x * 0.05f, 3.0f, (float)z * 0.05f) + 10.0f * Math.max(0.0f, 1.0f - rim / 20.0f) + hill;
        return Math.min(54, (int)h);
    }

    static BlockScene build() {
        BlockSceneBuilder b = new BlockSceneBuilder(96, 64, 96);
        b.light("minecraft:jack_o_lantern", 16751152);
        b.light("minecraft:lantern", 16758123);
        b.light("minecraft:red_candle", 16740416);
        b.sway("minecraft:short_grass", 0.4f);
        b.sway("minecraft:tall_grass", 0.4f);
        b.sway("minecraft:fern", 0.3f);
        HalloweenLobby.terrain(b);
        HalloweenLobby.graveyard(b);
        HalloweenLobby.mausoleum(b);
        HalloweenLobby.field(b);
        HalloweenLobby.forest(b);
        HalloweenLobby.scatter(b);
        BlockScene.Look look = new BlockScene.Look();
        look.openSky = true;
        look.ambient = new float[]{0.17f, 0.13f, 0.27f};
        look.skyLight = new float[]{0.36f, 0.32f, 0.6f};
        look.skyGradient = true;
        look.skyTop = 525596;
        look.skyHorizon = 8734096;
        look.fogColor = 5057387;
        look.sun = new float[]{-0.6f, 0.2f, -0.77f};
        look.sunStrength = 0.35f;
        look.stars = 1.0f;
        look.clouds = 0.25f;
        look.fogStart = 12.0f;
        look.fogEnd = 100.0f;
        look.far = 240.0f;
        look.flicker = 0.08f;
        look.bloomThreshold = 0.5f;
        look.bloomStrength = 0.9f;
        look.vignette = 0.45f;
        BlockScene scene = b.build(look);
        SeasonKit.tints(scene, (x, z) -> SeasonKit.mix(5204524, 6974004, SceneNoise.fbm((float)x * 0.07f, 1.0f, (float)z * 0.07f)), null, null);
        return scene;
    }

    private static void terrain(BlockSceneBuilder b) {
        for (int x = 0; x < 96; ++x) {
            for (int z = 0; z < 96; ++z) {
                int top = HalloweenLobby.ground(x, z);
                float patch = SceneNoise.fbm((float)x * 0.11f, 8.0f, (float)z * 0.11f);
                String surface = patch > 0.64f ? "minecraft:coarse_dirt" : (patch < 0.3f ? "minecraft:podzol" : "minecraft:grass_block");
                for (int y = 0; y <= top; ++y) {
                    b.set(x, y, z, y < top - 5 ? "minecraft:stone" : (y < top - 2 ? "minecraft:dirt" : surface));
                }
            }
        }
    }

    private static boolean[][] ring(int[] r, int gate) {
        boolean[][] cells = new boolean[r[2] - r[0] + 1][r[3] - r[1] + 1];
        for (int x = r[0]; x <= r[2]; ++x) {
            for (int z = r[1]; z <= r[3]; ++z) {
                boolean edge = x == r[0] || x == r[2] || z == r[1] || z == r[3];
                boolean opening = z == r[3] && (x == gate || x == gate + 1 || x == gate + 2);
                cells[x - r[0]][z - r[1]] = edge && !opening;
            }
        }
        return cells;
    }

    private static void graveyard(BlockSceneBuilder b) {
        SeasonKit.fence(b, "dark_oak_fence", HalloweenLobby.ring(YARD, 20), YARD[0], YARD[1]);
        int[][] posts = new int[][]{{YARD[0], YARD[1]}, {YARD[2], YARD[1]}, {YARD[0], YARD[3]}, {YARD[2], YARD[3]}, {19, YARD[3]}, {23, YARD[3]}};
        for (int i = 0; i < posts.length; ++i) {
            int top = b.top(posts[i][0], posts[i][1]);
            b.set(posts[i][0], top + 1, posts[i][1], i < 4 ? "minecraft:dark_oak_fence" : "minecraft:stone_bricks");
            if (i >= 4) {
                b.set(posts[i][0], top + 2, posts[i][1], "minecraft:stone_bricks");
            }
            b.set(posts[i][0], top + (i < 4 ? 2 : 3), posts[i][1], "minecraft:jack_o_lantern[facing=south]");
        }
        for (int x = YARD[0] + 2; x < YARD[2] - 1; x += 3) {
            for (int z = YARD[1] + 2; z < YARD[3] - 1; z += 3) {
                boolean path;
                int gx = x + (int)(SceneNoise.unit(x, 3, z) * 3.0f) - 1;
                int gz = z + (int)(SceneNoise.unit(x, 4, z) * 3.0f) - 1;
                boolean bl = path = gx >= 19 && gx <= 23;
                if (path || SeasonKit.inBox(gx, gz, MAUSOLEUM, 2) || SceneNoise.unit(x, 5, z) < 0.18f) continue;
                HalloweenLobby.grave(b, gx, gz, (int)(SceneNoise.unit(x, 6, z) * 4.0f));
            }
        }
    }

    private static void grave(BlockSceneBuilder b, int x, int z, int kind) {
        int y = b.top(x, z) + 1;
        b.set(x, y - 1, z + 1, "minecraft:coarse_dirt");
        switch (kind) {
            case 0: {
                b.fill(x, y, z, x, y + 1, z, "minecraft:stone_bricks");
                b.set(x, y + 2, z, "minecraft:stone_brick_slab");
                break;
            }
            case 1: {
                b.fill(x, y, z, x + 1, y + 2, z, "minecraft:deepslate_bricks");
                b.set(x, y + 3, z, "minecraft:deepslate_brick_slab");
                b.set(x + 1, y + 3, z, "minecraft:deepslate_brick_slab");
                b.set(x + 1, y - 1, z + 1, "minecraft:coarse_dirt");
                break;
            }
            case 2: {
                b.fill(x, y, z, x, y + 2, z, "minecraft:mossy_cobblestone");
                b.set(x - 1, y + 1, z, "minecraft:mossy_cobblestone");
                b.set(x + 1, y + 1, z, "minecraft:mossy_cobblestone");
                break;
            }
            default: {
                b.fill(x, y, z, x, y + 2, z, "minecraft:cobbled_deepslate");
                b.set(x, y + 3, z, "minecraft:cobbled_deepslate_slab");
                b.set(x, y, z + 1, "minecraft:red_candle[candles=3,lit=true]");
            }
        }
        if (SceneNoise.unit(x, 7, z) < 0.25f) {
            b.set(x - 1, y, z, "minecraft:cobweb");
        }
    }

    private static void mausoleum(BlockSceneBuilder b) {
        int y;
        int x0 = MAUSOLEUM[0];
        int z0 = MAUSOLEUM[1];
        int w = MAUSOLEUM[2];
        int d = MAUSOLEUM[3];
        int level = b.top(x0 + w / 2, z0 + d / 2);
        SeasonKit.level(b, x0 - 1, z0 - 1, x0 + w, z0 + d, level, "minecraft:stone_bricks", "minecraft:dirt", level + 12);
        int door = x0 + w / 2;
        for (int x = x0; x < x0 + w; ++x) {
            for (int z = z0; z < z0 + d; ++z) {
                boolean edge = x == x0 || x == x0 + w - 1 || z == z0 || z == z0 + d - 1;
                b.set(x, level, z, "minecraft:stone_bricks");
                if (!edge) continue;
                for (y = level + 1; y <= level + 5; ++y) {
                    boolean opening;
                    float roll = SceneNoise.unit(x, y, z);
                    boolean bl = opening = z == z0 + d - 1 && Math.abs(x - door) <= 0 && y <= level + 3;
                    b.set(x, y, z, opening ? "minecraft:air" : (roll < 0.4f ? "minecraft:mossy_stone_bricks" : (roll < 0.6f ? "minecraft:mossy_cobblestone" : "minecraft:stone_bricks")));
                }
            }
        }
        b.set(door, level + 1, z0 + d - 2, "minecraft:jack_o_lantern[facing=south]");
        int j = 0;
        while (true) {
            int zn = z0 - 1 + j;
            int zs = z0 + d - j;
            y = level + 6 + j;
            if (zn > zs) break;
            for (int x = x0 - 1; x <= x0 + w; ++x) {
                b.set(x, y, zn, "minecraft:stone_bricks");
                b.set(x, y, zs, "minecraft:stone_bricks");
            }
            for (int z = zn + 1; z < zs; ++z) {
                for (int x = x0; x < x0 + w; ++x) {
                    b.set(x, y, z, "minecraft:cobblestone");
                }
            }
            ++j;
        }
        b.set(door - 2, level + 1, z0 + d, "minecraft:stone_brick_wall");
        b.set(door + 2, level + 1, z0 + d, "minecraft:stone_brick_wall");
        b.set(door - 2, level + 2, z0 + d, "minecraft:jack_o_lantern[facing=south]");
        b.set(door + 2, level + 2, z0 + d, "minecraft:jack_o_lantern[facing=south]");
        b.set(door, level, z0 + d, "minecraft:stone_brick_slab");
        b.set(door + 1, level + 5, z0 + d - 1, "minecraft:cobweb");
    }

    private static void field(BlockSceneBuilder b) {
        int top;
        for (int x = FIELD[0]; x <= FIELD[2]; ++x) {
            for (int z = FIELD[1]; z <= FIELD[3]; ++z) {
                top = b.top(x, z);
                boolean furrow = z % 3 == 2;
                b.set(x, top, z, furrow ? "minecraft:coarse_dirt" : "minecraft:farmland[moisture=7]");
                if (furrow || z == FIELD[3]) continue;
                float roll = SceneNoise.unit(x, 20, z);
                if (roll < 0.26f) {
                    float kind = SceneNoise.unit(x, 21, z);
                    String face = SeasonKit.FACES[(int)(SceneNoise.unit(x, 22, z) * 4.0f) % 4];
                    b.set(x, top + 1, z, kind < 0.22f ? JACK + face + "]" : (kind < 0.4f ? "minecraft:carved_pumpkin[facing=" + face + "]" : "minecraft:pumpkin"));
                    continue;
                }
                if (!(roll < 0.29f)) continue;
                b.set(x, top + 1, z, "minecraft:hay_block[axis=" + (x % 2 == 0 ? "x" : "z") + "]");
            }
        }
        boolean[][] wall = new boolean[FIELD[2] - FIELD[0] + 1][1];
        for (int i = 0; i < wall.length; ++i) {
            wall[i][0] = true;
        }
        SeasonKit.fence(b, "dark_oak_fence", wall, FIELD[0], FIELD[3] + 1);
        for (int x = FIELD[0] + 5; x < FIELD[2]; x += 7) {
            top = b.top(x, FIELD[3] + 1);
            b.set(x, top + 1, FIELD[3] + 1, "minecraft:jack_o_lantern[facing=south]");
        }
        int sx = 74;
        int sz = 72;
        int top2 = b.top(sx, sz);
        for (int y = 1; y <= 3; ++y) {
            b.set(sx, top2 + y, sz, "minecraft:dark_oak_fence");
        }
        b.set(sx, top2 + 2, sz, "minecraft:hay_block[axis=y]");
        b.set(sx - 1, top2 + 3, sz, "minecraft:hay_block[axis=x]");
        b.set(sx + 1, top2 + 3, sz, "minecraft:hay_block[axis=x]");
        b.set(sx, top2 + 4, sz, "minecraft:carved_pumpkin[facing=south]");
        for (int i = 0; i < 6; ++i) {
            int px = 59 + i % 3;
            int pz = 80 + i / 3;
            int ptop = b.top(px, pz);
            b.set(px, ptop + 1, pz, i % 2 == 0 ? "minecraft:jack_o_lantern[facing=south]" : "minecraft:pumpkin");
            if (i != 1) continue;
            b.set(px, ptop + 2, pz, "minecraft:jack_o_lantern[facing=south]");
        }
    }

    private static void forest(BlockSceneBuilder b) {
        for (float[] hero : HEROES) {
            HalloweenLobby.deadTree(b, (int)hero[0], (int)hero[1], 12, true);
        }
        for (int x = 5; x < 91; ++x) {
            for (int z = 5; z < 91; ++z) {
                float away = CaveScene.distance(x, z, CENTER);
                if (SceneNoise.unit(x * 13, 31, z * 5) > 0.003f + 0.011f * Math.min(1.0f, away / 50.0f) || HalloweenLobby.reserved(x, z)) continue;
                HalloweenLobby.deadTree(b, x, z, 7 + (int)(SceneNoise.unit(x, 32, z) * 5.0f), false);
            }
        }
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
        return CaveScene.distance(x, z, CENTER) < 9.0f || Math.abs(CaveScene.distance(x, z, CENTER) - 20.0f) < 9.0f || SeasonKit.inBox(x, z, new int[]{YARD[0], YARD[1], YARD[2] - YARD[0] + 1, YARD[3] - YARD[1] + 1}, 4) || SeasonKit.inBox(x, z, new int[]{FIELD[0], FIELD[1], FIELD[2] - FIELD[0] + 1, FIELD[3] - FIELD[1] + 3}, 4);
    }

    private static void deadTree(BlockSceneBuilder b, int x, int z, int height, boolean hero) {
        int y = HalloweenLobby.ground(x, z) + 1;
        for (int i = 0; i < height; ++i) {
            b.set(x, y + i, z, "minecraft:dark_oak_log[axis=y]");
            if (!hero || i >= 3) continue;
            b.set(x + 1, y + i, z, "minecraft:dark_oak_log[axis=y]");
        }
        int arms = hero ? 5 : 3;
        for (int a = 0; a < arms; ++a) {
            double angle = (double)SceneNoise.unit(x, a, z) * 6.28 + (double)a * 2.1;
            int dx = (int)Math.signum(Math.round(Math.cos(angle) * 1.4));
            int dz = (int)Math.signum(Math.round(Math.sin(angle) * 1.4));
            if (dx == 0 && dz == 0) {
                dx = 1;
            }
            int bx = x;
            int bz = z;
            int by = y + height - 2 - a;
            int length = 3 + (hero ? 2 : 0) + a % 2;
            for (int s = 0; s < length; ++s) {
                bx += dx;
                bz += dz;
                if (s % 2 == 1) {
                    ++by;
                }
                b.place(bx, by, bz, "minecraft:dark_oak_log[axis=" + (dx != 0 ? (char)'x' : 'z') + "]");
                if (s != length - 1) continue;
                b.place(bx, by + 1, bz, "minecraft:dark_oak_log[axis=y]");
            }
            if (a != 1) continue;
            b.place(x + dx, y + height - 3, z, "minecraft:cobweb");
        }
    }

    private static void scatter(BlockSceneBuilder b) {
        for (int x = 1; x < 95; ++x) {
            for (int z = 1; z < 95; ++z) {
                int top = HalloweenLobby.ground(x, z);
                if (!b.is(x, top, z, "minecraft:grass_block") && !b.is(x, top, z, "minecraft:podzol") || !b.air(x, top + 1, z)) continue;
                float roll = SceneNoise.unit(x, 101, z);
                if (roll < 0.1f) {
                    b.set(x, top + 1, z, "minecraft:short_grass");
                    continue;
                }
                if (roll < 0.13f) {
                    b.set(x, top + 1, z, "minecraft:dead_bush");
                    continue;
                }
                if (roll < 0.16f) {
                    b.set(x, top + 1, z, "minecraft:fern");
                    continue;
                }
                if (roll < 0.17f) {
                    b.set(x, top + 1, z, "minecraft:red_mushroom");
                    continue;
                }
                if (!(roll < 0.1725f) || SeasonKit.near(x, z, CENTER[0], CENTER[1], 12.0f)) continue;
                b.set(x, top + 1, z, "minecraft:jack_o_lantern[facing=south]");
            }
        }
    }
}

