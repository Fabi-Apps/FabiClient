package com.fabiclient.mod.worldmap;

import com.fabiclient.mod.FabiClientMod;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Tracks explored terrain tiles per world scope and dimension (Overworld, Nether, End)
 * using real sampled block map colors, surface heights, and biome IDs from Minecraft's level.
 */
public final class WorldMapTracker {

    public enum Layer {
        SURFACE("Superficie"),
        TOPOGRAPHY("Topografía"),
        BIOMES("Biomas"),
        CAVES("Cuevas");

        public final String label;
        Layer(String label) { this.label = label; }
    }

    /** 16x16 chunk snapshot of real explored blocks. */
    public static final class Tile {
        public final int[] surfaceColor = new int[256];
        public final short[] surfaceY = new short[256];
        public final int[] biomeHash = new int[256];
        public final int[] caveColor = new int[256];
        public long updatedAt;
    }

    private static final Map<String, Map<Long, Tile>> DIMENSIONS = new ConcurrentHashMap<>();
    private static String currentScope = "";
    private static long lastScanMs = 0L;
    private static int caveSliceY = 32;

    private WorldMapTracker() {}

    public static int caveSliceY() { return caveSliceY; }
    public static void setCaveSliceY(int y) { caveSliceY = Math.max(-64, Math.min(319, y)); }

    private static long chunkKey(int cx, int cz) {
        return ((long) cx << 32) | (cz & 0xFFFFFFFFL);
    }

    public static void clear() {
        DIMENSIONS.clear();
    }

    public static Map<Long, Tile> tilesFor(String dimensionId) {
        return DIMENSIONS.getOrDefault(dimensionId, Map.of());
    }

    public static int exploredChunkCount(String dimensionId) {
        Map<Long, Tile> m = DIMENSIONS.get(dimensionId);
        return m == null ? 0 : m.size();
    }

