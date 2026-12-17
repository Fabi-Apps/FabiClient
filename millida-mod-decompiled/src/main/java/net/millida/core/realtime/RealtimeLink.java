/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.realtime;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import net.millida.core.cache.TimedCache;
import net.millida.core.json.JsonValue;
import net.millida.core.realtime.CentrifugoClient;

public final class RealtimeLink
implements CentrifugoClient.Events {
    public static final long GRACE_MILLIS = 60000L;
    public static final long GRACE_SPREAD_MILLIS = 60000L;
    public static final long WATCH_INTERVAL_MILLIS = 1000L;
    public static final int MAX_WATCHED = 128;
    public static final String COSMETIC_PREFIX = "cosm:";
    public static final String PERSONAL_PREFIX = "personal:";
    private final Consumer consumer;
    private final TimedCache.Clock clock;
    private final long graceMillis;
    private final Queue<Runnable> inbox = new ConcurrentLinkedQueue<Runnable>();
    private final List<Extension> extensions = new CopyOnWriteArrayList<Extension>();
    private volatile CentrifugoClient client;
    private volatile boolean connected;
    private volatile long lostAt;
    private long nextWatch;

    public RealtimeLink(Consumer consumer, TimedCache.Clock clock) {
        this(consumer, clock, 0.0);
    }

    public RealtimeLink(Consumer consumer, TimedCache.Clock clock, double graceShare) {
        this.consumer = consumer;
        this.clock = clock;
        this.graceMillis = 60000L + Math.round(60000.0 * Math.max(0.0, Math.min(1.0, graceShare)));
    }

    public void attach(CentrifugoClient value) {
        this.client = value;
    }

    public void extend(Extension extension) {
        if (extension != null) {
            this.extensions.add(extension);
        }
    }

    public boolean attached() {
        return this.client != null;
    }

    public void start() {
        CentrifugoClient current = this.client;
        if (current != null) {
            current.start();
        }
    }

    public void stop() {
        CentrifugoClient current = this.client;
        if (current != null) {
            current.stop();
        }
    }

    public boolean live(long now) {
        if (this.connected) {
            return true;
        }
        long lost = this.lostAt;
        return lost > 0L && now - lost < this.graceMillis;
    }

    public boolean covers(UUID player) {
        CentrifugoClient current = this.client;
        return player != null && current != null && current.subscribed(RealtimeLink.channel(player));
    }

    public boolean recovered(UUID player) {
        CentrifugoClient current = this.client;
        return player != null && current != null && current.recovered(RealtimeLink.channel(player));
    }

    public static String channel(UUID player) {
        return COSMETIC_PREFIX + player.toString().toLowerCase(Locale.ROOT);
    }

    @Override
    public void connected() {
        this.connected = true;
        this.lostAt = 0L;
        this.inbox.add(new Runnable(){

            @Override
            public void run() {
                RealtimeLink.this.consumer.caughtUp();
                for (Extension extension : RealtimeLink.this.extensions) {
                    extension.caughtUp();
                }
            }
        });
    }

    @Override
    public void disconnected() {
        this.lostAt = Math.max(1L, this.clock.millis());
        this.connected = false;
    }

    @Override
    public void publication(String channel, final JsonValue data) {
        final long receivedAt = this.clock.millis();
        final String type = data.get("t").asString(null);
        if (channel.startsWith(PERSONAL_PREFIX)) {
            if ("duo".equals(type)) {
                this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        RealtimeLink.this.consumer.duo(data, receivedAt);
                    }
                });
            } else if (type == null || "account".equals(type)) {
                this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        RealtimeLink.this.consumer.account();
                    }
                });
            } else {
                this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        for (Extension extension : RealtimeLink.this.extensions) {
                            extension.personal(type, data);
                        }
                    }
                });
            }
            return;
        }
        if (!channel.startsWith(COSMETIC_PREFIX)) {
            final String own = channel;
            this.inbox.add(new Runnable(){

                @Override
                public void run() {
                    for (Extension extension : RealtimeLink.this.extensions) {
                        extension.publication(own, data);
                    }
                }
            });
            return;
        }
        final UUID player = RealtimeLink.uuid(channel.substring(COSMETIC_PREFIX.length()));
        if (player == null) {
            return;
        }
        if ("duo".equals(type)) {
            this.inbox.add(new Runnable(){

                @Override
                public void run() {
                    RealtimeLink.this.consumer.duo(data, receivedAt);
                }
            });
        } else if (type == null || "equip".equals(type)) {
            this.inbox.add(new Runnable(){

                @Override
                public void run() {
                    RealtimeLink.this.consumer.equip(player, data);
                }
            });
        }
    }

    public void tick(long now) {
        Runnable next;
        while ((next = this.inbox.poll()) != null) {
            next.run();
        }
        CentrifugoClient current = this.client;
        if (current == null || now < this.nextWatch) {
            return;
        }
        this.nextWatch = now + 1000L;
        LinkedHashSet<String> channels = new LinkedHashSet<String>();
        for (UUID player : this.consumer.watched(now, 128)) {
            channels.add(RealtimeLink.channel(player));
        }
        for (Extension extension : this.extensions) {
            channels.addAll(extension.channels(now));
        }
        current.want(channels);
    }

    static UUID uuid(String raw) {
        if (raw == null || raw.length() != 36) {
            return null;
        }
        try {
            return UUID.fromString(raw);
        }
        catch (IllegalArgumentException malformed) {
            return null;
        }
    }

    public static interface Consumer {
        public void account();

        public void duo(JsonValue var1, long var2);

        public void equip(UUID var1, JsonValue var2);

        public void caughtUp();

        public List<UUID> watched(long var1, int var3);
    }

    public static interface Extension {
        public Set<String> channels(long var1);

        public void publication(String var1, JsonValue var2);

        public void personal(String var1, JsonValue var2);

        public void caughtUp();
    }
}

