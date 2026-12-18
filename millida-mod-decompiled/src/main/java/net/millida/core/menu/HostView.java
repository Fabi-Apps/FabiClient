/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import net.millida.core.hosting.Hosting;
import net.millida.core.hosting.HostingPanel;
import net.millida.core.hosting.HostingText;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.menu.Ds;
import net.millida.core.menu.HostData;
import net.millida.core.menu.HostListLogic;
import net.millida.core.menu.HostNewServer;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.RoomLogic;
import net.millida.core.menu.ServerRow;

final class HostView {
    static final String[][] SECTIONS = new String[][]{{"server", "host.sec.server", "server"}, {"console", "host.sec.console", "list"}, {"mods", "host.sec.mods", "blocks"}, {"players", "host.sec.players", "users"}, {"worlds", "host.sec.worlds", "map"}, {"settings", "host.sec.settings", "settings"}, {"files", "host.sec.files", "folder"}, {"tariff", "host.sec.tariff", "wallet"}};
    private static final float PANEL_TOP = 128.0f;
    private static final float ROW = 64.0f;
    private static final float NAV = 248.0f;
    private final MenuApp app;
    private HostData data;
    private String section = "server";
    private boolean creating;
    private boolean sectionRequested;
    private final HostNewServer fresh;
    private float scroll;
    private float maxScroll;

    HostView(MenuApp app) {
        this.app = app;
        this.fresh = new HostNewServer(app, new Runnable(){

            @Override
            public void run() {
                HostView.this.creating = false;
                HostingPanel panel = HostView.this.panel();
                if (panel != null) {
                    panel.refresh();
                }
            }
        });
    }

    private HostingPanel panel() {
        return this.app.host.hostingPanel();
    }

    HostData data() {
        if (this.data == null) {
            this.data = new HostData(this.app.feeds == null ? null : this.app.feeds.api());
        }
        return this.data;
    }

    void opened() {
        HostingPanel panel = this.panel();
        if (panel != null) {
            panel.open();
            panel.refresh();
        }
        this.creating = false;
        this.sectionRequested = false;
        this.fresh.reset();
        this.scroll = 0.0f;
    }

    void select(String key) {
        this.creating = false;
        this.sectionRequested = true;
        this.open(key);
    }

    void creating(boolean value) {
        this.creating = value;
        this.fresh.reset();
    }

    void closed() {
        HostingPanel panel = this.panel();
        if (panel != null) {
            panel.close();
        }
    }

    boolean escape() {
        HostingPanel panel = this.panel();
        if (this.creating) {
            if (!this.fresh.back()) {
                this.creating = false;
            }
            return true;
        }
        if (panel != null && panel.selected() != null) {
            panel.back();
            this.data().clear();
            return true;
        }
        return false;
    }

    boolean scroll(float amount) {
        this.scroll = Math.max(0.0f, Math.min(this.maxScroll, this.scroll - amount * 40.0f));
        return true;
    }

    boolean type(char character) {
        return false;
    }

    boolean key(int code) {
        return false;
    }

