/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.packs;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.vendor.webp.WebP;

public final class PackCatalog {
    public static final String API = "https://api.fabiapps.us.ci/v2/catalog";
    public static final String SITE = "https://fabiapps.us.ci/texture-packs/";
    public static final int PAGE = 24;
    static final int MAX_JSON = 0x200000;
    static final int MAX_IMAGE = 0x600000;
    static final int MAX_SIDE = 4096;
    static final int MAX_PICTURES = 64;
    static final long RETRY_MILLIS = 30000L;
    private static final Pattern SLUG = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9_-]{0,127}$");
    private final Fetch fetch;
    private final ExecutorService lists;
    private final ExecutorService pictures;
    private final Map<String, Picture> decoded = new LinkedHashMap<String, Picture>(64, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Picture> eldest) {
            return this.size() > 64;
        }
    };
    private final Map<String, Long> loading = new HashMap<String, Long>();
    private final Map<String, Long> failed = new HashMap<String, Long>();

    public PackCatalog(Fetch fetch) {
        this.fetch = fetch;
        this.lists = Executors.newFixedThreadPool(4, PackCatalog.daemon("millida-packs"));
        this.pictures = Executors.newFixedThreadPool(3, PackCatalog.daemon("millida-pack-pictures"));
    }

    public static PackCatalog online(final String userAgent) {
        return new PackCatalog(new Fetch(){

            @Override
            public byte[] get(String url, int maxBytes) throws Exception {
                return PackCatalog.download(url, maxBytes, userAgent);
            }
        });
    }

    static String listing(String version, String category, String query, String sort, int page) {
        StringBuilder url = new StringBuilder(API).append("/listing?section=texture-packs");
        PackCatalog.add(url, "version", version);
        PackCatalog.add(url, "category", category);
        PackCatalog.add(url, "q", query == null ? null : query.trim());
        PackCatalog.add(url, "sort", sort);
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
        if (last != null) {
            throw last;
        }
        return null;
    }

    public void page(final String version, final String category, final String query, final String sort, final int page, final Done<Page> done) {
        this.lists.execute(new Runnable(){

            @Override
            public void run() {
                Page result;
                try {
                    byte[] body = PackCatalog.this.json(PackCatalog.listing(version, category, query, sort, page));
                    result = PackCatalog.parsePage(new String(body, "UTF-8"));
                }
                catch (Exception unreachable) {
                    result = new Page(Collections.emptyList(), 0, 0, "network");
                }
                done.done(result);
            }
        });
    }

    public void details(final String slug, final Done<Details> done) {
        if (slug == null || !SLUG.matcher(slug).matches()) {
            done.done(null);
            return;
        }
        this.lists.execute(new Runnable(){

            @Override
            public void run() {
                Details result;
                try {
                    byte[] body = PackCatalog.this.json("https://api.fabiapps.us.ci/v2/catalog/items/" + slug);
                    result = PackCatalog.parseDetails(slug, new String(body, "UTF-8"));
                }
                catch (Exception unreachable) {
                    result = null;
                }
                done.done(result);
            }
        });
    }

    static Page parsePage(String body) {
        JsonValue root = Json.parse(body);
        JsonValue items = root.get("items");
        if (!items.isArray()) {
            return new Page(Collections.emptyList(), 0, 0, "answer");
        }
        ArrayList<Pack> packs = new ArrayList<Pack>();
        for (JsonValue raw : items.items()) {
            Pack pack = PackCatalog.pack(raw);
            if (pack != null) {
                packs.add(pack);
            }
            if (packs.size() < 24) continue;
            break;
        }
        return new Page(Collections.unmodifiableList(packs), Math.max(0, root.get("total").asInt(packs.size())), Math.max(1, root.get("pages").asInt(1)), null);
    }

    static Pack pack(JsonValue raw) {
        String slug = raw.get("slug").asString("");
        String title = PackCatalog.text(raw.get("title").asString(""), 80);
        if (!SLUG.matcher(slug).matches() || title.isEmpty()) {
            return null;
        }
        long downloads = Math.max((long)raw.get("sourceDownloads").asDouble(0.0), (long)raw.get("downloads").asDouble(0.0));
        return new Pack(slug, PackCatalog.cleanTitle(title), PackCatalog.text(raw.get("author").asString(""), 40), PackCatalog.text(raw.get("summary").asString(""), 600), PackCatalog.image(raw.get("cover").asString(null)), PackCatalog.image(raw.get("icon").asString(null)), downloads, PackCatalog.strings(raw.get("versions"), 64, 16), PackCatalog.strings(raw.get("categories"), 12, 24), PackCatalog.text(raw.get("fileName").asString(""), 80));
    }

    static Details parseDetails(String slug, String body) {
        JsonValue pictures;
        JsonValue root = Json.parse(body);
        if (!slug.equals(root.get("slug").asString(""))) {
            return null;
        }
        ArrayList<String> gallery = new ArrayList<String>();
        String cover = PackCatalog.image(root.get("cover").asString(null));
        if (cover != null) {
            gallery.add(cover);
        }
        if ((pictures = root.get("gallery")).isArray()) {
            for (JsonValue each : pictures.items()) {
                String url = PackCatalog.image(each.asString(null));
                if (url != null && !gallery.contains(url)) {
                    gallery.add(url);
                }
                if (gallery.size() < 8) continue;
                break;
            }
        }
        long size = 0L;
        String file = null;
        JsonValue files = root.get("files");
        if (files.isArray() && !files.items().isEmpty()) {
            JsonValue first = files.items().get(0);
            size = Math.max(0L, (long)first.get("size").asDouble(0.0));
            file = PackCatalog.text(first.get("fileName").asString(""), 80);
        }
        String description = PackCatalog.text(root.get("summary").asString(""), 900);
        return new Details(slug, description, Collections.unmodifiableList(gallery), size, file);
    }

    public static String cleanTitle(String title) {
        String name = title;
        for (String cut : new String[]{" \u2014 ", " \u2013 ", " - ", " | "}) {
            int at = name.indexOf(cut);
            if (at <= 2) continue;
            name = name.substring(0, at);
        }
        return name.trim();
    }

    public static String image(String url) {
        if (url == null) {
            return null;
        }
        String trimmed = url.trim();
        return trimmed.startsWith("https://") && trimmed.length() < 600 && trimmed.indexOf(32) < 0 ? trimmed : null;
    }

    private static List<String> strings(JsonValue list, int max, int maxLength) {
        if (!list.isArray()) {
            return Collections.emptyList();
        }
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

    public static String text(String raw, int max) {
        if (raw == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < raw.length() && out.length() < max; ++i) {
            char c = raw.charAt(i);
            out.append(Character.isISOControl(c) ? (char)' ' : (char)c);
        }
        return out.toString().trim();
    }

    public synchronized Picture picture(final String url, final Shape shape) {
        if (url == null) {
            return null;
        }
        final String key = shape.name() + "@" + url;
        Picture known = this.decoded.get(key);
        if (known != null) {
            return known;
        }
        long now = System.currentTimeMillis();
        Long failedAt = this.failed.get(key);
        if (this.loading.containsKey(key) || failedAt != null && now - failedAt < 30000L) {
            return null;
        }
        this.loading.put(key, now);
        this.pictures.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                Picture made;
                try {
                    made = PackCatalog.decode(PackCatalog.this.fetch.get(url, 0x600000), shape);
                }
                catch (Exception unreadable) {
                    made = null;
                }
                PackCatalog packCatalog = PackCatalog.this;
                synchronized (packCatalog) {
                    PackCatalog.this.loading.remove(key);
                    if (made != null) {
                        PackCatalog.this.decoded.put(key, made);
                        PackCatalog.this.failed.remove(key);
                    } else {
                        PackCatalog.this.failed.put(key, System.currentTimeMillis());
                    }
                }
            }
        });
        return null;
    }

    public synchronized boolean failed(String url, Shape shape) {
        return url != null && this.failed.containsKey(shape.name() + "@" + url);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Picture decode(byte[] bytes, Shape shape) throws IOException {
        if (bytes == null) {
            return null;
        }
        if (WebP.is(bytes)) {
            BufferedImage image = WebP.read(bytes);
            return image == null ? null : PackCatalog.fill(image, shape.width, shape.height);
        }
        try (ImageInputStream stream = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes));){
            ImageReader reader;
            block17: {
                if (stream == null) {
                    Picture picture = null;
                    return picture;
                }
                Iterator<ImageReader> readers = ImageIO.getImageReaders(stream);
                if (!readers.hasNext()) {
                    Picture picture = null;
                    return picture;
                }
                reader = readers.next();
                try {
                    reader.setInput(stream, true, true);
                    int width = reader.getWidth(0);
                    int height = reader.getHeight(0);
                    if (width > 0 && height > 0 && width <= 4096 && height <= 4096) break block17;
                    Picture picture = null;
                    reader.dispose();
                    return picture;
                }
                catch (Throwable throwable) {
                    reader.dispose();
                    throw throwable;
                }
            }
            BufferedImage image = reader.read(0);
            Picture picture = image == null ? null : PackCatalog.fill(image, shape.width, shape.height);
            reader.dispose();
            return picture;
        }
    }

    public static Picture fill(BufferedImage image, int width, int height) {
        Graphics2D g;
        boolean pixelArt;
        int sw = image.getWidth();
        int sh = image.getHeight();
        float scale = Math.max((float)width / (float)sw, (float)height / (float)sh);
        int cropW = Math.min(sw, Math.round((float)width / scale));
        int cropH = Math.min(sh, Math.round((float)height / scale));
        BufferedImage source = image.getSubimage((sw - cropW) / 2, (sh - cropH) / 2, cropW, cropH);
        boolean bl = pixelArt = sw <= 128 && sh <= 128 && scale >= 1.0f;
        while (!pixelArt && source.getWidth() / 2 >= width && source.getHeight() / 2 >= height) {
            BufferedImage half = new BufferedImage(source.getWidth() / 2, source.getHeight() / 2, 2);
            g = half.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(source, 0, 0, half.getWidth(), half.getHeight(), null);
            g.dispose();
            source = half;
        }
        BufferedImage out = new BufferedImage(width, height, 2);
        g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, pixelArt ? RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR : RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(source, 0, 0, width, height, null);
        g.dispose();
        return new Picture(width, height, out.getRGB(0, 0, width, height, null, 0, width));
    }

    /*
     * Exception decompiling
     */
    public static byte[] download(String url, int maxBytes, String userAgent) throws Exception {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [12[WHILELOOP]], but top level block is 5[TRYBLOCK]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    private static ThreadFactory daemon(final String name) {
        return new ThreadFactory(){

            @Override
            public Thread newThread(Runnable task) {
                Thread thread = new Thread(task, name);
                thread.setDaemon(true);
                thread.setPriority(1);
                return thread;
            }
        };
    }

    public static interface Fetch {
        public byte[] get(String var1, int var2) throws Exception;
    }

    public static interface Done<T> {
        public void done(T var1);
    }

    public static final class Page {
        public final List<Pack> packs;
        public final int total;
        public final int pages;
        public final String error;

        Page(List<Pack> packs, int total, int pages, String error) {
            this.packs = packs;
            this.total = total;
            this.pages = pages;
            this.error = error;
        }
    }

    public static final class Pack {
        public final String slug;
        public final String title;
        public final String author;
        public final String summary;
        public final String cover;
        public final String icon;
        public final long downloads;
        public final List<String> versions;
        public final List<String> categories;
        public final String fileName;

        Pack(String slug, String title, String author, String summary, String cover, String icon, long downloads, List<String> versions, List<String> categories, String fileName) {
            this.fileName = fileName == null ? "" : fileName;
            this.slug = slug;
            this.title = title;
            this.author = author;
            this.summary = summary;
            this.cover = cover;
            this.icon = icon;
            this.downloads = downloads;
            this.versions = versions;
            this.categories = categories;
        }
    }

    public static final class Details {
        public final String slug;
        public final String description;
        public final List<String> gallery;
        public final long size;
        public final String file;

        Details(String slug, String description, List<String> gallery, long size, String file) {
            this.slug = slug;
            this.description = description;
            this.gallery = gallery;
            this.size = size;
            this.file = file;
        }
    }

    public static enum Shape {
        COVER(384, 216),
        LARGE(960, 540),
        ICON(64, 64);

        public final int width;
        public final int height;

        private Shape(int width, int height) {
            this.width = width;
            this.height = height;
        }
    }

    public static final class Picture {
        public final int width;
        public final int height;
        public final int[] argb;

        public Picture(int width, int height, int[] argb) {
            this.width = width;
            this.height = height;
            this.argb = argb;
        }
    }
}

