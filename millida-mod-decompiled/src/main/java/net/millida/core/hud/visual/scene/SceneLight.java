/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.Dirs;
import net.millida.core.hud.visual.scene.Lobby;

public final class SceneLight {
    static final int FULL = 15;
    static final float PEAK = 1.5f;
    static final float LIMIT = 2.0f;
    private final BlockScene scene;
    private final boolean[] blocked;
    private final float[] rgb;
    private final byte[] block;
    private final byte[] sky;

    private SceneLight(BlockScene scene, boolean[] blocked, float[] rgb, byte[] block, byte[] sky) {
        this.scene = scene;
        this.blocked = blocked;
        this.rgb = rgb;
        this.block = block;
        this.sky = sky;
    }

    public static SceneLight compute(BlockScene scene, int[] emission, boolean[] opaque) {
        int cells = scene.width * scene.height * scene.depth;
        boolean[] blocked = new boolean[cells];
        int[] palette = new int[cells];
        for (int y = 0; y < scene.height; ++y) {
            for (int z = 0; z < scene.depth; ++z) {
                for (int x = 0; x < scene.width; ++x) {
                    int id;
                    int at = scene.index(x, y, z);
                    palette[at] = id = scene.cell(x, y, z);
                    blocked[at] = id < opaque.length && opaque[id];
                }
            }
        }
        emission = SceneLight.withGlow(scene, emission);
        float[] rgb = new float[cells * 3];
        for (int at = 0; at < cells; ++at) {
            rgb[at * 3] = scene.ambient[0];
            rgb[at * 3 + 1] = scene.ambient[1];
            rgb[at * 3 + 2] = scene.ambient[2];
        }
        byte[] block = new byte[cells];
        int[] level = new int[cells];
        int[] queue = new int[cells];
        boolean[] queued = new boolean[cells];
        for (Map.Entry<Long, boolean[]> group : SceneLight.groups(scene, emission).entrySet()) {
            Arrays.fill(level, 0);
            int tail = 0;
            boolean[] members = group.getValue();
            for (int at = 0; at < cells; ++at) {
                int id = palette[at];
                if (id >= members.length || !members[id]) continue;
                level[at] = Math.min(15, emission[id]);
                queue[tail++] = at;
                queued[at] = true;
            }
            SceneLight.spread(scene, blocked, level, queue, queued, tail);
            long key = group.getKey();
            float[] color = Lobby.rgb((int)(key >>> 32));
            float gain = Float.intBitsToFloat((int)key);
            for (int at = 0; at < cells; ++at) {
                if (level[at] <= 0) continue;
                float strength = SceneLight.curve(level[at]) * gain;
                int n = at * 3;
                rgb[n] = rgb[n] + color[0] * strength;
                int n2 = at * 3 + 1;
                rgb[n2] = rgb[n2] + color[1] * strength;
                int n3 = at * 3 + 2;
                rgb[n3] = rgb[n3] + color[2] * strength;
                block[at] = (byte)Math.max(block[at], level[at]);
            }
        }
        byte[] sky = new byte[cells];
        if (scene.openSky) {
            Arrays.fill(level, 0);
            int tail = 0;
            for (int z = 0; z < scene.depth; ++z) {
                for (int x = 0; x < scene.width; ++x) {
                    for (int y = scene.height - 1; y >= 0 && !blocked[scene.index(x, y, z)]; --y) {
                        int at = scene.index(x, y, z);
                        level[at] = 15;
                        queue[tail++] = at;
                        queued[at] = true;
                    }
                }
            }
            SceneLight.spread(scene, blocked, level, queue, queued, tail);
            for (int at = 0; at < cells; ++at) {
                sky[at] = (byte)level[at];
                float strength = SceneLight.curve(level[at]) / 1.5f;
                int n = at * 3;
                rgb[n] = rgb[n] + scene.skyLight[0] * strength;
                int n4 = at * 3 + 1;
                rgb[n4] = rgb[n4] + scene.skyLight[1] * strength;
                int n5 = at * 3 + 2;
                rgb[n5] = rgb[n5] + scene.skyLight[2] * strength;
            }
        }
        for (int i = 0; i < rgb.length; ++i) {
            rgb[i] = Math.min(2.0f, rgb[i]);
        }
        return new SceneLight(scene, blocked, rgb, block, sky);
    }

