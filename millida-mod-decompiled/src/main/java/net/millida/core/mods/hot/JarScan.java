/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods.hot;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.mods.hot.ClassRefs;

public final class JarScan {
    static final int MAX_ENTRY = 0x1000000;
    static final int MAX_NESTED = 0x4000000;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    public boolean readable;
    public int schemaVersion;
    public String id;
    public String version;
    public String environment = "*";
    public final List<String> provides = new ArrayList<String>();
    public final Map<String, List<String>> depends = new LinkedHashMap<String, List<String>>();
    public final Map<String, List<String>> breaks = new LinkedHashMap<String, List<String>>();
    public final Map<String, Set<String>> entrypoints = new LinkedHashMap<String, Set<String>>();
    public final Set<String> languageAdapters = new LinkedHashSet<String>();
    public boolean classTweaker;
    public final List<String> mixinConfigs = new ArrayList<String>();
    public boolean mixinPlugin;
    public boolean mixinUnreadable;
    public final Set<String> mixinTargets = new LinkedHashSet<String>();
    public final List<Nested> nested = new ArrayList<Nested>();
    public boolean dataBeyondTags;
    public final Set<String> classes = new LinkedHashSet<String>();
    public final Set<String> methods = new LinkedHashSet<String>();
    public final Set<String> fields = new LinkedHashSet<String>();
    public boolean classUnreadable;

    private JarScan() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static JarScan read(File jar) {
        JarScan scan = new JarScan();
        ZipFile zip = null;
        try {
            zip = new ZipFile(jar);
            scan.readJar(zip);
        }
        catch (IOException unreadable) {
            scan.readable = false;
        }
        catch (RuntimeException unreadable) {
            scan.readable = false;
        }
        finally {
            if (zip != null) {
                try {
                    zip.close();
                }
                catch (IOException unreadable) {}
            }
        }
        return scan;
    }

    private void readJar(ZipFile zip) throws IOException {
        JsonValue meta = JarScan.json(JarScan.entry(zip, "fabric.mod.json"));
        if (!meta.isObject()) {
            return;
        }
        this.readMetadata(meta);
        if (this.id == null) {
            return;
        }
        this.readable = true;
        for (String config : this.mixinConfigs) {
            this.readMixinConfig(zip, config);
        }
        Enumeration<? extends ZipEntry> entries = zip.entries();
        while (entries.hasMoreElements()) {
            ZipEntry entry = entries.nextElement();
            String name = entry.getName();
            if (entry.isDirectory()) continue;
            if (name.startsWith("data/") && !JarScan.isTag(name)) {
                this.dataBeyondTags = true;
            }
            if (!name.endsWith(".class") || name.startsWith("META-INF/versions/")) continue;
            this.addRefs(JarScan.read(zip, entry));
        }
        for (String path : JarScan.nestedPaths(meta)) {
            this.readNested(zip, path);
        }
    }

    private void readMetadata(JsonValue meta) {
        this.schemaVersion = meta.get("schemaVersion").asInt(0);
        this.id = JarScan.text(meta.get("id"));
        this.version = JarScan.text(meta.get("version"));
        String env = JarScan.text(meta.get("environment"));
        if (env != null) {
            this.environment = env;
        }
        for (JsonValue value : meta.get("provides").items()) {
            String provided = JarScan.text(value);
            if (provided == null) continue;
            this.provides.add(provided);
        }
        JarScan.ranges(meta.get("depends"), this.depends);
        JarScan.ranges(meta.get("requires"), this.depends);
        JarScan.ranges(meta.get("breaks"), this.breaks);
        JsonValue points = meta.get("entrypoints");
        for (String key : points.keys()) {
            LinkedHashSet<String> adapters = new LinkedHashSet<String>();
            JsonValue listed = points.get(key);
            List<JsonValue> items = listed.isArray() ? listed.items() : Collections.singletonList(listed);
            for (JsonValue point : items) {
                String adapter = point.isObject() ? JarScan.text(point.get("adapter")) : null;
                adapters.add(adapter == null ? "default" : adapter);
            }
            this.entrypoints.put(key, adapters);
        }
        this.languageAdapters.addAll(meta.get("languageAdapters").keys());
        this.classTweaker = meta.has("accessWidener") || meta.has("classTweaker");
        for (JsonValue config : meta.get("mixins").items()) {
            String side;
            String name = config.isObject() ? JarScan.text(config.get("config")) : JarScan.text(config);
            String string = side = config.isObject() ? JarScan.text(config.get("environment")) : null;
            if (name == null || side != null && !"*".equals(side) && !"client".equals(side)) continue;
            this.mixinConfigs.add(name);
        }
    }

