/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.mods.ModLibrary;

public final class ModList {
    public static final Configs NO_CONFIGS = new Configs(){

        @Override
        public boolean has(String modId) {
            return false;
        }
    };
    public static final Terms ENGLISH_TERMS = new Terms("api library", "clientside gameside", "deprecated outdated old", "modpack pack", "configurations configs configures configurable options settings", "updates version");
    private final List<Entry> entries;
    private final Map<String, Entry> byKey = new LinkedHashMap<String, Entry>();
    private final Map<Entry, List<Entry>> children = new LinkedHashMap<Entry, List<Entry>>();
    private final Map<Entry, Entry> parents = new HashMap<Entry, Entry>();
    private final List<Entry> roots = new ArrayList<Entry>();

    private ModList(List<Entry> entries) {
        this.entries = entries;
        for (Entry entry : entries) {
            this.byKey.put(entry.key, entry);
        }
    }

    public static ModList empty() {
        return ModList.build(Collections.emptyList(), Collections.emptySet());
    }

    public static ModList build(List<ModLibrary.Mod> files, Set<String> modpack) {
        HashSet<String> fileIds = new HashSet<String>();
        for (ModLibrary.Mod mod : files) {
            if (mod.id.isEmpty()) continue;
            fileIds.add(mod.id);
        }
        ArrayList<Entry> real = new ArrayList<Entry>();
        for (ModLibrary.Mod file : files) {
            real.add(ModList.entry(file, file, ModList.fileParent(file, fileIds), modpack));
            for (ModLibrary.Mod inner : file.nested) {
                if (fileIds.contains(inner.id)) continue;
                String parent = inner.parent != null ? inner.parent : (file.id.isEmpty() ? null : file.id);
                real.add(ModList.entry(inner, file, parent, modpack));
            }
        }
        ModList modList = new ModList(new ArrayList<Entry>(real));
        modList.link(real);
        return modList;
    }

    private static String fileParent(ModLibrary.Mod file, Set<String> fileIds) {
        if (file.parent != null) {
            return file.parent;
        }
        if (file.id.startsWith("fabric") && file.lifecycle != null && !"fabric-api".equals(file.id)) {
            return fileIds.contains("fabric-api") || !fileIds.contains("fabric") ? "fabric-api" : "fabric";
        }
        return null;
    }

    private static Entry entry(ModLibrary.Mod mod, ModLibrary.Mod file, String parent, Set<String> modpack) {
        String key = mod == file ? file.file : file.file + "!" + mod.nestedIn;
        return new Entry(key, mod.id, mod.name, mod.version, mod.description, mod.authors, ModList.badges(mod, modpack), (String)(parent != null && parent.equals(mod.id) ? null : parent), mod, file, true, null);
    }

    static Set<Badge> badges(ModLibrary.Mod mod, Set<String> modpack) {
        Set<Badge> out = Badge.convert(mod.badgeKeys);
        String id = mod.id;
        if (id.startsWith("fabric") && mod.lifecycle != null) {
            out.add(Badge.LIBRARY);
        }
        if (id.startsWith("fabric") && (id.equals("fabricloader") || mod.provides.contains("fabricloader") || id.equals("fabric") || id.equals("fabric-api") || mod.provides.contains("fabric") || mod.provides.contains("fabric-api") || id.equals("fabric-language-kotlin"))) {
            out.add(Badge.LIBRARY);
        }
        if (mod.side == ModLibrary.Side.CLIENT) {
            out.add(Badge.CLIENT);
        }
        if (mod.generated) {
            out.add(Badge.LIBRARY);
        }
        if ("deprecated".equals(mod.lifecycle)) {
            out.add(Badge.DEPRECATED);
        }
        if (modpack.contains(id)) {
            out.add(Badge.MODPACK);
        }
        return out;
    }

