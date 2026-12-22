package com.fabiclient.mod.ui.fabi.scene;

final class AutumnLobby extends Lobby {
	static final int SX = 96;
	static final int SY = 64;
	static final int SZ = 96;
	static final int WATER_Y = 13;
	static final int BASE = 16;
	static final int BRIDGE_Z = 30;
	static final float[] CENTER = new float[] {48.0f, 50.0f};
	static final float[] PATCH = new float[] {32.0f, 72.0f};
	static final float ORBIT = 20.0f;
	private static final float RING = SeasonKit.ring(AutumnLobby::ground, CENTER, ORBIT);
	private static final float SWAY = 0.3f;
	private static final float[][] HEROES = new float[][] {{24.0f, 70.0f}, {74.0f, 64.0f}, {70.0f, 20.0f}};
	private static final int[] HERO_COLORS = new int[] {15237148, 12991006, 15249960};
	private static final float[][] EYES = new float[][] {{72.0f, 40.0f}, {60.0f, 80.0f}, {20.0f, 50.0f}};
	private static final String OAK = "minecraft:oak_leaves[persistent=true]";
	private static final String BIRCH = "minecraft:birch_leaves[persistent=true]";
	private static final String[] CARPET = new String[] {"orange_carpet", "red_carpet", "yellow_carpet", "brown_carpet"};

	AutumnLobby() {
		super(build());
	}

	@Override
	float[] frame(SceneShot shot, float seconds) {
		return switch (shot) {
			case WORLDS -> sway(eye(EYES[0], 3.5f, river(BRIDGE_Z), 16.0f, BRIDGE_Z, 58.0f), seconds, SWAY);
			case SERVERS -> sway(eye(EYES[1], 4.0f, river(66.0f), 14.0f, 66.0f, 58.0f), seconds, SWAY);
			case OPTIONS -> sway(eye(EYES[2], 3.0f, PATCH[0], (float) ground((int) PATCH[0], (int) PATCH[1]) + 2.0f, PATCH[1], 60.0f), seconds, SWAY);
			default -> orbit(CENTER[0], RING, CENTER[1], ORBIT,
					8.0f + (float) Math.sin(seconds * 0.12f) * 0.4f, 2.4f + seconds * 0.025f, 2.0f, 64.0f);
		};
	}

	private static float[] eye(float[] at, float above, float tx, float ty, float tz, float fov) {
		return shot(at[0], (float) ground((int) at[0], (int) at[1]) + 1.0f + above, at[1], tx, ty, tz, fov);
	}

	@Override
	float[] intro() {
		return shot(CENTER[0], 52.0f, CENTER[1] + 42.0f, CENTER[0], WATER_Y, CENTER[1], 70.0f);
	}

	@Override
	float[] hub() {
		return new float[] {CENTER[0], 62.0f, CENTER[1]};
	}

	static float river(float z) {
		return 46.0f + 8.0f * (float) Math.sin(0.07f * z + 0.4f) + (90.0f - z) * 0.08f;
	}

	static float halfWidth(int z) {
		return 2.3f + 0.7f * (float) Math.sin((float) z * 0.21f + 1.0f);
	}

	static float water(int x, int z) {
		float dry = Math.max(0.0f, 8.0f - (float) Math.min(z, 95 - z)) * 0.45f;
		return Math.abs((float) x + 0.5f - river(z)) - halfWidth(z) + dry;
	}

	static int ground(int x, int z) {
		float away = water(x, z);
		if (away < 0.0f) {
			return 11;
		}
		float rim = Math.min(Math.min(x, 95 - x), Math.min(z, 95 - z));
		float hills = 16.0f + 4.0f * SceneNoise.fbm((float) x * 0.05f, 4.0f, (float) z * 0.05f)
				+ 9.0f * Math.max(0.0f, 1.0f - rim / 20.0f);
		float blend = SeasonKit.smooth((away - 1.2f) / 8.0f);
		return Math.min(54, (int) (14.0f + (hills - 14.0f) * blend));
	}

	private static boolean path(int x, int z) {
		return z > 6 && z < 90 && Math.abs((float) x + 0.5f - (river(z) - 9.0f - 1.5f * (float) Math.sin((float) z * 0.12f))) < 1.4f;
	}

