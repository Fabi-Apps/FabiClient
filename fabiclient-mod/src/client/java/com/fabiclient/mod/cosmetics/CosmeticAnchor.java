package com.fabiclient.mod.cosmetics;

import java.util.Locale;

/**
 * Anclajes del modelo al jugador (mismos valores que PlayerAnchor de Millida, en píxeles del
 * modelo vanilla: origen en el cuello, Y positiva hacia abajo).
 */
public enum CosmeticAnchor {
    ROOT("root", 0.0f, 0.0f, 0.0f),
    HEAD("head", 0.0f, 0.0f, 0.0f),
    BODY("body", 0.0f, 0.0f, 0.0f),
    LEFT_ARM("arm_left", 5.0f, 2.0f, 0.0f),
    RIGHT_ARM("arm_right", -5.0f, 2.0f, 0.0f),
    LEFT_LEG("leg_left", 1.9f, 12.0f, 0.0f),
    RIGHT_LEG("leg_right", -1.9f, 12.0f, 0.0f),
    CAPE("cape", 0.0f, 0.0f, 2.0f);

    private final String boneName;
    public final float restX;
    public final float restY;
    public final float restZ;

    CosmeticAnchor(String boneName, float restX, float restY, float restZ) {
        this.boneName = boneName;
        this.restX = restX;
        this.restY = restY;
        this.restZ = restZ;
    }

    /** Hueso del modelo que actúa como ancla (con alias left_arm/right_arm/left_leg/right_leg). */
    public static CosmeticAnchor of(String boneName) {
        if (boneName == null) return null;
        String name = boneName.trim().toLowerCase(Locale.ROOT);
        for (CosmeticAnchor anchor : values()) {
            if (anchor.boneName.equals(name)) return anchor;
        }
        return switch (name) {
            case "left_arm" -> LEFT_ARM;
            case "right_arm" -> RIGHT_ARM;
            case "left_leg" -> LEFT_LEG;
            case "right_leg" -> RIGHT_LEG;
            default -> null;
        };
    }

    /**
     * Anclaje por defecto cuando el modelo no trae huesos-ancla propios: usa el slot original de la
     * API (FACE, EARS, ARMS, SHOES...) y, si no, el slot local.
     */
    public static CosmeticAnchor forSlot(CosmeticSlot slot, String apiSlot) {
        if (apiSlot != null && !apiSlot.isBlank()) {
            switch (apiSlot.trim().toUpperCase(Locale.ROOT)) {
                case "HAT", "HEAD", "HAIR", "FACE", "EARS", "GLASSES", "MASK":
                    return HEAD;
                case "HAND", "ARMS", "GLOVES":
                    return RIGHT_ARM;
                case "FEET", "SHOES", "BOOTS":
                    return RIGHT_LEG;
                case "PANTS", "SKIRT", "LEGS":
                    return RIGHT_LEG;
                case "TOP", "TORSO", "WAIST", "BELT", "SHOULDERS", "FULL_BODY", "BODY":
                    return BODY;
                case "CAPE":
                    return CAPE;
                default:
                    return BODY;
            }
        }
        return switch (slot) {
            case HAT, FACE, EARS, ACCESSORY -> HEAD;
            case SHOES, PANTS -> RIGHT_LEG;
            case ARMS -> RIGHT_ARM;
            case CAPE -> CAPE;
            default -> BODY;
        };
    }
}
