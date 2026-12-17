/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.BlockSceneBuilder;
import net.millida.core.hud.visual.scene.Dirs;

final class SceneSupport {
    private static final Set<String> STANDING = new HashSet<String>(Arrays.asList("torch", "soul_torch", "redstone_torch", "sea_pickle", "rail", "powered_rail", "detector_rail", "activator_rail", "pink_petals", "short_grass", "fern", "tall_grass", "large_fern", "dandelion", "poppy", "blue_orchid", "allium", "azure_bluet", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy", "cornflower", "lily_of_the_valley", "sunflower", "lilac", "rose_bush", "peony", "azalea", "flowering_azalea", "seagrass", "tall_seagrass", "kelp", "kelp_plant", "sweet_berry_bush", "dead_bush", "crimson_fungus", "warped_fungus", "crimson_roots", "warped_roots", "nether_sprouts", "twisting_vines", "twisting_vines_plant", "brown_mushroom", "red_mushroom", "sugar_cane", "bamboo", "snow", "lily_pad", "small_dripleaf", "big_dripleaf", "big_dripleaf_stem", "cactus", "flower_pot", "potted_cherry_sapling"));
    private static final String[] STANDING_SUFFIXES = new String[]{"_carpet", "_coral", "_coral_fan", "_sapling", "_candle", "_pressure_plate", "_sign"};
    private static final Set<String> HANGING = new HashSet<String>(Arrays.asList("spore_blossom", "hanging_roots", "weeping_vines", "weeping_vines_plant", "cave_vines", "cave_vines_plant", "pale_hanging_moss"));
    private static final Set<String> BACKED = new HashSet<String>(Arrays.asList("wall_torch", "soul_wall_torch", "redstone_wall_torch", "amethyst_cluster", "large_amethyst_bud", "medium_amethyst_bud", "small_amethyst_bud", "end_rod", "ladder", "tripwire_hook"));
    private static final String[] BACKED_SUFFIXES = new String[]{"_coral_wall_fan", "_wall_banner", "_wall_sign"};
    private static final Set<String> FACED = new HashSet<String>(Arrays.asList("glow_lichen", "vine", "sculk_vein", "resin_clump"));
    private static final Set<String> SOFT = new HashSet<String>(Arrays.asList("air", "water", "lava", "fire", "soul_fire", "lantern", "soul_lantern", "chain", "candle", "pointed_dripstone", "glow_lichen", "vine", "cobweb", "nether_portal", "end_gateway", "bubble_column"));

    private SceneSupport() {
    }

    static List<String> unsupported(BlockScene scene) {
        ArrayList<String> found = new ArrayList<String>();
        for (int y = 0; y < scene.height; ++y) {
            for (int z = 0; z < scene.depth; ++z) {
                for (int x = 0; x < scene.width; ++x) {
                    String state = scene.state(scene.cell(x, y, z));
                    for (int dir : SceneSupport.needs(state)) {
                        if (SceneSupport.holds(scene, state, x + Dirs.DX[dir], y + Dirs.DY[dir], z + Dirs.DZ[dir])) continue;
                        found.add(state + " at " + x + "," + y + "," + z + " has nothing " + Dirs.NAME[dir]);
                    }
                }
            }
        }
        return found;
    }

    static int[] needs(String state) {
        String block = SceneSupport.name(state);
        Map<String, String> props = SceneSupport.properties(state);
        if (block.equals("lantern") || block.equals("soul_lantern")) {
            return new int[]{"true".equals(props.get("hanging")) ? 2 : 3};
        }
        if (block.equals("pointed_dripstone")) {
            return new int[]{"down".equals(props.get("vertical_direction")) ? 2 : 3};
        }
        if (HANGING.contains(block)) {
            return new int[]{2};
        }
        if (BACKED.contains(block) || SceneSupport.endsWith(block, BACKED_SUFFIXES)) {
            int[] nArray;
            int facing = Dirs.named(props.get("facing"));
            if (facing < 0) {
                nArray = new int[]{};
            } else {
                int[] nArray2 = new int[1];
                nArray = nArray2;
                nArray2[0] = Dirs.opposite(facing);
            }
            return nArray;
        }
        if (FACED.contains(block)) {
            ArrayList<Integer> faces = new ArrayList<Integer>();
            for (int dir = 0; dir < Dirs.NAME.length; ++dir) {
                if (!"true".equals(props.get(Dirs.NAME[dir]))) continue;
                faces.add(dir);
            }
            int[] out = new int[faces.size()];
            for (int i = 0; i < out.length; ++i) {
                out[i] = (Integer)faces.get(i);
            }
            return out;
        }
        if (STANDING.contains(block) || SceneSupport.endsWith(block, STANDING_SUFFIXES)) {
            return new int[]{3};
        }
        return new int[0];
    }

    static boolean sturdy(String state) {
        String block = SceneSupport.name(state);
        return !SOFT.contains(block) && SceneSupport.needs(state).length == 0;
    }

    private static boolean holds(BlockScene scene, String state, int x, int y, int z) {
        if (!scene.inside(x, y, z)) {
            return true;
        }
        String neighbour = scene.state(scene.cell(x, y, z));
        if (SceneSupport.sturdy(neighbour)) {
            return true;
        }
        return SceneSupport.family(SceneSupport.name(neighbour)).equals(SceneSupport.family(SceneSupport.name(state)));
    }

    static String name(String state) {
        String block = BlockSceneBuilder.block(state);
        int colon = block.indexOf(58);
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
        HashMap<String, String> out = new HashMap<String, String>();
        int open = state.indexOf(91);
        int close = state.lastIndexOf(93);
        if (open < 0 || close < open) {
            return out;
        }
        for (String pair : state.substring(open + 1, close).split(",")) {
            int equals = pair.indexOf(61);
            if (equals <= 0) continue;
            out.put(pair.substring(0, equals).trim(), pair.substring(equals + 1).trim());
        }
        return out;
    }
}

