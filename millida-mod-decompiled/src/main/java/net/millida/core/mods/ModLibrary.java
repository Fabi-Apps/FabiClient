/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.jar.Attributes;
import java.util.jar.Manifest;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipInputStream;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.mods.Toml;
import net.millida.core.packs.CatalogFiles;
import net.millida.core.packs.PackCatalog;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class ModLibrary {
    public static final int MAX_ICON = 262144;
    static final int MAX_META = 0x100000;
    static final int MAX_NESTED_JAR = 0x1000000;
    static final int MAX_NESTED = 256;
    static final int MAX_LINKS = 16;
    static final String DISABLED = ".disabled";
    public static final String FABRIC = "fabric";
    public static final String QUILT = "quilt";
    public static final String FORGE = "forge";
    public static final String NEOFORGE = "neoforge";
    static final Set<String> PLATFORM = new HashSet<String>(Arrays.asList("minecraft", "java", "fabricloader", "fabric-loader", "quilt_loader", "quilted_fabric_loader", "forge", "neoforge", "fml", "javafml", "lowcodefml", "mcp"));
    private final List<Mod> mods;

    private ModLibrary(List<Mod> mods) {
        this.mods = Collections.unmodifiableList(mods);
    }

    public static ModLibrary empty() {
        return new ModLibrary(new ArrayList<Mod>());
    }

    public static ModLibrary of(List<Mod> mods) {
        return new ModLibrary(new ArrayList<Mod>(mods));
    }

    public static ModLibrary scan(File folder, String loader) {
        File[] files;
        ArrayList<Mod> mods = new ArrayList<Mod>();
        File[] fileArray = files = folder == null ? null : folder.listFiles();
        if (files != null) {
            for (File file : files) {
                if (!file.isFile() || !ModLibrary.isModFile(file.getName())) continue;
                mods.add(ModLibrary.read(file, loader));
            }
        }
        Collections.sort(mods, new Comparator<Mod>(){

            @Override
            public int compare(Mod a, Mod b) {
                int byName = a.name.compareToIgnoreCase(b.name);
                return byName != 0 ? byName : a.file.compareTo(b.file);
            }
        });
        return new ModLibrary(mods);
    }

    public static boolean isModFile(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.endsWith(".jar") || lower.endsWith(".jar.disabled");
    }

    public List<Mod> mods() {
        return this.mods;
    }

    public boolean has(String id) {
        for (Mod mod : this.mods) {
            if (!mod.declares(id)) continue;
            return true;
        }
        return false;
    }

    public Mod byFile(String file) {
        for (Mod mod : this.mods) {
            if (!mod.file.equals(file)) continue;
            return mod;
        }
        return null;
    }

    static Mod read(File jar, String loader) {
        boolean enabled = !jar.getName().toLowerCase(Locale.ROOT).endsWith(DISABLED);
        LinkedHashMap<String, Draft> found = new LinkedHashMap<String, Draft>();
        LinkedHashSet<String> loaders = new LinkedHashSet<String>();
        ArrayList<String> bundled = new ArrayList<String>();
        ArrayList<Mod> nested = new ArrayList<Mod>();
        boolean unreadable = false;
        try (ZipFile zip = new ZipFile(jar);){
            String legacy;
            String forge;
            String neoforge;
            String quilt;
            String manifestVersion = ModLibrary.manifestVersion(zip);
            String fabric = ModLibrary.text(zip, "fabric.mod.json");
            if (fabric != null) {
                loaders.add(FABRIC);
                unreadable |= !ModLibrary.put(found, FABRIC, ModLibrary.fabric(Json.parse(fabric)));
            }
            if ((quilt = ModLibrary.text(zip, "quilt.mod.json")) != null) {
                loaders.add(QUILT);
                unreadable |= !ModLibrary.put(found, QUILT, ModLibrary.quilt(Json.parse(quilt)));
            }
            if ((neoforge = ModLibrary.text(zip, "META-INF/neoforge.mods.toml")) != null) {
                loaders.add(NEOFORGE);
                unreadable |= !ModLibrary.put(found, NEOFORGE, ModLibrary.forge(Toml.parse(neoforge), manifestVersion));
            }
            if ((forge = ModLibrary.text(zip, "META-INF/mods.toml")) != null) {
                loaders.add(FORGE);
                unreadable |= !ModLibrary.put(found, FORGE, ModLibrary.forge(Toml.parse(forge), manifestVersion));
            }
            if ((legacy = ModLibrary.text(zip, "mcmod.info")) != null) {
                loaders.add(FORGE);
                unreadable |= !ModLibrary.put(found, "mcmod", ModLibrary.mcmod(Json.parse(legacy), manifestVersion));
            }
            Enumeration<? extends ZipEntry> entries = zip.entries();
            while (entries.hasMoreElements()) {
                Mod inner;
                ZipEntry entry = entries.nextElement();
                String name = entry.getName();
                String lower = name.toLowerCase(Locale.ROOT);
                if (!lower.startsWith("meta-inf/jars/") && !lower.startsWith("meta-inf/jarjar/") || !lower.endsWith(".jar")) continue;
                bundled.add(lower.substring(lower.lastIndexOf(47) + 1));
                if (!lower.startsWith("meta-inf/jars/") || nested.size() >= 256 || fabric == null && quilt == null || (inner = ModLibrary.nested(zip, entry, jar, enabled)) == null) continue;
                nested.add(inner);
            }
        }
        catch (IOException | RuntimeException unreadableZip) {
            return new Mod(jar, enabled, true, new Draft(), Collections.emptySet(), Collections.emptyList());
        }
        Draft main = ModLibrary.pick(found, loader);
        return new Mod(jar, enabled, main == null && unreadable, main == null ? new Draft() : main, loaders, bundled, null, nested);
    }

    private static Mod nested(ZipFile outer, ZipEntry entry, File jar, boolean enabled) {
        try {
            Draft draft;
            byte[] bytes = ModLibrary.bytes(outer, entry, 0x1000000);
            if (bytes == null) {
                return null;
            }
            String fabric = null;
            String quilt = null;
            try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(bytes));){
                ZipEntry inner;
                while ((inner = in.getNextEntry()) != null && (fabric == null || quilt == null)) {
                    if ("fabric.mod.json".equals(inner.getName())) {
                        fabric = ModLibrary.streamText(in, 0x100000);
                        continue;
                    }
                    if (!"quilt.mod.json".equals(inner.getName())) continue;
                    quilt = ModLibrary.streamText(in, 0x100000);
                }
            }
            Draft draft2 = fabric != null ? ModLibrary.fabric(Json.parse(fabric)) : (draft = quilt != null ? ModLibrary.quilt(Json.parse(quilt)) : null);
            if (draft == null || draft.id == null || draft.id.isEmpty()) {
                return null;
            }
            LinkedHashSet<String> loaders = new LinkedHashSet<String>();
            loaders.add(fabric != null ? FABRIC : QUILT);
            return new Mod(jar, enabled, false, draft, loaders, Collections.emptyList(), entry.getName(), Collections.emptyList());
        }
        catch (IOException | RuntimeException unreadable) {
            return null;
        }
    }

    private static String streamText(InputStream in, int max) throws IOException {
        byte[] bytes = ModLibrary.streamBytes(in, max);
        if (bytes == null) {
            return "";
        }
        String text = new String(bytes, "UTF-8");
        return text.startsWith("\ufeff") ? text.substring(1) : text;
    }

    private static byte[] streamBytes(InputStream in, int max) throws IOException {
        int n;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        while ((n = in.read(buffer)) != -1) {
            if (out.size() + n > max) {
                return null;
            }
            out.write(buffer, 0, n);
        }
        return out.toByteArray();
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    static byte[] readNestedIcon(File jar, String nestedIn, String path) {
        String clean = path.startsWith("/") ? path.substring(1) : path;
        if (clean.isEmpty()) return null;
        if (clean.contains("..")) {
            return null;
        }
        try (ZipFile zip = new ZipFile(jar);){
            byte[] bytes;
            ZipEntry entry = zip.getEntry(nestedIn);
            byte[] byArray = bytes = entry == null ? null : ModLibrary.bytes(zip, entry, 0x1000000);
            if (bytes == null) {
                byte[] byArray2 = null;
                return byArray2;
            }
            try (ZipInputStream in = new ZipInputStream(new ByteArrayInputStream(bytes));){
                ZipEntry inner;
                while ((inner = in.getNextEntry()) != null) {
                    if (!clean.equals(inner.getName()) || inner.isDirectory()) continue;
                    byte[] byArray3 = ModLibrary.streamBytes(in, 262144);
                    return byArray3;
                }
            }
            byte[] byArray4 = null;
            return byArray4;
        }
        catch (IOException | RuntimeException unreadable) {
            return null;
        }
    }

    static String sha512Of(File file) {
        String string;
        FileInputStream in = new FileInputStream(file);
        try {
            int n;
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            byte[] buffer = new byte[65536];
            while ((n = ((InputStream)in).read(buffer)) != -1) {
                digest.update(buffer, 0, n);
            }
            StringBuilder hex = new StringBuilder();
            for (byte b : digest.digest()) {
                hex.append(Character.forDigit(b >> 4 & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
            }
            string = hex.toString();
        }
        catch (Throwable throwable) {
            try {
                try {
                    ((InputStream)in).close();
                }
                catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            catch (Exception unreadable) {
                return "";
            }
        }
        ((InputStream)in).close();
        return string;
    }

    private static boolean put(Map<String, Draft> found, String key, Draft draft) {
        if (draft == null) {
            return false;
        }
        found.put(key, draft);
        return true;
    }

    private static Draft pick(Map<String, Draft> found, String loader) {
        ArrayList<String> order = new ArrayList<String>();
        if (QUILT.equals(loader)) {
            order.addAll(Arrays.asList(QUILT, FABRIC));
        } else if (FABRIC.equals(loader)) {
            order.add(FABRIC);
        } else if (NEOFORGE.equals(loader)) {
            order.addAll(Arrays.asList(NEOFORGE, FORGE));
        } else if (FORGE.equals(loader)) {
            order.addAll(Arrays.asList(FORGE, "mcmod"));
        }
        order.addAll(Arrays.asList(FABRIC, QUILT, NEOFORGE, FORGE, "mcmod"));
        for (String key : order) {
            Draft draft = found.get(key);
            if (draft == null) continue;
            return draft;
        }
        return null;
    }

    private static String manifestVersion(ZipFile zip) {
        String string;
        block9: {
            ZipEntry entry = zip.getEntry("META-INF/MANIFEST.MF");
            if (entry == null) {
                return null;
            }
            InputStream in = zip.getInputStream(entry);
            try {
                Attributes main = new Manifest(in).getMainAttributes();
                String version = main.getValue("Implementation-Version");
                String string2 = string = version == null ? null : version.trim();
                if (in == null) break block9;
            }
            catch (Throwable throwable) {
                try {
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
                catch (IOException | RuntimeException unreadable) {
                    return null;
                }
            }
            in.close();
        }
        return string;
    }

    private static String text(ZipFile zip, String name) throws IOException {
        ZipEntry entry = zip.getEntry(name);
        if (entry == null || entry.isDirectory()) {
            return null;
        }
        byte[] bytes = ModLibrary.bytes(zip, entry, 0x100000);
        if (bytes == null) {
            return "";
        }
        String text = new String(bytes, "UTF-8");
        return text.startsWith("\ufeff") ? text.substring(1) : text;
    }

    private static byte[] bytes(ZipFile zip, ZipEntry entry, int max) throws IOException {
        if (entry.getSize() > (long)max) {
            return null;
        }
        try (InputStream in = zip.getInputStream(entry);){
            int n;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            while ((n = in.read(buffer)) != -1) {
                if (out.size() + n > max) {
                    byte[] byArray = null;
                    return byArray;
                }
                out.write(buffer, 0, n);
            }
            byte[] byArray = out.toByteArray();
            return byArray;
        }
    }

    static byte[] readIcon(File jar, String path) {
        byte[] byArray;
        String clean;
        String string = clean = path.startsWith("/") ? path.substring(1) : path;
        if (clean.isEmpty() || clean.contains("..")) {
            return null;
        }
        ZipFile zip = new ZipFile(jar);
        try {
            ZipEntry entry = zip.getEntry(clean);
            byArray = entry == null || entry.isDirectory() ? null : ModLibrary.bytes(zip, entry, 262144);
        }
        catch (Throwable throwable) {
            try {
                try {
                    zip.close();
                }
                catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            catch (IOException | RuntimeException unreadable) {
                return null;
            }
        }
        zip.close();
        return byArray;
    }

    static Draft fabric(JsonValue root) {
        if (!root.isObject()) {
            return null;
        }
        Draft draft = new Draft();
        draft.id = ModLibrary.id(root.get("id").asString(""));
        draft.version = ModLibrary.text(root.get("version").asString(""), 40);
        draft.name = ModLibrary.text(root.get("name").asString(""), 80);
        draft.description = ModLibrary.text(root.get("description").asString(""), 600);
        for (JsonValue jsonValue : root.get("authors").items()) {
            ModLibrary.addAuthor(draft, jsonValue.isObject() ? jsonValue.get("name").asString("") : jsonValue.asString(""));
        }
        draft.icon = ModLibrary.icon(root.get("icon"));
        String environment = root.get("environment").asString("*");
        draft.side = "client".equals(environment) ? Side.CLIENT : ("server".equals(environment) ? Side.SERVER : Side.BOTH);
        ModLibrary.fabricRanges(root.get("depends"), draft, draft.depends);
        ModLibrary.fabricRanges(root.get("breaks"), draft, draft.breaks);
        for (JsonValue provided : root.get("provides").items()) {
            ModLibrary.addId(draft.provides, provided.asString(""));
        }
        ModLibrary.contact(draft, root.get("contact"));
        ModLibrary.license(draft, root.get("license"));
        JsonValue jsonValue = root.get("custom");
        ModLibrary.modMenu(draft, jsonValue.get("modmenu"));
        draft.generated = jsonValue.get("fabric-loom:generated").asBoolean(false);
        String lifecycle = jsonValue.get("fabric-api:module-lifecycle").asString("").trim();
        draft.lifecycle = lifecycle.isEmpty() ? null : ModLibrary.text(lifecycle, 24);
        return draft;
    }

    private static void contact(Draft draft, JsonValue contact) {
        draft.homepage = ModLibrary.url(contact.get("homepage").asString(null));
        draft.sources = ModLibrary.url(contact.get("sources").asString(null));
        draft.issues = ModLibrary.url(contact.get("issues").asString(null));
    }

    private static void license(Draft draft, JsonValue license) {
        if (license.isString()) {
            ModLibrary.addLicense(draft, license.asString(""));
        }
        for (JsonValue each : license.items()) {
            ModLibrary.addLicense(draft, each.asString(""));
        }
    }

    private static void addLicense(Draft draft, String raw) {
        String clean = ModLibrary.text(raw, 60);
        if (!clean.isEmpty() && draft.license.size() < 4 && !draft.license.contains(clean)) {
            draft.license.add(clean);
        }
    }

    private static void modMenu(Draft draft, JsonValue modMenu) {
        Object parentId;
        if (!modMenu.isObject()) {
            return;
        }
        JsonValue parent = modMenu.get("parent");
        if (parent.isString()) {
            draft.parent = ModLibrary.nullIfEmpty(ModLibrary.id(parent.asString("")));
        } else if (parent.isObject() && (parentId = ModLibrary.nullIfEmpty(ModLibrary.id(parent.get("id").asString("")))) != null) {
            LinkedHashSet<String> parentBadges = new LinkedHashSet<String>();
            for (JsonValue badge : parent.get("badges").items()) {
                ModLibrary.addBadge(parentBadges, badge.asString(""));
            }
            draft.parent = (String)parentId;
            draft.parentInfo = new Parent((String)parentId, ModLibrary.text(parent.get("name").asString(""), 80), ModLibrary.text(parent.get("description").asString(""), 600), parent.get("icon").asString(null), parentBadges);
        }
        if (draft.parent != null && draft.parent.equals(draft.id)) {
            draft.parent = null;
            draft.parentInfo = null;
        }
        for (JsonValue badge : modMenu.get("badges").items()) {
            ModLibrary.addBadge(draft.badges, badge.asString(""));
        }
        JsonValue links = modMenu.get("links");
        for (String key : links.keys()) {
            String address = ModLibrary.url(links.get(key).asString(null));
            String label = ModLibrary.text(key, 60);
            if (address == null || label.isEmpty() || draft.links.size() >= 16) continue;
            draft.links.put(label, address);
        }
        draft.updateChecks = modMenu.get("update_checker").asBoolean(true);
    }

    private static void addBadge(Set<String> into, String raw) {
        String clean;
        String string = clean = raw == null ? "" : raw.trim().toLowerCase(Locale.ROOT);
        if (clean.matches("[a-z_]{1,24}")) {
            into.add(clean);
        }
    }

    private static String nullIfEmpty(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    static String url(String raw) {
        if (raw == null) {
            return null;
        }
        String clean = raw.trim();
        String lower = clean.toLowerCase(Locale.ROOT);
        if (clean.length() > 300 || !lower.startsWith("https://") && !lower.startsWith("http://") || clean.length() <= lower.indexOf("//") + 2) {
            return null;
        }
        for (int i = 0; i < clean.length(); ++i) {
            char c = clean.charAt(i);
            if (c > ' ' && c != '\"' && c != '<' && c != '>' && c != '\\' && c != '\u007f') continue;
            return null;
        }
        return clean;
    }

    private static void fabricRanges(JsonValue map, Draft draft, Map<String, String> into) {
        for (String key : map.keys()) {
            String range = ModLibrary.range(map.get(key));
            String other = ModLibrary.id(key);
            if (other.isEmpty()) continue;
            if ("minecraft".equals(other) && into == draft.depends) {
                draft.gameVersions = range;
                continue;
            }
            if (PLATFORM.contains(other)) continue;
            into.put(other, range == null ? "" : range);
        }
    }

    private static String range(JsonValue value) {
        if (value.isString()) {
            return value.asString("").trim();
        }
        if (!value.isArray()) {
            return null;
        }
        StringBuilder out = new StringBuilder();
        for (JsonValue each : value.items()) {
            String one = each.asString("").trim();
            if (one.isEmpty()) continue;
            if (out.length() > 0) {
                out.append(" || ");
            }
            out.append(one);
        }
        return out.toString();
    }

    private static String icon(JsonValue value) {
        if (value.isString()) {
            return value.asString(null);
        }
        String best = null;
        int bestSize = -1;
        for (String key : value.keys()) {
            int size;
            try {
                size = Integer.parseInt(key.trim());
            }
            catch (NumberFormatException notASize) {
                continue;
            }
            String path = value.get(key).asString(null);
            if (path == null || size <= bestSize) continue;
            best = path;
            bestSize = size;
        }
        return best;
    }

    static Draft quilt(JsonValue root) {
        JsonValue loader = root.get("quilt_loader");
        if (!loader.isObject()) {
            return null;
        }
        Draft draft = new Draft();
        draft.id = ModLibrary.id(loader.get("id").asString(""));
        draft.version = ModLibrary.text(loader.get("version").asString(""), 40);
        JsonValue metadata = loader.get("metadata");
        draft.name = ModLibrary.text(metadata.get("name").asString(""), 80);
        draft.description = ModLibrary.text(metadata.get("description").asString(""), 600);
        for (String contributor : metadata.get("contributors").keys()) {
            ModLibrary.addAuthor(draft, contributor);
        }
        draft.icon = ModLibrary.icon(metadata.get("icon"));
        String environment = root.get("minecraft").get("environment").asString("*");
        draft.side = "client".equals(environment) ? Side.CLIENT : ("dedicated_server".equals(environment) ? Side.SERVER : Side.BOTH);
        ModLibrary.quiltRanges(loader.get("depends"), draft, draft.depends);
        ModLibrary.quiltRanges(loader.get("breaks"), draft, draft.breaks);
        for (JsonValue provided : loader.get("provides").items()) {
            ModLibrary.addId(draft.provides, provided.isObject() ? provided.get("id").asString("") : provided.asString(""));
        }
        ModLibrary.contact(draft, metadata.get("contact"));
        ModLibrary.license(draft, metadata.get("license"));
        ModLibrary.modMenu(draft, root.get("modmenu"));
        return draft;
    }

    private static void quiltRanges(JsonValue list, Draft draft, Map<String, String> into) {
        for (JsonValue each : list.items()) {
            String other;
            String range;
            String raw;
            if (each.isString()) {
                raw = each.asString("");
                range = "";
            } else {
                if (!each.isObject() || each.get("optional").asBoolean(false)) continue;
                raw = each.get("id").asString("");
                range = ModLibrary.range(each.get("versions"));
            }
            if ((other = ModLibrary.id(raw.contains(":") ? raw.substring(raw.indexOf(58) + 1) : raw)).isEmpty()) continue;
            if ("minecraft".equals(other) && into == draft.depends) {
                draft.gameVersions = range == null || range.isEmpty() ? null : range;
                continue;
            }
            if (PLATFORM.contains(other)) continue;
            into.put(other, range == null ? "" : range);
        }
    }

    static Draft forge(List<Toml.Table> tables, String manifestVersion) {
        Draft draft = null;
        String topLogo = null;
        String topIssues = null;
        String topLicense = null;
        boolean clientOnly = false;
        for (Toml.Table table : tables) {
            if (!table.name.isEmpty()) continue;
            topLogo = table.get("logoFile");
            clientOnly = "true".equals(table.get("clientSideOnly"));
            topIssues = table.get("issueTrackerURL");
            topLicense = table.get("license");
        }
        for (Toml.Table table : tables) {
            String modId;
            if (!table.array || !"mods".equals(table.name) || (modId = ModLibrary.id(table.get("modId") == null ? "" : table.get("modId"))).isEmpty()) continue;
            if (draft != null) {
                ModLibrary.addId(draft.provides, modId);
                continue;
            }
            draft = new Draft();
            draft.id = modId;
            draft.version = ModLibrary.text(ModLibrary.resolve(table.get("version"), manifestVersion), 40);
            draft.name = ModLibrary.text(table.get("displayName"), 80);
            draft.description = ModLibrary.text(table.get("description"), 600);
            String authors = table.get("authors");
            if (authors != null) {
                for (String author : authors.split(",")) {
                    ModLibrary.addAuthor(draft, author);
                }
            }
            draft.icon = table.get("logoFile") != null ? table.get("logoFile") : topLogo;
            draft.side = clientOnly ? Side.CLIENT : ModLibrary.displayTest(table.get("displayTest"));
            draft.homepage = ModLibrary.url(table.get("displayURL"));
        }
        if (draft == null) {
            return null;
        }
        draft.issues = ModLibrary.url(topIssues);
        if (topLicense != null) {
            ModLibrary.addLicense(draft, topLicense);
        }
        for (Toml.Table table : tables) {
            if (!table.array || !table.name.startsWith("dependencies.")) continue;
            ModLibrary.forgeDependency(table, draft);
        }
        return draft;
    }

    private static Side displayTest(String value) {
        if (value == null) {
            return Side.UNKNOWN;
        }
        if ("IGNORE_ALL_VERSION".equals(value)) {
            return Side.CLIENT;
        }
        if ("IGNORE_SERVER_VERSION".equals(value)) {
            return Side.SERVER;
        }
        return "MATCH_VERSION".equals(value) ? Side.BOTH : Side.UNKNOWN;
    }

    private static void forgeDependency(Toml.Table table, Draft draft) {
        String range;
        String other = ModLibrary.id(table.get("modId") == null ? "" : table.get("modId"));
        if (other.isEmpty()) {
            return;
        }
        String type = table.get("type") == null ? null : table.get("type").toLowerCase(Locale.ROOT);
        boolean required = type != null ? "required".equals(type) : "true".equals(table.get("mandatory"));
        boolean incompatible = "incompatible".equals(type);
        if (!required && !incompatible) {
            return;
        }
        String raw = table.get("versionRange") == null ? "" : table.get("versionRange").trim();
        String string = range = raw.startsWith("[") || raw.startsWith("(") ? raw : "";
        if ("minecraft".equals(other)) {
            if (required && !range.isEmpty()) {
                draft.gameVersions = range;
            }
            return;
        }
        if (PLATFORM.contains(other) || other.equals(draft.id)) {
            return;
        }
        (incompatible ? draft.breaks : draft.depends).put(other, range);
    }

    /*
     * WARNING - void declaration
     */
    static Draft mcmod(JsonValue root, String manifestVersion) {
        int var7_10 = 0;
        JsonValue list = root.isArray() ? root : root.get("modList");
        JsonValue first = list.get(0);
        if (!first.isObject()) {
            return null;
        }
        Draft draft = new Draft();
        draft.id = ModLibrary.id(first.get("modid").asString(""));
        draft.version = ModLibrary.text(ModLibrary.resolve(first.get("version").asString(""), manifestVersion), 40);
        draft.name = ModLibrary.text(first.get("name").asString(""), 80);
        draft.description = ModLibrary.text(first.get("description").asString(""), 600);
        JsonValue authors = first.get("authorList").isArray() ? first.get("authorList") : first.get("authors");
        for (JsonValue jsonValue : authors.items()) {
            ModLibrary.addAuthor(draft, jsonValue.asString(""));
        }
        draft.icon = first.get("logoFile").asString(null);
        String game = first.get("mcversion").asString("").trim();
        if (!game.isEmpty() && !game.contains("${")) {
            draft.gameVersions = game;
        }
        for (JsonValue required : first.get("requiredMods").items()) {
            String range;
            String raw = required.asString("");
            int at = raw.indexOf(64);
            String other = ModLibrary.id(at < 0 ? raw : raw.substring(0, at)).toLowerCase(Locale.ROOT);
            String string = range = at < 0 ? "" : raw.substring(at + 1).trim();
            if (other.isEmpty() || PLATFORM.contains(other)) continue;
            draft.depends.put(other, range.startsWith("[") || range.startsWith("(") ? range : "");
        }
        boolean bl = true;
        while (var7_10 < list.size()) {
            ModLibrary.addId(draft.provides, list.get((int)var7_10).get("modid").asString(""));
            ++var7_10;
        }
        return draft;
    }

    static String resolve(String version, String manifestVersion) {
        if (version == null) {
            return "";
        }
        if (!version.contains("${")) {
            return version;
        }
        return manifestVersion != null && !manifestVersion.contains("${") ? manifestVersion : "";
    }

    private static String id(String raw) {
        String trimmed = raw == null ? "" : raw.trim();
        return trimmed.length() > 64 || !trimmed.matches("[A-Za-z0-9_.\\-]*") ? "" : trimmed;
    }

    private static void addId(List<String> into, String raw) {
        String clean = ModLibrary.id(raw);
        if (!clean.isEmpty() && !into.contains(clean)) {
            into.add(clean);
        }
    }

    private static void addAuthor(Draft draft, String raw) {
        String clean = ModLibrary.text(raw, 40);
        if (!clean.isEmpty() && draft.authors.size() < 8 && !draft.authors.contains(clean)) {
            draft.authors.add(clean);
        }
    }

    private static String text(String raw, int max) {
        return PackCatalog.text(raw, max);
    }

    static String baseName(String file) {
        String name = file;
        if (name.toLowerCase(Locale.ROOT).endsWith(DISABLED)) {
            name = name.substring(0, name.length() - DISABLED.length());
        }
        return name.toLowerCase(Locale.ROOT).endsWith(".jar") ? name.substring(0, name.length() - 4) : name;
    }

    public static final class Mod {
        public final String file;
        public final boolean enabled;
        public final boolean broken;
        public final String id;
        public final String name;
        public final String version;
        public final String description;
        public final List<String> authors;
        public final Side side;
        public final Set<String> loaders;
        public final Map<String, String> depends;
        public final Map<String, String> breaks;
        public final List<String> provides;
        public final String gameVersions;
        public final List<String> bundled;
        public final String parent;
        public final Parent parentInfo;
        public final Set<String> badgeKeys;
        public final Map<String, String> links;
        public final String homepage;
        public final String sources;
        public final String issues;
        public final List<String> license;
        public final boolean generated;
        public final String lifecycle;
        public final boolean updateChecks;
        public final String nestedIn;
        public final List<Mod> nested;
        final String iconPath;
        private final File jar;
        private volatile byte[] icon;
        private volatile boolean iconRead;
        private volatile String sha1;
        private volatile String sha512;

        Mod(File jar, boolean enabled, boolean broken, Draft draft, Set<String> loaders, List<String> bundled) {
            this(jar, enabled, broken, draft, loaders, bundled, null, Collections.emptyList());
        }

        Mod(File jar, boolean enabled, boolean broken, Draft draft, Set<String> loaders, List<String> bundled, String nestedIn, List<Mod> nested) {
            this.jar = jar;
            this.file = jar.getName();
            this.enabled = enabled;
            this.broken = broken;
            String string = this.id = draft.id == null ? "" : draft.id;
            this.name = draft.name == null || draft.name.isEmpty() ? (this.id.isEmpty() ? ModLibrary.baseName(this.file) : this.id) : draft.name;
            this.version = draft.version == null ? "" : draft.version;
            this.description = draft.description == null ? "" : draft.description;
            this.authors = Collections.unmodifiableList(new ArrayList<String>(draft.authors));
            this.side = draft.side;
            this.loaders = Collections.unmodifiableSet(new LinkedHashSet<String>(loaders));
            this.depends = Collections.unmodifiableMap(new LinkedHashMap<String, String>(draft.depends));
            this.breaks = Collections.unmodifiableMap(new LinkedHashMap<String, String>(draft.breaks));
            this.provides = Collections.unmodifiableList(new ArrayList<String>(draft.provides));
            this.gameVersions = draft.gameVersions;
            this.bundled = Collections.unmodifiableList(new ArrayList<String>(bundled));
            this.parent = draft.parent;
            this.parentInfo = draft.parentInfo;
            this.badgeKeys = Collections.unmodifiableSet(new LinkedHashSet<String>(draft.badges));
            this.links = Collections.unmodifiableMap(new LinkedHashMap<String, String>(draft.links));
            this.homepage = draft.homepage;
            this.sources = draft.sources;
            this.issues = draft.issues;
            this.license = Collections.unmodifiableList(new ArrayList<String>(draft.license));
            this.generated = draft.generated;
            this.lifecycle = draft.lifecycle;
            this.updateChecks = draft.updateChecks;
            this.nestedIn = nestedIn;
            this.nested = Collections.unmodifiableList(new ArrayList<Mod>(nested));
            this.iconPath = draft.icon;
        }

        public File path() {
            return this.jar;
        }

        public boolean declares(String other) {
            return other != null && !other.isEmpty() && (other.equals(this.id) || this.provides.contains(other));
        }

        public byte[] icon() {
            if (!this.iconRead) {
                this.icon = this.iconPath == null || this.broken ? null : this.picture(this.iconPath);
                this.iconRead = true;
            }
            return this.icon;
        }

        public byte[] picture(String path) {
            return this.nestedIn == null ? ModLibrary.readIcon(this.jar, path) : ModLibrary.readNestedIcon(this.jar, this.nestedIn, path);
        }

        public String sha1() {
            String known = this.sha1;
            if (known == null) {
                this.sha1 = known = this.nestedIn != null ? "" : CatalogFiles.sha1Of(this.jar);
            }
            return known;
        }

        public String sha512() {
            String known = this.sha512;
            if (known == null) {
                this.sha512 = known = this.nestedIn != null || this.broken ? "" : ModLibrary.sha512Of(this.jar);
            }
            return known;
        }
    }

    static final class Draft {
        String id;
        String name;
        String version;
        String description;
        final List<String> authors = new ArrayList<String>();
        Side side = Side.UNKNOWN;
        final Map<String, String> depends = new LinkedHashMap<String, String>();
        final Map<String, String> breaks = new LinkedHashMap<String, String>();
        final List<String> provides = new ArrayList<String>();
        String gameVersions;
        String icon;
        String parent;
        Parent parentInfo;
        final Set<String> badges = new LinkedHashSet<String>();
        final Map<String, String> links = new LinkedHashMap<String, String>();
        String homepage;
        String sources;
        String issues;
        final List<String> license = new ArrayList<String>();
        boolean generated;
        String lifecycle;
        boolean updateChecks = true;
        private final List<String> bundled = new ArrayList<String>();

        Draft() {
        }

        Draft name(String value) {
            this.name = value;
            return this;
        }

        Draft description(String value) {
            this.description = value;
            return this;
        }

        Draft author(String value) {
            this.authors.add(value);
            return this;
        }

        Draft side(Side value) {
            this.side = value;
            return this;
        }

        Draft parent(String value) {
            this.parent = value;
            return this;
        }

        Draft badge(String key) {
            this.badges.add(key);
            return this;
        }

        Draft generated() {
            this.generated = true;
            return this;
        }

        Draft lifecycle(String value) {
            this.lifecycle = value;
            return this;
        }

        Draft id(String value) {
            this.id = value;
            return this;
        }

        Draft version(String value) {
            this.version = value;
            return this;
        }

        Draft depends(String other, String range) {
            this.depends.put(other, range);
            return this;
        }

        Draft breaks(String other, String range) {
            this.breaks.put(other, range);
            return this;
        }

        Draft provides(String other) {
            this.provides.add(other);
            return this;
        }

        Draft game(String range) {
            this.gameVersions = range;
            return this;
        }

        Draft bundles(String jar) {
            this.bundled.add(jar);
            return this;
        }

        Mod build(String file, boolean enabled, String ... loaders) {
            return new Mod(new File(file), enabled, false, this, new LinkedHashSet<String>(Arrays.asList(loaders)), this.bundled);
        }
    }

    public static enum Side {
        CLIENT,
        SERVER,
        BOTH,
        UNKNOWN;

    }

    public static final class Parent {
        public final String id;
        public final String name;
        public final String description;
        public final String icon;
        public final Set<String> badgeKeys;

        Parent(String id, String name, String description, String icon, Set<String> badgeKeys) {
            this.id = id;
            this.name = name;
            this.description = description;
            this.icon = icon;
            this.badgeKeys = Collections.unmodifiableSet(new LinkedHashSet<String>(badgeKeys));
        }
    }
}

