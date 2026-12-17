/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class AnarchyProfile {
    public static final List<String> DOMAINS = Collections.unmodifiableList(Arrays.asList("funtime.su", "holyworld.ru", "holyworld.me", "reallyworld.ru", "reallyworld.me", "spookytime.net", "spookytime.su"));
    public static final List<String> MODULES = Collections.unmodifiableList(Arrays.asList("hitboxes", "target_marker", "sonar", "fullbright", "minimap", "waypoints", "container_preview", "auto_respawn", "auto_reconnect", "autotext", "macros", "freelook", "reach_display", "target_hud"));

    private AnarchyProfile() {
    }

    public static List<String> modulesFor(String address) {
        return AnarchyProfile.covers(address) ? MODULES : Collections.emptyList();
    }

    public static boolean covers(String address) {
        String host = AnarchyProfile.host(address);
        if (host == null) {
            return false;
        }
        for (String domain : DOMAINS) {
            if (!host.equals(domain) && !host.endsWith("." + domain)) continue;
            return true;
        }
        return false;
    }

    static String host(String address) {
        if (address == null) {
            return null;
        }
        String host = address.trim().toLowerCase(Locale.ROOT);
        if (host.startsWith("[")) {
            return null;
        }
        int port = host.indexOf(58);
        if (port >= 0) {
            host = host.substring(0, port);
        }
        while (host.endsWith(".")) {
            host = host.substring(0, host.length() - 1);
        }
        return host.isEmpty() ? null : host;
    }
}

