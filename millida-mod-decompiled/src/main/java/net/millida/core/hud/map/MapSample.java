/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map;

import net.millida.core.hud.map.MapProbe;
import net.millida.core.hud.map.MapTiles;

final class MapSample
implements MapProbe {
    static final int RADIUS = 6;
    private static final int SEA = 63;
    private static final int WATER = 0x4040FF;
    private static final int SAND = 16247203;
    private static final int GRASS = 8368696;
    private static final int STONE = 0x707070;

    MapSample() {
    }

    static MapTiles tiles() {
        MapTiles tiles = new MapTiles();
        MapSample sample = new MapSample();
        for (int z = -6; z <= 6; ++z) {
            for (int x = -6; x <= 6; ++x) {
                tiles.sample(x, z, sample, 0L);
            }
        }
        return tiles;
    }

    @Override
    public boolean loaded(int chunkX, int chunkZ) {
        return Math.abs(chunkX) <= 6 && Math.abs(chunkZ) <= 6;
    }

    @Override
    public void column(int x, int z, int[] out) {
        int ground = (int)Math.round(66.0 + 6.0 * Math.sin((double)x * 0.07) + 5.0 * Math.cos((double)z * 0.09) + 3.0 * Math.sin((double)(x + z) * 0.045));
        if (ground < 63) {
            out[0] = 0x4040FF;
            out[1] = 63;
            out[2] = 63 - ground;
            return;
        }
        out[0] = ground < 65 ? 16247203 : (ground > 73 ? 0x707070 : 8368696);
        out[1] = ground;
        out[2] = 0;
    }
}

