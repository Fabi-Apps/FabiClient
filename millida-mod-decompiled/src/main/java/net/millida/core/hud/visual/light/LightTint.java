/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.light;

import net.millida.core.hud.visual.light.LightTable;

public final class LightTint {
    public static final int NONE = 0;
    public static final int STRIDE = 5;
    public static final int SOUL = -11548417;
    public static final int FIRE = -30165;
    public static final int WARM = -15253;
    public static final int AMETHYST = -5215233;
    public static final int REDSTONE = -50373;
    public static final int SEA = -9702680;
    public static final int END = -861697;
    public static final int ENDER = -6599169;
    public static final int COPPER = -8585296;
    public static final int VERDANT = -6553749;
    public static final int PEARL = -19482;
    public static final int SCULK = -13711160;
    private static final String[][] NAMES = new String[][]{{"soul"}, {"copper_torch", "copper_lantern"}, {"amethyst"}, {"redstone"}, {"sea_lantern", "prismarine", "conduit", "beacon", "glow_squid", "sea_pickle"}, {"end_rod", "end_crystal", "dragon", "end_portal"}, {"crying_obsidian", "respawn_anchor", "nether_portal", "ender_chest", "enchanting_table"}, {"verdant_froglight"}, {"pearlescent_froglight"}, {"sculk"}, {"lava", "magma", "blaze", "fire_charge", "fireball", "campfire", "jack_o_lantern", "shroomlight", "fire"}, {"torch", "lantern", "glowstone", "ochre_froglight", "glow_berries", "glow_lichen", "light", "firefly"}};
    private static final int[] COLORS = new int[]{-11548417, -8585296, -5215233, -50373, -9702680, -861697, -6599169, -6553749, -19482, -13711160, -30165, -15253};

    private LightTint() {
    }

    public static int of(String source) {
        String name;
        if (source == null || source.isEmpty()) {
            return 0;
        }
        String string = name = source.equals("fire") ? "fire" : LightTable.name(source);
        if (name == null) {
            return 0;
        }
        for (int i = 0; i < NAMES.length; ++i) {
            for (String part : NAMES[i]) {
                if (!name.contains(part)) continue;
                return COLORS[i];
            }
        }
        return 0;
    }
}

