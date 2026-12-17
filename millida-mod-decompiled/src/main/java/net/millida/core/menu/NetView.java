/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuHost;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.RoomRows;
import net.millida.core.menu.ServerRow;
import net.millida.core.menu.ServerRows;
import net.millida.core.menu.StatusPing;

final class NetView {
    static final float ROW = 80.0f;
    static final float PITCH = 92.0f;
    static final String MILLIDA_ADDRESS = "smp.millida.net";
    private static final float TAB_W = 198.0f;
    private static final float TAB_H = 42.0f;
    private static final float TAB_Y = 92.0f;
    private static final float LIST_TOP = 150.0f;
    private float tabY = 92.0f;
    private float listTop = 150.0f;
    private static final long DOUBLE_CLICK_NANOS = 450000000L;
    private static final long DELETE_ARM_NANOS = 3000000000L;
    static final int KEY_DELETE = 261;
    private final MenuApp app;
    final ServerRows servers;
    final RoomRows rooms;
    private Tab tab = Tab.ALL;
    private List<ServerRow> saved = new ArrayList<ServerRow>();
    private String selected;
    private float scroll;
    private float scrollTo;
    private long frameAt;
    private final float[] bar = new float[6];
    private boolean barShown;
    private float grab = -1.0f;
    private float maxScroll;
    private long clickedAt;
    private String clickedKey;
    private long deleteArmedAt;
    final List<float[]> boxes = new ArrayList<float[]>();

    NetView(MenuApp app) {
        this.app = app;
        this.servers = new ServerRows(app);
        this.rooms = new RoomRows(app);
    }

    void opened() {
        this.scroll = 0.0f;
        this.scrollTo = 0.0f;
        this.selected = null;
        this.app.feeds.loadAutoAdd();
        this.reload();
    }

    void reload() {
        this.reload(false);
    }

    private void reload(boolean again) {
        List<ServerRow> fresh = this.app.host.savedServers();
        ArrayList<ServerRow> merged = new ArrayList<ServerRow>();
        for (ServerRow row : fresh) {
            ServerRow old = null;
            for (ServerRow each : this.saved) {
                if (!each.same(row)) continue;
                old = each;
            }
            merged.add(row);
            if (old != null && old.checked) {
                row.online = old.online;
                row.max = old.max;
                row.pingMillis = old.pingMillis;
                row.failed = old.failed;
                row.favicon = old.favicon;
                row.motd = old.motd;
                row.checked = true;
            }
            if (!again && old != null && old.checked) continue;
            StatusPing.ask(row);
        }
        this.saved = merged;
    }

    boolean emptyHint() {
        return (this.tab == Tab.MINE || this.tab == Tab.ALL) && this.saved.isEmpty();
    }

    boolean escape() {
        return this.tab == Tab.ROOMS && this.rooms.escape();
    }

    boolean scroll(float amount) {
        if (this.tab == Tab.ROOMS && this.rooms.codeOpen) {
            return true;
        }
        this.scrollTo = Math.max(0.0f, Math.min(this.maxScroll, this.scrollTo - amount * 60.0f));
        return true;
    }

    private void ease() {
        long now = System.nanoTime();
        float dt = this.frameAt == 0L ? 0.016f : Math.min(0.1f, (float)(now - this.frameAt) / 1.0E9f);
        this.frameAt = now;
        if (this.grab >= 0.0f) {
            return;
        }
        float diff = this.scrollTo - this.scroll;
        this.scroll = Math.abs(diff) < 0.4f ? this.scrollTo : this.scroll + diff * (1.0f - (float)Math.exp(-dt * 16.0f));
    }

    boolean press(float x, float y) {
        if (this.tab != Tab.ROOMS || !this.barShown || this.rooms.drop != 0 || this.rooms.codeOpen || x < this.bar[0] - 4.0f || x > this.bar[0] + this.bar[2] + 4.0f || y < this.bar[1] || y > this.bar[1] + this.bar[3]) {
            return false;
        }
        if (y >= this.bar[4] && y <= this.bar[4] + this.bar[5]) {
            this.grab = y - this.bar[4];
        } else {
            this.grab = this.bar[5] / 2.0f;
            this.drag(y);
        }
        return true;
    }

    boolean drag(float y) {
        if (this.grab < 0.0f || !this.barShown) {
            return false;
        }
        float free = this.bar[3] - this.bar[5];
        float at = free <= 0.0f ? 0.0f : Math.max(0.0f, Math.min(1.0f, (y - this.grab - this.bar[1]) / free));
        this.scrollTo = this.scroll = at * this.maxScroll;
        return true;
    }

    void release() {
        this.grab = -1.0f;
    }

