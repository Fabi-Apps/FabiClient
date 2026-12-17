/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.light;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class LightTable {
    public static final int MAX = 15;
    public static final int FIRE = 15;
    private static final String VANILLA = "minecraft";
    private static final Map<String, Integer> ITEMS = new HashMap<String, Integer>();
    private static final Map<String, Integer> ENTITIES = new HashMap<String, Integer>();
    private static final Set<String> DROWNED = new HashSet<String>();

    private LightTable() {
    }

    private static void items(int luminance, String ... names) {
        for (String name : names) {
            ITEMS.put(name, luminance);
        }
    }

    private static void entities(int luminance, String ... names) {
        for (String name : names) {
            ENTITIES.put(name, luminance);
        }
    }

    private static void drowned(String ... names) {
        for (String name : names) {
            DROWNED.add(name);
        }
    }

    static String name(String translationId) {
        int space;
        if (translationId == null) {
            return null;
        }
        int kind = translationId.indexOf(46);
        int n = space = kind < 0 ? -1 : translationId.indexOf(46, kind + 1);
        if (space < 0 || space + 1 >= translationId.length() || !VANILLA.equals(translationId.substring(kind + 1, space))) {
            return null;
        }
        return translationId.substring(space + 1);
    }

    public static int item(String translationId, boolean underwater, boolean burnsUnderwater) {
        Integer luminance;
        String name = LightTable.name(translationId);
        Integer n = luminance = name == null ? null : ITEMS.get(name);
        if (luminance == null || underwater && !burnsUnderwater && DROWNED.contains(name)) {
            return 0;
        }
        return luminance;
    }

    public static int entity(String translationId, boolean onFire) {
        if (onFire) {
            return 15;
        }
        String name = LightTable.name(translationId);
        Integer luminance = name == null ? null : ENTITIES.get(name);
        return luminance == null ? 0 : luminance;
    }

    public static double scaled(int luminance, int level) {
        int capped = Math.max(0, Math.min(15, level));
        return (double)(luminance * capped) / 15.0;
    }

    static {
        LightTable.items(15, "lava_bucket", "glowstone", "sea_lantern", "lantern", "copper_lantern", "jack_o_lantern", "shroomlight", "beacon", "conduit", "campfire", "ochre_froglight", "verdant_froglight", "pearlescent_froglight", "light");
        LightTable.items(14, "torch", "copper_torch", "end_rod", "glow_berries");
        LightTable.items(10, "soul_torch", "soul_lantern", "soul_campfire", "crying_obsidian", "blaze_rod", "blaze_powder", "fire_charge");
        LightTable.items(8, "glowstone_dust", "nether_star", "prismarine_crystals", "magma_cream", "spectral_arrow");
        LightTable.items(7, "redstone_torch", "glow_lichen", "ender_chest", "enchanting_table");
        LightTable.items(6, "sea_pickle", "sculk_catalyst");
        LightTable.items(5, "amethyst_cluster");
        LightTable.items(4, "large_amethyst_bud");
        LightTable.items(3, "magma_block");
        LightTable.items(2, "medium_amethyst_bud", "firefly_bush");
        LightTable.items(1, "small_amethyst_bud", "brewing_stand", "brown_mushroom", "dragon_egg", "end_portal_frame");
        LightTable.drowned("torch", "copper_torch", "soul_torch", "redstone_torch", "campfire", "soul_campfire", "lava_bucket", "fire_charge", "blaze_rod", "blaze_powder");
        LightTable.entities(15, "fireball", "small_fireball", "dragon_fireball", "lightning_bolt", "end_crystal");
        LightTable.entities(12, "glow_item_frame");
        LightTable.entities(10, "blaze", "glow_squid", "tnt", "firework_rocket");
        LightTable.entities(8, "magma_cube", "allay", "spectral_arrow");
    }
}

