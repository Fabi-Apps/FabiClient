/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudRegistry;
import net.millida.core.hud.ServerPolicy;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class FeatureControl {
    public static final String NAMESPACE = "liteapi";
    public static final String PATH = "feature-control";
    public static final String CHANNEL = "liteapi:feature-control";
    public static final String CLIENT = "millida";
    public static final String METHOD = "checkFeatures";
    public static final long MIN_INTERVAL_MILLIS = 10000L;
    public static final int MAX_BODY_BYTES = 65536;
    public static final String RATE_LIMITED = "RATE_LIMITED";
    public static final int MAX_LOGGED_CHARS = 64;
    public static final int MAX_LOGGED_IDS = 10;
    private static final Charset UTF_8 = Charset.forName("UTF-8");
    private final ServerPolicy policy;
    private final List<String> features;
    private final Ids ids;
    private Object connection;
    private boolean wanted;
    private boolean sentOnce;
    private long sentAt;
    private String pending;
    private String lastError;

    public FeatureControl(ServerPolicy policy, List<String> features) {
        this(policy, features, new Ids(){

            @Override
            public String next() {
                return UUID.randomUUID().toString();
            }
        });
    }

    FeatureControl(ServerPolicy policy, List<String> features, Ids ids) {
        this.policy = policy;
        this.features = Collections.unmodifiableList(new ArrayList<String>(features));
        this.ids = ids;
    }

    public static List<String> moduleIds(HudRegistry registry) {
        ArrayList<String> out = new ArrayList<String>();
        for (HudModule module : registry.modules()) {
            out.add(module.id());
            out.addAll(module.parts());
        }
        return out;
    }

    public List<String> features() {
        return this.features;
    }

    public synchronized void left() {
        this.wanted = false;
        this.pending = null;
    }

    public synchronized boolean tick(Link link, long now) {
        Object current;
        Object object = current = link == null ? null : link.connection();
        if (current != this.connection) {
            this.connection = current;
            this.pending = null;
            this.wanted = current != null;
            this.policy.hide(Collections.emptyList());
        }
        if (!this.wanted || current == null || this.sentOnce && now - this.sentAt < 10000L || !link.ready()) {
            return false;
        }
        String id = this.ids.next();
        byte[] body = FeatureControl.request(id, this.features).getBytes(UTF_8);
        this.wanted = false;
        this.sentOnce = true;
        this.sentAt = now;
        this.pending = id;
        link.send(body);
        return true;
    }

    public synchronized Outcome received(byte[] body) {
        Response response;
        Response response2 = response = body == null || body.length > 65536 ? null : FeatureControl.parse(new String(body, UTF_8));
        if (response == null) {
            return Outcome.MALFORMED;
        }
        if (this.pending == null || !this.pending.equals(response.id) && (response.id != null || response.ok)) {
            return Outcome.STALE;
        }
        this.pending = null;
        if (response.ok) {
            this.policy.hide(this.requested(response.blocklist));
            this.lastError = null;
            return Outcome.BLOCKLIST;
        }
        this.lastError = response.error;
        if (RATE_LIMITED.equals(response.error)) {
            this.wanted = this.connection != null;
            return Outcome.RETRY;
        }
        return Outcome.ERROR;
    }

    public synchronized String lastError() {
        return FeatureControl.printable(this.lastError);
    }

    public static String printable(String raw) {
        int i;
        if (raw == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(Math.min(raw.length(), 64));
        for (i = 0; i < raw.length() && out.length() < 64; ++i) {
            char c = raw.charAt(i);
            if (Character.isISOControl(c) || c == '\u2028' || c == '\u2029' || Character.isSurrogate(c)) continue;
            out.append(c);
        }
        return i < raw.length() ? out + "..." : out.toString();
    }

    public static String listed(Collection<String> ids) {
        StringBuilder out = new StringBuilder("[");
        int shown = 0;
        for (String id : ids) {
            if (shown == 10) break;
            out.append(shown == 0 ? "" : ", ").append(FeatureControl.printable(id));
            ++shown;
        }
        if (ids.size() > shown) {
            out.append(shown == 0 ? "" : ", ").append("...+").append(ids.size() - shown);
        }
        return out.append(']').toString();
    }

    private Set<String> requested(List<String> blocklist) {
        LinkedHashSet<String> out = new LinkedHashSet<String>();
        for (String id : blocklist) {
            String lower = id.toLowerCase(Locale.ROOT);
            for (String feature : this.features) {
                if (!feature.toLowerCase(Locale.ROOT).equals(lower)) continue;
                out.add(feature);
            }
        }
        return out;
    }

    static String request(String id, List<String> features) {
        StringBuilder out = new StringBuilder(64 + features.size() * 16);
        out.append("{\"id\":\"").append(Json.escape(id)).append("\",\"method\":\"").append(METHOD).append("\",\"payload\":{\"client\":\"").append(CLIENT).append("\",\"features\":[");
        for (int i = 0; i < features.size(); ++i) {
            if (i > 0) {
                out.append(',');
            }
            out.append('\"').append(Json.escape(features.get(i))).append('\"');
        }
        return out.append("]}}").toString();
    }

    static Response parse(String json) {
        JsonValue root = Json.parse(json);
        if (!root.isObject() || !root.get("ok").isBoolean()) {
            return null;
        }
        String id = root.get("id").asString(null);
        boolean ok = root.get("ok").asBoolean(false);
        if (ok && id == null) {
            return null;
        }
        if (!ok) {
            String error = root.get("error").asString(null);
            return error == null ? null : new Response(id, false, Collections.emptyList(), error);
        }
        JsonValue list = root.get("payload").get("blocklist");
        if (!list.isArray()) {
            return null;
        }
        ArrayList<String> blocklist = new ArrayList<String>();
        for (JsonValue item : list.items()) {
            String feature = item.asString(null);
            if (feature == null || blocklist.size() >= 256) continue;
            blocklist.add(feature);
        }
        return new Response(id, true, Collections.unmodifiableList(blocklist), null);
    }

    public static interface Ids {
        public String next();
    }

    public static interface Link {
        public Object connection();

        public boolean ready();

        public void send(byte[] var1);
    }

    public static final class Response {
        public final String id;
        public final boolean ok;
        public final List<String> blocklist;
        public final String error;

        Response(String id, boolean ok, List<String> blocklist, String error) {
            this.id = id;
            this.ok = ok;
            this.blocklist = blocklist;
            this.error = error;
        }
    }

    public static enum Outcome {
        BLOCKLIST,
        ERROR,
        RETRY,
        STALE,
        MALFORMED;

    }
}

