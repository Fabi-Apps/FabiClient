/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.millida.core.cosmetics.ArmorChoice;
import net.millida.core.cosmetics.ArmorPart;
import net.millida.core.cosmetics.CosmeticVisibility;

public final class ArmorHiding {
    private static UUID player;
    private static Set<ArmorPart> hidden;

    private ArmorHiding() {
    }

    public static void begin(UUID id, Set<ArmorPart> parts) {
        player = id;
        hidden = ArmorHiding.resolve(id, parts);
    }

    public static Set<ArmorPart> resolve(UUID id, Set<ArmorPart> parts) {
        Set worn = parts == null || CosmeticVisibility.get().hidden(id) ? Collections.emptySet() : parts;
        Set<ArmorPart> chosen = ArmorChoice.hidden(id, System.currentTimeMillis());
        if (chosen.isEmpty() || chosen.containsAll(worn)) {
            return chosen.isEmpty() ? worn : chosen;
        }
        EnumSet<ArmorPart> both = EnumSet.noneOf(ArmorPart.class);
        both.addAll(worn);
        both.addAll(chosen);
        return both;
    }

    public static void clear() {
        player = null;
        hidden = Collections.emptySet();
    }

    public static void drawing(UUID id) {
        if (id == null || !id.equals(player)) {
            ArmorHiding.clear();
        }
    }

    public static UUID player() {
        return player;
    }

    public static boolean hides(ArmorPart part) {
        return part != null && hidden.contains((Object)part);
    }

    public static boolean hides(UUID id, ArmorPart part) {
        return id != null && id.equals(player) && ArmorHiding.hides(part);
    }

    public static boolean nothingHidden() {
        return hidden.isEmpty();
    }

    public static ArmorPart bySlotName(String slotName) {
        if (slotName == null) {
            return null;
        }
        String name = slotName.trim().toUpperCase(Locale.ROOT);
        if (name.contains("HEAD") || name.contains("HELMET")) {
            return ArmorPart.HEAD;
        }
        if (name.contains("CHEST") || name.contains("BODY")) {
            return ArmorPart.CHEST;
        }
        if (name.contains("LEGS") || name.contains("LEGGINGS")) {
            return ArmorPart.LEGS;
        }
        if (name.contains("FEET") || name.contains("BOOTS")) {
            return ArmorPart.FEET;
        }
        return null;
    }

    static {
        hidden = Collections.emptySet();
    }
}

