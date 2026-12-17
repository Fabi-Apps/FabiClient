/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.moments;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;

public final class SessionLog {
    public static final String SINGLEPLAYER = "";
    static final long TICK_CAP_MS = 1000L;
    static final long FRIENDS_EVERY_MS = 30000L;
    static final double MAX_STEP = 10.0;
    static final int MAX_PHOTOS = 32;
    private static final SessionLog CLIENT = new SessionLog();
    private long startedAt = Long.MIN_VALUE;
    private long playedMs;
    private long lastAt = Long.MIN_VALUE;
    private final Map<String, Long> servers = new HashMap<String, Long>();
    private final Map<String, Long> friends = new HashMap<String, Long>();
    private final List<File> photos = new ArrayList<File>();
    private int deaths;
    private double distance;
    private boolean alive = true;
    private boolean placed;
    private double lastX;
    private double lastZ;
    private long friendsAt = Long.MIN_VALUE;
    private long changedAt;

    public static SessionLog client() {
        return CLIENT;
    }

    public synchronized void observe(HudSnapshot game, long now) {
        boolean dead;
        double dz;
        double dx;
        double moved;
        if (!game.inWorld) {
            this.lastAt = Long.MIN_VALUE;
            this.placed = false;
            return;
        }
        if (this.startedAt == Long.MIN_VALUE) {
            this.startedAt = now;
        }
        long step = this.lastAt == Long.MIN_VALUE ? 0L : Math.max(0L, Math.min(1000L, now - this.lastAt));
        this.lastAt = now;
        this.playedMs += step;
        String place = game.server == null ? SINGLEPLAYER : game.server.trim().toLowerCase(Locale.ROOT);
        SessionLog.add(this.servers, place, step);
        if (this.placed && (moved = Math.sqrt((dx = game.x - this.lastX) * dx + (dz = game.z - this.lastZ) * dz)) < 10.0) {
            this.distance += moved;
        }
        this.lastX = game.x;
        this.lastZ = game.z;
        this.placed = true;
        boolean bl = dead = game.health > -0.5f && game.health <= 0.0f;
        if (this.alive && dead) {
            ++this.deaths;
        }
        boolean bl2 = this.alive = !dead;
        if (game.server != null && (this.friendsAt == Long.MIN_VALUE || now - this.friendsAt >= 30000L)) {
            long share = this.friendsAt == Long.MIN_VALUE ? 0L : Math.min(60000L, now - this.friendsAt);
            this.friendsAt = now;
            this.countFriends(game.server, share);
        }
        this.changedAt = now;
    }

    private void countFriends(String server, long share) {
        FriendsFeed feed;
        HudHooks.Sources sources = HudHooks.sources();
        FriendsFeed friendsFeed = feed = sources == null ? null : sources.friends();
        if (feed == null || share <= 0L) {
            return;
        }
        for (FriendsCodec.Friend friend : feed.friends()) {
            String name;
            if (!friend.playing || !SessionLog.sameServer(friend.serverName, server) || (name = friend.displayName != null && !friend.displayName.trim().isEmpty() ? friend.displayName : friend.nickname) == null || name.trim().isEmpty()) continue;
            SessionLog.add(this.friends, name.trim(), share);
        }
    }

    static boolean sameServer(String friendServer, String server) {
        String a = SessionLog.host(friendServer);
        String b = SessionLog.host(server);
        if (a.isEmpty() || b.isEmpty()) {
            return false;
        }
        return a.equals(b) || a.contains(b) || b.contains(a);
    }

    static String host(String address) {
        int dot;
        if (address == null) {
            return SINGLEPLAYER;
        }
        String value = address.trim().toLowerCase(Locale.ROOT);
        int port = value.lastIndexOf(58);
        if (port > 0) {
            value = value.substring(0, port);
        }
        for (String prefix : new String[]{"mc.", "play.", "join.", "www."}) {
            if (!value.startsWith(prefix)) continue;
            value = value.substring(prefix.length());
            break;
        }
        return (dot = value.indexOf(46)) > 0 ? value.substring(0, dot) : value;
    }

    private static void add(Map<String, Long> map, String key, long amount) {
        Long known = map.get(key);
        map.put(key, (known == null ? 0L : known) + amount);
    }

    private static String top(Map<String, Long> map) {
        String best = null;
        long most = 0L;
        for (Map.Entry<String, Long> entry : map.entrySet()) {
            if (entry.getValue() <= most) continue;
            most = entry.getValue();
            best = entry.getKey();
        }
        return best;
    }

    public synchronized void photo(File file) {
        if (file == null) {
            return;
        }
        this.photos.add(file);
        while (this.photos.size() > 32) {
            this.photos.remove(0);
        }
    }

    public synchronized long changedAt() {
        return this.changedAt;
    }

    public synchronized Summary summary() {
        return new Summary(this.startedAt, this.playedMs, SessionLog.top(this.servers), SessionLog.top(this.friends), this.deaths, this.distance, Collections.unmodifiableList(new ArrayList<File>(this.photos)));
    }

    public static final class Summary {
        public final long startedAt;
        public final long playedMs;
        public final String server;
        public final String friend;
        public final int deaths;
        public final double distance;
        public final List<File> photos;

        Summary(long startedAt, long playedMs, String server, String friend, int deaths, double distance, List<File> photos) {
            this.startedAt = startedAt;
            this.playedMs = playedMs;
            this.server = server;
            this.friend = friend;
            this.deaths = deaths;
            this.distance = distance;
            this.photos = photos;
        }
    }
}