    void render(Ds d) {
        float w = d.width;
        float h = d.height;
        HostingPanel panel = this.panel();
        HostData data = this.data();
        data.tick();
        if (panel != null) {
            panel.tick(System.currentTimeMillis());
        }
        Kit.button(d, this.app.hits, 48.0f, 48.0f, 56.0f, 56.0f, null, "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                if (!HostView.this.escape()) {
                    HostView.this.app.back();
                }
            }
        });
        d.textMid(MenuLang.text("menu23.main.hosting"), 120.0f, 76.0f, Ds.BOLD, 28.0f, -527894);
        this.app.main.wallet(d);
        float px = 48.0f;
        float pw = w - 96.0f;
        float ph = h - 48.0f - 128.0f;
        d.plate(px, 128.0f, pw, ph, 10.0f, -652863720, 1207952584, 2.0f, 0, 0.0f, 0, 0.0f);
        float x = px + 24.0f;
        float y = 152.0f;
        float cw = pw - 48.0f;
        float ch = ph - 48.0f;
        if (panel == null || !panel.signedIn()) {
            this.empty(d, x, y, cw, MenuLang.text("host.signin"), "login", MenuLang.text("host.signin.btn"), new Runnable(){

                @Override
                public void run() {
                    HostView.this.app.hosting();
                }
            });
            return;
        }
        if (!panel.listLoaded()) {
            if (panel.listError() != null && !panel.listLoading()) {
                this.failed(d, panel, x, y, cw, panel.listError());
            } else {
                HostView.skeleton(d, x, y, cw, 3);
            }
            return;
        }
        List<Hosting.Server> servers = panel.servers();
        if (this.creating || servers.isEmpty()) {
            this.create(d, x, y, cw, ch, !servers.isEmpty());
            return;
        }
        if (panel.selected() == null && HostListLogic.opensAlone(servers.size(), this.sectionRequested)) {
            panel.select(servers.get((int)0).id);
        }
        if (panel.selected() == null) {
            this.list(d, panel, servers, x, y, cw, ch);
        } else {
            this.server(d, panel, x, y, cw, ch);
        }
    }

    private void list(Ds d, final HostingPanel panel, List<Hosting.Server> servers, float x, float y, float w, float h) {
        d.textMid(MenuLang.text("host.mine"), x, y + 20.0f, Ds.BOLD, 20.0f, -527894);
        Kit.button(d, this.app.hits, HostListLogic.newX(x, w), y - 8.0f, HostListLogic.newWidth(w), 52.0f, MenuLang.text("host.create"), "plus", Kit.Look.ACCENT, true, new Runnable(){

            @Override
            public void run() {
                HostView.this.creating = true;
                HostView.this.fresh.reset();
            }
        });
        float ry = y + 76.0f;
        for (final Hosting.Server server : servers) {
            if (ry + 64.0f > y + h) break;
            boolean over = this.app.hits.over(x, ry, w, 56.0f);
            d.plate(x, ry, w, 56.0f, 5.0f, over ? -433578213 : -871100659, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            d.icon("server", x + 16.0f, ry + 16.0f, 24.0f, -527894);
            d.textMid(d.fit(server.name, Ds.BOLD, 17.0f, w * 0.4f), x + 56.0f, ry + 19.0f, Ds.BOLD, 17.0f, -527894);
            d.textMid(d.fit(server.address, Ds.TEXT, 13.0f, w * 0.4f), x + 56.0f, ry + 39.0f, Ds.TEXT, 13.0f, -1711803926);
            this.statusTag(d, server, x + w * 0.5f, ry + 28.0f);
            String online = HostingText.players(server.online, server.slots);
            d.textMid(online, x + w - 24.0f - d.measure(online, Ds.BOLD, 15.0f), ry + 28.0f, Ds.BOLD, 15.0f, -527894);
            this.app.hits.add(x, ry, w, 56.0f, new Runnable(){

                @Override
                public void run() {
                    panel.select(server.id);
                    HostView.this.section = "server";
                    HostView.this.data().clear();
                }
            });
            ry += 64.0f;
        }
    }

    private void server(Ds d, HostingPanel panel, float x, float y, float w, float h) {
        Hosting.Server card = panel.card();
        if (card == null) {
            if (panel.liveError() != null && !panel.liveLoading()) {
                this.failed(d, panel, x, y, w, panel.liveError());
            } else {
                HostView.skeleton(d, x, y, w, 3);
            }
            return;
        }
        boolean narrow = w < 820.0f;
        float nav = narrow ? 56.0f : 248.0f;
        float ny = y;
        for (final String[] entry : SECTIONS) {
            Kit.tab(d, this.app.hits, x, ny, nav, 44.0f, narrow ? null : MenuLang.text(entry[1]), entry[2], entry[0].equals(this.section), new Runnable(){

                @Override
                public void run() {
                    HostView.this.open(entry[0]);
                }
            });
            ny += 50.0f;
        }
        float cx = x + nav + 24.0f;
        float cw = w - nav - 24.0f;
        boolean stacked = cw < 640.0f;
        float nameWidth = stacked ? cw : cw - 440.0f;
        d.textMid(d.fit(card.name, Ds.BOLD, 22.0f, nameWidth), cx, y + 16.0f, Ds.BOLD, 22.0f, -527894);
        d.textMid(d.fit(card.address, Ds.TEXT, 14.0f, nameWidth), cx, y + 40.0f, Ds.TEXT, 14.0f, -1711803926);
        this.power(d, panel, card, stacked ? cx + Math.min(cw, 432.0f) : cx + cw, stacked ? y + 60.0f : y, Math.min(cw, 432.0f));
        float top = stacked ? y + 132.0f : y + 72.0f;
        float bottom = y + h;
        d.rect(cx, top - 10.0f, cw, 2.0f, 570418376);
        if ("console".equals(this.section)) {
            this.console(d, panel, cx, top, cw, bottom - top);
        } else if ("mods".equals(this.section)) {
            this.mods(d, cx, top, cw, bottom - top);
        } else if ("players".equals(this.section)) {
            this.players(d, panel, card, cx, top, cw);
        } else if ("worlds".equals(this.section)) {
            this.worlds(d, panel, card, cx, top, cw, bottom - top);
        } else if ("settings".equals(this.section)) {
            this.settings(d, card, cx, top, cw);
        } else if ("files".equals(this.section)) {
            this.files(d, card, cx, top, cw, bottom - top);
        } else if ("tariff".equals(this.section)) {
            this.tariff(d, card, cx, top, cw);
        } else {
            this.overview(d, panel, card, cx, top, cw);
        }
    }

    private void open(String key) {
        this.section = key;
        this.scroll = 0.0f;
        HostingPanel panel = this.panel();
        if (panel == null || panel.selected() == null) {
            return;
        }
        panel.consoleOpen("console".equals(key));
        panel.backupsOpen("worlds".equals(key));
        if ("files".equals(key)) {
            this.data().loadFiles(panel.selected(), "");
        } else if ("mods".equals(key)) {
            this.data().loadInstalls(panel.selected());
        } else if ("tariff".equals(key)) {
            this.data().loadPlans();
        }
    }

    private void power(Ds d, HostingPanel panel, final Hosting.Server card, float right, float y, float room) {
        float bw = Math.min(176.0f, (room - 56.0f - 16.0f) / 2.0f);
        boolean running = "RUNNING".equals(card.status);
        boolean moving = "STARTING".equals(card.status) || "STOPPING".equals(card.status) || "QUEUED".equals(card.status);
        boolean busy = panel.busy("power:" + card.id);
        float bx = right;
        Kit.button(d, this.app.hits, bx -= bw, y, bw, 48.0f, MenuLang.text("host.panel"), "ext", Kit.Look.DARK, true, this.panelLink());
        if (running) {
            Kit.button(d, this.app.hits, bx -= 8.0f + bw, y, bw, 48.0f, MenuLang.text("host.join"), "play", Kit.Look.ACCENT, true, new Runnable(){

                @Override
                public void run() {
                    ((HostView)HostView.this).app.host.connect(new ServerRow(ServerRow.Source.SAVED, card.name, card.address, -1));
                }
            });
        }
    }

    private Runnable action(final HostingPanel panel, final Hosting.Server card, final String what) {
        return new Runnable(){

            @Override
            public void run() {
                panel.power(card.id, what, new HostingPanel.Done(){

                    @Override
                    public void done(String error) {
                        if (error != null) {
                            HostView.this.app.toast(error);
                        }
                    }
                });
            }
        };
    }

    private void overview(Ds d, HostingPanel panel, Hosting.Server card, float x, float y, float w) {
        this.statusTag(d, card, x, y + 14.0f);
        float tile = (w - 32.0f) / 3.0f;
        Hosting.Stats stats = panel.stats();
        String[][] tiles = new String[][]{{MenuLang.text("host.online"), HostingText.players(card.online, card.slots), "users"}, {MenuLang.text("host.memory"), stats == null ? "\u2014" : HostingText.memory(stats), "m-memory"}, {MenuLang.text("host.cpu"), stats == null ? "\u2014" : HostingText.percent(stats.cpuPercent / 100.0), "bolt"}};
        for (int i = 0; i < tiles.length; ++i) {
            float tx = x + (float)i * (tile + 16.0f);
            float ty = y + 44.0f;
            d.plate(tx, ty, tile, 96.0f, 5.0f, 0x66000000, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            d.icon(tiles[i][2], tx + 16.0f, ty + 16.0f, 20.0f, -1711803926);
            d.textMid(d.fit(tiles[i][0], Ds.TEXT, 13.0f, tile - 56.0f), tx + 44.0f, ty + 26.0f, Ds.TEXT, 13.0f, -1711803926);
            d.textMid(d.fit(tiles[i][1], Ds.BOLD, 24.0f, tile - 32.0f), tx + 16.0f, ty + 66.0f, Ds.BOLD, 24.0f, -527894);
        }
        float ry = y + 160.0f;
        this.row(d, x, ry, w, "host.address", card.address);
        this.row(d, x, ry + 44.0f, w, "host.core", HostingText.core(card));
        this.row(d, x, ry + 88.0f, w, "host.plan", card.planName == null ? "\u2014" : card.planName);
    }

    private void console(Ds d, HostingPanel panel, float x, float y, float w, float h) {
        d.plate(x, y, w, 120.0f, 5.0f, 0x66000000, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        d.icon("server", x + 20.0f, y + 28.0f, 32.0f, -1711803926);
        d.textMid(d.fit(MenuLang.text("host.panel.console"), Ds.BOLD, 17.0f, w - 100.0f), x + 68.0f, y + 44.0f, Ds.BOLD, 17.0f, -527894);
        Kit.button(d, this.app.hits, x + 68.0f, y + 62.0f, 240.0f, 44.0f, MenuLang.text("host.panel"), "ext", Kit.Look.ACCENT, true, this.panelLink());
    }

    private void mods(Ds d, float x, float y, float w, float h) {
        HostData data = this.data();
        d.textMid(MenuLang.text("host.installed"), x, y + 14.0f, Ds.BOLD, 17.0f, -527894);
        Kit.button(d, this.app.hits, x + w - 200.0f, y - 4.0f, 200.0f, 40.0f, MenuLang.text("host.catalog"), "ext", Kit.Look.DARK, true, this.link("mods"));
        if (!data.installsLoaded) {
            HostView.skeleton(d, x, y + 48.0f, w, 4);
            return;
        }
        if (data.installs.isEmpty()) {
            d.textMid(MenuLang.text("host.mods.empty"), x, y + 64.0f, Ds.TEXT, 15.0f, -1711803926);
            return;
        }
        float ry = y + 48.0f;
        for (HostData.Install install : data.installs) {
            if (ry + 48.0f > y + h) break;
            d.plate(x, ry, w, 44.0f, 5.0f, -871100659, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            d.icon("blocks", x + 14.0f, ry + 12.0f, 20.0f, -1711803926);
            d.textMid(d.fit(install.name, Ds.BOLD, 15.0f, w * 0.6f), x + 46.0f, ry + 22.0f, Ds.BOLD, 15.0f, -527894);
            String meta = install.version.isEmpty() ? install.kind : install.kind + " \u00b7 " + install.version;
            d.textMid(meta, x + w - 16.0f - d.measure(meta, Ds.TEXT, 13.0f), ry + 22.0f, Ds.TEXT, 13.0f, -1711803926);
            ry += 50.0f;
        }
    }

    private void players(Ds d, HostingPanel panel, Hosting.Server card, float x, float y, float w) {
        d.textMid(MenuLang.text("host.now"), x, y + 14.0f, Ds.BOLD, 17.0f, -527894);
        List<Hosting.Player> online = panel.players();
        float ry = y + 40.0f;
        if (online.isEmpty()) {
            d.textMid(MenuLang.text("RUNNING".equals(card.status) ? "host.now.empty" : "host.now.off"), x, ry + 14.0f, Ds.TEXT, 15.0f, -1711803926);
            ry += 40.0f;
        }
        for (Hosting.Player player : online) {
            Heads.draw(d.canvas, player.name, x * d.u, ry * d.u, 24.0f * d.u);
            d.textMid(player.name, x + 34.0f, ry + 12.0f, Ds.BOLD, 15.0f, -527894);
            if (player.ping >= 0) {
                String ping = player.ping + " ms";
                d.textMid(ping, x + w - d.measure(ping, Ds.TEXT, 13.0f), ry + 12.0f, Ds.TEXT, 13.0f, -1711803926);
            }
            ry += 34.0f;
        }
        d.textMid(MenuLang.text("host.access"), x, (ry += 16.0f) + 14.0f, Ds.BOLD, 17.0f, -527894);
        ry += 40.0f;
        for (Hosting.Member member : card.members) {
            d.textMid(member.nickname, x, ry + 12.0f, Ds.BOLD, 15.0f, member.banned ? -38050 : -527894);
            Kit.tag(d, x + w - 120.0f, ry + 12.0f, member.role, -527894, 0x26FFFFFF);
            ry += 34.0f;
        }
    }

    private void worlds(Ds d, HostingPanel panel, Hosting.Server card, float x, float y, float w, float h) {
        d.textMid(MenuLang.text("host.backups"), x, y + 14.0f, Ds.BOLD, 17.0f, -527894);
        Kit.button(d, this.app.hits, x + w - 200.0f, y - 4.0f, 200.0f, 40.0f, MenuLang.text("host.panel"), "ext", Kit.Look.ACCENT, true, this.panelLink());
        if (!panel.backupsLoaded()) {
            HostView.skeleton(d, x, y + 48.0f, w, 3);
            return;
        }
        List<Hosting.Backup> backups = panel.backups();
        if (backups.isEmpty()) {
            d.textMid(MenuLang.text("host.backups.empty"), x, y + 64.0f, Ds.TEXT, 15.0f, -1711803926);
            return;
        }
        float ry = y + 48.0f;
        for (Hosting.Backup backup : backups) {
            if (ry + 52.0f > y + h) break;
            d.plate(x, ry, w, 46.0f, 5.0f, -871100659, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            d.icon("box", x + 14.0f, ry + 13.0f, 20.0f, -1711803926);
            d.textMid(HostingText.backup(backup, TimeZone.getDefault()), x + 46.0f, ry + 23.0f, Ds.TEXT, 14.0f, -527894);
            ry += 52.0f;
        }
    }

    private void settings(Ds d, Hosting.Server card, float x, float y, float w) {
        this.row(d, x, y, w, "host.core", HostingText.core(card));
        this.row(d, x, y + 44.0f, w, "host.slots", card.slots > 0 ? String.valueOf(card.slots) : "\u221e");
        this.row(d, x, y + 88.0f, w, "host.address", card.address);
        this.row(d, x, y + 132.0f, w, "host.backups.auto", MenuLang.text(card.backupsAllowed ? "host.on" : "host.off"));
        Kit.button(d, this.app.hits, x, y + 196.0f, 240.0f, 44.0f, MenuLang.text("host.edit"), "edit", Kit.Look.DARK, true, this.link("settings"));
    }

    private void files(Ds d, final Hosting.Server card, float x, float y, float w, float h) {
        final HostData data = this.data();
        String where = "/" + data.path;
        d.textMid(d.fit(where, Ds.BOLD, 15.0f, w - 140.0f), x, y + 14.0f, Ds.BOLD, 15.0f, -527894);
        if (!data.path.isEmpty()) {
            Kit.button(d, this.app.hits, x + w - 120.0f, y - 4.0f, 120.0f, 36.0f, MenuLang.text("menu23.btn.back"), "arrow-up", Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    int cut = data.path.lastIndexOf(47);
                    data.loadFiles(card.id, cut < 0 ? "" : data.path.substring(0, cut));
                }
            });
        }
        if (!data.filesLoaded) {
            HostView.skeleton(d, x, y + 44.0f, w, 5);
            return;
        }
        if (data.files.isEmpty()) {
            d.textMid(MenuLang.text(data.error != null ? "host.error" : "host.files.empty"), x, y + 60.0f, Ds.TEXT, 15.0f, -1711803926);
            return;
        }
        float view = h - 44.0f;
        float ry = y + 44.0f - this.scroll;
        this.maxScroll = Math.max(0.0f, (float)data.files.size() * 40.0f - view);
        d.clip(x, y + 40.0f, w, view);
        this.app.hits.clip(x, y + 40.0f, w, view);
        for (final HostData.File file : data.files) {
            if (ry > y + 40.0f - 40.0f && ry < y + h) {
                boolean over = file.dir && this.app.hits.over(x, ry, w, 36.0f);
                d.plate(x, ry, w, 36.0f, 5.0f, over ? -433578213 : 0x40000000, 0, 0.0f, 0, 0.0f, 0, 0.0f);
                d.icon(file.dir ? "folder" : "book", x + 12.0f, ry + 9.0f, 18.0f, file.dir ? -14029 : -1711803926);
                d.textMid(d.fit(file.name, Ds.TEXT, 14.0f, w - 160.0f), x + 40.0f, ry + 18.0f, Ds.TEXT, 14.0f, -527894);
                if (!file.dir) {
                    String size = HostView.size(file.size);
                    d.textMid(size, x + w - 12.0f - d.measure(size, Ds.TEXT, 13.0f), ry + 18.0f, Ds.TEXT, 13.0f, -1711803926);
                } else {
                    this.app.hits.add(x, ry, w, 36.0f, new Runnable(){

                        @Override
                        public void run() {
                            HostView.this.scroll = 0.0f;
                            data.loadFiles(card.id, data.path.isEmpty() ? file.name : data.path + "/" + file.name);
                        }
                    });
                }
            }
            ry += 40.0f;
        }
        this.app.hits.unclip();
        d.unclip();
    }

    private void tariff(Ds d, Hosting.Server card, float x, float y, float w) {
        d.textMid(MenuLang.text("host.tariff") + ": " + (card.planName == null ? "\u2014" : card.planName), x, y + 14.0f, Ds.BOLD, 20.0f, -527894);
        this.row(d, x, y + 44.0f, w, "host.slots", card.slots > 0 ? String.valueOf(card.slots) : "\u221e");
        if (card.minutesLeft >= 0) {
            this.row(d, x, y + 88.0f, w, "host.left", card.minutesLeft + " min");
        }
        Kit.button(d, this.app.hits, x, y + 150.0f, 240.0f, 48.0f, MenuLang.text(card.free ? "host.upgrade" : "host.renew"), "wallet", Kit.Look.ACCENT, true, this.link("tariff"));
        HostData data = this.data();
        if (data.plansLoaded && card.free) {
            float ty = y + 224.0f;
            for (HostData.Plan plan : data.plans) {
                if (plan.free()) continue;
                d.plate(x, ty, w, 44.0f, 5.0f, -871100659, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
                d.textMid(plan.name, x + 16.0f, ty + 22.0f, Ds.BOLD, 15.0f, -527894);
                String meta = (float)plan.ramMb / 1024.0f + " GB \u00b7 " + HostView.rub(plan.priceKopecks);
                d.textMid(meta, x + w - 16.0f - d.measure(meta, Ds.TEXT, 14.0f), ty + 22.0f, Ds.TEXT, 14.0f, -1711803926);
                ty += 50.0f;
            }
        }
    }

    private void create(Ds d, float x, float y, float w, float h, boolean hasServers) {
        this.fresh.render(d, x, y, w, h);
    }

    private Runnable panelLink() {
        return new Runnable(){

            @Override
            public void run() {
                HostingPanel panel = HostView.this.panel();
                String id = panel == null ? null : panel.selected();
                ((HostView)HostView.this).app.host.openLink(id != null && RoomLogic.validToken(id) ? "https://millida.net/hosting/s/" + id : "https://millida.net/hosting/servers");
            }
        };
    }

    private Runnable link(final String tab) {
        return new Runnable(){

            @Override
            public void run() {
                ((HostView)HostView.this).app.host.openLink(HostView.this.siteLink(tab));
            }
        };
    }

    private String siteLink(String tab) {
        HostingPanel panel = this.panel();
        String id = panel == null ? null : panel.selected();
        return id == null ? "https://millida.net/hosting/servers" : "https://millida.net/hosting/s/" + id + "?tab=" + tab;
    }

    private void statusTag(Ds d, Hosting.Server server, float x, float middle) {
        boolean bad;
        boolean on = "RUNNING".equals(server.status);
        boolean bl = bad = "CRASHED".equals(server.status) || "SUSPENDED".equals(server.status);
        int color = on ? -10566067 : (bad ? -38050 : -1711803926);
        d.rect(x, middle - 4.0f, 8.0f, 8.0f, color);
        d.textMid(HostingText.status(server, false), x + 16.0f, middle, Ds.BOLD, 14.0f, color);
    }

    private void row(Ds d, float x, float y, float w, String key, String value) {
        d.textMid(MenuLang.text(key), x, y + 16.0f, Ds.TEXT, 14.0f, -1711803926);
        d.textMid(d.fit(value == null ? "\u2014" : value, Ds.BOLD, 15.0f, w - 240.0f), x + 220.0f, y + 16.0f, Ds.BOLD, 15.0f, -527894);
        d.rect(x, y + 36.0f, w, 1.0f, 570418376);
    }

    private void empty(Ds d, float x, float y, float w, String text, String icon, String button, Runnable action) {
        d.icon(icon, x + w / 2.0f - 24.0f, y + 40.0f, 48.0f, -1711803926);
        d.textMidCentered(text, x + w / 2.0f, y + 120.0f, Ds.TEXT, 16.0f, -527894);
        Kit.button(d, this.app.hits, x + w / 2.0f - 110.0f, y + 150.0f, 220.0f, 48.0f, button, "login", Kit.Look.ACCENT, true, action);
    }

    private void failed(Ds d, final HostingPanel panel, float x, float y, float w, String text) {
        d.textMidCentered(d.fit(text, Ds.TEXT, 16.0f, w - 32.0f), x + w / 2.0f, y + 120.0f, Ds.TEXT, 16.0f, -527894);
        Kit.button(d, this.app.hits, x + w / 2.0f - 110.0f, y + 150.0f, 220.0f, 48.0f, MenuLang.text("host.retry"), null, Kit.Look.ACCENT, true, new Runnable(){

            @Override
            public void run() {
                panel.retry();
            }
        });
    }

    private static void skeleton(Ds d, float x, float y, float w, int rows) {
        float pulse = 0.5f + 0.25f * (float)Math.sin((double)System.nanoTime() / 3.0E8);
        Gfx.pushAlpha(pulse);
        for (int i = 0; i < rows; ++i) {
            d.notch(x, y + (float)i * 56.0f, w, 44.0f, 5.0f, 0x26FFFFFF);
        }
        Gfx.popAlpha();
    }

    private static String size(long bytes) {
        if (bytes < 1024L) {
            return bytes + " B";
        }
        if (bytes < 0x100000L) {
            return bytes / 1024L + " KB";
        }
        return String.format(Locale.ROOT, "%.1f MB", (double)bytes / 1048576.0);
    }

    private static String rub(long kopecks) {
        return Kit.count((int)(kopecks / 100L)) + " \u20bd";
    }
}

