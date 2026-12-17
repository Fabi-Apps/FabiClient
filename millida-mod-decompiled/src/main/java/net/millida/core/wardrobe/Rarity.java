/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

import java.util.Locale;

public enum Rarity {
    COMMON(-6774620),
    UNCOMMON(-10828731),
    RARE(-11954967),
    EPIC(-4954405),
    LEGENDARY(-869834),
    MYTHIC(-966311),
    RELIC(-1184269);

    private final int color;

    private Rarity(int color) {
        this.color = color;
    }

    public int color() {
        return this.color;
    }

    public static Rarity parse(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim().toUpperCase(Locale.ROOT);
        for (Rarity rarity : Rarity.values()) {
            if (!rarity.name().equals(value)) continue;
            return rarity;
        }
        return null;
    }

    public static Rarity of(String raw, int priceRubies) {
        Rarity named = Rarity.parse(raw);
        if (named != null) {
            return named;
        }
        return priceRubies > 0 ? Rarity.ofPrice(priceRubies) : null;
    }

    public static Rarity ofPrice(int price) {
        if (price > 4480) {
            return LEGENDARY;
        }
        if (price > 2560) {
            return EPIC;
        }
        if (price > 1440) {
            return RARE;
        }
        if (price > 800) {
            return UNCOMMON;
        }
        return COMMON;
    }
}

