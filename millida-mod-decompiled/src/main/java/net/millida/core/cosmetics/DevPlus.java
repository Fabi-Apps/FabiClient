/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import net.millida.core.cosmetics.PlusStatus;

public final class DevPlus {
    public static final String PROPERTY = "millida.devPlus";
    private static final PlusStatus ACTIVE = new PlusStatus(true, true, null, false, PlusStatus.UNKNOWN.priceKopecks(), 0, 1.0f);

    private DevPlus() {
    }

    public static boolean enabled(boolean development, String property) {
        return development && property != null && "true".equalsIgnoreCase(property.trim());
    }

    public static PlusStatus status() {
        return ACTIVE;
    }
}

