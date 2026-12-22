package com.fabiclient.mod.ui.fabi.scene;

final class NetherLobby extends Lobby {
	static final int SX = 96;
	static final int SY = 64;
	static final int SZ = 96;
	static final int LAVA_Y = 14;
	static final float[] FOREST = new float[] {20.0f, 22.0f};
	static final float[] DELTA = new float[] {74.0f, 72.0f};
	static final float[] SOUL = new float[] {76.0f, 20.0f};
	static final float[] CENTER = new float[] {48.0f, 46.0f};
	static final int BRIDGE_Z = 80;
	static final int BRIDGE_Y = 26;
	static final int BRIDGE_FROM = 6;
	static final int BRIDGE_TO = 42;
	static final int[] FALL = new int[] {74, 60};
	static final float ORBIT_RADIUS = 15.0f;
	private static final float SWAY = 0.3f;
	private final int cliff;

	NetherLobby() {
		this(new int[1]);
	}

	private NetherLobby(int[] marks) {
		super(build(marks));
		this.cliff = marks[0];
	}

	@Override
	float[] frame(SceneShot shot, float seconds) {
		return switch (shot) {
			case WORLDS -> sway(shot(FOREST[0] + 19.0f, 32.0f, FOREST[1] + 19.0f, FOREST[0], 25.0f, FOREST[1], 60.0f), seconds, SWAY);
			case SERVERS -> sway(shot(32.0f, 33.0f, 65.0f, 23.0f, 27.0f, 80.0f, 58.0f), seconds, SWAY);
			case OPTIONS -> sway(shot((float) FALL[0] - 11.0f, (float) this.cliff - 7.0f, (float) FALL[1] - 16.0f,
					FALL[0], (float) this.cliff - 9.0f, FALL[1], 60.0f), seconds, SWAY);
			default -> orbit(CENTER[0], 17.0f, CENTER[1], ORBIT_RADIUS,
					9.0f + (float) Math.sin(seconds * 0.12f) * 0.6f, 1.2f + seconds * 0.03f, -2.0f, 66.0f);
		};
	}

	@Override
	float[] intro() {
		return shot(CENTER[0], 44.0f, CENTER[1] + 26.0f, CENTER[0], 14.0f, CENTER[1], 72.0f);
	}

	@Override
	float[] hub() {
		return new float[] {CENTER[0], 34.0f, CENTER[1]};
	}

	static int ground(int x, int z) {
		float h = 11.0f + 2.0f * SceneNoise.fbm((float) x * 0.1f, 2.0f, (float) z * 0.1f);
		h = Math.max(h, island(x, z, FOREST, 15.0f, 20));
		h = Math.max(h, island(x, z, SOUL, 13.0f, 19));
		h = Math.max(h, island(x, z, DELTA, 16.0f, 17));
		float rim = Math.min(Math.min(x, 95 - x), Math.min(z, 95 - z));
		float wall = 34.0f * Math.max(0.0f, 1.0f - rim / 9.0f) * (0.7f + 0.6f * SceneNoise.fbm((float) x * 0.08f, 5.0f, (float) z * 0.08f));
		return (int) Math.max(h, 11.0f + wall);
	}

	private static float island(int x, int z, float[] center, float radius, int top) {
		float d = CaveScene.distance(x, z, center);
		float edge = radius * (0.85f + 0.3f * SceneNoise.fbm((float) x * 0.15f, 9.0f, (float) z * 0.15f));
		if (d > edge) {
			return -1.0f;
		}
		float t = 1.0f - d / edge;
		return 12.0f + (float) (top - LAVA_Y + 2) * Math.min(1.0f, t * 2.5f)
				+ 2.0f * SceneNoise.fbm((float) x * 0.2f, 7.0f, (float) z * 0.2f) * t;
	}

	static BlockScene build(int[] marks) {
		BlockSceneBuilder b = new BlockSceneBuilder(SX, SY, SZ);
		b.light("minecraft:lava", 16742960);
		b.light("minecraft:magma_block", 16734752);
		b.light("minecraft:shroomlight", 16756832, 1.2f);
		b.light("minecraft:glowstone", 16767392);
		b.light("minecraft:crying_obsidian", 10502399, 1.3f);
		b.light("minecraft:soul_fire", 6285055, 1.3f);
		b.light("minecraft:soul_lantern", 6285055, 1.3f);
		b.light("minecraft:soul_campfire", 6285055, 1.3f);
		b.light("minecraft:lantern", 16758123);
		b.light("minecraft:weeping_vines", 16744528, 0.5f);
		b.sway("minecraft:weeping_vines", 0.3f);
		b.sway("minecraft:weeping_vines_plant", 0.3f);
		b.sway("minecraft:crimson_roots", 0.3f);
		terrain(b);
		forest(b);
		soulValley(b);
		marks[0] = delta(b);
		portal(b);
		fortress(b);
		spires(b);
		BlockScene.Look look = new BlockScene.Look();
		look.ambient = new float[] {0.24f, 0.1f, 0.08f};
		look.skyGradient = true;
		look.skyTop = 1573896;
		look.skyHorizon = 6034956;
		look.fogColor = 3803911;
		look.fogStart = 16.0f;
		look.fogEnd = 88.0f;
		look.far = 200.0f;
		look.flicker = 0.08f;
		look.bloomThreshold = 0.55f;
		look.bloomStrength = 0.95f;
		look.vignette = 0.45f;
		return b.build(look);
	}

