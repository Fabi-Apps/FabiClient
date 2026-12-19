/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.packs;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.packs.CatalogFiles;
import net.millida.core.packs.PackConverter;

public final class PackInstaller {
    static final long MAX_BYTES = 0x20000000L;
    private final String userAgent;
    private final Map<String, Job> jobs = new HashMap<String, Job>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-pack-install");
            thread.setDaemon(true);
            return thread;
        }
    });

    public PackInstaller(String userAgent) {
        this.userAgent = userAgent;
    }

    public synchronized Job job(String slug) {
        return this.jobs.get(slug);
    }

    public synchronized Job install(final String slug, final String gameVersion, final File folder, final int format) {
        Job known = this.jobs.get(slug);
        if (known != null && (known.state == State.WAITING || known.state == State.DOWNLOADING || known.state == State.READY && known.fileName != null && new File(folder, known.fileName).exists())) {
            return known;
        }
        final Job job = new Job(slug);
        this.jobs.put(slug, job);
        this.worker.execute(new Runnable(){

            @Override
            public void run() {
                try {
                    JsonValue item = Json.parse(PackInstaller.this.json("https://api.fabiapps.us.ci/v2/catalog/items/" + slug));
                    Source source = PackInstaller.this.source(item, gameVersion);
                    if (source == null) {
                        source = PackInstaller.this.source(item, null);
                    }
                    if (source == null) {
                        job.state = State.LAUNCHER;
                        return;
                    }
                    job.state = State.DOWNLOADING;
                    job.fileName = PackInstaller.this.fetch(source, folder, job);
                    File placed = new File(folder, job.fileName);
                    if (format >= 4 && PackConverter.old(placed)) {
                        File converted = new File(folder, job.fileName + ".convert");
                        try {
                            PackConverter.convert(placed, converted, format);
                        }
                        catch (Exception | OutOfMemoryError unconvertible) {
                            converted.delete();
                            throw unconvertible;
                        }
                        PackInstaller.swap(placed, converted);
                    }
                    job.progress = 1.0f;
                    job.state = State.READY;
                }
                catch (Throwable failed) {
                    job.state = State.FAILED;
                }
            }
        });
        return job;
    }

    public synchronized Job installLocal(final String slug, final File zip, final String name, final File folder, final int format) {
        Job known = this.jobs.get(slug);
        if (known != null && (known.state == State.WAITING || known.state == State.DOWNLOADING)) {
            return known;
        }
        final Job job = new Job(slug);
        this.jobs.put(slug, job);
        this.worker.execute(new Runnable(){

            @Override
            public void run() {
                try {
                    job.state = State.DOWNLOADING;
                    folder.mkdirs();
                    String clean = PackInstaller.fileName(name, slug);
                    File target = new File(folder, clean);
                    int i = 2;
                    while (target.exists()) {
                        target = new File(folder, clean.substring(0, clean.length() - 4) + " (" + i + ").zip");
                        ++i;
                    }
                    job.progress = 0.3f;
                    File part = new File(folder, target.getName() + ".part");
                    try {
                        if (format >= 4 && PackConverter.old(zip)) {
                            PackConverter.convert(zip, part, format);
                        } else {
                            Files.copy(zip.toPath(), part.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        }
                    }
                    catch (Exception | OutOfMemoryError unplaced) {
                        part.delete();
                        throw unplaced;
                    }
                    if (!part.renameTo(target)) {
                        part.delete();
                        throw new IOException("cannot place the pack");
                    }
                    job.fileName = target.getName();
                    job.progress = 1.0f;
                    job.state = State.READY;
                }
                catch (Throwable failed) {
                    job.state = State.FAILED;
                }
            }
        });
        return job;
    }

    static void swap(File placed, File converted) {
        File aside = new File(placed.getPath() + ".old");
        aside.delete();
        if (!placed.renameTo(aside)) {
            converted.delete();
            return;
        }
        if (!converted.renameTo(placed)) {
            aside.renameTo(placed);
            converted.delete();
            return;
        }
        aside.delete();
    }

    static Source choose(JsonValue item, String gameVersion) {
        JsonValue files = item.get("files");
        if (!files.isArray()) {
            return null;
        }
        for (JsonValue file : files.items()) {
            String id;
            if (!file.get("mirrored").asBoolean(false) || file.get("privateFile").asBoolean(false) || gameVersion != null && !CatalogFiles.has(file.get("gameVersions"), gameVersion) || !(id = file.get("id").asString("")).matches("[A-Za-z0-9_-]{10,40}")) continue;
            return new Source("https://api.fabiapps.us.ci/v2/catalog/files/" + id + "/download", file.get("fileName").asString(""), file.get("sha1").asString(null), (long)file.get("size").asDouble(0.0));
        }
        return null;
    }

    private Source source(JsonValue item, String gameVersion) {
        Source fromModrinth;
        Source mirrored = PackInstaller.choose(item, gameVersion);
        if (mirrored != null) {
            return mirrored;
        }
        try {
            fromModrinth = this.modrinth(item, gameVersion);
        }
        catch (Exception notThere) {
            fromModrinth = null;
        }
        if (fromModrinth != null) {
            return fromModrinth;
        }
        try {
            return this.curseforge(item, gameVersion);
        }
        catch (Exception notThere) {
            return null;
        }
    }

    private Source curseforge(JsonValue item, String gameVersion) throws Exception {
        long project = (long)item.get("curseforgeId").asDouble(0.0);
        if (project <= 0L) {
            return null;
        }
        String url = "https://api.fabiapps.us.ci/v2/launcher/cf/v1/mods/" + project + "/files?pageSize=10";
        if (gameVersion != null) {
            url = url + "&gameVersion=" + URLEncoder.encode(gameVersion, "UTF-8");
        }
        return PackInstaller.curseforgeFile(Json.parse(this.json(url)), gameVersion);
    }

    static Source curseforgeFile(JsonValue answer, String gameVersion) throws Exception {
        JsonValue files = answer.get("data");
        if (!files.isArray()) {
            return null;
        }
        for (JsonValue file : files.items()) {
            long id = (long)file.get("id").asDouble(0.0);
            String name = file.get("fileName").asString("");
            String sha1 = CatalogFiles.curseforgeSha1(file.get("hashes"));
            if (id <= 0L || name.isEmpty() || sha1 == null || !file.get("isAvailable").asBoolean(true) || gameVersion != null && !CatalogFiles.has(file.get("gameVersions"), gameVersion)) continue;
            String url = CatalogFiles.curseforgeUrl(id, name, file.get("downloadUrl").asString(""));
            return new Source(url, name, sha1, (long)file.get("fileLength").asDouble(0.0));
        }
        return null;
    }

    private Source modrinth(JsonValue item, String gameVersion) throws Exception {
        JsonValue versions;
        String source = item.get("sourceUrl").asString("");
        Matcher m = Pattern.compile("^https://(?:www\\.)?modrinth\\.com/resourcepack/([A-Za-z0-9_-]{1,64})/?$").matcher(source);
        if (!m.matches()) {
            return null;
        }
        String url = "https://api.modrinth.com/v2/project/" + m.group(1) + "/version";
        if (gameVersion != null) {
            url = url + "?game_versions=" + URLEncoder.encode("[\"" + gameVersion + "\"]", "UTF-8");
        }
        if (!(versions = Json.parse(this.json(url))).isArray() || versions.items().isEmpty()) {
            return null;
        }
        JsonValue files = versions.items().get(0).get("files");
        if (!files.isArray()) {
            return null;
        }
        for (JsonValue file : files.items()) {
            if (!file.get("primary").asBoolean(false) && files.size() != 1) continue;
            return new Source(file.get("url").asString(""), file.get("filename").asString(""), file.get("hashes").get("sha1").asString(null), (long)file.get("size").asDouble(0.0));
        }
        return null;
    }

    private String json(String url) throws Exception {
        return CatalogFiles.json(url, this.userAgent);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private String fetch(Source source, File folder, final Job job) throws Exception {
        CatalogFiles.Fetched fetched = CatalogFiles.fetch(source.url, source.sha1, source.size, 0x20000000L, this.userAgent, new CatalogFiles.Progress(){

            @Override
            public void at(float share) {
                job.progress = share;
            }
        });
        try {
            folder.mkdirs();
            String name = PackInstaller.fileName(source.name, job.slug);
            File target = new File(folder, name);
            int i = 2;
            while (target.exists()) {
                if (target.length() == fetched.length && fetched.sha1.equals(CatalogFiles.sha1Of(target))) {
                    String string = target.getName();
                    return string;
                }
                target = new File(folder, name.substring(0, name.length() - 4) + " (" + i + ").zip");
                ++i;
            }
            Files.move(fetched.part.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            String string = target.getName();
            return string;
        }
        finally {
            fetched.part.delete();
        }
    }

    static boolean allowed(URL url) {
        return CatalogFiles.allowed(url);
    }

    static String fileName(String raw, String slug) {
        String name;
        String string = name = raw == null ? "" : raw.replaceAll("\u00a7.?", "").replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "").trim();
        if (name.startsWith(".")) {
            name = name.replaceFirst("^\\.+", "");
        }
        if (!name.toLowerCase(Locale.ROOT).endsWith(".zip")) {
            String string2 = name = name.isEmpty() ? slug + ".zip" : name + ".zip";
        }
        if (name.length() > 120) {
            name = name.substring(0, 116) + ".zip";
        }
        return name.equalsIgnoreCase(".zip") ? slug + ".zip" : name;
    }

    static final class Source {
        final String url;
        final String name;
        final String sha1;
        final long size;

        Source(String url, String name, String sha1, long size) {
            this.url = url;
            this.name = name;
            this.sha1 = sha1;
            this.size = size;
        }
    }

    public static final class Job {
        public final String slug;
        public volatile State state = State.WAITING;
        public volatile float progress;
        public volatile String fileName;
        public volatile boolean applied;

        Job(String slug) {
            this.slug = slug;
        }
    }

    public static enum State {
        WAITING,
        DOWNLOADING,
        READY,
        FAILED,
        LAUNCHER;

    }
}

