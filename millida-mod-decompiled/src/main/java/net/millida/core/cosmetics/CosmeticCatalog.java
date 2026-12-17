/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.millida.core.cosmetics.CosmeticAccess;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.CosmeticVariant;
import net.millida.core.cosmetics.Entitlements;

public final class CosmeticCatalog {
    private final Map<String, CosmeticItem> items = new LinkedHashMap<String, CosmeticItem>();
    private Entitlements owned = Entitlements.NONE;
    private Boolean plusActive;
    private Map<String, Integer> prices = Collections.emptyMap();
    private Map<String, String> channels = Collections.emptyMap();
    private Map<String, String> rarities = Collections.emptyMap();
    private int rubies = -1;
    private int shards = -1;

    public synchronized void replaceAll(List<CosmeticItem> incoming) {
        this.items.clear();
        for (CosmeticItem item : incoming) {
            if (!item.valid()) continue;
            this.items.put(item.id(), item);
        }
    }

    public synchronized void addMissing(List<CosmeticItem> extra) {
        if (extra == null) {
            return;
        }
        for (CosmeticItem item : extra) {
            if (item == null || !item.valid() || this.items.containsKey(item.id())) continue;
            this.items.put(item.id(), item);
        }
    }

    public synchronized void owned(Set<String> codes) {
        this.owned = codes == null ? Entitlements.NONE : Entitlements.ofItems(codes);
    }

    public synchronized void entitlements(Entitlements entitlements) {
        this.owned = entitlements == null ? Entitlements.NONE : entitlements;
    }

    public synchronized boolean available(CosmeticItem item) {
        if (item == null) {
            return false;
        }
        if (item.access() == CosmeticAccess.FREE) {
            return true;
        }
        if (item.access().expiresWithSubscription() && Boolean.FALSE.equals(this.plusActive)) {
            return false;
        }
        return this.owned.owns(item.id());
    }

    public synchronized void plusActive(Boolean active) {
        this.plusActive = active;
    }

    public synchronized boolean availableVariant(CosmeticItem item, String variant) {
        if (item == null || !this.available(item)) {
            return false;
        }
        if (item.access() == CosmeticAccess.FREE || item.variants().size() < 2) {
            return true;
        }
        return this.owned.ownsVariant(item.id(), variant);
    }

    public synchronized String firstOwnedVariant(CosmeticItem item) {
        if (item == null || item.variants().isEmpty()) {
            return null;
        }
        for (CosmeticVariant variant : item.variants()) {
            if (!this.availableVariant(item, variant.name())) continue;
            return variant.name();
        }
        return item.variants().get(0).name();
    }

    public synchronized CosmeticItem byId(String id) {
        return id == null ? null : this.items.get(id.trim());
    }

    public synchronized float extraInflate(String modelId) {
        if (modelId != null) {
            String wanted = modelId.trim();
            for (CosmeticItem item : this.items.values()) {
                if (!wanted.equals(item.modelId()) || item.slot() == null) continue;
                return item.slot().extraInflate();
            }
        }
        return CosmeticSlot.PANTS.extraInflate();
    }

    public synchronized void prices(Map<String, Integer> byCode) {
        this.prices = byCode == null ? Collections.emptyMap() : new LinkedHashMap<String, Integer>(byCode);
    }

    public synchronized int price(CosmeticItem item) {
        if (item == null) {
            return -1;
        }
        Integer value = this.prices.get(item.id());
        return value == null ? -1 : value;
    }

    public synchronized int price(CosmeticItem item, String variant) {
        CosmeticVariant found = CosmeticCatalog.variantOf(item, variant);
        if (found != null && found.code() != null) {
            return found.price();
        }
        return this.price(item);
    }

    public synchronized String shopCode(CosmeticItem item, String variant) {
        CosmeticVariant found = CosmeticCatalog.variantOf(item, variant);
        return found != null && found.code() != null ? found.code() : (item == null ? null : item.id());
    }

    private static CosmeticVariant variantOf(CosmeticItem item, String variant) {
        if (item == null || variant == null || item.variants().size() < 2) {
            return null;
        }
        for (CosmeticVariant candidate : item.variants()) {
            if (!candidate.name().equalsIgnoreCase(variant)) continue;
            return candidate;
        }
        return null;
    }

    public synchronized void channels(Map<String, String> byCode) {
        this.channels = byCode == null ? Collections.emptyMap() : new LinkedHashMap<String, String>(byCode);
    }

    public synchronized String channel(CosmeticItem item) {
        return item == null ? null : this.channels.get(item.id());
    }

    public synchronized void rarities(Map<String, String> byCode) {
        this.rarities = byCode == null ? Collections.emptyMap() : new LinkedHashMap<String, String>(byCode);
    }

    public synchronized String rarity(CosmeticItem item) {
        return item == null ? null : this.rarities.get(item.id());
    }

    public synchronized void rubies(int balance) {
        this.rubies = balance;
    }

    public synchronized int rubies() {
        return this.rubies;
    }

    public synchronized void shards(int balance) {
        this.shards = balance;
    }

    public synchronized int shards() {
        return this.shards;
    }

    public synchronized List<CosmeticItem> inSlot(CosmeticSlot slot) {
        ArrayList<CosmeticItem> out = new ArrayList<CosmeticItem>();
        for (CosmeticItem item : this.items.values()) {
            if (item.slot() != slot) continue;
            out.add(item);
        }
        return Collections.unmodifiableList(out);
    }

    public synchronized List<CosmeticItem> all() {
        return Collections.unmodifiableList(new ArrayList<CosmeticItem>(this.items.values()));
    }

    public synchronized int size() {
        return this.items.size();
    }

    public synchronized boolean isEmpty() {
        return this.items.isEmpty();
    }
}

