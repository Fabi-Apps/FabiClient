/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import net.millida.core.hud.visual.scene.WorldMemory;
import net.millida.core.hud.visual.scene.WorldSnapshot;

final class WorldCut {
    static final int KEEP_LAYERS = 6;
    static final Clock SYSTEM = new Clock(){

        @Override
        public long nanos() {
            return System.nanoTime();
        }
    };

    private WorldCut() {
    }

    static Grab grab(WorldMemory.Spot spot, long budgetNanos, Clock clock) {
        int x;
        int z;
        int width = 64;
        int height = 36;
        int depth = 64;
        int baseX = (int)Math.floor(spot.x) - width / 2;
        int baseY = (int)Math.floor(spot.y) - 12;
        int baseZ = (int)Math.floor(spot.z) - depth / 2;
        WorldMemory.Sight sight = spot.sight;
        Object[] states = new Object[width * height * depth];
        int[] surface = new int[width * depth];
        Arrays.fill(surface, -1);
        long deadline = clock.nanos() + budgetNanos;
        for (int y = 0; y < height; ++y) {
            for (z = 0; z < depth; ++z) {
                if (clock.nanos() - deadline > 0L) {
                    return null;
                }
                for (x = 0; x < width; ++x) {
                    Object state = sight.block(baseX + x, baseY + y, baseZ + z);
                    if (state == null || sight.air(state)) continue;
                    states[(y * depth + z) * width + x] = state;
                    surface[z * width + x] = y;
                }
            }
        }
        int[] tints = new int[width * depth * 4];
        for (z = 0; z < depth; ++z) {
            if (clock.nanos() - deadline > 0L) {
                return null;
            }
            for (x = 0; x < width; ++x) {
                int top = surface[z * width + x];
                int y = baseY + (top < 0 ? 12 : top);
                for (int kind = 0; kind < 4; ++kind) {
                    int tint = sight.tint(kind, baseX + x, y, baseZ + z);
                    tints[(z * width + x) * 4 + kind] = tint == -1 ? -1 : tint & 0xFFFFFF;
                }
            }
        }
        return new Grab(spot, baseX, baseY, baseZ, states, tints);
    }

    static WorldSnapshot build(Grab grab, long savedAt) {
        int width = 64;
        int height = 36;
        int depth = 64;
        WorldMemory.Spot spot = grab.spot;
        WorldMemory.Sight sight = spot.sight;
        IdentityHashMap<Object, Integer> ids = new IdentityHashMap<Object, Integer>();
        ArrayList<String> names = new ArrayList<String>();
        ArrayList<Byte> flags = new ArrayList<Byte>();
        names.add("minecraft:air");
        flags.add((byte)0);
        short[] cells = new short[grab.states.length];
        for (int at = 0; at < cells.length; ++at) {
            Object state = grab.states[at];
            if (state == null) continue;
            Integer known = (Integer)ids.get(state);
            if (known == null) {
                String name = sight.name(state);
                if (names.size() >= 4096 || name == null || name.isEmpty() || name.length() > 512) {
                    known = 0;
                } else {
                    known = names.size();
                    names.add(name);
                    int flag = (sight.opaque(state) ? 1 : 0) | (sight.fluid(state) ? 2 : 0) | (sight.emission(state) > 0 ? 4 : 0);
                    flags.add((byte)flag);
                }
                ids.put(state, known);
            }
            cells[at] = (short)known.intValue();
        }
        String[] palette = names.toArray(new String[0]);
        byte[] flagArray = new byte[palette.length];
        for (int i = 0; i < palette.length; ++i) {
            flagArray[i] = (Byte)flags.get(i);
        }
        WorldCut.bury(cells, flagArray, width, height, depth);
        float day = (float)((double)Math.floorMod(spot.dayTime, 24000L) / 24000.0);
        return new WorldSnapshot(spot.key, savedAt, width, height, depth, (float)(spot.x - (double)grab.baseX), (float)(spot.y - (double)grab.baseY), (float)(spot.z - (double)grab.baseZ), (float)(-Math.toRadians(spot.yawDegrees)), spot.dimension, day, palette, flagArray, cells, (int[])grab.tints.clone());
    }

    static void bury(short[] cells, byte[] flags, int width, int height, int depth) {
        int[] surface = new int[width * depth];
        Arrays.fill(surface, -1);
        for (int y = 0; y < height; ++y) {
            for (int z = 0; z < depth; ++z) {
                for (int x = 0; x < width; ++x) {
                    if (cells[(y * depth + z) * width + x] == 0) continue;
                    surface[z * width + x] = y;
                }
            }
        }
        boolean[] hidden = new boolean[cells.length];
        int[] tally = new int[flags.length];
        for (int y = 1; y < height - 1; ++y) {
            for (int z = 1; z < depth - 1; ++z) {
                for (int x = 1; x < width - 1; ++x) {
                    int at = (y * depth + z) * width + x;
                    if (y > surface[z * width + x] - 6 || !WorldCut.solid(cells[at], flags) || (flags[cells[at]] & 4) != 0 || !WorldCut.solid(cells[at - 1], flags) || !WorldCut.solid(cells[at + 1], flags) || !WorldCut.solid(cells[at - width], flags) || !WorldCut.solid(cells[at + width], flags) || !WorldCut.solid(cells[at - width * depth], flags) || !WorldCut.solid(cells[at + width * depth], flags)) continue;
                    hidden[at] = true;
                    short s = cells[at];
                    tally[s] = tally[s] + 1;
                }
            }
        }
        int filler = -1;
        for (int id = 1; id < tally.length; ++id) {
            if (tally[id] <= 0 || filler >= 0 && tally[id] <= tally[filler]) continue;
            filler = id;
        }
        if (filler < 0) {
            return;
        }
        for (int at = 0; at < cells.length; ++at) {
            if (!hidden[at]) continue;
            cells[at] = (short)filler;
        }
    }

    private static boolean solid(short id, byte[] flags) {
        return id != 0 && (flags[id] & 1) != 0;
    }

    static interface Clock {
        public long nanos();
    }

    static final class Grab {
        final WorldMemory.Spot spot;
        final int baseX;
        final int baseY;
        final int baseZ;
        final Object[] states;
        final int[] tints;

        Grab(WorldMemory.Spot spot, int baseX, int baseY, int baseZ, Object[] states, int[] tints) {
            this.spot = spot;
            this.baseX = baseX;
            this.baseY = baseY;
            this.baseZ = baseZ;
            this.states = states;
            this.tints = tints;
        }
    }
}

