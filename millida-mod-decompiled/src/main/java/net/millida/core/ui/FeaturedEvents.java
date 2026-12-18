/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.ui;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.core.ui.ServerTabs;

public final class FeaturedEvents {
    public static final String VIEW = "featured_view";
    public static final String CLICK = "featured_click";
    public static final String JOIN = "featured_join";
    static final long JOIN_WINDOW_MILLIS = 120000L;
    private static final Sink TELEMETRY = new Sink(){

        @Override
        public void event(String event, int slot, String serverId) {
            ModTelemetry.featured(event, slot, serverId);
        }
    };
    private static final FeaturedEvents CLIENT = new FeaturedEvents(TELEMETRY);
    private final Sink sink;
    private final Set<String> shown = new HashSet<String>();
    private ServerTabs.Server clicked;
    private long clickedAt;

    public FeaturedEvents(Sink sink) {
        this.sink = sink;
    }

    public static FeaturedEvents client() {
        return CLIENT;
    }

    public synchronized void opened() {
        this.shown.clear();
    }

    public synchronized void viewed(List<ServerTabs.Row> rows) {
        for (ServerTabs.Row row : rows) {
            if (row.kind != 1 || !FeaturedEvents.paid(row.server) || !this.shown.add(row.server.serverId)) continue;
            this.sink.event(VIEW, row.server.slot, row.server.serverId);
        }
    }

    public synchronized void clicked(ServerTabs.Server server, long now) {
        if (!FeaturedEvents.paid(server)) {
            return;
        }
        this.clicked = server;
        this.clickedAt = now;
        this.sink.event(CLICK, server.slot, server.serverId);
    }

    public synchronized void connected(String address, long now) {
        ServerTabs.Server was = this.clicked;
        if (was == null || address == null || now - this.clickedAt > 120000L) {
            return;
        }
        if (ServerTabs.key(was.address).equals(ServerTabs.key(address))) {
            this.clicked = null;
            this.sink.event(JOIN, was.slot, was.serverId);
        }
    }

    private static boolean paid(ServerTabs.Server server) {
        return server != null && server.featured && server.slot >= 1 && server.slot <= 3 && server.serverId != null;
    }

    public static interface Sink {
        public void event(String var1, int var2, String var3);
    }
}

