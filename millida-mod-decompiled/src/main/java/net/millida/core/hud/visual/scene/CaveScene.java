/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.BlockSceneBuilder;
import net.millida.core.hud.visual.scene.Dirs;
import net.millida.core.hud.visual.scene.SceneNoise;

final class CaveScene {
    static final int SX = 64;
    static final int SY = 30;
    static final int SZ = 48;
    static final int FLOOR = 8;
    static final float CX = 27.0f;
    static final float CY = 12.0f;
    static final float CZ = 23.0f;
    static final float RX = 23.0f;
    static final float RY = 11.0f;
    static final float RZ = 18.0f;
    static final float[] LAVA = new float[]{26.0f, 23.0f};
    static final float LAVA_RADIUS = 4.5f;
    static final float[] POOL = new float[]{42.0f, 14.0f};
    static final float POOL_RADIUS = 3.4f;
    static final int[] FALL = new int[]{43, 13};
    static final int[] CAMP = new int[]{14, 31};
    static final int RAIL_Z = 31;
    static final int RAIL_FROM = 30;
    static final int TUNNEL_FROM = 44;
    static final int PORTAL_X = 62;
    static final float[] GEODE = new float[]{11.0f, 13.0f, 8.0f};
    static final float[] MOUTH = new float[]{0.73f, 0.68f};
    static final float MOUTH_LENGTH = 9.0f;
    static final float GEODE_VIEW = 14.0f;
    static final int MIN_TIP_Y = 16;
    static final float ORBIT_RADIUS = 12.0f;
    static final float ORBIT_CLEARANCE = 14.0f;
    static final String STONE = "minecraft:stone";
    static final String LAVA_BLOCK = "minecraft:lava";
    static final String WATER = "minecraft:water";
    static final String FALLING_WATER = "minecraft:water[level=8]";
    static final String CAMPFIRE = "minecraft:campfire[lit=true]";
    static final String PORTAL = "minecraft:nether_portal[axis=z]";
    static final String HANGING_LANTERN = "minecraft:lantern[hanging=true]";
    static final String RAIL = "minecraft:rail[shape=east_west]";
    private static final String[] THICKNESS = new String[]{"tip", "frustum", "middle", "base"};

    private CaveScene() {
    }

    static BlockScene build() {
        BlockSceneBuilder b = new BlockSceneBuilder(64, 30, 48);
        b.light(LAVA_BLOCK, 16747069);
        b.light("minecraft:magma_block", 16738858);
        b.light("minecraft:lantern", 16758123);
        b.light("minecraft:campfire", 16754784);
        b.light("minecraft:wall_torch", 16758123);
        b.light("minecraft:glow_lichen", 7336128, 1.6f);
        b.light("minecraft:amethyst_cluster", 11563263, 3.0f);
        b.light("minecraft:large_amethyst_bud", 11563263, 3.0f);
        b.light("minecraft:medium_amethyst_bud", 11563263, 3.0f);
        b.light("minecraft:small_amethyst_bud", 11563263, 3.0f);
        b.light("minecraft:nether_portal", 10506495);
        b.light("minecraft:cave_vines", 16762976);
        b.light("minecraft:cave_vines_plant", 16762976);
        b.light("minecraft:redstone_ore", 16724000);
        b.glow("minecraft:amethyst_block", 11563263, 2.0f, 9);
        b.glow("minecraft:budding_amethyst", 11563263, 2.0f, 9);
        CaveScene.rock(b);
        CaveScene.chamber(b);
        CaveScene.tunnel(b);
        CaveScene.geode(b);
        CaveScene.lavaPool(b);
        CaveScene.waterfall(b);
        CaveScene.camp(b);
        CaveScene.rails(b);
        CaveScene.dripstone(b);
        CaveScene.lichen(b);
        CaveScene.vines(b);
        CaveScene.ores(b);
        BlockScene.Look look = new BlockScene.Look();
        look.ambient = new float[]{0.075f, 0.08f, 0.11f};
        look.fogColor = 657680;
        look.fogStart = 14.0f;
        look.fogEnd = 58.0f;
        look.flicker = 0.07f;
        look.bloomThreshold = 0.6f;
        look.bloomStrength = 0.9f;
        look.vignette = 0.42f;
        return b.build(look);
    }

