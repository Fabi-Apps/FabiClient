/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.Locale;

public enum CosmeticAccess {
    FREE,
    PLUS,
    PURCHASE,
    EVENT,
    STAFF;


    public static CosmeticAccess parse(String raw) {
        if (raw == null) {
            return PURCHASE;
        }
        String value = raw.trim().toUpperCase(Locale.ROOT);
        for (CosmeticAccess access : CosmeticAccess.values()) {
            if (!access.name().equals(value)) continue;
            return access;
        }
        return PURCHASE;
    }

    public boolean expiresWithSubscription() {
        return this == PLUS;
    }
}

