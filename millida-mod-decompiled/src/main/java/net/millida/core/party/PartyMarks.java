/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.party;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;
import net.millida.core.SettingsFile;
import net.millida.core.hud.visual.ping.Pings;
import net.millida.core.i18n.Lang;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.party.PartyCodec;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointScope;
import net.millida.core.waypoints.WaypointService;

public final class PartyMarks {
    public static final String FILE_NAME = "millida-party-marks.json";
    static final int MAX_ENTRIES = 512;
    static final long MAX_FILE_BYTES = 262144L;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final Pattern MARK_ID = Pattern.compile("[A-Za-z0-9_-]{1,40}");
    private final Path file;
    private final Executor io;
    private final Set<String> shared = new LinkedHashSet<String>();
    private final Object fileLock = new Object();
    private volatile long version;

    PartyMarks(Path file, Executor io, Set<String> loaded) {
        this.file = file;
        this.io = io;
        this.shared.addAll(loaded);
    }

    public static PartyMarks load(Path file, Executor io) {
        return new PartyMarks(file, io, PartyMarks.read(file));
    }

    public long version() {
        return this.version;
    }

    public synchronized boolean shared(String scope, String markId) {
        return this.shared.contains(PartyMarks.entry(scope, markId));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void share(String scope, String markId, boolean on) {
        String json;
        if (!WaypointScope.validKey(scope) || markId == null || !MARK_ID.matcher(markId).matches()) {
            return;
        }
        PartyMarks partyMarks = this;
        synchronized (partyMarks) {
            boolean changed;
            boolean bl = on ? this.shared.size() < 512 && this.shared.add(PartyMarks.entry(scope, markId)) : (changed = this.shared.remove(PartyMarks.entry(scope, markId)));
            if (!changed) {
                return;
            }
            ++this.version;
            json = this.toJson();
        }
        if (this.file == null || this.io == null) {
            return;
        }
        this.io.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                Object object = PartyMarks.this.fileLock;
                synchronized (object) {
                    SettingsFile.writeAtomically(PartyMarks.this.file, json, "party marks");
                }
            }
        });
    }

    public List<PartyCodec.Mark> current(WaypointService service) {
        String scope;
        String string = scope = service == null ? null : service.scope();
        if (scope == null || !scope.startsWith("server:")) {
            return Collections.emptyList();
        }
        String place = WaypointService.place(scope);
        ArrayList<PartyCodec.Mark> out = new ArrayList<PartyCodec.Mark>();
        for (String key : service.scopes()) {
            if (!place.equals(WaypointService.place(key))) continue;
            for (Waypoint mark : service.list(key)) {
                if (out.size() >= 32) {
                    return out;
                }
                if (!this.shared(key, mark.id)) continue;
                out.add(new PartyCodec.Mark(mark.id, mark.name, mark.x, mark.y, mark.z, mark.color, WaypointService.dimension(key)));
            }
        }
        for (PartyCodec.Mark ping : PartyMarks.pings(place)) {
            if (out.size() >= 32) break;
            out.add(ping);
        }
        return out;
    }

    private static List<PartyCodec.Mark> pings(String place) {
        return Pings.client().shared(place, Lang.or("ping.name", "\u041c\u0435\u0442\u043a\u0430"), System.currentTimeMillis());
    }

    private static String entry(String scope, String markId) {
        return scope + "\n" + markId;
    }

    private String toJson() {
        StringBuilder out = new StringBuilder("{\"version\":1,\"shared\":[");
        int i = 0;
        for (String each : this.shared) {
            int cut = each.indexOf(10);
            out.append(i++ == 0 ? "" : ",").append("{\"scope\":\"").append(Json.escape(each.substring(0, cut))).append("\",\"id\":\"").append(Json.escape(each.substring(cut + 1))).append("\"}");
        }
        return out.append("]}").toString();
    }

    static Set<String> parse(String text) {
        LinkedHashSet<String> out = new LinkedHashSet<String>();
        JsonValue list = Json.parse(text).get("shared");
        if (!list.isArray()) {
            return out;
        }
        for (JsonValue each : list.items()) {
            String scope = each.get("scope").asString(null);
            String id = each.get("id").asString(null);
            if (out.size() >= 512 || !WaypointScope.validKey(scope) || id == null || !MARK_ID.matcher(id).matches()) continue;
            out.add(PartyMarks.entry(scope, id));
        }
        return out;
    }

    private static Set<String> read(Path file) {
        try {
            if (file == null || !Files.isRegularFile(file, new LinkOption[0]) || Files.size(file) > 262144L) {
                return Collections.emptySet();
            }
            return PartyMarks.parse(new String(Files.readAllBytes(file), UTF8));
        }
        catch (IOException unreadable) {
            System.err.println("Millida: party marks file unreadable, sharing none: " + unreadable);
            return Collections.emptySet();
        }
    }
}

