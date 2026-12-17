/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.music;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.music.Station;
import net.millida.core.music.Track;

public final class MusicCatalog {
    public static final MusicCatalog EMPTY = new MusicCatalog(Collections.emptyList());
    private final List<Station> stations;

    private MusicCatalog(List<Station> stations) {
        this.stations = Collections.unmodifiableList(stations);
    }

    public List<Station> stations() {
        return this.stations;
    }

    public Station station(String id) {
        for (Station station : this.stations) {
            if (!station.id.equals(id)) continue;
            return station;
        }
        return null;
    }

    public static MusicCatalog parse(String text) {
        ArrayList<Station> out = new ArrayList<Station>();
        try {
            JsonValue root = Json.parse(text);
            for (JsonValue each : root.get("stations").items()) {
                ArrayList<Track> tracks = new ArrayList<Track>();
                for (JsonValue item : each.get("tracks").items()) {
                    String file = item.get("file").asString("");
                    String id = item.get("id").asString("");
                    if (file.isEmpty() || id.isEmpty() || !MusicCatalog.safe(file)) continue;
                    tracks.add(new Track(id, item.get("title").asString(id), item.get("artist").asString(""), file, item.get("sec").asInt(0), item.get("license").asString(""), item.get("src").asString(""), item.get("sha").asString("")));
                }
                String id = each.get("id").asString("");
                if (id.isEmpty() || tracks.isEmpty()) continue;
                out.add(new Station(id, each.get("name").asString(id), each.get("icon").asString("music"), MusicCatalog.tint(each.get("tint").asString("")), tracks));
            }
        }
        catch (RuntimeException broken) {
            return EMPTY;
        }
        return new MusicCatalog(out);
    }

    static boolean safe(String file) {
        return !file.startsWith("/") && !file.contains("..") && !file.contains("\\") && !file.contains(":");
    }

    private static int tint(String hex) {
        try {
            return 0xFF000000 | Integer.parseInt(hex.startsWith("#") ? hex.substring(1) : hex, 16);
        }
        catch (NumberFormatException none) {
            return -10566067;
        }
    }
}

