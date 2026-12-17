/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.ping;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.party.PartyCodec;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointService;

public final class Pings {
    public static final int MAX_ACTIVE = 6;
    public static final long MIN_GAP_MS = 350L;
    static final String ID_PREFIX = "ping-";
    private static final Pings CLIENT = new Pings();
    private final List<Ping> pings = new ArrayList<Ping>();
    private long lifeMs = 8000L;
    private boolean sharing = true;
    private long lastAt = Long.MIN_VALUE;
    private int counter;

    public static Pings client() {
        return CLIENT;
    }

    public synchronized void configure(long life, boolean share) {
        this.lifeMs = Math.max(1000L, life);
        this.sharing = share;
    }

    public synchronized long life() {
        return this.lifeMs;
    }

    public synchronized Ping add(String scope, double x, double y, double z, int color, long now) {
        if (scope == null || Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z)) {
            return null;
        }
        if (this.lastAt != Long.MIN_VALUE && now >= this.lastAt && now - this.lastAt < 350L) {
            return null;
        }
        this.expire(now);
        while (this.pings.size() >= 6) {
            this.pings.remove(0);
        }
        this.lastAt = now;
        Ping ping = new Ping(ID_PREFIX + ++this.counter % 100000, scope, x, y, z, color, now);
        this.pings.add(ping);
        return ping;
    }

    public synchronized List<Ping> active(String scope, long now) {
        this.expire(now);
        ArrayList<Ping> out = new ArrayList<Ping>();
        for (Ping ping : this.pings) {
            if (!ping.scope.equals(scope)) continue;
            out.add(ping);
        }
        return out;
    }

    public synchronized List<Waypoint> marks(String scope, String name, long now) {
        List<Ping> live = this.active(scope, now);
        if (live.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<Waypoint> out = new ArrayList<Waypoint>(live.size());
        for (Ping ping : live) {
            out.add(new Waypoint(ping.id, name, ping.x, ping.y, ping.z, ping.color, Waypoint.Kind.MANUAL, ping.at, true));
        }
        return out;
    }

    public synchronized List<PartyCodec.Mark> shared(String place, String name, long now) {
        if (!this.sharing || place == null) {
            return Collections.emptyList();
        }
        this.expire(now);
        ArrayList<PartyCodec.Mark> out = new ArrayList<PartyCodec.Mark>();
        for (Ping ping : this.pings) {
            if (!place.equals(WaypointService.place(ping.scope))) continue;
            out.add(new PartyCodec.Mark(ping.id, name, ping.x, ping.y, ping.z, ping.color, WaypointService.dimension(ping.scope)));
        }
        return out;
    }

    public synchronized void clear() {
        this.pings.clear();
        this.lastAt = Long.MIN_VALUE;
    }

    private void expire(long now) {
        for (int i = this.pings.size() - 1; i >= 0; --i) {
            long age = now - this.pings.get((int)i).at;
            if (age <= this.lifeMs && age >= -this.lifeMs) continue;
            this.pings.remove(i);
        }
    }

    public static final class Ping {
        public final String id;
        public final String scope;
        public final double x;
        public final double y;
        public final double z;
        public final int color;
        public final long at;

        Ping(String id, String scope, double x, double y, double z, int color, long at) {
            this.id = id;
            this.scope = scope;
            this.x = x;
            this.y = y;
            this.z = z;
            this.color = color | 0xFF000000;
            this.at = at;
        }

        public float age(long now, long lifeMs) {
            return lifeMs <= 0L ? 1.0f : Math.max(0.0f, Math.min(1.0f, (float)(now - this.at) / (float)lifeMs));
        }
    }
}