	private static void terrain(BlockSceneBuilder b) {
		for (int x = 0; x < SX; ++x) {
			for (int z = 0; z < SZ; ++z) {
				int top = Math.min(60, ground(x, z));
				for (int y = 0; y <= Math.max(top, LAVA_Y); ++y) {
					if (y > top) {
						b.set(x, y, z, "minecraft:lava");
						continue;
					}
					float vein = SceneNoise.fbm((float) x * 0.14f, (float) y * 0.14f, (float) z * 0.14f);
					b.set(x, y, z, vein > 0.7f ? "minecraft:nether_quartz_ore"
							: (vein < 0.25f ? "minecraft:nether_gold_ore" : "minecraft:netherrack"));
				}
				if (top >= LAVA_Y && top <= 15 && SceneNoise.unit(x, 3, z) < 0.25f) {
					b.set(x, top, z, "minecraft:magma_block");
				}
			}
		}
	}

	private static void forest(BlockSceneBuilder b) {
		int fx = (int) FOREST[0];
		int fz = (int) FOREST[1];
		for (int x = fx - 16; x <= fx + 16; ++x) {
			for (int z = fz - 16; z <= fz + 16; ++z) {
				int top;
				if (CaveScene.distance(x, z, FOREST) > 15.0f || (top = b.top(x, z)) <= LAVA_Y
						|| (!b.is(x, top, z, "minecraft:netherrack") && !b.is(x, top, z, "minecraft:nether_gold_ore")
								&& !b.is(x, top, z, "minecraft:nether_quartz_ore"))) {
					continue;
				}
				b.set(x, top, z, "minecraft:crimson_nylium");
				float roll = SceneNoise.unit(x, 11, z);
				if (roll < 0.14f) {
					b.place(x, top + 1, z, "minecraft:crimson_roots");
				} else if (roll < 0.18f) {
					b.place(x, top + 1, z, "minecraft:crimson_fungus");
				}
			}
		}
		int[][] fungi = new int[][] {{-6, -4, 9}, {5, -6, 7}, {-2, 6, 10}, {8, 5, 6}, {-9, 3, 6}, {1, -1, 12}};
		for (int[] each : fungi) {
			int x = fx + each[0];
			int z = fz + each[1];
			fungus(b, x, b.top(x, z) + 1, z, each[2]);
		}
	}

	static void fungus(BlockSceneBuilder b, int x, int y, int z, int height) {
		for (int i = 0; i < height; ++i) {
			b.set(x, y + i, z, "minecraft:crimson_stem[axis=y]");
		}
		int cap = y + height;
		int radius = 2 + height / 4;
		for (int dx = -radius; dx <= radius; ++dx) {
			for (int dz = -radius; dz <= radius; ++dz) {
				for (int dy = -2; dy <= 1; ++dy) {
					float shape = (float) (dx * dx + dz * dz) / (float) (radius * radius)
							+ (dy > 0 ? (float) (dy * dy) * 0.6f : 0.0f);
					boolean skirt = dy < 0 && dx * dx + dz * dz >= (radius - 1) * (radius - 1);
					if (shape > 1.05f || (dy < 0 && !skirt)) {
						continue;
					}
					String state = SceneNoise.unit(x + dx, cap + dy, z + dz) < 0.12f
							? "minecraft:shroomlight" : "minecraft:nether_wart_block";
					b.place(x + dx, cap + dy, z + dz, state);
				}
			}
		}
		for (int dx = -radius; dx <= radius; ++dx) {
			for (int dz = -radius; dz <= radius; ++dz) {
				int under = cap - 3;
				if (!b.is(x + dx, under + 1, z + dz, "minecraft:nether_wart_block")
						|| SceneNoise.unit(x + dx, 15, z + dz) > 0.4f) {
					continue;
				}
				int length = 1 + (int) (SceneNoise.unit(x + dx, 16, z + dz) * 5.0f);
				for (int i = 0; i < length; ++i) {
					int vy = under - i;
					if (!b.air(x + dx, vy, z + dz)) {
						break;
					}
					boolean last = i == length - 1 || !b.air(x + dx, vy - 1, z + dz);
					b.set(x + dx, vy, z + dz, last ? "minecraft:weeping_vines[age=20]" : "minecraft:weeping_vines_plant");
				}
			}
		}
	}

