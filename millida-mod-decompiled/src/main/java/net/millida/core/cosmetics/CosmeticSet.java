/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.cosmetics.PlayerBadge;
import net.millida.core.cosmetics.PlayerFlair;

public final class CosmeticSet {
    public static final CosmeticSet EMPTY = new CosmeticSet(Collections.emptyList());
    private final Map<CosmeticSlot, EquippedCosmetic> bySlot = new EnumMap<CosmeticSlot, EquippedCosmetic>(CosmeticSlot.class);
    private final PlayerBadge badge;
    private final String mark;
    private final PlayerFlair flair;

    public CosmeticSet(List<EquippedCosmetic> items) {
        this(items, PlayerBadge.NONE, null);
    }

    public CosmeticSet(List<EquippedCosmetic> items, PlayerBadge badge) {
        this(items, badge, null);
    }

    public CosmeticSet(List<EquippedCosmetic> items, PlayerBadge badge, String mark) {
        this(items, badge, mark, PlayerFlair.NONE);
    }

    public CosmeticSet(List<EquippedCosmetic> items, PlayerBadge badge, String mark, PlayerFlair flair) {
        this.badge = badge == null ? PlayerBadge.NONE : badge;
        this.mark = mark == null || mark.isEmpty() ? null : mark;
        this.flair = flair == null ? PlayerFlair.NONE : flair;
        for (EquippedCosmetic item : items) {
            if (item == null || item.slot() == null || item.itemId().isEmpty()) continue;
            this.bySlot.put(item.slot(), item);
        }
    }

    public PlayerBadge badge() {
        return this.badge;
    }

    public String mark() {
        return this.mark;
    }

    public PlayerFlair flair() {
        return this.flair;
    }

    public EquippedCosmetic at(CosmeticSlot slot) {
        return this.bySlot.get((Object)slot);
    }

    public List<EquippedCosmetic> activeAt(long moment) {
        ArrayList<EquippedCosmetic> out = new ArrayList<EquippedCosmetic>();
        for (EquippedCosmetic item : this.bySlot.values()) {
            if (!item.activeAt(moment)) continue;
            out.add(item);
        }
        return Collections.unmodifiableList(out);
    }

    public boolean isEmpty() {
        return this.bySlot.isEmpty() && !this.badge.shown();
    }

    public int size() {
        return this.bySlot.size();
    }
}

