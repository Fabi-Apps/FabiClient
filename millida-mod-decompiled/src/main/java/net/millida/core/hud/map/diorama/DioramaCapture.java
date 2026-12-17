/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.millida.core.hud.map.diorama.DioramaChunk;
import net.millida.core.hud.map.diorama.DioramaPalette;
import net.millida.core.hud.map.diorama.DioramaProbe;
import net.millida.core.hud.map.diorama.DioramaStore;

final class DioramaCapture {
    static final int MAX_RADIUS = 5;
    static final int HOME_TICKS = 10;
    static final int KEEP = 16;
    static final int MAX_CHUNKS = 1024;
    static final int REGION_SHIFT = 3;
    private static final int[][] SPIRAL = DioramaCapture.spiral();
    private final Map<Long, DioramaChunk> chunks = new HashMap<Long, DioramaChunk>();
    private final Set<Long> dirty = new HashSet<Long>();
    private final Set<Long> requested = new HashSet<Long>();
    private final DioramaPalette palette = new DioramaPalette();
    private long ticks;
    private long revision;

    DioramaCapture() {
    }

    long revision() {
        return this.revision;
    }

    int size() {
        return this.chunks.size();
    }

    DioramaPalette palette() {
        return this.palette;
    }

    DioramaChunk get(int chunkX, int chunkZ) {
        return this.chunks.get(DioramaCapture.key(chunkX, chunkZ));
    }

    int step(DioramaProbe probe, int chunkX, int chunkZ, int radius, int budget) {
        DioramaChunk again;
        ++this.ticks;
        int reach = Math.min(5, radius);
        int done = 0;
        DioramaChunk oldest = null;
        for (int i = 0; i < SPIRAL.length && done < budget; ++i) {
            int dx = SPIRAL[i][0];
            int dz = SPIRAL[i][1];
            if (Math.abs(dx) > reach || Math.abs(dz) > reach) continue;
            DioramaChunk known = this.get(chunkX + dx, chunkZ + dz);
            if (known == null) {
                if (!probe.loaded(chunkX + dx, chunkZ + dz)) continue;
                this.store(probe, chunkX + dx, chunkZ + dz);
                ++done;
                continue;
            }
            if (oldest != null && known.sampledAt >= oldest.sampledAt) continue;
            oldest = known;
        }
        if (done >= budget) {
            return done;
        }
        DioramaChunk home = this.get(chunkX, chunkZ);
        DioramaChunk dioramaChunk = again = home != null && this.ticks % 10L == 0L ? home : oldest;
        if (again == null || again.sampledAt == this.ticks) {
            return done;
        }
        if (!probe.loaded(again.chunkX, again.chunkZ)) {
            again.sampledAt = this.ticks;
            return done;
        }
        this.store(probe, again.chunkX, again.chunkZ);
        return done + 1;
    }

    int top(int x, int z) {
        DioramaChunk chunk = this.get(x >> 4, z >> 4);
        return chunk == null ? Integer.MIN_VALUE : chunk.top[DioramaChunk.index(x & 0xF, z & 0xF)];
    }

    int ground(int x, int z) {
        DioramaChunk chunk = this.get(x >> 4, z >> 4);
        if (chunk == null) {
            return Integer.MIN_VALUE;
        }
        int at = DioramaChunk.index(x & 0xF, z & 0xF);
        if (chunk.top[at] == Integer.MIN_VALUE) {
            return Integer.MIN_VALUE;
        }
        short[] column = chunk.columns[at];
        for (int i = column.length - 1; i >= 0; --i) {
            if (!this.palette.opaque(column[i])) continue;
            return chunk.low[at] + i + 1;
        }
        return chunk.low[at];
    }

    Map<Long, DioramaChunk> snapshot(int fromChunkX, int fromChunkZ, int toChunkX, int toChunkZ) {
        HashMap<Long, DioramaChunk> out = new HashMap<Long, DioramaChunk>();
        for (int cz = fromChunkZ; cz <= toChunkZ; ++cz) {
            for (int cx = fromChunkX; cx <= toChunkX; ++cx) {
                DioramaChunk chunk = this.get(cx, cz);
                if (chunk == null) continue;
                out.put(DioramaCapture.key(cx, cz), chunk);
            }
        }
        return out;
    }

    List<Long> wanted(int chunkX, int chunkZ, int radius) {
        ArrayList<Long> out = new ArrayList<Long>();
        for (int rz = chunkZ - radius >> 3; rz <= chunkZ + radius >> 3; ++rz) {
            for (int rx = chunkX - radius >> 3; rx <= chunkX + radius >> 3; ++rx) {
                Long region = DioramaCapture.key(rx, rz);
                if (!this.requested.add(region)) continue;
                out.add(region);
            }
        }
        return out;
    }

