/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.music;

import java.util.Collections;
import java.util.List;
import net.millida.core.music.Track;

public final class Station {
    public final String id;
    public final String name;
    public final String icon;
    public final int tint;
    public final List<Track> tracks;

    public Station(String id, String name, String icon, int tint, List<Track> tracks) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.tint = tint;
        this.tracks = Collections.unmodifiableList(tracks);
    }

    public long totalSeconds() {
        long sum = 0L;
        for (Track track : this.tracks) {
            sum += (long)track.seconds;
        }
        return sum;
    }
}

