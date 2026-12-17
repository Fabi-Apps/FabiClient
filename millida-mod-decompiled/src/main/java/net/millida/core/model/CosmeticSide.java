/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.Locale;
import java.util.Set;

public final class CosmeticSide {
    private static final String[] ORDER = new String[]{"left", "right", "front", "back"};

    private CosmeticSide() {
    }

    public static String normalise(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim().toLowerCase(Locale.ROOT);
        return trimmed.isEmpty() ? null : trimmed;
    }

    public static String chosen(Set<String> options, String worn, String declared) {
        if (options == null || options.isEmpty()) {
            return null;
        }
        String picked = CosmeticSide.pick(options, CosmeticSide.normalise(worn));
        if (picked != null) {
            return picked;
        }
        picked = CosmeticSide.pick(options, CosmeticSide.normalise(declared));
        if (picked != null) {
            return picked;
        }
        for (String candidate : ORDER) {
            if (!options.contains(candidate)) continue;
            return candidate;
        }
        return options.iterator().next();
    }

    private static String pick(Set<String> options, String value) {
        return value != null && options.contains(value) ? value : null;
    }
}