    private void link(List<Entry> real) {
        HashMap<String, Entry> byId = new HashMap<String, Entry>();
        for (Entry entry : real) {
            Entry known = (Entry)byId.get(entry.id);
            if (entry.id.isEmpty() || known != null && !ModList.better(entry, known)) continue;
            byId.put(entry.id, entry);
        }
        LinkedHashMap<String, Entry> dummies = new LinkedHashMap<String, Entry>();
        HashSet<String> seen = new HashSet<String>();
        for (Entry entry : real) {
            Entry parent;
            String parentId = entry.parent;
            if (parentId == null) {
                this.roots.add(entry);
                continue;
            }
            seen.clear();
            while (true) {
                Entry entry2 = parent = byId.containsKey(parentId) ? (Entry)byId.get(parentId) : (Entry)dummies.get(parentId);
                if (parent == null) {
                    parent = ModList.dummy(entry.mod, parentId);
                    dummies.put(parentId, parent);
                }
                if ((parentId = parent.parent) == null) break;
                if (seen.contains(parentId)) {
                    parent = null;
                    break;
                }
                seen.add(parentId);
            }
            if (parent == null || parent == entry) {
                this.roots.add(entry);
                continue;
            }
            List<Entry> list = this.children.get(parent);
            if (list == null) {
                list = new ArrayList<Entry>();
                this.children.put(parent, list);
            }
            list.add(entry);
            this.parents.put(entry, parent);
        }
        for (Entry dummy : dummies.values()) {
            this.entries.add(dummy);
            this.byKey.put(dummy.key, dummy);
            this.roots.add(dummy);
            if (dummy.badges.contains((Object)Badge.MODPACK) || !ModList.allModpack(this.children.get(dummy)) || dummy.mod.parentInfo != null) continue;
            dummy.badges.add(Badge.MODPACK);
        }
    }

    private static boolean better(Entry candidate, Entry known) {
        if (candidate.nested() != known.nested()) {
            return !candidate.nested();
        }
        return candidate.file.enabled && !known.file.enabled;
    }

    private static boolean allModpack(List<Entry> list) {
        if (list == null || list.isEmpty()) {
            return false;
        }
        for (Entry each : list) {
            if (each.badges.contains((Object)Badge.MODPACK)) continue;
            return false;
        }
        return true;
    }

    private static Entry dummy(ModLibrary.Mod child, String id) {
        ModLibrary.Parent info = child.parentInfo != null && id.equals(child.parentInfo.id) ? child.parentInfo : null;
        EnumSet<Badge> badges = EnumSet.noneOf(Badge.class);
        String name = id;
        String description = "";
        String icon = null;
        if (info != null) {
            badges.addAll(Badge.convert(info.badgeKeys));
            name = info.name.isEmpty() ? id : info.name;
            description = info.description;
            icon = "inherit".equals(info.icon) ? child.iconPath : info.icon;
        } else if ("fabric-api".equals(id)) {
            name = "Fabric API";
            badges.add(Badge.LIBRARY);
        }
        return new Entry("parent:" + id, id, name, "", description, Collections.emptyList(), badges, null, child, null, false, icon);
    }

    public List<Entry> all() {
        return Collections.unmodifiableList(this.entries);
    }

    public List<Entry> roots() {
        return Collections.unmodifiableList(this.roots);
    }

    public Entry byKey(String key) {
        return key == null ? null : this.byKey.get(key);
    }

    public List<Entry> children(Entry parent) {
        List<Entry> list = this.children.get(parent);
        return list == null ? Collections.emptyList() : Collections.unmodifiableList(list);
    }

    public Entry parentOf(Entry child) {
        return this.parents.get(child);
    }

    public void updates(Set<String> files) {
        for (Entry entry : this.entries) {
            entry.hasUpdate = false;
            entry.childHasUpdate = false;
        }
        for (Entry entry : this.entries) {
            if (!entry.real || entry.nested() || !files.contains(entry.file.file) || !entry.mod.updateChecks) continue;
            entry.hasUpdate = true;
            Entry parent = this.parents.get(entry);
            if (parent == null) continue;
            parent.childHasUpdate = true;
        }
    }

    public static boolean validQuery(String query) {
        return query != null && !query.isEmpty();
    }

    public List<Entry> search(String query, List<Entry> candidates, Libraries libraries, Configs configs, Terms terms) {
        if (!ModList.validQuery(query)) {
            return candidates;
        }
        String lower = query.toLowerCase(Locale.ROOT);
        final HashMap<Entry, Integer> scores = new HashMap<Entry, Integer>();
        ArrayList<Entry> out = new ArrayList<Entry>();
        for (Entry entry : candidates) {
            int score = this.passes(entry, lower, libraries, configs, terms, 0);
            if (score <= 0) continue;
            scores.put(entry, score);
            out.add(entry);
        }
        Collections.sort(out, new Comparator<Entry>(){

            @Override
            public int compare(Entry a, Entry b) {
                return (Integer)scores.get(b) - (Integer)scores.get(a);
            }
        });
        return out;
    }

