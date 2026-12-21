package com.fabiclient.mod.cosmetics;

import java.util.Locale;

public enum CosmeticSlot {
    HAT("Sombreros"),
    WINGS("Alas"),
    BACK("Espalda"),
    CAPE("Capas"),
    PET("Mascotas"),
    AURA("Auras"),
    BODY("Cuerpo"),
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
        if (up.contains("BACK") || up.contains("PACK")) return BACK;
        if (up.contains("PET")) return PET;
        if (up.contains("AURA") || up.contains("HALO") || up.contains("PARTICLE") || up.contains("EFFECT")) return AURA;
        if (up.contains("EMOTE") || up.contains("DANCE")) return EMOTE;
        if (up.contains("BODY") || up.contains("SUIT") || up.contains("ONESIE")) return BODY;
        for (CosmeticSlot s : values()) {
            if (s.name().equals(up)) return s;
        }
        return HAT;
    }
}
