/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.function.Consumer;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.menu.MenuApi;
import net.millida.core.menu.ServerRow;
import net.millida.core.menu.StatusPing;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class MenuFeeds {
    static final String CLIENT_TOP_PATH = "/rating/client-top";
    static final int TOP_MAX = 3;
    static final String WALLET_PATH = "/rubies/balance";
    static final String SHARDS_PATH = "/rubies/shards";
    static final String HOSTING_MINE_PATH = "/hosting/servers/me";
    static final String HOSTING_URL = "https://fabiapps.us.ci/hosting?utm_source=fabiclient-mod&utm_medium=menu";
    static final String HOSTING_NEW_URL = "https://fabiapps.us.ci/hosting/new?utm_source=fabiclient-mod&utm_medium=menu";
    private static final int[] NONE = new int[0];
    private static final long WALLET_REFRESH_NANOS = 30000000000L;
    private final MenuApi api;
    private final Executor pool = Executors.newFixedThreadPool(2, new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "FabiClient menu feed");
            thread.setDaemon(true);
            return thread;
        }
    });
    private volatile List<ServerRow> autoAdd = Collections.emptyList();
    private volatile boolean autoAddBusy;
    private volatile int discordReward = 300;
    private volatile int[] wallet = NONE;
    private volatile boolean walletBusy;
    private volatile long walletAt;
    private volatile boolean discordDone;
    private volatile String[][] invite;
    private volatile Ladder ladder;
    private volatile String plan = "";
    private volatile boolean planAsked;

    public MenuFeeds(MenuApi api) {
        this.api = api;
    }

    MenuApi api() {
        return this.api;
    }

    public boolean signedIn() {
        return this.api != null && this.api.signedIn();
    }

    public List<ServerRow> autoAdd() {
        return this.autoAdd;
    }

    public void loadAutoAdd() {
        if (this.api == null || this.autoAddBusy) {
            return;
        }
        this.autoAddBusy = true;
        this.pool.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                try {
                    HttpTransport.Reply reply = MenuFeeds.this.api.get(MenuFeeds.CLIENT_TOP_PATH);
                    if (reply != null && reply.success()) {
                        List<ServerRow> parsed = MenuFeeds.parseAutoAdd(reply.body());
                        for (ServerRow row : parsed) {
                            StatusPing.ask(row);
                        }
                        MenuFeeds.this.autoAdd = MenuFeeds.devRow(parsed);
                    } else {
                        MenuFeeds.this.autoAdd = MenuFeeds.devRow(Collections.emptyList());
                    }
                }
                catch (RuntimeException failed) {
                    MenuFeeds.this.autoAdd = MenuFeeds.devRow(Collections.emptyList());
                }
                finally {
                    MenuFeeds.this.autoAddBusy = false;
                }
            }
        });
    }

    private static List<ServerRow> devRow(List<ServerRow> list) {
        if (list.isEmpty() && System.getProperty("millida.menu.testtop") != null) {
            ArrayList<ServerRow> one = new ArrayList<ServerRow>();
            one.add(new ServerRow(ServerRow.Source.SPONSORED, "Test Server", "test.example.net", -1));
            return one;
        }
        return list;
    }

    static List<ServerRow> parseAutoAdd(String body) {
        JsonValue root = Json.parse(body);
        JsonValue list = root.isArray() ? root : root.get("servers");
        ArrayList<ServerRow> out = new ArrayList<ServerRow>();
        for (JsonValue item : list.items()) {
            String address = item.get("ip").asString(item.get("address").asString(""));
            String name = item.get("name").asString(address);
            if (address.isEmpty() || out.size() >= 3) continue;
            ServerRow row = new ServerRow(ServerRow.Source.SPONSORED, name, address, -1);
            row.online = item.get("online").asInt(-1);
            row.max = item.get("maxOnline").asInt(-1);
            out.add(row);
        }
        Collections.shuffle(out);
        return out;
    }

    void testTop() {
        this.autoAdd = MenuFeeds.devRowAlways();
    }

    private static List<ServerRow> devRowAlways() {
        ArrayList<ServerRow> one = new ArrayList<ServerRow>();
        one.add(new ServerRow(ServerRow.Source.SPONSORED, "Test Server", "test.example.net", -1));
        return one;
    }

    void testWallet(int rubies, int shards) {
        this.wallet = new int[]{rubies, shards};
        this.walletAt = System.nanoTime();
    }

    public boolean discordDone() {
        return this.discordDone;
    }

    static boolean parseDiscordDone(String body) {
        try {
            JsonValue root = Json.parse(body);
            return root.get("linked").asBoolean(false) || root.get("claimed").asBoolean(false);
        }
        catch (RuntimeException unreadable) {
            return false;
        }
    }

    public String[][] invite() {
        String test = System.getProperty("millida.menu.invite");
        if (test != null) {
            return MenuFeeds.parseInvite(test);
        }
        return this.invite;
    }

    public Ladder ladder() {
        String test = System.getProperty("millida.menu.invite");
        if (test != null) {
            return MenuFeeds.parseLadder(test);
        }
        return this.ladder;
    }

    static Ladder parseLadder(String body) {
        try {
            JsonValue root = Json.parse(body);
            ArrayList<String[]> steps = new ArrayList<String[]>();
            for (JsonValue tier : root.get("tiers").items()) {
                StringBuilder perks = new StringBuilder();
                for (JsonValue perk : tier.get("perks").items()) {
                    String name = perk.get("name").asString("");
                    if (name.isEmpty()) continue;
                    perks.append(perks.length() == 0 ? "" : ", ").append(name);
                }
                steps.add(new String[]{String.valueOf(tier.get("friends").asInt(0)), String.valueOf(tier.get("plusDays").asInt(0)), tier.get("chestName").asString(""), perks.toString(), tier.get("granted").asBoolean(false) ? "1" : ""});
            }
            JsonValue next = root.get("next");
            return new Ladder(root.get("qualified").asInt(0), next.get("friends").asInt(0), next.get("left").asInt(0), steps);
        }
        catch (RuntimeException unreadable) {
            return null;
        }
    }

    static String[][] parseInvite(String body) {
        try {
            JsonValue first;
            int days;
            JsonValue root = Json.parse(body);
            String link = root.get("link").asString("");
            if (link.isEmpty()) {
                return null;
            }
            ArrayList<String[]> rows = new ArrayList<String[]>();
            rows.add(new String[]{link});
            JsonValue item = root.get("season").get("item");
            String name = item.get("name").asString("");
            if (!name.isEmpty()) {
                rows.add(new String[]{"item", name, item.get("preview").asString("")});
            }
            if ((days = (first = root.get("tiers").get(0)).get("plusDays").asInt(0)) <= 0) {
                days = root.get("perFriendPlusDays").asInt(0);
            }
            if (days > 0) {
                rows.add(new String[]{"plus", String.valueOf(days)});
            }
            for (JsonValue perk : first.get("perks").items()) {
                String perkName = perk.get("name").asString("");
                if (perkName.isEmpty()) continue;
                rows.add(new String[]{"badge", perkName});
            }
            return (String[][])rows.toArray(new String[0][]);
        }
        catch (RuntimeException unreadable) {
            return null;
        }
    }

    public int discordReward() {
        return this.discordReward;
    }

    static int parseDiscordReward(String body) {
        try {
            JsonValue amount = Json.parse(body).get("amount");
            int value = amount.isNumber() ? amount.asInt(-1) : -1;
            return value > 0 && value < 100000 ? value : -1;
        }
        catch (RuntimeException unreadable) {
            return -1;
        }
    }

    public int[] wallet() {
        String test = System.getProperty("millida.menu.wallet");
        if (test != null) {
            String[] parts = test.split(",");
            try {
                return new int[]{Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim())};
            }
            catch (RuntimeException ignored) {
                return null;
            }
        }
        return this.wallet.length == 2 ? this.wallet : null;
    }

    void async(Runnable task) {
        this.pool.execute(task);
    }

    public void accountChanged() {
        this.walletAt = 0L;
        this.planAsked = false;
        this.loadWallet();
    }

    public String plan() {
        if (!this.planAsked && this.api != null && this.api.signedIn()) {
            this.planAsked = true;
            this.pool.execute(new Runnable(){

                @Override
                public void run() {
                    try {
                        JsonValue root;
                        HttpTransport.Reply reply = MenuFeeds.this.api.get("/launcher/plus");
                        if (reply != null && reply.success() && (root = Json.parse(reply.body())).get("active").asBoolean(false) && root.get("promo").asString("").isEmpty()) {
                            MenuFeeds.this.plan = "DIAMOND".equalsIgnoreCase(root.get("tier").asString("")) ? "diamond" : "plus";
                        }
                    }
                    catch (RuntimeException failed) {
                        MenuFeeds.this.planAsked = false;
                    }
                }
            });
        }
        return this.plan;
    }

    static boolean denied(HttpTransport.Reply reply) {
        return reply != null && reply.status() == 401;
    }

    public void loadWallet() {
        if (this.walletAt == 0L) {
            this.fetchWallet();
        }
    }

    public void refreshWallet() {
        if (this.walletAt == 0L || System.nanoTime() - this.walletAt > 30000000000L) {
            this.fetchWallet();
        }
    }

    private void fetchWallet() {
        if (this.api == null || this.walletBusy || !this.api.signedIn()) {
            return;
        }
        this.walletBusy = true;
        this.walletAt = System.nanoTime();
        this.pool.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                try {
                    HttpTransport.Reply referrals;
                    int sum;
                    HttpTransport.Reply balance = MenuFeeds.this.api.get(MenuFeeds.WALLET_PATH);
                    int rubies = balance != null && balance.success() ? MenuFeeds.parseRubies(balance.body()) : -1;
                    HttpTransport.Reply discord = MenuFeeds.this.api.get("/rubies/discord");
                    int n = sum = discord != null && discord.success() ? MenuFeeds.parseDiscordReward(discord.body()) : -1;
                    if (sum > 0) {
                        MenuFeeds.this.discordReward = sum;
                    }
                    if (discord != null && discord.success() && MenuFeeds.parseDiscordDone(discord.body())) {
                        MenuFeeds.this.discordDone = true;
                    }
                    if (MenuFeeds.this.invite == null && (referrals = MenuFeeds.this.api.get("/launcher/referrals/me")) != null && referrals.success()) {
                        MenuFeeds.access$1202(MenuFeeds.this, MenuFeeds.parseInvite(referrals.body()));
                        MenuFeeds.this.ladder = MenuFeeds.parseLadder(referrals.body());
                    }
                    if (rubies >= 0) {
                        HttpTransport.Reply shards = MenuFeeds.this.api.get(MenuFeeds.SHARDS_PATH);
                        MenuFeeds.access$1402(MenuFeeds.this, new int[]{rubies, shards != null && shards.success() ? MenuFeeds.parseShards(shards.body()) : -1});
                    }
                }
                catch (RuntimeException failed) {
                    MenuFeeds.this.walletAt = System.nanoTime();
                }
                finally {
                    MenuFeeds.this.walletBusy = false;
                }
            }
        });
    }

    public void post(final String path, final String body, final Consumer<HttpTransport.Reply> done) {
        if (this.api == null) {
            return;
        }
        this.pool.execute(new Runnable(){

            @Override
            public void run() {
                HttpTransport.Reply reply;
                try {
                    reply = MenuFeeds.this.api.post(path, body);
                }
                catch (RuntimeException failed) {
                    reply = null;
                }
                done.accept(reply);
            }
        });
    }

    public void hostingTarget(final Consumer<String> done) {
        this.pool.execute(new Runnable(){

            @Override
            public void run() {
                String url = MenuFeeds.HOSTING_URL;
                try {
                    HttpTransport.Reply reply;
                    if (MenuFeeds.this.api != null && MenuFeeds.this.api.signedIn() && (reply = MenuFeeds.this.api.get(MenuFeeds.HOSTING_MINE_PATH)) != null && reply.success()) {
                        JsonValue list;
                        JsonValue root = Json.parse(reply.body());
                        JsonValue jsonValue = list = root.isArray() ? root : root.get("servers");
                        if (list.size() == 0) {
                            url = MenuFeeds.HOSTING_NEW_URL;
                        }
                    }
                }
                catch (RuntimeException failed) {
                    url = MenuFeeds.HOSTING_URL;
                }
                done.accept(url);
            }
        });
    }

    static int parseRubies(String body) {
        JsonValue value = Json.parse(body).get("balance");
        return value.isNumber() ? Math.max(0, value.asInt(0)) : -1;
    }

    static int parseShards(String body) {
        JsonValue value = Json.parse(body).get("shards");
        return value.isNumber() ? Math.max(0, value.asInt(0)) : -1;
    }

    static /* synthetic */ String[][] access$1202(MenuFeeds x0, String[][] x1) {
        x0.invite = x1;
        return x1;
    }

    static /* synthetic */ int[] access$1402(MenuFeeds x0, int[] x1) {
        x0.wallet = x1;
        return x1;
    }

    public static final class Ladder {
        public final int qualified;
        public final int nextFriends;
        public final int nextLeft;
        public final List<String[]> steps;

        Ladder(int qualified, int nextFriends, int nextLeft, List<String[]> steps) {
            this.qualified = qualified;
            this.nextFriends = nextFriends;
            this.nextLeft = nextLeft;
            this.steps = steps;
        }
    }
}

