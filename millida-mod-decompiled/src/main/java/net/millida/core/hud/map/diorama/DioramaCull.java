/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

import net.millida.core.hud.map.diorama.ColumnSource;
import net.millida.core.hud.map.diorama.DioramaPlan;

final class DioramaCull {
    private static final byte VOID = 0;
    private static final byte KNOWN = 1;
    private static final byte BELOW = 2;

    private DioramaCull() {
    }

    static short[] cells(DioramaPlan plan, ColumnSource source, boolean[] opaque, short filler) {
        int width = plan.width;
        int height = plan.height;
        int count = width * height * width;
        byte[] kind = new byte[count];
        short[] ids = new short[count];
        boolean[] open = new boolean[count];
        int[] queue = new int[count];
        int tail = 0;
        for (int z = 0; z < width; ++z) {
            for (int x = 0; x < width; ++x) {
                int worldZ;
                int worldX;
                int top;
                if (!plan.footprint(x, z) || (top = source.top(worldX = plan.originX + x, worldZ = plan.originZ + z)) == Integer.MIN_VALUE) continue;
                int low = source.low(worldX, worldZ);
                for (int y = 0; y < height; ++y) {
                    int worldY = plan.baseY + y;
                    int at = plan.index(x, y, z);
                    if (worldY > top) {
                        kind[at] = 1;
                        open[at] = true;
                        queue[tail++] = at;
                        continue;
                    }
                    if (worldY >= low) {
                        int id = source.id(worldX, worldY, worldZ);
                        if (id == -1) {
                            kind[at] = 2;
                            continue;
                        }
                        kind[at] = 1;
                        ids[at] = (short)id;
                        continue;
                    }
                    kind[at] = 2;
                }
            }
        }
        DioramaCull.flood(plan, kind, ids, opaque, open, queue, tail);
        short[] out = new short[count];
        for (int y = 0; y < height; ++y) {
            for (int z = 0; z < width; ++z) {
                for (int x = 0; x < width; ++x) {
                    int at = plan.index(x, y, z);
                    if (kind[at] == 0) continue;
                    out[at] = kind[at] == 1 && (open[at] || ids[at] != 0 && DioramaCull.solid(ids[at], opaque) && DioramaCull.touchesOpen(plan, open, x, y, z)) ? ids[at] : filler;
                }
            }
        }
        return out;
    }

    private static void flood(DioramaPlan plan, byte[] kind, short[] ids, boolean[] opaque, boolean[] open, int[] queue, int tail) {
        int width = plan.width;
        int height = plan.height;
        int layer = width * width;
        int head = 0;
        while (head < tail) {
            int at = queue[head++];
            int x = at % width;
            int z = at / width % width;
            int y = at / layer;
            if (x > 0) {
                tail = DioramaCull.visit(at - 1, kind, ids, opaque, open, queue, tail);
            }
            if (x < width - 1) {
                tail = DioramaCull.visit(at + 1, kind, ids, opaque, open, queue, tail);
            }
            if (z > 0) {
                tail = DioramaCull.visit(at - width, kind, ids, opaque, open, queue, tail);
            }
            if (z < width - 1) {
                tail = DioramaCull.visit(at + width, kind, ids, opaque, open, queue, tail);
            }
            if (y > 0) {
                tail = DioramaCull.visit(at - layer, kind, ids, opaque, open, queue, tail);
            }
            if (y >= height - 1) continue;
            tail = DioramaCull.visit(at + layer, kind, ids, opaque, open, queue, tail);
        }
    }

    private static int visit(int at, byte[] kind, short[] ids, boolean[] opaque, boolean[] open, int[] queue, int tail) {
        if (open[at] || kind[at] != 1 || DioramaCull.solid(ids[at], opaque)) {
            return tail;
        }
        open[at] = true;
        queue[tail] = at;
        return tail + 1;
    }

    private static boolean solid(short id, boolean[] opaque) {
        return id != 0 && (id >= opaque.length || opaque[id]);
    }

    private static boolean touchesOpen(DioramaPlan plan, boolean[] open, int x, int y, int z) {
        int width = plan.width;
        return x > 0 && open[plan.index(x - 1, y, z)] || x < width - 1 && open[plan.index(x + 1, y, z)] || z > 0 && open[plan.index(x, y, z - 1)] || z < width - 1 && open[plan.index(x, y, z + 1)] || y > 0 && open[plan.index(x, y - 1, z)] || y < plan.height - 1 && open[plan.index(x, y + 1, z)];
    }
}

