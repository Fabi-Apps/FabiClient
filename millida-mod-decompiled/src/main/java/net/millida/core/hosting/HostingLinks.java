/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hosting;

public final class HostingLinks {
    static final String ROOT = "https://millida.net/hosting";
    static final String MARKS = "utm_source=mod&utm_medium=hosting_panel";
    public static final String FILES = "files";
    public static final String TARIFF = "tariff";
    public static final String BACKUPS = "backups";
    public static final String CONSOLE = "console";
    public static final String PLAYERS = "players";
    public static final String SETTINGS = "settings";

    private HostingLinks() {
    }

    public static String hosting() {
        return "https://millida.net/hosting?utm_source=mod&utm_medium=hosting_panel";
    }

    public static String server(String id, String tab) {
        StringBuilder out = new StringBuilder(ROOT).append("/s/").append(HostingLinks.encode(id)).append('?');
        if (tab != null && !tab.isEmpty()) {
            out.append("tab=").append(HostingLinks.encode(tab)).append('&');
        }
        return out.append(MARKS).append("&utm_content=").append(tab == null || tab.isEmpty() ? "server" : HostingLinks.encode(tab)).toString();
    }

    static String encode(String raw) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < raw.length(); ++i) {
            char c = raw.charAt(i);
            if (!(c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '-') && c != '_') continue;
            out.append(c);
        }
        return out.toString();
    }
}

