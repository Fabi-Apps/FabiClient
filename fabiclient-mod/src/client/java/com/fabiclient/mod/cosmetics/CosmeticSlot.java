package com.fabiclient.mod.cosmetics;

import java.util.Locale;

public enum CosmeticSlot {
    HAT("Sombreros"),
    FACE("Cara"),
    EARS("Orejas"),
    WINGS("Alas"),
    BACK("Espalda"),
    CAPE("Capas"),
    PET("Mascotas"),
    AURA("Auras"),
    BODY("Cuerpo"),
    TOP("Torsos"),
    PANTS("Piernas"),
    SHOES("Zapatos"),
    ARMS("Brazos"),
    WAIST("Cintura"),
    SHOULDERS("Hombros"),
    ACCESSORY("Accesorios"),
    EMOTE("Emotes");

    private final String label;

    CosmeticSlot(String label) {
        this.label = label;
    }

    public String label() { return label; }

    public static CosmeticSlot fromString(String raw) {
        if (raw == null || raw.isBlank()) return HAT;
        String up = raw.trim().toUpperCase(Locale.ROOT);
        if (up.contains("CAPE") || up.contains("CLOAK")) return CAPE;
        if (up.contains("WING")) return WINGS;
        if (up.contains("BACK") || up.contains("PACK") || up.contains("BANNER")) return BACK;
        if (up.contains("PET")) return PET;
        if (up.contains("AURA") || up.contains("HALO") || up.contains("PARTICLE") || up.contains("EFFECT")) return AURA;
        if (up.contains("EMOTE") || up.contains("DANCE")) return EMOTE;
        // Orden exacto primero (los ids de la API de Millida), luego palabras clave.
        for (CosmeticSlot s : values()) {
            if (s.name().equals(up)) return s;
        }
        if (up.contains("FULL_BODY") || up.contains("SUIT") || up.contains("ONESIE")) return BODY;
        if (up.contains("SHOE") || up.contains("FEET") || up.contains("BOOT")) return SHOES;
        if (up.contains("PANTS") || up.contains("SKIRT") || up.contains("LEGS")) return PANTS;
        if (up.contains("TOP") || up.contains("TORSO") || up.contains("SHIRT")) return TOP;
        if (up.contains("ARMS") || up.contains("HAND") || up.contains("GLOVE")) return ARMS;
        if (up.contains("EARS")) return EARS;
        if (up.contains("FACE") || up.contains("GLASS") || up.contains("MASK")) return FACE;
        if (up.contains("WAIST") || up.contains("BELT")) return WAIST;
        if (up.contains("SHOULDER")) return SHOULDERS;
        if (up.contains("HAT") || up.contains("HEAD") || up.contains("HAIR")) return HAT;
        if (up.contains("BODY")) return BODY;
        return ACCESSORY;
    }
}
