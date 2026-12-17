/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Locale;

public final class FxRarity {
    public static final int COMMON = 0;
    public static final int UNCOMMON = 1;
    public static final int RARE = 2;
    public static final int EPIC = 3;
    private static final String[] EPIC_NAMES = new String[]{"netherite", "elytra", "dragon_egg", "nether_star", "totem", "enchanted_golden_apple", "beacon", "heavy_core", "mace"};
    private static final String[] RARE_NAMES = new String[]{"diamond", "trident", "golden_apple", "music_disc", "heart_of_the_sea", "shulker_box", "echo_shard", "trim"};
    private static final String[] UNCOMMON_NAMES = new String[]{"emerald", "gold", "lapis", "amethyst", "enchanted_book", "experience_bottle", "name_tag", "saddle"};
    private static final int[] COLORS = new int[]{-1510145, -7846, -11141121, -43521};

    private FxRarity() {
    }

    public static int color(int tier) {
        return COLORS[Math.max(0, Math.min(3, tier))];
    }

    public static int tierOfName(String rarityName, boolean enchanted) {
        int tier = 0;
        if (rarityName != null) {
            String name = rarityName.toLowerCase(Locale.ROOT);
            if ("uncommon".equals(name)) {
                tier = 1;
            } else if ("rare".equals(name)) {
                tier = 2;
            } else if ("epic".equals(name)) {
                tier = 3;
            }
        }
        return enchanted ? Math.max(tier, 2) : tier;
    }

    public static int tier(int detail, String id) {
        boolean enchanted = detail >= 10;
        int rarity = Math.max(0, Math.min(3, detail % 10));
        int tier = Math.max(rarity, FxRarity.named(id));
        return enchanted ? Math.max(tier, 2) : tier;
    }

    public static int tierOf(String rarityName, boolean enchanted, String id) {
        return Math.max(FxRarity.tierOfName(rarityName, enchanted), FxRarity.named(id));
    }

    static int named(String id) {
        if (id == null) {
            return 0;
        }
        if (FxRarity.contains(id, EPIC_NAMES)) {
            return 3;
        }
        if (FxRarity.contains(id, RARE_NAMES)) {
            return 2;
        }
        return FxRarity.contains(id, UNCOMMON_NAMES) ? 1 : 0;
    }

    private static boolean contains(String id, String[] names) {
        for (String name : names) {
            if (!id.contains(name)) continue;
            return true;
        }
        return false;
    }
}

