/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.Locale;

public enum ArmorPart {
    HEAD,
    CHEST,
    ARMS,
    LEGS,
    FEET;


    public static ArmorPart parse(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim().toUpperCase(Locale.ROOT);
        for (ArmorPart part : ArmorPart.values()) {
            if (!part.name().equals(value)) continue;
            return part;
        }
        return null;
    }
}

