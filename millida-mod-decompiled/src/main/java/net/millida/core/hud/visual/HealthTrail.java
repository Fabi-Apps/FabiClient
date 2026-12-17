/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.millida.core.hud.visual.HealthColor;

public final class HealthTrail {
    public static final long HOLD_MILLIS = 350L;
    public static final long DRAIN_MILLIS = 450L;
    public static final long FORGET_MILLIS = 3000L;
    private final Map<Integer, Track> tracks = new HashMap<Integer, Track>();
    private long sweptAt;

    public float chip(int id, float fraction, long now) {
        float f = HealthColor.clamp(fraction);
        Track track = this.tracks.get(id);
        if (track == null || now - track.seen > 3000L) {
            track = new Track();
            track.chip = f;
            track.last = f;
            track.seen = now;
            this.tracks.put(id, track);
        }
        long elapsed = Math.min(100L, Math.max(0L, now - track.seen));
        track.seen = now;
        if (f < track.last - 1.0E-4f) {
            track.chip = Math.max(track.chip, track.last);
            track.holdUntil = now + 350L;
        }
        track.last = f;
        if (f >= track.chip) {
            track.chip = f;
        } else if (now >= track.holdUntil) {
            track.chip = Math.max(f, track.chip - (float)elapsed / 450.0f);
        }
        return track.chip;
    }

    public void sweep(long now) {
        if (now - this.sweptAt < 3000L) {
            return;
        }
        this.sweptAt = now;
        Iterator<Map.Entry<Integer, Track>> each = this.tracks.entrySet().iterator();
        while (each.hasNext()) {
            if (now - each.next().getValue().seen <= 3000L) continue;
            each.remove();
        }
    }

    public int size() {
        return this.tracks.size();
    }

    public void clear() {
        this.tracks.clear();
    }

    private static final class Track {
        float chip;
        float last;
        long holdUntil;
        long seen;

        private Track() {
        }
    }
}

