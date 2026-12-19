/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.millida.core.cosmetics.ArmorPart;
import net.millida.core.cosmetics.CosmeticAccess;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.CosmeticVariant;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.cosmetics.PlayerBadge;
import net.millida.core.cosmetics.PlayerFlair;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class CosmeticCodec {
    private CosmeticCodec() {
    }

    public static List<CosmeticItem> parseCatalog(String json) {
        JsonValue array;
        JsonValue root = Json.parse(json);
        JsonValue jsonValue = array = root.isArray() ? root : root.get("items");
        if (!array.isArray()) {
            return Collections.emptyList();
        }
        ArrayList<CosmeticItem> items = new ArrayList<CosmeticItem>();
        for (JsonValue element : array.items()) {
            CosmeticItem item = CosmeticCodec.parseItem(element);
            if (item == null || !item.valid()) continue;
            items.add(item);
        }
        return Collections.unmodifiableList(items);
    }

    public static Map<String, Integer> parsePrices(String json) {
        LinkedHashMap<String, Integer> out = new LinkedHashMap<String, Integer>();
        JsonValue items = Json.parse(json).get("items");
        if (!items.isArray()) {
            return out;
        }
        for (JsonValue entry : items.items()) {
            String id = entry.get("id").asString(null);
            int price = entry.get("priceRubies").asInt(-1);
            if (id == null || id.trim().isEmpty() || price <= 0) continue;
            out.put(id.trim(), price);
        }
        return out;
    }

    public static Map<String, String> parseChannels(String json) {
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        JsonValue items = Json.parse(json).get("items");
        if (!items.isArray()) {
            return out;
        }
        for (JsonValue entry : items.items()) {
            String id = entry.get("id").asString(null);
            String channel = entry.get("channel").asString(null);
            if (id == null || id.trim().isEmpty() || channel == null || channel.trim().isEmpty()) continue;
            out.put(id.trim(), channel.trim().toUpperCase(Locale.ROOT));
        }
        return out;
    }

    public static Map<String, String> parseRarities(String json) {
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        JsonValue items = Json.parse(json).get("items");
        if (!items.isArray()) {
            return out;
        }
        for (JsonValue entry : items.items()) {
            String id = entry.get("id").asString(null);
            String rarity = entry.get("rarity").asString(null);
            if (id == null || id.trim().isEmpty() || rarity == null || rarity.trim().isEmpty()) continue;
            out.put(id.trim(), rarity.trim().toUpperCase(Locale.ROOT));
        }
        return out;
    }

    public static CosmeticItem parseItem(JsonValue object) {
        CosmeticSlot slot = CosmeticSlot.parse(object.get("slot").asString(null));
        if (slot == null) {
            return null;
        }
        return new CosmeticItem(object.get("id").asString(null), object.get("name").asString(null), slot, object.get("model").asString(null), CosmeticCodec.brand(object.get("texture")), CosmeticCodec.brand(object.get("emissive")), CosmeticCodec.brand(object.get("animation")), CosmeticAccess.parse(object.get("access").asString(null)), object.get("dyeable").asBoolean(false), CosmeticCodec.color(object.get("color").asString(null)), object.get("hidesHelmet").asBoolean(false), CosmeticCodec.variants(object.get("variants")), CosmeticCodec.strings(object.get("masks")), CosmeticCodec.hides(object.get("hides")), CosmeticCodec.armor(object.get("hidesArmor")), object.get("side").asString(null), object.get("frames").asInt(1), CosmeticCodec.brand(object.get("preview")));
    }

    static String brand(JsonValue value) {
        return HttpTransport.brandText(value.asString(null));
    }

    static List<CosmeticVariant> variants(JsonValue array) {
        if (!array.isArray()) {
            return Collections.emptyList();
        }
        ArrayList<CosmeticVariant> out = new ArrayList<CosmeticVariant>();
        for (JsonValue entry : array.items()) {
            CosmeticVariant variant = new CosmeticVariant(entry.get("name").asString(null), CosmeticCodec.brand(entry.get("texture")), CosmeticCodec.brand(entry.get("emissive")), CosmeticCodec.color(entry.get("color").asString(null)), entry.get("frames").asInt(1), entry.get("code").asString(null), entry.get("price").asInt(-1), entry.get("title").asString(null), CosmeticCodec.brand(entry.get("preview")));
            if (!variant.valid()) continue;
            out.add(variant);
        }
        return out;
    }

    static Map<String, String> strings(JsonValue object) {
        if (!object.isObject()) {
            return Collections.emptyMap();
        }
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        for (String key : object.keys()) {
            String value = object.get(key).asString(null);
            if (value == null || value.trim().isEmpty()) continue;
            out.put(key.toLowerCase(Locale.ROOT), value.trim());
        }
        return out;
    }

    static Map<String, Set<String>> hides(JsonValue object) {
        if (!object.isObject()) {
            return Collections.emptyMap();
        }
        LinkedHashMap<String, Set<String>> out = new LinkedHashMap<String, Set<String>>();
        for (String key : object.keys()) {
            JsonValue bones = object.get(key);
            LinkedHashSet<String> names = new LinkedHashSet<String>();
            if (bones.isArray()) {
                for (JsonValue jsonValue : bones.items()) {
                    String name = jsonValue.asString(null);
                    if (name == null || name.trim().isEmpty()) continue;
                    names.add(name.trim());
                }
            } else if (bones.isObject()) {
                for (String string : bones.keys()) {
                    if (!bones.get(string).asBoolean(false)) continue;
                    names.add(string);
                }
            }
            if (names.isEmpty()) continue;
            out.put(key, Collections.unmodifiableSet(names));
        }
        return out;
    }

    static Set<ArmorPart> armor(JsonValue array) {
        if (!array.isArray()) {
            return Collections.emptySet();
        }
        LinkedHashSet<ArmorPart> out = new LinkedHashSet<ArmorPart>();
        for (JsonValue entry : array.items()) {
            ArmorPart part = ArmorPart.parse(entry.asString(null));
            if (part == null) continue;
            out.add(part);
        }
        return out;
    }

    public static Map<UUID, CosmeticSet> parseEquipped(String json) {
        UUID id;
        JsonValue root = Json.parse(json);
        if (!root.isObject()) {
            return Collections.emptyMap();
        }
        JsonValue players = root.get("players");
        JsonValue badges = root.get("badges");
        JsonValue tiers = root.get("tiers");
        JsonValue marks = root.get("marks");
        JsonValue flairs = root.get("flair");
        HashMap<UUID, CosmeticSet> out = new HashMap<UUID, CosmeticSet>();
        if (players.isObject()) {
            for (String key : players.keys()) {
                id = CosmeticCodec.uuid(key);
                if (id == null) continue;
                out.put(id, CosmeticCodec.parseSet(players.get(key), CosmeticCodec.badgeOf(badges, tiers, key), CosmeticCodec.markOf(marks, key), CosmeticCodec.flairOf(flairs, key)));
            }
        } else if (players.isArray()) {
            for (JsonValue player : players.items()) {
                String key = player.get("uuid").asString(null);
                UUID id2 = CosmeticCodec.uuid(key);
                if (id2 == null) continue;
                out.put(id2, CosmeticCodec.parseSet(player.get("cosmetics"), CosmeticCodec.badgeOf(badges, tiers, key), CosmeticCodec.markOf(marks, key), CosmeticCodec.flairOf(flairs, key)));
            }
        }
        if (badges != null && badges.isObject()) {
            for (String key : badges.keys()) {
                PlayerBadge badge;
                id = CosmeticCodec.uuid(key);
                if (id == null || out.containsKey(id) || !(badge = CosmeticCodec.badgeOf(badges, tiers, key)).shown()) continue;
                out.put(id, new CosmeticSet(Collections.emptyList(), badge, CosmeticCodec.markOf(marks, key), CosmeticCodec.flairOf(flairs, key)));
            }
        }
        return Collections.unmodifiableMap(out);
    }

    public static CosmeticSet parsePublished(UUID player, JsonValue data) {
        if (player == null || data == null || !data.isObject()) {
            return null;
        }
        JsonValue players = data.get("players");
        if (!players.isObject() && !players.isArray()) {
            return null;
        }
        Map<UUID, CosmeticSet> sets = CosmeticCodec.parseEquipped(data.toJson());
        CosmeticSet own = sets.get(player);
        if (own != null) {
            return own;
        }
        if (sets.size() == 1) {
            return sets.values().iterator().next();
        }
        return CosmeticSet.EMPTY;
    }

    private static PlayerFlair flairOf(JsonValue flairs, String key) {
        if (flairs == null || !flairs.isObject() || key == null) {
            return PlayerFlair.NONE;
        }
        return PlayerFlair.parse(flairs.get(key));
    }

    private static String markOf(JsonValue marks, String key) {
        if (marks == null || !marks.isObject() || key == null) {
            return null;
        }
        return marks.get(key).asString(null);
    }

    private static PlayerBadge badgeOf(JsonValue badges, JsonValue tiers, String key) {
        if (badges == null || !badges.isObject() || key == null) {
            return PlayerBadge.NONE;
        }
        PlayerBadge badge = PlayerBadge.parse(badges.get(key).asString(null));
        if (tiers == null || !tiers.isObject()) {
            return badge;
        }
        return badge.withTier(tiers.get(key).asString(null));
    }

    public static CosmeticSet parseSet(JsonValue array) {
        return CosmeticCodec.parseSet(array, PlayerBadge.NONE);
    }

    public static CosmeticSet parseSet(JsonValue array, PlayerBadge badge) {
        return CosmeticCodec.parseSet(array, badge, null);
    }

    public static CosmeticSet parseSet(JsonValue array, PlayerBadge badge, String mark) {
        return CosmeticCodec.parseSet(array, badge, mark, PlayerFlair.NONE);
    }

    public static CosmeticSet parseSet(JsonValue array, PlayerBadge badge, String mark, PlayerFlair flair) {
        if (array == null || !array.isArray()) {
            return badge.shown() ? new CosmeticSet(Collections.emptyList(), badge, mark, flair) : CosmeticSet.EMPTY;
        }
        ArrayList<EquippedCosmetic> items = new ArrayList<EquippedCosmetic>();
        for (JsonValue entry : array.items()) {
            CosmeticSlot slot = CosmeticSlot.parse(entry.get("slot").asString(null));
            String itemId = entry.get("id").asString(null);
            if (slot == null || itemId == null || itemId.trim().isEmpty()) continue;
            items.add(new EquippedCosmetic(itemId, slot, CosmeticCodec.color(entry.get("color").asString(null)), CosmeticCodec.expiry(entry.get("expiresAt")), entry.get("variant").asString(null), entry.get("side").asString(null)));
        }
        if (items.isEmpty()) {
            return badge.shown() ? new CosmeticSet(Collections.emptyList(), badge, mark, flair) : CosmeticSet.EMPTY;
        }
        return new CosmeticSet(items, badge, mark, flair);
    }

    public static String equippedRequest(List<UUID> players) {
        StringBuilder body = new StringBuilder("{\"players\":[");
        for (int i = 0; i < players.size(); ++i) {
            if (i > 0) {
                body.append(',');
            }
            body.append('\"').append(players.get(i)).append('\"');
        }
        return body.append("]}").toString();
    }

    static UUID uuid(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String value = raw.trim();
        if (value.length() == 32) {
            value = value.replaceAll("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5");
        }
        try {
            return UUID.fromString(value);
        }
        catch (IllegalArgumentException e) {
            return null;
        }
    }

    static int color(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return -1;
        }
        String value = raw.trim();
        if (value.startsWith("#")) {
            value = value.substring(1);
        }
        try {
            return (int)(Long.parseLong(value, 16) & 0xFFFFFFL);
        }
        catch (NumberFormatException e) {
            return -1;
        }
    }

    static long expiry(JsonValue value) {
        if (value.isNumber()) {
            return (long)value.asDouble(0.0);
        }
        String raw = value.asString(null);
        if (raw == null || raw.trim().isEmpty()) {
            return 0L;
        }
        String text = raw.trim();
        try {
            return Long.parseLong(text);
        }
        catch (NumberFormatException ignored) {
            try {
                return Instant.parse(text).toEpochMilli();
            }
            catch (RuntimeException e) {
                return 0L;
            }
        }
    }
}

