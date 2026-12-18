/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.cloud;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import net.millida.core.hud.HudSettings;
import net.millida.core.i18n.Lang;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.text.ServiceMessage;

public final class CloudConfigs {
    public static final String PATH = "/launcher/hud-config";
    public static final int MAX_BYTES = 65536;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private final Transport transport;
    private final Executor executor;
    private final Settings settings;
    private final Queue<Runnable> inbox = new ConcurrentLinkedQueue<Runnable>();
    private volatile Map<String, JsonValue> profiles = Collections.emptyMap();
    private volatile int rev = -1;
    private volatile String updatedAt;
    private volatile boolean busy;
    private volatile long version;
    private static final String CONFLICT = "conflict";
    private volatile int lastStatus;
    private volatile String lastBody;

    public CloudConfigs(Transport transport, Executor executor, Settings settings) {
        this.transport = transport;
        this.executor = executor;
        this.settings = settings;
    }

    public List<String> names() {
        return Collections.unmodifiableList(new ArrayList<String>(this.profiles.keySet()));
    }

    public boolean known() {
        return this.rev >= 0;
    }

    public String updatedAt() {
        return this.updatedAt;
    }

    public boolean busy() {
        return this.busy;
    }

    public long version() {
        return this.version;
    }

    public void tick() {
        Runnable next;
        while ((next = this.inbox.poll()) != null) {
            next.run();
        }
    }

    public void refresh(Done done) {
        this.run(done, new Job(){

            @Override
            public String work() {
                Document document = CloudConfigs.this.fetch();
                return document == null ? CloudConfigs.failure(CloudConfigs.this.lastStatus, CloudConfigs.this.lastBody, Lang.tr("cloud.error.unavailable")) : null;
            }
        });
    }

    public void upload(Done done) {
        String name;
        HudSettings hud = this.settings.hud();
        String body = hud.profileJson(name = hud.activeProfile());
        if (body == null) {
            done.done(Lang.tr("cloud.error.no_profile"));
            return;
        }
        final JsonValue profile = Json.parse(body);
        this.run(done, new Job(){

            @Override
            public String work() {
                for (int attempt = 0; attempt < 2; ++attempt) {
                    Document document = CloudConfigs.this.fetch();
                    if (document == null) {
                        return CloudConfigs.failure(CloudConfigs.this.lastStatus, CloudConfigs.this.lastBody, Lang.tr("cloud.error.unavailable"));
                    }
                    LinkedHashMap<String, JsonValue> next = new LinkedHashMap<String, JsonValue>(document.profiles);
                    next.put(name, profile);
                    String outcome = CloudConfigs.this.write(next, document.rev);
                    if (outcome == CloudConfigs.CONFLICT) continue;
                    return outcome;
                }
                return Lang.tr("cloud.error.conflict");
            }
        });
    }

    public void remove(final String name, Done done) {
        this.run(done, new Job(){

            @Override
            public String work() {
                for (int attempt = 0; attempt < 2; ++attempt) {
                    Document document = CloudConfigs.this.fetch();
                    if (document == null) {
                        return CloudConfigs.failure(CloudConfigs.this.lastStatus, CloudConfigs.this.lastBody, Lang.tr("cloud.error.unavailable"));
                    }
                    if (!document.profiles.containsKey(name)) {
                        return null;
                    }
                    LinkedHashMap<String, JsonValue> next = new LinkedHashMap<String, JsonValue>(document.profiles);
                    next.remove(name);
                    String outcome = CloudConfigs.this.write(next, document.rev);
                    if (outcome == CloudConfigs.CONFLICT) continue;
                    return outcome;
                }
                return Lang.tr("cloud.error.conflict");
            }
        });
    }

    public void apply(String name, Done done) {
        JsonValue profile = this.profiles.get(name);
        if (profile == null) {
            done.done(Lang.tr("cloud.error.missing"));
            return;
        }
        HudSettings hud = this.settings.hud();
        String stored = hud.importProfile(name, profile);
        if (stored == null) {
            done.done(Lang.tr("cloud.error.local_limit", 16));
            return;
        }
        hud.selectProfile(stored);
        this.settings.save();
        ++this.version;
        done.done(null);
    }

