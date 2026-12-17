/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.millida.core.cache.TimedCache;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.skin.PlayerIdentity;
import net.millida.core.skin.SkinProfile;
import net.millida.core.skin.SkinSource;
import net.millida.core.skin.TexturesPayload;

public final class RemoteSkinSource
implements SkinSource {
    public static final long ABSENT_TTL_MILLIS = 900000L;
    public static final int ABSENT_CAPACITY = 32768;
    public static final int BATCH_MAX = 256;
    static final long STRANGER_TTL_MIN_MILLIS = 60000L;
    static final long STRANGER_TTL_MAX_MILLIS = 21600000L;
    static final long REFUSED_PAUSE_MIN_MILLIS = 600000L;
    static final long REFUSED_PAUSE_MAX_MILLIS = 900000L;
    static final long BACKOFF_FIRST_MILLIS = 30000L;
    static final long BACKOFF_MAX_MILLIS = 900000L;
    static final long RETRY_AFTER_MAX_MILLIS = 3600000L;
    static final long RECENT_TTL_MILLIS = 120000L;
    private static final int BACKOFF_STEPS_MAX = 16;
    private static final TimedCache.Clock SYSTEM_CLOCK = new TimedCache.Clock(){

        @Override
        public long millis() {
            return System.currentTimeMillis();
        }
    };
    private final String id;
    private final String template;
    private final Format format;
    private final Lookup lookup;
    private final TexturesPayload.UrlFilter filter;
    private final TimedCache<UUID, Boolean> absent;
    private final TimedCache<UUID, Boolean> strangers;
    private final String batchUrl;
    private final Batch batch;
    private final boolean requiresName;
    private final TimedCache.Clock clock;
    private final Random random;
    private final TimedCache<UUID, SkinProfile> recent;
    private volatile boolean enabled = true;
    private volatile long batchPausedUntil;
    private int batchFailures;

    public RemoteSkinSource(String id, String template, Format format, HttpTransport transport) {
        this(id, template, format, RemoteSkinSource.lookupOf(transport), RemoteSkinSource.filterOf(transport), new TimedCache<UUID, Boolean>(900000L, 32768));
    }

    RemoteSkinSource(String id, String template, Format format, Lookup lookup, TexturesPayload.UrlFilter filter, TimedCache<UUID, Boolean> absent) {
        this(id, template, format, lookup, filter, absent, null, null, new TimedCache<UUID, Boolean>(21600000L, 32768));
    }

    RemoteSkinSource(String id, String template, Format format, Lookup lookup, TexturesPayload.UrlFilter filter, TimedCache<UUID, Boolean> absent, String batchUrl, Batch batch, TimedCache<UUID, Boolean> strangers) {
        this(id, template, format, lookup, filter, absent, batchUrl, batch, strangers, SYSTEM_CLOCK, new Random());
    }

    RemoteSkinSource(String id, String template, Format format, Lookup lookup, TexturesPayload.UrlFilter filter, TimedCache<UUID, Boolean> absent, String batchUrl, Batch batch, TimedCache<UUID, Boolean> strangers, TimedCache.Clock clock, Random random) {
        this.id = id;
        this.template = template;
        this.format = format;
        this.lookup = lookup;
        this.filter = filter;
        this.absent = absent;
        this.batchUrl = batchUrl;
        this.batch = batch;
        this.strangers = strangers;
        this.requiresName = template.contains("{name}");
        this.clock = clock;
        this.random = random;
        this.recent = new TimedCache(120000L, 4096, clock);
    }

    private static Lookup lookupOf(final HttpTransport transport) {
        return new Lookup(){

            @Override
            public HttpTransport.Reply get(String url) {
                return transport.getTextReply(url);
            }
        };
    }

    private static TexturesPayload.UrlFilter filterOf(final HttpTransport transport) {
        return new TexturesPayload.UrlFilter(){

            @Override
            public boolean accepts(String url) {
                return transport.guard().accepts(url);
            }
        };
    }

    public static RemoteSkinSource millida(final HttpTransport transport, String apiRoot) {
        return new RemoteSkinSource("millida", RemoteSkinSource.trim(apiRoot) + "/yggdrasil/sessionserver/session/minecraft/profile/{uuid_compact}?unsigned=true", Format.YGGDRASIL, RemoteSkinSource.lookupOf(transport), RemoteSkinSource.filterOf(transport), new TimedCache<UUID, Boolean>(900000L, 32768), RemoteSkinSource.trim(apiRoot) + "/game/players", new Batch(){

            @Override
            public HttpTransport.Reply post(String url, String body) {
                return transport.postJsonOnce(url, body);
            }
        }, new TimedCache<UUID, Boolean>(21600000L, 32768));
    }

    public static RemoteSkinSource ely(HttpTransport transport) {
        return new RemoteSkinSource("ely", "https://skinsystem.ely.by/textures/{name}", Format.ELY, transport);
    }

    public static RemoteSkinSource mojang(HttpTransport transport) {
        return new RemoteSkinSource("mojang", "https://sessionserver.mojang.com/session/minecraft/profile/{uuid_compact}?unsigned=true", Format.YGGDRASIL, transport);
    }

    public RemoteSkinSource setEnabled(boolean value) {
        this.enabled = value;
        return this;
    }

    @Override
    public boolean enabled() {
        return this.enabled;
    }

    @Override
    public boolean resolvesByName() {
        return this.requiresName;
    }

    @Override
    public String id() {
        return this.id;
    }

    @Override
    public SkinProfile fetch(PlayerIdentity identity) {
        SkinProfile parsed;
        String body;
        if (!this.enabled) {
            return null;
        }
        if (this.requiresName && !identity.hasName()) {
            return null;
        }
        if (!this.requiresName && identity.uuid() == null) {
            return null;
        }
        UUID player = identity.uuid();
        if (player != null && this.absent.knows(player)) {
            return null;
        }
        HttpTransport.Reply reply = this.lookup.get(RemoteSkinSource.expand(this.template, identity));
        if (player != null && RemoteSkinSource.isAbsent(reply.status())) {
            this.absent.put(player, Boolean.TRUE);
            return null;
        }
        String string = body = reply.success() ? reply.body() : null;
        if (body == null) {
            return null;
        }
        if (this.format == Format.YGGDRASIL) {
            parsed = TexturesPayload.fromYggdrasilProfile(body, this.id, this.filter);
        } else {
            parsed = TexturesPayload.fromTexturesJson(body, this.id, this.filter);
            if (parsed == null) {
                parsed = TexturesPayload.fromYggdrasilProfile(body, this.id, this.filter);
            }
        }
        return parsed == null ? null : parsed.withSource(this.id);
    }

    @Override
    public boolean batches() {
        return this.batchUrl != null && this.clock.millis() >= this.batchPausedUntil;
    }

    @Override
    public Map<UUID, SkinProfile> fetchBatch(List<PlayerIdentity> players) {
        UUID player;
        if (!this.batches() || !this.enabled) {
            return null;
        }
        HashMap<UUID, SkinProfile> found = new HashMap<UUID, SkinProfile>();
        HashMap<String, UUID> asked = new HashMap<String, UUID>();
        StringBuilder body = new StringBuilder("{\"ids\":[");
        for (PlayerIdentity identity : players) {
            String compact;
            UUID player2 = identity == null ? null : identity.uuid();
            if (player2 == null || this.absent.knows(player2)) continue;
            SkinProfile known = this.recent.get(player2);
            if (known != null) {
                found.put(player2, known);
                continue;
            }
            if (asked.size() >= 256 || asked.put(compact = identity.compactId(), player2) != null) continue;
            body.append(asked.size() == 1 ? "" : ",").append('\"').append(compact).append('\"');
        }
        if (asked.isEmpty()) {
            return found;
        }
        HttpTransport.Reply reply = this.batch.post(this.batchUrl, body.append("]}").toString());
        if (!reply.success()) {
            this.pauseBatch(reply);
            return null;
        }
        this.batchAnswered();
        String text = reply.body();
        if (text == null) {
            return found;
        }
        JsonValue root = Json.parse(text);
        JsonValue views = root.get("players");
        if (!root.isObject() || !views.isObject()) {
            return found;
        }
        long strangerTtl = RemoteSkinSource.strangerTtlMillis(root.get("absentTtlSec").asInt(0));
        ArrayList<UUID> nobody = new ArrayList<UUID>();
        for (JsonValue jsonValue : root.get("absent").items()) {
            player = (UUID)asked.get(jsonValue.asString("").toLowerCase(Locale.ROOT));
            if (player == null) continue;
            nobody.add(player);
        }
        for (Map.Entry entry : asked.entrySet()) {
            SkinProfile parsed;
            player = (UUID)entry.getValue();
            JsonValue view = views.get((String)entry.getKey());
            String decoded = view.isObject() ? TexturesPayload.texturesProperty(view) : null;
            SkinProfile skinProfile = parsed = decoded == null ? null : TexturesPayload.fromTexturesJson(decoded, this.id, this.filter);
            if (parsed != null) {
                SkinProfile profile = parsed.withSource(this.id);
                found.put(player, profile);
                this.recent.put(player, profile);
                continue;
            }
            if (nobody.contains(player)) {
                this.absent.putFor(player, Boolean.TRUE, strangerTtl);
                this.strangers.putFor(player, Boolean.TRUE, strangerTtl);
                continue;
            }
            if (view.isObject()) continue;
            this.absent.put(player, Boolean.TRUE);
        }
        return found;
    }

    private synchronized void pauseBatch(HttpTransport.Reply reply) {
        long pause;
        if (reply.status() == 404 || reply.status() == 405) {
            pause = 600000L + (long)(this.random.nextDouble() * 300000.0);
        } else {
            this.batchFailures = Math.min(this.batchFailures + 1, 16);
            long backoff = Math.min(900000L, 30000L << this.batchFailures - 1);
            long asked = Math.min(3600000L, reply.retryAfterMillis());
            long base = Math.max(backoff, asked);
            pause = base + (long)(this.random.nextDouble() * (double)base / 4.0);
        }
        this.batchPausedUntil = Math.max(this.batchPausedUntil, this.clock.millis() + pause);
    }

    private synchronized void batchAnswered() {
        this.batchFailures = 0;
    }

    static long strangerTtlMillis(int seconds) {
        long millis = seconds <= 0 ? 900000L : (long)seconds * 1000L;
        return Math.max(60000L, Math.min(21600000L, millis));
    }

    public boolean stranger(UUID player) {
        return player != null && this.strangers.knows(player);
    }

    @Override
    public void forgetAbsence(UUID player) {
        if (player != null) {
            this.absent.invalidate(player);
            this.strangers.invalidate(player);
            this.recent.invalidate(player);
        }
    }

    static boolean isAbsent(int status) {
        return status == 204 || status == 404;
    }

    String urlFor(PlayerIdentity identity) {
        return RemoteSkinSource.expand(this.template, identity);
    }

    static String expand(String template, PlayerIdentity identity) {
        return template.replace("{uuid}", identity.dashedId()).replace("{uuid_compact}", identity.compactId()).replace("{name}", identity.hasName() ? identity.name() : "");
    }

    static String trim(String root) {
        String value;
        String string = value = root == null ? "" : root.trim();
        while (value.endsWith("/")) {
            value = value.substring(0, value.length() - 1);
        }
        return value;
    }

    static interface Lookup {
        public HttpTransport.Reply get(String var1);
    }

    public static enum Format {
        ELY,
        YGGDRASIL;

    }

    static interface Batch {
        public HttpTransport.Reply post(String var1, String var2);
    }
}