    static boolean open(int x, int y, int z) {
        float dx = ((float)x + 0.5f - 27.0f) / 23.0f;
        float dy = ((float)y + 0.5f - 12.0f) / 11.0f;
        float dz = ((float)z + 0.5f - 23.0f) / 18.0f;
        float warp = (SceneNoise.fbm((float)x * 0.11f, (float)y * 0.11f, (float)z * 0.11f) - 0.5f) * 0.5f;
        return dx * dx + dy * dy + dz * dz + warp < 1.0f && y >= CaveScene.floorAt(x, z);
    }

    static int floorAt(int x, int z) {
        return 8 + (SceneNoise.fbm((float)x * 0.2f + 31.0f, 3.0f, (float)z * 0.2f) > 0.66f ? 1 : 0);
    }

    static float distance(float x, float z, float[] center) {
        float dx = x + 0.5f - center[0];
        float dz = z + 0.5f - center[1];
        return (float)Math.sqrt(dx * dx + dz * dz);
    }

    private static void rock(BlockSceneBuilder b) {
        for (int y = 0; y < 30; ++y) {
            for (int z = 0; z < 48; ++z) {
                for (int x = 0; x < 64; ++x) {
                    float layer = SceneNoise.fbm((float)x * 0.13f + 5.0f, (float)y * 0.13f, (float)z * 0.13f);
                    float vein = SceneNoise.fbm((float)x * 0.17f + 40.0f, (float)y * 0.17f + 9.0f, (float)z * 0.17f);
                    String state = y < 5 ? (vein > 0.66f ? "minecraft:tuff" : "minecraft:deepslate") : (layer > 0.64f ? "minecraft:tuff" : (vein > 0.67f ? "minecraft:andesite" : (vein < 0.3f ? "minecraft:granite" : STONE)));
                    b.set(x, y, z, state);
                }
            }
        }
    }

    private static void chamber(BlockSceneBuilder b) {
        for (int y = 0; y < 30; ++y) {
            for (int z = 0; z < 48; ++z) {
                for (int x = 0; x < 64; ++x) {
                    if (!CaveScene.open(x, y, z)) continue;
                    b.set(x, y, z, "minecraft:air");
                }
            }
        }
        for (int z = 0; z < 48; ++z) {
            for (int x = 0; x < 64; ++x) {
                int top = CaveScene.floorAt(x, z) - 1;
                if (!b.solid(x, top, z) || !b.air(x, top + 1, z)) continue;
                float patch = SceneNoise.fbm((float)x * 0.25f + 70.0f, 1.0f, (float)z * 0.25f);
                if (patch > 0.68f) {
                    b.set(x, top, z, "minecraft:gravel");
                    continue;
                }
                if (!(patch < 0.28f)) continue;
                b.set(x, top, z, "minecraft:cobblestone");
            }
        }
    }

    private static void tunnel(BlockSceneBuilder b) {
        int y;
        int z;
        int x;
        for (x = 44; x < 62; ++x) {
            for (z = 29; z <= 33; ++z) {
                for (int y2 = 8; y2 <= 12; ++y2) {
                    b.set(x, y2, z, "minecraft:air");
                }
            }
        }
        for (x = 48; x < 61; x += 4) {
            for (y = 8; y <= 11; ++y) {
                b.set(x, y, 29, "minecraft:oak_log[axis=y]");
                b.set(x, y, 33, "minecraft:oak_log[axis=y]");
            }
            for (z = 29; z <= 33; ++z) {
                b.set(x, 12, z, "minecraft:oak_planks");
            }
            b.set(x, 11, 31, HANGING_LANTERN);
        }
        for (int z2 = 29; z2 <= 33; ++z2) {
            for (y = 7; y <= 12; ++y) {
                boolean frame = z2 == 29 || z2 == 33 || y == 7 || y == 12;
                b.set(62, y, z2, frame ? "minecraft:obsidian" : PORTAL);
            }
        }
    }

