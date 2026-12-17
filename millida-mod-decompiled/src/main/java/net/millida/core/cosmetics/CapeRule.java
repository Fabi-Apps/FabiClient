/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.EquippedCosmetic;

public final class CapeRule {
    private CapeRule() {
    }

    public static boolean hidesRegularCape(CosmeticSet worn, long now) {
        if (worn == null) {
            return false;
        }
        for (EquippedCosmetic item : worn.activeAt(now)) {
            if (item.slot() != CosmeticSlot.CAPE) continue;
            return true;
        }
        return false;
    }
}

