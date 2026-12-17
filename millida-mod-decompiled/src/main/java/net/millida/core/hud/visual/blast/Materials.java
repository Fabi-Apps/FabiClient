/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blast;

import java.util.Locale;

public final class Materials {
    public static final int STONE = -8421505;
    public static final int DEEPSLATE = -11645355;
    public static final int GRASS = -9789889;
    public static final int SOIL = -7640245;
    public static final int GRAVEL = -7703200;
    public static final int SAND = -2371685;
    public static final int WOOD = -6654904;
    public static final int NETHER = -8770002;
    public static final int SNOW = -854278;
    public static final int WOOL = -1514792;
    public static final int GLASS = -4201494;
    public static final int METAL = -3618612;
    public static final int END = -2171744;
    public static final int CLAY = -6380368;
    private static final String[][] KEYS = new String[][]{{"deepslate", "tuff", "basalt", "blackstone"}, {"stone", "andesite", "diorite", "granite", "brick", "calcite"}, {"grass", "moss", "azalea", "vine"}, {"gravel", "rooted_dirt", "mud"}, {"sand", "sandstone"}, {"wood", "bamboo", "cherry", "ladder", "scaffold"}, {"netherrack", "nylium", "nether", "soul", "fungus", "wart", "shroomlight"}, {"snow", "powder_snow", "ice"}, {"wool", "carpet"}, {"glass", "amethyst"}, {"metal", "copper", "anvil", "chain", "iron"}, {"end"}, {"clay"}};
    private static final int[] COLORS = new int[]{-11645355, -8421505, -9789889, -7703200, -2371685, -6654904, -8770002, -854278, -1514792, -4201494, -3618612, -2171744, -6380368};

    private Materials() {
    }

    public static int color(String stepSound) {
        if (stepSound == null || stepSound.isEmpty()) {
            return -7640245;
        }
        String id = stepSound.toLowerCase(Locale.ROOT);
        int colon = id.indexOf(58);
        if (colon >= 0) {
            id = id.substring(colon + 1);
        }
        for (int group = 0; group < KEYS.length; ++group) {
            for (String key : KEYS[group]) {
                if (!id.contains(key)) continue;
                return COLORS[group];
            }
        }
        return -7640245;
    }
}

