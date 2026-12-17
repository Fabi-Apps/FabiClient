/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.util.function.IntBinaryOperator;
import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.BlockSceneBuilder;
import net.millida.core.hud.visual.scene.CaveScene;
import net.millida.core.hud.visual.scene.SceneNoise;

final class SeasonKit {
    static final String[] FACES = new String[]{"north", "east", "south", "west"};

    private SeasonKit() {
    }

    static boolean near(int x, int z, float px, float pz, float radius) {
        return CaveScene.distance(x, z, new float[]{px, pz}) < radius;
    }

    static boolean inBox(int x, int z, int[] box, int margin) {
        return x >= box[0] - margin && x < box[0] + box[2] + margin && z >= box[1] - margin && z < box[1] + box[3] + margin;
    }

    static int mix(int a, int b, float t) {
        float k = Math.max(0.0f, Math.min(1.0f, t));
        int r = (int)((float)(a >> 16 & 0xFF) * (1.0f - k) + (float)(b >> 16 & 0xFF) * k);
        int g = (int)((float)(a >> 8 & 0xFF) * (1.0f - k) + (float)(b >> 8 & 0xFF) * k);
        int bl = (int)((float)(a & 0xFF) * (1.0f - k) + (float)(b & 0xFF) * k);
        return r << 16 | g << 8 | bl;
    }

    static float ring(IntBinaryOperator ground, float[] centre, float radius) {
        float sum = 0.0f;
        for (int i = 0; i < 24; ++i) {
            double angle = (double)i * Math.PI / 12.0;
            sum += (float)ground.applyAsInt((int)((double)centre[0] + Math.sin(angle) * (double)radius), (int)((double)centre[1] + Math.cos(angle) * (double)radius));
        }
        return sum / 24.0f;
    }

    static float smooth(float t) {
        float k = Math.max(0.0f, Math.min(1.0f, t));
        return k * k * (3.0f - 2.0f * k);
    }

    static void level(BlockSceneBuilder b, int x0, int z0, int x1, int z1, int level, String top, String under, int clearTo) {
        for (int x = x0; x <= x1; ++x) {
            for (int z = z0; z <= z1; ++z) {
                int y;
                for (y = level + 1; y <= clearTo; ++y) {
                    b.set(x, y, z, "minecraft:air");
                }
                for (y = level - 3; y <= level; ++y) {
                    b.set(x, y, z, y == level ? top : under);
                }
            }
        }
    }

    static void disc(BlockSceneBuilder b, float[] at, int radius, int level, String top, String under) {
        int cx = (int)at[0];
        int cz = (int)at[1];
        for (int x = cx - radius; x <= cx + radius; ++x) {
            for (int z = cz - radius; z <= cz + radius; ++z) {
                if (!(CaveScene.distance(x, z, at) <= (float)radius + 0.5f)) continue;
                SeasonKit.level(b, x, z, x, z, level, top, under, b.height - 1);
            }
        }
    }

    static void crown(BlockSceneBuilder b, int x, int y, int z, int radius, int tall, String leaves) {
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

    static void log(BlockSceneBuilder b, int x, int y, int z, String wood, char axis) {
        b.set(x, y, z, "minecraft:" + wood + "[axis=" + axis + "]");
    }

    static void fence(BlockSceneBuilder b, String block, boolean[][] cells, int ox, int oz) {
        for (int i = 0; i < cells.length; ++i) {
            for (int k = 0; k < cells[i].length; ++k) {
                if (!cells[i][k]) continue;
                boolean n = k > 0 && cells[i][k - 1];
                boolean e = i + 1 < cells.length && cells[i + 1][k];
                boolean s = k + 1 < cells[i].length && cells[i][k + 1];
                boolean w = i > 0 && cells[i - 1][k];
                int x = ox + i;
                int z = oz + k;
                b.set(x, b.top(x, z) + 1, z, "minecraft:" + block + "[east=" + e + ",north=" + n + ",south=" + s + ",west=" + w + "]");
            }
        }
    }

    static void tints(BlockScene scene, Tint grass, Tint foliage, Tint water) {
        int[] out = new int[scene.width * scene.depth * 4];
        for (int z = 0; z < scene.depth; ++z) {
            for (int x = 0; x < scene.width; ++x) {
                int at = (z * scene.width + x) * 4;
                out[at + 0] = grass == null ? -1 : grass.at(x, z);
                out[at + 1] = foliage == null ? -1 : foliage.at(x, z);
                out[at + 2] = water == null ? -1 : water.at(x, z);
                out[at + 3] = foliage == null ? -1 : foliage.at(x, z);
            }
        }
        scene.tints(out);
    }

    static interface Tint {
        public int at(int var1, int var2);
    }
}

