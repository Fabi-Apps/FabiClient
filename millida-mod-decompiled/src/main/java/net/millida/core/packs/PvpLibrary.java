/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.packs;

import java.io.File;
import java.net.URLDecoder;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.packs.PackCatalog;

public final class PvpLibrary
implements PackCatalog.Fetch {
    static final String HOST = "https://pvp.local/";
    private final File root;
    private final List<Entry> entries = new ArrayList<Entry>();
    private final Map<String, Entry> bySlug = new HashMap<String, Entry>();

    private PvpLibrary(File root) {
        this.root = root;
    }

    public static PvpLibrary find() {
        String forced = System.getProperty("millida.pvp");
        if (forced == null || forced.trim().isEmpty()) {
            return null;
        }
        File dir = new File(forced.trim());
        File index = new File(dir, "packs.json");
        if (!index.isFile()) {
            return null;
        }
        try {
            PvpLibrary library = new PvpLibrary(dir);
            library.load(new String(Files.readAllBytes(index.toPath()), "UTF-8"));
            return library.entries.isEmpty() ? null : library;
        }
        catch (Exception unreadable) {
            return null;
        }
    }

    private void load(String json) {
        for (JsonValue raw : Json.parse(json).items()) {
            Entry e = new Entry();
            e.slug = raw.get("slug").asString("");
            if (!e.slug.matches("[A-Za-z0-9][A-Za-z0-9_-]{0,127}") || !new File(this.root, "packs/" + e.slug).isDirectory()) continue;
            e.title = raw.get("title").asString(e.slug);
            e.author = raw.get("author").asString("");
            e.summary = raw.get("summary").asString("");
            e.description = raw.get("description").asString(e.summary);
            e.fileName = raw.get("file_name").asString(e.title + ".zip");
            String resolution = raw.get("resolution").asString("");
            e.resolution = resolution.contains("x") ? resolution.substring(0, resolution.indexOf(120)) + "x" : "";
            e.era = raw.get("era").asString("1.8");
            for (JsonValue tag : raw.get("tag_slugs").items()) {
                String slug = tag.asString("");
                if (slug.isEmpty() || slug.equals("pvp")) continue;
                e.tags.add(slug);
            }
            for (JsonValue version : raw.get("version_slugs").items()) {
                String text = version.asString("").replace("minecraft-", "");
                e.versions.add(text.equals("1.8") ? "1.8.9" : text);
            }
            e.downloads = (long)raw.get("downloads").asDouble(0.0);
            e.created = (long)raw.get("created_at").asDouble(0.0);
            e.updated = (long)raw.get("updated_at").asDouble(0.0);
            e.color = raw.get("color").asString(null);
            File folder = new File(this.root, "packs/" + e.slug);
            File[] files = folder.listFiles();
            if (files != null) {
                ArrayList<String> names = new ArrayList<String>();
                for (File file : files) {
                    if (!file.getName().startsWith("gallery-")) continue;
                    names.add(file.getName());
                }
                Collections.sort(names);
                e.gallery.addAll(names);
            }
            if (!new File(folder, "pack.zip").isFile()) continue;
            this.entries.add(e);
            this.bySlug.put(e.slug, e);
        }
    }

    public File zip(String slug) {
        Entry e = this.bySlug.get(slug);
        File zip = e == null ? null : new File(this.root, "packs/" + slug + "/pack.zip");
        return zip != null && zip.isFile() ? zip : null;
    }

    public String fileName(String slug) {
        Entry e = this.bySlug.get(slug);
        return e == null ? slug + ".zip" : e.fileName;
    }

    public boolean has(String slug) {
        return this.bySlug.containsKey(slug);
    }

    @Override
    public byte[] get(String url, int maxBytes) throws Exception {
        if (url.startsWith(HOST)) {
            String rest = url.substring(HOST.length());
            if (rest.contains("..")) {
                return null;
            }
            File file = new File(this.root, "packs/" + rest);
            return file.isFile() && file.length() <= (long)maxBytes ? Files.readAllBytes(file.toPath()) : null;
        }
        if (url.startsWith("https://api.fabiapps.us.ci/v2/catalog/listing?")) {
            return this.listing(PvpLibrary.params(url.substring(url.indexOf(63) + 1))).getBytes("UTF-8");
        }
        if (url.startsWith("https://api.fabiapps.us.ci/v2/catalog/items/")) {
            Entry e = this.bySlug.get(url.substring("https://api.fabiapps.us.ci/v2/catalog/items/".length()));
            return e == null ? null : this.details(e).getBytes("UTF-8");
        }
        return null;
    }

    private static Map<String, String> params(String query) throws Exception {
        HashMap<String, String> out = new HashMap<String, String>();
        for (String pair : query.split("&")) {
            int eq = pair.indexOf(61);
            if (eq <= 0) continue;
            out.put(pair.substring(0, eq), URLDecoder.decode(pair.substring(eq + 1), "UTF-8"));
        }
        return out;
    }

    private String listing(Map<String, String> params) {
        int from;
        String era = params.get("version");
        String category = params.get("category");
        String query = params.containsKey("q") ? params.get("q").trim().toLowerCase(Locale.ROOT) : "";
        String sort = params.containsKey("sort") ? params.get("sort") : "popular";
        int page = params.containsKey("page") ? Math.max(1, Integer.parseInt(params.get("page"))) : 1;
        int perPage = params.containsKey("perPage") ? Math.max(1, Integer.parseInt(params.get("perPage"))) : 24;
        ArrayList<Entry> found = new ArrayList<Entry>();
        for (Entry e : this.entries) {
            if (era != null && !era.isEmpty() && !era.equals(e.era) || category != null && !category.isEmpty() && !e.tags.contains(category) && !category.equals(e.resolution) && (!category.equals("32x+") || !PvpLibrary.big(e.resolution)) || !query.isEmpty() && !(e.title + " " + e.author).toLowerCase(Locale.ROOT).contains(query)) continue;
            found.add(e);
        }
        Comparator<Entry> order = "new".equals(sort) ? new Comparator<Entry>(){

            @Override
            public int compare(Entry a, Entry b) {
                return Long.compare(b.created, a.created);
            }
        } : ("updated".equals(sort) ? new Comparator<Entry>(){

            @Override
            public int compare(Entry a, Entry b) {
                return Long.compare(b.updated, a.updated);
            }
        } : new Comparator<Entry>(){

            @Override
            public int compare(Entry a, Entry b) {
                return Long.compare(b.downloads, a.downloads);
            }
        });
        Collections.sort(found, order);
        int pages = Math.max(1, (found.size() + perPage - 1) / perPage);
        StringBuilder out = new StringBuilder("{\"total\":").append(found.size()).append(",\"pages\":").append(pages).append(",\"items\":[");
        for (int i = from = (page - 1) * perPage; i < Math.min(found.size(), from + perPage); ++i) {
            Entry e = (Entry)found.get(i);
            out.append(i == from ? "" : ",").append("{\"slug\":").append(PvpLibrary.quote(e.slug)).append(",\"title\":").append(PvpLibrary.quote(e.title)).append(",\"author\":").append(PvpLibrary.quote(e.author)).append(",\"summary\":").append(PvpLibrary.quote(e.summary)).append(",\"fileName\":").append(PvpLibrary.quote(e.fileName)).append(",\"cover\":").append(PvpLibrary.quote(HOST + e.slug + "/" + this.picture(e.slug, "cover"))).append(",\"icon\":").append(PvpLibrary.quote(HOST + e.slug + "/" + this.picture(e.slug, "icon"))).append(",\"downloads\":").append(e.downloads).append(",\"versions\":").append(PvpLibrary.array(e.versions)).append(",\"categories\":").append(PvpLibrary.array(PvpLibrary.categories(e))).append('}');
        }
        return out.append("]}").toString();
    }

    private static boolean big(String resolution) {
        try {
            return resolution.endsWith("x") && Integer.parseInt(resolution.substring(0, resolution.length() - 1)) >= 32;
        }
        catch (NumberFormatException odd) {
            return false;
        }
    }

    private static List<String> categories(Entry e) {
        ArrayList<String> out = new ArrayList<String>();
        if (!e.resolution.isEmpty()) {
            out.add(e.resolution);
        }
        out.addAll(e.tags);
        return out;
    }

    private String details(Entry e) {
        File zip = this.zip(e.slug);
        StringBuilder gallery = new StringBuilder("[");
        for (int i = 0; i < e.gallery.size(); ++i) {
            gallery.append(i == 0 ? "" : ",").append(PvpLibrary.quote(HOST + e.slug + "/" + e.gallery.get(i)));
        }
        gallery.append(']');
        return "{\"slug\":" + PvpLibrary.quote(e.slug) + ",\"summary\":" + PvpLibrary.quote(e.description.length() > 900 ? e.description.substring(0, 900) : e.description) + ",\"cover\":" + PvpLibrary.quote(HOST + e.slug + "/" + this.picture(e.slug, "cover")) + ",\"gallery\":" + gallery + ",\"files\":[{\"size\":" + (zip == null ? 0L : zip.length()) + ",\"fileName\":" + PvpLibrary.quote(e.fileName) + "}]}";
    }

    private String picture(String slug, String name) {
        File folder = new File(this.root, "packs/" + slug);
        for (String ending : new String[]{".png", ".jpg", ".jpeg", ".webp", ".gif"}) {
            if (!new File(folder, name + ending).isFile()) continue;
            return name + ending;
        }
        return name + ".png";
    }

    private static String array(List<String> values) {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < values.size(); ++i) {
            out.append(i == 0 ? "" : ",").append(PvpLibrary.quote(values.get(i)));
        }
        return out.append(']').toString();
    }

    private static String quote(String text) {
        StringBuilder out = new StringBuilder("\"");
        String value = text == null ? "" : text;
        for (int i = 0; i < value.length(); ++i) {
            char c = value.charAt(i);
            if (c == '\"' || c == '\\') {
                out.append('\\').append(c);
                continue;
            }
            if (c < ' ') {
                out.append(String.format("\\u%04x", c));
                continue;
            }
            out.append(c);
        }
        return out.append('\"').toString();
    }

    static final class Entry {
        String slug;
        String title;
        String author;
        String summary;
        String description;
        String fileName;
        String resolution;
        String era;
        List<String> tags = new ArrayList<String>();
        List<String> gallery = new ArrayList<String>();
        List<String> versions = new ArrayList<String>();
        long downloads;
        long created;
        long updated;
        String color;

        Entry() {
        }
    }
}

