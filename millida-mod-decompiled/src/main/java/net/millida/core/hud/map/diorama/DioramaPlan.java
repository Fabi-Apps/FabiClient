/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

import java.util.Arrays;
import net.millida.core.hud.map.diorama.ColumnSource;

final class DioramaPlan {
    static final int MARGIN = 1;
    static final int MAX_BELOW = 24;
    static final int MIN_HEIGHT = 8;
    static final int MAX_HEIGHT = 96;
    static final int HEADROOM = 2;
    final int originX;
    final int originZ;
    final int baseY;
    final int width;
    final int height;
    final int radius;
    final boolean round;
    final int surface;

    DioramaPlan(int originX, int originZ, int baseY, int width, int height, int radius, boolean round, int surface) {
        this.originX = originX;
        this.originZ = originZ;
        this.baseY = baseY;
        this.width = width;
        this.height = height;
        this.radius = radius;
        this.round = round;
        this.surface = surface;
    }

    int center() {
        return this.radius + 1;
    }

    boolean footprint(int x, int z) {
        int dx = x - this.center();
        int dz = z - this.center();
        if (Math.abs(dx) > this.radius || Math.abs(dz) > this.radius) {
            return false;
        }
        return !this.round || dx * dx + dz * dz <= this.radius * this.radius + this.radius;
    }

    int index(int x, int y, int z) {
        return (y * this.width + z) * this.width + x;
    }

    static DioramaPlan of(ColumnSource source, int centerX, int centerZ, int radius, boolean round) {
        int width = radius * 2 + 1 + 2;
        int originX = centerX - radius - 1;
        int originZ = centerZ - radius - 1;
        DioramaPlan shape = new DioramaPlan(originX, originZ, 0, width, 1, radius, round, 0);
        int[] tops = new int[width * width];
        int count = 0;
        int lowest = Integer.MAX_VALUE;
        int highest = Integer.MIN_VALUE;
        for (int z = 0; z < width; ++z) {
            for (int x = 0; x < width; ++x) {
                int top;
                if (!shape.footprint(x, z) || (top = source.top(originX + x, originZ + z)) == Integer.MIN_VALUE) continue;
                tops[count++] = top;
                lowest = Math.min(lowest, source.low(originX + x, originZ + z));
                highest = Math.max(highest, top);
            }
        }
        if (count == 0) {
            return null;
        }
        Arrays.sort(tops, 0, count);
        int median = tops[count / 2];
        int base = Math.max(lowest - 1, median - 24);
        int height = highest - base + 1 + 2;
        if (height > 96) {
            base = Math.max(base, Math.min(median - 32, highest + 2 - 96 + 1));
            height = 96;
        }
        height = Math.max(8, height);
        return new DioramaPlan(originX, originZ, base, width, height, radius, round, median + 1);
    }
}