    private int passes(Entry entry, String query, Libraries libraries, Configs configs, Terms terms, int depth) {
        if (libraries.hide(entry, configs.has(entry.id))) {
            return 0;
        }
        if (entry.name.toLowerCase(Locale.ROOT).contains(query) || entry.id.toLowerCase(Locale.ROOT).contains(query)) {
            return query.length() >= 3 ? 2 : 1;
        }
        if (entry.description.toLowerCase(Locale.ROOT).contains(query) || ModList.authorMatches(entry, query) || ModList.badgeMatches(entry, query, terms) || terms.configurable.contains(query) && configs.has(entry.id) || terms.hasUpdate.contains(query) && entry.hasUpdate) {
            return 1;
        }
        List<Entry> kids = this.children.get(entry);
        if (kids != null && depth < 8) {
            for (Entry child : kids) {
                int result = this.passes(child, query, libraries, configs, terms, depth + 1);
                if (result <= 0) continue;
                return result;
            }
        }
        return 0;
    }

    private static boolean authorMatches(Entry entry, String query) {
        for (String author : entry.authors) {
            if (!author.toLowerCase(Locale.ROOT).contains(query)) continue;
            return true;
        }
        return false;
    }

    private static boolean badgeMatches(Entry entry, String query, Terms terms) {
        for (Badge badge : entry.badges) {
            String words = terms.badges.get((Object)badge);
            if (words == null || words.isEmpty() || !words.contains(query)) continue;
            return true;
        }
        return false;
    }

    public List<Row> rows(String query, Sorting sorting, Libraries libraries, Set<String> expanded, Configs configs, Terms terms) {
        ArrayList<Entry> sorted = new ArrayList<Entry>(this.entries);
        Collections.sort(sorted, sorting.comparator());
        LinkedHashSet<Entry> added = new LinkedHashSet<Entry>();
        ArrayList<Row> out = new ArrayList<Row>();
        for (Entry entry : this.search(query, sorted, libraries, configs, terms)) {
            if (libraries.hide(entry, configs.has(entry.id)) || this.parents.containsKey(entry)) continue;
            List<Entry> kids = this.children.get(entry);
            if (kids != null && ModList.hasVisibleChildren(kids, libraries, configs)) {
                if (!added.add(entry)) continue;
                ArrayList<Entry> ordered = new ArrayList<Entry>(kids);
                Collections.sort(ordered, sorting.comparator());
                List<Entry> valid = this.search(query, ordered, libraries, configs, terms);
                out.add(new Row(entry, true, false, false, valid.size(), ordered.size()));
                if (!expanded.contains(entry.key)) continue;
                ArrayList<Entry> shown = new ArrayList<Entry>();
                for (Entry child : valid) {
                    if (libraries.hide(child, configs.has(child.id))) continue;
                    shown.add(child);
                }
                for (int i = 0; i < shown.size(); ++i) {
                    if (!added.add((Entry)shown.get(i))) continue;
                    out.add(new Row((Entry)shown.get(i), false, true, i == shown.size() - 1, 0, 0));
                }
                continue;
            }
            if (!added.add(entry)) continue;
            out.add(new Row(entry, false, false, false, 0, 0));
        }
        return out;
    }

    private static boolean hasVisibleChildren(List<Entry> kids, Libraries libraries, Configs configs) {
        for (Entry child : kids) {
            if (libraries.hide(child, configs.has(child.id))) continue;
            return true;
        }
        return false;
    }

    public Counts counts(List<Row> rows, Libraries libraries, Configs configs) {
        HashSet<String> shown = new HashSet<String>();
        for (Row row : rows) {
            shown.add(row.entry.key);
        }
        int mods = 0;
        int modsTotal = 0;
        int libs = 0;
        int libsTotal = 0;
        for (Entry root : this.roots) {
            if (!root.badges.contains((Object)Badge.LIBRARY)) {
                ++modsTotal;
                if (!shown.contains(root.key)) continue;
                ++mods;
                continue;
            }
            if (libraries.hide(root, configs.has(root.id))) continue;
            ++libsTotal;
            if (!shown.contains(root.key)) continue;
            ++libs;
        }
        return new Counts(mods, modsTotal, libs, libsTotal);
    }

    public static String prefixed(String version) {
        if (version == null || version.isEmpty()) {
            return "";
        }
        return Character.isDigit(version.charAt(0)) ? "v" + version : version;
    }

