/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.text.SearchText;

public final class ItemFilter {
    public static final ItemFilter NONE = new ItemFilter(Collections.emptyList());
    private final List<String[]> variants;

    private ItemFilter(List<String[]> variants) {
        this.variants = variants;
    }

    public static ItemFilter of(String query) {
        if (query == null || query.trim().isEmpty()) {
            return NONE;
        }
        ArrayList<String[]> variants = new ArrayList<String[]>();
        ItemFilter.add(variants, query);
        if (SearchText.hasLatin(query)) {
            ItemFilter.add(variants, SearchText.layout(query, true));
        }
        if (SearchText.hasCyrillic(query)) {
            ItemFilter.add(variants, SearchText.layout(query, false));
        }
        return variants.isEmpty() ? NONE : new ItemFilter(variants);
    }

    private static void add(List<String[]> variants, String text) {
        String normalized = SearchText.normalize(text).trim();
        if (!normalized.isEmpty()) {
            variants.add(normalized.split(" +"));
        }
    }

    public boolean empty() {
        return this.variants.isEmpty();
    }

    public static String haystack(String ... parts) {
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            if (part == null || part.isEmpty()) continue;
            out.append(' ').append(part);
        }
        return SearchText.normalize(out.toString().replace('_', ' '));
    }

    public boolean matches(String normalizedHaystack) {
        if (this.variants.isEmpty()) {
            return true;
        }
        if (normalizedHaystack == null) {
            return false;
        }
        for (String[] words : this.variants) {
            if (!ItemFilter.all(normalizedHaystack, words)) continue;
            return true;
        }
        return false;
    }

    private static boolean all(String haystack, String[] words) {
        for (String word : words) {
            if (haystack.contains(word)) continue;
            return false;
        }
        return true;
    }
}