    private void scrollBar(Ds d, float x, float top, float height) {
        boolean bl = this.barShown = this.maxScroll > 1.0f;
        if (!this.barShown) {
            return;
        }
        float content = height + this.maxScroll;
        float thumb = Math.max(40.0f, height * height / content);
        float at = top + 2.0f + (height - 4.0f - thumb) * (this.scroll / this.maxScroll);
        float wide = 10.0f;
        this.bar[0] = x;
        this.bar[1] = top;
        this.bar[2] = wide;
        this.bar[3] = height;
        this.bar[4] = at;
        this.bar[5] = thumb;
        boolean hot = this.grab >= 0.0f || this.app.hits.over(x - 4.0f, at, wide + 8.0f, thumb);
        d.rect(x, top, wide, height, -10726579);
        d.rect(x + 1.0f, top + 1.0f, wide - 2.0f, height - 2.0f, -16054265);
        d.rect(x + 1.0f, at, wide - 2.0f, thumb, hot ? -11909823 : -12962510);
        d.rect(x + 1.0f, at, wide - 3.0f, thumb - 1.0f, hot ? -856343 : -2698805);
        d.rect(x + 2.0f, at + 1.0f, wide - 5.0f, thumb - 3.0f, hot ? -3554114 : -6054505);
    }

    boolean type(char character) {
        return this.tab == Tab.ROOMS && this.rooms.type(character);
    }

    boolean key(int code, boolean control) {
        if (this.tab == Tab.ROOMS) {
            return this.rooms.key(code, control);
        }
        if (code == 261) {
            ServerRow row;
            ServerRow serverRow = row = this.selected == null ? null : this.selectedRow(this.rows());
            if (row == null || row.source != ServerRow.Source.SAVED) {
                return false;
            }
            this.delete(row);
            return true;
        }
        return false;
    }

    private void delete(ServerRow row) {
        if (System.nanoTime() - this.deleteArmedAt < 3000000000L) {
            this.app.host.removeServer(row);
            this.deleteArmedAt = 0L;
            this.selected = null;
            this.reload();
        } else {
            this.deleteArmedAt = System.nanoTime();
        }
    }

    private List<ServerRow> rows() {
        ArrayList<ServerRow> out = new ArrayList<ServerRow>();
        if (this.tab == Tab.TOP) {
            out.addAll(this.app.feeds.autoAdd());
            return out;
        }
        if (this.tab == Tab.MINE) {
            out.addAll(this.saved);
            return out;
        }
        if (this.hasTop()) {
            out.add(NetView.header("menu23.tab.top"));
            out.addAll(this.app.feeds.autoAdd());
            if (!this.saved.isEmpty()) {
                out.add(NetView.header("menu23.net.mine"));
            }
        }
        out.addAll(this.saved);
        return out;
    }

    private static ServerRow header(String key) {
        return new ServerRow(ServerRow.Source.HEADER, MenuLang.text(key), "", -1);
    }

    void render(Ds d) {
        Hits hits = this.app.hits;
        float w = d.width;
        float h = d.height;
        float column = Math.min(720.0f, w - 48.0f);
        float left = (w - column) / 2.0f;
        float walletWidth = this.app.main.wallet(d);
        this.tabs(d, w, walletWidth);
        String title = MenuLang.text("menu23.net.title");
        float titleWidth = d.measure(title, Ds.BOLD, 28.0f);
        float titleX = (w - titleWidth) / 2.0f;
        if (walletWidth > 0.0f && titleX + titleWidth > w - 48.0f - walletWidth - 16.0f) {
            titleX = 24.0f;
        }
        d.textMid(title, titleX, 64.0f, Ds.BOLD, 28.0f, -527894);
        this.boxes.add(new float[]{titleX, 48.0f, titleWidth, 32.0f});
        float lineY = this.tab == Tab.ROOMS ? h - 133.0f : h - 48.0f - 52.0f - 12.0f - 52.0f - 35.0f;
        d.rect(0.0f, this.listTop - 2.0f, w, 2.0f, 570418376);
        d.rect(0.0f, this.listTop, w, lineY - this.listTop, 0x6B000000);
        d.rect(0.0f, lineY, w, 2.0f, 570418376);
        float viewTop = this.listTop + 2.0f;
        float viewHeight = lineY - viewTop;
        d.clip(0.0f, viewTop, w, viewHeight);
        hits.clip(0.0f, viewTop, w, viewHeight);
        List<ServerRow> shown = this.tab == Tab.ROOMS ? null : this.rows();
        this.ease();
        this.maxScroll = this.tab == Tab.ROOMS ? this.rooms.render(d, left, column, viewTop, viewHeight, this.scroll) : this.servers.render(d, shown, this.selected, left, column, viewTop, viewHeight, this.scroll, this.tab == Tab.TOP ? false : false, new ServerRows.Pick(){

            @Override
            public void pick(ServerRow row) {
                NetView.this.choose(row);
            }

            @Override
            public void play(ServerRow row) {
                ((NetView)NetView.this).app.host.connect(row);
            }
        });
        this.scroll = Math.min(this.scroll, this.maxScroll);
        this.scrollTo = Math.min(this.scrollTo, this.maxScroll);
        hits.unclip();
        d.unclip();
        if (this.tab == Tab.ROOMS) {
            this.scrollBar(d, Math.min(w - 16.0f, left + column + 6.0f), viewTop, viewHeight);
        } else {
            this.barShown = false;
        }
        this.bottom(d, left, column, h, shown);
        if (this.tab == Tab.ROOMS) {
            this.rooms.codePopup(d);
        }
    }