    private void readMixinConfig(ZipFile zip, String config) throws IOException {
        String pkg;
        JsonValue json = JarScan.json(JarScan.entry(zip, config));
        if (!json.isObject()) {
            this.mixinUnreadable = true;
            return;
        }
        if (JarScan.text(json.get("plugin")) != null) {
            this.mixinPlugin = true;
        }
        String prefix = (pkg = JarScan.text(json.get("package"))) == null || pkg.isEmpty() ? "" : pkg.replace('.', '/') + "/";
        for (String list : new String[]{"mixins", "client"}) {
            for (JsonValue mixin : json.get(list).items()) {
                String name = JarScan.text(mixin);
                if (name == null) {
                    this.mixinUnreadable = true;
                    continue;
                }
                byte[] data = JarScan.entry(zip, prefix + name.replace('.', '/') + ".class");
                ClassRefs refs = JarScan.parse(data);
                if (refs == null || !refs.mixin) {
                    this.mixinUnreadable = true;
                    continue;
                }
                this.mixinTargets.addAll(refs.mixinTargets);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void readNested(ZipFile zip, String path) throws IOException {
        ZipEntry entry = zip.getEntry(path);
        if (entry == null) {
            this.nested.add(new Nested(path, null, null, true));
            return;
        }
        byte[] data = JarScan.read(zip, entry, 0x4000000);
        JsonValue meta = JsonValue.NULL;
        try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(data));){
            ZipEntry inner;
            while ((inner = in.getNextEntry()) != null) {
                String name = inner.getName();
                if (inner.isDirectory()) continue;
                if ("fabric.mod.json".equals(name)) {
                    meta = JarScan.json(JarScan.drain(in, 0x1000000));
                    continue;
                }
                if (name.endsWith(".class") && !name.startsWith("META-INF/versions/")) {
                    this.addRefs(JarScan.drain(in, 0x1000000));
                    continue;
                }
                if (!name.startsWith("data/") || JarScan.isTag(name)) continue;
                this.dataBeyondTags = true;
            }
        }
        if (!meta.isObject()) {
            this.nested.add(new Nested(path, null, null, false));
            return;
        }
        boolean active = meta.get("entrypoints").size() > 0 || meta.get("mixins").size() > 0 || meta.get("jars").size() > 0 || meta.has("accessWidener") || meta.has("classTweaker") || meta.get("languageAdapters").size() > 0;
        this.nested.add(new Nested(path, JarScan.text(meta.get("id")), JarScan.text(meta.get("version")), active));
    }

    private void addRefs(byte[] data) {
        ClassRefs refs = JarScan.parse(data);
        if (refs == null) {
            this.classUnreadable = true;
            return;
        }
        this.classes.addAll(refs.classes);
        this.methods.addAll(refs.methods);
        this.fields.addAll(refs.fields);
    }

    private static ClassRefs parse(byte[] data) {
        if (data == null) {
            return null;
        }
        try {
            return ClassRefs.read(data);
        }
        catch (IOException malformed) {
            return null;
        }
    }

    private static List<String> nestedPaths(JsonValue meta) {
        ArrayList<String> out = new ArrayList<String>();
        for (JsonValue jar : meta.get("jars").items()) {
            String file = jar.isObject() ? JarScan.text(jar.get("file")) : null;
            if (file == null) continue;
            out.add(file);
        }
        return out;
    }

    private static void ranges(JsonValue section, Map<String, List<String>> into) {
        for (String key : section.keys()) {
            JsonValue value = section.get(key);
            ArrayList<String> list = new ArrayList<String>();
            if (value.isArray()) {
                for (JsonValue item : value.items()) {
                    String range = JarScan.text(item);
                    if (range == null) continue;
                    list.add(range);
                }
            } else {
                String range = JarScan.text(value);
                list.add(range == null ? "*" : range);
            }
            List<String> known = into.get(key);
            if (known == null) {
                into.put(key, list);
                continue;
            }
            known.addAll(list);
        }
    }

    private static boolean isTag(String name) {
        int slash = name.indexOf(47, "data/".length());
        return slash > 0 && name.startsWith("tags/", slash + 1);
    }

    private static String text(JsonValue value) {
        String raw = value == null || !value.isString() ? null : value.asString(null);
        return raw == null || raw.trim().isEmpty() ? null : raw.trim();
    }

    private static JsonValue json(byte[] data) {
        return data == null ? JsonValue.NULL : Json.parse(new String(data, UTF8));
    }

    private static byte[] entry(ZipFile zip, String name) throws IOException {
        ZipEntry entry = zip.getEntry(name);
        return entry == null ? null : JarScan.read(zip, entry);
    }

    private static byte[] read(ZipFile zip, ZipEntry entry) throws IOException {
        return JarScan.read(zip, entry, 0x1000000);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static byte[] read(ZipFile zip, ZipEntry entry, int limit) throws IOException {
        try (InputStream in = zip.getInputStream(entry);){
            byte[] byArray = JarScan.drain(in, limit);
            return byArray;
        }
    }

    private static byte[] drain(InputStream in, int limit) throws IOException {
        int read;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int total = 0;
        while ((read = in.read(buffer)) > 0) {
            if ((total += read) > limit) {
                throw new IOException("entry larger than " + limit + " bytes");
            }
            out.write(buffer, 0, read);
        }
        return out.toByteArray();
    }

    public static final class Nested {
        public final String path;
        public final String id;
        public final String version;
        public final boolean active;

        Nested(String path, String id, String version, boolean active) {
            this.path = path;
            this.id = id;
            this.version = version;
            this.active = active;
        }
    }
}