    private static void geode(BlockSceneBuilder b) {
        int reach = 8;
        int gx = (int)GEODE[0];
        int gy = (int)GEODE[1];
        int gz = (int)GEODE[2];
        for (int x = gx - reach; x <= gx + reach; ++x) {
            for (int y = gy - reach; y <= gy + reach; ++y) {
                for (int z = gz - reach; z <= gz + reach; ++z) {
                    float dx = (float)x + 0.5f - GEODE[0];
                    float dy = (float)y + 0.5f - GEODE[1];
                    float dz = (float)z + 0.5f - GEODE[2];
                    float r = (float)Math.sqrt(dx * dx + dy * dy + dz * dz) + (SceneNoise.noise((float)x * 0.4f, (float)y * 0.4f, (float)z * 0.4f) - 0.5f) * 0.8f;
                    if (r <= 4.2f) {
                        b.set(x, y, z, "minecraft:air");
                        continue;
                    }
                    if (!b.solid(x, y, z)) continue;
                    if (r <= 5.2f) {
                        b.set(x, y, z, SceneNoise.unit(x, y, z * 3 + 1) < 0.1f ? "minecraft:budding_amethyst" : "minecraft:amethyst_block");
                        continue;
                    }
                    if (r <= 6.2f) {
                        b.set(x, y, z, "minecraft:calcite");
                        continue;
                    }
                    if (!(r <= 7.2f)) continue;
                    b.set(x, y, z, "minecraft:smooth_basalt");
                }
            }
        }
        for (float t = 0.0f; t <= 9.0f; t += 0.5f) {
            float px = GEODE[0] + MOUTH[0] * t;
            float pz = GEODE[2] + MOUTH[1] * t;
            for (int x = (int)px - 4; x <= (int)px + 4; ++x) {
                for (int z = (int)pz - 4; z <= (int)pz + 4; ++z) {
                    for (int y = gy - 3; y <= gy + 3; ++y) {
                        float dx = (float)x + 0.5f - px;
                        float dy = (float)y + 0.5f - GEODE[1];
                        float dz = (float)z + 0.5f - pz;
                        if (!(dx * dx + dy * dy + dz * dz < 8.5f) || y < CaveScene.floorAt(x, z)) continue;
                        b.set(x, y, z, "minecraft:air");
                    }
                }
            }
        }
        String[] kinds = new String[]{"minecraft:amethyst_cluster", "minecraft:large_amethyst_bud", "minecraft:medium_amethyst_bud", "minecraft:small_amethyst_bud"};
        for (int x = gx - reach; x <= gx + reach + 4; ++x) {
            for (int y = gy - reach; y <= gy + reach; ++y) {
                for (int z = gz - reach; z <= gz + reach + 4; ++z) {
                    int attach;
                    if (!b.air(x, y, z) || SceneNoise.unit(x * 7, y, z) > 0.42f || (attach = CaveScene.attached(b, x, y, z, "minecraft:amethyst_block", "minecraft:budding_amethyst")) < 0) continue;
                    float pick = SceneNoise.unit(x, y * 5, z + 11);
                    String kind = kinds[pick < 0.4f ? 0 : (pick < 0.65f ? 1 : (pick < 0.85f ? 2 : 3))];
                    b.set(x, y, z, kind + "[facing=" + Dirs.NAME[Dirs.opposite(attach)] + "]");
                }
            }
        }
    }

    private static void lavaPool(BlockSceneBuilder b) {
        int reach = (int)Math.ceil(7.5);
        int lx = (int)LAVA[0];
        int lz = (int)LAVA[1];
        for (int x = lx - reach; x <= lx + reach; ++x) {
            for (int z = lz - reach; z <= lz + reach; ++z) {
                float edge;
                float d = CaveScene.distance(x, z, LAVA);
                if (d < (edge = 4.5f + (SceneNoise.noise((float)x * 0.35f, 7.0f, (float)z * 0.35f) - 0.5f) * 2.0f)) {
                    b.set(x, 7, z, LAVA_BLOCK);
                    b.set(x, 6, z, LAVA_BLOCK);
                    b.set(x, 5, z, "minecraft:magma_block");
                    CaveScene.clearAbove(b, x, z);
                    continue;
                }
                if (!(d < edge + 1.8f)) continue;
                float pick = SceneNoise.unit(x, 3, z);
                b.set(x, 7, z, pick < 0.3f ? "minecraft:magma_block" : (pick < 0.65f ? "minecraft:basalt[axis=y]" : "minecraft:blackstone"));
                CaveScene.clearAbove(b, x, z);
            }
        }
    }

