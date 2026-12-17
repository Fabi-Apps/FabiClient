/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

import java.util.Locale;

public final class ItemRank {
    public static final int BLOCK = 1;
    public static final int FOOD = 2;
    public static final int DAMAGEABLE = 4;
    public static final int TOOLS = 0;
    public static final int ARMOUR = 1;
    public static final int FOODS = 2;
    public static final int ITEMS = 3;
    public static final int BLOCKS = 4;
    private static final String[] TOOL_ENDINGS = new String[]{"_sword", "_axe", "_pickaxe", "_shovel", "_hoe", "bow", "crossbow", "trident", "mace", "shears", "fishing_rod", "flint_and_steel", "spyglass", "brush", "_spear"};
    private static final String[] ARMOUR_ENDINGS = new String[]{"_helmet", "_chestplate", "_leggings", "_boots", "elytra", "shield", "_horse_armor", "_wolf_armor", "totem_of_undying"};

    private ItemRank() {
    }

    public static int group(String id, int traits) {
        String path = ItemRank.path(id);
        if (ItemRank.endsWithAny(path, TOOL_ENDINGS)) {
            return 0;
        }
        if (ItemRank.endsWithAny(path, ARMOUR_ENDINGS)) {
            return 1;
        }
        if ((traits & 2) != 0) {
            return 2;
        }
        if ((traits & 1) != 0) {
            return 4;
        }
        return 3;
    }

    public static String key(String id, int traits, String label, String kind) {
        return ItemRank.group(id, traits) + "|" + (label == null ? "" : label.toLowerCase(Locale.ROOT)) + "|" + kind;
    }

    static String path(String id) {
        if (id == null) {
            return "";
        }
        int colon = id.indexOf(58);
        return colon < 0 ? id : id.substring(colon + 1);
    }

    private static boolean endsWithAny(String path, String[] endings) {
        for (String ending : endings) {
            if (!path.endsWith(ending)) continue;
            return true;
        }
        return false;
    }
}

