/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.millida.core.cache.TimedCache;
import net.millida.core.hud.media.MediaOrigin;
import net.millida.core.hud.media.MediaSource;
import net.millida.core.hud.media.MediaState;
import net.millida.core.hud.media.PerfReport;
import net.millida.core.hud.media.Rewind;
import net.millida.core.hud.media.TrackHold;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.realtime.WebSocketClient;

public final class LauncherMedia
implements MediaSource {
    public static final String PORT_ENV = "MILLIDA_MEDIA_PORT";
    public static final String KEY_ENV = "MILLIDA_MEDIA_KEY";
    static final int READ_TIMEOUT_MILLIS = 15000;
    static final long FIRST_RETRY_MILLIS = 1000L;
    static final long MAX_RETRY_MILLIS = 5000L;
    static final int MAX_COVERS = 8;
    static final int MAX_TEXT = 128;
    static final int MAX_KEY = 64;
    static final int MAX_ORIGINS = 8;
    static final long VOLUME_HOLD_MILLIS = 1500L;
    private final Opener opener;
    private final TimedCache.Clock clock;
    private final Executor sender;
    private final Sleeper sleeper;
    private final Map<String, Cover> covers = new LinkedHashMap<String, Cover>(16, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Cover> eldest) {
            return this.size() > 8;
        }
    };
    private final TrackHold hold = new TrackHold();
    private final Rewind.Control rewind = new Rewind.Control(){

        @Override
        public void rewind(String action) {
            LauncherMedia.this.send("{\"type\":\"command\",\"command\":\"rewind\",\"action\":\"" + action + "\"}");
        }

        @Override
        public void reveal(String clip) {
            LauncherMedia.this.send("{\"type\":\"command\",\"command\":\"rewind\",\"action\":\"reveal\",\"name\":\"" + Json.escape(clip) + "\"}");
        }
    };
    private final PerfReport.Sink perf = new PerfReport.Sink(){

        @Override
        public void send(String line) {
            LauncherMedia.this.send(line);
        }
    };
    private volatile Link link;
    private volatile int volume = -1;
    private volatile int askedVolume = -1;
    private volatile long askedVolumeAt;
    private volatile List<MediaOrigin> origins = Collections.emptyList();
    private volatile Notices notices;
    private volatile boolean stopped;
    private Thread thread;

    public LauncherMedia(Opener opener, TimedCache.Clock clock, Executor sender, Sleeper sleeper) {
        this.opener = opener;
        this.clock = clock;
        this.sender = sender;
        this.sleeper = sleeper;
    }

    public static LauncherMedia fromEnvironment(String userAgent) {
        try {
            return LauncherMedia.create(System.getenv(PORT_ENV), System.getenv(KEY_ENV), userAgent);
        }
        catch (SecurityException denied) {
            return null;
        }
    }

    static LauncherMedia create(String rawPort, String rawKey, final String userAgent) {
        String key;
        int port = LauncherMedia.port(rawPort);
        String string = key = rawKey == null ? "" : rawKey.trim();
        if (port <= 0 || !key.matches("[0-9a-fA-F]{64}")) {
            return null;
        }
        final URI uri = URI.create("ws://127.0.0.1:" + port + "/media");
        final Map<String, String> headers = Collections.singletonMap("Authorization", "Bearer " + key);
        Opener opener = new Opener(){

            @Override
            public Link open(WebSocketClient.Listener listener) throws IOException {
                final WebSocketClient client = WebSocketClient.connect(uri, WebSocketClient.plain(), userAgent, headers, listener, 15000);
                return new Link(){

                    @Override
                    public boolean send(String text) {
                        return client.send(text);
                    }

                    @Override
                    public void close() {
                        client.close(1000, "");
                    }
                };
            }
        };
        ExecutorService sender = Executors.newSingleThreadExecutor(LauncherMedia.daemon("millida-media-send"));
        return new LauncherMedia(opener, new TimedCache.Clock(){

            @Override
            public long millis() {
                return System.currentTimeMillis();
            }
        }, sender, new Sleeper(){

            @Override
            public void sleep(long millis) throws InterruptedException {
                Thread.sleep(millis);
            }
        });
    }

    static int port(String raw) {
        if (raw == null || !raw.trim().matches("[0-9]{1,5}")) {
            return -1;
        }
        int port = Integer.parseInt(raw.trim());
        return port > 0 && port <= 65535 ? port : -1;
    }

    public void notices(Notices sink) {
        this.notices = sink;
    }

    public synchronized void start() {
        if (this.thread != null) {
            return;
        }
        this.thread = LauncherMedia.daemon("millida-media").newThread(new Runnable(){

            @Override
            public void run() {
                LauncherMedia.this.loop();
            }
        });
        this.thread.start();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void stop() {
        Thread running;
        this.stopped = true;
        Link current = this.link;
        if (current != null) {
            current.close();
        }
        LauncherMedia launcherMedia = this;
        synchronized (launcherMedia) {
            running = this.thread;
        }
        if (running != null) {
            running.interrupt();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void loop() {
        int failures = 0;
        while (!this.stopped) {
            final CountDownLatch closed = new CountDownLatch(1);
            boolean opened = false;
            try {
                Link current = this.opener.open(new WebSocketClient.Listener(){

                    @Override
                    public void message(String text) {
                        LauncherMedia.this.accept(text);
                    }

                    @Override
                    public void closed(int code, String reason) {
                        closed.countDown();
                    }
                });
                opened = true;
                this.link = current;
                Rewind.link(this.rewind);
                PerfReport.link(this.perf);
                if (this.stopped) {
                    current.close();
                }
                closed.await();
            }
            catch (IOException refused) {
                opened = false;
            }
            catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            }
            finally {
                this.link = null;
                Rewind.unlink(this.rewind);
                PerfReport.unlink(this.perf);
                this.hold.replace(null);
                this.volume = -1;
                this.origins = Collections.emptyList();
            }
            failures = opened ? 0 : failures + 1;
            try {
                this.sleeper.sleep(LauncherMedia.retryDelay(failures));
            }
            catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    static long retryDelay(int failures) {
        if (failures <= 0) {
            return 1000L;
        }
        long delay = 1000L << Math.min(failures - 1, 8);
        return Math.min(delay, 5000L);
    }

    void accept(String text) {
        JsonValue message = Json.parse(text);
        String type = message.get("type").asString("");
        if ("cover".equals(type)) {
            this.cover(message);
        } else if ("state".equals(type)) {
            JsonValue level = message.get("volume");
            this.volume = level.isNumber() ? Math.max(0, Math.min(100, (int)Math.round(level.asDouble(0.0)))) : -1;
            this.hold.offer(this.state(message), this.clock.millis());
        } else if ("sources".equals(type)) {
            this.origins = LauncherMedia.origins(message.get("sources"));
        } else if ("notice".equals(type)) {
            this.notice(message);
        } else if ("rewind".equals(type)) {
            Rewind.accept(message);
        }
    }

    private void notice(JsonValue message) {
        Notices sink = this.notices;
        String title = LauncherMedia.clip(message.get("title").asString(""));
        if (sink == null || title.isEmpty()) {
            return;
        }
        sink.notice(LauncherMedia.clip(message.get("kind").asString("")), title, LauncherMedia.clip(message.get("detail").asString("")), message.get("positive").asBoolean(true));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void cover(JsonValue message) {
        byte[] argb;
        String key = message.get("key").asString("");
        int size = message.get("size").asInt(0);
        if (key.isEmpty() || key.length() > 64 || size <= 0 || size > 64) {
            return;
        }
        try {
            argb = Base64.getDecoder().decode(message.get("argb").asString(""));
        }
        catch (IllegalArgumentException malformed) {
            return;
        }
        if (argb.length != size * size * 4) {
            return;
        }
        int[] pixels = new int[size * size];
        for (int i = 0; i < pixels.length; ++i) {
            int at = i * 4;
            pixels[i] = (argb[at] & 0xFF) << 24 | (argb[at + 1] & 0xFF) << 16 | (argb[at + 2] & 0xFF) << 8 | argb[at + 3] & 0xFF;
        }
        Map<String, Cover> map = this.covers;
        synchronized (map) {
            this.covers.put(key, new Cover(size, pixels));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private MediaState state(JsonValue message) {
        String title = LauncherMedia.clip(message.get("title").asString(""));
        if (title.isEmpty()) {
            return null;
        }
        String coverKey = message.get("coverKey").asString(null);
        Cover cover = null;
        if (coverKey != null) {
            Map<String, Cover> map = this.covers;
            synchronized (map) {
                cover = this.covers.get(coverKey);
            }
        }
        return new MediaState(title, LauncherMedia.clip(message.get("artist").asString("")), LauncherMedia.clip(message.get("app").asString("")), cover == null ? 0 : cover.size, cover == null ? null : cover.pixels, cover == null ? null : coverKey, (long)message.get("positionMs").asDouble(0.0), (long)message.get("durationMs").asDouble(0.0), message.get("playing").asBoolean(false), message.get("canSeek").asBoolean(false), this.clock.millis());
    }

    static List<MediaOrigin> origins(JsonValue list) {
        if (!list.isArray()) {
            return Collections.emptyList();
        }
        ArrayList<MediaOrigin> out = new ArrayList<MediaOrigin>();
        for (int i = 0; i < list.size() && out.size() < 8; ++i) {
            JsonValue entry = list.get(i);
            String id = LauncherMedia.clip(entry.get("id").asString(""));
            if (id.isEmpty()) continue;
            out.add(new MediaOrigin(id, LauncherMedia.clip(entry.get("app").asString("")), entry.get("playing").asBoolean(false), entry.get("current").asBoolean(false)));
        }
        return Collections.unmodifiableList(out);
    }

    static String clip(String raw) {
        String text = raw == null ? "" : raw.trim();
        return text.length() > 128 ? text.substring(0, 128) : text;
    }

    boolean connected() {
        return this.link != null;
    }

    @Override
    public MediaState state() {
        return this.hold.shown(this.clock.millis());
    }

    @Override
    public void play() {
        this.command("play");
    }

    @Override
    public void pause() {
        this.command("pause");
    }

    @Override
    public void next() {
        this.command("next");
    }

    @Override
    public void previous() {
        this.command("previous");
    }

    @Override
    public void seek(long positionMillis) {
        MediaState current = this.hold.shown(this.clock.millis());
        if (current == null || !current.canSeek || this.link == null) {
            return;
        }
        long target = Math.max(0L, Math.min(positionMillis, current.durationMillis));
        this.hold.replace(current.seekedTo(target, this.clock.millis()));
        this.send("{\"type\":\"command\",\"command\":\"seek\",\"positionMs\":" + target + "}");
    }

    @Override
    public int volume() {
        int asked = this.askedVolume;
        if (asked >= 0 && this.clock.millis() - this.askedVolumeAt < 1500L) {
            return asked;
        }
        return this.volume;
    }

    @Override
    public void volume(int percent) {
        int level;
        if (this.link == null || this.volume < 0) {
            return;
        }
        this.askedVolume = level = Math.max(0, Math.min(100, percent));
        this.askedVolumeAt = this.clock.millis();
        this.send("{\"type\":\"command\",\"command\":\"volume\",\"level\":" + level + "}");
    }

    @Override
    public List<MediaOrigin> origins() {
        return this.origins;
    }

    @Override
    public void origin(String id) {
        if (id == null || id.isEmpty() || this.link == null) {
            return;
        }
        this.send("{\"type\":\"command\",\"command\":\"source\",\"id\":\"" + Json.escape(LauncherMedia.clip(id)) + "\"}");
    }

    private void command(String name) {
        this.send("{\"type\":\"command\",\"command\":\"" + name + "\"}");
    }

    private void send(final String message) {
        final Link current = this.link;
        if (current == null) {
            return;
        }
        this.sender.execute(new Runnable(){

            @Override
            public void run() {
                current.send(message);
            }
        });
    }

    private static ThreadFactory daemon(final String name) {
        return new ThreadFactory(){

            @Override
            public Thread newThread(Runnable task) {
                Thread thread = new Thread(task, name);
                thread.setDaemon(true);
                return thread;
            }
        };
    }

    public static interface Opener {
        public Link open(WebSocketClient.Listener var1) throws IOException;
    }

    public static interface Sleeper {
        public void sleep(long var1) throws InterruptedException;
    }

    public static interface Notices {
        public void notice(String var1, String var2, String var3, boolean var4);
    }

    public static interface Link {
        public boolean send(String var1);

        public void close();
    }

    private static final class Cover {
        final int size;
        final int[] pixels;

        Cover(int size, int[] pixels) {
            this.size = size;
            this.pixels = pixels;
        }
    }
}