    private static void waterfall(BlockSceneBuilder b) {
        int ceiling;
        int px = (int)POOL[0];
        int pz = (int)POOL[1];
        for (int x = px - 8; x <= px + 8; ++x) {
            for (int z = pz - 8; z <= pz + 8; ++z) {
                float d = CaveScene.distance(x, z, POOL);
                if (d < 3.4f) {
                    b.set(x, 7, z, WATER);
                    b.set(x, 6, z, "minecraft:clay");
                    CaveScene.clearAbove(b, x, z);
                    continue;
                }
                if (d < 5.0f && b.solid(x, 7, z)) {
                    b.set(x, 7, z, "minecraft:mossy_cobblestone");
                    CaveScene.clearAbove(b, x, z);
                    continue;
                }
                if (!(d < 8.0f) || !b.solid(x, 7, z) || !b.air(x, 8, z)) continue;
                b.set(x, 7, z, "minecraft:moss_block");
                float pick = SceneNoise.unit(x, 17, z);
                if (pick < 0.22f) {
                    b.set(x, 8, z, "minecraft:moss_carpet");
                    continue;
                }
                if (pick < 0.27f) {
                    b.set(x, 8, z, "minecraft:azalea");
                    continue;
                }
                if (!(pick < 0.3f)) continue;
                b.set(x, 8, z, "minecraft:flowering_azalea");
            }
        }
        for (ceiling = 8; ceiling < 29 && b.air(FALL[0], ceiling, FALL[1]); ++ceiling) {
        }
        b.set(FALL[0], ceiling, FALL[1], WATER);
        for (int y = 8; y < ceiling; ++y) {
            b.set(FALL[0], y, FALL[1], FALLING_WATER);
        }
        for (int dx = -3; dx <= 3; dx += 3) {
            int x = FALL[0] + dx;
            int z = FALL[1] + 2;
            int top = CaveScene.topOfAir(b, x, z);
            if (top <= 12 || !b.solid(x, top + 1, z)) continue;
            b.set(x, top, z, "minecraft:spore_blossom");
        }
    }

    private static void camp(BlockSceneBuilder b) {
        int x;
        int cx = CAMP[0];
        int cz = CAMP[1];
        for (x = cx - 4; x <= cx + 4; ++x) {
            for (int z = cz - 4; z <= cz + 4; ++z) {
                if (!b.solid(x, 7, z) && !b.solid(x, 8, z)) continue;
                b.set(x, 7, z, Math.abs(x - cx) <= 2 && Math.abs(z - cz) <= 2 ? "minecraft:spruce_planks" : CaveScene.solidOr(b, x, z));
                CaveScene.clearAbove(b, x, z);
            }
        }
        b.set(cx, 8, cz, CAMPFIRE);
        for (x = cx - 1; x <= cx + 1; ++x) {
            b.set(x, 8, cz + 2, "minecraft:stripped_spruce_log[axis=x]");
        }
        for (int z = cz - 1; z <= cz + 1; ++z) {
            b.set(cx - 2, 8, z, "minecraft:stripped_spruce_log[axis=z]");
        }
        b.set(cx + 3, 8, cz + 2, "minecraft:barrel[facing=up]");
        b.set(cx + 3, 9, cz + 2, "minecraft:barrel[facing=up]");
        b.set(cx + 3, 8, cz + 3, "minecraft:barrel[facing=north]");
        b.set(cx - 3, 8, cz + 3, "minecraft:crafting_table");
        b.set(cx - 2, 8, cz + 3, "minecraft:smithing_table");
        b.set(cx + 2, 8, cz - 2, "minecraft:oak_fence");
        b.set(cx + 2, 9, cz - 2, "minecraft:oak_fence");
        b.set(cx + 2, 10, cz - 2, "minecraft:lantern");
        b.set(cx - 3, 8, cz - 3, "minecraft:hay_block[axis=y]");
        b.set(cx - 3, 8, cz - 2, "minecraft:hay_block[axis=x]");
    }

    private static void rails(BlockSceneBuilder b) {
        for (int x = 30; x < 62; ++x) {
            for (int z = 30; z <= 32; ++z) {
                if (!b.is(x, 7, z, LAVA_BLOCK) && !b.is(x, 7, z, WATER)) {
                    b.set(x, 7, z, z == 31 ? "minecraft:gravel" : CaveScene.solidOr(b, x, z));
                }
                CaveScene.clearAbove(b, x, z, 10);
            }
            boolean powered = (x - 30) % 7 == 3;
            b.set(x, 8, 31, powered ? "minecraft:powered_rail[powered=true,shape=east_west]" : RAIL);
        }
        b.set(48, 10, 30, "minecraft:wall_torch[facing=south]");
        b.set(48, 10, 32, "minecraft:wall_torch[facing=north]");
    }

