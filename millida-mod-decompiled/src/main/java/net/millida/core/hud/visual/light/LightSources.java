/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.light;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.millida.core.hud.visual.light.LightField;

public final class LightSources {
    public static final int MAX_SOURCES = 48;
    static final int SECTION_REACH = 8;
    static final int BACKLOG = 96;
    private final long[] keys = new long[48];
    private final double[] x = new double[48];
    private final double[] y = new double[48];
    private final double[] z = new double[48];
    private final double[] luminance = new double[48];
    private final double[] distance = new double[48];
    private final Map<Long, Tracked> meshed = new HashMap<Long, Tracked>();
    private int offered;
    private int limit = 48;
    private long[] pending = new long[64];
    private int pendingCount;

    public void begin(int sourceLimit) {
        this.limit = Math.max(1, Math.min(48, sourceLimit));
        this.offered = 0;
    }

    public void offer(long key, double lightX, double lightY, double lightZ, double light, double distanceSq) {
        if (light <= 0.0) {
            return;
        }
        int slot = -1;
        for (int i = 0; i < this.offered; ++i) {
            if (this.keys[i] != key) continue;
            if (this.luminance[i] >= light) {
                return;
            }
            slot = i;
            break;
        }
        if (slot < 0) {
            if (this.offered < this.limit) {
                slot = this.offered++;
            } else {
                int farthest = 0;
                for (int i = 1; i < this.offered; ++i) {
                    if (!(this.distance[i] > this.distance[farthest])) continue;
                    farthest = i;
                }
                if (this.distance[farthest] <= distanceSq) {
                    return;
                }
                slot = farthest;
            }
        }
        this.keys[slot] = key;
        this.x[slot] = lightX;
        this.y[slot] = lightY;
        this.z[slot] = lightZ;
        this.luminance[slot] = light;
        this.distance[slot] = distanceSq;
    }

    public LightField commit(double moveThreshold) {
        for (Tracked tracked : this.meshed.values()) {
            tracked.seen = false;
        }
        boolean crowded = this.pendingCount >= 96;
        for (int i = 0; i < this.offered; ++i) {
            Long key = this.keys[i];
            Tracked tracked = this.meshed.get(key);
            if (tracked == null) {
                tracked = new Tracked();
                this.meshed.put(key, tracked);
                this.place(tracked, i);
                this.mark(tracked.x, tracked.y, tracked.z);
            } else if (!crowded && this.moved(tracked, i, moveThreshold)) {
                this.mark(tracked.x, tracked.y, tracked.z);
                this.place(tracked, i);
                this.mark(tracked.x, tracked.y, tracked.z);
            }
            tracked.seen = true;
        }
        Iterator<Tracked> all = this.meshed.values().iterator();
        while (all.hasNext()) {
            Tracked tracked = all.next();
            if (tracked.seen) continue;
            this.mark(tracked.x, tracked.y, tracked.z);
            all.remove();
        }
        if (this.offered == 0) {
            return null;
        }
        int count = this.offered;
        return new LightField(Arrays.copyOf(this.x, count), Arrays.copyOf(this.y, count), Arrays.copyOf(this.z, count), Arrays.copyOf(this.luminance, count), count);
    }

    private void place(Tracked tracked, int slot) {
        tracked.x = this.x[slot];
        tracked.y = this.y[slot];
        tracked.z = this.z[slot];
        tracked.luminance = this.luminance[slot];
    }

    private boolean moved(Tracked tracked, int slot, double threshold) {
        double dx = this.x[slot] - tracked.x;
        double dy = this.y[slot] - tracked.y;
        double dz = this.z[slot] - tracked.z;
        return tracked.luminance != this.luminance[slot] || dx * dx + dy * dy + dz * dz > threshold * threshold;
    }

    private void mark(double lightX, double lightY, double lightZ) {
        int fromX = LightSources.section(lightX - 8.0);
        int toX = LightSources.section(lightX + 8.0);
        int fromY = LightSources.section(lightY - 8.0);
        int toY = LightSources.section(lightY + 8.0);
        int fromZ = LightSources.section(lightZ - 8.0);
        int toZ = LightSources.section(lightZ + 8.0);
        for (int sx = fromX; sx <= toX; ++sx) {
            for (int sy = fromY; sy <= toY; ++sy) {
                for (int sz = fromZ; sz <= toZ; ++sz) {
                    this.queue(LightSources.pack(sx, sy, sz));
                }
            }
        }
    }

    private void queue(long section) {
        for (int i = 0; i < this.pendingCount; ++i) {
            if (this.pending[i] != section) continue;
            return;
        }
        if (this.pendingCount == this.pending.length) {
            this.pending = Arrays.copyOf(this.pending, this.pending.length * 2);
        }
        this.pending[this.pendingCount++] = section;
    }

    public int drain(int budget, long[] out) {
        int count = Math.min(Math.min(budget, out.length), this.pendingCount);
        if (count <= 0) {
            return 0;
        }
        System.arraycopy(this.pending, 0, out, 0, count);
        System.arraycopy(this.pending, count, this.pending, 0, this.pendingCount - count);
        this.pendingCount -= count;
        return count;
    }

    public int pending() {
        return this.pendingCount;
    }

    public int tracked() {
        return this.meshed.size();
    }

    public void reset() {
        this.meshed.clear();
        this.pendingCount = 0;
        this.offered = 0;
    }

    static int section(double coordinate) {
        return (int)Math.floor(coordinate) >> 4;
    }

    static long pack(int sectionX, int sectionY, int sectionZ) {
        return ((long)sectionX & 0x3FFFFFL) << 42 | ((long)sectionY & 0xFFFFFL) << 22 | (long)sectionZ & 0x3FFFFFL;
    }

    public static int sectionX(long packed) {
        return (int)(packed >> 42);
    }

    public static int sectionY(long packed) {
        return (int)(packed << 22 >> 44);
    }

    public static int sectionZ(long packed) {
        return (int)(packed << 42 >> 42);
    }

    private static final class Tracked {
        double x;
        double y;
        double z;
        double luminance;
        boolean seen;

        private Tracked() {
        }
    }
}

