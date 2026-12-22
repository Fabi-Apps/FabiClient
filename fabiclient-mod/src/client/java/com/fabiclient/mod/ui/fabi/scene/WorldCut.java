package com.fabiclient.mod.ui.fabi.scene;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;

final class WorldCut {
	static final int KEEP_LAYERS = 6;
	static final Clock SYSTEM = System::nanoTime;

	private WorldCut() {
	}

	static Grab grab(WorldMemory.Spot spot, long budgetNanos, Clock clock) {
		int width = WorldSnapshot.WIDTH;
		int height = WorldSnapshot.HEIGHT;
		int depth = WorldSnapshot.DEPTH;
		int baseX = (int) Math.floor(spot.x) - width / 2;
		int baseY = (int) Math.floor(spot.y) - WorldSnapshot.BELOW;
		int baseZ = (int) Math.floor(spot.z) - depth / 2;
		WorldMemory.Sight sight = spot.sight;
		Object[] states = new Object[width * height * depth];
		int[] surface = new int[width * depth];
		Arrays.fill(surface, -1);
		long deadline = clock.nanos() + budgetNanos;
		for (int y = 0; y < height; ++y) {
			for (int z = 0; z < depth; ++z) {
				if (clock.nanos() - deadline > 0L) {
					return null;
				}
				for (int x = 0; x < width; ++x) {
					Object state = sight.block(baseX + x, baseY + y, baseZ + z);
					if (state == null || sight.air(state)) {
						continue;
					}
					states[(y * depth + z) * width + x] = state;
					surface[z * width + x] = y;
				}
			}
		}
		int[] tints = new int[width * depth * 4];
		for (int z = 0; z < depth; ++z) {
			if (clock.nanos() - deadline > 0L) {
				return null;
			}
			for (int x = 0; x < width; ++x) {
				int top = surface[z * width + x];
				int y = baseY + (top < 0 ? WorldSnapshot.BELOW : top);
				for (int kind = 0; kind < 4; ++kind) {
					int tint = sight.tint(kind, baseX + x, y, baseZ + z);
					tints[(z * width + x) * 4 + kind] = tint == -1 ? -1 : tint & 0xFFFFFF;
				}
			}
		}
		return new Grab(spot, baseX, baseY, baseZ, states, tints);
	}

	static WorldSnapshot build(Grab grab, long savedAt) {
		int width = WorldSnapshot.WIDTH;
		int height = WorldSnapshot.HEIGHT;
		int depth = WorldSnapshot.DEPTH;
		WorldMemory.Spot spot = grab.spot;
		WorldMemory.Sight sight = spot.sight;
		IdentityHashMap<Object, Integer> ids = new IdentityHashMap<>();
		ArrayList<String> names = new ArrayList<>();
		ArrayList<Byte> flags = new ArrayList<>();
		names.add(WorldSnapshot.AIR);
		flags.add((byte) 0);
		short[] cells = new short[grab.states.length];
		for (int at = 0; at < cells.length; ++at) {
			Object state = grab.states[at];
			if (state == null) {
				continue;
			}
			Integer known = ids.get(state);
			if (known == null) {
				String name = sight.name(state);
				if (names.size() >= WorldSnapshot.MAX_PALETTE || name == null || name.isEmpty() || name.length() > WorldSnapshot.MAX_STATE_CHARS) {
					known = 0;
				} else {
					known = names.size();
					names.add(name);
					int flag = (sight.opaque(state) ? WorldSnapshot.OPAQUE : 0)
							| (sight.fluid(state) ? WorldSnapshot.FLUID : 0)
							| (sight.emission(state) > 0 ? WorldSnapshot.EMITS : 0);
					flags.add((byte) flag);
				}
				ids.put(state, known);
			}
			cells[at] = (short) known.intValue();
		}
		String[] palette = names.toArray(new String[0]);
		byte[] flagArray = new byte[palette.length];
		for (int i = 0; i < palette.length; ++i) {
			flagArray[i] = flags.get(i);
		}
		bury(cells, flagArray, width, height, depth);
		float day = (float) ((double) Math.floorMod(spot.dayTime, 24000L) / 24000.0);
		return new WorldSnapshot(spot.key, savedAt, width, height, depth,
				(float) (spot.x - (double) grab.baseX),
				(float) (spot.y - (double) grab.baseY),
				(float) (spot.z - (double) grab.baseZ),
				(float) (-Math.toRadians(spot.yawDegrees)),
				spot.dimension, day, palette, flagArray, cells, grab.tints.clone());
	}

	static void bury(short[] cells, byte[] flags, int width, int height, int depth) {
		int[] surface = new int[width * depth];
		Arrays.fill(surface, -1);
		for (int y = 0; y < height; ++y) {
			for (int z = 0; z < depth; ++z) {
				for (int x = 0; x < width; ++x) {
					if (cells[(y * depth + z) * width + x] != 0) {
						surface[z * width + x] = y;
					}
				}
			}
		}
		boolean[] hidden = new boolean[cells.length];
		int[] tally = new int[flags.length];
		for (int y = 1; y < height - 1; ++y) {
			for (int z = 1; z < depth - 1; ++z) {
				for (int x = 1; x < width - 1; ++x) {
					int at = (y * depth + z) * width + x;
					if (y > surface[z * width + x] - KEEP_LAYERS
							|| !solid(cells[at], flags)
							|| (flags[cells[at]] & WorldSnapshot.EMITS) != 0
							|| !solid(cells[at - 1], flags) || !solid(cells[at + 1], flags)
							|| !solid(cells[at - width], flags) || !solid(cells[at + width], flags)
							|| !solid(cells[at - width * depth], flags) || !solid(cells[at + width * depth], flags)) {
						continue;
					}
					hidden[at] = true;
					tally[cells[at]]++;
				}
			}
		}
		int filler = -1;
		for (int id = 1; id < tally.length; ++id) {
			if (tally[id] > 0 && (filler < 0 || tally[id] > tally[filler])) {
				filler = id;
			}
		}
		if (filler < 0) {
			return;
		}
		for (int at = 0; at < cells.length; ++at) {
			if (hidden[at]) {
				cells[at] = (short) filler;
			}
		}
	}

	private static boolean solid(short id, byte[] flags) {
		return id != 0 && (flags[id] & WorldSnapshot.OPAQUE) != 0;
	}

	interface Clock {
		long nanos();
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