    private boolean hasTop() {
        return !this.app.feeds.autoAdd().isEmpty();
    }

    private void tabs(Ds d, float w, float walletWidth) {
        Tab[] tabArray;
        if (!(this.hasTop() || this.tab != Tab.TOP && this.tab != Tab.MINE)) {
            this.tab = Tab.ALL;
        }
        this.boxes.clear();
        if (walletWidth > 0.0f) {
            this.boxes.add(new float[]{w - 48.0f - walletWidth, 48.0f, walletWidth, 56.0f});
        }
        float gap = 10.0f;
        boolean top = this.hasTop();
        if (top) {
            Tab[] tabArray2 = new Tab[4];
            tabArray2[0] = Tab.ALL;
            tabArray2[1] = Tab.MINE;
            tabArray2[2] = Tab.TOP;
            tabArray = tabArray2;
            tabArray2[3] = Tab.ROOMS;
        } else {
            Tab[] tabArray3 = new Tab[2];
            tabArray3[0] = Tab.ALL;
            tabArray = tabArray3;
            tabArray3[1] = Tab.ROOMS;
        }
        Tab[] order = tabArray;
        int count = order.length + 1;
        String[] names = new String[count];
        String[] icons = new String[count];
        for (int i = 0; i < order.length; ++i) {
            names[i] = MenuLang.text("menu23.tab." + order[i].name().toLowerCase(Locale.ROOT));
            icons[i] = order[i] == Tab.ALL ? "list" : (order[i] == Tab.MINE ? "server" : (order[i] == Tab.TOP ? "star" : "users"));
        }
        names[order.length] = MenuLang.text("menu23.tab.own");
        icons[order.length] = "plus";
        float separator = top ? 26.0f : 0.0f;
        float fixed = (float)(count - 1) * gap + separator;
        float[] widths = new float[count];
        float natural = fixed;
        for (int i = 0; i < count; ++i) {
            widths[i] = Math.min(198.0f, Math.max(148.5f, Kit.tabWidth(d, names[i])));
            natural += widths[i];
        }
        this.tabY = 92.0f;
        this.listTop = 150.0f;
        float right = walletWidth > 0.0f ? w - 48.0f - walletWidth - 16.0f : w - 48.0f;
        float[] tight = new float[count];
        float tightTotal = fixed;
        for (int i = 0; i < count; ++i) {
            tight[i] = Math.min(widths[i], Kit.tabWidth(d, names[i]));
            tightTotal += tight[i];
        }
        float x = (w - natural) / 2.0f;
        boolean compact = false;
        if (x + natural > right) {
            natural = tightTotal;
            widths = tight;
            x = Math.max(48.0f, Math.min((w - natural) / 2.0f, right - natural));
            if (x + natural > right) {
                this.tabY = 116.0f;
                this.listTop = this.tabY + 42.0f + 16.0f;
                right = w - 24.0f;
                x = Math.max(24.0f, (w - natural) / 2.0f);
                if (x + natural > right) {
                    compact = true;
                    natural = fixed + (float)count * 52.0f;
                    for (int i = 0; i < count; ++i) {
                        widths[i] = 52.0f;
                    }
                    x = Math.max(24.0f, (w - natural) / 2.0f);
                }
            }
        }
        Hits hits = this.app.hits;
        for (int i = 0; i < count; ++i) {
            Tab target;
            final boolean own = i == order.length;
            Tab tab = target = own ? null : order[i];
            if (top && target == Tab.ROOMS) {
                d.rect((x += separator) - separator / 2.0f - gap / 2.0f - 1.0f, this.tabY + 4.0f, 2.0f, 34.0f, -2131234326);
            }
            float tabW = widths[i];
            Kit.tab(d, hits, x, this.tabY, tabW, 42.0f, compact ? null : names[i], icons[i], !own && this.tab == target, new Runnable(){

                @Override
                public void run() {
                    if (own) {
                        NetView.this.app.hosting();
                    } else {
                        NetView.this.switchTo(target);
                    }
                }
            });
            this.boxes.add(new float[]{x, this.tabY, tabW, 42.0f});
            x += tabW + gap;
        }
    }

