/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSlot;

public final class Shelf {
    public static final String SHOP = "shop";

    private Shelf() {
    }

    public static List<CosmeticItem> shop(Collection<CosmeticItem> catalog, CosmeticSlot only, String query, Sort sort, Prices prices) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        ArrayList<CosmeticItem> out = new ArrayList<CosmeticItem>();
        for (CosmeticItem item : catalog) {
            if (!needle.isEmpty()) {
                if (item.name() == null || !item.name().toLowerCase(Locale.ROOT).contains(needle)) continue;
                out.add(item);
                continue;
            }
            if (only != null && item.slot() != only || prices.price(item) <= 0 || prices.owned(item)) continue;
            out.add(item);
        }
        Shelf.order(out, sort, prices);
        return out;
    }

    public static void order(List<CosmeticItem> items, Sort sort, final Prices prices) {
        if (sort == Sort.POPULAR || sort == null) {
            return;
        }
        final int sign = sort == Sort.CHEAP ? 1 : -1;
        Collections.sort(items, new Comparator<CosmeticItem>(){

            @Override
            public int compare(CosmeticItem a, CosmeticItem b) {
                return sign * Integer.compare(prices.price(a), prices.price(b));
            }
        });
    }

    public static List<CosmeticSlot> shopSlots(Collection<CosmeticItem> catalog, Prices prices) {
        ArrayList<CosmeticSlot> out = new ArrayList<CosmeticSlot>();
        for (CosmeticItem item : catalog) {
            if (prices.price(item) <= 0 || prices.owned(item) || out.contains((Object)item.slot())) continue;
            out.add(item.slot());
        }
        return out;
    }

    public static List<String> preloadOrder(Collection<CosmeticItem> catalog, Prices prices, int screen) {
        List<CosmeticItem> shop = Shelf.shop(catalog, null, "", Sort.POPULAR, prices);
        ArrayList<String> urls = new ArrayList<String>();
        HashSet<String> seen = new HashSet<String>();
        for (int i = 0; i < shop.size() && i < screen; ++i) {
            Shelf.add(urls, seen, shop.get(i).previewUrl());
        }
        HashSet<CosmeticSlot> slots = new HashSet<CosmeticSlot>();
        for (CosmeticItem item : catalog) {
            if (!slots.add(item.slot())) continue;
            Shelf.add(urls, seen, item.previewUrl());
        }
        for (CosmeticItem item : shop) {
            Shelf.add(urls, seen, item.previewUrl());
        }
        for (CosmeticItem item : catalog) {
            Shelf.add(urls, seen, item.previewUrl());
        }
        return urls;
    }

    private static void add(List<String> urls, Set<String> seen, String url) {
        if (url != null && seen.add(url)) {
            urls.add(url);
        }
    }

    public static interface Prices {
        public boolean owned(CosmeticItem var1);

        public int price(CosmeticItem var1);
    }

    public static enum Sort {
        POPULAR,
        CHEAP,
        DEAR;

    }
}

