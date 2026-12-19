/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.realtime;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.platform.ModLogger;
import net.millida.core.realtime.WebSocketClient;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class CentrifugoClient {
    public static final long MIN_BACKOFF_MILLIS = 1000L;
    public static final long MAX_BACKOFF_MILLIS = 60000L;
    public static final double JITTER = 1.0;
    public static final long FIRST_RECONNECT_SPREAD_MILLIS = 30000L;
    public static final long GRANT_REUSE_MARGIN_MILLIS = 120000L;
    public static final long UNAVAILABLE_RETRY_MILLIS = 600000L;
    public static final long REFRESH_RETRY_MILLIS = 30000L;
    static final int ALREADY_SUBSCRIBED = 105;
    static final int UNAUTHORIZED = 101;
    static final int PERMISSION_DENIED = 103;
    private static final Reply IGNORED = new Reply(){

        @Override
        public void answer(JsonValue message, JsonValue error) {
        }
    };
    private final Grants grants;
    private final Opener opener;
    private final Events events;
    private final ScheduledExecutorService executor;
    private final String version;
    private final Random random;
    private final ModLogger logger;
    private final long firstReconnectSpread;
    private final Object lock = new Object();
    private final Map<Integer, Reply> waiting = new HashMap<Integer, Reply>();
    private final Set<String> subscribed = Collections.newSetFromMap(new ConcurrentHashMap());
    private final Set<String> recovered = Collections.newSetFromMap(new ConcurrentHashMap());
    private final Set<String> asking = new HashSet<String>();
    private final Set<String> refused = new HashSet<String>();
    private Set<String> wanted = new LinkedHashSet<String>();
    private boolean running;
    private WebSocketClient socket;
    private int socketGeneration;
    private int generation;
    private volatile boolean connected;
    private int nextId;
    private int failures;
    private int adviceCode;
    private boolean stayAway;
    private ScheduledFuture<?> pendingConnect;
    private ScheduledFuture<?> pendingRefresh;
    private Grant lastGrant;

    public CentrifugoClient(Grants grants, Opener opener, Events events, ScheduledExecutorService executor, String version, Random random, ModLogger logger) {
        this(grants, opener, events, executor, version, random, logger, 30000L);
    }

    CentrifugoClient(Grants grants, Opener opener, Events events, ScheduledExecutorService executor, String version, Random random, ModLogger logger, long firstReconnectSpread) {
        this.firstReconnectSpread = firstReconnectSpread;
        this.grants = grants;
        this.opener = opener;
        this.events = events;
        this.executor = executor;
        this.version = version == null ? "" : version;
        this.random = random;
        this.logger = logger;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void start() {
        Object object = this.lock;
        synchronized (object) {
            if (this.running) {
                return;
            }
            this.running = true;
            this.scheduleConnect(0L);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void stop() {
        boolean was;
        WebSocketClient open;
        Object object = this.lock;
        synchronized (object) {
            this.running = false;
            CentrifugoClient.cancel(this.pendingConnect);
            CentrifugoClient.cancel(this.pendingRefresh);
            this.pendingConnect = null;
            this.pendingRefresh = null;
            open = this.socket;
            was = this.connected;
            this.forgetConnection();
        }
        if (open != null) {
            open.close(1000, "client stopped");
        }
        if (was) {
            this.events.disconnected();
        }
    }

    public boolean live() {
        return this.connected;
    }

    public boolean subscribed(String channel) {
        return this.connected && this.subscribed.contains(channel);
    }

    public boolean recovered(String channel) {
        return this.connected && this.recovered.contains(channel);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void want(Set<String> channels) {
        Object object = this.lock;
        synchronized (object) {
            if (this.wanted.equals(channels)) {
                return;
            }
            this.wanted = new LinkedHashSet<String>(channels);
        }
        this.later(new Runnable(){

            @Override
            public void run() {
                CentrifugoClient.this.reconcile();
            }
        });
    }

    static long backoff(int failures, double unit) {
        long base = Math.min(60000L, 1000L << Math.min(Math.max(failures, 0), 6));
        return Math.round((double)base * (0.0 + 2.0 * unit));
    }

    static long firstReconnect(long spread, double unit) {
        return Math.round((double)Math.max(0L, spread) * Math.max(0.0, Math.min(1.0, unit)));
    }

    static boolean reusable(Grant grant, long now) {
        return grant != null && grant.expiresAt - now > 120000L;
    }

    static long refreshDelay(long ttlMillis) {
        return Math.max(1000L, ttlMillis - Math.min(60000L, ttlMillis / 4L));
    }

    static boolean terminal(int code) {
        return code >= 3500 && code < 4000 || code >= 4500 && code < 5000;
    }

    private void scheduleConnect(long delay) {
        if (!this.running || this.pendingConnect != null && !this.pendingConnect.isDone()) {
            return;
        }
        try {
            this.pendingConnect = this.executor.schedule(new Runnable(){

                @Override
                public void run() {
                    CentrifugoClient.this.connectNow();
                }
            }, delay, TimeUnit.MILLISECONDS);
        }
        catch (RejectedExecutionException stopped) {
            this.running = false;
        }
    }

    private void retryLater() {
        this.scheduleConnect(CentrifugoClient.backoff(this.failures++, this.random.nextDouble()));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void connectNow() {
        int id;
        WebSocketClient opened;
        int issued;
        Grant grant;
        Grant kept;
        Object object = this.lock;
        synchronized (object) {
            this.pendingConnect = null;
            if (!this.running || this.socket != null) {
                return;
            }
        }
        Object object2 = this.lock;
        synchronized (object2) {
            kept = CentrifugoClient.reusable(this.lastGrant, System.currentTimeMillis()) ? this.lastGrant : null;
        }
        Grant grant2 = grant = kept != null ? kept : this.fetch();
        if (grant == null) {
            Object object3 = this.lock;
            synchronized (object3) {
                this.scheduleConnect(600000L);
            }
            return;
        }
        Object object4 = this.lock;
        synchronized (object4) {
            issued = ++this.generation;
        }
        try {
            opened = this.opener.open(grant.uri, this.listener(issued));
        }
        catch (IOException e) {
            this.logger.debug("FabiClient realtime: connect failed: " + e.getMessage());
            Object object5 = this.lock;
            synchronized (object5) {
                this.retryLater();
            }
            return;
        }
        Object object6 = this.lock;
        synchronized (object6) {
            if (!this.running || issued != this.generation) {
                id = -1;
            } else {
                if (!opened.open()) {
                    this.retryLater();
                    return;
                }
                this.socket = opened;
                this.socketGeneration = issued;
                this.lastGrant = grant;
                this.adviceCode = 0;
                this.stayAway = false;
                id = ++this.nextId;
                this.waiting.put(id, this.connectReply(issued));
            }
        }
        if (id < 0) {
            opened.close(1000, "client stopped");
            return;
        }
        opened.send("{\"id\":" + id + ",\"connect\":{\"token\":\"" + Json.escape(grant.token) + "\",\"name\":\"mod\",\"version\":\"" + Json.escape(this.version) + "\"}}");
    }

    private Grant fetch() {
        try {
            return this.grants.fetch();
        }
        catch (RuntimeException e) {
            this.logger.debug("FabiClient realtime: token request failed: " + e);
            return null;
        }
    }

    private WebSocketClient.Listener listener(final int issued) {
        return new WebSocketClient.Listener(){

            @Override
            public void message(String text) {
                CentrifugoClient.this.handle(issued, text);
            }

            @Override
            public void closed(int code, String reason) {
                CentrifugoClient.this.dropped(issued, code, reason);
            }
        };
    }

    private Reply connectReply(final int issued) {
        return new Reply(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void answer(JsonValue message, JsonValue error) {
                if (error.isObject()) {
                    int code = error.get("code").asInt(0);
                    CentrifugoClient.this.logger.info("FabiClient realtime: connect refused with code " + code);
                    Object object = CentrifugoClient.this.lock;
                    synchronized (object) {
                        CentrifugoClient.this.lastGrant = null;
                        CentrifugoClient.this.stayAway = code == 101 || code == 103;
                    }
                    CentrifugoClient.this.closeCurrent(issued, "connect refused");
                    return;
                }
                JsonValue result = message.get("connect");
                Object object = CentrifugoClient.this.lock;
                synchronized (object) {
                    if (CentrifugoClient.this.socket == null || issued != CentrifugoClient.this.socketGeneration) {
                        return;
                    }
                    CentrifugoClient.this.connected = true;
                    CentrifugoClient.this.failures = 0;
                    CentrifugoClient.this.scheduleRefresh(issued, result);
                }
                CentrifugoClient.this.logger.info("FabiClient realtime: connected");
                CentrifugoClient.this.events.connected();
                CentrifugoClient.this.reconcile();
            }
        };
    }

    private Reply refreshReply(final int issued) {
        return new Reply(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void answer(JsonValue message, JsonValue error) {
                if (error.isObject()) {
                    CentrifugoClient.this.closeCurrent(issued, "refresh refused");
                    return;
                }
                Object object = CentrifugoClient.this.lock;
                synchronized (object) {
                    if (CentrifugoClient.this.socket != null && issued == CentrifugoClient.this.socketGeneration) {
                        CentrifugoClient.this.scheduleRefresh(issued, message.get("refresh"));
                    }
                }
            }
        };
    }

    private Reply subscribeReply(final int issued, final String channel) {
        return new Reply(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void answer(JsonValue message, JsonValue error) {
                boolean unwanted;
                JsonValue result = message.get("subscribe");
                Iterator<JsonValue> iterator = (Iterator<JsonValue>)CentrifugoClient.this.lock;
                synchronized (iterator) {
                    if (issued != CentrifugoClient.this.socketGeneration) {
                        return;
                    }
                    CentrifugoClient.this.asking.remove(channel);
                    if (error.isObject() && error.get("code").asInt(0) != 105) {
                        CentrifugoClient.this.refused.add(channel);
                        CentrifugoClient.this.logger.debug("FabiClient realtime: subscription to " + channel + " refused");
                    } else {
                        CentrifugoClient.this.subscribed.add(channel);
                        if (result.get("recovered").asBoolean(false)) {
                            CentrifugoClient.this.recovered.add(channel);
                        }
                    }
                    unwanted = !CentrifugoClient.this.wanted.contains(channel);
                }
                if (!error.isObject() && CentrifugoClient.this.current(issued) != null) {
                    for (JsonValue publication : result.get("publications").items()) {
                        CentrifugoClient.this.events.publication(channel, publication.get("data"));
                    }
                }
                if (unwanted) {
                    CentrifugoClient.this.reconcile();
                }
            }
        };
    }

    private void scheduleRefresh(int issued, JsonValue result) {
        CentrifugoClient.cancel(this.pendingRefresh);
        this.pendingRefresh = null;
        long ttl = (long)result.get("ttl").asDouble(0.0);
        if (!result.get("expires").asBoolean(false) || ttl <= 0L) {
            return;
        }
        this.scheduleRefreshIn(issued, CentrifugoClient.refreshDelay(ttl * 1000L));
    }

    private void scheduleRefreshIn(final int issued, long delay) {
        try {
            this.pendingRefresh = this.executor.schedule(new Runnable(){

                @Override
                public void run() {
                    CentrifugoClient.this.refreshNow(issued);
                }
            }, delay, TimeUnit.MILLISECONDS);
        }
        catch (RejectedExecutionException stopped) {
            this.pendingRefresh = null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void refreshNow(int issued) {
        int id;
        WebSocketClient open;
        Object object = this.lock;
        synchronized (object) {
            this.pendingRefresh = null;
            if (!this.connected || issued != this.socketGeneration) {
                return;
            }
        }
        Grant grant = this.fetch();
        Object object2 = this.lock;
        synchronized (object2) {
            if (!this.connected || this.socket == null || issued != this.socketGeneration) {
                return;
            }
            if (grant == null) {
                this.scheduleRefreshIn(issued, 30000L);
                return;
            }
            open = this.socket;
            this.lastGrant = grant;
            id = ++this.nextId;
            this.waiting.put(id, this.refreshReply(issued));
        }
        open.send("{\"id\":" + id + ",\"refresh\":{\"token\":\"" + Json.escape(grant.token) + "\"}}");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void reconcile() {
        WebSocketClient open;
        StringBuilder commands = new StringBuilder();
        Object object = this.lock;
        synchronized (object) {
            int id;
            if (!this.connected || this.socket == null) {
                return;
            }
            open = this.socket;
            for (String channel : this.wanted) {
                if (this.subscribed.contains(channel) || this.asking.contains(channel) || this.refused.contains(channel)) continue;
                id = ++this.nextId;
                this.asking.add(channel);
                this.waiting.put(id, this.subscribeReply(this.socketGeneration, channel));
                CentrifugoClient.append(commands, "{\"id\":" + id + ",\"subscribe\":{\"channel\":\"" + Json.escape(channel) + "\"" + (channel.startsWith("cosm:") ? ",\"recover\":true" : "") + "}}");
            }
            for (String channel : new ArrayList<String>(this.subscribed)) {
                if (this.wanted.contains(channel)) continue;
                this.subscribed.remove(channel);
                this.recovered.remove(channel);
                id = ++this.nextId;
                this.waiting.put(id, IGNORED);
                CentrifugoClient.append(commands, "{\"id\":" + id + ",\"unsubscribe\":{\"channel\":\"" + Json.escape(channel) + "\"}}");
            }
        }
        if (commands.length() > 0) {
            open.send(commands.toString());
        }
    }

    private static void append(StringBuilder commands, String command) {
        if (commands.length() > 0) {
            commands.append('\n');
        }
        commands.append(command);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void handle(int issued, String text) {
        for (String line : text.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            JsonValue message = Json.parse(trimmed);
            if (!message.isObject()) {
                this.logger.debug("FabiClient realtime: unreadable message from the server, reconnecting");
                this.closeCurrent(issued, "unreadable message");
                return;
            }
            if (message.size() == 0) {
                WebSocketClient open = this.current(issued);
                if (open == null) continue;
                open.send("{}");
                continue;
            }
            int id = message.get("id").asInt(0);
            if (id > 0) {
                Reply reply;
                Object object = this.lock;
                synchronized (object) {
                    if (issued != this.socketGeneration) {
                        return;
                    }
                    reply = this.waiting.remove(id);
                }
                if (reply == null) continue;
                reply.answer(message, message.get("error"));
                continue;
            }
            JsonValue push = message.get("push");
            if (!push.isObject()) continue;
            this.push(issued, push);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void push(int issued, JsonValue push) {
        String channel = push.get("channel").asString(null);
        JsonValue publication = push.get("pub");
        if (publication.isObject()) {
            if (channel != null && this.current(issued) != null) {
                this.events.publication(channel, publication.get("data"));
            }
            return;
        }
        JsonValue disconnect = push.get("disconnect");
        if (disconnect.isObject()) {
            Object object = this.lock;
            synchronized (object) {
                if (issued == this.socketGeneration) {
                    this.adviceCode = disconnect.get("code").asInt(0);
                }
            }
            this.closeCurrent(issued, "server disconnect");
            return;
        }
        if (push.get("unsubscribe").isObject() && channel != null) {
            Object object = this.lock;
            synchronized (object) {
                if (issued == this.socketGeneration) {
                    this.subscribed.remove(channel);
                    this.recovered.remove(channel);
                    this.refused.add(channel);
                }
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private WebSocketClient current(int issued) {
        Object object = this.lock;
        synchronized (object) {
            return issued == this.socketGeneration ? this.socket : null;
        }
    }

    private void closeCurrent(int issued, String reason) {
        WebSocketClient open = this.current(issued);
        if (open != null) {
            open.close(1000, reason);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void dropped(int issued, int code, String reason) {
        boolean was;
        Object object = this.lock;
        synchronized (object) {
            if (this.socket == null || issued != this.socketGeneration) {
                return;
            }
            was = this.connected;
            int advice = this.adviceCode != 0 ? this.adviceCode : code;
            boolean wait = this.stayAway || CentrifugoClient.terminal(advice);
            this.forgetConnection();
            if (wait) {
                this.lastGrant = null;
                this.scheduleConnect(600000L);
            } else if (was) {
                this.scheduleConnect(CentrifugoClient.firstReconnect(this.firstReconnectSpread, this.random.nextDouble()));
            } else {
                this.retryLater();
            }
        }
        this.logger.info("FabiClient realtime: disconnected (" + code + (reason.isEmpty() ? "" : ", " + reason) + ")");
        if (was) {
            this.events.disconnected();
        }
    }

    private void forgetConnection() {
        this.socket = null;
        this.connected = false;
        this.waiting.clear();
        this.subscribed.clear();
        this.recovered.clear();
        this.asking.clear();
        this.refused.clear();
        CentrifugoClient.cancel(this.pendingRefresh);
        this.pendingRefresh = null;
    }

    private void later(Runnable task) {
        try {
            this.executor.execute(task);
        }
        catch (RejectedExecutionException rejectedExecutionException) {
            // empty catch block
        }
    }

    private static void cancel(ScheduledFuture<?> future) {
        if (future != null) {
            future.cancel(false);
        }
    }

    public static interface Events {
        public void connected();

        public void disconnected();

        public void publication(String var1, JsonValue var2);
    }

    public static final class Grant {
        public final URI uri;
        public final String token;
        public final long expiresAt;

        public Grant(URI uri, String token, long expiresAt) {
            this.uri = uri;
            this.token = token;
            this.expiresAt = expiresAt;
        }
    }

    public static interface Grants {
        public Grant fetch();
    }

    public static interface Opener {
        public WebSocketClient open(URI var1, WebSocketClient.Listener var2) throws IOException;
    }

    private static interface Reply {
        public void answer(JsonValue var1, JsonValue var2);
    }
}

