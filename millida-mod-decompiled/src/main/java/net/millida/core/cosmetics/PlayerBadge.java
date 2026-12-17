/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

public enum PlayerBadge {
    NONE,
    LAUNCHER,
    PLUS,
    DIAMOND;


    public static PlayerBadge parse(String value) {
        if (value == null) {
            return NONE;
        }
        String trimmed = value.trim();
        if ("DIAMOND".equalsIgnoreCase(trimmed)) {
            return DIAMOND;
        }
        if ("PLUS".equalsIgnoreCase(trimmed)) {
            return PLUS;
        }
        if ("LAUNCHER".equalsIgnoreCase(trimmed)) {
            return LAUNCHER;
        }
        return NONE;
    }

    public boolean shown() {
        return this != NONE;
    }

    public boolean subscriber() {
        return this == PLUS || this == DIAMOND;
    }

    public PlayerBadge withTier(String tier) {
        return this == PLUS && "DIAMOND".equalsIgnoreCase(tier == null ? null : tier.trim()) ? DIAMOND : this;
    }
}

