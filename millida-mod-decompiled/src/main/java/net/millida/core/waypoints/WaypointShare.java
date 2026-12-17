/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.waypoints;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.text.SafeText;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointScope;
import net.millida.core.waypoints.WaypointService;
import net.millida.core.waypoints.WaypointStore;

public final class WaypointShare {
    public static final String PREFIX = "\u27eamark\u27eb";
    static final String SEPARATOR = " \u00b7 ";
    static final int MAX_ADDRESS = 96;
    private static final String OVERWORLD = "minecraft:overworld";
    private static final String NETHER = "minecraft:the_nether";
    private static final String END = "minecraft:the_end";
    private static final Pattern LINE = Pattern.compile("^" + Pattern.quote("\u27eamark\u27eb") + " \u00ab([^\u00ab\u00bb]{1,64})\u00bb (-?[0-9]{1,8}) (-?[0-9]{1,5}) (-?[0-9]{1,8}) \u00b7 ([a-z0-9_.:/\\-]{1,114}) \u00b7 ([^\\s\u00ab\u00bb]{1," + 96 + "})$");
    private static final Pattern DIMENSION = Pattern.compile("[a-z0-9_.\\-]{1,48}:[a-z0-9_./\\-]{1,64}");

    private WaypointShare() {
    }

    public static String text(String scope, Waypoint mark) {
        if (mark == null || !WaypointScope.validKey(scope) || !scope.startsWith("server:")) {
            return null;
        }
        String server = WaypointScope.server(WaypointService.place(scope).substring("server:".length()));
        String dimension = WaypointService.dimension(scope);
        String name = WaypointShare.name(mark.name);
        long x = (long)Math.floor(mark.x);
        long y = (long)Math.floor(mark.y);
        long z = (long)Math.floor(mark.z);
        if (server == null || name.isEmpty() || !DIMENSION.matcher(dimension).matches() || !WaypointStore.inside(x, y, z)) {
            return null;
        }
        String address = server.endsWith(":25565") ? server.substring(0, server.length() - 6) : server;
        return "\u27eamark\u27eb \u00ab" + name + "\u00bb " + x + " " + y + " " + z + SEPARATOR + WaypointShare.shortDimension(dimension) + SEPARATOR + address;
    }

    public static Shared parse(String text) {
        if (text == null || !text.startsWith(PREFIX)) {
            return null;
        }
        Matcher match = LINE.matcher(text);
        if (!match.matches()) {
            return null;
        }
        String name = match.group(1);
        if (!name.equals(WaypointShare.name(name))) {
            return null;
        }
        long x = Long.parseLong(match.group(2));
        long y = Long.parseLong(match.group(3));
        long z = Long.parseLong(match.group(4));
        String dimension = WaypointShare.fullDimension(match.group(5));
        String server = WaypointScope.server(match.group(6));
        if (dimension == null || server == null || !WaypointShare.port(server) || !WaypointStore.inside(x, y, z)) {
            return null;
        }
        return new Shared(name, x, y, z, dimension, server);
    }

    private static boolean port(String server) {
        int port = Integer.parseInt(server.substring(server.lastIndexOf(58) + 1));
        return port >= 1 && port <= 65535;
    }

    static String name(String raw) {
        String clean = SafeText.clean(raw, 32);
        StringBuilder out = new StringBuilder(clean.length());
        for (int i = 0; i < clean.length(); ++i) {
            char c = clean.charAt(i);
            if (c == '\u00ab' || c == '\u00bb') continue;
            out.append(c);
        }
        return out.toString().trim();
    }

    static String shortDimension(String dimension) {
        if (OVERWORLD.equals(dimension)) {
            return "overworld";
        }
        if (NETHER.equals(dimension)) {
            return "nether";
        }
        return END.equals(dimension) ? "end" : dimension;
    }

    static String fullDimension(String token) {
        if ("overworld".equals(token)) {
            return OVERWORLD;
        }
        if ("nether".equals(token)) {
            return NETHER;
        }
        if ("end".equals(token)) {
            return END;
        }
        return DIMENSION.matcher(token).matches() ? token : null;
    }

    public static final class Shared {
        public final String name;
        public final long x;
        public final long y;
        public final long z;
        public final String dimension;
        public final String server;

        Shared(String name, long x, long y, long z, String dimension, String server) {
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
            this.dimension = dimension;
            this.server = server;
        }

        public String scope() {
            return "server:" + this.server + "|" + this.dimension;
        }

        public String address() {
            return this.server.endsWith(":25565") ? this.server.substring(0, this.server.length() - 6) : this.server;
        }

        public boolean savedIn(List<Waypoint> marks) {
            for (Waypoint mark : marks) {
                if (!mark.name.equals(this.name) || (long)Math.floor(mark.x) != this.x || (long)Math.floor(mark.y) != this.y || (long)Math.floor(mark.z) != this.z) continue;
                return true;
            }
            return false;
        }

        public Waypoint preview(int color) {
            return new Waypoint("shared", this.name, this.x, this.y, this.z, color, Waypoint.Kind.MANUAL, 0L, true);
        }
    }
}

