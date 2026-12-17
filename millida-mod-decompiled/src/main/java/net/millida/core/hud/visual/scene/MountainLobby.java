/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.BlockSceneBuilder;
import net.millida.core.hud.visual.scene.CaveScene;
import net.millida.core.hud.visual.scene.Dirs;
import net.millida.core.hud.visual.scene.Lobby;
import net.millida.core.hud.visual.scene.SceneNoise;
import net.millida.core.hud.visual.scene.SceneShot;

final class MountainLobby
extends Lobby {
    static final int SX = 112;
    static final int SY = 96;
    static final int SZ = 112;
    static final float[] PEAK = new float[]{60.0f, 38.0f};
    static final float[] LAKE = new float[]{38.0f, 66.0f};
    static final float LAKE_RADIUS = 7.5f;
    static final int LAKE_Y = 36;
    static final int CLIFF = 15;
    static final int[] FALL = new int[]{38, 57};
    static final float[] CABIN = new float[]{66.0f, 92.0f};
    static final float[] TOWER = new float[]{88.0f, 64.0f};
    static final int TOWER_HEIGHT = 13;
    static final int SNOW_LINE = 66;
    static final int TREE_LINE = 46;
    private static final float SWAY = 0.35f;
    private final int cabinFloor;
    private final int towerTop;

    MountainLobby() {
        this(new int[2]);
    }

    private MountainLobby(int[] marks) {
        super(MountainLobby.build(marks));
        this.cabinFloor = marks[0];
        this.towerTop = marks[1];
    }

    @Override
    float[] frame(SceneShot shot, float seconds) {
        switch (shot) {
            case WORLDS: {
                return MountainLobby.sway(MountainLobby.shot(CABIN[0] + 13.5f, (float)this.cabinFloor + 6.0f, CABIN[1] + 12.5f, CABIN[0] + 0.5f, (float)this.cabinFloor + 2.2f, CABIN[1] + 0.5f, 55.0f), seconds, 0.35f);
            }
            case SERVERS: {
                return MountainLobby.sway(MountainLobby.shot(TOWER[0] - 13.0f, (float)this.towerTop - 6.0f, TOWER[1] + 16.0f, TOWER[0] + 0.5f, (float)this.towerTop - 2.0f, TOWER[1] + 0.5f, 54.0f), seconds, 0.35f);
            }
            case OPTIONS: {
                return MountainLobby.sway(MountainLobby.shot(LAKE[0] + 9.0f, 42.0f, LAKE[1] + 13.0f, (float)FALL[0] + 0.5f, 42.0f, (float)FALL[1] + 0.5f, 58.0f), seconds, 0.35f);
            }
        }
        float angle = 0.25f * (float)Math.sin(seconds * 0.03f);
        return MountainLobby.shot(PEAK[0] + (float)Math.sin(angle) * 50.0f, 72.0f + (float)Math.sin(seconds * 0.11f) * 0.6f, PEAK[1] + (float)Math.cos(angle) * 50.0f, PEAK[0], 56.0f, PEAK[1], 62.0f);
    }

    @Override
    float[] intro() {
        return MountainLobby.shot(PEAK[0], 90.0f, PEAK[1] + 72.0f, PEAK[0], 52.0f, PEAK[1], 70.0f);
    }

    @Override
    float[] hub() {
        return new float[]{64.0f, 74.0f, 80.0f};
    }

    static float height(int x, int z) {
        float px = ((float)x - PEAK[0]) / 24.0f;
        float pz = ((float)z - PEAK[1]) / 20.0f;
        float peak = 62.0f * (float)Math.exp(-(px * px + pz * pz));
        float sx = ((float)x - 26.0f) / 18.0f;
        float sz = ((float)z - 30.0f) / 16.0f;
        float shoulder = 38.0f * (float)Math.exp(-(sx * sx + sz * sz));
        float tx = ((float)x - TOWER[0]) / 9.0f;
        float tz = ((float)z - TOWER[1]) / 9.0f;
        float spur = 22.0f * (float)Math.exp(-(tx * tx + tz * tz));
        float ridge = 15.0f * (SceneNoise.fbm((float)x * 0.05f, 0.5f, (float)z * 0.05f) - 0.5f) * (0.4f + Math.min(1.0f, (peak + shoulder) / 30.0f));
        float base = 24.0f + 6.0f * SceneNoise.fbm((float)x * 0.03f + 11.0f, 1.0f, (float)z * 0.03f);
        float edge = Math.min(Math.min(x, 111 - x), Math.min(z, 111 - z));
        float fall = Math.max(0.0f, Math.min(1.0f, edge / 12.0f));
        float ground = Math.max(base, base + Math.max(peak, Math.max(shoulder, spur))) + ridge;
        return 12.0f + (ground - 12.0f) * fall;
    }

    static BlockScene build(int[] marks) {
        BlockSceneBuilder b = new BlockSceneBuilder(112, 96, 112);
        b.light("minecraft:lantern", 16758123);
        b.light("minecraft:campfire", 16754784);
        b.light("minecraft:glowstone", 16767392);
        b.sway("minecraft:spruce_leaves", 0.12f);
        b.sway("minecraft:short_grass", 0.45f);
        b.sway("minecraft:fern", 0.45f);
        int[][] tops = new int[112][112];
        for (int x = 0; x < 112; ++x) {
            for (int z = 0; z < 112; ++z) {
                tops[x][z] = Math.min(94, (int)MountainLobby.height(x, z));
            }
        }
        MountainLobby.shapeLake(tops);
        marks[0] = MountainLobby.flatten(tops, CABIN, 6, -1);
        MountainLobby.terrain(b, tops);
        MountainLobby.lake(b, tops);
        MountainLobby.trees(b, tops);
        MountainLobby.cabin(b, marks[0]);
        marks[1] = MountainLobby.tower(b, tops);
        BlockScene.Look look = new BlockScene.Look();
        look.openSky = true;
        look.ambient = new float[]{0.22f, 0.23f, 0.28f};
        look.skyLight = new float[]{1.05f, 0.9f, 0.78f};
        look.skyGradient = true;
        look.skyTop = 3959984;
        look.skyHorizon = 16756858;
        look.fogColor = 13226982;
        look.sun = new float[]{0.86f, 0.14f, -0.3f};
        look.sunStrength = 1.0f;
        look.clouds = 1.0f;
        look.fogStart = 45.0f;
        look.fogEnd = 175.0f;
        look.far = 320.0f;
        look.flicker = 0.04f;
        look.bloomThreshold = 0.72f;
        look.bloomStrength = 0.55f;
        look.vignette = 0.3f;
        return b.build(look);
    }

    private static void shapeLake(int[][] tops) {
        for (int x = 0; x < 112; ++x) {
            for (int z = 0; z < 112; ++z) {
                float mz;
                float mx;
                float mesa;
                float d = CaveScene.distance(x, z, LAKE);
                if (d < 12.5f) {
                    float blend = Math.max(0.0f, (d - 7.5f) / 5.0f);
                    tops[x][z] = Math.round(36.0f + (float)(tops[x][z] - 36) * blend * blend);
                    if (d < 8.5f) {
                        tops[x][z] = 36;
                    }
                }
                if (!((mesa = (mx = ((float)x + 0.5f - (float)FALL[0]) / 13.0f) * mx + (mz = ((float)z + 0.5f - ((float)FALL[1] - 12.0f)) / 14.0f) * mz + (SceneNoise.fbm((float)x * 0.2f, 8.0f, (float)z * 0.2f) - 0.5f) * 0.5f) < 1.0f) || z >= FALL[1]) continue;
                int cap = 51 + (Math.abs(x - FALL[0]) > 1 ? 1 : 0);
                tops[x][z] = Math.max(tops[x][z], z >= FALL[1] - 6 && Math.abs(x - FALL[0]) <= 1 ? cap : cap - (int)Math.max(0.0f, (mesa - 0.2f) * 28.0f));
            }
        }
    }

    private static int flatten(int[][] tops, float[] center, int radius, int fixed) {
        int cx = (int)center[0];
        int cz = (int)center[1];
        int level = fixed >= 0 ? fixed : tops[cx][cz];
        for (int x = cx - radius - 3; x <= cx + radius + 3; ++x) {
            for (int z = cz - radius - 3; z <= cz + radius + 3; ++z) {
                if (x < 0 || z < 0 || x >= 112 || z >= 112) continue;
                float d = CaveScene.distance(x, z, center);
                if (d <= (float)radius) {
                    tops[x][z] = level;
                    continue;
                }
                if (!(d <= (float)(radius + 3))) continue;
                float blend = (d - (float)radius) / 3.0f;
                tops[x][z] = Math.round((float)level + (float)(tops[x][z] - level) * blend);
            }
        }
        return level + 1;
    }

    private static void terrain(BlockSceneBuilder b, int[][] tops) {
        for (int x = 0; x < 112; ++x) {
            for (int z = 0; z < 112; ++z) {
                int top = tops[x][z];
                int slope = 0;
                for (int dir : Dirs.SIDES) {
                    int nx = Math.max(0, Math.min(111, x + Dirs.DX[dir]));
                    int nz = Math.max(0, Math.min(111, z + Dirs.DZ[dir]));
                    slope = Math.max(slope, Math.abs(tops[nx][nz] - top));
                }
                float jitter = SceneNoise.fbm((float)x * 0.2f, 3.0f, (float)z * 0.2f) * 8.0f - 4.0f;
                for (int y = 0; y <= top; ++y) {
                    String state = MountainLobby.rock(x, y, z);
                    int depthBelow = top - y;
                    if ((float)top + jitter >= 66.0f && slope <= 3 && depthBelow <= 1) {
                        state = "minecraft:snow_block";
                    } else if ((float)top + jitter < 46.0f && slope <= 2 && depthBelow == 0) {
                        state = "minecraft:grass_block";
                    } else if ((float)top + jitter < 46.0f && slope <= 2 && depthBelow <= 3) {
                        state = "minecraft:dirt";
                    } else if (depthBelow == 0 && slope <= 2 && SceneNoise.unit(x, 5, z) < 0.18f) {
                        state = "minecraft:gravel";
                    }
                    b.set(x, y, z, state);
                }
                if ((float)top + jitter >= 60.0f && slope <= 2 && (float)top + jitter < 96.0f && !b.is(x, top, z, "minecraft:snow_block")) {
                    b.place(x, top + 1, z, "minecraft:snow[layers=" + (1 + (int)(SceneNoise.unit(x, 6, z) * 3.0f)) + "]");
                    continue;
                }
                if (!b.is(x, top, z, "minecraft:grass_block")) continue;
                float roll = SceneNoise.unit(x, 7, z);
                if (roll < 0.12f) {
                    b.place(x, top + 1, z, "minecraft:short_grass");
                    continue;
                }
                if (!(roll < 0.17f)) continue;
                b.place(x, top + 1, z, "minecraft:fern");
            }
        }
    }

    private static String rock(int x, int y, int z) {
        float vein = SceneNoise.fbm((float)x * 0.12f, (float)y * 0.12f, (float)z * 0.12f);
        return vein > 0.66f ? "minecraft:andesite" : (vein < 0.3f ? "minecraft:tuff" : "minecraft:stone");
    }

    private static void lake(BlockSceneBuilder b, int[][] tops) {
        int y;
        int lx = (int)LAKE[0];
        int lz = (int)LAKE[1];
        for (int x = lx - 10; x <= lx + 10; ++x) {
            for (int z = lz - 10; z <= lz + 10; ++z) {
                float d = CaveScene.distance(x, z, LAKE);
                if (d >= 7.5f) continue;
                for (y = 37; y < 96; ++y) {
                    b.set(x, y, z, "minecraft:air");
                }
                b.set(x, 36, z, d > 6.2f && SceneNoise.unit(x, 9, z) < 0.55f ? "minecraft:ice" : "minecraft:water");
                b.set(x, 35, z, "minecraft:sand");
                b.set(x, 34, z, "minecraft:clay");
            }
        }
        int fx = FALL[0];
        int top = 51;
        for (int z = FALL[1] - 6; z < FALL[1]; ++z) {
            b.set(fx, top, z, "minecraft:water");
            b.set(fx, top - 1, z, "minecraft:stone");
            for (y = top + 1; y < 96; ++y) {
                b.set(fx, y, z, "minecraft:air");
            }
        }
        for (int y2 = 37; y2 <= top; ++y2) {
            b.set(fx, y2, FALL[1], "minecraft:water[level=8]");
        }
    }

    private static void trees(BlockSceneBuilder b, int[][] tops) {
        for (int x = 4; x < 108; ++x) {
            for (int z = 4; z < 108; ++z) {
                int top;
                if (SceneNoise.unit(x * 3, 21, z * 7) > 0.045f || !b.is(x, top = tops[x][z], z, "minecraft:grass_block") || MountainLobby.clear(x, z)) continue;
                MountainLobby.spruce(b, x, top + 1, z, 6 + (int)(SceneNoise.unit(x, 22, z) * 5.0f));
            }
        }
    }

    private static boolean clear(int x, int z) {
        return CaveScene.distance(x, z, LAKE) < 10.5f || CaveScene.distance(x, z, CABIN) < 11.0f || CaveScene.distance(x, z, TOWER) < 8.0f || Math.abs(x - 72) < 10 && z > 92;
    }

    static void spruce(BlockSceneBuilder b, int x, int y, int z, int height) {
        for (int i = 0; i < height; ++i) {
            b.set(x, y + i, z, "minecraft:spruce_log[axis=y]");
        }
        int crown = y + height;
        b.place(x, crown, z, "minecraft:spruce_leaves[persistent=true]");
        b.place(x, crown + 1, z, "minecraft:spruce_leaves[persistent=true]");
        for (int i = 0; i < height - 2; ++i) {
            int layer = crown - 1 - i;
            int radius = i % 2 == 0 ? Math.min(3, 1 + i / 2) : Math.max(1, i / 2);
            for (int dx = -radius; dx <= radius; ++dx) {
                for (int dz = -radius; dz <= radius; ++dz) {
                    if (Math.abs(dx) + Math.abs(dz) > radius + (radius > 1 ? 1 : 0) || dx == 0 && dz == 0) continue;
                    b.place(x + dx, layer, z + dz, "minecraft:spruce_leaves[persistent=true]");
                }
            }
        }
    }

    private static void cabin(BlockSceneBuilder b, int floor) {
        int cx = (int)CABIN[0];
        int cz = (int)CABIN[1];
        int x0 = cx - 3;
        int x1 = cx + 3;
        int z0 = cz - 2;
        int z1 = cz + 2;
        b.fill(x0 - 1, floor, z0 - 1, x1 + 1, floor + 9, z1 + 1, "minecraft:air");
        b.fill(x0, floor - 1, z0, x1, floor - 1, z1, "minecraft:cobblestone");
        for (int y = floor; y <= floor + 3; ++y) {
            for (int x = x0; x <= x1; ++x) {
                for (int z = z0; z <= z1; ++z) {
                    boolean door;
                    boolean wall;
                    boolean corner = !(x != x0 && x != x1 || z != z0 && z != z1);
                    boolean bl = wall = x == x0 || x == x1 || z == z0 || z == z1;
                    if (corner) {
                        b.set(x, y, z, "minecraft:spruce_log[axis=y]");
                        continue;
                    }
                    if (!wall) continue;
                    boolean window = y == floor + 1 && (x == cx - 1 || x == cx + 1) && z == z1 || y == floor + 1 && z == cz && (x == x0 || x == x1);
                    boolean bl2 = door = z == z1 && x == cx && y <= floor + 1;
                    b.set(x, y, z, door ? "minecraft:air" : (window ? "minecraft:glass" : "minecraft:spruce_planks"));
                }
            }
        }
        for (int step = 0; step <= 3; ++step) {
            int y = floor + 4 + step;
            for (int x = x0 - 1; x <= x1 + 1; ++x) {
                if (z0 - 1 + step <= z1 + 1 - step) {
                    b.set(x, y, z0 - 1 + step, "minecraft:spruce_stairs[facing=south,half=bottom,shape=straight]");
                    b.set(x, y, z1 + 1 - step, "minecraft:spruce_stairs[facing=north,half=bottom,shape=straight]");
                }
                for (int z = z0 + step; z <= z1 - step; ++z) {
                    if (x == x0 - 1 || x == x1 + 1 || z == z0 - 1 + step || z == z1 + 1 - step || step >= 3) continue;
                    b.set(x, y, z, x == x0 || x == x1 ? "minecraft:spruce_planks" : "minecraft:air");
                }
            }
        }
        b.fill(x0, floor + 4, cz, x1, floor + 4, cz, "minecraft:spruce_log[axis=x]");
        b.set(cx, floor + 3, cz, "minecraft:lantern[hanging=true]");
        b.set(cx - 2, floor, z1 + 2, "minecraft:spruce_fence");
        b.set(cx - 2, floor + 1, z1 + 2, "minecraft:lantern");
        b.set(cx + 2, floor, z1 + 2, "minecraft:spruce_fence");
        b.set(cx + 2, floor + 1, z1 + 2, "minecraft:lantern");
        b.set(cx, floor, z1 + 4, "minecraft:campfire[lit=true]");
        b.set(cx - 1, floor, z1 + 5, "minecraft:stripped_spruce_log[axis=x]");
        b.set(cx + 1, floor, z1 + 5, "minecraft:stripped_spruce_log[axis=x]");
        b.set(x1 + 1, floor, z0, "minecraft:barrel[facing=up]");
        b.set(x1 + 1, floor, z0 + 1, "minecraft:spruce_log[axis=z]");
        b.set(x1 + 1, floor + 1, z0 + 1, "minecraft:spruce_log[axis=z]");
    }

    private static int tower(BlockSceneBuilder b, int[][] tops) {
        int cx = (int)TOWER[0];
        int cz = (int)TOWER[1];
        int base = tops[cx][cz];
        for (int x = cx - 3; x <= cx + 3; ++x) {
            for (int z = cz - 3; z <= cz + 3; ++z) {
                base = Math.min(base, tops[x][z]);
            }
        }
        int top = base + 13;
        for (int x = cx - 3; x <= cx + 3; ++x) {
            for (int z = cz - 3; z <= cz + 3; ++z) {
                float d = CaveScene.distance(x, z, TOWER);
                if (d > 3.4f) continue;
                for (int y = base - 2; y <= top; ++y) {
                    boolean slit;
                    boolean shell = d > 2.3f;
                    boolean bl = slit = y > base + 3 && y < top - 1 && (y - base) % 4 == 0 && (x == cx || z == cz);
                    if (y == top || shell) {
                        b.set(x, y, z, slit ? "minecraft:air" : (SceneNoise.unit(x, y, z) < 0.25f ? "minecraft:mossy_stone_bricks" : (SceneNoise.unit(x, y, z) < 0.4f ? "minecraft:cracked_stone_bricks" : "minecraft:stone_bricks")));
                        continue;
                    }
                    b.set(x, y, z, "minecraft:air");
                }
                if (!(d > 2.3f) || (x + z & 1) != 0) continue;
                b.set(x, top + 1, z, "minecraft:stone_brick_wall");
            }
        }
        b.set(cx, top + 1, cz, "minecraft:campfire[lit=true]");
        b.set(cx + 2, top + 1, cz, "minecraft:lantern");
        b.set(cx - 2, top + 1, cz, "minecraft:lantern");
        b.set(cx, top + 1, cz + 2, "minecraft:lantern");
        b.place(cx, top - 4, cz + 3, "minecraft:wall_torch[facing=south]");
        return top + 1;
    }
}

