/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.Locale;

public enum CosmeticSlot {
    CAPE,
    HAT,
    HEAD,
    FACE,
    EARS,
    BACK,
    WINGS,
    SHOULDER,
    SHOULDERS,
    ARMS,
    HAND,
    WAIST,
    TOP,
    PANTS,
    SKIRT,
    SHOES,
    FEET,
    FULL_BODY,
    ACCESSORY,
    ICON,
    EFFECT,
    AURA,
    EMOTE,
    PET,
    SPRAY,
    KILL_FX,
    STREAK_FX,
    TRAIL_FX,
    AURA_FX,
    JUMP_FX,
    WAKE_FX;


    public float extraInflate() {
        switch (this.ordinal()) {
            case 13: {
                return 0.01f;
            }
            case 2: 
            case 3: 
            case 12: {
                return 0.02f;
            }
            case 4: 
            case 5: 
            case 11: 
            case 14: {
                return 0.03f;
            }
            case 1: 
            case 17: {
                return 0.04f;
            }
            case 7: 
            case 8: 
            case 9: 
            case 10: 
            case 15: 
            case 16: 
            case 18: {
                return 0.05f;
            }
        }
        return 0.01f;
    }

    public static CosmeticSlot parse(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim().toUpperCase(Locale.ROOT);
        for (CosmeticSlot slot : CosmeticSlot.values()) {
            if (!slot.name().equals(value)) continue;
            return slot;
        }
        return null;
    }

    public String key() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public boolean rendersOnBody() {
        return this != EMOTE && this != SPRAY && !this.isEffect();
    }

    public boolean isEffect() {
        return this == KILL_FX || this == STREAK_FX || this == TRAIL_FX || this == AURA_FX || this == JUMP_FX || this == WAKE_FX;
    }

    public boolean hangs() {
        return this == CAPE || this == BACK || this == WINGS || this == WAIST || this == SKIRT;
    }
}

