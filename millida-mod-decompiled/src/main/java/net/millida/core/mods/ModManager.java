/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import net.millida.core.mods.ModChanges;
import net.millida.core.mods.ModLibrary;
import net.millida.core.mods.hot.Hotload;

public final class ModManager {
    public static final String OWN_ID = "millida";
    private String hotRefusal;
    private static final Map<String, Set<String>> LOADED = new HashMap<String, Set<String>>();
    private final File gameDir;
    private final File modsDir;
    private final String loader;
    private final String gameVersion;
    private final Set<String> loaded;
    private final ModChanges changes;
    private final Set<String> selected = new LinkedHashSet<String>();
    private volatile ModLibrary library = ModLibrary.empty();

    ModManager(File gameDir, String loader, String gameVersion, Set<String> loaded, ModChanges changes) {
        this.gameDir = gameDir;
        this.modsDir = new File(gameDir, "mods");
        this.loader = loader;
        this.gameVersion = gameVersion;
        this.loaded = loaded;
        this.changes = changes;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static ModManager forGame(File gameDir, String loader, String gameVersion) {
        Set<String> loaded;
        File mods = new File(gameDir, "mods");
        Map<String, Set<String>> map = LOADED;
        synchronized (map) {
            String key = mods.getAbsolutePath();
            loaded = LOADED.get(key);
            if (loaded == null) {
                loaded = Collections.synchronizedSet(new HashSet<String>(ModManager.enabledFiles(mods)));
                LOADED.put(key, loaded);
            }
        }
        return new ModManager(gameDir, loader, gameVersion, loaded, ModChanges.load(gameDir));
    }

    static Set<String> enabledFiles(File mods) {
        String[] names;
        HashSet<String> out = new HashSet<String>();
        String[] stringArray = names = mods == null ? null : mods.list();
        if (names != null) {
            for (String name : names) {
                if (!name.toLowerCase(Locale.ROOT).endsWith(".jar")) continue;
                out.add(name);
            }
        }
        return out;
    }

    public File gameDir() {
        return this.gameDir;
    }

    public File modsDir() {
        return this.modsDir;
    }

    public String loader() {
        return this.loader;
    }

    public String gameVersion() {
        return this.gameVersion;
    }

    public ModChanges changes() {
        return this.changes;
    }

    public ModLibrary library() {
        return this.library;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public ModLibrary rescan() {
        ModLibrary next = ModLibrary.scan(this.modsDir, this.loader);
        ModManager modManager = this;
        synchronized (modManager) {
            this.library = next;
            HashSet<String> present = new HashSet<String>();
            for (ModLibrary.Mod mod : next.mods()) {
                if (ModManager.locked(mod)) continue;
                present.add(mod.file);
            }
            this.selected.retainAll(present);
        }
        return next;
    }

    void library(ModLibrary value) {
        this.library = value;
    }

    public static List<ModLibrary.Mod> filter(List<ModLibrary.Mod> mods, String query) {
        String words;
        String string = words = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (words.isEmpty()) {
            return mods;
        }
        ArrayList<ModLibrary.Mod> out = new ArrayList<ModLibrary.Mod>();
        for (ModLibrary.Mod mod : mods) {
            if (!mod.name.toLowerCase(Locale.ROOT).contains(words) && !mod.id.toLowerCase(Locale.ROOT).contains(words) && !mod.file.toLowerCase(Locale.ROOT).contains(words)) continue;
            out.add(mod);
        }
        return out;
    }

    public static boolean locked(ModLibrary.Mod mod) {
        return OWN_ID.equals(mod.id) || ModLibrary.PLATFORM.contains(mod.id);
    }

    public boolean loaded(String file) {
        return this.loaded.contains(file);
    }

    public synchronized Badge badge(ModLibrary.Mod mod) {
        switch (this.changes.after(mod.file)) {
            case REMOVED: {
                return Badge.REMOVED_AFTER_RESTART;
            }
            case ENABLED: {
                return Badge.ON_AFTER_RESTART;
            }
            case DISABLED: {
                return Badge.OFF_AFTER_RESTART;
            }
        }
        if (!mod.enabled) {
            return Badge.OFF;
        }
        return this.loaded(mod.file) ? Badge.ON : Badge.ON_AFTER_RESTART;
    }

    public boolean enabledAfter(ModLibrary.Mod mod) {
        Badge badge = this.badge(mod);
        return badge == Badge.ON || badge == Badge.ON_AFTER_RESTART;
    }

    public synchronized boolean restartPending() {
        if (!this.changes.isEmpty()) {
            return true;
        }
        for (ModLibrary.Mod mod : this.library.mods()) {
            if (!mod.enabled || mod.broken || this.loaded(mod.file)) continue;
            return true;
        }
        return false;
    }

    public Outcome toggle(ModLibrary.Mod mod, Hotload hot) {
        return this.setEnabled(mod, !this.enabledAfter(mod), hot);
    }

    public synchronized Outcome setEnabled(ModLibrary.Mod mod, boolean on, Hotload hot) {
        if (ModManager.locked(mod) || !ModChanges.validName(mod.file) || this.enabledAfter(mod) == on) {
            return Outcome.NOTHING;
        }
        if (this.changes.after(mod.file) == ModChanges.After.REMOVED) {
            return Outcome.NOTHING;
        }
        if (this.loaded(mod.file) || this.changes.changes(mod.file)) {
            this.changes.setEnabled(mod.file, on);
            return this.saved(this.changes.changes(mod.file) ? Outcome.RESTART : Outcome.NOW);
        }
        File from = new File(this.modsDir, mod.file);
        String name = on ? ModLibrary.baseName(mod.file) + ".jar" : mod.file + ".disabled";
        File to = new File(this.modsDir, name);
        if (to.exists() || !from.renameTo(to)) {
            this.changes.setEnabled(mod.file, on);
            return this.saved(Outcome.RESTART);
        }
        if (!on) {
            return Outcome.NOW;
        }
        return this.load(Collections.singletonList(to), hot);
    }

    public synchronized Outcome remove(ModLibrary.Mod mod) {
        if (ModManager.locked(mod) || !ModChanges.validName(mod.file)) {
            return Outcome.NOTHING;
        }
        if (!this.loaded(mod.file)) {
            this.changes.cancel(mod.file);
            File file = new File(this.modsDir, mod.file);
            if (!file.exists() || file.delete()) {
                return this.saved(Outcome.NOW);
            }
        }
        this.changes.remove(mod.file);
        return this.saved(Outcome.RESTART);
    }

    public synchronized Outcome keep(ModLibrary.Mod mod) {
        if (this.changes.after(mod.file) != ModChanges.After.REMOVED) {
            return Outcome.NOTHING;
        }
        this.changes.cancel(mod.file);
        return this.saved(Outcome.NOW);
    }

    public synchronized Outcome installed(List<String> files, Hotload hot) {
        ArrayList<File> jars = new ArrayList<File>();
        for (String file : files) {
            if (file == null || !ModChanges.validName(file)) continue;
            jars.add(new File(this.modsDir, file));
        }
        return jars.isEmpty() ? Outcome.NOTHING : this.load(jars, hot);
    }

    private Outcome load(List<File> jars, Hotload hot) {
        this.hotRefusal = null;
        if (hot == null) {
            return Outcome.RESTART;
        }
        try {
            for (File jar : jars) {
                if (!jar.isFile()) {
                    return Outcome.RESTART;
                }
                Hotload.Verdict verdict = hot.check(jar);
                if (verdict != null && verdict.ok) continue;
                this.hotRefusal = verdict == null ? null : verdict.reasonKey;
                return Outcome.RESTART;
            }
            for (File jar : jars) {
                Hotload.Result result = hot.load(jar);
                if (result == null || !result.ok) {
                    this.hotRefusal = result == null ? null : result.reasonKey;
                    return Outcome.RESTART;
                }
                this.loaded.add(jar.getName());
            }
        }
        catch (RuntimeException refused) {
            return Outcome.RESTART;
        }
        return Outcome.HOT;
    }

    public synchronized String hotRefusal() {
        return this.hotRefusal;
    }

    private Outcome saved(Outcome outcome) {
        return this.changes.save(this.gameDir) ? outcome : Outcome.FAILED;
    }

    public synchronized void select(ModLibrary.Mod mod) {
        if (ModManager.locked(mod)) {
            return;
        }
        if (!this.selected.remove(mod.file)) {
            this.selected.add(mod.file);
        }
    }

    public synchronized boolean selected(ModLibrary.Mod mod) {
        return this.selected.contains(mod.file);
    }

    public synchronized boolean selecting() {
        return !this.selected.isEmpty();
    }

    public synchronized void clearSelection() {
        this.selected.clear();
    }

    public synchronized Bar bar() {
        List<ModLibrary.Mod> picked = this.picked();
        if (picked.isEmpty()) {
            return null;
        }
        int on = 0;
        for (ModLibrary.Mod mod : picked) {
            if (!this.enabledAfter(mod)) continue;
            ++on;
        }
        return on == 0 ? new Bar(picked.size(), true, picked.size()) : new Bar(picked.size(), false, on);
    }

    public synchronized Outcome applyBar(Hotload hot) {
        Bar bar = this.bar();
        if (bar == null) {
            return Outcome.NOTHING;
        }
        Outcome worst = Outcome.NOTHING;
        for (ModLibrary.Mod mod : this.picked()) {
            worst = ModManager.worse(worst, this.setEnabled(mod, bar.enable, hot));
        }
        this.selected.clear();
        return worst;
    }

    private List<ModLibrary.Mod> picked() {
        ArrayList<ModLibrary.Mod> out = new ArrayList<ModLibrary.Mod>();
        for (ModLibrary.Mod mod : this.library.mods()) {
            if (!this.selected.contains(mod.file)) continue;
            out.add(mod);
        }
        return out;
    }

    static Outcome worse(Outcome a, Outcome b) {
        return a.ordinal() >= b.ordinal() ? a : b;
    }

    public synchronized Apply applyNow(long now, String server, String world, boolean launcher) {
        if (!launcher) {
            return Apply.BY_HAND;
        }
        this.changes.relaunch(server != null && !server.trim().isEmpty() ? ModChanges.Relaunch.server(now, server) : ModChanges.Relaunch.world(now, world));
        if (!this.changes.save(this.gameDir)) {
            this.changes.relaunch(null);
            return Apply.FAILED;
        }
        return Apply.QUIT;
    }

    public synchronized void relaunchCancelled() {
        this.changes.relaunch(null);
        this.changes.save(this.gameDir);
    }

    public static boolean launcher() {
        return ModManager.launcher(System.getenv(), System.getProperties());
    }

    static boolean launcher(Map<String, String> env, Properties properties) {
        return ModManager.present(env.get("MILLIDA_TOKEN")) || ModManager.present(properties.getProperty("millida.token")) || ModManager.present(env.get("MILLIDA_LAUNCHER_API")) || ModManager.present(properties.getProperty("millida.launcher.api"));
    }

    private static boolean present(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static enum Badge {
        ON,
        OFF,
        ON_AFTER_RESTART,
        OFF_AFTER_RESTART,
        REMOVED_AFTER_RESTART;

    }

    public static enum Outcome {
        NOTHING,
        NOW,
        HOT,
        RESTART,
        FAILED;

    }

    public static final class Bar {
        public final int count;
        public final boolean enable;
        public final int actionable;

        Bar(int count, boolean enable, int actionable) {
            this.count = count;
            this.enable = enable;
            this.actionable = actionable;
        }
    }

    public static enum Apply {
        QUIT,
        BY_HAND,
        FAILED;

    }
}