	static BlockScene build() {
		BlockSceneBuilder b = new BlockSceneBuilder(SX, SY, SZ);
		b.light("minecraft:lantern", 16758123);
		b.sway("minecraft:oak_leaves", 0.12f);
		b.sway("minecraft:birch_leaves", 0.12f);
		b.sway("minecraft:short_grass", 0.45f);
		b.sway("minecraft:tall_grass", 0.45f);
		b.sway("minecraft:fern", 0.35f);
		terrain(b);
		bridge(b);
		harvest(b);
		trees(b);
		litter(b);
		BlockScene.Look look = new BlockScene.Look();
		look.openSky = true;
		look.ambient = new float[] {0.28f, 0.25f, 0.3f};
		look.skyLight = new float[] {0.86f, 0.7f, 0.54f};
		look.skyGradient = true;
		look.skyTop = 6063569;
		look.skyHorizon = 16437657;
		look.fogColor = 15581839;
		look.sun = new float[] {-0.75f, 0.2f, 0.4f};
		look.sunStrength = 0.85f;
		look.clouds = 0.5f;
		look.fogStart = 36.0f;
		look.fogEnd = 125.0f;
		look.far = 260.0f;
		look.flicker = 0.04f;
		look.bloomThreshold = 0.78f;
		look.bloomStrength = 0.42f;
		look.vignette = 0.3f;
		BlockScene scene = b.build(look);
		SeasonKit.tints(scene,
				(x, z) -> SeasonKit.mix(12824124, 10463290, SceneNoise.fbm((float) x * 0.06f, 5.0f, (float) z * 0.06f)),
				AutumnLobby::leafColor, null);
		return scene;
	}

	static int leafColor(int x, int z) {
		for (int i = 0; i < HEROES.length; ++i) {
			if (SeasonKit.near(x, z, HEROES[i][0], HEROES[i][1], 8.0f)) {
				return HERO_COLORS[i];
			}
		}
		float f = SceneNoise.fbm((float) x * 0.07f + 3.0f, 11.0f, (float) z * 0.07f)
				+ (SceneNoise.unit(x / 4, 12, z / 4) - 0.5f) * 0.18f;
		if (f < 0.42f) {
			return SeasonKit.mix(14858538, 15178274, (f - 0.3f) / 0.12f);
		}
		return f < 0.55f ? SeasonKit.mix(15178274, 13322782, (f - 0.42f) / 0.13f)
				: SeasonKit.mix(13322782, 10235418, (f - 0.55f) / 0.15f);
	}

	private static void terrain(BlockSceneBuilder b) {
		for (int x = 0; x < SX; ++x) {
			for (int z = 0; z < SZ; ++z) {
				int top = ground(x, z);
				float away = water(x, z);
				for (int y = 0; y <= top; ++y) {
					String surface = away < 0.0f ? "minecraft:sand"
							: (away < 1.2f ? (SceneNoise.unit(x, 2, z) < 0.5f ? "minecraft:gravel" : "minecraft:coarse_dirt")
									: (path(x, z) ? "minecraft:dirt_path" : "minecraft:grass_block"));
					b.set(x, y, z, y < top - 5 ? "minecraft:stone" : (y < top - 2 ? "minecraft:dirt" : surface));
				}
				if (away < 0.0f) {
					for (int y = top + 1; y <= WATER_Y; ++y) {
						b.set(x, y, z, "minecraft:water");
					}
				}
			}
		}
	}

	private static void bridge(BlockSceneBuilder b) {
		int from = (int) (river(BRIDGE_Z) - halfWidth(BRIDGE_Z)) - 2;
		int to = (int) (river(BRIDGE_Z) + halfWidth(BRIDGE_Z)) + 2;
		for (int x = from; x <= to; ++x) {
			for (int z = BRIDGE_Z; z <= BRIDGE_Z + 1; ++z) {
				b.set(x, 14, z, "minecraft:spruce_planks");
			}
		}
		int length = to - from + 1;
		for (int i = 0; i < length; ++i) {
			for (int k : new int[] {0, 3}) {
				b.set(from + i, 15, 29 + k, "minecraft:spruce_fence[east=" + (i + 1 < length)
						+ ",north=false,south=false,west=" + (i > 0) + "]");
			}
		}
		b.set(from, 16, 29, "minecraft:lantern[hanging=false]");
		b.set(to, 16, 32, "minecraft:lantern[hanging=false]");
	}

	private static void harvest(BlockSceneBuilder b) {
		int px = (int) PATCH[0];
		int pz = (int) PATCH[1];
		String[] things = new String[] {
			"minecraft:pumpkin", "minecraft:hay_block[axis=y]", "minecraft:carved_pumpkin[facing=south]",
			"minecraft:pumpkin", "minecraft:hay_block[axis=x]", "minecraft:pumpkin", "minecraft:carved_pumpkin[facing=east]"
		};
		for (int i = 0; i < things.length; ++i) {
			int x = px - 2 + (i * 3) % 5;
			int z = pz - 2 + (i * 2) % 5;
			if (path(x, z) || water(x, z) < 2.0f) {
				continue;
			}
			int top = b.top(x, z);
			b.set(x, top + 1, z, things[i]);
			if (i == 0 || i == 3) {
				b.set(x, top + 2, z, "minecraft:hay_block[axis=y]");
			}
		}
		int top = b.top(px + 3, pz - 3);
		b.set(px + 3, top + 1, pz - 3, "minecraft:spruce_fence");
		b.set(px + 3, top + 2, pz - 3, "minecraft:spruce_fence");
		b.set(px + 3, top + 3, pz - 3, "minecraft:lantern[hanging=false]");
	}

