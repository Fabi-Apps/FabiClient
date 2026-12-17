/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class Entitlements {
    public static final Entitlements NONE = new Entitlements(Collections.emptySet(), Collections.emptyMap());
    private final Set<String> items;
    private final Map<String, Set<String>> variants;

    public Entitlements(Set<String> items, Map<String, Set<String>> variants) {
        this.items = items == null ? Collections.emptySet() : Collections.unmodifiableSet(new LinkedHashSet<String>(items));
        LinkedHashMap copy = new LinkedHashMap();
        if (variants != null) {
            for (Map.Entry<String, Set<String>> entry : variants.entrySet()) {
                LinkedHashSet<String> names = new LinkedHashSet<String>();
                for (String name : entry.getValue()) {
                    names.add(name.toLowerCase(Locale.ROOT));
                }
                copy.put(entry.getKey(), Collections.unmodifiableSet(names));
            }
        }
        this.variants = Collections.unmodifiableMap(copy);
    }

    public static Entitlements ofItems(Set<String> items) {
        return new Entitlements(items, null);
    }

    public static Entitlements parse(String body) {
        if (body == null) {
            return null;
        }
        JsonValue root = Json.parse(body);
        LinkedHashSet<String> items = new LinkedHashSet<String>();
        JsonValue list = root.get("items");
        if (list.isArray()) {
            for (JsonValue entry : list.items()) {
                String code = entry.asString(null);
                if (code == null || code.trim().isEmpty()) continue;
                items.add(code.trim());
            }
        }
        LinkedHashMap<String, Set<String>> variants = new LinkedHashMap<String, Set<String>>();
        JsonValue byItem = root.get("variants");
        if (byItem.isObject()) {
            for (String code : byItem.keys()) {
                JsonValue names = byItem.get(code);
                if (!names.isArray()) continue;
                LinkedHashSet<String> owned = new LinkedHashSet<String>();
                for (JsonValue name : names.items()) {
                    String value = name.asString(null);
                    if (value == null || value.trim().isEmpty()) continue;
                    owned.add(value.trim());
                }
                variants.put(code.trim(), owned);
            }
        }
        return new Entitlements(items, variants);
    }

    public Set<String> items() {
        return this.items;
    }

    public boolean owns(String code) {
        return code != null && this.items.contains(code);
    }

    public boolean ownsVariant(String code, String variant) {
        if (!this.owns(code)) {
            return false;
        }
        Set<String> names = this.variants.get(code);
        return variant == null || names == null || names.contains(variant.toLowerCase(Locale.ROOT));
    }
}