    private static void dripstone(BlockSceneBuilder b) {
        for (int x = 1; x < 63; ++x) {
            for (int z = 1; z < 47; ++z) {
                int top;
                if (CaveScene.busy(x, z) || (top = CaveScene.topOfAir(b, x, z)) < 0) continue;
                float roll = SceneNoise.unit(x * 3, 91, z * 5);
                if (roll < 0.07f && b.solid(x, top + 1, z)) {
                    int length = 1 + (int)(SceneNoise.unit(x, 92, z) * 4.0f);
                    if ((length = Math.min(length, top - 16 + 1)) >= 1) {
                        b.set(x, top + 1, z, "minecraft:dripstone_block");
                        CaveScene.column(b, x, top, z, length, -1);
                    }
                }
                int floor = CaveScene.floorAt(x, z);
                if (!(roll > 0.965f) || !b.air(x, floor, z) || !b.solid(x, floor - 1, z) || b.is(x, floor - 1, z, LAVA_BLOCK) || b.is(x, floor - 1, z, WATER)) continue;
                int length = 1 + (int)(SceneNoise.unit(x, 93, z) * 3.0f);
                b.set(x, floor - 1, z, "minecraft:dripstone_block");
                CaveScene.column(b, x, floor, z, length, 1);
            }
        }
    }

    private static void column(BlockSceneBuilder b, int x, int start, int z, int length, int step) {
        String direction = step > 0 ? "up" : "down";
        for (int i = 0; i < length; ++i) {
            int y = start + i * step;
            if (!b.air(x, y, z)) {
                return;
            }
            int fromTip = length - 1 - i;
            String thickness = fromTip == 0 ? THICKNESS[0] : (fromTip == 1 ? THICKNESS[1] : (i == 0 ? THICKNESS[3] : THICKNESS[2]));
            b.set(x, y, z, "minecraft:pointed_dripstone[thickness=" + thickness + ",vertical_direction=" + direction + "]");
        }
    }

    private static void lichen(BlockSceneBuilder b) {
        for (int y = 9; y < 29; ++y) {
            for (int z = 1; z < 47; ++z) {
                for (int x = 1; x < 63; ++x) {
                    if (!b.air(x, y, z) || x >= 43 || CaveScene.distance(x, z, LAVA) < 7.5f || SceneNoise.fbm((float)x * 0.21f + 3.0f, (float)y * 0.21f, (float)z * 0.21f) < 0.6f || SceneNoise.unit(x, y * 13, z) > 0.45f) continue;
                    int attach = -1;
                    for (int dir : new int[]{2, 5, 4, 0, 1}) {
                        if (!CaveScene.rocky(b, x + Dirs.DX[dir], y + Dirs.DY[dir], z + Dirs.DZ[dir])) continue;
                        attach = dir;
                        break;
                    }
                    if (attach < 0) continue;
                    b.set(x, y, z, "minecraft:glow_lichen[" + Dirs.NAME[attach] + "=true]");
                }
            }
        }
    }

    private static void vines(BlockSceneBuilder b) {
        int px = (int)POOL[0];
        int pz = (int)POOL[1];
        for (int x = px - 9; x <= px + 6; ++x) {
            for (int z = pz - 7; z <= pz + 9; ++z) {
                int y;
                int top;
                if (SceneNoise.unit(x * 11, 44, z * 3) > 0.16f || x == FALL[0] && z == FALL[1] || CaveScene.distance(x, z, LAVA) < 14.0f || (top = CaveScene.topOfAir(b, x, z)) < 12 || !b.solid(x, top + 1, z) || !b.sturdy(x, top + 1, z)) continue;
                int length = 2 + (int)(SceneNoise.unit(x, 45, z) * 4.0f);
                for (int i = 0; i < length && b.air(x, y = top - i, z) && y >= 11; ++i) {
                    boolean berries = SceneNoise.unit(x, y * 7, z) < 0.45f;
                    boolean last = i == length - 1 || !b.air(x, y - 1, z) || y - 1 < 11;
                    b.set(x, y, z, last ? "minecraft:cave_vines[age=25,berries=" + berries + "]" : "minecraft:cave_vines_plant[berries=" + berries + "]");
                }
            }
        }
    }

