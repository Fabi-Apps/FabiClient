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

final class OceanLobby
extends Lobby {
    static final int SX = 88;
    static final int SY = 40;
    static final int SZ = 88;
    static final float[] REEF = new float[]{46.0f, 46.0f};
    static final float[] KELP = new float[]{20.0f, 52.0f};
    static final float[] WRECK = new float[]{66.0f, 24.0f};
    static final float[] RUIN = new float[]{26.0f, 18.0f};
    static final int WRECK_LENGTH = 9;
    private static final String[] CORALS = new String[]{"tube", "brain", "bubble", "fire", "horn"};
    private static final float SWAY = 0.35f;

    OceanLobby() {
        super(OceanLobby.build());
    }

    @Override
    float[] frame(SceneShot shot, float seconds) {
        switch (shot) {
            case WORLDS: {
                return OceanLobby.sway(OceanLobby.shot(WRECK[0] + 5.0f, 16.0f, WRECK[1] - 14.0f, WRECK[0], 11.0f, WRECK[1] + 1.0f, 58.0f), seconds, 0.35f);
            }
            case SERVERS: {
                return OceanLobby.sway(OceanLobby.shot(RUIN[0] + 9.0f, 15.0f, RUIN[1] + 15.0f, RUIN[0], 12.5f, RUIN[1] - 1.0f, 56.0f), seconds, 0.35f);
            }
            case OPTIONS: {
                return OceanLobby.sway(OceanLobby.shot(KELP[0] + 6.0f, 13.0f, KELP[1] + 18.0f, KELP[0], 21.0f, KELP[1], 64.0f), seconds, 0.35f);
            }
        }
        return OceanLobby.orbit(REEF[0], 12.0f, REEF[1], 17.0f, 7.0f + (float)Math.sin(seconds * 0.13f) * 0.6f, 2.2f + seconds * 0.03f, 4.0f, 66.0f);
    }

    @Override
    float[] intro() {
        return OceanLobby.shot(REEF[0], 34.0f, REEF[1] + 22.0f, REEF[0], 10.0f, REEF[1], 72.0f);
    }

    @Override
    float[] hub() {
        return new float[]{REEF[0], 22.0f, REEF[1]};
    }

    static int floor(int x, int z) {
        float rolling = SceneNoise.fbm((float)x * 0.06f, 2.0f, (float)z * 0.06f) * 7.0f;
        float dune = (float)Math.sin((float)x * 0.21f + (float)z * 0.07f) * 0.8f;
        return 5 + (int)(rolling + dune);
    }

    static BlockScene build() {
        BlockSceneBuilder b = new BlockSceneBuilder(88, 40, 88);
        b.light("minecraft:sea_lantern", 0xBFF4FF, 1.2f);
        b.light("minecraft:sea_pickle", 10289072, 1.1f);
        b.light("minecraft:magma_block", 16738858);
        b.light("minecraft:lantern", 16758123);
        b.sway("minecraft:kelp", 1.0f);
        b.sway("minecraft:kelp_plant", 1.0f);
        b.sway("minecraft:seagrass", 0.8f);
        b.sway("minecraft:tall_seagrass", 0.8f);
        for (String coral : CORALS) {
            b.sway("minecraft:" + coral + "_coral_fan", 0.25f);
        }
        OceanLobby.seabed(b);
        OceanLobby.reef(b);
        OceanLobby.ruin(b);
        OceanLobby.wreck(b);
        OceanLobby.kelp(b);
        OceanLobby.meadow(b);
        BlockScene.Look look = new BlockScene.Look();
        look.openSky = true;
        look.ambient = new float[]{0.09f, 0.15f, 0.21f};
        look.skyLight = new float[]{0.4f, 0.72f, 0.9f};
        look.skyGradient = true;
        look.skyTop = 8379890;
        look.skyHorizon = 1997475;
        look.fogColor = 669012;
        look.sun = new float[]{0.25f, 1.0f, 0.15f};
        look.sunStrength = 0.55f;
        look.underwater = 1.0f;
        look.caustics = 0.6f;
        look.surface = 42.0f;
        look.fogStart = 5.0f;
        look.fogEnd = 50.0f;
        look.far = 120.0f;
        look.flicker = 0.03f;
        look.bloomThreshold = 0.6f;
        look.bloomStrength = 0.8f;
        look.vignette = 0.45f;
        return b.build(look);
    }

    private static void seabed(BlockSceneBuilder b) {
        for (int x = 0; x < 88; ++x) {
            for (int z = 0; z < 88; ++z) {
                int top = OceanLobby.floor(x, z);
                float patch = SceneNoise.fbm((float)x * 0.15f + 9.0f, 4.0f, (float)z * 0.15f);
                for (int y = 0; y <= top; ++y) {
                    String state = y < top - 3 ? "minecraft:stone" : (patch > 0.66f ? "minecraft:gravel" : (patch < 0.3f ? "minecraft:clay" : "minecraft:sand"));
                    b.set(x, y, z, state);
                }
            }
        }
    }

    private static void reef(BlockSceneBuilder b) {
        int z;
        int x;
        int rx = (int)REEF[0];
        int rz = (int)REEF[1];
        for (x = rx - 22; x <= rx + 22; ++x) {
            for (z = rz - 22; z <= rz + 22; ++z) {
                float d = CaveScene.distance(x, z, REEF);
                float mound = SceneNoise.fbm((float)x * 0.13f + 3.0f, 6.0f, (float)z * 0.13f);
                if (d > 20.0f || mound < 0.52f + d * 0.01f) continue;
                int top = b.top(x, z);
                int rise = 1 + (int)((mound - 0.5f) * 18.0f);
                String kind = CORALS[(int)(SceneNoise.fbm((float)x * 0.045f + 7.0f, 1.0f, (float)z * 0.045f) * 12.0f) % CORALS.length];
                for (int y = top + 1; y <= top + rise; ++y) {
                    b.set(x, y, z, "minecraft:" + kind + "_coral_block");
                }
            }
        }
        for (x = rx - 22; x <= rx + 22; ++x) {
            for (z = rz - 22; z <= rz + 22; ++z) {
                if (CaveScene.distance(x, z, REEF) > 21.0f) continue;
                int top = b.ground(x, z);
                float roll = SceneNoise.unit(x, 31, z);
                String kind = CORALS[(int)(SceneNoise.unit(x, 32, z) * (float)CORALS.length) % CORALS.length];
                if (roll < 0.12f) {
                    b.place(x, top + 1, z, "minecraft:" + kind + "_coral");
                } else if (roll < 0.22f) {
                    b.place(x, top + 1, z, "minecraft:" + kind + "_coral_fan");
                } else if (roll < 0.27f && b.get(x, top, z).endsWith("_coral_block")) {
                    b.place(x, top + 1, z, "minecraft:sea_pickle[pickles=" + (2 + (int)(roll * 40.0f) % 3) + ",waterlogged=true]");
                } else if (roll < 0.3f) {
                    b.place(x, top + 1, z, "minecraft:seagrass");
                }
                for (int dir : Dirs.SIDES) {
                    int nx = x + Dirs.DX[dir];
                    int nz = z + Dirs.DZ[dir];
                    for (int y = OceanLobby.floor(x, z) + 1; y <= top; ++y) {
                        if (!b.get(x, y, z).endsWith("_coral_block") || !b.air(nx, y, nz) || !(SceneNoise.unit(nx * 3, y, nz) < 0.12f)) continue;
                        b.set(nx, y, nz, "minecraft:" + kind + "_coral_wall_fan[facing=" + Dirs.NAME[dir] + "]");
                    }
                }
            }
        }
    }

    private static void ruin(BlockSceneBuilder b) {
        int x;
        int z;
        int cx = (int)RUIN[0];
        int cz = (int)RUIN[1];
        int base = OceanLobby.floor(cx, cz);
        for (int x2 = cx - 6; x2 <= cx + 6; ++x2) {
            for (z = cz - 6; z <= cz + 6; ++z) {
                int y;
                for (y = OceanLobby.floor(x2, z) + 1; y <= base; ++y) {
                    b.set(x2, y, z, "minecraft:sand");
                }
                for (y = base + 1; y < base + 10; ++y) {
                    b.set(x2, y, z, "minecraft:air");
                }
                b.set(x2, base, z, (x2 + z) % 3 == 0 ? "minecraft:prismarine_bricks" : (SceneNoise.unit(x2, base, z) < 0.3f ? "minecraft:mossy_stone_bricks" : "minecraft:stone_bricks"));
            }
        }
        int[][] pillars = new int[][]{{-4, -4}, {4, -4}, {-4, 4}, {4, 4}};
        for (int i = 0; i < pillars.length; ++i) {
            int px = cx + pillars[i][0];
            int pz = cz + pillars[i][1];
            int height = i == 3 ? 3 : 6 + i;
            for (int y = base + 1; y <= base + height; ++y) {
                b.set(px, y, pz, y == base + height && i != 3 ? "minecraft:sea_lantern" : ((y & 1) == 0 ? "minecraft:prismarine" : "minecraft:dark_prismarine"));
            }
        }
        for (x = cx - 4; x <= cx + 4; ++x) {
            b.set(x, base + 7, cz - 4, x == cx ? "minecraft:sea_lantern" : "minecraft:prismarine_bricks");
        }
        for (x = cx - 2; x <= cx + 2; ++x) {
            for (int z2 = cz - 2; z2 <= cz + 2; ++z2) {
                if (Math.abs(x - cx) != 2 && Math.abs(z2 - cz) != 2) continue;
                b.set(x, base + 1, z2, SceneNoise.unit(x, 3, z2) < 0.4f ? "minecraft:cracked_stone_bricks" : "minecraft:stone_bricks");
            }
        }
        b.set(cx, base, cz, "minecraft:sea_lantern");
        b.set(cx + 6, base + 1, cz + 2, "minecraft:magma_block");
        b.set(cx - 6, base + 1, cz - 1, "minecraft:magma_block");
        for (z = cz - 6; z <= cz + 6; ++z) {
            if (z == cz - 4) continue;
            b.set(cx - 6, base + 1, z, SceneNoise.unit(cx, 4, z) < 0.5f ? "minecraft:mossy_cobblestone" : "minecraft:stone_bricks");
        }
        b.place(cx - 5, base + 1, cz - 5, "minecraft:sea_pickle[pickles=4,waterlogged=true]");
        b.place(cx + 3, base + 1, cz + 3, "minecraft:sea_pickle[pickles=3,waterlogged=true]");
    }

    private static void wreck(BlockSceneBuilder b) {
        int y;
        int cx = (int)WRECK[0];
        int cz = (int)WRECK[1];
        int keel = OceanLobby.floor(cx, cz) - 1;
        for (int i = -9; i <= 9; ++i) {
            int x = cx + i;
            int taper = Math.max(0, Math.abs(i) - 9 + 4);
            int half = Math.max(1, 3 - taper);
            boolean broken = i > 3 && i < 7;
            for (int level = 0; level <= 4; ++level) {
                int y2 = keel + level;
                int width = Math.min(half, level + 1);
                for (int dz = -width; dz <= width; ++dz) {
                    boolean deck;
                    boolean side = Math.abs(dz) == width;
                    boolean bl = deck = level == 4;
                    if (broken && level >= 2 && SceneNoise.unit(x, y2, dz) < 0.7f) {
                        b.set(x, y2, cz + dz, "minecraft:air");
                        continue;
                    }
                    if (side || level == 0 || deck && SceneNoise.unit(x, 12, dz) > 0.25f) {
                        b.set(x, y2, cz + dz, level == 0 ? "minecraft:spruce_planks" : (deck ? "minecraft:oak_planks" : "minecraft:spruce_planks"));
                        continue;
                    }
                    b.set(x, y2, cz + dz, "minecraft:air");
                }
            }
        }
        b.set(cx - 2, keel + 4, cz, "minecraft:oak_planks");
        for (y = keel + 5; y <= keel + 9; ++y) {
            b.set(cx - 2, y, cz, "minecraft:stripped_oak_log[axis=y]");
        }
        for (int dz = -3; dz <= 3; ++dz) {
            b.set(cx - 2, keel + 8, cz + dz, "minecraft:stripped_oak_log[axis=z]");
        }
        for (y = keel + 5; y <= keel + 7; ++y) {
            b.set(cx + 5, y, cz, "minecraft:stripped_oak_log[axis=y]");
        }
        b.set(cx + 2, keel + 1, cz, "minecraft:barrel[facing=up]");
        b.set(cx + 1, keel + 1, cz - 1, "minecraft:barrel[facing=north]");
        b.set(cx - 5, keel + 1, cz + 1, "minecraft:barrel[facing=up]");
        b.set(cx - 5, keel + 2, cz + 1, "minecraft:lantern");
        b.set(cx - 2, keel + 7, cz + 1, "minecraft:lantern[hanging=true]");
        b.place(cx + 4, keel + 1, cz, "minecraft:sea_pickle[pickles=4,waterlogged=true]");
        for (int x = cx - 9 - 1; x <= cx + 9 + 1; ++x) {
            for (int dz = -5; dz <= 5; ++dz) {
                int top = b.top(x, cz + dz);
                if (!b.is(x, top, cz + dz, "minecraft:sand") || !(SceneNoise.unit(x, 13, dz) < 0.2f)) continue;
                b.place(x, top + 1, cz + dz, "minecraft:seagrass");
            }
        }
    }

    private static void kelp(BlockSceneBuilder b) {
        int kx = (int)KELP[0];
        int kz = (int)KELP[1];
        for (int x = kx - 14; x <= kx + 14; ++x) {
            for (int z = kz - 14; z <= kz + 14; ++z) {
                int top;
                float d = CaveScene.distance(x, z, KELP);
                if (d > 14.0f || SceneNoise.unit(x * 5, 41, z * 3) > 0.2f - d * 0.012f || !b.is(x, top = b.ground(x, z), z, "minecraft:sand") && !b.is(x, top, z, "minecraft:gravel") && !b.is(x, top, z, "minecraft:clay")) continue;
                int length = 4 + (int)(SceneNoise.unit(x, 42, z) * (float)(40 - top - 12) * (0.4f + 0.6f * SceneNoise.unit(x, 44, z)));
                for (int i = 1; i <= length && b.air(x, top + i, z); ++i) {
                    boolean last = i == length || !b.air(x, top + i + 1, z);
                    b.set(x, top + i, z, last ? "minecraft:kelp[age=" + (int)(SceneNoise.unit(x, 43, z) * 24.0f) + "]" : "minecraft:kelp_plant");
                }
            }
        }
    }

    private static void meadow(BlockSceneBuilder b) {
        for (int x = 0; x < 88; ++x) {
            for (int z = 0; z < 88; ++z) {
                int top = b.ground(x, z);
                if (!b.is(x, top, z, "minecraft:sand") || !b.air(x, top + 1, z) || !b.air(x, top + 2, z)) continue;
                float grass = SceneNoise.fbm((float)x * 0.2f + 30.0f, 1.0f, (float)z * 0.2f);
                float roll = SceneNoise.unit(x, 51, z);
                if (!(grass > 0.55f) || !(roll < 0.45f)) continue;
                if (roll < 0.12f) {
                    b.set(x, top + 1, z, "minecraft:tall_seagrass[half=lower]");
                    b.set(x, top + 2, z, "minecraft:tall_seagrass[half=upper]");
                    continue;
                }
                b.set(x, top + 1, z, "minecraft:seagrass");
            }
        }
    }
}

