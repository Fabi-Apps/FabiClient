/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.regex.Pattern;
import net.millida.core.SettingsFile;
import net.millida.core.hud.view.HubWindow;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class HubStore {
    public static final String FILE_NAME = "millida-hub.json";
    static final int MAX_NOTES = 100;
    static final int MAX_TITLE = 60;
    static final int MAX_BODY = 4000;
    static final int MAX_SERVER = 80;
    static final int MAX_WINDOWS = 64;
    static final long MAX_FILE_BYTES = 0x100000L;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,40}");
    private static volatile HubStore current = new HubStore(null, null);
    private final Path file;
    private final Executor io;
    private final Map<String, HubWindow> windows = new LinkedHashMap<String, HubWindow>();
    private final List<Note> notes = new ArrayList<Note>();
    private final Object fileLock = new Object();
    private long counter;

    HubStore(Path file, Executor io) {
        this.file = file;
        this.io = io;
    }

    public static void start(Path configDir, Executor io) {
        Path file = configDir == null ? null : configDir.resolve(FILE_NAME);
        HubStore store = new HubStore(file, io);
        store.parse(HubStore.read(file));
        current = store;
    }

    static HubStore get() {
        return current;
    }

    synchronized HubWindow window(String id) {
        HubWindow window = this.windows.get(id);
        if (window == null) {
            window = new HubWindow(id);
            this.windows.put(id, window);
        }
        return window;
    }

    synchronized Collection<HubWindow> windows() {
        return new ArrayList<HubWindow>(this.windows.values());
    }

    synchronized List<Note> notes() {
        return new ArrayList<Note>(this.notes);
    }

    synchronized Note addNote(String server, long now) {
        if (this.notes.size() >= 100) {
            return null;
        }
        Note note = new Note("n" + Long.toString(now, 36) + this.counter++ % 1000L, "", "", now, server);
        this.notes.add(0, note);
        return note;
    }

    synchronized void removeNote(String id) {
        for (int i = 0; i < this.notes.size(); ++i) {
            if (!this.notes.get((int)i).id.equals(id)) continue;
            this.notes.remove(i);
            return;
        }
    }

    synchronized Note note(String id) {
        for (Note note : this.notes) {
            if (!note.id.equals(id)) continue;
            return note;
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void save() {
        String text;
        HubStore hubStore = this;
        synchronized (hubStore) {
            text = this.toJson();
        }
        if (this.file == null) {
            return;
        }
        Runnable write = new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                Object object = HubStore.this.fileLock;
                synchronized (object) {
                    SettingsFile.writeAtomically(HubStore.this.file, text, "hub windows and notes");
                }
            }
        };
        if (this.io == null) {
            write.run();
        } else {
            this.io.execute(write);
        }
    }

    synchronized String toJson() {
        StringBuilder out = new StringBuilder("{\"version\":1,\"windows\":{");
        int i = 0;
        for (HubWindow window : this.windows.values()) {
            out.append(i++ == 0 ? "" : ",").append('\"').append(HubWindow.key(window.id)).append("\":");
            window.write(out);
        }
        out.append("},\"notes\":[");
        i = 0;
        for (Note note : this.notes) {
            out.append(i++ == 0 ? "" : ",").append("{\"id\":\"").append(Json.escape(note.id)).append("\",\"title\":\"").append(Json.escape(note.title)).append("\",\"body\":\"").append(Json.escape(note.body)).append("\",\"at\":").append(note.at).append(",\"server\":\"").append(Json.escape(note.server)).append("\"}");
        }
        return out.append("]}").toString();
    }

    synchronized void parse(String text) {
        JsonValue list;
        this.windows.clear();
        this.notes.clear();
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        JsonValue root = Json.parse(text);
        JsonValue stored = root.get("windows");
        if (stored.isObject()) {
            for (String id : stored.keys()) {
                if (this.windows.size() >= 64 || !ID.matcher(id).matches()) continue;
                this.windows.put(id, HubWindow.read(id, stored.get(id)));
            }
        }
        if ((list = root.get("notes")).isArray()) {
            for (JsonValue each : list.items()) {
                String id = each.get("id").asString(null);
                if (this.notes.size() >= 100 || id == null || !ID.matcher(id).matches() || this.note(id) != null) continue;
                this.notes.add(new Note(id, each.get("title").asString(""), each.get("body").asString(""), (long)each.get("at").asDouble(0.0), each.get("server").asString("")));
            }
        }
    }

    static String clip(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max);
    }

    private static String read(Path file) {
        try {
            if (file == null || !Files.isRegularFile(file, new LinkOption[0]) || Files.size(file) > 0x100000L) {
                return null;
            }
            return new String(Files.readAllBytes(file), UTF8);
        }
        catch (IOException unreadable) {
            System.err.println("FabiClient: hub file unreadable, windows and notes start empty: " + unreadable);
            return null;
        }
    }

    static final class Note {
        final String id;
        String title;
        String body;
        long at;
        String server;

        Note(String id, String title, String body, long at, String server) {
            this.id = id;
            this.title = HubStore.clip(title, 60);
            this.body = HubStore.clip(body, 4000);
            this.at = at;
            this.server = HubStore.clip(server, 80);
        }
    }
}

