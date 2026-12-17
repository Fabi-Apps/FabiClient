/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.milli.MilliBook;
import net.millida.core.milli.MilliCatalog;
import net.millida.core.milli.MilliChange;
import net.millida.core.milli.MilliCheck;
import net.millida.core.text.SafeText;

public final class MilliApi {
    public static final String STATUS = "/milli/mod/status";
    public static final String CATALOG = "/milli/mod/catalog";
    public static final String ASK = "/milli/mod/ask";
    public static final int TIMEOUT_MILLIS = 45000;
    public static final int MAX_TEXT = 500;
    public static final int MAX_HISTORY = 6;
    public static final int MAX_CRASH = 16384;
    static final int MAX_SAY = 600;
    static final int MAX_CHIPS = 3;
    static final int MAX_CHIP = 60;
    static final Set<String> MOODS = Collections.unmodifiableSet(new HashSet<String>(Arrays.asList("idle", "happy", "proud", "sad", "worry", "think", "search", "fix", "paint", "ponder", "idea")));
    private final Transport transport;

    public MilliApi(Transport transport) {
        this.transport = transport;
    }

    public Status status() {
        HttpTransport.Reply reply = this.transport.get(STATUS);
        return reply.success() ? MilliApi.status(Json.parse(reply.body())) : null;
    }

    static Status status(JsonValue root) {
        if (!root.isObject()) {
            return null;
        }
        return new Status(root.get("enabled").asBoolean(false), root.get("plus").asBoolean(false), Math.max(0, root.get("left").asInt(0)), Math.max(0, root.get("limit").asInt(0)), SafeText.clean(root.get("resetAt").asString(""), 40));
    }

    public Outcome ask(String body, MilliCatalog catalog, MilliBook book) {
        HttpTransport.Reply reply = this.transport.post(ASK, body);
        if (reply.status() == 409 && "catalog_needed".equals(MilliApi.error(reply))) {
            if (catalog == null || catalog.json.getBytes(StandardCharsets.UTF_8).length > 524288) {
                return Outcome.failed(Failure.FAILED, "catalog cannot be sent");
            }
            HttpTransport.Reply sent = this.transport.post(CATALOG, MilliApi.catalogBody(catalog));
            if (!sent.success()) {
                return Outcome.failed(Failure.FAILED, "catalog refused: " + sent.status() + " " + MilliApi.error(sent));
            }
            reply = this.transport.post(ASK, body);
        }
        return MilliApi.read(reply, book);
    }

    static String catalogBody(MilliCatalog catalog) {
        return "{\"hash\":\"" + catalog.hash + "\"," + catalog.json.substring(1);
    }

    static String error(HttpTransport.Reply reply) {
        return Json.parse(reply.body()).get("error").asString("");
    }

    public static Outcome read(HttpTransport.Reply reply, MilliBook book) {
        int status = reply.status();
        String error = MilliApi.error(reply);
        if (status == 429 && "milli_limit".equals(error)) {
            return Outcome.failed(Failure.LIMIT, SafeText.clean(Json.parse(reply.body()).get("resetAt").asString(""), 40));
        }
        if (status == 403) {
            return Outcome.failed("milli_blocked".equals(error) ? Failure.BLOCKED : Failure.CLOSED, error);
        }
        if (!reply.success()) {
            return Outcome.failed(Failure.FAILED, status + " " + error);
        }
        JsonValue root = Json.parse(reply.body());
        if (!root.isObject()) {
            return Outcome.failed(Failure.FAILED, "answer is not json");
        }
        String say = SafeText.clean(root.get("say").asString(""), 600);
        MilliCheck.Result checked = MilliCheck.check(root.get("changes"), book);
        if (say.isEmpty() && checked.accepted.isEmpty()) {
            return Outcome.failed(Failure.FAILED, "empty answer");
        }
        String mood = root.get("mood").asString("idle");
        ArrayList<String> chips = new ArrayList<String>();
        for (JsonValue chip : root.get("chips").items()) {
            String clean = SafeText.clean(chip.asString(""), 60);
            if (clean.isEmpty() || chips.size() >= 3) continue;
            chips.add(clean);
        }
        String refused = root.get("refused").asString(null);
        if (!"cheat".equals(refused) && !"private".equals(refused)) {
            refused = null;
        }
        return new Outcome(new Answer(say, MOODS.contains(mood) ? mood : "idle", checked.accepted, checked.dropped, chips, refused, root.get("left").isNumber() ? Math.max(0, root.get("left").asInt(0)) : -1, Math.max(0, root.get("limit").asInt(0))), null, null);
    }

    public static interface Transport {
        public HttpTransport.Reply get(String var1);

        public HttpTransport.Reply post(String var1, String var2);
    }

    public static final class Status {
        public final boolean enabled;
        public final boolean plus;
        public final int left;
        public final int limit;
        public final String resetAt;

        Status(boolean enabled, boolean plus, int left, int limit, String resetAt) {
            this.enabled = enabled;
            this.plus = plus;
            this.left = left;
            this.limit = limit;
            this.resetAt = resetAt;
        }
    }

    public static enum Failure {
        LIMIT,
        CLOSED,
        BLOCKED,
        FAILED;

    }

    public static final class Outcome {
        public final Answer answer;
        public final Failure failure;
        public final String detail;

        Outcome(Answer answer, Failure failure, String detail) {
            this.answer = answer;
            this.failure = failure;
            this.detail = detail;
        }

        static Outcome failed(Failure failure, String detail) {
            return new Outcome(null, failure, detail);
        }
    }

    public static final class Answer {
        public final String say;
        public final String mood;
        public final List<MilliChange> changes;
        public final List<String> dropped;
        public final List<String> chips;
        public final String refused;
        public final int left;
        public final int limit;

        Answer(String say, String mood, List<MilliChange> changes, List<String> dropped, List<String> chips, String refused, int left, int limit) {
            this.say = say;
            this.mood = mood;
            this.changes = changes;
            this.dropped = dropped;
            this.chips = Collections.unmodifiableList(chips);
            this.refused = refused;
            this.left = left;
            this.limit = limit;
        }
    }
}

