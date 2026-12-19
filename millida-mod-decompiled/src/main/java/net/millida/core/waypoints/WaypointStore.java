/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.waypoints;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.millida.core.SettingsFile;
import net.millida.core.i18n.Lang;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.text.SafeText;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointScope;

public final class WaypointStore {
    public static final int VERSION = 1;
    public static final int MAX_SCOPES = 512;
    public static final int MAX_PER_SCOPE = 200;
    public static final int MAX_NAME = 32;
    public static final double MAX_HORIZONTAL = 3.0E7;
    public static final double MIN_Y = -4096.0;
    public static final double MAX_Y = 4096.0;
    static final long MAX_FILE_BYTES = 0x200000L;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private final Map<String, List<Waypoint>> scopes = new LinkedHashMap<String, List<Waypoint>>();

    public synchronized List<Waypoint> list(String scope) {
        List<Waypoint> marks = scope == null ? null : this.scopes.get(scope);
        return marks == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<Waypoint>(marks));
    }

    public synchronized Set<String> scopeKeys() {
        return Collections.unmodifiableSet(new HashSet<String>(this.scopes.keySet()));
    }

    public synchronized boolean add(String scope, Waypoint mark) {
        if (!WaypointScope.validKey(scope) || !WaypointStore.valid(mark)) {
            return false;
        }
        List<Waypoint> marks = this.scopes.get(scope);
        if (marks == null) {
            if (this.scopes.size() >= 512) {
                return false;
            }
            marks = new ArrayList<Waypoint>();
            this.scopes.put(scope, marks);
        }
        if (marks.size() >= 200 || WaypointStore.find(marks, mark.id) >= 0) {
            return false;
        }
        marks.add(mark);
        return true;
    }

    public synchronized boolean replace(String scope, Waypoint mark) {
        List<Waypoint> marks;
        List<Waypoint> list = marks = scope == null ? null : this.scopes.get(scope);
        if (marks == null || !WaypointStore.valid(mark)) {
            return false;
        }
        int at = WaypointStore.find(marks, mark.id);
        if (at < 0) {
            return false;
        }
        marks.set(at, mark);
        return true;
    }

    public synchronized Waypoint get(String scope, String id) {
        List<Waypoint> marks;
        List<Waypoint> list = marks = scope == null ? null : this.scopes.get(scope);
        if (marks == null) {
            return null;
        }
        int at = WaypointStore.find(marks, id);
        return at < 0 ? null : marks.get(at);
    }

    public synchronized boolean remove(String scope, String id) {
        List<Waypoint> marks;
        List<Waypoint> list = marks = scope == null ? null : this.scopes.get(scope);
        if (marks == null) {
            return false;
        }
        int at = WaypointStore.find(marks, id);
        if (at < 0) {
            return false;
        }
        marks.remove(at);
        if (marks.isEmpty()) {
            this.scopes.remove(scope);
        }
        return true;
    }

    public synchronized int trim(String scope, Waypoint.Kind kind, int keep) {
        List<Waypoint> marks;
        List<Waypoint> list = marks = scope == null ? null : this.scopes.get(scope);
        if (marks == null) {
            return 0;
        }
        int count = 0;
        for (Waypoint mark : marks) {
            if (mark.kind != kind) continue;
            ++count;
        }
        int drop = count - Math.max(0, keep);
        int dropped = 0;
        Iterator<Waypoint> it = marks.iterator();
        while (it.hasNext() && dropped < drop) {
            if (it.next().kind != kind) continue;
            it.remove();
            ++dropped;
        }
        if (marks.isEmpty()) {
            this.scopes.remove(scope);
        }
        return dropped;
    }

    public synchronized boolean has(String scope, Waypoint.Kind kind) {
        List<Waypoint> marks;
        List<Waypoint> list = marks = scope == null ? null : this.scopes.get(scope);
        if (marks != null) {
            for (Waypoint mark : marks) {
                if (mark.kind != kind) continue;
                return true;
            }
        }
        return false;
    }

    public synchronized String toJson() {
        StringBuilder out = new StringBuilder("{\"version\":").append(1).append(",\"scopes\":{");
        boolean firstScope = true;
        for (Map.Entry<String, List<Waypoint>> entry : this.scopes.entrySet()) {
            if (!firstScope) {
                out.append(',');
            }
            firstScope = false;
            out.append('\"').append(Json.escape(entry.getKey())).append("\":[");
            boolean first = true;
            for (Waypoint mark : entry.getValue()) {
                if (!first) {
                    out.append(',');
                }
                first = false;
                out.append("{\"id\":\"").append(Json.escape(mark.id)).append("\",\"name\":\"").append(Json.escape(mark.name)).append("\",\"x\":").append(WaypointStore.number(mark.x)).append(",\"y\":").append(WaypointStore.number(mark.y)).append(",\"z\":").append(WaypointStore.number(mark.z)).append(",\"color\":").append(mark.color & 0xFFFFFF).append(",\"kind\":\"").append(mark.kind.id()).append("\",\"at\":").append(mark.createdAt).append(",\"visible\":").append(mark.visible).append('}');
            }
            out.append(']');
        }
        return out.append("}}").toString();
    }

    public static WaypointStore fromJson(String text) {
        WaypointStore store = new WaypointStore();
        JsonValue root = Json.parse(text);
        JsonValue scopes = root.get("scopes");
        if (!root.isObject() || !scopes.isObject()) {
            return store;
        }
        for (String key : scopes.keys()) {
            if (store.scopes.size() >= 512) break;
            JsonValue list = scopes.get(key);
            if (!WaypointScope.validKey(key) || !list.isArray()) continue;
            for (JsonValue raw : list.items()) {
                Waypoint mark = WaypointStore.read(raw);
                if (mark == null) continue;
                store.add(key, mark);
            }
        }
        return store;
    }

    static Waypoint read(JsonValue raw) {
        double z;
        double y;
        if (!raw.isObject()) {
            return null;
        }
        String id = raw.get("id").asString(null);
        if (id == null || !id.matches("[A-Za-z0-9]{1,24}")) {
            return null;
        }
        double x = raw.get("x").asDouble(Double.NaN);
        if (!WaypointStore.inside(x, y = raw.get("y").asDouble(Double.NaN), z = raw.get("z").asDouble(Double.NaN))) {
            return null;
        }
        Waypoint.Kind kind = Waypoint.Kind.parse(raw.get("kind").asString(null));
        String name = WaypointStore.name(raw.get("name").asString(null), kind);
        long at = (long)raw.get("at").asDouble(0.0);
        return new Waypoint(id, name, x, y, z, raw.get("color").asInt(0xFFFFFF), kind, Math.max(0L, at), raw.get("visible").asBoolean(true));
    }

    public static String name(String raw, Waypoint.Kind kind) {
        String clean = SafeText.clean(raw, 32);
        if (!clean.isEmpty()) {
            return clean;
        }
        if (kind == Waypoint.Kind.DEATH) {
            return Lang.tr("waypoints.death");
        }
        return kind == Waypoint.Kind.SPAWN ? Lang.tr("waypoints.spawn") : Lang.tr("waypoints.default");
    }

    public static boolean inside(double x, double y, double z) {
        return !Double.isNaN(x) && !Double.isNaN(y) && !Double.isNaN(z) && Math.abs(x) <= 3.0E7 && Math.abs(z) <= 3.0E7 && y >= -4096.0 && y <= 4096.0;
    }

    static boolean valid(Waypoint mark) {
        return mark != null && mark.id != null && mark.id.matches("[A-Za-z0-9]{1,24}") && mark.name != null && !mark.name.isEmpty() && SafeText.length(mark.name) <= 32 && WaypointStore.inside(mark.x, mark.y, mark.z);
    }

    public static WaypointStore load(Path file) {
        try {
            if (file == null || !Files.isRegularFile(file, new LinkOption[0]) || Files.size(file) > 0x200000L) {
                return new WaypointStore();
            }
            return WaypointStore.fromJson(new String(Files.readAllBytes(file), UTF8));
        }
        catch (IOException unreadable) {
            System.err.println("FabiClient: waypoints file unreadable, starting empty: " + unreadable);
            return new WaypointStore();
        }
    }

    public boolean save(Path file) {
        return file != null && SettingsFile.writeAtomically(file, this.toJson(), "waypoints");
    }

    private static int find(List<Waypoint> marks, String id) {
        for (int i = 0; i < marks.size(); ++i) {
            if (!marks.get((int)i).id.equals(id)) continue;
            return i;
        }
        return -1;
    }

    private static String number(double value) {
        double rounded = (double)Math.round(value * 100.0) / 100.0;
        return rounded == Math.rint(rounded) ? Long.toString((long)rounded) : Double.toString(rounded);
    }
}

