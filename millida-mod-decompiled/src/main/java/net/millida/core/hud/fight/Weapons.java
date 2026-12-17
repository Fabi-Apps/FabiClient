/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.fight;

public final class Weapons {
    private static final String[] BLADES = new String[]{"sword", "mace", "trident", "spear", "knife", "dagger", "scythe", "katana"};

    private Weapons() {
    }

    public static boolean isAxe(String id) {
        return id != null && id.endsWith("_axe") && !id.endsWith("pickaxe");
    }

    public static boolean isWeapon(String id) {
        if (id == null || id.isEmpty()) {
            return false;
        }
        if (Weapons.isAxe(id)) {
            return true;
        }
        for (String blade : BLADES) {
            if (!id.contains(blade)) continue;
            return true;
        }
        return false;
    }
}

