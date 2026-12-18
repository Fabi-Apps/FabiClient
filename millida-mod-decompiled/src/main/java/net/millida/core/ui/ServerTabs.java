/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.TreeMap;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class ServerTabs {
    public static final String API = "https://api.millida.net/v2";
    public static final String FEATURED_URL = "https://api.millida.net/v2/launcher/servers/featured";
    public static final String SERVER_URL = "https://api.millida.net/v2/rating/servers/";
    public static final String FRIENDS_HOSTING_PATH = "/friends/hosting-servers";
    public static final String HOSTING_LINK = "https://millida.net/hosting?utm_source=mod&utm_medium=friends_tab";
    public static final String HOSTING_DOMAIN = ".millida.host";
    public static final int ALL = 0;
    public static final int FEATURED = 1;
    public static final int FRIENDS = 2;
    public static final int MINE = 3;
    public static final int TABS = 4;
    public static final String[] TAB_ICONS = new String[]{"textures/gui/servers/all.png", "textures/gui/servers/featured.png", "textures/gui/servers/friends.png", "textures/gui/servers/mine.png"};
    public static final String[] TAB_KEYS = new String[]{"millida.servers.all", "millida.servers.featured", "millida.servers.friends", "millida.servers.mine"};
    public static final int MAX_FEATURED = 3;
    public static final int ALL_FRIENDS = 5;
    static final int MAX_FRIEND_SERVERS = 40;
    static final int MAX_JSON = 524288;
    static final long REFRESH_MILLIS = 300000L;
    static final long MISSING_MILLIS = 900000L;
    static final long FAILED_MILLIS = 60000L;
    public static final int YELLOW = -10166;
    public static final int GREEN = -10826138;
    public static final int BLUE = -12615720;
    public static final int DARK = -15396081;
    public static final int WHITE = -1;
    public static final int HEADER_TEXT = -5725542;
    private static volatile List<Server> featured = Collections.emptyList();
    private static volatile List<Server> friendsHosting = Collections.emptyList();
    private static volatile long featuredNext;
    private static volatile long hostingNext;
    private static volatile boolean fetching;
    public static final int FRIENDS_SIGNED_OUT = 0;
    public static final int FRIENDS_OK = 1;
    public static final int FRIENDS_FAILED = 2;
    public static final int FRIENDS_LOADING = 3;

    private ServerTabs() {
    }

    public static List<Server> featured() {
        return featured;
    }

    public static void refresh(long now, final FriendsFeed feed) {
        if (fetching || now < featuredNext && (feed == null || now < hostingNext)) {
            return;
        }
        fetching = true;
        final boolean wantFeatured = now >= featuredNext;
        final boolean wantHosting = feed != null && now >= hostingNext;
        Thread thread = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    if (wantFeatured) {
                        ServerTabs.loadFeatured();
                    }
                    if (wantHosting) {
                        ServerTabs.loadFriendsHosting(feed);
                    }
                }
                catch (Exception | LinkageError unavailable) {
                    featuredNext = System.currentTimeMillis() + 60000L;
                }
                finally {
                    fetching = false;
                }
            }
        }, "millida-server-tabs");
        thread.setDaemon(true);
        thread.start();
    }

    private static void loadFeatured() throws Exception {
        long now = System.currentTimeMillis();
        int[] status = new int[1];
        String body = ServerTabs.download(FEATURED_URL, status);
        if (body == null) {
            featured = Collections.emptyList();
            featuredNext = now + (status[0] == 404 ? 900000L : 60000L);
            return;
        }
        ArrayList<Server> read = new ArrayList<Server>();
        for (Place place : ServerTabs.featuredPlaces(body)) {
            Server server = ServerTabs.ratingServer(ServerTabs.download(SERVER_URL + place.slug, new int[1]), true);
            if (server == null || ServerTabs.indexOf(read, server.address) >= 0) continue;
            read.add(server.withPlace(place.slot, place.id));
        }
        featured = Collections.unmodifiableList(read);
        featuredNext = now + 300000L;
    }

    private static void loadFriendsHosting(FriendsFeed feed) {
        long now = System.currentTimeMillis();
        HttpTransport.Reply reply = feed.read(FRIENDS_HOSTING_PATH);
        if (reply == null || !reply.success()) {
            friendsHosting = Collections.emptyList();
            hostingNext = now + (reply != null && reply.status() == 404 ? 900000L : 60000L);
            return;
        }
        friendsHosting = ServerTabs.friendsHosting(reply.body());
        hostingNext = now + 300000L;
    }

    public static List<Place> featuredPlaces(String json) {
        JsonValue slots;
        ArrayList<Place> out = new ArrayList<Place>();
        JsonValue jsonValue = slots = json == null ? JsonValue.NULL : Json.parse(json).get("slots");
        if (!slots.isArray()) {
            return out;
        }
        TreeMap<Integer, Place> byPlace = new TreeMap<Integer, Place>();
        HashSet<String> seen = new HashSet<String>();
        for (JsonValue each : slots.items()) {
            String slug = each.get("slug").asString("").trim();
            int position = each.get("position").asInt(0);
            String id = each.get("id").asString("").trim();
            if (id.isEmpty()) {
                id = each.get("serverId").asString("").trim();
            }
            if (!id.matches("[A-Za-z0-9_-]{1,64}")) {
                id = slug;
            }
            if (position < 1 || position > 3 || !slug.matches("[A-Za-z0-9_-]{1,64}") || byPlace.containsKey(position) || !seen.add(slug)) continue;
            byPlace.put(position, new Place(position, id, slug));
        }
        out.addAll(byPlace.values());
        return out;
    }

    public static List<String> featuredSlugs(String json) {
        ArrayList<String> out = new ArrayList<String>();
        for (Place place : ServerTabs.featuredPlaces(json)) {
            out.add(place.slug);
        }
        return out;
    }

    public static Server ratingServer(String json, boolean featured) {
        if (json == null) {
            return null;
        }
        JsonValue root = Json.parse(json);
        JsonValue server = root.get("server").isObject() ? root.get("server") : root;
        String name = server.get("name").asString("").trim();
        String ip = server.get("ip").asString("").trim();
        if (name.isEmpty() || !ServerTabs.validAddress(ip)) {
            return null;
        }
        int port = server.get("port").asInt(25565);
        String address = port == 25565 || port <= 0 || port > 65535 ? ip : ip + ":" + port;
        return new Server(ServerTabs.trim(name), address, featured, server.get("onMillidaHosting").asBoolean(false), false, Collections.emptyList());
    }

    public static List<Server> friendsHosting(String json) {
        JsonValue list;
        ArrayList<Server> out = new ArrayList<Server>();
        JsonValue jsonValue = list = json == null ? JsonValue.NULL : Json.parse(json).get("servers");
        if (!list.isArray()) {
            return out;
        }
        for (JsonValue each : list.items()) {
            String address = each.get("address").asString("").trim();
            if (!ServerTabs.joinable(address) || ServerTabs.indexOf(out, address) >= 0 || out.size() >= 40) continue;
            String name = each.get("name").asString("").trim();
            out.add(new Server(ServerTabs.trim(name.isEmpty() ? address : name), address, false, true, true, Collections.emptyList()));
        }
        return Collections.unmodifiableList(out);
    }

    public static List<Server> friendServers(List<Server> hosting, List<FriendsCodec.Friend> friends) {
        ArrayList<Server> out = new ArrayList<Server>(hosting == null ? Collections.emptyList() : hosting);
        if (friends == null) {
            return out;
        }
        for (FriendsCodec.Friend friend : friends) {
            if (!friend.online || !friend.playing || !ServerTabs.joinable(friend.serverIp)) continue;
            List<String> nick = Collections.singletonList(friend.gameNick != null ? friend.gameNick : friend.nickname);
            int at = ServerTabs.indexOf(out, friend.serverIp);
            if (at >= 0) {
                out.set(at, ((Server)out.get(at)).withPlayers(nick));
                continue;
            }
            if (out.size() >= 40) continue;
            String name = friend.serverName == null || friend.serverName.trim().isEmpty() ? friend.serverIp : friend.serverName.trim();
            out.add(new Server(ServerTabs.trim(name), friend.serverIp, false, false, false, nick));
        }
        return out;
    }

    public static List<Server> friendServers(FriendsFeed feed) {
        return ServerTabs.friendServers(friendsHosting, feed == null ? null : feed.friends());
    }

    public static boolean[] tabs(List<Server> featured) {
        return new boolean[]{true, featured != null && !featured.isEmpty(), true, true};
    }

    public static List<Row> rows(int tab, List<Server> featured, List<Server> friends, boolean signedIn) {
        return ServerTabs.rows(tab, featured, friends, signedIn ? 1 : 0);
    }

    public static int friendsState(boolean signedIn, boolean loaded, String error) {
        if (!signedIn) {
            return 0;
        }
        if (loaded) {
            return 1;
        }
        return error != null ? 2 : 3;
    }

    public static List<Row> rows(int tab, List<Server> featured, List<Server> friends, int friendsState) {
        List<Server> theirs;
        ArrayList<Row> out = new ArrayList<Row>();
        List<Server> paid = featured == null ? Collections.emptyList() : featured;
        List<Server> list = theirs = friends == null ? Collections.<Server>emptyList() : friends;
        if (tab == 3) {
            out.add(new Row(2, null, null));
        } else if (tab == 1) {
            for (Server each : ServerTabs.merged(paid, theirs)) {
                out.add(new Row(1, null, each));
            }
            if (out.isEmpty()) {
                out.add(new Row(3, "millida.servers.empty.featured", null));
            }
        } else if (tab == 2) {
            if (friendsState == 0) {
                out.add(new Row(3, "millida.servers.empty.signed_out", null));
                return out;
            }
            if (friendsState == 2) {
                out.add(new Row(3, "millida.servers.empty.failed", null));
                return out;
            }
            if (friendsState == 3) {
                return out;
            }
            ServerTabs.section(out, "millida.servers.section.friends_hosting", ServerTabs.owned(theirs, true), Integer.MAX_VALUE);
            ServerTabs.section(out, "millida.servers.section.friends_playing", ServerTabs.owned(theirs, false), Integer.MAX_VALUE);
            if (out.isEmpty()) {
                out.add(new Row(3, "millida.servers.empty.friends", null));
            }
        } else {
            List<Server> top = ServerTabs.merged(paid, theirs);
            ServerTabs.section(out, "millida.servers.section.featured", top, 3);
            ArrayList<Server> rest = new ArrayList<Server>();
            for (Server each : theirs) {
                if (ServerTabs.indexOf(top, each.address) >= 0) continue;
                rest.add(each);
            }
            ServerTabs.section(out, "millida.servers.section.friends", rest, 5);
            if (!out.isEmpty()) {
                out.add(new Row(0, "millida.servers.section.mine", null));
            }
            out.add(new Row(2, null, null));
        }
        return out;
    }

    public static List<Badge> badges(Server server) {
        ArrayList<Badge> out = new ArrayList<Badge>();
        if (server.featured) {
            out.add(new Badge("millida.servers.badge.featured", null, -10166, -15396081));
        }
        if (server.hosting) {
            out.add(new Badge("millida.servers.badge.hosting", null, -10826138, -15396081));
        }
        if (!server.players.isEmpty()) {
            String who = server.players.get(0) + (server.players.size() > 1 ? " +" + (server.players.size() - 1) : "");
            out.add(new Badge("millida.servers.badge.playing", who, -12615720, -1));
        }
        return out;
    }

    public static int friendsPlaying(List<Server> friends) {
        int count = 0;
        for (Server each : friends) {
            count += each.players.size();
        }
        return count;
    }

    public static String key(String address) {
        if (address == null) {
            return "";
        }
        String clean = address.trim().toLowerCase(Locale.ROOT);
        if (clean.endsWith(":25565")) {
            clean = clean.substring(0, clean.length() - 6);
        }
        while (clean.endsWith(".")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        return clean;
    }

    public static boolean onHosting(String address) {
        String host = ServerTabs.key(address);
        int colon = host.indexOf(58);
        host = colon < 0 ? host : host.substring(0, colon);
        return host.endsWith(HOSTING_DOMAIN);
    }

    static boolean validAddress(String address) {
        return address != null && address.matches("[A-Za-z0-9._-]{1,253}(:[0-9]{1,5})?");
    }

    static boolean joinable(String address) {
        if (!ServerTabs.validAddress(address)) {
            return false;
        }
        String host = ServerTabs.key(address);
        int colon = host.indexOf(58);
        String string = host = colon < 0 ? host : host.substring(0, colon);
        if (host.equals("localhost") || host.startsWith("127.") || host.startsWith("10.") || host.startsWith("192.168.") || host.startsWith("0.") || host.startsWith("169.254.")) {
            return false;
        }
        if (host.startsWith("172.")) {
            String[] parts = host.split("\\.");
            try {
                int second = parts.length > 1 ? Integer.parseInt(parts[1]) : -1;
                return second < 16 || second > 31;
            }
            catch (NumberFormatException name) {
                return true;
            }
        }
        return true;
    }

    private static void section(List<Row> out, String key, List<Server> servers, int limit) {
        if (servers.isEmpty()) {
            return;
        }
        out.add(new Row(0, key, null));
        for (int i = 0; i < servers.size() && i < limit; ++i) {
            out.add(new Row(1, null, servers.get(i)));
        }
    }

    private static List<Server> merged(List<Server> paid, List<Server> theirs) {
        ArrayList<Server> out = new ArrayList<Server>();
        for (Server each : paid) {
            int at = ServerTabs.indexOf(theirs, each.address);
            out.add(at < 0 ? each : each.withPlayers(theirs.get((int)at).players));
        }
        return out;
    }

    private static List<Server> owned(List<Server> servers, boolean owned) {
        ArrayList<Server> out = new ArrayList<Server>();
        for (Server each : servers) {
            if (each.friendOwned != owned) continue;
            out.add(each);
        }
        return out;
    }

    static int indexOf(List<Server> servers, String address) {
        String wanted = ServerTabs.key(address);
        for (int i = 0; i < servers.size(); ++i) {
            if (!ServerTabs.key(servers.get((int)i).address).equals(wanted)) continue;
            return i;
        }
        return -1;
    }

    private static String trim(String name) {
        return name.length() > 40 ? name.substring(0, 40) : name;
    }

    static void reset(List<Server> paid, List<Server> hosting) {
        featured = paid;
        friendsHosting = hosting;
    }

    /*
     * Exception decompiling
     */
    private static String download(String url, int[] status) throws Exception {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Tried to end blocks [11[WHILELOOP]], but top level block is 4[TRYBLOCK]
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.processEndingBlocks(Op04StructuredStatement.java:435)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:484)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    public static final class Place {
        public final int slot;
        public final String id;
        public final String slug;

        Place(int slot, String id, String slug) {
            this.slot = slot;
            this.id = id;
            this.slug = slug;
        }
    }

    public static final class Server {
        public final String name;
        public final String address;
        public final boolean featured;
        public final boolean hosting;
        public final boolean friendOwned;
        public final List<String> players;
        public final int slot;
        public final String serverId;

        public Server(String name, String address, boolean featured, boolean hosting, boolean friendOwned, List<String> players) {
            this(name, address, featured, hosting, friendOwned, players, 0, null);
        }

        Server(String name, String address, boolean featured, boolean hosting, boolean friendOwned, List<String> players, int slot, String serverId) {
            this.slot = slot;
            this.serverId = serverId;
            this.name = name;
            this.address = address;
            this.featured = featured;
            this.hosting = hosting || ServerTabs.onHosting(address);
            this.friendOwned = friendOwned;
            this.players = Collections.unmodifiableList(new ArrayList<String>(players));
        }

        Server withPlayers(List<String> more) {
            ArrayList<String> all = new ArrayList<String>(this.players);
            for (String each : more) {
                if (all.contains(each)) continue;
                all.add(each);
            }
            return new Server(this.name, this.address, this.featured, this.hosting, this.friendOwned, all, this.slot, this.serverId);
        }

        Server withPlace(int place, String id) {
            return new Server(this.name, this.address, this.featured, this.hosting, this.friendOwned, this.players, place, id);
        }
    }

    public static final class Row {
        public static final int HEADER = 0;
        public static final int SERVER = 1;
        public static final int OWN = 2;
        public static final int EMPTY = 3;
        public final int kind;
        public final String key;
        public final Server server;

        Row(int kind, String key, Server server) {
            this.kind = kind;
            this.key = key;
            this.server = server;
        }
    }

    public static final class Badge {
        public final String key;
        public final String argument;
        public final int background;
        public final int text;

        Badge(String key, String argument, int background, int text) {
            this.key = key;
            this.argument = argument;
            this.background = background;
            this.text = text;
        }
    }
}

