package com.fabiclient.mod.ui.fabi.scene;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class SceneSupport {
	private static final Set<String> STANDING = new HashSet<>(Arrays.asList(
		"torch", "soul_torch", "redstone_torch", "sea_pickle", "rail", "powered_rail",
		"detector_rail", "activator_rail", "pink_petals", "short_grass", "fern",
		"tall_grass", "large_fern", "dandelion", "poppy", "blue_orchid", "allium",
		"azure_bluet", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip",
		"oxeye_daisy", "cornflower", "lily_of_the_valley", "sunflower", "lilac",
		"rose_bush", "peony", "azalea", "flowering_azalea", "seagrass", "tall_seagrass",
		"kelp", "kelp_plant", "sweet_berry_bush", "dead_bush", "crimson_fungus",
		"warped_fungus", "crimson_roots", "warped_roots", "nether_sprouts",
		"twisting_vines", "twisting_vines_plant", "brown_mushroom", "red_mushroom",
		"sugar_cane", "bamboo", "snow", "lily_pad", "small_dripleaf", "big_dripleaf",
		"big_dripleaf_stem", "cactus", "flower_pot", "potted_cherry_sapling"
	));
	private static final String[] STANDING_SUFFIXES = new String[] {
		"_carpet", "_coral", "_coral_fan", "_sapling", "_candle", "_pressure_plate", "_sign"
	};
	private static final Set<String> HANGING = new HashSet<>(Arrays.asList(
		"spore_blossom", "hanging_roots", "weeping_vines", "weeping_vines_plant",
		"cave_vines", "cave_vines_plant", "pale_hanging_moss"
	));
	private static final Set<String> BACKED = new HashSet<>(Arrays.asList(
		"wall_torch", "soul_wall_torch", "redstone_wall_torch", "amethyst_cluster",
		"large_amethyst_bud", "medium_amethyst_bud", "small_amethyst_bud", "end_rod",
		"ladder", "tripwire_hook"
	));
	private static final String[] BACKED_SUFFIXES = new String[] {
		"_coral_wall_fan", "_wall_banner", "_wall_sign"
	};
	private static final Set<String> FACED = new HashSet<>(Arrays.asList(
		"glow_lichen", "vine", "sculk_vein", "resin_clump"
	));
	private static final Set<String> SOFT = new HashSet<>(Arrays.asList(
		"air", "water", "lava", "fire", "soul_fire", "lantern", "soul_lantern",
		"chain", "candle", "pointed_dripstone", "glow_lichen", "vine", "cobweb",
		"nether_portal", "end_gateway", "bubble_column"
	));

	private SceneSupport() {
	}

	static List<String> unsupported(BlockScene scene) {
		List<String> found = new ArrayList<>();
		for (int y = 0; y < scene.height; ++y) {
			for (int z = 0; z < scene.depth; ++z) {
				for (int x = 0; x < scene.width; ++x) {
					String state = scene.state(scene.cell(x, y, z));
					for (int dir : needs(state)) {
						if (holds(scene, state, x + Dirs.DX[dir], y + Dirs.DY[dir], z + Dirs.DZ[dir])) continue;
						found.add(state + " at " + x + "," + y + "," + z + " has nothing " + Dirs.NAME[dir]);
					}
				}
			}
		}
		return found;
	}

	static int[] needs(String state) {
		String block = name(state);
		Map<String, String> props = properties(state);
		if (block.equals("lantern") || block.equals("soul_lantern")) {
			return new int[] {"true".equals(props.get("hanging")) ? Dirs.UP : Dirs.DOWN};
		}
		if (block.equals("pointed_dripstone")) {
			return new int[] {"down".equals(props.get("vertical_direction")) ? Dirs.UP : Dirs.DOWN};
		}
		if (HANGING.contains(block)) {
			return new int[] {Dirs.UP};
		}
		if (BACKED.contains(block) || endsWith(block, BACKED_SUFFIXES)) {
			int facing = Dirs.named(props.get("facing"));
			return facing < 0 ? new int[0] : new int[] {Dirs.opposite(facing)};
		}
		if (FACED.contains(block)) {
			List<Integer> faces = new ArrayList<>();
			for (int dir = 0; dir < Dirs.NAME.length; ++dir) {
				if (!"true".equals(props.get(Dirs.NAME[dir]))) continue;
				faces.add(dir);
			}
			int[] out = new int[faces.size()];
			for (int i = 0; i < out.length; ++i) {
				out[i] = faces.get(i);
			}
			return out;
		}
		if (STANDING.contains(block) || endsWith(block, STANDING_SUFFIXES)) {
			return new int[] {Dirs.DOWN};
		}
		return new int[0];
	}

	static boolean sturdy(String state) {
		String block = name(state);
		return !SOFT.contains(block) && needs(state).length == 0;
	}

	private static boolean holds(BlockScene scene, String state, int x, int y, int z) {
		if (!scene.inside(x, y, z)) {
			return true;
		}
		String neighbour = scene.state(scene.cell(x, y, z));
		if (sturdy(neighbour)) {
			return true;
		}
		return family(name(neighbour)).equals(family(name(state)));
	}

	static String name(String state) {
		String block = BlockSceneBuilder.block(state);
		int colon = block.indexOf(':');
		return colon < 0 ? block : block.substring(colon + 1);
	}

	private static String family(String block) {
		return block.endsWith("_plant") ? block.substring(0, block.length() - "_plant".length()) : block;
	}

	private static boolean endsWith(String block, String[] suffixes) {
		for (String suffix : suffixes) {
			if (!block.endsWith(suffix)) continue;
			return true;
		}
		return false;
	}

	static Map<String, String> properties(String state) {
		Map<String, String> out = new HashMap<>();
		int open = state.indexOf('[');
		int close = state.lastIndexOf(']');
		if (open < 0 || close < open) {
			return out;
		}
		for (String pair : state.substring(open + 1, close).split(",")) {
			int equals = pair.indexOf('=');
			if (equals <= 0) continue;
			out.put(pair.substring(0, equals).trim(), pair.substring(equals + 1).trim());
		}
		return out;
	}
}
