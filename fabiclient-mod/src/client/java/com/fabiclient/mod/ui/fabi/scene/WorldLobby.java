package com.fabiclient.mod.ui.fabi.scene;

import java.util.HashSet;

final class WorldLobby extends Lobby {
	static final float SWAY = 0.25f;
	static final float DRIFT_SPEED = 0.05f;
	static final float FOG_START = 30.0f;
	static final float FOG_END = 62.0f;
	static final float FAR = 160.0f;
	private static final String[][] LIGHTS = new String[][] {
		{"minecraft:lava", "FF8A3D", "1"}, {"minecraft:magma_block", "FF6A2A", "1"},
		{"minecraft:torch", "FFB56B", "1"}, {"minecraft:wall_torch", "FFB56B", "1"},
		{"minecraft:lantern", "FFB56B", "1"}, {"minecraft:campfire", "FFA860", "1"},
		{"minecraft:soul_torch", "5FE6FF", "1.3"}, {"minecraft:soul_wall_torch", "5FE6FF", "1.3"},
		{"minecraft:soul_lantern", "5FE6FF", "1.3"}, {"minecraft:soul_campfire", "5FE6FF", "1.3"},
		{"minecraft:soul_fire", "5FE6FF", "1.3"}, {"minecraft:glowstone", "FFD9A0", "1"},
		{"minecraft:shroomlight", "FFB060", "1.2"}, {"minecraft:sea_lantern", "C8F0FF", "1"},
		{"minecraft:end_rod", "F0E8FF", "1"}, {"minecraft:redstone_torch", "FF3020", "1"},
		{"minecraft:redstone_wall_torch", "FF3020", "1"}, {"minecraft:crying_obsidian", "A040FF", "1.3"},
		{"minecraft:nether_portal", "A050FF", "1"}, {"minecraft:glow_lichen", "6FF0C0", "1.6"},
		{"minecraft:amethyst_cluster", "B070FF", "3"}, {"minecraft:sea_pickle", "9FE8D0", "1"},
		{"minecraft:jack_o_lantern", "FFB060", "1"}, {"minecraft:ochre_froglight", "F0E0B0", "1"}
	};
	private static final String[] GRASSES = new String[] {
		"short_grass", "grass", "tall_grass", "fern", "large_fern", "dead_bush",
		"seagrass", "tall_seagrass", "kelp", "kelp_plant", "bush", "firefly_bush",
		"short_dry_grass", "tall_dry_grass"
	};
	private static final String[] FLOWERS = new String[] {
		"dandelion", "poppy", "blue_orchid", "allium", "azure_bluet",
		"red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy",
		"cornflower", "lily_of_the_valley", "sunflower", "lilac", "rose_bush",
		"peony", "wither_rose", "torchflower"
	};
	private static final String[] HANGERS = new String[] {
		"vine", "weeping_vines", "weeping_vines_plant", "twisting_vines",
		"twisting_vines_plant", "cave_vines", "cave_vines_plant", "hanging_roots",
		"pale_hanging_moss"
	};
	static final float LEAF_SWAY = 0.12f;
	static final float GRASS_SWAY = 0.45f;
	static final float FLOWER_SWAY = 0.35f;
	static final float HANGING_SWAY = 0.3f;
	static final float CANE_SWAY = 0.15f;
	private final WorldShots shots;

	private WorldLobby(BlockScene scene, WorldShots shots) {
		super(scene);
		this.shots = shots;
	}

	static Lobby of(WorldSnapshot world) {
		if (world == null || world.solidCount() < WorldMemory.MIN_SOLID) {
			return null;
		}
		WorldShots found = WorldShots.find(world);
		if (found == null) {
			return null;
		}
		return new WorldLobby(scene(world), found);
	}

	static BlockScene scene(WorldSnapshot world) {
		BlockSceneBuilder b = new BlockSceneBuilder(world.width, world.height, world.depth);
		for (String[] light : LIGHTS) {
			b.light(light[0], Integer.parseInt(light[1], 16), Float.parseFloat(light[2]));
		}
		for (String paletteId : world.palette) {
			float amount = sway(paletteId);
			if (amount > 0.0f) {
				b.sway(BlockSceneBuilder.block(paletteId), amount);
			}
		}
		for (int y = 0; y < world.height; ++y) {
			for (int z = 0; z < world.depth; ++z) {
				for (int x = 0; x < world.width; ++x) {
					int n = world.cell(x, y, z);
					if (n != 0) {
						b.set(x, y, z, world.palette[n]);
					}
				}
			}
		}
		BlockScene scene = b.build(look(world));
		scene.tints(world.tints.clone());
		HashSet<String> fluids = new HashSet<>();
		for (int id = 1; id < world.palette.length; ++id) {
			if (world.has(id, WorldSnapshot.FLUID)) {
				fluids.add(world.palette[id]);
			}
		}
		boolean[] wet = new boolean[scene.paletteSize()];
		for (int i = 0; i < wet.length; ++i) {
			wet[i] = fluids.contains(scene.state(i));
		}
		scene.wet(wet);
		return scene;
	}

