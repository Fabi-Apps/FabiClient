/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.CosmeticVariant;

public final class EquippedCosmetic {
    private final String itemId;
    private final CosmeticSlot slot;
    private final int color;
    private final long expiresAtMillis;
    private final String variant;
    private final String side;

    public EquippedCosmetic(String itemId, CosmeticSlot slot, int color, long expiresAtMillis) {
        this(itemId, slot, color, expiresAtMillis, null, null);
    }

    public EquippedCosmetic(String itemId, CosmeticSlot slot, int color, long expiresAtMillis, String variant, String side) {
        this.itemId = itemId == null ? "" : itemId.trim();
        this.slot = slot;
        this.color = color;
        this.expiresAtMillis = expiresAtMillis;
        this.variant = CosmeticVariant.empty(variant) ? null : variant.trim();
        this.side = CosmeticVariant.empty(side) ? null : side.trim();
    }

    public static EquippedCosmetic permanent(String itemId, CosmeticSlot slot, int color) {
        return new EquippedCosmetic(itemId, slot, color, 0L);
    }

    public String itemId() {
        return this.itemId;
    }

    public CosmeticSlot slot() {
        return this.slot;
    }

    public int color() {
        return this.color;
    }

    public long expiresAtMillis() {
        return this.expiresAtMillis;
    }

    public String variant() {
        return this.variant;
    }

    public String side() {
        return this.side;
    }

    public boolean expires() {
        return this.expiresAtMillis > 0L;
    }

    public boolean activeAt(long moment) {
        return !this.itemId.isEmpty() && (this.expiresAtMillis <= 0L || moment < this.expiresAtMillis);
    }
}

