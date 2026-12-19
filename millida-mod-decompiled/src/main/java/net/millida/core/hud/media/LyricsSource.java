/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadFactory;
import net.millida.core.http.HttpTransport;
import net.millida.core.http.UrlGuard;
import net.millida.core.hud.media.Lrc;
import net.millida.core.hud.media.MediaState;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class LyricsSource {
    public static final String HOST = "lrclib.net";
    static final String ENDPOINT = "https://lrclib.net/api/get";
    static final String USER_AGENT = "FabiClientMod (https://fabiapps.us.ci)";
    static final int CACHE_SIZE = 32;
    static final int MAX_LOADING = 3;
    static final int MAX_FIELD = 200;
    static final long RETRY_MILLIS = 120000L;
    private static final Entry LOADING = new Entry(null, -1L);
    private static final LyricsSource CLIENT = new LyricsSource(LyricsSource.transportFetch(), LyricsSource.daemonExecutor(), new Clock(){

        @Override
        public long millis() {
            return System.currentTimeMillis();
        }
    });
    private final Fetch fetch;
    private final Executor executor;
    private final Clock clock;
    private final Map<String, Entry> cache = new LinkedHashMap<String, Entry>(32, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Entry> eldest) {
            return this.size() > 32 && !eldest.getValue().loading();
        }
    };
    private int loading;

    public LyricsSource(Fetch fetch, Executor executor, Clock clock) {
        this.fetch = fetch;
        this.executor = executor;
        this.clock = clock;
    }

    public static LyricsSource client() {
        return CLIENT;
    }

    public synchronized Lrc.Lyrics lookup(MediaState state) {
        if (state == null) {
            return null;
        }
        final String url = LyricsSource.url(state.title, state.artist, state.durationMillis);
        if (url == null) {
            return null;
        }
        Entry known = this.cache.get(url);
        if (known != null) {
            if (known.lyrics != null) {
                return known.lyrics.empty() ? null : known.lyrics;
            }
            if (known.loading() || this.clock.millis() - known.failedAt < 120000L) {
                return null;
            }
        }
        if (this.loading >= 3) {
            return null;
        }
        this.cache.put(url, LOADING);
        ++this.loading;
        try {
            this.executor.execute(new Runnable(){

                @Override
                public void run() {
                    Entry result;
                    try {
                        result = LyricsSource.answer(LyricsSource.this.fetch.get(url), LyricsSource.this.clock.millis());
                    }
                    catch (RuntimeException broken) {
                        result = new Entry(null, LyricsSource.this.clock.millis());
                    }
                    LyricsSource.this.settle(url, result);
                }
            });
        }
        catch (RejectedExecutionException refused) {
            this.settle(url, new Entry(null, this.clock.millis()));
        }
        return null;
    }

    public synchronized boolean pending(MediaState state) {
        String url;
        String string = url = state == null ? null : LyricsSource.url(state.title, state.artist, state.durationMillis);
        if (url == null) {
            return false;
        }
        Entry known = this.cache.get(url);
        return known == null || known.loading();
    }

    private synchronized void settle(String url, Entry result) {
        this.loading = Math.max(0, this.loading - 1);
        this.cache.put(url, result);
    }

    static Entry answer(HttpTransport.Reply reply, long now) {
        if (reply == null || reply.status() == 0 || reply.status() == 429 || reply.status() >= 500) {
            return new Entry(null, now);
        }
        if (!reply.success()) {
            return new Entry(Lrc.Lyrics.NONE, -1L);
        }
        return new Entry(LyricsSource.read(reply.body()), -1L);
    }

    public static Lrc.Lyrics read(String body) {
        JsonValue root = Json.parse(body);
        if (!root.isObject() || root.get("instrumental").asBoolean(false)) {
            return Lrc.Lyrics.NONE;
        }
        return Lrc.lyrics(root.get("syncedLyrics").asString(null), root.get("plainLyrics").asString(null));
    }

    public static String url(String title, String artist, long durationMillis) {
        String track = LyricsSource.field(title);
        String singer = LyricsSource.field(artist);
        if (track == null || singer == null) {
            return null;
        }
        try {
            StringBuilder out = new StringBuilder(ENDPOINT).append("?track_name=").append(LyricsSource.encode(track)).append("&artist_name=").append(LyricsSource.encode(singer));
            long seconds = Math.round((double)durationMillis / 1000.0);
            if (seconds > 0L) {
                out.append("&duration=").append(seconds);
            }
            return out.toString();
        }
        catch (UnsupportedEncodingException impossible) {
            return null;
        }
    }

    private static String field(String raw) {
        if (raw == null) {
            return null;
        }
        String trimmed = raw.trim();
        return trimmed.isEmpty() || trimmed.length() > 200 ? null : trimmed;
    }

    private static String encode(String value) throws UnsupportedEncodingException {
        return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
    }

    private static Fetch transportFetch() {
        final HttpTransport transport = new HttpTransport(new UrlGuard(Collections.singleton(HOST)), USER_AGENT, 8000, 1);
        return new Fetch(){

            @Override
            public HttpTransport.Reply get(String url) {
                return transport.getTextReply(url);
            }
        };
    }

    private static ExecutorService daemonExecutor() {
        return Executors.newSingleThreadExecutor(new ThreadFactory(){

            @Override
            public Thread newThread(Runnable task) {
                Thread thread = new Thread(task, "millida-lyrics");
                thread.setDaemon(true);
                return thread;
            }
        });
    }

    private static final class Entry {
        final Lrc.Lyrics lyrics;
        final long failedAt;

        Entry(Lrc.Lyrics lyrics, long failedAt) {
            this.lyrics = lyrics;
            this.failedAt = failedAt;
        }

        boolean loading() {
            return this.lyrics == null && this.failedAt < 0L;
        }
    }

    public static interface Clock {
        public long millis();
    }

    public static interface Fetch {
        public HttpTransport.Reply get(String var1);
    }
}