    private static void ores(BlockSceneBuilder b) {
        for (int y = 1; y < 29; ++y) {
            for (int z = 1; z < 47; ++z) {
                for (int x = 1; x < 63; ++x) {
                    String ore;
                    String state = b.get(x, y, z);
                    boolean deep = "minecraft:deepslate".equals(state);
                    if (!STONE.equals(state) && !deep || !CaveScene.exposed(b, x, y, z)) continue;
                    float roll = SceneNoise.unit(x * 5, y * 3, z * 7 + 2);
                    if (roll < 0.012f && CaveScene.distance(x, z, LAVA) < 12.0f) {
                        ore = "diamond_ore";
                    } else if (roll < 0.022f) {
                        ore = "redstone_ore[lit=true]";
                    } else if (roll < 0.045f) {
                        ore = "iron_ore";
                    } else if (roll < 0.065f) {
                        ore = "copper_ore";
                    } else {
                        if (!(roll < 0.09f)) continue;
                        ore = "coal_ore";
                    }
                    b.set(x, y, z, "minecraft:" + (deep ? "deepslate_" : "") + ore);
                }
            }
        }
    }

    private static int attached(BlockSceneBuilder b, int x, int y, int z, String first, String second) {
        int[] order;
        for (int dir : order = new int[]{3, 2, 5, 4, 0, 1}) {
            int nx = x + Dirs.DX[dir];
            int ny = y + Dirs.DY[dir];
            int nz = z + Dirs.DZ[dir];
            if (!b.is(nx, ny, nz, first) && !b.is(nx, ny, nz, second)) continue;
            return dir;
        }
        return -1;
    }

    private static boolean rocky(BlockSceneBuilder b, int x, int y, int z) {
        String state = b.get(x, y, z);
        return state != null && (state.equals(STONE) || state.equals("minecraft:tuff") || state.equals("minecraft:andesite") || state.equals("minecraft:granite") || state.equals("minecraft:deepslate"));
    }

    private static boolean exposed(BlockSceneBuilder b, int x, int y, int z) {
        for (int dir = 0; dir < 6; ++dir) {
            if (!b.air(x + Dirs.DX[dir], y + Dirs.DY[dir], z + Dirs.DZ[dir])) continue;
            return true;
        }
        return false;
    }

    private static boolean busy(int x, int z) {
        return CaveScene.distance(x, z, LAVA) < 6.5f || Math.abs(x - CAMP[0]) <= 4 && Math.abs(z - CAMP[1]) <= 4 || Math.abs(z - 31) <= 2 && x >= 30 || Math.abs(x - FALL[0]) <= 1 && Math.abs(z - FALL[1]) <= 1 || CaveScene.nearMouth(x, z) || Math.abs(x - 20) <= 2 && Math.abs(z - 25) <= 2;
    }

    private static boolean nearMouth(int x, int z) {
        float oz;
        float dx = (float)x + 0.5f - GEODE[0];
        float dz = (float)z + 0.5f - GEODE[2];
        float along = Math.max(0.0f, Math.min(15.0f, dx * MOUTH[0] + dz * MOUTH[1]));
        float ox = dx - MOUTH[0] * along;
        return ox * ox + (oz = dz - MOUTH[1] * along) * oz < 9.0f;
    }

    private static int topOfAir(BlockSceneBuilder b, int x, int z) {
        int y = CaveScene.floorAt(x, z);
        if (!b.air(x, y, z)) {
            return -1;
        }
        while (y + 1 < 30 && b.air(x, y + 1, z)) {
            ++y;
        }
        return y;
    }

    private static String solidOr(BlockSceneBuilder b, int x, int z) {
        String state = b.get(x, 7, z);
        return state == null || "minecraft:air".equals(state) ? STONE : state;
    }

    private static void clearAbove(BlockSceneBuilder b, int x, int z) {
        CaveScene.clearAbove(b, x, z, 9);
    }

    private static void clearAbove(BlockSceneBuilder b, int x, int z, int through) {
        for (int y = 8; y <= through; ++y) {
            if (!CaveScene.open(x, y, z) && y != 8 && (Math.abs(z - 31) > 2 || x < 44)) continue;
            b.set(x, y, z, "minecraft:air");
        }
    }
}