    void show(String name) {
        for (Tab each : Tab.values()) {
            if (!each.name().equalsIgnoreCase(name)) continue;
            this.switchTo(each);
        }
    }

    private void switchTo(Tab next) {
        if (next == this.tab) {
            return;
        }
        this.tab = next;
        this.scroll = 0.0f;
        this.scrollTo = 0.0f;
        this.grab = -1.0f;
        if (next == Tab.TOP) {
            this.app.feeds.loadAutoAdd();
        }
        if (next == Tab.ROOMS) {
            this.rooms.opened();
        }
    }

    private void choose(ServerRow row) {
        long now = System.nanoTime();
        if (row.address.equals(this.clickedKey) && now - this.clickedAt < 450000000L) {
            this.app.host.connect(row);
            return;
        }
        this.selected = row.address;
        this.clickedKey = row.address;
        this.clickedAt = now;
    }

    private ServerRow selectedRow(List<ServerRow> shown) {
        for (ServerRow row : shown) {
            if (!row.address.equals(this.selected)) continue;
            return row;
        }
        return null;
    }

    private void bottom(Ds d, float left, float column, float h, List<ServerRow> shown) {
        Hits hits = this.app.hits;
        final MenuHost host = this.app.host;
        float wide = Math.min(726.0f, column + 6.0f);
        float x = (d.width - wide) / 2.0f;
        float row2 = h - 48.0f - 52.0f;
        float row1 = row2 - 64.0f;
        final ServerRow row = shown == null ? null : this.selectedRow(shown);
        boolean own = row != null && row.source == ServerRow.Source.SAVED;
        Runnable back = new Runnable(){

            @Override
            public void run() {
                NetView.this.app.back();
            }
        };
        if (this.tab == Tab.ROOMS) {
            float bw = 222.0f;
            float bx = (d.width - bw * 2.0f - 12.0f) / 2.0f;
            Kit.button(d, hits, bx, row2, bw, 52.0f, this.rooms.joinLabel(), "play", Kit.Look.ACCENT, this.rooms.canJoin(), new Runnable(){

                @Override
                public void run() {
                    NetView.this.rooms.joinSelected();
                }
            });
            Kit.button(d, hits, bx + bw + 12.0f, row2, bw, 52.0f, MenuLang.text("menu23.btn.back"), "arrow-l", Kit.Look.DARK, true, back);
            return;
        }
        float three = (wide - 24.0f) / 3.0f;
        Kit.button(d, hits, x, row1, three, 52.0f, MenuLang.text("menu23.btn.join"), "play", Kit.Look.ACCENT, row != null, new Runnable(){

            @Override
            public void run() {
                host.connect(row);
            }
        });
        Kit.button(d, hits, x + three + 12.0f, row1, three, 52.0f, MenuLang.text("menu23.btn.direct"), "ext", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                host.directJoin();
            }
        });
        Kit.button(d, hits, x + 2.0f * (three + 12.0f), row1, three, 52.0f, MenuLang.text("menu23.btn.add"), "plus", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                host.addServer();
            }
        });
        float four = (wide - 36.0f) / 4.0f;
        Kit.button(d, hits, x, row2, four, 52.0f, MenuLang.text("menu23.btn.edit"), "edit", Kit.Look.DARK, own, new Runnable(){

            @Override
            public void run() {
                host.editServer(row);
            }
        });
        boolean armed = System.nanoTime() - this.deleteArmedAt < 3000000000L;
        Kit.button(d, hits, x + four + 12.0f, row2, four, 52.0f, MenuLang.text(armed ? "menu23.btn.sure" : "menu23.btn.delete"), "trash", armed ? Kit.Look.DANGER : Kit.Look.DARK, own, new Runnable(){

            @Override
            public void run() {
                NetView.this.delete(row);
            }
        });
        Kit.button(d, hits, x + 2.0f * (four + 12.0f), row2, four, 52.0f, MenuLang.text("menu23.btn.refresh"), "restart", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                NetView.this.reload(true);
                ((NetView)NetView.this).app.feeds.loadAutoAdd();
            }
        });
        Kit.button(d, hits, x + 3.0f * (four + 12.0f), row2, four, 52.0f, MenuLang.text("menu23.btn.back"), "arrow-l", Kit.Look.DARK, true, back);
    }

    static float pulse() {
        return 0.55f + 0.45f * (float)Math.abs(Math.sin((double)System.nanoTime() / 1.2E9 * Math.PI));
    }

    static enum Tab {
        ALL,
        MINE,
        TOP,
        ROOMS;

    }
}