    private void run(final Done done, final Job job) {
        if (this.busy) {
            done.done(Lang.tr("cloud.error.busy"));
            return;
        }
        this.busy = true;
        ++this.version;
        this.executor.execute(new Runnable(){

            @Override
            public void run() {
                String error;
                try {
                    error = job.work();
                }
                catch (RuntimeException unexpected) {
                    error = Lang.tr("cloud.error.unreadable", unexpected.getClass().getSimpleName());
                }
                final String result = error;
                CloudConfigs.this.inbox.add(new Runnable(){

                    @Override
                    public void run() {
                        CloudConfigs.this.busy = false;
                        CloudConfigs.this.version++;
                        done.done(result);
                    }
                });
            }
        });
    }

    private Document fetch() {
        Answer answer = this.transport.get(PATH);
        this.lastStatus = answer.status;
        this.lastBody = answer.body;
        if (!answer.ok()) {
            return null;
        }
        Document document = CloudConfigs.parse(answer.body);
        if (document != null) {
            this.profiles = Collections.unmodifiableMap(document.profiles);
            this.rev = document.rev;
            this.updatedAt = Json.parse(answer.body).get("updatedAt").asString(null);
            ++this.version;
        }
        return document;
    }

    private String write(Map<String, JsonValue> next, int seen) {
        String body = CloudConfigs.body(next);
        if (body.getBytes(UTF8).length > 65536) {
            return Lang.tr("cloud.error.full", 64);
        }
        Answer answer = this.transport.put(PATH, body, "\"" + seen + "\"");
        this.lastStatus = answer.status;
        if (answer.status == 412) {
            return CONFLICT;
        }
        if (!answer.ok()) {
            return CloudConfigs.failure(answer.status, answer.body, Lang.tr("cloud.error.save"));
        }
        int saved = Json.parse(answer.body).get("rev").asInt(seen + 1);
        this.profiles = Collections.unmodifiableMap(new LinkedHashMap<String, JsonValue>(next));
        this.rev = saved;
        ++this.version;
        return null;
    }

    static Document parse(String body) {
        JsonValue root;
        JsonValue jsonValue = root = body == null ? JsonValue.NULL : Json.parse(body);
        if (!root.isObject()) {
            return null;
        }
        int rev = root.get("rev").asInt(0);
        LinkedHashMap<String, JsonValue> out = new LinkedHashMap<String, JsonValue>();
        JsonValue stored = root.get("config").get("profiles");
        for (String name : stored.keys()) {
            String clean = HudSettings.profileName(name);
            if (clean == null || !name.equals(clean) || !stored.get(name).isObject() || out.size() >= 64) continue;
            out.put(clean, stored.get(name));
        }
        return new Document(Math.max(0, rev), out);
    }

    static String body(Map<String, JsonValue> profiles) {
        StringBuilder out = new StringBuilder("{\"config\":{\"format\":1,\"profiles\":{");
        boolean first = true;
        for (Map.Entry<String, JsonValue> entry : profiles.entrySet()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append('\"').append(Json.escape(entry.getKey())).append("\":").append(entry.getValue().toJson());
        }
        return out.append("}}}").toString();
    }

    static String failure(int status, String body, String fallback) {
        if (status == 0) {
            return Lang.tr("net.offline", fallback.toLowerCase(Locale.ROOT));
        }
        if (status == 401) {
            return Lang.tr("cloud.error.login");
        }
        String said = ServiceMessage.from(body);
        return said != null ? said : fallback + " (" + status + ")";
    }

    private static final class Document {
        final int rev;
        final Map<String, JsonValue> profiles;

        Document(int rev, Map<String, JsonValue> profiles) {
            this.rev = rev;
            this.profiles = profiles;
        }
    }

    public static interface Transport {
        public Answer get(String var1);

        public Answer put(String var1, String var2, String var3);
    }

    public static interface Settings {
        public HudSettings hud();

        public void save();
    }

    public static interface Done {
        public void done(String var1);
    }

    private static interface Job {
        public String work();
    }

    public static final class Answer {
        public final int status;
        public final String body;

        public Answer(int status, String body) {
            this.status = status;
            this.body = body;
        }

        boolean ok() {
            return this.status >= 200 && this.status < 300;
        }
    }
}