	private static void soulValley(BlockSceneBuilder b) {
		int sx = (int) SOUL[0];
		int sz = (int) SOUL[1];
		for (int x = sx - 13; x <= sx + 13; ++x) {
			for (int z = sz - 13; z <= sz + 13; ++z) {
				int top;
				if (CaveScene.distance(x, z, SOUL) > 12.0f || (top = b.top(x, z)) <= LAVA_Y) {
					continue;
				}
				b.set(x, top, z, SceneNoise.unit(x, 21, z) < 0.5f ? "minecraft:soul_soil" : "minecraft:soul_sand");
				b.set(x, top - 1, z, "minecraft:soul_soil");
				if (SceneNoise.unit(x, 22, z) < 0.05f && b.is(x, top, z, "minecraft:soul_soil")) {
					b.place(x, top + 1, z, "minecraft:soul_fire");
				}
			}
		}
		int top = b.top(sx, sz);
		for (int i = 1; i <= 6; ++i) {
			b.set(sx, top + i, sz, "minecraft:bone_block[axis=y]");
		}
		for (int dx = -3; dx <= 3; ++dx) {
			b.set(sx + dx, top + 6, sz, "minecraft:bone_block[axis=x]");
			if (Math.abs(dx) == 3) {
				for (int dy = 1; dy <= 3; ++dy) {
					b.set(sx + dx, top + 6 - dy, sz, "minecraft:bone_block[axis=y]");
				}
			}
		}
		b.place(sx + 2, b.top(sx + 2, sz + 3) + 1, sz + 3, "minecraft:soul_campfire[lit=true]");
	}

	private static int delta(BlockSceneBuilder b) {
		int dx0 = (int) DELTA[0];
		int dz0 = (int) DELTA[1];
		for (int x = dx0 - 16; x <= dx0 + 16; ++x) {
			for (int z = dz0 - 16; z <= dz0 + 16; ++z) {
				int top;
				if (CaveScene.distance(x, z, DELTA) > 15.0f || x < 0 || z < 0 || x >= SX || z >= SZ
						|| (top = b.top(x, z)) <= LAVA_Y) {
					continue;
				}
				b.set(x, top, z, SceneNoise.unit(x, 31, z) < 0.6f ? "minecraft:basalt[axis=y]" : "minecraft:blackstone");
				float pillar = SceneNoise.unit(x * 3, 32, z * 7);
				if (pillar < 0.05f) {
					int height = 2 + (int) (pillar * 120.0f);
					for (int i = 1; i <= height; ++i) {
						b.set(x, top + i, z, "minecraft:basalt[axis=y]");
					}
				} else if (pillar > 0.97f) {
					b.set(x, top, z, "minecraft:lava");
				}
			}
		}
		int cliffTop = 0;
		for (int x = FALL[0] - 4; x <= FALL[0] + 4; ++x) {
			for (int z = FALL[1] + 1; z <= FALL[1] + 5; ++z) {
				cliffTop = Math.max(cliffTop, b.top(x, z));
			}
		}
		cliffTop = Math.max(cliffTop, 36);
		for (int x = FALL[0] - 7; x <= FALL[0] + 7; ++x) {
			for (int z = FALL[1] + 1; z <= FALL[1] + 9; ++z) {
				int side = Math.abs(x - FALL[0]);
				int height = cliffTop + 1 - (side > 2 ? (int) (SceneNoise.unit(x, 40, z) * 3.0f) + side - 2 : 0)
						- Math.max(0, z - FALL[1] - 5);
				for (int y = b.top(x, z) + 1; y <= height; ++y) {
					b.set(x, y, z, SceneNoise.unit(x, y, z) < 0.5f ? "minecraft:basalt[axis=y]" : "minecraft:blackstone");
				}
			}
		}
		b.set(FALL[0], cliffTop, FALL[1] + 1, "minecraft:lava");
		b.set(FALL[0], cliffTop + 1, FALL[1] + 1, "minecraft:blackstone");
		int floor = b.top(FALL[0], FALL[1]);
		for (int y = floor + 1; y < cliffTop; ++y) {
			b.set(FALL[0], y, FALL[1] + 1, "minecraft:blackstone");
		}
		for (int y = floor + 1; y <= cliffTop; ++y) {
			b.set(FALL[0], y, FALL[1], "minecraft:lava[level=8]");
		}
		b.set(FALL[0], floor, FALL[1], "minecraft:lava");
		return cliffTop;
	}

