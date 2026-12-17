/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.waypoints;

import java.net.IDN;
import java.util.Locale;
import net.millida.core.text.SafeText;

public final class WaypointScope {
    public static final int MAX_KEY_LENGTH = 200;
    static final int MAX_PART_LENGTH = 96;
    static final String DEFAULT_DIMENSION = "minecraft:overworld";

    private WaypointScope() {
    }

    public static String key(String server, String world, String dimension) {
        String level;
        String place = WaypointScope.server(server);
        place = place == null ? ((level = WaypointScope.part(world)) == null ? null : "local:" + level) : "server:" + place;
        if (place == null) {
            return null;
        }
        return place + "|" + WaypointScope.dimension(dimension);
    }

    static String server(String raw) {
        if (raw == null) {
            return null;
        }
        String address = raw.trim().toLowerCase(Locale.ROOT);
        while (address.endsWith(".")) {
            address = address.substring(0, address.length() - 1);
        }
        if (address.isEmpty() || address.length() > 96) {
            return null;
        }
        String host = address;
        String port = "25565";
        int colon = address.lastIndexOf(58);
        if (colon > 0 && address.indexOf(58) == colon) {
            host = address.substring(0, colon);
            port = address.substring(colon + 1);
            if (!port.matches("[0-9]{1,5}")) {
                return null;
            }
        }
        try {
            host = IDN.toASCII(host, 1).toLowerCase(Locale.ROOT);
        }
        catch (IllegalArgumentException malformed) {
            return null;
        }
        if (!host.matches("[a-z0-9._\\-\\[\\]]{1,90}")) {
            return null;
        }
        return host + ":" + Integer.parseInt(port);
    }

    static String dimension(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return DEFAULT_DIMENSION;
        }
        String clean = raw.trim().toLowerCase(Locale.ROOT);
        if (clean.indexOf(58) < 0) {
            clean = "minecraft:" + clean;
        }
        return clean.matches("[a-z0-9_.\\-]{1,48}:[a-z0-9_./\\-]{1,64}") ? clean : DEFAULT_DIMENSION;
    }

    static String part(String raw) {
        if (raw == null) {
            return null;
        }
        String text = SafeText.clean(raw, 96);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            if (!Character.isLetterOrDigit(c) && c != ' ' && c != '-' && c != '_' && c != '.') continue;
            out.append(c);
        }
        String clean = out.toString().trim();
        return clean.isEmpty() ? null : clean;
    }

    public static boolean validKey(String key) {
        if (key == null || key.isEmpty() || key.length() > 200 || key.indexOf(124) < 0) {
            return false;
        }
        if (!key.startsWith("server:") && !key.startsWith("local:")) {
            return false;
        }
        for (int i = 0; i < key.length(); ++i) {
            char c = key.charAt(i);
            if (!Character.isISOControl(c) && c != '\u00a7') continue;
            return false;
        }
        return true;
    }
}

