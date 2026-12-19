/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.regex.Pattern;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.mods.ModLibrary;
import net.millida.core.packs.PackCatalog;

public final class ModCatalog {
    public static final int PAGE = 24;
    static final int MAX_JSON = 0x200000;
    private static final Pattern SLUG = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9_-]{0,127}$");
    private final PackCatalog.Fetch fetch;
    private final ExecutorService lists = Executors.newFixedThreadPool(2, new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-mods");
            thread.setDaemon(true);
            thread.setPriority(1);
            return thread;
        }
    });

    public ModCatalog(PackCatalog.Fetch fetch) {
        this.fetch = fetch;
    }

    public static ModCatalog online(final String userAgent) {
        return new ModCatalog(new PackCatalog.Fetch(){

            @Override
            public byte[] get(String url, int maxBytes) throws Exception {
                return PackCatalog.download(url, maxBytes, userAgent);
            }
        });
    }

    static String listing(String version, String loader, String category, String query, String sort, int page) {
        StringBuilder url = new StringBuilder("https://api.fabiapps.us.ci/v2/catalog").append("/listing?section=mods");
        ModCatalog.add(url, "version", version);
        ModCatalog.add(url, "loader", loader);
        ModCatalog.add(url, "category", category);
        ModCatalog.add(url, "q", query == null ? null : query.trim());
        ModCatalog.add(url, "sort", sort);
        if (page > 1) {
            url.append("&page=").append(page);
        }
        return url.append("&perPage=").append(24).toString();
    }

    private static void add(StringBuilder url, String key, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        try {
            url.append('&').append(key).append('=').append(URLEncoder.encode(value, "UTF-8").replace("+", "%20"));
        }
        catch (UnsupportedEncodingException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    public void page(final String version, final String loader, final String category, final String query, final String sort, final int page, final PackCatalog.Done<Page> done) {
        this.lists.execute(new Runnable(){

            @Override
            public void run() {
                Page result;
                try {
                    result = ModCatalog.parsePage(new String(ModCatalog.this.json(ModCatalog.listing(version, loader, category, query, sort, page)), "UTF-8"));
                }
                catch (Exception unreachable) {
                    result = new Page(Collections.emptyList(), 0, 0, "network");
                }
                done.done(result);
            }
        });
    }

    private byte[] json(String url) throws Exception {
        Exception last = null;
        for (int attempt = 0; attempt < 2; ++attempt) {
            try {
                byte[] body = this.fetch.get(url, 0x200000);
                if (body == null) continue;
                return body;
            }
            catch (Exception failed) {
                last = failed;
            }
        }
        throw last != null ? last : new IllegalStateException("no answer");
    }

    static Page parsePage(String body) {
        JsonValue root = Json.parse(body);
        JsonValue items = root.get("items");
        if (!items.isArray()) {
            return new Page(Collections.emptyList(), 0, 0, "answer");
        }
        ArrayList<Entry> mods = new ArrayList<Entry>();
        for (JsonValue raw : items.items()) {
            Entry entry = ModCatalog.entry(raw);
            if (entry != null) {
                mods.add(entry);
            }
            if (mods.size() < 24) continue;
            break;
        }
        return new Page(Collections.unmodifiableList(mods), Math.max(0, root.get("total").asInt(mods.size())), Math.max(1, root.get("pages").asInt(1)), null);
    }

    static Entry entry(JsonValue raw) {
        String slug = raw.get("slug").asString("");
        String title = PackCatalog.text(raw.get("title").asString(""), 80);
        if (!SLUG.matcher(slug).matches() || title.isEmpty()) {
            return null;
        }
        long downloads = Math.max((long)raw.get("sourceDownloads").asDouble(0.0), (long)raw.get("downloads").asDouble(0.0));
        return new Entry(slug, PackCatalog.cleanTitle(title), PackCatalog.text(raw.get("author").asString(""), 40), PackCatalog.text(raw.get("summary").asString(""), 600), PackCatalog.image(raw.get("cover").asString(null)), PackCatalog.image(raw.get("icon").asString(null)), downloads, ModCatalog.side(raw.get("side").asString("")), ModCatalog.strings(raw.get("versions"), 64, 16), ModCatalog.strings(raw.get("loaders"), 8, 16), ModCatalog.strings(raw.get("categories"), 12, 24));
    }

    static ModLibrary.Side side(String raw) {
        String upper = raw.toUpperCase(Locale.ROOT);
        if (upper.equals("CLIENT")) {
            return ModLibrary.Side.CLIENT;
        }
        if (upper.equals("SERVER")) {
            return ModLibrary.Side.SERVER;
        }
        return upper.equals("BOTH") ? ModLibrary.Side.BOTH : ModLibrary.Side.UNKNOWN;
    }

    private static List<String> strings(JsonValue list, int max, int maxLength) {
        ArrayList<String> out = new ArrayList<String>();
        for (JsonValue each : list.items()) {
            String value = PackCatalog.text(each.asString(""), maxLength);
            if (!value.isEmpty()) {
                out.add(value);
            }
            if (out.size() < max) continue;
            break;
        }
        return Collections.unmodifiableList(out);
    }

    public static final class Page {
        public final List<Entry> mods;
        public final int total;
        public final int pages;
        public final String error;

        Page(List<Entry> mods, int total, int pages, String error) {
            this.mods = mods;
            this.total = total;
            this.pages = pages;
            this.error = error;
        }
    }

    public static final class Entry {
        public final String slug;
        public final String title;
        public final String author;
        public final String summary;
        public final String cover;
        public final String icon;
        public final long downloads;
        public final ModLibrary.Side side;
        public final List<String> versions;
        public final List<String> loaders;
        public final List<String> categories;

        Entry(String slug, String title, String author, String summary, String cover, String icon, long downloads, ModLibrary.Side side, List<String> versions, List<String> loaders, List<String> categories) {
            this.slug = slug;
            this.title = title;
            this.author = author;
            this.summary = summary;
            this.cover = cover;
            this.icon = icon;
            this.downloads = downloads;
            this.side = side;
            this.versions = versions;
            this.loaders = loaders;
            this.categories = categories;
        }
    }
}