    public static void tick(Minecraft mc) {
        if (mc == null || mc.level == null || mc.player == null) return;
        long now = System.currentTimeMillis();
        if (now - lastScanMs < 450L) return;
        lastScanMs = now;

        String scope = FabiClientMod.waypoints().currentScope(mc);
        if (scope == null) return;
        if (!scope.equals(currentScope)) {
            DIMENSIONS.clear();
            currentScope = scope;
        }

        Level level = mc.level;
        String dim = level.dimension().identifier().toString();
        Map<Long, Tile> dimMap = DIMENSIONS.computeIfAbsent(dim, k -> new ConcurrentHashMap<>());

        int pcx = mc.player.blockPosition().getX() >> 4;
        int pcz = mc.player.blockPosition().getZ() >> 4;
        int radius = 3; // scan nearby loaded chunks smoothly
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        int minY = level.getMinY();
        int maxY = Math.min(level.getMaxY() - 1, 319);
        int sliceY = Math.max(minY, Math.min(maxY, mc.player.blockPosition().getY()));

        int scanned = 0;
        for (int dz = -radius; dz <= radius && scanned < 6; dz++) {
            for (int dx = -radius; dx <= radius && scanned < 6; dx++) {
                int cx = pcx + dx;
                int cz = pcz + dz;
                if (!level.hasChunk(cx, cz)) continue;
                long key = chunkKey(cx, cz);
                Tile existing = dimMap.get(key);
                if (existing != null && now - existing.updatedAt < 12000L) continue;

                Tile tile = existing != null ? existing : new Tile();
                boolean hasSky = level.dimensionType().hasSkyLight();
                int baseX = cx << 4;
                int baseZ = cz << 4;
                for (int lz = 0; lz < 16; lz++) {
                    for (int lx = 0; lx < 16; lx++) {
                        int bx = baseX + lx;
                        int bz = baseZ + lz;
                        int idx = (lz << 4) | lx;

                        int wy;
                        if (hasSky) {
                            wy = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) - 1;
                        } else {
                            // Nether / roofed dimensions: scan downward from slice or safe height
                            wy = findSolidBelow(level, mpos, bx, Math.min(120, sliceY + 12), bz, minY);
                        }
                        if (wy < minY) continue;
                        mpos.set(bx, wy, bz);
                        int col = level.getBlockState(mpos).getMapColor(level, mpos).col;
                        if (col != 0) {
                            tile.surfaceColor[idx] = 0xFF000000 | col;
                            tile.surfaceY[idx] = (short) wy;
                        }
                        int bHash = level.getBiome(mpos).unwrapKey()
                            .map(k -> k.identifier().toString().hashCode())
                            .orElse(0);
                        tile.biomeHash[idx] = bHash;

                        int cwy = Math.max(minY, Math.min(maxY, caveSliceY));
                        int cy = findSolidBelow(level, mpos, bx, cwy, bz, minY);
                        if (cy >= minY) {
                            mpos.set(bx, cy, bz);
                            int ccol = level.getBlockState(mpos).getMapColor(level, mpos).col;
                            tile.caveColor[idx] = ccol == 0 ? 0xFF14161A : (0xFF000000 | ccol);
                        }
                    }
                }
                tile.updatedAt = now;
                dimMap.put(key, tile);
                scanned++;
            }
        }
    }

    private static int findSolidBelow(Level level, BlockPos.MutableBlockPos mpos, int x, int startY, int z, int minY) {
        for (int y = startY; y >= minY; y--) {
            mpos.set(x, y, z);
            int col = level.getBlockState(mpos).getMapColor(level, mpos).col;
            if (col != 0) return y;
        }
        return minY - 1;
    }

    /** Samples the rendered ARGB pixel for a given world block and layer. */
    public static int samplePixel(String dimensionId, int bx, int bz, Layer layer) {
        Map<Long, Tile> dimMap = DIMENSIONS.get(dimensionId);
        if (dimMap == null) return 0;
        Tile tile = dimMap.get(chunkKey(bx >> 4, bz >> 4));
        if (tile == null) return 0;
        int lx = bx & 15;
        int lz = bz & 15;
        int idx = (lz << 4) | lx;

        return switch (layer) {
            case SURFACE -> {
                int c = tile.surfaceColor[idx];
                if (c == 0) yield 0;
                int y = tile.surfaceY[idx];
                Tile north = (lz > 0) ? tile : dimMap.get(chunkKey(bx >> 4, (bz - 1) >> 4));
                int ny = north == null ? y : north.surfaceY[(((bz - 1) & 15) << 4) | lx];
                float shade = y > ny ? 1.13f : (y < ny ? 0.85f : 1.0f);
                yield scaleRgb(c, shade);
            }
            case TOPOGRAPHY -> {
                int c = tile.surfaceColor[idx];
                if (c == 0) yield 0;
                int y = tile.surfaceY[idx];
                if (Math.floorMod(y, 8) == 0) yield 0xFF1A1D24; // contour line
                float t = Math.max(0f, Math.min(1f, (y + 64f) / 280f));
                yield blendTopo(t);
            }
            case BIOMES -> {
                int h = tile.biomeHash[idx];
                if (h == 0 && tile.surfaceColor[idx] == 0) yield 0;
                yield biomeColor(h);
            }
            case CAVES -> tile.caveColor[idx];
        };
    }

    private static int scaleRgb(int argb, float k) {
        int r = Math.min(255, Math.max(0, Math.round(((argb >> 16) & 0xFF) * k)));
        int g = Math.min(255, Math.max(0, Math.round(((argb >> 8) & 0xFF) * k)));
        int b = Math.min(255, Math.max(0, Math.round((argb & 0xFF) * k)));
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private static int blendTopo(float t) {
        int r = Math.round(40 + 185 * t);
        int g = Math.round(90 + (t < 0.5f ? 210 * t : 210 * (1f - t) + 120 * (t - 0.5f)));
        int b = Math.round(165 - 120 * t);
        return 0xFF000000 | (Math.min(255, r) << 16) | (Math.min(255, g) << 8) | Math.max(0, Math.min(255, b));
    }

    private static int biomeColor(int hash) {
        int r = 60 + ((hash >> 16) & 0x7F);
        int g = 90 + ((hash >> 8) & 0x7F);
        int b = 70 + (hash & 0x7F);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
