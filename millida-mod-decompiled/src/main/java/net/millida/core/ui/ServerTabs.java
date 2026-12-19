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
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class ServerTabs {
    public static final String API = "https://api.fabiapps.us.ci/v2";
    public static final String FEATURED_URL = "https://api.fabiapps.us.ci/v2/launcher/servers/featured";
    public static final String SERVER_URL = "https://api.fabiapps.us.ci/v2/rating/servers/";
    public static final int ALL = 0;
    public static final int FEATURED = 1;
    public static final int MINE = 2;
    public static final int TABS = 3;
    public static final String[] TAB_ICONS = new String[]{"textures/gui/servers/all.png", "textures/gui/servers/featured.png", "textures/gui/servers/mine.png"};
    public static final String[] TAB_KEYS = new String[]{"millida.servers.all", "millida.servers.featured", "millida.servers.mine"};
    public static final int MAX_FEATURED = 3;
    public static final int YELLOW = -10166;
    public static final int GREEN = -10826138;
    public static final int BLUE = -12615720;
    public static final int DARK = -15396081;
    public static final int WHITE = -1;
    public static final int HEADER_TEXT = -5725542;
    private static volatile List<Server> featured = Collections.emptyList();
    private static volatile long featuredNext;
    private static volatile boolean fetching;

    private ServerTabs() {
    }

    public static List<Server> featured() {
        return featured;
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
        return new Server(ServerTabs.trim(name), address, featured, false, false, Collections.emptyList());
    }



    public static boolean[] tabs(List<Server> featured) {
        return new boolean[]{true, featured != null && !featured.isEmpty(), true};
    }

    public static List<Row> rows(int tab, List<Server> featured, List<Server> friends, int friendsState) {
        ArrayList<Row> out = new ArrayList<Row>();
        List<Server> paid = featured == null ? Collections.emptyList() : featured;
        if (tab == MINE) {
            out.add(new Row(2, null, null));
        } else if (tab == FEATURED) {
            for (Server each : paid) {
                out.add(new Row(1, null, each));
            }
            if (out.isEmpty()) {
                out.add(new Row(3, "millida.servers.empty.featured", null));
            }
        } else {
            ServerTabs.section(out, "millida.servers.section.featured", paid, 3);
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
        if (!server.players.isEmpty()) {
            String who = server.players.get(0) + (server.players.size() > 1 ? " +" + (server.players.size() - 1) : "");
            out.add(new Badge("millida.servers.badge.playing", who, -12615720, -1));
        }
        return out;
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
            this.hosting = hosting;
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

