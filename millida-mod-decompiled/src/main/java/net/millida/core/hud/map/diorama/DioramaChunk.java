/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

import net.millida.core.hud.map.diorama.DioramaPalette;
import net.millida.core.hud.map.diorama.DioramaProbe;

final class DioramaChunk {
    static final int SIDE = 16;
    static final int LAYERS = 3;
    static final int MAX_COLUMN = 48;
    static final int UNKNOWN = -1;
    private static final int BORDERED = 18;
    private static final short[] EMPTY = new short[0];
    final int chunkX;
    final int chunkZ;
    final int[] low;
    final int[] top;
    final short[][] columns;
    final long hash;
    long sampledAt;

    DioramaChunk(int chunkX, int chunkZ, int[] low, int[] top, short[][] columns) {
        this.chunkX = chunkX;
        this.chunkZ = chunkZ;
        this.low = low;
        this.top = top;
        this.columns = columns;
        this.hash = DioramaChunk.hash(low, top, columns);
    }

    static int index(int localX, int localZ) {
        return localZ * 16 + localX;
    }

    int id(int localX, int y, int localZ) {
        int at = DioramaChunk.index(localX, localZ);
        if (this.top[at] == Integer.MIN_VALUE) {
            return -1;
        }
        if (y > this.top[at]) {
            return 0;
        }
        if (y < this.low[at]) {
            return -1;
        }
        return this.columns[at][y - this.low[at]];
    }

    static DioramaChunk sample(DioramaProbe probe, DioramaPalette palette, int chunkX, int chunkZ) {
        int[] tops = new int[324];
        int[] floors = new int[324];
        int startX = chunkX * 16;
        int startZ = chunkZ * 16;
        for (int bz = -1; bz <= 16; ++bz) {
            for (int bx = -1; bx <= 16; ++bx) {
                int surface;
                boolean inside;
                int at = (bz + 1) * 18 + bx + 1;
                int x = startX + bx;
                int z = startZ + bz;
                boolean bl = inside = bx >= 0 && bx < 16 && bz >= 0 && bz < 16;
                if (!inside && !probe.loaded(Math.floorDiv(x, 16), Math.floorDiv(z, 16))) {
                    tops[at] = Integer.MIN_VALUE;
                    floors[at] = Integer.MIN_VALUE;
                    continue;
                }
                tops[at] = surface = probe.top(x, z);
                floors[at] = surface == Integer.MIN_VALUE ? Integer.MIN_VALUE : DioramaChunk.floor(probe, x, surface, z);
            }
        }
        int[] low = new int[256];
        int[] top = new int[256];
        short[][] columns = new short[256][];
        for (int lz = 0; lz < 16; ++lz) {
            for (int lx = 0; lx < 16; ++lx) {
                int from;
                int surface;
                int at = DioramaChunk.index(lx, lz);
                int bordered = (lz + 1) * 18 + lx + 1;
                top[at] = surface = tops[bordered];
                if (surface == Integer.MIN_VALUE) {
                    low[at] = Integer.MIN_VALUE;
                    columns[at] = EMPTY;
                    continue;
                }
                int lowest = DioramaChunk.lowest(floors, bordered);
                low[at] = from = Math.max(lowest - 2, surface - 48 + 1);
                short[] column = new short[surface - from + 1];
                for (int y = from; y <= surface; ++y) {
                    column[y - from] = (short)palette.id(probe, probe.block(startX + lx, y, startZ + lz));
                }
                columns[at] = column;
            }
        }
        return new DioramaChunk(chunkX, chunkZ, low, top, columns);
    }

    private static int lowest(int[] floors, int at) {
        int[] around;
        int lowest = floors[at];
        for (int near : around = new int[]{at - 1, at + 1, at - 18, at + 18}) {
            if (floors[near] == Integer.MIN_VALUE) continue;
            lowest = Math.min(lowest, floors[near] + 1);
        }
        return lowest;
    }

    static int floor(DioramaProbe probe, int x, int surface, int z) {
        for (int y = surface; y > surface - 48; --y) {
            Object state = probe.block(x, y, z);
            if (state == null || probe.air(state) || !probe.opaque(state)) continue;
            return y;
        }
        return surface - 48 + 1;
    }

    private static long hash(int[] low, int[] top, short[][] columns) {
        long hash = 1125899906842597L;
        for (int i = 0; i < top.length; ++i) {
            hash = hash * 31L + (long)low[i];
            hash = hash * 31L + (long)top[i];
            for (short id : columns[i]) {
                hash = hash * 31L + (long)id;
            }
        }
        return hash;
    }
}

