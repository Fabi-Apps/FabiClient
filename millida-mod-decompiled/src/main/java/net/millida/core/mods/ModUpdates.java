/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.millida.core.http.FallbackTls;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.mods.ModChanges;
import net.millida.core.mods.ModInstaller;
import net.millida.core.mods.ModLibrary;
import net.millida.core.packs.CatalogFiles;
import net.millida.core.packs.PackCatalog;

public final class ModUpdates {
    public static final String ENDPOINT = "https://api.modrinth.com/v2/version_files/update";
    public static final String CURRENT = "https://api.modrinth.com/v2/version_files";
    static final int MAX_HASHES = 1000;
    static final int MAX_ANSWER = 0x400000;
    private static final String MODRINTH_CDN = "cdn.modrinth.com";
    private final String userAgent;
    private final ExecutorService worker = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-mod-updates");
            thread.setDaemon(true);
            thread.setPriority(1);
            return thread;
        }
    });

    public ModUpdates(String userAgent) {
        this.userAgent = userAgent;
    }

    public void check(final List<ModLibrary.Mod> mods, final String gameVersion, final String loader, final Done done) {
        this.worker.execute(new Runnable(){

            @Override
            public void run() {
                List<Update> found;
                try {
                    found = ModUpdates.this.checkNow(mods, gameVersion, loader);
                }
                catch (Exception unreachable) {
                    found = null;
                }
                done.done(found);
            }
        });
    }

    public List<Update> checkNow(List<ModLibrary.Mod> mods, String gameVersion, String loader) throws Exception {
        LinkedHashMap<String, List<String>> filesBySum = new LinkedHashMap<String, List<String>>();
        for (ModLibrary.Mod mod : mods) {
            String sum;
            if (mod.broken || !mod.updateChecks || filesBySum.size() >= 1000 || (sum = mod.sha512()).isEmpty()) continue;
            ArrayList<String> files = (ArrayList<String>)filesBySum.get(sum);
            if (files == null) {
                files = new ArrayList<String>();
                filesBySum.put(sum, files);
            }
            files.add(mod.file);
        }
        if (filesBySum.isEmpty() || gameVersion == null || loader == null) {
            return Collections.emptyList();
        }
        String current = this.post(CURRENT, ModUpdates.currentBody(filesBySum.keySet()));
        String newest = this.post(ENDPOINT, ModUpdates.body(filesBySum.keySet(), gameVersion, loader));
        return ModUpdates.parse(current, newest, filesBySum);
    }

    static String currentBody(Collection<String> hashes) {
        StringBuilder out = new StringBuilder("{");
        ModUpdates.hashes(out, hashes);
        return out.append(",\"algorithm\":\"sha512\"}").toString();
    }

    private static void hashes(StringBuilder out, Collection<String> hashes) {
        out.append("\"hashes\":[");
        boolean first = true;
        for (String hash : hashes) {
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append('\"').append(Json.escape(hash)).append('\"');
        }
        out.append(']');
    }

    static String body(Collection<String> hashes, String gameVersion, String loader) {
        StringBuilder out = new StringBuilder("{");
        ModUpdates.hashes(out, hashes);
        out.append(",\"algorithm\":\"sha512\",\"loaders\":[");
        List<String> loaders = ModInstaller.accepted(loader);
        for (int i = 0; i < loaders.size(); ++i) {
            if (i > 0) {
                out.append(',');
            }
            out.append('\"').append(Json.escape(loaders.get(i))).append('\"');
        }
        return out.append("],\"game_versions\":[\"").append(Json.escape(gameVersion)).append("\"],\"version_types\":[\"release\"]}").toString();
    }

    static Map<String, Instant> published(String answer) {
        JsonValue root = Json.parse(answer);
        LinkedHashMap<String, Instant> out = new LinkedHashMap<String, Instant>();
        for (String hash : root.keys()) {
            Instant date = ModUpdates.date(root.get(hash).get("date_published").asString(""));
            if (date == null) continue;
            out.put(hash.toLowerCase(Locale.ROOT), date);
        }
        return out;
    }

    private static Instant date(String raw) {
        try {
            return Instant.parse(raw);
        }
        catch (RuntimeException unparsable) {
            return null;
        }
    }

    static List<Update> parse(String current, String newest, Map<String, List<String>> filesBySum) {
        Map<String, Instant> dates = ModUpdates.published(current);
        JsonValue root = Json.parse(newest);
        ArrayList<Update> out = new ArrayList<Update>();
        for (String hash : root.keys()) {
            JsonValue primary;
            JsonValue version;
            Instant released;
            String sum = hash.toLowerCase(Locale.ROOT);
            List<String> files = filesBySum.get(sum);
            Instant date = dates.get(sum);
            if (files == null || date == null || (released = ModUpdates.date((version = root.get(hash)).get("date_published").asString(""))) == null || !date.isBefore(released) || (primary = ModUpdates.primary(version.get("files"))) == null) continue;
            String sha512 = primary.get("hashes").get("sha512").asString("").toLowerCase(Locale.ROOT);
            String sha1 = primary.get("hashes").get("sha1").asString("").toLowerCase(Locale.ROOT);
            String url = primary.get("url").asString("");
            String name = primary.get("filename").asString("");
            if (sha512.equals(sum) || !sha512.matches("[0-9a-f]{128}") || !sha1.matches("[0-9a-f]{40}") || !ModUpdates.onModrinthCdn(url) || !name.toLowerCase(Locale.ROOT).endsWith(".jar")) continue;
            for (String file : files) {
                out.add(new Update(file, url, name, sha1, (long)primary.get("size").asDouble(0.0), PackCatalog.text(version.get("version_number").asString(""), 40)));
            }
        }
        Collections.sort(out, new Comparator<Update>(){

            @Override
            public int compare(Update a, Update b) {
                return a.file.compareToIgnoreCase(b.file);
            }
        });
        return out;
    }

    private static JsonValue primary(JsonValue files) {
        for (JsonValue each : files.items()) {
            if (!each.get("primary").asBoolean(false) && files.size() != 1) continue;
            return each;
        }
        return null;
    }

    private static boolean onModrinthCdn(String url) {
        try {
            URL parsed = new URL(url);
            return CatalogFiles.allowed(parsed) && parsed.getHost().toLowerCase(Locale.ROOT).equals(MODRINTH_CDN);
        }
        catch (Exception malformed) {
            return false;
        }
    }

    public static ModInstaller.Job apply(ModInstaller installer, final Update update, File modsFolder, final File gameDir, final ModChanges changes) {
        return installer.download("update:" + update.file, update.url, update.fileName, update.sha1, update.size, modsFolder, true, new ModInstaller.Ready(){

            @Override
            public void ready(ModInstaller.Job job) {
                changes.remove(update.file);
                changes.setEnabled(job.fileName, true);
                if (!changes.save(gameDir)) {
                    throw new IllegalStateException("queue not saved");
                }
            }
        });
    }

    private String post(String endpoint, String body) throws Exception {
        HttpURLConnection connection = (HttpURLConnection)new URL(endpoint).openConnection();
        try {
            String string;
            block20: {
                FallbackTls.apply(connection);
                connection.setConnectTimeout(6000);
                connection.setReadTimeout(15000);
                connection.setInstanceFollowRedirects(false);
                connection.setRequestMethod("POST");
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                if (this.userAgent != null) {
                    connection.setRequestProperty("User-Agent", this.userAgent);
                }
                byte[] bytes = body.getBytes("UTF-8");
                connection.setFixedLengthStreamingMode(bytes.length);
                try (OutputStream out = connection.getOutputStream();){
                    out.write(bytes);
                }
                if (connection.getResponseCode() != 200 || connection.getContentLengthLong() > 0x400000L) {
                    throw new IllegalStateException("answer " + connection.getResponseCode());
                }
                InputStream in = connection.getInputStream();
                try {
                    int n;
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buffer = new byte[8192];
                    while ((n = in.read(buffer)) != -1) {
                        if (out.size() + n > 0x400000) {
                            throw new IllegalStateException("too big");
                        }
                        out.write(buffer, 0, n);
                    }
                    string = new String(out.toByteArray(), "UTF-8");
                    if (in == null) break block20;
                }
                catch (Throwable throwable) {
                    if (in != null) {
                        try {
                            in.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                in.close();
            }
            return string;
        }
        finally {
            connection.disconnect();
        }
    }

    public static interface Done {
        public void done(List<Update> var1);
    }

    public static final class Update {
        public final String file;
        public final String url;
        public final String fileName;
        public final String sha1;
        public final long size;
        public final String version;

        Update(String file, String url, String fileName, String sha1, long size, String version) {
            this.file = file;
            this.url = url;
            this.fileName = fileName;
            this.sha1 = sha1;
            this.size = size;
            this.version = version;
        }
    }
}