	static float sway(String state) {
		String name = SceneSupport.name(state);
		if (name.endsWith("_leaves")) {
			return LEAF_SWAY;
		}
		if (name.equals("sugar_cane") || name.equals("bamboo")) {
			return CANE_SWAY;
		}
		if (contains(GRASSES, name)) {
			return GRASS_SWAY;
		}
		if (contains(FLOWERS, name)) {
			return FLOWER_SWAY;
		}
		return contains(HANGERS, name) ? HANGING_SWAY : 0.0f;
	}

	private static boolean contains(String[] names, String name) {
		for (String each : names) {
			if (each.equals(name)) {
				return true;
			}
		}
		return false;
	}

	static BlockScene.Look look(WorldSnapshot world) {
		BlockScene.Look look = new BlockScene.Look();
		look.fogStart = FOG_START;
		look.fogEnd = FOG_END;
		look.far = FAR;
		if (world.dimension == WorldSnapshot.NETHER) {
			look.ambient = new float[] {0.24f, 0.1f, 0.08f};
			look.skyGradient = true;
			look.skyTop = 1573896;
			look.skyHorizon = 6034956;
			look.fogColor = 3803911;
			look.flicker = 0.08f;
			look.bloomThreshold = 0.55f;
			look.bloomStrength = 0.95f;
			look.vignette = 0.45f;
			return look;
		}
		if (world.dimension == WorldSnapshot.END) {
			look.ambient = new float[] {0.14f, 0.11f, 0.18f};
			look.skyGradient = true;
			look.skyTop = 657426;
			look.skyHorizon = 2760760;
			look.fogColor = 1709092;
			look.stars = 0.6f;
			look.bloomThreshold = 0.6f;
			look.bloomStrength = 0.8f;
			look.vignette = 0.42f;
			return look;
		}
		float angle = world.day * ((float) Math.PI * 2);
		float height = (float) Math.sin(angle);
		float daylight = Math.max(0.0f, Math.min(1.0f, height * 2.0f + 0.35f));
		float dusk = Math.max(0.0f, 1.0f - Math.abs(height) * 4.0f);
		look.openSky = true;
		look.ambient = new float[] {mix(0.11f, 0.22f, daylight), mix(0.12f, 0.23f, daylight), mix(0.18f, 0.28f, daylight)};
		look.skyLight = new float[] {mix(0.32f, 1.05f, daylight), mix(0.36f, 0.95f, daylight), mix(0.52f, 0.85f, daylight)};
		look.skyGradient = true;
		look.skyTop = blend(725030, 3963080, daylight);
		look.skyHorizon = blend(blend(1712696, 11061488, daylight), 16756858, dusk * 0.8f);
		look.fogColor = look.skyHorizon;
		look.sun = new float[] {(float) Math.cos(angle), Math.max(0.08f, Math.abs(height)), -0.3f};
		look.sunStrength = daylight;
		look.clouds = 0.3f + 0.6f * daylight;
		look.stars = 1.0f - daylight;
		look.flicker = 0.04f;
		look.bloomThreshold = 0.7f;
		look.bloomStrength = mix(0.85f, 0.55f, daylight);
		look.vignette = 0.32f;
		return look;
	}

	@Override
	float[] frame(SceneShot shot, float seconds) {
		return switch (shot) {
			case WORLDS -> sway(WorldShots.frame(this.shots.shots[0], this.shots.target, WorldShots.SHOT_FOV), seconds, SWAY);
			case SERVERS -> sway(WorldShots.frame(this.shots.shots[1], this.shots.target, WorldShots.SHOT_FOV), seconds, SWAY);
			case OPTIONS -> sway(WorldShots.frame(this.shots.shots[2], this.shots.target, WorldShots.SHOT_FOV), seconds, SWAY);
			default -> {
				float[] eye = WorldShots.orbit(this.shots.target, this.shots.title,
						this.shots.drift * (float) Math.sin(seconds * DRIFT_SPEED));
				yield sway(WorldShots.frame(eye, this.shots.target, WorldShots.TITLE_FOV), seconds, 0.15f);
			}
		};
	}

	@Override
	float[] intro() {
		return WorldShots.frame(this.shots.intro, this.shots.target, 70.0f);
	}

	@Override
	float[] hub() {
		return this.shots.hub.clone();
	}

	private static float mix(float a, float b, float t) {
		return a + (b - a) * t;
	}

	private static int blend(int a, int b, float t) {
		int r = Math.round(mix((a >> 16) & 0xFF, (b >> 16) & 0xFF, t));
		int g = Math.round(mix((a >> 8) & 0xFF, (b >> 8) & 0xFF, t));
		int bl = Math.round(mix(a & 0xFF, b & 0xFF, t));
		return (r << 16) | (g << 8) | bl;
	}
}
