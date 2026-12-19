/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

import java.io.File;
import java.io.UnsupportedEncodingException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.mods.ModConflicts;
import net.millida.core.mods.ModLibrary;
import net.millida.core.packs.CatalogFiles;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class ModInstaller {
    static final long MAX_BYTES = 0x10000000L;
    static final int MAX_DEPENDENCIES = 12;
    static final String MODRINTH = "https://api.modrinth.com/v2/";
    private static final Pattern PROJECT = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final Pattern SLUG = Pattern.compile("^[A-Za-z0-9][A-Za-z0-9_-]{0,127}$");
    private static final Pattern MODRINTH_PAGE = Pattern.compile("^https://(?:www\\.)?modrinth\\.com/(?:mod|plugin|project)/([A-Za-z0-9_-]{1,64})/?$");
    private final String userAgent;
    private final Map<String, Job> jobs = new HashMap<String, Job>();
    private final ExecutorService worker = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-mod-install");
            thread.setDaemon(true);
            return thread;
        }
    });

    public ModInstaller(String userAgent) {
        this.userAgent = userAgent;
    }

    public synchronized Job job(String key) {
        return this.jobs.get(key);
    }

    public synchronized Job install(final String slug, final String gameVersion, final String loader, final File folder, final ModLibrary library) {
        Job known = this.reuse(slug, folder);
        if (known != null) {
            return known;
        }
        final Job job = new Job(slug);
        this.jobs.put(slug, job);
        this.worker.execute(new Runnable(){

            @Override
            public void run() {
                try {
                    if (slug == null || !SLUG.matcher(slug).matches() || gameVersion == null || loader == null) {
                        job.state = State.NOT_AVAILABLE;
                        return;
                    }
                    JsonValue item = Json.parse(ModInstaller.this.json("https://api.fabiapps.us.ci/v2/catalog/items/" + slug));
                    String project = ModInstaller.modrinthProject(item.get("sourceUrl").asString(""));
                    Source fromModrinth = project == null ? null : ModInstaller.this.modrinthSource(project, gameVersion, loader);
                    Source source = ModInstaller.choose(item, gameVersion, loader);
                    if (source == null) {
                        source = fromModrinth;
                    }
                    if (source == null) {
                        source = ModInstaller.this.curseforge(item, gameVersion, loader);
                    }
                    if (source == null) {
                        job.state = State.NOT_AVAILABLE;
                        return;
                    }
                    job.state = State.DOWNLOADING;
                    job.fileName = ModInstaller.this.fetch(source, slug, folder, false, job);
                    ArrayList<String> required = new ArrayList<String>(source == fromModrinth ? source.required : ModInstaller.this.modrinthRequired(source.sha1));
                    List unresolved = Collections.emptyList();
                    if (required == null) {
                        required = new ArrayList<String>();
                        unresolved = new ArrayList();
                        ModLibrary.Mod placed = ModLibrary.read(new File(folder, job.fileName), loader);
                        for (String id : ModInstaller.undeclared(placed, library)) {
                            String dependency = ModInstaller.modrinthProjectFor(id);
                            if (dependency == null) {
                                unresolved.add(id);
                                continue;
                            }
                            if (required.contains(dependency)) continue;
                            required.add(dependency);
                        }
                    }
                    ModInstaller.this.dependencies(required, project, gameVersion, loader, folder, library, job);
                    job.missing.addAllAbsent(unresolved);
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

    public synchronized Job download(final String key, final String url, final String name, final String sha1, final long size, final File folder, final boolean disabled, final Ready ready) {
        Job known = this.reuse(key, folder);
        if (known != null) {
            return known;
        }
        final Job job = new Job(key);
        this.jobs.put(key, job);
        this.worker.execute(new Runnable(){

            @Override
            public void run() {
                try {
                    if (!name.toLowerCase(Locale.ROOT).endsWith(".jar")) {
                        job.state = State.NOT_AVAILABLE;
                        return;
                    }
                    job.state = State.DOWNLOADING;
                    job.fileName = ModInstaller.this.fetch(new Source(url, name, sha1, size, Collections.emptyList()), key, folder, disabled, job);
                    job.progress = 1.0f;
                    if (ready != null) {
                        ready.ready(job);
                    }
                    job.state = State.READY;
                }
                catch (Throwable failed) {
                    job.state = State.FAILED;
                }
            }
        });
        return job;
    }

    private Job reuse(String key, File folder) {
        Job known = this.jobs.get(key);
        if (known != null && (known.state == State.WAITING || known.state == State.DOWNLOADING || known.state == State.READY && known.fileName != null && new File(folder, known.fileName).exists())) {
            return known;
        }
        return null;
    }

    static Source choose(JsonValue item, String gameVersion, String loader) {
        if (gameVersion == null || loader == null) {
            return null;
        }
        for (JsonValue file : item.get("files").items()) {
            if (!file.get("mirrored").asBoolean(false) || file.get("privateFile").asBoolean(false) || !CatalogFiles.has(file.get("gameVersions"), gameVersion) || !ModInstaller.fits(file.get("loaders"), loader)) continue;
            String id = file.get("id").asString("");
            String name = file.get("fileName").asString("");
            if (!id.matches("[A-Za-z0-9_-]{10,40}") || !ModInstaller.jar(name)) continue;
            return new Source("https://api.fabiapps.us.ci/v2/catalog/files/" + id + "/download", name, file.get("sha1").asString(null), (long)file.get("size").asDouble(0.0), Collections.emptyList());
        }
        return null;
    }

    static boolean fits(JsonValue loaders, String loader) {
        for (JsonValue each : loaders.items()) {
            String one = each.asString("").toLowerCase(Locale.ROOT);
            if (!one.equals(loader) && (!"quilt".equals(loader) || !one.equals("fabric"))) continue;
            return true;
        }
        return false;
    }

    static List<String> accepted(String loader) {
        ArrayList<String> out = new ArrayList<String>();
        out.add(loader);
        if ("quilt".equals(loader)) {
            out.add("fabric");
        }
        return out;
    }

    static String modrinthProject(String sourceUrl) {
        Matcher m = MODRINTH_PAGE.matcher(sourceUrl == null ? "" : sourceUrl);
        return m.matches() ? m.group(1) : null;
    }

    static String versionsUrl(String project, String gameVersion, String loader) {
        StringBuilder loaders = new StringBuilder("[");
        for (String one : ModInstaller.accepted(loader)) {
            if (loaders.length() > 1) {
                loaders.append(',');
            }
            loaders.append('\"').append(one).append('\"');
        }
        return "https://api.modrinth.com/v2/project/" + project + "/version?loaders=" + ModInstaller.encode(loaders.append(']').toString()) + "&game_versions=" + ModInstaller.encode("[\"" + gameVersion + "\"]");
    }

    static Source modrinthFile(JsonValue versions, String gameVersion, String loader) {
        block0: for (JsonValue version : versions.items()) {
            if (!CatalogFiles.has(version.get("game_versions"), gameVersion) || !ModInstaller.fits(version.get("loaders"), loader)) continue;
            JsonValue files = version.get("files");
            for (JsonValue file : files.items()) {
                if (!file.get("primary").asBoolean(false) && files.size() != 1) continue;
                String name = file.get("filename").asString("");
                String url = file.get("url").asString("");
                if (!ModInstaller.jar(name) || !ModInstaller.allowedUrl(url)) continue block0;
                return new Source(url, name, file.get("hashes").get("sha1").asString(null), (long)file.get("size").asDouble(0.0), ModInstaller.required(version.get("dependencies")));
            }
        }
        return null;
    }

    static List<String> required(JsonValue dependencies) {
        ArrayList<String> out = new ArrayList<String>();
        for (JsonValue dependency : dependencies.items()) {
            String project = dependency.get("project_id").asString("");
            if (!"required".equals(dependency.get("dependency_type").asString("")) || !PROJECT.matcher(project).matches() || out.contains(project)) continue;
            out.add(project);
        }
        return out;
    }

    static int curseforgeLoader(String loader) {
        if ("forge".equals(loader)) {
            return 1;
        }
        if ("fabric".equals(loader)) {
            return 4;
        }
        if ("quilt".equals(loader)) {
            return 5;
        }
        return "neoforge".equals(loader) ? 6 : 0;
    }

    static Source curseforgeFile(JsonValue answer, String gameVersion, String loader) throws Exception {
        for (JsonValue file : answer.get("data").items()) {
            JsonValue versions;
            long id = (long)file.get("id").asDouble(0.0);
            String name = file.get("fileName").asString("");
            String sha1 = CatalogFiles.curseforgeSha1(file.get("hashes"));
            if (id <= 0L || !ModInstaller.jar(name) || sha1 == null || !file.get("isAvailable").asBoolean(true) || !CatalogFiles.has(versions = file.get("gameVersions"), gameVersion) || !ModInstaller.fits(versions, loader)) continue;
            return new Source(CatalogFiles.curseforgeUrl(id, name, file.get("downloadUrl").asString("")), name, sha1, (long)file.get("fileLength").asDouble(0.0), Collections.emptyList());
        }
        return null;
    }

    static String fileName(String raw, String fallback) {
        String name = raw == null ? "" : raw.replaceAll("\u00a7.?", "").replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "").trim();
        if (!ModInstaller.jar(name = name.replaceFirst("^\\.+", "")) || name.length() <= 4) {
            String base = fallback == null ? "" : fallback.replaceAll("[^A-Za-z0-9_.-]", "");
            name = (base.isEmpty() ? "mod" : base) + ".jar";
        }
        if (name.length() > 120) {
            name = name.substring(0, 116) + ".jar";
        }
        return name;
    }

    private static boolean jar(String name) {
        return name != null && name.toLowerCase(Locale.ROOT).endsWith(".jar");
    }

    private static boolean allowedUrl(String url) {
        try {
            return CatalogFiles.allowed(new URL(url));
        }
        catch (Exception malformed) {
            return false;
        }
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        }
        catch (UnsupportedEncodingException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private Source modrinthSource(String project, String gameVersion, String loader) {
        try {
            return ModInstaller.modrinthFile(Json.parse(this.json(ModInstaller.versionsUrl(project, gameVersion, loader))), gameVersion, loader);
        }
        catch (Exception notThere) {
            return null;
        }
    }

    private Source curseforge(JsonValue item, String gameVersion, String loader) {
        long project = (long)item.get("curseforgeId").asDouble(0.0);
        if (project <= 0L) {
            return null;
        }
        for (String one : ModInstaller.accepted(loader)) {
            try {
                String url = "https://api.fabiapps.us.ci/v2/launcher/cf/v1/mods/" + project + "/files?pageSize=20&gameVersion=" + ModInstaller.encode(gameVersion) + "&modLoaderType=" + ModInstaller.curseforgeLoader(one);
                Source found = ModInstaller.curseforgeFile(Json.parse(this.json(url)), gameVersion, loader);
                if (found == null) continue;
                return found;
            }
            catch (Exception exception) {
            }
        }
        return null;
    }

    private void dependencies(List<String> required, String self, String gameVersion, String loader, File folder, ModLibrary library, Job job) {
        ArrayDeque<String> queue = new ArrayDeque<String>(required);
        HashSet<String> seen = new HashSet<String>();
        if (self != null) {
            seen.add(self);
        }
        int installed = 0;
        while (!queue.isEmpty() && installed < 12) {
            String project = (String)queue.poll();
            if (!seen.add(project)) continue;
            String slug = project;
            try {
                JsonValue info = Json.parse(this.json("https://api.modrinth.com/v2/project/" + project));
                slug = info.get("slug").asString(project);
                if (seen.contains(slug) && !slug.equals(project) || ModInstaller.present(library, slug)) continue;
                seen.add(slug);
                Source source = this.modrinthSource(project, gameVersion, loader);
                if (source == null) {
                    job.missing.addIfAbsent(slug);
                    continue;
                }
                job.dependencies.add(this.fetch(source, slug, folder, false, null));
                ++installed;
                queue.addAll(source.required);
            }
            catch (Throwable failed) {
                job.missing.addIfAbsent(slug);
            }
        }
    }

    static boolean present(ModLibrary library, String slug) {
        return library != null && (library.has(slug) || library.has(slug.replace('-', '_')) || library.has(slug.replace('_', '-')));
    }

    private List<String> modrinthRequired(String sha1) {
        if (sha1 == null || !sha1.matches("[0-9a-fA-F]{40}")) {
            return null;
        }
        try {
            return ModInstaller.versionFileRequired(Json.parse(this.json("https://api.modrinth.com/v2/version_file/" + sha1.toLowerCase(Locale.ROOT) + "?algorithm=sha1")));
        }
        catch (Exception unknown) {
            return null;
        }
    }

    static List<String> versionFileRequired(JsonValue version) {
        if (!version.isObject() || version.get("id").asString("").isEmpty() || !version.get("files").isArray()) {
            return null;
        }
        return ModInstaller.required(version.get("dependencies"));
    }

    static List<String> undeclared(ModLibrary.Mod mod, ModLibrary library) {
        ArrayList<String> out = new ArrayList<String>();
        for (String id : mod.depends.keySet()) {
            if (mod.declares(id) || ModInstaller.present(library, id) || ModConflicts.bundled(id, Collections.singletonList(mod))) continue;
            out.add(id);
        }
        return out;
    }

    static String modrinthProjectFor(String id) {
        return "fabric-api".equals(id) || "fabric".equals(id) ? "fabric-api" : null;
    }

    private String json(String url) throws Exception {
        return CatalogFiles.json(url, this.userAgent);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private String fetch(Source source, String fallback, File folder, boolean disabled, final Job job) throws Exception {
        CatalogFiles.Fetched fetched = CatalogFiles.fetch(source.url, source.sha1, source.size, 0x10000000L, this.userAgent, new CatalogFiles.Progress(){

            @Override
            public void at(float share) {
                if (job != null) {
                    job.progress = share;
                }
            }
        });
        try {
            folder.mkdirs();
            String jar = ModInstaller.fileName(source.name, fallback);
            String suffix = disabled ? ".disabled" : "";
            File target = new File(folder, jar + suffix);
            int i = 2;
            while (target.exists()) {
                if (target.length() == fetched.length && fetched.sha1.equals(CatalogFiles.sha1Of(target))) {
                    String string = target.getName();
                    return string;
                }
                target = new File(folder, jar.substring(0, jar.length() - 4) + " (" + i + ").jar" + suffix);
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

    public static final class Job {
        public final String key;
        public volatile State state = State.WAITING;
        public volatile float progress;
        public volatile String fileName;
        private final List<String> dependencies = new CopyOnWriteArrayList<String>();
        private final CopyOnWriteArrayList<String> missing = new CopyOnWriteArrayList();

        Job(String key) {
            this.key = key;
        }

        public List<String> dependencies() {
            return Collections.unmodifiableList(this.dependencies);
        }

        public List<String> missing() {
            return Collections.unmodifiableList(this.missing);
        }
    }

    static final class Source {
        final String url;
        final String name;
        final String sha1;
        final long size;
        final List<String> required;

        Source(String url, String name, String sha1, long size, List<String> required) {
            this.url = url;
            this.name = name;
            this.sha1 = sha1;
            this.size = size;
            this.required = required;
        }
    }

    public static interface Ready {
        public void ready(Job var1);
    }

    public static enum State {
        WAITING,
        DOWNLOADING,
        READY,
        FAILED,
        NOT_AVAILABLE;

    }
}

