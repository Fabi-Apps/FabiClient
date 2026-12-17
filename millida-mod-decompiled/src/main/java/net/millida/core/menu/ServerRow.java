/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.millida.core.menu.Motd;
import net.millida.core.menu.Room;

public final class ServerRow {
    private static final Set<String> DEFAULT_NAMES = new HashSet<String>(Arrays.asList("minecraft server", "\u0441\u0435\u0440\u0432\u0435\u0440 minecraft", "minecraft-server", "servidor de minecraft", "servidor do minecraft", "serveur minecraft"));
    public final Source source;
    public final String name;
    public volatile String address;
    public final int savedIndex;
    public final List<String> tags = new ArrayList<String>();
    public volatile int points;
    public volatile int online = -1;
    public volatile int max = -1;
    public volatile int pingMillis = -1;
    public volatile int[] favicon;
    public volatile boolean checked;
    public volatile boolean failed;
    volatile Motd motd = Motd.NONE;
    volatile Room room;

    public ServerRow(Source source, String name, String address, int savedIndex) {
        this.source = source;
        this.name = name == null ? "" : name;
        this.address = address == null ? "" : address;
        this.savedIndex = savedIndex;
    }

    public String title() {
        String trimmed = this.name.trim();
        if (trimmed.isEmpty() || DEFAULT_NAMES.contains(trimmed.toLowerCase(Locale.ROOT))) {
            return this.address.isEmpty() ? this.name : this.address;
        }
        return this.name;
    }

    public boolean paid() {
        return this.points > 0;
    }

    public int bars() {
        if (!this.checked || this.failed || this.pingMillis < 0) {
            return 0;
        }
        return this.pingMillis < 80 ? 4 : (this.pingMillis < 160 ? 3 : (this.pingMillis < 320 ? 2 : 1));
    }

    public boolean same(ServerRow other) {
        return this.address.equalsIgnoreCase(other.address);
    }

    public static enum Source {
        MILLIDA,
        SAVED,
        TOP,
        SPONSORED,
        HEADER;

    }
}