    public void sample(float x, float y, float z, float[] out) {
        float px = x - 0.5f;
        float py = y - 0.5f;
        float pz = z - 0.5f;
        int x0 = (int)Math.floor(px);
        int y0 = (int)Math.floor(py);
        int z0 = (int)Math.floor(pz);
        float fx = px - (float)x0;
        float fy = py - (float)y0;
        float fz = pz - (float)z0;
        float total = 0.0f;
        float r = 0.0f;
        float g = 0.0f;
        float b = 0.0f;
        for (int corner = 0; corner < 8; ++corner) {
            float weight;
            int at;
            int ox = corner & 1;
            int cx = x0 + ox;
            int oy = corner >> 1 & 1;
            int cy = y0 + oy;
            int oz = corner >> 2 & 1;
            int cz = z0 + oz;
            if (!this.scene.inside(cx, cy, cz) || this.blocked[at = this.scene.index(cx, cy, cz)] || (weight = (ox == 1 ? fx : 1.0f - fx) * (oy == 1 ? fy : 1.0f - fy) * (oz == 1 ? fz : 1.0f - fz)) <= 0.0f) continue;
            total += weight;
            r += this.rgb[at * 3] * weight;
            g += this.rgb[at * 3 + 1] * weight;
            b += this.rgb[at * 3 + 2] * weight;
        }
        if (total < 1.0E-4f) {
            out[0] = this.scene.ambient[0];
            out[1] = this.scene.ambient[1];
            out[2] = this.scene.ambient[2];
            return;
        }
        out[0] = r / total;
        out[1] = g / total;
        out[2] = b / total;
    }

    public int blockLevel(int x, int y, int z) {
        return this.scene.inside(x, y, z) ? this.block[this.scene.index(x, y, z)] : 0;
    }

    public int skyLevel(int x, int y, int z) {
        return this.scene.inside(x, y, z) ? this.sky[this.scene.index(x, y, z)] : 0;
    }

    private static int[] withGlow(BlockScene scene, int[] emission) {
        int[] out = new int[scene.paletteSize()];
        for (int id = 0; id < out.length; ++id) {
            out[id] = Math.max(id < emission.length ? emission[id] : 0, scene.glowLevel(id));
        }
        return out;
    }

    static float curve(int level) {
        float share = (float)Math.max(0, Math.min(15, level)) / 15.0f;
        return share * share * 1.5f;
    }

    private static Map<Long, boolean[]> groups(BlockScene scene, int[] emission) {
        LinkedHashMap<Long, boolean[]> groups = new LinkedHashMap<Long, boolean[]>();
        for (int id = 0; id < scene.paletteSize() && id < emission.length; ++id) {
            if (emission[id] <= 0) continue;
            Long color = (long)scene.lightColor(id) << 32 | (long)Float.floatToIntBits(scene.lightGain(id)) & 0xFFFFFFFFL;
            boolean[] members = (boolean[])groups.get(color);
            if (members == null) {
                members = new boolean[scene.paletteSize()];
                groups.put(color, members);
            }
            members[id] = true;
        }
        return groups;
    }

    private static void spread(BlockScene scene, boolean[] blocked, int[] level, int[] queue, boolean[] queued, int tail) {
        int head = 0;
        int count = tail;
        int capacity = queue.length;
        while (count > 0) {
            int at = queue[head];
            head = (head + 1) % capacity;
            --count;
            queued[at] = false;
            int next = level[at] - 1;
            if (next <= 0) continue;
            int x = at % scene.width;
            int rest = at / scene.width;
            int z = rest % scene.depth;
            int y = rest / scene.depth;
            for (int dir = 0; dir < 6; ++dir) {
                int to;
                int nx = x + Dirs.DX[dir];
                int ny = y + Dirs.DY[dir];
                int nz = z + Dirs.DZ[dir];
                if (!scene.inside(nx, ny, nz) || blocked[to = scene.index(nx, ny, nz)] || level[to] >= next) continue;
                level[to] = next;
                if (queued[to]) continue;
                queue[(head + count) % capacity] = to;
                queued[to] = true;
                ++count;
            }
        }
    }
}

