/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.friends.ChatContent;
import net.millida.core.friends.ChatDraft;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.view.FriendsPage;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubSocial;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;

final class HubFriendsApp
extends HubApp {
    static final int TAB_ONLINE = 0;
    static final int TAB_OFFLINE = 1;
    static final int TAB_REQUESTS = 2;
    static final int FIELD_NONE = 0;
    static final int FIELD_SEARCH = 1;
    static final int FIELD_ADD = 2;
    static final float ROW = 54.0f;
    static final float CARD = 100.0f;
    static final float POPUP_ROW = 34.0f;
    static final float POPUP_WIDTH = 220.0f;
    private final ChatDraft search = new ChatDraft(32);
    private final ChatDraft adding = new ChatDraft(32);
    private int tab = 0;
    private int field = 0;
    private boolean addOpen;
    private boolean busy;
    private String opened;
    private int scroll;
    private List<Item> popup;
    private float popupX;
    private float popupY;
    private boolean shownNow;

    HubFriendsApp() {
        super("friends", "hub.app.friends", "h-friends", -10566067, 320, 560);
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return new int[]{48, 200, 320, Math.max(320, hubHeight - 340)};
    }

    @Override
    void render(HubFrame frame, int x, int y, int width, int height) {
        final FriendsFeed feed = HubSocial.friends();
        if (!HubSocial.signedIn(feed)) {
            frame.signIn(x, y, width, height, "users", Lang.tr("menu.friends.launcher_only"), "hub:friends:signin");
            return;
        }
        if (frame.live) {
            feed.visible(true);
            feed.wantStreaks(frame.now);
            this.shownNow = true;
        }
        float cy = y;
        ArrayList<FriendsCodec.Friend> online = new ArrayList<FriendsCodec.Friend>();
        ArrayList offline = new ArrayList();
        for (FriendsCodec.Friend friend : FriendsPage.matching(feed.friends(), this.search.text())) {
            (friend.online ? online : offline).add(friend);
        }
        int incoming = feed.incoming().size();
        float cx = x;
        cx += frame.chip(cx, cy, Lang.tr("hub.friends.tab_online"), String.valueOf(online.size()), this.tab == 0, "hub:fr:tab:0", this.tabAction(0)) + frame.u(6.0f);
        cx += frame.chip(cx, cy, Lang.tr("hub.friends.tab_offline"), String.valueOf(offline.size()), this.tab == 1, "hub:fr:tab:1", this.tabAction(1)) + frame.u(6.0f);
        frame.chip(cx, cy, Lang.tr("hub.friends.tab_requests"), incoming > 0 ? String.valueOf(incoming) : null, this.tab == 2, "hub:fr:tab:2", this.tabAction(2));
        float fieldH = frame.u(34.0f);
        float plusW = frame.u(34.0f);
        float fieldW = (float)width - plusW - frame.u(6.0f);
        frame.look.field(frame.canvas, x, cy += frame.u(34.0f) + frame.u(10.0f), fieldW, fieldH, this.search.text(), Lang.tr("hub.friends.search"), this.field == 1, frame.now);
        frame.hit((float)x, cy, fieldW, fieldH, new Runnable(){

            @Override
            public void run() {
                HubFriendsApp.this.field = 1;
            }
        });
        frame.iconButton((float)(x + width) - plusW, cy, plusW, "plus", "hub:fr:add", new Runnable(){

            @Override
            public void run() {
                HubFriendsApp.this.addOpen = !HubFriendsApp.this.addOpen;
                HubFriendsApp.this.field = HubFriendsApp.this.addOpen ? 2 : 0;
            }
        });
        cy += fieldH + frame.u(8.0f);
        if (this.addOpen) {
            String send = Lang.tr("hub.friends.send");
            float sendW = frame.buttonWidth(send);
            float addW = (float)width - sendW - frame.u(6.0f);
            frame.look.field(frame.canvas, x, cy, addW, fieldH, this.adding.text(), Lang.tr("hub.friends.nick"), this.field == 2, frame.now);
            frame.hit((float)x, cy, addW, fieldH, new Runnable(){

                @Override
                public void run() {
                    HubFriendsApp.this.field = 2;
                }
            });
            frame.button((float)(x + width) - sendW, cy, sendW, fieldH, send, MenuLook.Kind.GREEN, "hub:fr:send", new Runnable(){

                @Override
                public void run() {
                    HubFriendsApp.this.sendRequest(feed);
                }
            });
            cy += fieldH + frame.u(8.0f);
        }
        float bottom = y + height;
        if (!feed.loaded()) {
            boolean failed = feed.error() != null;
            frame.empty(x, cy, width, bottom - cy, "users", failed ? Lang.tr("menu.friends.load_failed") : Lang.tr("menu.friends.loading"), failed ? feed.error() : "");
            return;
        }
        HubFrame inner = frame.within(x, cy, width, bottom - cy);
        frame.canvas.clip(x, Math.round(cy), x + width, Math.round(bottom));
        if (this.tab == 2) {
            this.requests(inner, feed, x, cy, width, bottom);
        } else {
            ArrayList<FriendsCodec.Friend> shown;
            ArrayList<FriendsCodec.Friend> arrayList = shown = this.tab == 0 ? online : offline;
            if (shown.isEmpty()) {
                frame.canvas.unclip();
                boolean filtered = !this.search.text().isEmpty();
                frame.empty(x, cy, width, bottom - cy, "users", filtered ? Lang.tr("menu.friends.not_found") : (this.tab == 0 ? Lang.tr("menu.friends.nobody_online") : Lang.tr("hub.friends.all_online")), filtered ? Lang.tr("menu.friends.not_found_hint") : "");
                this.drawPopup(frame, x, y, width, height);
                return;
            }
            this.friends(inner, feed, shown, x, cy, width, bottom);
        }
        frame.canvas.unclip();
        this.drawPopup(frame, x, y, width, height);
    }

    private Runnable tabAction(final int which) {
        return new Runnable(){

            @Override
            public void run() {
                if (HubFriendsApp.this.tab != which) {
                    UiSounds.tab();
                }
                HubFriendsApp.this.tab = which;
                HubFriendsApp.this.scroll = 0;
                HubFriendsApp.this.popup = null;
            }
        };
    }

    private void friends(HubFrame frame, FriendsFeed feed, List<FriendsCodec.Friend> shown, float x, float top, float width, float bottom) {
        float rowH = frame.u(54.0f);
        float cardH = frame.u(100.0f);
        float total = 0.0f;
        for (FriendsCodec.Friend friend : shown) {
            total += rowH + (friend.userId.equals(this.opened) ? cardH : 0.0f);
        }
        int max = Math.max(0, Math.round(total - (bottom - top)));
        this.scroll = Math.max(0, Math.min(this.scroll, max));
        float ry = top - (float)this.scroll;
        for (FriendsCodec.Friend friend : shown) {
            boolean open = friend.userId.equals(this.opened);
            float f = open ? cardH : 0.0f;
            if (ry + rowH + f >= top && ry <= bottom) {
                this.row(frame, feed, friend, x, ry, width, rowH);
                if (open) {
                    this.card(frame, feed, friend, x, ry + rowH, width, cardH);
                }
            }
            ry += rowH + (open ? cardH : 0.0f);
        }
    }

    private void row(final HubFrame frame, final FriendsFeed feed, final FriendsCodec.Friend friend, float x, float y, float w, float h) {
        boolean on = friend.userId.equals(this.opened);
        float lit = frame.hover("hub:fr:row:" + friend.userId, frame.over(x, y, w, h));
        if (on || lit > 0.0f) {
            frame.plate(x, y + frame.u(2.0f), w, h - frame.u(4.0f), MenuLook.mix(frame.modern() ? -15066339 : -14474201, frame.modern() ? -14671580 : -14013650, on ? 1.0f : lit));
        }
        frame.hit(x, y, w, h, new Runnable(){

            @Override
            public void run() {
                HubFriendsApp.this.opened = friend.userId.equals(HubFriendsApp.this.opened) ? null : friend.userId;
                HubFriendsApp.this.popup = null;
            }
        });
        float head = frame.u(36.0f);
        float hx = x + frame.u(8.0f);
        float hy = y + (h - head) / 2.0f;
        Heads.draw(frame.canvas, HubSocial.head(friend), hx, hy, head);
        if (friend.online) {
            float dot = frame.u(12.0f);
            frame.rect(hx + head - dot + frame.u(3.0f), hy + head - dot + frame.u(3.0f), dot, dot, -16777216);
            frame.rect(hx + head - dot + frame.u(5.0f), hy + head - dot + frame.u(5.0f), dot - frame.u(4.0f), dot - frame.u(4.0f), HubSocial.dot(friend));
        }
        if (friend.unread > 0) {
            String count = friend.unread > 9 ? "9+" : String.valueOf(friend.unread);
            float size = frame.u(10.0f);
            float cw = frame.width(count, size, true) + frame.u(8.0f);
            Gfx.notch(frame.canvas, hx + head - cw + frame.u(4.0f), hy - frame.u(4.0f), cw, frame.u(15.0f), frame.u(2.0f), -1750963);
            frame.bold(count, hx + head - cw + frame.u(8.0f), hy - frame.u(3.0f), size, -1);
        }
        final float more = frame.u(28.0f);
        final float mx = x + w - frame.u(6.0f) - more;
        final float my = y + (h - more) / 2.0f;
        frame.glyphButton(mx, my, more, "dots", this.popup != null && friend.userId.equals(this.opened), "hub:fr:more:" + friend.userId, new Runnable(){

            @Override
            public void run() {
                HubFriendsApp.this.opened = friend.userId;
                HubFriendsApp.this.menu(frame, feed, friend, mx + more, my + more);
            }
        });
        float tx = hx + head + frame.u(10.0f);
        float room = mx - frame.u(6.0f) - tx;
        String name = frame.fit(HubSocial.name(friend), frame.u(14.0f), true, room);
        float nameW = frame.bold(name, tx, y + frame.u(9.0f), frame.u(14.0f), friend.online ? -1183762 : -1460801554);
        int streak = feed.streak(friend.userId);
        if (streak > 0) {
            float sx = tx + nameW + frame.u(6.0f);
            frame.icon("flame", sx, y + frame.u(9.0f), frame.u(14.0f), -10179);
            frame.bold(String.valueOf(streak), sx + frame.u(16.0f), y + frame.u(10.0f), frame.u(12.0f), -10179);
        }
        boolean typing = feed.typing(friend.userId, System.currentTimeMillis());
        String status = HubSocial.status(feed, friend, System.currentTimeMillis());
        frame.text(frame.fit(status, frame.u(12.0f), false, room), tx, y + frame.u(9.0f) + frame.u(14.0f) * 1.3f + frame.u(2.0f), frame.u(12.0f), typing ? MenuLook.ACCENT : (friend.playing ? -9649335 : -2131890194));
    }

    private void card(HubFrame frame, final FriendsFeed feed, final FriendsCodec.Friend friend, float x, float y, float w, float h) {
        frame.panel(x, y, w, h - frame.u(6.0f));
        float pad = frame.u(12.0f);
        float line = y + pad;
        String now = friend.playing && friend.serverName != null ? Lang.tr("hub.friends.card_game", friend.serverName) : (friend.online ? HubSocial.status(feed, friend, System.currentTimeMillis()) : Lang.tr("menu.friends.offline"));
        frame.text(Lang.tr("hub.friends.card_now"), x + pad, line, frame.u(12.0f), -2131890194);
        String nowShown = frame.fit(now, frame.u(12.0f), true, w - pad * 2.0f - frame.u(90.0f));
        frame.bold(nowShown, x + w - pad - frame.width(nowShown, frame.u(12.0f), true), line, frame.u(12.0f), -1183762);
        float by = line + frame.u(24.0f);
        float bh = frame.u(32.0f);
        float half = (w - pad * 2.0f - frame.u(6.0f)) / 2.0f;
        if (HubSocial.canJoin(friend)) {
            frame.button(x + pad, by, half, bh, Lang.tr("hub.friends.join"), MenuLook.Kind.GREEN, "hub:fr:join:" + friend.userId, new Runnable(){

                @Override
                public void run() {
                    HubSocial.join(friend);
                }
            });
        } else {
            final float ax = x + pad + half;
            final float ay = by + bh;
            frame.button(x + pad, by, half, bh, Lang.tr("hub.friends.invite_play"), MenuLook.Kind.GREEN, "hub:fr:invite:" + friend.userId, new Runnable(){

                @Override
                public void run() {
                    HubFriendsApp.this.servers(feed, friend, ax, ay);
                }
            });
        }
        frame.button(x + pad + half + frame.u(6.0f), by, half, bh, Lang.tr("hub.friends.write"), MenuLook.Kind.DARK, "hub:fr:write:" + friend.userId, new Runnable(){

            @Override
            public void run() {
                HubSocial.openChat(friend.userId, false);
            }
        });
    }

    private void requests(HubFrame frame, final FriendsFeed feed, float x, float top, float width, float bottom) {
        List<FriendsCodec.Request> incoming = feed.incoming();
        List<FriendsCodec.Request> outgoing = feed.outgoing();
        if (incoming.isEmpty() && outgoing.isEmpty()) {
            frame.empty(x, top, width, bottom - top, "users", Lang.tr("menu.friends.no_requests"), Lang.tr("menu.friends.no_requests_hint"));
            return;
        }
        float rowH = frame.u(54.0f);
        float caption = frame.u(28.0f);
        float actions = frame.u(40.0f);
        float total = (float)incoming.size() * (rowH + actions) + (float)outgoing.size() * rowH + caption * 2.0f;
        int max = Math.max(0, Math.round(total - (bottom - top)));
        this.scroll = Math.max(0, Math.min(this.scroll, max));
        float ry = top - (float)this.scroll;
        frame.caption(Lang.tr("hub.friends.incoming", incoming.size()), x + frame.u(4.0f), ry + frame.u(6.0f));
        ry += caption;
        for (final FriendsCodec.Request request : incoming) {
            this.person(frame, request.nickname, Lang.tr("hub.friends.wants"), x, ry, rowH);
            float half = (width - frame.u(6.0f)) / 2.0f;
            frame.button(x, ry += rowH, half, frame.u(32.0f), Lang.tr("menu.friends.accept"), MenuLook.Kind.GREEN, "hub:fr:acc:" + request.id, new Runnable(){

                @Override
                public void run() {
                    feed.accept(request.id, HubFriendsApp.this.done(Lang.tr("menu.friends.accepted")));
                }
            });
            frame.button(x + half + frame.u(6.0f), ry, half, frame.u(32.0f), Lang.tr("menu.friends.decline"), MenuLook.Kind.DARK, "hub:fr:dec:" + request.id, new Runnable(){

                @Override
                public void run() {
                    feed.decline(request.id, HubFriendsApp.this.done(null));
                }
            });
            ry += actions;
        }
        frame.caption(Lang.tr("hub.friends.outgoing", outgoing.size()), x + frame.u(4.0f), ry + frame.u(6.0f));
        ry += caption;
        for (final FriendsCodec.Request request : outgoing) {
            this.person(frame, request.nickname, Lang.tr("menu.friends.waiting"), x, ry, rowH);
            ry += rowH;
        }
    }

    private void person(HubFrame frame, String nick, String sub, float x, float y, float h) {
        float head = frame.u(36.0f);
        Heads.draw(frame.canvas, nick, x + frame.u(8.0f), y + (h - head) / 2.0f, head);
        float tx = x + frame.u(8.0f) + head + frame.u(10.0f);
        frame.bold(nick, tx, y + frame.u(9.0f), frame.u(14.0f), -1183762);
        frame.text(sub, tx, y + frame.u(9.0f) + frame.u(14.0f) * 1.3f + frame.u(2.0f), frame.u(12.0f), -2131890194);
    }

    private void menu(HubFrame frame, final FriendsFeed feed, final FriendsCodec.Friend friend, final float anchorX, final float anchorY) {
        String call;
        ArrayList<Item> items = new ArrayList<Item>();
        if (friend.online) {
            items.add(new Item("server", Lang.tr("hub.friends.invite_play"), false, new Choice(){

                @Override
                public void run() {
                    HubFriendsApp.this.servers(feed, friend, anchorX, anchorY);
                }
            }));
        }
        if ((call = FriendsFeed.callLink(friend.userId)) != null) {
            items.add(new Item("phone", Lang.tr("hub.friends.call"), false, new Choice(){

                @Override
                public void run() {
                    HubSocial.open(call);
                }
            }));
        }
        items.add(new Item("gift", Lang.tr("hub.friends.gift"), false, new Choice(){

            @Override
            public void run() {
                HubSocial.open("millida://shop");
            }
        }));
        final String profile = FriendsFeed.profileLink(friend);
        if (profile != null) {
            items.add(new Item("user", Lang.tr("menu.friends.profile"), false, new Choice(){

                @Override
                public void run() {
                    HubSocial.open(profile);
                }
            }));
        }
        items.add(new Item("trash", Lang.tr("hub.friends.remove"), true, new Choice(){

            @Override
            public void run() {
                feed.remove(friend.userId, HubFriendsApp.this.done(Lang.tr("menu.friends.removed", HubSocial.name(friend))));
            }
        }));
        items.add(new Item("ban", Lang.tr("menu.friends.block"), true, new Choice(){

            @Override
            public void run() {
                feed.block(friend.userId, HubFriendsApp.this.done(Lang.tr("menu.friends.blocked", HubSocial.name(friend))));
            }
        }));
        this.show(items, anchorX, anchorY);
    }

    private void servers(final FriendsFeed feed, final FriendsCodec.Friend friend, float anchorX, float anchorY) {
        List<String[]> servers = HubSocial.servers(feed);
        if (servers.isEmpty()) {
            HubSocial.say(Lang.tr("hub.chat.no_servers"));
            this.popup = null;
            return;
        }
        ArrayList<Item> items = new ArrayList<Item>();
        for (final String[] server : servers) {
            items.add(new Item("server", server[1], false, new Choice(){

                @Override
                public void run() {
                    if (HubFriendsApp.this.busy) {
                        return;
                    }
                    HubFriendsApp.this.busy = true;
                    feed.invite(friend.userId, false, server[0], server[1], HubFriendsApp.gameVersion(), HubFriendsApp.this.done(Lang.tr("hub.friends.invited", HubSocial.name(friend))));
                }
            }));
        }
        this.show(items, anchorX, anchorY);
    }

    private static String gameVersion() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : ChatContent.version(sources.gameVersion());
    }

    private void show(List<Item> items, float anchorX, float anchorY) {
        this.popup = items;
        this.popupX = anchorX;
        this.popupY = anchorY;
    }

    private void drawPopup(HubFrame frame, float x, float y, float width, float height) {
        List<Item> items = this.popup;
        if (items == null || !frame.live) {
            return;
        }
        frame.hit(x, y, width, height, new Runnable(){

            @Override
            public void run() {
                HubFriendsApp.this.popup = null;
            }
        });
        float row = frame.u(34.0f);
        float pad = frame.u(6.0f);
        float w = Math.min(frame.u(220.0f), width);
        float h = (float)items.size() * row + pad * 2.0f;
        float px = Math.max(x, Math.min(this.popupX - w, x + width - w));
        float py = this.popupY + h > y + height ? Math.max(y, this.popupY - h - frame.u(34.0f)) : this.popupY;
        frame.look.popup(frame.canvas, px, py, w, h);
        for (int i = 0; i < items.size(); ++i) {
            final Item item = items.get(i);
            float ry = py + pad + (float)i * row;
            float rw = w - pad * 2.0f;
            float lit = frame.hover("hub:fr:pop:" + i, frame.over(px + pad, ry, rw, row));
            frame.look.popupRow(frame.canvas, px + pad, ry, rw, row, false, lit);
            int ink = item.danger ? -1750963 : MenuLook.mix(-1460801554, -1183762, lit);
            frame.icon(item.icon, px + pad + frame.u(10.0f), ry + (row - frame.u(16.0f)) / 2.0f, frame.u(16.0f), ink);
            frame.bold(frame.fit(item.label, frame.u(13.0f), true, rw - frame.u(44.0f)), px + pad + frame.u(34.0f), ry + (row - frame.u(13.0f) * 1.2f) / 2.0f, frame.u(13.0f), ink);
            frame.hit(px + pad, ry, rw, row, new Runnable(){

                @Override
                public void run() {
                    HubFriendsApp.this.popup = null;
                    item.choice.run();
                }
            });
        }
    }

    private void sendRequest(FriendsFeed feed) {
        if (this.busy || this.adding.isBlank()) {
            return;
        }
        this.busy = true;
        final String nick = this.adding.text().trim();
        feed.request(nick, new FriendsFeed.Done(){

            @Override
            public void done(String error) {
                HubFriendsApp.this.busy = false;
                if (error == null) {
                    HubFriendsApp.this.adding.clear();
                    HubFriendsApp.this.addOpen = false;
                    HubFriendsApp.this.field = 0;
                }
                HubSocial.say(error != null ? error : Lang.tr("hub.friends.request_sent", nick));
            }
        });
    }

    private FriendsFeed.Done done(final String success) {
        return new FriendsFeed.Done(){

            @Override
            public void done(String error) {
                HubFriendsApp.this.busy = false;
                HubSocial.say(error != null ? error : success);
            }
        };
    }

    @Override
    boolean click(int x, int y, int button) {
        this.field = 0;
        this.popup = null;
        return true;
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        this.scroll = Math.max(0, this.scroll + (amount > 0.0 ? -40 : 40));
        this.popup = null;
        return true;
    }

    private ChatDraft draft() {
        return this.field == 1 ? this.search : (this.field == 2 && this.addOpen ? this.adding : null);
    }

    @Override
    boolean typing() {
        return this.draft() != null;
    }

    @Override
    boolean key(int code, boolean enter) {
        if (!enter || this.draft() == null) {
            return false;
        }
        if (this.field == 2) {
            this.sendRequest(HubSocial.friends());
        } else {
            this.field = 0;
        }
        return true;
    }

    @Override
    boolean type(char character) {
        ChatDraft target = this.draft();
        if (target == null || character < ' ' || character == '\u007f') {
            return false;
        }
        if (target.type(character) && target == this.search) {
            this.scroll = 0;
        }
        return true;
    }

    @Override
    boolean backspace() {
        ChatDraft target = this.draft();
        if (target == null) {
            return false;
        }
        target.backspace();
        return true;
    }

    @Override
    int badge() {
        FriendsFeed feed = HubSocial.friends();
        return HubSocial.signedIn(feed) ? feed.incoming().size() : 0;
    }

    @Override
    void closed() {
        this.field = 0;
        this.popup = null;
    }

    @Override
    void hidden() {
        this.field = 0;
        this.popup = null;
        FriendsFeed feed = HubSocial.friends();
        if (this.shownNow && feed != null) {
            feed.visible(false);
        }
        this.shownNow = false;
    }

    @Override
    boolean pinnable() {
        return false;
    }

    private static final class Item {
        final String icon;
        final String label;
        final boolean danger;
        final Choice choice;

        Item(String icon, String label, boolean danger, Choice choice) {
            this.icon = icon;
            this.label = label;
            this.danger = danger;
            this.choice = choice;
        }
    }

    private static interface Choice {
        public void run();
    }
}