    Map<Long, List<DioramaChunk>> takeDirty(List<DioramaChunk> evicted) {
        LinkedHashMap<Long, List<DioramaChunk>> out = new LinkedHashMap<Long, List<DioramaChunk>>();
        for (DioramaChunk chunk : evicted) {
            Long region = DioramaCapture.region(chunk);
            this.dirty.add(region);
            this.requested.remove(region);
        }
        for (Long region : this.dirty) {
            out.put(region, new ArrayList());
        }
        for (DioramaChunk chunk : this.chunks.values()) {
            List list = (List)out.get(DioramaCapture.region(chunk));
            if (list == null) continue;
            list.add(chunk);
        }
        for (DioramaChunk chunk : evicted) {
            ((List)out.get(DioramaCapture.region(chunk))).add(chunk);
        }
        this.dirty.clear();
        return out;
    }

    boolean hasDirty() {
        return !this.dirty.isEmpty();
    }

    int adopt(DioramaStore.Stored stored) {
        int[] remap = new int[stored.names.length];
        for (int i = 1; i < remap.length; ++i) {
            remap[i] = this.palette.id(stored.names[i], stored.opaque[i]);
        }
        int added = 0;
        for (DioramaChunk chunk : stored.chunks) {
            Long key = DioramaCapture.key(chunk.chunkX, chunk.chunkZ);
            if (this.chunks.containsKey(key) || this.chunks.size() >= 1024) continue;
            short[][] columns = new short[chunk.columns.length][];
            for (int c = 0; c < columns.length; ++c) {
                short[] source = chunk.columns[c];
                short[] mapped = new short[source.length];
                for (int i = 0; i < source.length; ++i) {
                    mapped[i] = (short)remap[source[i]];
                }
                columns[c] = mapped;
            }
            DioramaChunk copy = new DioramaChunk(chunk.chunkX, chunk.chunkZ, (int[])chunk.low.clone(), (int[])chunk.top.clone(), columns);
            copy.sampledAt = Long.MIN_VALUE;
            this.chunks.put(key, copy);
            ++added;
        }
        if (added > 0) {
            ++this.revision;
        }
        return added;
    }

    private void store(DioramaProbe probe, int chunkX, int chunkZ) {
        DioramaChunk fresh = DioramaChunk.sample(probe, this.palette, chunkX, chunkZ);
        fresh.sampledAt = this.ticks;
        DioramaChunk old = this.chunks.put(DioramaCapture.key(chunkX, chunkZ), fresh);
        if (old == null || old.hash != fresh.hash) {
            ++this.revision;
            this.dirty.add(DioramaCapture.region(fresh));
        }
    }

    List<DioramaChunk> evict(int chunkX, int chunkZ, int keep, int most) {
        ArrayList<DioramaChunk> out = new ArrayList<DioramaChunk>();
        Iterator<DioramaChunk> each = this.chunks.values().iterator();
        while (each.hasNext()) {
            DioramaChunk chunk = each.next();
            if (Math.abs(chunk.chunkX - chunkX) <= keep && Math.abs(chunk.chunkZ - chunkZ) <= keep) continue;
            each.remove();
            out.add(chunk);
        }
        if (this.chunks.size() > most) {
            ArrayList<DioramaChunk> all = new ArrayList<DioramaChunk>(this.chunks.values());
            Collections.sort(all, DioramaCapture.closer(chunkX, chunkZ));
            for (int i = most; i < all.size(); ++i) {
                DioramaChunk far = (DioramaChunk)all.get(i);
                this.chunks.remove(DioramaCapture.key(far.chunkX, far.chunkZ));
                out.add(far);
            }
        }
        if (!out.isEmpty()) {
            ++this.revision;
        }
        return out;
    }

    static long region(DioramaChunk chunk) {
        return DioramaCapture.key(chunk.chunkX >> 3, chunk.chunkZ >> 3);
    }

    static int regionX(long region) {
        return (int)(region >> 32);
    }

    static int regionZ(long region) {
        return (int)region;
    }

    private static Comparator<DioramaChunk> closer(final int chunkX, final int chunkZ) {
        return new Comparator<DioramaChunk>(){

            @Override
            public int compare(DioramaChunk a, DioramaChunk b) {
                long da = (long)(a.chunkX - chunkX) * (long)(a.chunkX - chunkX) + (long)(a.chunkZ - chunkZ) * (long)(a.chunkZ - chunkZ);
                long db = (long)(b.chunkX - chunkX) * (long)(b.chunkX - chunkX) + (long)(b.chunkZ - chunkZ) * (long)(b.chunkZ - chunkZ);
                return da < db ? -1 : (da > db ? 1 : 0);
            }
        };
    }

    static long key(int chunkX, int chunkZ) {
        return (long)chunkX << 32 ^ (long)chunkZ & 0xFFFFFFFFL;
    }

    private static int[][] spiral() {
        int width = 11;
        long[] keys = new long[width * width];
        int found = 0;
        for (int dx = -5; dx <= 5; ++dx) {
            for (int dz = -5; dz <= 5; ++dz) {
                keys[found++] = (long)(dx * dx + dz * dz) << 16 | (long)(dx + 5 << 8) | (long)(dz + 5);
            }
        }
        Arrays.sort(keys);
        int[][] out = new int[found][2];
        for (int i = 0; i < found; ++i) {
            out[i][0] = (int)(keys[i] >> 8 & 0xFFL) - 5;
            out[i][1] = (int)(keys[i] & 0xFFL) - 5;
        }
        return out;
    }
}

