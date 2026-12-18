/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.pass;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class SeasonPass {
    public static final String DAILY = "/rubies/daily?streak=2";
    public static final String CLAIM_ALL = "/rubies/daily/claim-all";
    public static final String PROGRESS = "/rubies/progress";
    public static final long FRESH_MILLIS = 60000L;
    public static final long RETRY_MILLIS = 15000L;
    static final int MAX_COLUMNS = 64;
    static final int MAX_REWARDS = 4;
    static final int MAX_TASKS = 20;
    static final int MAX_TEXT = 80;
    private static volatile SeasonPass current;
    private final Transport transport;
    private final Executor executor;
    private final SignedIn signedIn;
    private volatile View view = View.EMPTY;
    private volatile boolean newYear;
    private volatile List<Task> tasks = Collections.emptyList();
    private volatile Status status = Status.LOADING;
    private volatile boolean busy;
    private volatile boolean claiming;
    private volatile long loadedAt;
    private volatile String failure;

    public SeasonPass(Transport transport, Executor executor, SignedIn signedIn) {
        this.transport = transport;
        this.executor = executor;
        this.signedIn = signedIn;
    }

    public static void start(Transport transport, Executor executor, SignedIn signedIn) {
        current = new SeasonPass(transport, executor, signedIn);
    }

    public static SeasonPass get() {
        return current;
    }

    public View view() {
        return this.view;
    }

    public boolean newYear() {
        return this.newYear;
    }

    static boolean newYear(String body) {
        if (body == null) {
            return false;
        }
        JsonValue root = Json.parse(body);
        return root.isObject() && "newyear".equals(root.get("season").get("theme").asString(""));
    }

    public List<Task> tasks() {
        return this.tasks;
    }

    public Status status() {
        return this.status;
    }

    public boolean claiming() {
        return this.claiming;
    }

    public String takeFailure() {
        String out = this.failure;
        this.failure = null;
        return out;
    }

    public void refresh(long now, boolean force) {
        long wait;
        if (this.busy) {
            return;
        }
        if (!this.signedIn.signedIn()) {
            this.status = Status.SIGNED_OUT;
            return;
        }
        long age = now - this.loadedAt;
        long l = wait = this.status == Status.READY ? 60000L : 15000L;
        if (!force && this.loadedAt != 0L && age < wait) {
            return;
        }
        this.busy = true;
        this.loadedAt = now;
        this.run(new Runnable(){

            @Override
            public void run() {
                try {
                    SeasonPass.this.load();
                }
                finally {
                    SeasonPass.this.busy = false;
                }
            }
        });
    }

    public void claim() {
        if (this.claiming || this.status != Status.READY || !this.view.claimable()) {
            return;
        }
        this.claiming = true;
        final String path = this.view.seasonal() ? CLAIM_ALL : "/rubies/daily/claim";
        this.run(new Runnable(){

            @Override
            public void run() {
                try {
                    HttpTransport.Reply reply = SeasonPass.this.transport.post(path, "{}");
                    if (reply != null && reply.success()) {
                        SeasonPass.this.view = SeasonPass.parseDaily(reply.body());
                        SeasonPass.this.newYear = SeasonPass.newYear(reply.body());
                    } else {
                        SeasonPass.this.failure = SeasonPass.verdict(reply);
                    }
                }
                finally {
                    SeasonPass.this.claiming = false;
                }
            }
        });
    }

    public void claimTask(final String code) {
        if (this.claiming || code == null || !code.matches("[A-Za-z0-9_.:-]{1,64}")) {
            return;
        }
        this.claiming = true;
        this.run(new Runnable(){

            @Override
            public void run() {
                try {
                    HttpTransport.Reply reply = SeasonPass.this.transport.post("/rubies/progress/" + SeasonPass.encode(code) + "/claim", "{}");
                    if (reply == null || !reply.success()) {
                        SeasonPass.this.failure = SeasonPass.verdict(reply);
                        return;
                    }
                    HttpTransport.Reply list = SeasonPass.this.transport.get(SeasonPass.PROGRESS);
                    if (list != null && list.success()) {
                        SeasonPass.this.tasks = SeasonPass.parseTasks(list.body());
                    }
                }
                finally {
                    SeasonPass.this.claiming = false;
                }
            }
        });
    }

    private void run(Runnable task) {
        try {
            this.executor.execute(task);
        }
        catch (RejectedExecutionException refused) {
            this.busy = false;
            this.claiming = false;
        }
    }

    void load() {
        HttpTransport.Reply daily = this.transport.get(DAILY);
        Status verdict = SeasonPass.statusOf(daily);
        if (verdict == Status.OFFLINE && this.status == Status.READY) {
            return;
        }
        if (verdict != Status.READY) {
            this.status = verdict;
            return;
        }
        this.view = SeasonPass.parseDaily(daily.body());
        this.newYear = SeasonPass.newYear(daily.body());
        HttpTransport.Reply progress = this.transport.get(PROGRESS);
        if (progress != null && progress.success()) {
            this.tasks = SeasonPass.parseTasks(progress.body());
        }
        this.status = Status.READY;
    }

    static Status statusOf(HttpTransport.Reply reply) {
        if (reply == null || reply.status() == 0 || reply.status() >= 500 || reply.status() == 429) {
            return Status.OFFLINE;
        }
        if (reply.status() == 401) {
            return Status.SIGNED_OUT;
        }
        if (reply.status() == 403 || reply.status() == 404) {
            return Status.DENIED;
        }
        return reply.success() ? Status.READY : Status.OFFLINE;
    }

    static String verdict(HttpTransport.Reply reply) {
        if (reply == null || reply.status() == 0 || reply.status() >= 500) {
            return "offline";
        }
        if (reply.status() == 403) {
            String message = Json.parse(reply.body()).get("message").asString("");
            return message.toLowerCase(Locale.ROOT).contains("plus") ? "plus" : "denied";
        }
        return "refused";
    }

    public static View parseDaily(String body) {
        JsonValue root = Json.parse(body);
        if (!root.isObject()) {
            return View.EMPTY;
        }
        boolean plus = root.get("plus").asBoolean(false);
        boolean claimedToday = root.get("claimedToday").asBoolean(false);
        int streak = Math.max(0, root.get("streak").asInt(0));
        JsonValue season = root.get("season");
        JsonValue ladder = root.get("ladder");
        boolean festive = "newyear".equals(season.get("theme").asString("")) && ladder.get("steps").isArray() && ladder.get("steps").size() > 0;
        String endsAt = SeasonPass.clip(season.get("endsAt").asString(null));
        if (festive) {
            ArrayList<Column> columns = new ArrayList<Column>();
            JsonValue steps = ladder.get("steps");
            for (int i = 0; i < steps.size() && columns.size() < 64; ++i) {
                JsonValue step = steps.get(i);
                columns.add(new Column(step.get("at").asInt(i + 1), SeasonPass.rewards(step.get("free")), Cell.of(step.get("freeState").asString("")), SeasonPass.rewards(step.get("plus")), Cell.of(step.get("plusState").asString(""))));
            }
            int fire = Math.max(0, ladder.get("fire").asInt(0));
            int last = Math.max(fire, ladder.get("final").asInt(columns.isEmpty() ? 0 : ((Column)columns.get((int)(columns.size() - 1))).mark));
            return new View(fire, last, endsAt, plus, true, claimedToday, streak, Collections.unmodifiableList(columns));
        }
        JsonValue track = root.get("track");
        ArrayList<Column> columns = new ArrayList<Column>();
        for (int i = 0; i < track.size() && columns.size() < 64; ++i) {
            JsonValue day = track.get(i);
            columns.add(new Column(day.get("day").asInt(i + 1), SeasonPass.rewards(day.get("free")), Cell.of(day.get("freeState").asString("")), SeasonPass.rewards(day.get("plus")), Cell.of(day.get("plusState").asString(""))));
        }
        int level = season.isObject() ? Math.max(0, season.get("day").asInt(0)) : Math.max(0, root.get("cycleDay").asInt(0));
        int levels = season.isObject() ? Math.max(columns.size(), season.get("cells").asInt(columns.size())) : Math.max(columns.size(), root.get("cycle").size());
        return new View(level, Math.max(level, levels), endsAt, plus, false, claimedToday, streak, Collections.unmodifiableList(columns));
    }

    static List<Reward> rewards(JsonValue list) {
        ArrayList<Reward> out = new ArrayList<Reward>();
        for (int i = 0; i < list.size() && out.size() < 4; ++i) {
            JsonValue reward = list.get(i);
            String kind = reward.get("kind").asString("");
            if (kind.isEmpty()) continue;
            JsonValue item = reward.get("item");
            out.add(new Reward(SeasonPass.clip(kind), Math.max(0, reward.get("amount").asInt(0)), SeasonPass.clip(reward.get("tier").asString(reward.get("rarity").asString(""))), SeasonPass.clip(item.get("name").asString(""))));
        }
        return Collections.unmodifiableList(out);
    }

    public static List<Task> parseTasks(String body) {
        JsonValue items = Json.parse(body).get("items");
        ArrayList<Task> out = new ArrayList<Task>();
        for (int i = 0; i < items.size() && out.size() < 20; ++i) {
            JsonValue item = items.get(i);
            String code = item.get("code").asString("");
            String title = SeasonPass.clip(item.get("title").asString(""));
            if (code.isEmpty() || title.isEmpty()) continue;
            out.add(new Task(code, title, Math.max(0.0, item.get("hours").asDouble(0.0)), Math.max(0.0, item.get("hoursDone").asDouble(0.0)), Math.max(0, item.get("rubies").asInt(0)), item.get("done").asBoolean(false), item.get("claimed").asBoolean(false)));
        }
        return Collections.unmodifiableList(out);
    }

    static String clip(String raw) {
        if (raw == null) {
            return null;
        }
        String text = raw.trim();
        return text.length() > 80 ? text.substring(0, 80) : text;
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8");
        }
        catch (UnsupportedEncodingException impossible) {
            return value;
        }
    }

    public static final class View {
        public static final View EMPTY = new View(0, 0, null, false, false, false, 0, Collections.emptyList());
        public final int level;
        public final int levels;
        public final String endsAt;
        public final boolean plus;
        public final boolean festive;
        public final boolean claimedToday;
        public final int streak;
        public final List<Column> columns;

        View(int level, int levels, String endsAt, boolean plus, boolean festive, boolean claimedToday, int streak, List<Column> columns) {
            this.level = level;
            this.levels = levels;
            this.endsAt = endsAt;
            this.plus = plus;
            this.festive = festive;
            this.claimedToday = claimedToday;
            this.streak = streak;
            this.columns = columns;
        }

        public int ready() {
            int count = 0;
            for (Column column : this.columns) {
                if (column.freeState == Cell.READY) {
                    ++count;
                }
                if (column.plusState != Cell.READY) continue;
                ++count;
            }
            return count;
        }

        public boolean seasonal() {
            return !this.columns.isEmpty();
        }

        public boolean claimable() {
            return this.seasonal() ? this.ready() > 0 : !this.claimedToday;
        }
    }

    public static interface Transport {
        public HttpTransport.Reply get(String var1);

        public HttpTransport.Reply post(String var1, String var2);
    }

    public static enum Status {
        LOADING,
        READY,
        SIGNED_OUT,
        DENIED,
        OFFLINE;

    }

    public static interface SignedIn {
        public boolean signedIn();
    }

    public static final class Column {
        public final int mark;
        public final List<Reward> free;
        public final Cell freeState;
        public final List<Reward> plus;
        public final Cell plusState;

        Column(int mark, List<Reward> free, Cell freeState, List<Reward> plus, Cell plusState) {
            this.mark = mark;
            this.free = free;
            this.freeState = freeState;
            this.plus = plus;
            this.plusState = plusState;
        }
    }

    public static enum Cell {
        CLAIMED,
        READY,
        LOCKED,
        FUTURE,
        MISSED;


        static Cell of(String raw) {
            if ("claimed".equals(raw)) {
                return CLAIMED;
            }
            if ("ready".equals(raw)) {
                return READY;
            }
            if ("locked".equals(raw)) {
                return LOCKED;
            }
            if ("missed".equals(raw)) {
                return MISSED;
            }
            return FUTURE;
        }
    }

    public static final class Reward {
        public final String kind;
        public final int amount;
        public final String tier;
        public final String name;

        Reward(String kind, int amount, String tier, String name) {
            this.kind = kind;
            this.amount = amount;
            this.tier = tier;
            this.name = name;
        }
    }

    public static final class Task {
        public final String code;
        public final String title;
        public final double hours;
        public final double done;
        public final int rubies;
        public final boolean finished;
        public final boolean claimed;

        Task(String code, String title, double hours, double done, int rubies, boolean finished, boolean claimed) {
            this.code = code;
            this.title = title;
            this.hours = hours;
            this.done = done;
            this.rubies = rubies;
            this.finished = finished;
            this.claimed = claimed;
        }
    }
}

