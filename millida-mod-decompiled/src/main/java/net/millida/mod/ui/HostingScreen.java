/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11909
 *  net.minecraft.class_2561
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_4185$class_4241
 *  net.minecraft.class_437
 *  net.minecraft.class_7919
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hosting.Hosting;
import net.millida.core.hosting.HostingConsole;
import net.millida.core.hosting.HostingLinks;
import net.millida.core.hosting.HostingPanel;
import net.millida.core.hosting.HostingStatus;
import net.millida.core.hosting.HostingText;
import net.millida.core.hud.HudHooks;
import net.millida.core.i18n.Lang;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.SignIn;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudConnect;
import net.millida.mod.ui.GuiBlit;
import net.millida.mod.ui.HostingScreens;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_7919;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HostingScreen
extends class_437 {
    private static final int LIST = 0;
    private static final int SERVER = 1;
    private static final int CONSOLE = 0;
    private static final int PLAYERS = 1;
    private static final int FRIENDS = 2;
    private static final int BACKUPS = 3;
    private static final String[] TAB_KEYS = new String[]{"hosting.tab.console", "hosting.tab.players", "hosting.tab.friends", "hosting.tab.backups"};
    private static final String[] TAB_ICONS = new String[]{"console", "players", "friends", "backups"};
    private static final int ACCENT = 8184714;
    private static final int ROW = 34;
    private static final int LINE = 10;
    private final class_437 parent;
    private final HostingPanel panel;
    private int page = 0;
    private int tab = 0;
    private int scroll;
    private String shape = "";
    private long updated;
    private int left;
    private int column;
    private final List<int[]> rows = new ArrayList<int[]>();
    private final List<int[]> icons = new ArrayList<int[]>();
    private final List<String> iconNames = new ArrayList<String>();

    public HostingScreen(class_437 parent, HostingPanel panel) {
        super((class_2561)class_2561.method_43470((String)Lang.tr("hosting.title")));
        this.parent = parent;
        this.panel = panel;
        if (panel.selected() != null) {
            this.page = 1;
        }
    }

    protected void method_25426() {
        this.build();
        this.shape = this.shape();
    }

    private void build() {
        this.panel.open();
        FriendsFeed friends = HostingScreen.friends();
        if (friends != null && friends.signedIn()) {
            friends.refresh();
        }
        this.column = Math.min(this.field_22789 - 20, 380);
        this.left = (this.field_22789 - this.column) / 2;
        this.rows.clear();
        this.icons.clear();
        this.iconNames.clear();
        if (!this.panel.signedIn()) {
            this.bottom(new class_4185[]{this.accent(MenuLang.text("menu23.login.btn"), b -> this.signIn()), this.button(Lang.tr("hosting.button.done"), b -> this.method_25419())});
            return;
        }
        if (this.page == 1 && this.panel.card() == null) {
            this.page = 0;
        }
        if (this.page == 0) {
            this.initList();
        } else {
            this.initServer(this.panel.card());
        }
    }

    private void initList() {
        List<Hosting.Server> servers = this.panel.servers();
        if (!this.panel.listLoaded()) {
            if (this.panel.listError() != null) {
                this.bottom(new class_4185[]{this.button(Lang.tr("hosting.button.retry"), b -> this.panel.refresh()), this.button(Lang.tr("hosting.button.site"), b -> GuiBlit.open(HostingLinks.hosting())), this.button(Lang.tr("hosting.button.done"), b -> this.method_25419())});
            } else {
                this.bottom(new class_4185[]{this.button(Lang.tr("hosting.button.done"), b -> this.method_25419())});
            }
            return;
        }
        if (servers.isEmpty()) {
            class_4185 create = this.accent(Lang.tr("hosting.button.create"), b -> this.site(HostingLinks.hosting()));
            create.method_46421((this.field_22789 - 160) / 2);
            create.method_46419(this.field_22790 / 2 + 10);
            create.method_25358(160);
            this.method_37063(create);
            this.bottom(new class_4185[]{this.button(Lang.tr("hosting.button.done"), b -> this.method_25419())});
            return;
        }
        int fit = Math.max(1, (this.field_22790 - 36 - 40) / 34);
        for (int i = this.scroll = Math.max(0, Math.min(this.scroll, servers.size() - fit)); i < servers.size() && i < this.scroll + fit; ++i) {
            Hosting.Server server = servers.get(i);
            int y = 30 + (i - this.scroll) * 34;
            this.rows.add(new int[]{this.left, y, this.column, 30, i});
            if (HostingStatus.blocked(server.status)) continue;
            class_4185 join = this.accent(Lang.tr("hosting.button.join"), b -> this.joinFromList(server));
            join.method_46421(this.left + this.column - 70);
            join.method_46419(y + 5);
            join.method_25358(64);
            join.field_22763 = !this.panel.busy("power:" + server.id) && !this.panel.waitingToJoin(server.id);
            this.method_37063(join);
        }
        this.bottom(new class_4185[]{this.siteButton(Lang.tr("hosting.button.create"), HostingLinks.hosting()), this.button(Lang.tr("hosting.button.done"), b -> this.method_25419())});
    }

    private void initServer(Hosting.Server server) {
        class_4185 power;
        this.iconButton("back", Lang.tr("hosting.button.back"), this.left, 6, b -> this.back());
        this.iconButton("copy", Lang.tr("hosting.button.copy"), this.left + this.column - 20, 6, b -> this.copy(server));
        int third = (this.column - 8) / 3;
        class_4185 join = this.accent(Lang.tr("hosting.button.join"), b -> this.panel.join(server.id, System.currentTimeMillis()));
        join.field_22763 = !HostingStatus.blocked(server.status) && !this.panel.waitingToJoin(server.id);
        this.place(join, this.left, 32, third);
        boolean busy = this.panel.busy("power:" + server.id);
        boolean control = server.can("control");
        if (HostingStatus.canStop(server.status)) {
            power = this.button(Lang.tr("hosting.button.stop"), b -> this.panel.power(server.id, "stop", e -> {}));
            power.field_22763 = control && !busy;
        } else {
            power = this.button(Lang.tr("hosting.button.start"), b -> this.panel.power(server.id, "start", e -> {}));
            power.field_22763 = control && !busy && HostingStatus.canStart(server.status);
        }
        this.place(power, this.left + third + 4, 32, third);
        class_4185 restart = this.button(Lang.tr("hosting.button.restart"), b -> this.panel.power(server.id, "restart", e -> {}));
        restart.field_22763 = control && !busy && HostingStatus.canRestart(server.status);
        this.place(restart, this.left + (third + 4) * 2, 32, this.column - (third + 4) * 2);
        int quarter = (this.column - 12) / 4;
        for (int i = 0; i < 4; ++i) {
            int target = i;
            class_4185 each = this.button("    " + Lang.tr(TAB_KEYS[i]), b -> this.chooseTab(target));
            each.field_22763 = this.tab != i;
            this.place(each, this.left + (quarter + 4) * i, 84, i == 3 ? this.column - (quarter + 4) * 3 : quarter);
            this.icons.add(new int[]{each.method_46426() + 4, 86});
            this.iconNames.add(TAB_ICONS[i]);
        }
        this.panel.consoleOpen(this.tab == 0);
        this.panel.backupsOpen(this.tab == 3);
        int top = 108;
        int bottomY = this.field_22790 - 32;
        if (this.tab == 0 && server.can("console")) {
            this.place(this.siteButton(Lang.tr("hosting.button.command"), HostingLinks.server(server.id, "console")), this.left + this.column - 120, bottomY - 20, 120);
        } else if (this.tab == 1 && server.can("players")) {
            this.place(this.siteButton(Lang.tr("hosting.button.manage"), HostingLinks.server(server.id, "players")), this.left + this.column - 120, bottomY - 20, 120);
        } else if (this.tab == 2) {
            this.initFriends(server, top, bottomY);
        } else if (this.tab == 3 && server.can("backups")) {
            if (server.backupsAllowed) {
                this.place(this.siteButton(Lang.tr("hosting.button.backup"), HostingLinks.server(server.id, "backups")), this.left + this.column - 120, top, 120);
            } else if (server.owner) {
                this.place(this.siteButton(Lang.tr("hosting.button.plans"), HostingLinks.server(server.id, "tariff")), (this.field_22789 - 110) / 2, top + 24, 110);
            }
        }
        ArrayList<class_4185> foot = new ArrayList<class_4185>();
        foot.add(this.siteButton(Lang.tr("hosting.button.files"), HostingLinks.server(server.id, "files")));
        if (server.owner) {
            foot.add(this.siteButton(Lang.tr("hosting.button.plans"), HostingLinks.server(server.id, "tariff")));
        }
        foot.add(this.button(Lang.tr("hosting.button.back"), b -> this.back()));
        this.bottom(foot.toArray(new class_4185[0]));
    }

    private void initFriends(Hosting.Server server, int top, int bottomY) {
        List<FriendsCodec.Friend> list = this.friendList();
        int y = top + 26;
        int fit = Math.max(1, (bottomY - y) / 22);
        for (int i = this.scroll = Math.max(0, Math.min(this.scroll, list.size() - fit)); i < list.size() && i < this.scroll + fit; ++i) {
            FriendsCodec.Friend friend = list.get(i);
            class_4185 call = this.accent(Lang.tr("hosting.button.call"), b -> this.callFriend(friend));
            call.field_22763 = server.can("players") && friend.nickname != null && !this.panel.busy("call:" + friend.nickname.toLowerCase(Locale.ROOT));
            this.place(call, this.left + this.column - 80, y + (i - this.scroll) * 22, 80);
            call.method_53533(18);
        }
    }

    public void method_25393() {
        this.update(System.currentTimeMillis());
    }

    private boolean update(long now) {
        if (now - this.updated < 50L) {
            return false;
        }
        this.updated = now;
        this.panel.tick(now);
        Hosting.Server ready = this.panel.takeJoin();
        if (ready != null && this.field_22787 != null && ready.address != null && !ready.address.isEmpty()) {
            if (this.field_22787.field_1687 != null) {
                HudConnect.leave(this.field_22787, this);
            }
            HudConnect.connect(this.field_22787, this, HudConnect.server(ready.name, ready.address));
            return true;
        }
        if (this.page == 1 && this.panel.selected() == null) {
            this.page = 0;
        }
        if (!this.shape().equals(this.shape)) {
            this.method_41843();
        }
        return false;
    }

    private String shape() {
        StringBuilder out = new StringBuilder();
        out.append(this.field_22789).append('x').append(this.field_22790).append('|').append(this.page).append('|').append(this.tab).append('|').append(this.scroll).append('|').append(this.panel.signedIn()).append(this.panel.listLoaded()).append(this.panel.listError() != null).append('|');
        Hosting.Server card = this.panel.card();
        if (this.page == 1 && card != null) {
            out.append(card.id).append(card.status).append(card.backupsAllowed).append(card.members.size()).append(this.panel.waitingToJoin(card.id)).append(this.panel.busy("power:" + card.id)).append(this.panel.busy("backup:" + card.id)).append('|');
            for (FriendsCodec.Friend friend : this.friendList()) {
                out.append(friend.userId).append(this.panel.busy("call:" + HostingScreen.lower(friend.nickname))).append(',');
            }
        } else {
            for (Hosting.Server server : this.panel.servers()) {
                out.append(server.id).append(server.status).append(this.panel.busy("power:" + server.id)).append(this.panel.waitingToJoin(server.id)).append(',');
            }
        }
        return out.toString();
    }

    private static String lower(String text) {
        return text == null ? "" : text.toLowerCase(Locale.ROOT);
    }

    public void method_25394(class_332 graphics, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        if (this.update(now)) {
            return;
        }
        super.method_25394(graphics, mouseX, mouseY, delta);
        if (!this.panel.signedIn()) {
            this.centre(graphics, MenuLang.text("menu23.login.title"), this.field_22790 / 2 - 4, -1);
        } else if (this.page == 0) {
            this.drawList(graphics, mouseX, mouseY, now);
        } else if (this.page == 1 && this.panel.card() != null) {
            this.drawServer(graphics, this.panel.card(), now);
        }
        for (int i = 0; i < this.icons.size(); ++i) {
            HostingScreen.icon(graphics, this.iconNames.get(i), this.icons.get(i)[0], this.icons.get(i)[1]);
        }
        String notice = this.panel.notice(now);
        if (notice != null) {
            String shown = HostingText.fit(notice, this.field_22789 - 20, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0));
            int w = this.field_22793.method_1727(shown);
            int y = this.page == 1 ? 112 : this.field_22790 - 44;
            graphics.method_25294((this.field_22789 - w) / 2 - 4, y - 3, (this.field_22789 + w) / 2 + 4, y + 11, -1073741824);
            graphics.method_51433(this.field_22793, shown, (this.field_22789 - w) / 2, y, this.panel.noticeGood() ? -8592502 : -1750963, false);
        }
    }

    private void drawList(class_332 graphics, int mouseX, int mouseY, long now) {
        List<Hosting.Server> servers = this.panel.servers();
        this.centre(graphics, Lang.tr(servers.size() > 1 ? "hosting.title.many" : "hosting.title"), 12, -1);
        if (!this.panel.listLoaded()) {
            if (this.panel.listError() != null) {
                this.centre(graphics, this.panel.listError(), this.field_22790 / 2 - 4, -1750963);
                return;
            }
            int pulse = 48 + (int)(24.0 * (1.0 + Math.sin((double)now / 250.0)));
            for (int i = 0; i < 2; ++i) {
                int y = 30 + i * 34;
                graphics.method_25294(this.left, y, this.left + this.column, y + 34 - 4, pulse << 24 | 0xFFFFFF);
            }
            return;
        }
        if (servers.isEmpty()) {
            HostingScreen.iconAt(graphics, "server", this.field_22789 / 2 - 16, this.field_22790 / 2 - 52, 32);
            this.centre(graphics, Lang.tr("hosting.empty"), this.field_22790 / 2 - 12, -1);
            return;
        }
        for (int[] row : this.rows) {
            Hosting.Server server = servers.get(row[4]);
            boolean over = mouseX >= row[0] && mouseX < row[0] + row[2] && mouseY >= row[1] && mouseY < row[1] + row[3];
            graphics.method_25294(row[0], row[1], row[0] + row[2], row[1] + row[3], over ? 0x60FFFFFF : 0x40000000);
            HostingScreen.iconAt(graphics, "server", row[0] + 6, row[1] + 7, 16);
            HostingScreen.dot(graphics, row[0] + 26, row[1] + 9, this.panel.waitingToJoin(server.id) ? -10166 : HostingStatus.dot(server.status));
            int textX = row[0] + 34;
            int room = row[2] - 34 - 76;
            graphics.method_51433(this.field_22793, HostingText.fit(server.name, room, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0)), textX, row[1] + 6, -1, false);
            graphics.method_51433(this.field_22793, HostingText.fit(HostingText.row(server), room + 8, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0)), row[0] + 26, row[1] + 18, -6250336, false);
        }
    }

    private void drawServer(class_332 graphics, Hosting.Server server, long now) {
        int textLeft = this.left + 26;
        int room = this.column - 52;
        graphics.method_51433(this.field_22793, HostingText.fit(server.name, room, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0)), textLeft, 6, -1, false);
        HostingScreen.dot(graphics, textLeft, 18, this.panel.waitingToJoin(server.id) ? -10166 : HostingStatus.dot(server.status));
        String status = HostingText.status(server, this.panel.waitingToJoin(server.id)) + "  " + server.address;
        graphics.method_51433(this.field_22793, HostingText.fit(status, room - 8, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0)), textLeft + 8, 17, -6250336, false);
        this.drawBars(graphics, server);
        int top = 108;
        int bottomY = this.field_22790 - 32;
        if (this.tab == 0) {
            this.drawConsole(graphics, server, top, bottomY);
        } else if (this.tab == 1) {
            this.drawPlayers(graphics, server, top, bottomY);
        } else if (this.tab == 2) {
            this.drawFriends(graphics, server, top, bottomY);
        } else {
            this.drawBackups(graphics, server, top);
        }
    }

    private void drawBars(class_332 graphics, Hosting.Server server) {
        double ram;
        Hosting.Stats stats = this.panel.stats();
        int each = (this.column - 16) / 3;
        int y = 58;
        double cpu = stats == null ? 0.0 : stats.cpuShare();
        double d = ram = stats == null ? 0.0 : stats.memoryShare();
        double people = server.slots > 0 ? Math.min(1.0, (double)server.online / (double)server.slots) : (server.online > 0 ? 1.0 : 0.0);
        this.bar(graphics, this.left, y, each, Lang.tr("hosting.res.cpu"), stats == null ? "" : HostingText.percent(cpu), cpu);
        this.bar(graphics, this.left + each + 8, y, each, Lang.tr("hosting.res.ram"), stats == null ? "" : HostingText.memory(stats), ram);
        this.bar(graphics, this.left + (each + 8) * 2, y, each, Lang.tr("hosting.res.players"), HostingText.players(server.online, server.slots), people);
    }

    private void bar(class_332 graphics, int x, int y, int w, String label, String value, double share) {
        graphics.method_51433(this.field_22793, label, x, y, -6250336, false);
        String shown = HostingText.fit(value, w - this.field_22793.method_1727(label) - 6, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0));
        graphics.method_51433(this.field_22793, shown, x + w - this.field_22793.method_1727(shown), y, -1, false);
        graphics.method_25294(x, y + 11, x + w, y + 17, -14013910);
        int filled = HostingText.filled(share, w - 2);
        if (filled > 0) {
            graphics.method_25294(x + 1, y + 12, x + 1 + filled, y + 16, HostingText.bar(share));
        }
    }

    private void drawConsole(class_332 graphics, Hosting.Server server, int top, int bottomY) {
        if (!server.can("console")) {
            this.centre(graphics, Lang.tr("hosting.console.no_right"), top + 20, -6250336);
            return;
        }
        int logBottom = bottomY - 24;
        graphics.method_25294(this.left, top, this.left + this.column, logBottom, -1073741824);
        List<String> lines = this.panel.consoleLines();
        if (lines.isEmpty()) {
            this.centre(graphics, Lang.tr("hosting.console.empty"), (top + logBottom) / 2 - 4, -6250336);
            return;
        }
        int fit = Math.max(1, (logBottom - top - 4) / 10);
        int end = Math.max(0, lines.size() - this.scroll);
        int start = Math.max(0, end - fit);
        graphics.method_44379(this.left, top, this.left + this.column, logBottom);
        int y = logBottom - 2 - (end - start) * 10;
        for (int i = start; i < end; ++i) {
            String line = lines.get(i);
            graphics.method_51433(this.field_22793, HostingText.fit(line, this.column - 8, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0)), this.left + 4, y, HostingConsole.colour(line), false);
            y += 10;
        }
        graphics.method_44380();
    }

    private void drawPlayers(class_332 graphics, Hosting.Server server, int top, int bottomY) {
        if (!server.can("players")) {
            this.centre(graphics, Lang.tr("hosting.players.no_right"), top + 20, -6250336);
            return;
        }
        int half = (this.column - 8) / 2;
        graphics.method_51433(this.field_22793, Lang.tr("hosting.res.players") + " " + HostingText.players(server.online, server.slots), this.left, top, -6250336, false);
        List<Hosting.Player> players = this.panel.players();
        if (players.isEmpty()) {
            graphics.method_51433(this.field_22793, Lang.tr("hosting.players.empty"), this.left, top + 18, -1, false);
        }
        int y = top + 14;
        for (Hosting.Player player : players) {
            if (y + 10 > bottomY - 24) break;
            graphics.method_51433(this.field_22793, HostingText.fit(player.name, half - 40, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0)), this.left, y, -1, false);
            if (player.ping >= 0) {
                String ping = player.ping + " ms";
                graphics.method_51433(this.field_22793, ping, this.left + half - this.field_22793.method_1727(ping), y, -6250336, false);
            }
            y += 12;
        }
        int right = this.left + half + 8;
        graphics.method_51433(this.field_22793, Lang.tr("hosting.players.whitelist"), right, top, -6250336, false);
        int listY = top + 14;
        for (Hosting.Member member : server.members) {
            if (listY + 10 > bottomY - 24) break;
            int colour = member.banned ? -1750963 : (member.ownerRow() ? -8592502 : -1);
            graphics.method_51433(this.field_22793, HostingText.fit(member.nickname, half, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0)), right, listY, colour, false);
            listY += 12;
        }
    }

    private void drawFriends(class_332 graphics, Hosting.Server server, int top, int bottomY) {
        graphics.method_51433(this.field_22793, Lang.tr("hosting.friends.title"), this.left, top, -1, false);
        graphics.method_51433(this.field_22793, HostingText.fit(Lang.tr("hosting.friends.address", server.address), this.column, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0)), this.left, top + 12, -6250336, false);
        List<FriendsCodec.Friend> list = this.friendList();
        if (list.isEmpty()) {
            this.centre(graphics, Lang.tr("hosting.friends.empty"), (top + bottomY) / 2, -6250336);
            return;
        }
        int y = top + 26;
        int fit = Math.max(1, (bottomY - y) / 22);
        for (int i = this.scroll; i < list.size() && i < this.scroll + fit; ++i) {
            FriendsCodec.Friend friend = list.get(i);
            int rowY = y + (i - this.scroll) * 22;
            HostingScreen.dot(graphics, this.left + 2, rowY + 6, friend.online ? -10826138 : -7697782);
            String label = friend.displayName != null && !friend.displayName.isEmpty() ? friend.displayName : friend.nickname;
            graphics.method_51433(this.field_22793, HostingText.fit(label, this.column - 100, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0)), this.left + 12, rowY + 5, -1, false);
        }
    }

    private void drawBackups(class_332 graphics, Hosting.Server server, int top) {
        if (!server.can("backups")) {
            this.centre(graphics, Lang.tr("hosting.backups.no_right"), top + 20, -6250336);
            return;
        }
        if (!server.backupsAllowed) {
            this.centre(graphics, Lang.tr("hosting.backups.free"), top + 8, -6250336);
            return;
        }
        if (!this.panel.backupsLoaded()) {
            if (this.panel.backupsError() != null) {
                graphics.method_51433(this.field_22793, HostingText.fit(this.panel.backupsError(), this.column - 120, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0)), this.left, top + 6, -1750963, false);
            }
            return;
        }
        List<Hosting.Backup> backups = this.panel.backups();
        if (backups.isEmpty()) {
            graphics.method_51433(this.field_22793, Lang.tr("hosting.backups.empty"), this.left, top + 6, -6250336, false);
            return;
        }
        int y = top + 26;
        TimeZone zone = TimeZone.getDefault();
        for (int i = this.scroll; i < backups.size() && y + 10 < this.field_22790 - 34; ++i) {
            Hosting.Backup backup = backups.get(i);
            int colour = backup.failed() ? -1750963 : (backup.pending() ? -10166 : -1);
            graphics.method_51433(this.field_22793, HostingText.backup(backup, zone), this.left, y, colour, false);
            y += 12;
        }
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        if (super.method_25402(event, doubleClick)) {
            return true;
        }
        if (this.page == 0) {
            for (int[] row : this.rows) {
                if (!(event.comp_4798() >= (double)row[0]) || !(event.comp_4798() < (double)(row[0] + row[2])) || !(event.comp_4799() >= (double)row[1]) || !(event.comp_4799() < (double)(row[1] + row[3]))) continue;
                this.open(this.panel.servers().get(row[4]));
                return true;
            }
        }
        return false;
    }

    public boolean method_25401(double mouseX, double mouseY, double scrollX, double scrollY) {
        int step;
        int n = scrollY > 0.0 ? 1 : (step = scrollY < 0.0 ? -1 : 0);
        if (step == 0) {
            return super.method_25401(mouseX, mouseY, scrollX, scrollY);
        }
        this.scroll = this.page == 1 && this.tab == 0 ? Math.max(0, Math.min(this.scroll + step * 3, Math.max(0, this.panel.consoleLines().size() - 3))) : Math.max(0, this.scroll - step);
        return true;
    }

    public void method_25419() {
        if (this.field_22787 != null) {
            this.field_22787.method_1507(this.parent);
        }
    }

    public void method_25432() {
        this.panel.close();
        super.method_25432();
    }

    public boolean method_25421() {
        return false;
    }

    private void open(Hosting.Server server) {
        this.panel.select(server.id);
        this.page = 1;
        this.tab = 0;
        this.scroll = 0;
        this.method_41843();
    }

    private void joinFromList(Hosting.Server server) {
        if (!HostingStatus.joinable(server)) {
            this.open(server);
        }
        this.panel.join(server.id, System.currentTimeMillis());
    }

    private void back() {
        this.panel.back();
        this.page = 0;
        this.scroll = 0;
        this.method_41843();
    }

    private void chooseTab(int target) {
        this.tab = target;
        this.scroll = 0;
        this.method_41843();
    }

    private void copy(Hosting.Server server) {
        if (this.field_22787 != null && server.address != null) {
            this.field_22787.field_1774.method_1455(server.address);
            this.panel.say(Lang.tr("hosting.copied"), true, System.currentTimeMillis());
        }
    }

    private void callFriend(FriendsCodec.Friend friend) {
        final FriendsFeed feed = HostingScreen.friends();
        this.panel.call(friend.userId, friend.nickname, feed == null ? null : new HostingPanel.Messenger(){

            @Override
            public void invite(String userId, String address, String serverName, String version, final HostingPanel.Done done) {
                feed.invite(userId, false, address, serverName, version, new FriendsFeed.Done(){

                    @Override
                    public void done(String error) {
                        done.done(error);
                    }
                });
            }
        }, e -> {});
    }

    private List<FriendsCodec.Friend> friendList() {
        FriendsFeed feed = HostingScreen.friends();
        ArrayList<FriendsCodec.Friend> out = new ArrayList<FriendsCodec.Friend>();
        if (feed == null) {
            return out;
        }
        for (FriendsCodec.Friend friend : feed.friends()) {
            if (!friend.online) continue;
            out.add(friend);
        }
        for (FriendsCodec.Friend friend : feed.friends()) {
            if (friend.online) continue;
            out.add(friend);
        }
        return out;
    }

    private static FriendsFeed friends() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.friends();
    }

    private void signIn() {
        class_437 back = this.parent;
        SignIn.open(() -> HostingScreens.open(back));
    }

    private class_4185 button(String label, class_4185.class_4241 press) {
        return class_4185.method_46430((class_2561)class_2561.method_43470((String)label), (class_4185.class_4241)press).method_46434(0, 0, 80, 20).method_46431();
    }

    private class_4185 accent(String label, class_4185.class_4241 press) {
        return class_4185.method_46430((class_2561)class_2561.method_43470((String)label).method_54663(8184714), (class_4185.class_4241)press).method_46434(0, 0, 80, 20).method_46431();
    }

    private class_4185 siteButton(String label, String url) {
        class_4185 button = this.button(label, b -> this.site(url));
        button.method_47400(class_7919.method_47407((class_2561)class_2561.method_43470((String)Lang.tr("hosting.button.site_hint"))));
        return button;
    }

    private void site(String url) {
        GuiBlit.open(url);
    }

    private void place(class_4185 button, int x, int y, int w) {
        button.method_46421(x);
        button.method_46419(y);
        if (w > 0) {
            button.method_25358(w);
        }
        this.method_37063(button);
    }

    private void iconButton(String icon, String tip, int x, int y, class_4185.class_4241 press) {
        class_4185 button = class_4185.method_46430((class_2561)class_2561.method_43473(), (class_4185.class_4241)press).method_46434(x, y, 20, 20).method_46431();
        button.method_47400(class_7919.method_47407((class_2561)class_2561.method_43470((String)tip)));
        this.method_37063(button);
        this.icons.add(new int[]{x + 2, y + 2});
        this.iconNames.add(icon);
    }

    private void bottom(class_4185[] buttons) {
        int gap = 4;
        int w = Math.min(110, (this.column - gap * (buttons.length - 1)) / buttons.length);
        int total = w * buttons.length + gap * (buttons.length - 1);
        int x = (this.field_22789 - total) / 2;
        for (class_4185 each : buttons) {
            this.place(each, x, this.field_22790 - 26, w);
            x += w + gap;
        }
    }

    private void centre(class_332 graphics, String text, int y, int colour) {
        String shown = HostingText.fit(text, this.field_22789 - 20, arg_0 -> ((class_327)this.field_22793).method_1727(arg_0));
        graphics.method_51433(this.field_22793, shown, (this.field_22789 - this.field_22793.method_1727(shown)) / 2, y, colour, false);
    }

    private static void dot(class_332 graphics, int x, int y, int colour) {
        graphics.method_25294(x, y, x + 5, y + 5, -15724528);
        graphics.method_25294(x + 1, y + 1, x + 4, y + 4, colour);
    }

    private static void icon(class_332 graphics, String name, int x, int y) {
        HostingScreen.iconAt(graphics, name, x, y, 16);
    }

    private static void iconAt(class_332 graphics, String name, int x, int y, int size) {
        GuiBlit.draw(graphics, Compat.id("millida", "textures/gui/hosting/" + name + ".png"), x, y, size, size);
    }
}

