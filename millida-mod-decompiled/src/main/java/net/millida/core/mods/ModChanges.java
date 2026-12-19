/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.mods;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.millida.core.SettingsFile;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.mods.ModLibrary;

public final class ModChanges {
    public static final int VERSION = 1;
    public static final String FILE = "mod-changes.json";
    private final List<Change> ops = new ArrayList<Change>();
    private Relaunch relaunch;

    public static File file(File gameDir) {
        return new File(new File(gameDir, "millida"), FILE);
    }

    public static ModChanges load(File gameDir) {
        File file = ModChanges.file(gameDir);
        if (!file.isFile()) {
            return new ModChanges();
        }
        try {
            return ModChanges.parse(new String(Files.readAllBytes(file.toPath()), "UTF-8"));
        }
        catch (IOException unreadable) {
            System.err.println("FabiClient: mod changes unreadable, treated as empty: " + unreadable);
            return new ModChanges();
        }
    }

    static ModChanges parse(String text) {
        ModChanges changes = new ModChanges();
        JsonValue root = Json.parse(text);
        if (root.get("v").asInt(0) != 1) {
            return changes;
        }
        for (JsonValue raw : root.get("ops").items()) {
            Op op = ModChanges.op(raw.get("op").asString(""));
            String file = raw.get("file").asString(null);
            if (op == null || !ModChanges.validName(file)) continue;
            changes.ops.add(new Change(op, file));
        }
        JsonValue relaunch = root.get("relaunch");
        if (relaunch.isObject()) {
            long at = (long)relaunch.get("at").asDouble(0.0);
            JsonValue join = relaunch.get("join");
            String type = join.get("type").asString("");
            changes.relaunch = "server".equals(type) ? Relaunch.server(at, join.get("address").asString(null)) : ("world".equals(type) ? Relaunch.world(at, join.get("name").asString(null)) : Relaunch.plain(at));
        }
        return changes;
    }

    private static Op op(String key) {
        for (Op op : Op.values()) {
            if (!op.key().equals(key)) continue;
            return op;
        }
        return null;
    }

    public synchronized boolean save(File gameDir) {
        File file = ModChanges.file(gameDir);
        if (this.ops.isEmpty() && this.relaunch == null) {
            return !file.exists() || file.delete();
        }
        return SettingsFile.writeAtomically(file.toPath(), this.toJson(), "mod changes");
    }

    synchronized String toJson() {
        StringBuilder out = new StringBuilder("{\"v\":").append(1);
        if (this.relaunch != null) {
            out.append(",\"relaunch\":{\"at\":").append(this.relaunch.at).append(",\"join\":");
            if (this.relaunch.joinType == null) {
                out.append("null");
            } else {
                out.append("{\"type\":\"").append(this.relaunch.joinType).append("\",\"").append("server".equals(this.relaunch.joinType) ? "address" : "name").append("\":\"").append(Json.escape(this.relaunch.joinTarget)).append("\"}");
            }
            out.append('}');
        }
        out.append(",\"ops\":[");
        for (int i = 0; i < this.ops.size(); ++i) {
            Change change = this.ops.get(i);
            if (i > 0) {
                out.append(',');
            }
            out.append("{\"op\":\"").append(change.op.key()).append("\",\"file\":\"").append(Json.escape(change.file)).append("\"}");
        }
        return out.append("]}").toString();
    }

    public static boolean validName(String name) {
        if (name == null || name.isEmpty() || name.length() > 255 || name.trim().isEmpty()) {
            return false;
        }
        if (name.contains("/") || name.contains("\\") || name.contains("..") || name.contains(":")) {
            return false;
        }
        for (int i = 0; i < name.length(); ++i) {
            if (!Character.isISOControl(name.charAt(i))) continue;
            return false;
        }
        return !new File(name).isAbsolute();
    }

    public synchronized List<Change> ops() {
        return Collections.unmodifiableList(new ArrayList<Change>(this.ops));
    }

    public synchronized boolean isEmpty() {
        return this.ops.isEmpty();
    }

    public synchronized Relaunch relaunch() {
        return this.relaunch;
    }

    public synchronized void relaunch(Relaunch value) {
        this.relaunch = value;
    }

    public synchronized boolean setEnabled(String file, boolean on) {
        if (!ModChanges.validName(file) || !ModLibrary.isModFile(file)) {
            return false;
        }
        if (this.pending(file, Op.REMOVE)) {
            return true;
        }
        this.drop(file, Op.ENABLE);
        this.drop(file, Op.DISABLE);
        boolean disabledNow = ModChanges.disabledName(file);
        if (on == disabledNow) {
            this.ops.add(new Change(on ? Op.ENABLE : Op.DISABLE, file));
        }
        return true;
    }

    public synchronized boolean toggle(String file) {
        return this.setEnabled(file, !this.enabledAfter(file));
    }

    public synchronized boolean remove(String file) {
        if (!ModChanges.validName(file) || !ModLibrary.isModFile(file)) {
            return false;
        }
        this.drop(file, Op.ENABLE);
        this.drop(file, Op.DISABLE);
        if (!this.pending(file, Op.REMOVE)) {
            this.ops.add(new Change(Op.REMOVE, file));
        }
        return true;
    }

    public synchronized void cancel(String file) {
        this.drop(file, null);
    }

    public synchronized After after(String file) {
        if (this.pending(file, Op.REMOVE)) {
            return After.REMOVED;
        }
        if (this.pending(file, Op.ENABLE)) {
            return After.ENABLED;
        }
        return this.pending(file, Op.DISABLE) ? After.DISABLED : After.UNCHANGED;
    }

    public synchronized boolean enabledAfter(String file) {
        After after = this.after(file);
        return after == After.ENABLED || after == After.UNCHANGED && !ModChanges.disabledName(file);
    }

    public synchronized boolean changes(String file) {
        return this.after(file) != After.UNCHANGED;
    }

    private boolean pending(String file, Op op) {
        for (Change change : this.ops) {
            if (change.op != op || !change.file.equals(file)) continue;
            return true;
        }
        return false;
    }

    private void drop(String file, Op op) {
        Iterator<Change> it = this.ops.iterator();
        while (it.hasNext()) {
            Change change = it.next();
            if (!change.file.equals(file) || op != null && change.op != op) continue;
            it.remove();
        }
    }

    private static boolean disabledName(String file) {
        return file.toLowerCase(Locale.ROOT).endsWith(".disabled");
    }

    public static enum Op {
        ENABLE,
        DISABLE,
        REMOVE;


        String key() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }

    public static final class Change {
        public final Op op;
        public final String file;

        Change(Op op, String file) {
            this.op = op;
            this.file = file;
        }
    }

    public static final class Relaunch {
        public final long at;
        public final String joinType;
        public final String joinTarget;

        private Relaunch(long at, String joinType, String joinTarget) {
            this.at = at;
            this.joinType = joinType;
            this.joinTarget = joinTarget;
        }

        public static Relaunch plain(long at) {
            return new Relaunch(at, null, null);
        }

        public static Relaunch server(long at, String address) {
            return address == null || address.trim().isEmpty() ? Relaunch.plain(at) : new Relaunch(at, "server", address.trim());
        }

        public static Relaunch world(long at, String folder) {
            return folder == null || folder.trim().isEmpty() ? Relaunch.plain(at) : new Relaunch(at, "world", folder.trim());
        }
    }

    public static enum After {
        UNCHANGED,
        ENABLED,
        DISABLED,
        REMOVED;

    }
}

