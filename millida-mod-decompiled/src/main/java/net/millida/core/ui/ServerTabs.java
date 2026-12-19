/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.ui;

import java.util.ArrayList;
import java.util.Locale;

/** Small presentation helpers for the vanilla server list and the player's saved servers. */
public final class ServerTabs {
    public static final int ALL = 0;
    /** Reserved state for the separate "my servers" button; it is not a ranking tab. */
    public static final int MINE = 1;
    public static final int TABS = 2;
    public static final String[] TAB_ICONS = new String[]{"textures/gui/servers/all.png"};
    public static final String[] TAB_KEYS = new String[]{"millida.servers.all"};

    private ServerTabs() {
    }

    public static boolean[] tabs() {
        return new boolean[]{true};
    }

    public static java.util.List<Row> rows(int tab) {
        ArrayList<Row> rows = new ArrayList<Row>();
        rows.add(new Row(Row.OWN, null));
        return rows;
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

    public static final class Row {
        public static final int OWN = 2;
        public final int kind;
        public final String key;

        Row(int kind, String key) {
            this.kind = kind;
            this.key = key;
        }
    }
}