    private static String lower(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    public static final class Entry {
        public final String key;
        public final String id;
        public final String name;
        public final String version;
        public final String description;
        public final List<String> authors;
        public final Set<Badge> badges;
        public final String parent;
        public final ModLibrary.Mod mod;
        public final ModLibrary.Mod file;
        public final boolean real;
        public final String dummyIcon;
        boolean hasUpdate;
        boolean childHasUpdate;

        Entry(String key, String id, String name, String version, String description, List<String> authors, Set<Badge> badges, String parent, ModLibrary.Mod mod, ModLibrary.Mod file, boolean real, String dummyIcon) {
            this.key = key;
            this.id = id;
            this.name = name;
            this.version = version;
            this.description = description;
            this.authors = authors;
            this.badges = badges;
            this.parent = parent;
            this.mod = mod;
            this.file = file;
            this.real = real;
            this.dummyIcon = dummyIcon;
        }

        public boolean nested() {
            return this.real && this.mod != this.file;
        }

        public boolean hasUpdate() {
            return this.hasUpdate;
        }

        public boolean childHasUpdate() {
            return this.childHasUpdate;
        }

        public String website() {
            return this.real ? this.mod.homepage : null;
        }

        public String issues() {
            return this.real ? this.mod.issues : null;
        }

        public String source() {
            return this.real ? this.mod.sources : null;
        }

        public Map<String, String> links() {
            return this.real ? this.mod.links : Collections.emptyMap();
        }

        public List<String> license() {
            return this.real ? this.mod.license : Collections.emptyList();
        }

        public String prefixedVersion() {
            return ModList.prefixed(this.version);
        }

        public String toString() {
            return this.key;
        }
    }

    public static enum Badge {
        LIBRARY("library"),
        CLIENT(null),
        DEPRECATED("deprecated"),
        MODPACK(null);

        final String key;

        private Badge(String key) {
            this.key = key;
        }

        static Set<Badge> convert(Set<String> keys) {
            EnumSet<Badge> out = EnumSet.noneOf(Badge.class);
            for (Badge badge : Badge.values()) {
                if (badge.key == null || !keys.contains(badge.key)) continue;
                out.add(badge);
            }
            return out;
        }
    }

    public static enum Libraries {
        FALSE,
        WITH_CONFIG,
        TRUE;


        public boolean hide(Entry entry, boolean hasConfig) {
            switch (this.ordinal()) {
                case 2: {
                    return false;
                }
                case 0: {
                    return entry.badges.contains((Object)Badge.LIBRARY);
                }
            }
            return entry.badges.contains((Object)Badge.LIBRARY) && !hasConfig;
        }

        public Libraries cycle(boolean back) {
            Libraries[] all = Libraries.values();
            return all[(this.ordinal() + (back ? all.length - 1 : 1)) % all.length];
        }
    }

    public static interface Configs {
        public boolean has(String var1);
    }

    public static final class Terms {
        final Map<Badge, String> badges = new HashMap<Badge, String>();
        final String configurable;
        final String hasUpdate;

        public Terms(String library, String client, String deprecated, String modpack, String configurable, String hasUpdate) {
            this.badges.put(Badge.LIBRARY, ModList.lower(library));
            this.badges.put(Badge.CLIENT, ModList.lower(client));
            this.badges.put(Badge.DEPRECATED, ModList.lower(deprecated));
            this.badges.put(Badge.MODPACK, ModList.lower(modpack));
            this.configurable = ModList.lower(configurable);
            this.hasUpdate = ModList.lower(hasUpdate);
        }
    }

    public static enum Sorting {
        ASCENDING,
        DESCENDING,
        HAS_UPDATE;


        Comparator<Entry> comparator() {
            final Comparator<Entry> byName = new Comparator<Entry>(){

                @Override
                public int compare(Entry a, Entry b) {
                    return a.name.toLowerCase(Locale.ROOT).compareTo(b.name.toLowerCase(Locale.ROOT));
                }
            };
            if (this == ASCENDING) {
                return byName;
            }
            if (this == DESCENDING) {
                return Collections.reverseOrder(byName);
            }
            return new Comparator<Entry>(){

                @Override
                public int compare(Entry a, Entry b) {
                    boolean right;
                    boolean left = a.hasUpdate || a.childHasUpdate;
                    boolean bl = right = b.hasUpdate || b.childHasUpdate;
                    return left == right ? byName.compare(a, b) : (left ? -1 : 1);
                }
            };
        }

        public Sorting cycle(boolean back) {
            Sorting[] all = Sorting.values();
            return all[(this.ordinal() + (back ? all.length - 1 : 1)) % all.length];
        }
    }

    public static final class Row {
        public final Entry entry;
        public final boolean parent;
        public final boolean child;
        public final boolean last;
        public final int shownChildren;
        public final int children;

        Row(Entry entry, boolean parent, boolean child, boolean last, int shownChildren, int children) {
            this.entry = entry;
            this.parent = parent;
            this.child = child;
            this.last = last;
            this.shownChildren = shownChildren;
            this.children = children;
        }
    }

    public static final class Counts {
        public final int mods;
        public final int modsTotal;
        public final int libraries;
        public final int librariesTotal;

        Counts(int mods, int modsTotal, int libraries, int librariesTotal) {
            this.mods = mods;
            this.modsTotal = modsTotal;
            this.libraries = libraries;
            this.librariesTotal = librariesTotal;
        }
    }
}