	private static void trees(BlockSceneBuilder b) {
		for (float[] hero : HEROES) {
			oak(b, (int) hero[0], (int) hero[1], 9, 5, 4);
		}
		for (int cx = 0; cx < 12; ++cx) {
			for (int cz = 0; cz < 12; ++cz) {
				int x = cx * 8 + 1 + (int) (SceneNoise.unit(cx, 41, cz) * 7.0f);
				int z = cz * 8 + 1 + (int) (SceneNoise.unit(cx, 42, cz) * 7.0f);
				float clump = SceneNoise.fbm((float) x * 0.06f, 9.0f, (float) z * 0.06f);
				float keep = 0.25f + 1.1f * (clump - 0.3f);
				int top = ground(x, z);
				if (x < 5 || z < 5 || x > 90 || z > 90
						|| SceneNoise.unit(cx, 43, cz) > keep || reserved(x, z)
						|| !b.is(x, top, z, "minecraft:grass_block") || !b.air(x, top + 1, z)) {
					continue;
				}
				float kind = SceneNoise.unit(cx, 44, cz);
				int height = 5 + (int) (SceneNoise.unit(cx, 45, cz) * 5.0f);
				if (kind < 0.28f) {
					birch(b, x, z, height + 1);
				} else {
					oak(b, x, z, height, 3 + (int) (SceneNoise.unit(cx, 46, cz) * 2.0f), 3);
				}
			}
		}
	}

	private static boolean reserved(int x, int z) {
		for (float[] hero : HEROES) {
			if (SeasonKit.near(x, z, hero[0], hero[1], 8.0f)) {
				return true;
			}
		}
		for (float[] eye : EYES) {
			if (SeasonKit.near(x, z, eye[0], eye[1], 8.0f)) {
				return true;
			}
		}
		return water(x, z) < 3.0f
				|| path(x, z) || path(x + 2, z) || path(x - 2, z)
				|| CaveScene.distance(x, z, CENTER) < 11.0f
				|| Math.abs(CaveScene.distance(x, z, CENTER) - ORBIT) < 9.0f
				|| SeasonKit.near(x, z, PATCH[0], PATCH[1], 6.0f)
				|| Math.abs((float) (z - BRIDGE_Z) - 0.5f) < 4.0f;
	}

	private static void oak(BlockSceneBuilder b, int x, int z, int height, int radius, int tall) {
		int top = ground(x, z);
		float lean = SceneNoise.unit(x, 47, z);
		for (int i = 1; i <= height; ++i) {
			b.set(x, top + i, z, "minecraft:oak_log[axis=y]");
		}
		int ox = lean < 0.33f ? 1 : (lean > 0.66f ? -1 : 0);
		b.set(x + ox, top + height, z, "minecraft:oak_log[axis=y]");
		SeasonKit.crown(b, x + ox, top + height + 1, z, radius, tall, OAK);
		SeasonKit.crown(b, x - ox * 2, top + height - 1, z + 1, Math.max(2, radius - 2), 2, OAK);
	}

	private static void birch(BlockSceneBuilder b, int x, int z, int height) {
		int top = ground(x, z);
		for (int i = 1; i <= height; ++i) {
			b.set(x, top + i, z, "minecraft:birch_log[axis=y]");
		}
		SeasonKit.crown(b, x, top + height + 1, z, 2, 3, BIRCH);
	}

	private static void litter(BlockSceneBuilder b) {
		for (int x = 1; x < 95; ++x) {
			for (int z = 1; z < 95; ++z) {
				int top = ground(x, z);
				if (!b.is(x, top, z, "minecraft:grass_block") || !b.air(x, top + 1, z)) {
					continue;
				}
				boolean shaded = false;
				for (int y = top + 3; y <= top + 13 && !shaded; ++y) {
					shaded = b.is(x, y, z, "minecraft:oak_leaves") || b.is(x, y, z, "minecraft:birch_leaves");
				}
				float roll = SceneNoise.unit(x, 111, z);
				if ((shaded && roll < 0.5f) || roll < 0.05f) {
					float pick = SceneNoise.fbm((float) x * 0.2f, 13.0f, (float) z * 0.2f);
					b.set(x, top + 1, z, "minecraft:" + CARPET[(int) (pick * 4.0f * 1.2f) % 4]);
				} else if (roll < 0.2f) {
					b.set(x, top + 1, z, "minecraft:short_grass");
				} else if (roll < 0.23f && b.air(x, top + 2, z)) {
					b.set(x, top + 1, z, "minecraft:tall_grass[half=lower]");
					b.set(x, top + 2, z, "minecraft:tall_grass[half=upper]");
				} else if (roll < 0.25f) {
					b.set(x, top + 1, z, "minecraft:fern");
				} else if (roll < 0.26f) {
					b.set(x, top + 1, z, roll < 0.255f ? "minecraft:brown_mushroom" : "minecraft:red_mushroom");
				}
			}
		}
	}
}