	private static void portal(BlockSceneBuilder b) {
		int cx = (int) CENTER[0];
		int cz = (int) CENTER[1];
		int base = 16;
		for (int x = cx - 7; x <= cx + 7; ++x) {
			for (int z = cz - 7; z <= cz + 7; ++z) {
				float d = CaveScene.distance(x, z, CENTER);
				float edge = 5.5f + (SceneNoise.unit(x, 45, z) - 0.5f) * 1.5f;
				if (d > edge) {
					continue;
				}
				int top = d > edge - 1.5f ? base - 1 : base;
				for (int y = 10; y <= top; ++y) {
					float roll = SceneNoise.unit(x, y, z + 46);
					b.set(x, y, z, y == top && roll < 0.2f ? "minecraft:magma_block"
							: (y == top && roll < 0.45f ? "minecraft:blackstone" : "minecraft:netherrack"));
				}
			}
		}
		int[][] frame = new int[][] {
			{-2, 1}, {-2, 2}, {-2, 3}, {-2, 4}, {-1, 5}, {0, 5}, {1, 5}, {2, 1}, {2, 2}, {2, 4},
			{-1, 0}, {0, 0}, {1, 0}, {2, 0}, {-2, 0}
		};
		for (int[] cell : frame) {
			boolean crying = SceneNoise.unit(cell[0], cell[1], 47) < 0.4f;
			b.set(cx + cell[0], base + cell[1], cz, crying ? "minecraft:crying_obsidian" : "minecraft:obsidian");
		}
		b.set(cx + 3, base + 1, cz + 1, "minecraft:obsidian");
		b.set(cx - 3, base + 1, cz - 2, "minecraft:crying_obsidian");
		b.set(cx + 1, base, cz + 2, "minecraft:gold_block");
		b.set(cx - 2, base + 1, cz + 2, "minecraft:netherrack");
		b.place(cx - 2, base + 2, cz + 2, "minecraft:lantern");
	}

	private static void fortress(BlockSceneBuilder b) {
		for (int x = BRIDGE_FROM; x <= BRIDGE_TO; ++x) {
			for (int dz = -2; dz <= 2; ++dz) {
				int z = BRIDGE_Z + dz;
				for (int y = 27; y <= 30; ++y) {
					b.set(x, y, z, "minecraft:air");
				}
				b.set(x, BRIDGE_Y, z, "minecraft:nether_bricks");
				if (Math.abs(dz) != 2) {
					continue;
				}
				b.set(x, 27, z, (x - BRIDGE_FROM) % 5 == 0 ? "minecraft:nether_bricks" : "minecraft:nether_brick_fence");
				if ((x - BRIDGE_FROM) % 5 == 0) {
					b.set(x, 28, z, "minecraft:soul_lantern");
				}
			}
			if ((x - BRIDGE_FROM) % 10 != 5) {
				continue;
			}
			for (int dz = -2; dz <= 2; ++dz) {
				for (int y = 25; y > 0 && !b.is(x, y, BRIDGE_Z + dz, "minecraft:netherrack")
						&& !b.is(x, y, BRIDGE_Z + dz, "minecraft:nether_bricks"); --y) {
					b.set(x, y, BRIDGE_Z + dz, "minecraft:nether_bricks");
				}
			}
		}
		for (int dz = -2; dz <= 2; ++dz) {
			for (int y = 27; y <= 32; ++y) {
				if (Math.abs(dz) == 2 || y == 32) {
					b.set(BRIDGE_TO, y, BRIDGE_Z + dz, "minecraft:nether_bricks");
				}
			}
		}
		b.set(BRIDGE_TO, 31, BRIDGE_Z, "minecraft:soul_lantern[hanging=true]");
	}

	private static void spires(BlockSceneBuilder b) {
		int[][] spots = new int[][] {{12, 60}, {86, 46}, {50, 8}, {62, 88}};
		for (int[] spot : spots) {
			int x = spot[0];
			int z = spot[1];
			int top = b.top(x, z);
			int height = 8 + (x * 7 + z) % 6;
			for (int i = 1; i <= height; ++i) {
				int radius = i < height / 2 ? 1 : 0;
				for (int dx = -radius; dx <= radius; ++dx) {
					for (int dz = -radius; dz <= radius; ++dz) {
						b.set(x + dx, top + i, z + dz, "minecraft:netherrack");
					}
				}
			}
			b.set(x, top + height + 1, z, "minecraft:glowstone");
			b.set(x + 1, top + height, z, "minecraft:glowstone");
		}
	}
}
