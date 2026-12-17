/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.mods.ModChanges;
import net.millida.core.mods.ModLibrary;
import net.millida.core.mods.Versions;

public final class ModConflicts {
    static final String KEY = "menu.mods.conflict.";
    static final String NEOFORGE_OWN_TOML = "1.20.5";

    private ModConflicts() {
    }

    public static List<Finding> find(List<ModLibrary.Mod> mods, String loader, String gameVersion) {
        return ModConflicts.find(mods, loader, gameVersion, null);
    }

    public static List<Finding> find(List<ModLibrary.Mod> mods, String loader, String gameVersion, ModChanges changes) {
        ArrayList<ModLibrary.Mod> active = new ArrayList<ModLibrary.Mod>();
        ArrayList<Finding> out = new ArrayList<Finding>();
        for (ModLibrary.Mod mod : mods) {
            boolean on = changes == null ? mod.enabled : changes.enabledAfter(mod.file);
            if (!on) continue;
            if (mod.broken) {
                out.add(new Finding(Kind.BROKEN, mod, null, null));
                continue;
            }
            active.add(mod);
        }
        HashMap<String, ModLibrary.Mod> byId = new HashMap<String, ModLibrary.Mod>();
        for (ModLibrary.Mod mod : active) {
            if (mod.id.isEmpty()) continue;
            ModLibrary.Mod first = (ModLibrary.Mod)byId.get(mod.id);
            if (first != null) {
                out.add(new Finding(Kind.DUPLICATE, mod, first.name, first.file));
                continue;
            }
            byId.put(mod.id, mod);
        }
        for (ModLibrary.Mod mod : active) {
            if (!ModConflicts.runsOn(mod, loader, gameVersion)) {
                out.add(new Finding(Kind.WRONG_LOADER, mod, null, null));
                continue;
            }
            if (Boolean.FALSE.equals(Versions.matches(mod.gameVersions, gameVersion))) {
                out.add(new Finding(Kind.WRONG_GAME_VERSION, mod, null, mod.gameVersions));
            }
            ModConflicts.dependencies(mod, active, out);
            ModConflicts.breaks(mod, active, out);
        }
        return Collections.unmodifiableList(out);
    }

    static boolean runsOn(ModLibrary.Mod mod, String loader, String gameVersion) {
        if (mod.loaders.isEmpty() || loader == null) {
            return true;
        }
        if ("fabric".equals(loader)) {
            return mod.loaders.contains("fabric");
        }
        if ("quilt".equals(loader)) {
            return mod.loaders.contains("quilt") || mod.loaders.contains("fabric");
        }
        if ("forge".equals(loader)) {
            return mod.loaders.contains("forge");
        }
        if ("neoforge".equals(loader)) {
            if (mod.loaders.contains("neoforge")) {
                return true;
            }
            boolean oldNeoForge = Versions.parse(gameVersion, false) == null || Versions.compare(gameVersion, NEOFORGE_OWN_TOML) < 0;
            return mod.loaders.contains("forge") && oldNeoForge;
        }
        return true;
    }

    private static void dependencies(ModLibrary.Mod mod, List<ModLibrary.Mod> active, List<Finding> out) {
        for (Map.Entry<String, String> dependency : mod.depends.entrySet()) {
            String id = dependency.getKey();
            String range = dependency.getValue();
            if (mod.declares(id)) continue;
            List<ModLibrary.Mod> providers = ModConflicts.providers(id, mod, active);
            if (providers.isEmpty()) {
                if (ModConflicts.bundled(id, active)) continue;
                out.add(new Finding(Kind.MISSING_DEPENDENCY, mod, id, range));
                continue;
            }
            if (range.isEmpty()) continue;
            boolean anyFits = false;
            for (ModLibrary.Mod provider : providers) {
                anyFits |= !Boolean.FALSE.equals(Versions.matches(range, provider.version));
            }
            if (anyFits) continue;
            out.add(new Finding(Kind.DEPENDENCY_VERSION, mod, providers.get((int)0).name, range));
        }
    }

    private static void breaks(ModLibrary.Mod mod, List<ModLibrary.Mod> active, List<Finding> out) {
        for (Map.Entry<String, String> broken : mod.breaks.entrySet()) {
            for (ModLibrary.Mod other : ModConflicts.providers(broken.getKey(), mod, active)) {
                String range = broken.getValue();
                if (!range.isEmpty() && Boolean.FALSE.equals(Versions.matches(range, other.version))) continue;
                out.add(new Finding(Kind.BREAKS, mod, other.name, range));
            }
        }
    }

    private static List<ModLibrary.Mod> providers(String id, ModLibrary.Mod self, List<ModLibrary.Mod> active) {
        ArrayList<ModLibrary.Mod> out = new ArrayList<ModLibrary.Mod>();
        for (ModLibrary.Mod mod : active) {
            if (mod == self || !mod.declares(id)) continue;
            out.add(mod);
        }
        return out;
    }

    static boolean bundled(String id, List<ModLibrary.Mod> active) {
        String lower = id.toLowerCase(Locale.ROOT);
        String dashed = lower.replace('_', '-');
        for (ModLibrary.Mod mod : active) {
            for (String jar : mod.bundled) {
                if (!jar.startsWith(lower + "-") && !jar.startsWith(dashed + "-") && !jar.equals(lower + ".jar")) continue;
                return true;
            }
        }
        return false;
    }

    public static final class Finding {
        public final Kind kind;
        public final String key;
        public final String mod;
        public final String file;
        public final String other;
        public final String detail;

        Finding(Kind kind, ModLibrary.Mod mod, String other, String detail) {
            this.kind = kind;
            this.key = ModConflicts.KEY + kind.name().toLowerCase(Locale.ROOT);
            this.mod = mod.name;
            this.file = mod.file;
            this.other = other == null ? "" : other;
            this.detail = detail == null ? "" : detail;
        }

        public String toString() {
            return (Object)((Object)this.kind) + " " + this.mod + (this.other.isEmpty() ? "" : " -> " + this.other) + (this.detail.isEmpty() ? "" : " (" + this.detail + ")");
        }
    }

    public static enum Kind {
        BROKEN,
        DUPLICATE,
        WRONG_LOADER,
        WRONG_GAME_VERSION,
        MISSING_DEPENDENCY,
        DEPENDENCY_VERSION,
        BREAKS;

    }
}

