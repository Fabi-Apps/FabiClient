/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class AccountWardrobe {
    public static final String MILLIDA_DESIGN = "design:millida";

    private AccountWardrobe() {
    }

    public static Library parseLibrary(String json) {
        if (json == null) {
            return Library.EMPTY;
        }
        JsonValue root = Json.parse(json);
        ArrayList<Skin> skins = new ArrayList<Skin>();
        ArrayList<Cape> capes = new ArrayList<Cape>();
        JsonValue items = root.get("items");
        if (items.isArray()) {
            for (JsonValue item : items.items()) {
                String id = item.get("id").asString(null);
                String url = item.get("url").asString(null);
                if (id == null || url == null || url.isEmpty()) continue;
                String name = item.get("name").asString("");
                if ("cape".equals(item.get("kind").asString(""))) {
                    capes.add(new Cape("w:" + id, name, url, CapeSource.WARDROBE, id, false, null, null, 100));
                    continue;
                }
                skins.add(new Skin(id, name, url, "slim".equals(item.get("model").asString(""))));
            }
        }
        JsonValue active = root.get("active");
        return new Library(skins, capes, active.get("skinUrl").asString(null), active.get("capeUrl").asString(null));
    }

    public static List<Cape> parseCatalog(String json) {
        JsonValue list;
        ArrayList<Cape> out = new ArrayList<Cape>();
        if (json == null) {
            return out;
        }
        JsonValue root = Json.parse(json);
        JsonValue jsonValue = list = root.isArray() ? root : root.get("items");
        if (!list.isArray()) {
            return out;
        }
        for (JsonValue item : list.items()) {
            String id = item.get("id").asString(null);
            String url = item.get("url").asString(null);
            if (id == null || url == null || url.isEmpty()) continue;
            boolean locked = item.has("unlocked") && !item.get("unlocked").asBoolean(true);
            int progress = Math.max(0, Math.min(100, Math.round(item.get("progress").asFloat(locked ? 0.0f : 100.0f))));
            out.add(new Cape("cat:" + id, item.get("name").asString(""), url, CapeSource.CATALOG, id, locked, item.get("requirement").asString(null), item.get("rarity").asString(null), progress));
        }
        return out;
    }

    public static List<Cape> parseMojang(String json) {
        ArrayList<Cape> out = new ArrayList<Cape>();
        if (json == null) {
            return out;
        }
        JsonValue items = Json.parse(json).get("items");
        if (!items.isArray()) {
            return out;
        }
        for (JsonValue item : items.items()) {
            String id = item.get("id").asString(null);
            String url = item.get("url").asString(null);
            if (id == null || url == null || url.isEmpty()) continue;
            out.add(new Cape(id, item.get("name").asString(""), url, CapeSource.MOJANG, id, false, null, null, 100));
        }
        return out;
    }

    public static List<Cape> capes(Library library, List<Cape> catalog, List<Cape> mojang) {
        ArrayList open = new ArrayList();
        ArrayList<Cape> shut = new ArrayList<Cape>();
        for (Cape cape : catalog) {
            (cape.locked ? shut : open).add(cape);
        }
        ArrayList<Cape> ordered = new ArrayList<Cape>(library.capeItems);
        ordered.addAll(open);
        ordered.add(new Cape("millida", "FabiClient", null, CapeSource.DESIGN, MILLIDA_DESIGN, false, null, null, 100));
        ordered.addAll(mojang);
        ordered.addAll(shut);
        ArrayList<Cape> out = new ArrayList<Cape>();
        HashSet<String> seen = new HashSet<String>();
        for (Cape cape : ordered) {
            String print = cape.url == null ? cape.key : AccountWardrobe.textureKey(cape.url);
            if (!seen.add(print)) continue;
            out.add(cape);
        }
        return out;
    }

    public static Cape activeCape(List<Cape> capes, String activeUrl) {
        if (activeUrl == null || activeUrl.isEmpty()) {
            return null;
        }
        String wanted = AccountWardrobe.textureKey(activeUrl);
        for (Cape cape : capes) {
            if (cape.url == null || !AccountWardrobe.textureKey(cape.url).equals(wanted)) continue;
            return cape;
        }
        return null;
    }

    static String textureKey(String url) {
        int slash;
        String clean = url;
        int query = clean.indexOf(63);
        if (query >= 0) {
            clean = clean.substring(0, query);
        }
        String tail = (slash = clean.lastIndexOf(47)) >= 0 ? clean.substring(slash + 1) : clean;
        return tail.toLowerCase(Locale.ROOT);
    }

    public static String capeApplyPath(Cape cape) {
        if (cape.source == CapeSource.WARDROBE) {
            return "/launcher/wardrobe/" + AccountWardrobe.encode(cape.applyId) + "/apply";
        }
        return "/launcher/wardrobe/capes/" + AccountWardrobe.encode(cape.applyId) + "/apply";
    }

    public static String skinApplyPath(Skin skin) {
        return "/launcher/wardrobe/" + AccountWardrobe.encode(skin.id) + "/apply";
    }

    static String encode(String raw) {
        try {
            return URLEncoder.encode(raw, "UTF-8").replace("+", "%20");
        }
        catch (UnsupportedEncodingException impossible) {
            return raw;
        }
    }

    public static final class Library {
        public final List<Skin> skins;
        public final List<Cape> capeItems;
        public final String activeSkinUrl;
        public final String activeCapeUrl;
        static final Library EMPTY = new Library(new ArrayList<Skin>(), new ArrayList<Cape>(), null, null);

        Library(List<Skin> skins, List<Cape> capeItems, String activeSkinUrl, String activeCapeUrl) {
            this.skins = Collections.unmodifiableList(skins);
            this.capeItems = Collections.unmodifiableList(capeItems);
            this.activeSkinUrl = activeSkinUrl;
            this.activeCapeUrl = activeCapeUrl;
        }
    }

    public static final class Cape {
        public final String key;
        public final String name;
        public final String url;
        public final CapeSource source;
        public final String applyId;
        public final boolean locked;
        public final String requirement;
        public final String rarity;
        public final int progress;

        Cape(String key, String name, String url, CapeSource source, String applyId, boolean locked, String requirement, String rarity, int progress) {
            this.key = key;
            this.name = name;
            this.url = url;
            this.source = source;
            this.applyId = applyId;
            this.locked = locked;
            this.requirement = requirement;
            this.rarity = rarity;
            this.progress = progress;
        }
    }

    public static enum CapeSource {
        WARDROBE,
        CATALOG,
        DESIGN,
        MOJANG;

    }

    public static final class Skin {
        public final String id;
        public final String name;
        public final String url;
        public final boolean slim;

        Skin(String id, String name, String url, boolean slim) {
            this.id = id;
            this.name = name;
            this.url = url;
            this.slim = slim;
        }
    }
}

