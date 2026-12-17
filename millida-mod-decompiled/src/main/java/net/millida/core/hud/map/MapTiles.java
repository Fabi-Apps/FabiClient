/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map;

import net.millida.core.hud.map.MapProbe;
import net.millida.core.hud.map.MapShade;

final class MapTiles {
    static final int TILE = 16;
    static final int AREA = 256;
    static final int GRID = 32;
    static final int MAX_DEPTH = 255;
    private static final int MASK = 31;
    private final Tile[] slots = new Tile[1024];
    private final int[] column = new int[3];
    private int count;

    MapTiles() {
    }

    int count() {
        return this.count;
    }

    Tile get(int chunkX, int chunkZ) {
        Tile tile = this.slots[MapTiles.slot(chunkX, chunkZ)];
        return tile != null && tile.filled && tile.chunkX == chunkX && tile.chunkZ == chunkZ ? tile : null;
    }

    int pixel(int x, int z) {
        Tile tile = this.get(x >> 4, z >> 4);
        return tile == null ? 0 : tile.shaded[MapTiles.index(x & 0xF, z & 0xF)];
    }

    Tile sample(int chunkX, int chunkZ, MapProbe probe, long now) {
        int slot = MapTiles.slot(chunkX, chunkZ);
        Tile tile = this.slots[slot];
        if (tile == null) {
            this.slots[slot] = tile = new Tile();
        }
        if (!tile.filled) {
            ++this.count;
        }
        tile.chunkX = chunkX;
        tile.chunkZ = chunkZ;
        tile.filled = true;
        tile.sampledAt = now;
        int originX = chunkX << 4;
        int originZ = chunkZ << 4;
        for (int z = 0; z < 16; ++z) {
            for (int x = 0; x < 16; ++x) {
                this.column[0] = 0;
                this.column[1] = 0;
                this.column[2] = 0;
                probe.column(originX + x, originZ + z, this.column);
                int at = MapTiles.index(x, z);
                int depth = Math.max(0, Math.min(255, this.column[2]));
                tile.base[at] = depth << 24 | this.column[0] & 0xFFFFFF;
                tile.height[at] = (short)Math.max(-32767, Math.min(Short.MAX_VALUE, this.column[1]));
            }
        }
        Tile north = this.get(chunkX, chunkZ - 1);
        for (int z = 0; z < 16; ++z) {
            MapTiles.shadeRow(tile, north, z);
        }
        Tile south = this.get(chunkX, chunkZ + 1);
        if (south != null) {
            MapTiles.shadeRow(south, tile, 0);
        }
        return tile;
    }

    void trim(int centerX, int centerZ, int keep) {
        for (Tile tile : this.slots) {
            if (tile == null || !tile.filled || Math.abs(tile.chunkX - centerX) <= keep && Math.abs(tile.chunkZ - centerZ) <= keep) continue;
            tile.filled = false;
            --this.count;
        }
    }

    void clear() {
        for (int i = 0; i < this.slots.length; ++i) {
            this.slots[i] = null;
        }
        this.count = 0;
    }

    private static void shadeRow(Tile tile, Tile north, int z) {
        int originX = tile.chunkX << 4;
        int worldZ = (tile.chunkZ << 4) + z;
        for (int x = 0; x < 16; ++x) {
            int at = MapTiles.index(x, z);
            int above = Short.MIN_VALUE;
            if (z > 0) {
                above = tile.height[MapTiles.index(x, z - 1)];
            } else if (north != null) {
                above = north.height[MapTiles.index(x, 15)];
            }
            int base = tile.base[at];
            tile.shaded[at] = MapShade.column(base & 0xFFFFFF, tile.height[at], base >>> 24, above, originX + x, worldZ);
        }
    }

    static int index(int x, int z) {
        return z * 16 + x;
    }

    private static int slot(int chunkX, int chunkZ) {
        return (chunkZ & 0x1F) * 32 + (chunkX & 0x1F);
    }

    static final class Tile {
        int chunkX;
        int chunkZ;
        boolean filled;
        long sampledAt;
        final int[] base = new int[256];
        final short[] height = new short[256];
        final int[] shaded = new int[256];

        Tile() {
        }
    }
}

