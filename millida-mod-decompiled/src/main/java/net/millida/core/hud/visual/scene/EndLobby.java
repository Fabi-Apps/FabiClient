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

final class EndLobby
extends Lobby {
    static final int SX = 96;
    static final int SY = 64;
    static final int SZ = 96;
    static final float[] MAIN = new float[]{48.0f, 48.0f};
    static final float[] TOWER = new float[]{76.0f, 76.0f};
    static final float[][] ISLANDS = new float[][]{{48.0f, 48.0f, 24.0f, 28.0f, 16.0f}, {16.0f, 22.0f, 11.0f, 34.0f, 9.0f}, {80.0f, 20.0f, 9.0f, 24.0f, 8.0f}, {76.0f, 76.0f, 12.0f, 36.0f, 10.0f}, {20.0f, 76.0f, 8.0f, 22.0f, 7.0f}};
    static final int[][] PILLARS = new int[][]{{36, 36, 16}, {60, 34, 12}, {64, 58, 18}, {32, 60, 14}, {48, 22, 10}};
    private static final float SWAY = 0.25f;
    private static final String ROD = "minecraft:end_rod[facing=up]";

    EndLobby() {
        super(EndLobby.build());
    }

    @Override
    float[] frame(SceneShot shot, float seconds) {
        switch (shot) {
            case WORLDS: {
                return EndLobby.sway(EndLobby.eye(24.0f, 66.0f, 3.0f, 36.0f, 45.0f, 36.0f, 60.0f), seconds, 0.25f);
            }
            case SERVERS: {
                return EndLobby.sway(EndLobby.eye(60.0f, 72.0f, 3.5f, TOWER[0] + 4.0f, 45.0f, TOWER[1] - 2.0f, 58.0f), seconds, 0.25f);
            }
            case OPTIONS: {
                return EndLobby.sway(EndLobby.eye(36.0f, 50.0f, 3.0f, 48.0f, 31.0f, 62.0f, 60.0f), seconds, 0.25f);
            }
        }
        return EndLobby.orbit(MAIN[0], 28.0f, MAIN[1], 36.0f, 26.0f + (float)Math.sin(seconds * 0.12f) * 0.6f, 0.9f + seconds * 0.03f, 4.0f, 64.0f);
    }

    private static float[] eye(float x, float z, float above, float tx, float ty, float tz, float fov) {
        int surface = EndLobby.surface((int)x, (int)z);
        return EndLobby.shot(x, surface >= 0 ? (float)surface + 1.0f + above : 40.0f, z, tx, ty, tz, fov);
    }

    @Override
    float[] intro() {
        return EndLobby.shot(MAIN[0], 48.0f, MAIN[1] + 44.0f, MAIN[0], 28.0f, MAIN[1], 70.0f);
    }

    @Override
    float[] hub() {
        return new float[]{MAIN[0], 62.0f, MAIN[1]};
    }

    static int surface(int x, int z) {
        int best = -1;
        for (int i = 0; i < ISLANDS.length; ++i) {
            if (!(EndLobby.inside(i, x, z) >= 0.0f)) continue;
            best = Math.max(best, EndLobby.top(i, x, z));
        }
        return best;
    }

    private static float inside(int i, int x, int z) {
        float[] island = ISLANDS[i];
        float edge = island[2] * (0.85f + 0.3f * SceneNoise.fbm((float)x * 0.13f, 9.0f + (float)i, (float)z * 0.13f));
        float d = CaveScene.distance(x, z, new float[]{island[0], island[1]});
        return d > edge ? -1.0f : 1.0f - d / edge;
    }

    private static int top(int i, int x, int z) {
        float t = EndLobby.inside(i, x, z);
        return (int)(ISLANDS[i][3] + 2.0f * SceneNoise.fbm((float)x * 0.1f, 4.0f, (float)z * 0.1f) * Math.min(1.0f, t * 3.0f));
    }

    private static int bottom(int i, int x, int z) {
        return (int)(ISLANDS[i][3] - ISLANDS[i][4] * (float)Math.sqrt(EndLobby.inside(i, x, z)) * (0.8f + 0.4f * SceneNoise.fbm((float)x * 0.2f, 6.0f, (float)z * 0.2f)));
    }

    static BlockScene build() {
        BlockSceneBuilder b = new BlockSceneBuilder(96, 64, 96);
        b.glow("minecraft:end_rod", 15259903, 1.6f, 14);
        b.glow("minecraft:crying_obsidian", 10502399, 1.5f, 10);
        b.glow("minecraft:chorus_flower", 14196991, 1.2f, 7);
        b.light("minecraft:soul_lantern", 11563263, 1.3f);
        b.sway("minecraft:chorus_flower", 0.1f);
        EndLobby.islands(b);
        for (int[] pillar : PILLARS) {
            EndLobby.pillar(b, pillar[0], pillar[1], pillar[2]);
        }
        EndLobby.tower(b);
        EndLobby.chorus(b);
        BlockScene.Look look = new BlockScene.Look();
        look.openSky = true;
        look.ambient = new float[]{0.12f, 0.09f, 0.16f};
        look.skyLight = new float[]{0.34f, 0.26f, 0.5f};
        look.skyGradient = true;
        look.skyTop = 460047;
        look.skyHorizon = 2760261;
        look.fogColor = 1313828;
        look.sun = new float[]{-0.4f, 0.6f, 0.3f};
        look.sunStrength = 0.3f;
        look.stars = 1.0f;
        look.fogStart = 40.0f;
        look.fogEnd = 170.0f;
        look.far = 280.0f;
        look.flicker = 0.04f;
        look.bloomThreshold = 0.5f;
        look.bloomStrength = 1.0f;
        look.vignette = 0.45f;
        return b.build(look);
    }

    private static void islands(BlockSceneBuilder b) {
        for (int x = 0; x < 96; ++x) {
            for (int z = 0; z < 96; ++z) {
                for (int i = 0; i < ISLANDS.length; ++i) {
                    if (EndLobby.inside(i, x, z) < 0.0f) continue;
                    int top = EndLobby.top(i, x, z);
                    for (int y = EndLobby.bottom(i, x, z); y <= top; ++y) {
                        b.set(x, y, z, "minecraft:end_stone");
                    }
                }
            }
        }
    }

    private static void pillar(BlockSceneBuilder b, int cx, int cz, int height) {
        int base = b.top(cx, cz);
        for (int dx = -2; dx <= 2; ++dx) {
            for (int dz = -2; dz <= 2; ++dz) {
                if (dx * dx + dz * dz > 5) continue;
                for (int y = base - 3; y <= base + height; ++y) {
                    b.set(cx + dx, y, cz + dz, "minecraft:obsidian");
                }
                b.set(cx + dx, base + height, cz + dz, "minecraft:crying_obsidian");
                if (Math.abs(dx) + Math.abs(dz) != 3 || (dx + dz) % 2 == 0) continue;
                b.set(cx + dx, base + height + 1, cz + dz, ROD);
            }
        }
        b.set(cx, base + height + 1, cz, ROD);
    }

    private static void tower(BlockSceneBuilder b) {
        int cx = (int)TOWER[0];
        int cz = (int)TOWER[1];
        int base = b.top(cx, cz);
        for (int y = base + 1; y <= base + 11; ++y) {
            for (int dx = -2; dx <= 2; ++dx) {
                for (int dz = -2; dz <= 2; ++dz) {
                    boolean window;
                    boolean corner = Math.abs(dx) == 2 && Math.abs(dz) == 2;
                    boolean wall = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                    boolean bl = window = y % 4 == 3 && !corner && (dx == 0 || dz == 0);
                    if (corner) {
                        b.set(cx + dx, y, cz + dz, "minecraft:purpur_pillar[axis=y]");
                        continue;
                    }
                    if (!wall || window) continue;
                    b.set(cx + dx, y, cz + dz, y % 5 == 0 ? "minecraft:purpur_block" : "minecraft:end_stone_bricks");
                }
            }
        }
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dz = -3; dz <= 3; ++dz) {
                b.set(cx + dx, base + 12, cz + dz, "minecraft:purpur_slab[type=top]");
                if (Math.abs(dx) > 2 || Math.abs(dz) > 2) continue;
                b.set(cx + dx, base + 12, cz + dz, "minecraft:purpur_block");
            }
        }
        b.set(cx, base + 13, cz, ROD);
        b.set(cx - 2, base + 13, cz - 2, ROD);
        b.set(cx + 2, base + 13, cz + 2, ROD);
        b.set(cx - 3, base + 1, cz + 4, "minecraft:purpur_block");
        b.set(cx - 3, base + 2, cz + 4, "minecraft:soul_lantern[hanging=false]");
        b.set(cx + 3, base + 1, cz + 4, "minecraft:purpur_block");
        b.set(cx + 3, base + 2, cz + 4, "minecraft:soul_lantern[hanging=false]");
    }

    private static void chorus(BlockSceneBuilder b) {
        for (int x = 20; x < 76; ++x) {
            for (int z = 20; z < 76; ++z) {
                int top;
                if (SceneNoise.unit(x * 3, 111, z * 5) > 0.012f || EndLobby.surface(x, z) < 0 || CaveScene.distance(x, z, MAIN) > 18.0f || EndLobby.nearPillar(x, z) || EndLobby.near(x, z, 24.0f, 66.0f) || EndLobby.near(x, z, 60.0f, 72.0f) || EndLobby.near(x, z, 36.0f, 50.0f) || !b.is(x, top = b.top(x, z), z, "minecraft:end_stone")) continue;
                int height = 2 + (int)(SceneNoise.unit(x, 112, z) * 4.0f);
                for (int i = 1; i <= height; ++i) {
                    b.set(x, top + i, z, "minecraft:chorus_plant[down=true,east=false,north=false,south=false,up=" + (i < height) + ",west=false]");
                }
                b.set(x, top + height, z, "minecraft:chorus_plant[down=true,east=false,north=false,south=false,up=true,west=false]");
                b.set(x, top + height + 1, z, "minecraft:chorus_flower[age=" + (int)(SceneNoise.unit(x, 113, z) * 5.0f) + "]");
            }
        }
    }

    private static boolean nearPillar(int x, int z) {
        for (int[] pillar : PILLARS) {
            float[] fArray = new float[]{pillar[0], pillar[1]};
            if (!(CaveScene.distance(x, z, fArray) < 5.0f)) continue;
            return true;
        }
        return false;
    }

    private static boolean near(int x, int z, float px, float pz) {
        return CaveScene.distance(x, z, new float[]{px, pz}) < 6.0f;
    }
}

