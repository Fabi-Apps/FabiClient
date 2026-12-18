/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.millida.core.friends.ChatDraft;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.view.FriendsPage;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubSocial;
import net.millida.core.hud.view.HudInterface;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.MenuPage;
import net.millida.core.i18n.Lang;

final class HubChatApp
extends HubApp {
    static final int SEARCH_MAX = 32;
    static final float LIST_WIDTH = 250.0f;
    static final float ROW = 56.0f;
    static final float GAP = 12.0f;
    private final ChatDraft search = new ChatDraft(32);
    private boolean searching;
    private String selected;
    private boolean selectedRoom;
    private HudMenu menu;
    private Hud owner;
    private int listScroll;
    private float listRight;
    private boolean shownNow;

    HubChatApp() {
        super("chat", "hub.app.chat", "h-chat", -13650520, 760, 580);
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return new int[]{400, 180, Math.max(620, Math.min(900, hubWidth - 800)), Math.max(320, hubHeight - 340) + 20};
    }

    void select(String id, boolean room) {
        this.selected = id;
        this.selectedRoom = room;
        this.searching = false;
        FriendsPage page = this.page();
        if (page != null) {
            page.show(id, room);
        }
    }

    private HudMenu menu() {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return null;
        }
        if (this.menu == null || this.owner != hud) {
            this.owner = hud;
            HudInterface host = new HudInterface(hud, true);
            host.links(new Consumer<String>(){

                @Override
                public void accept(String url) {
                    Hub.openLink(url);
                }
            });
            this.menu = new HudMenu(hud, host);
            this.menu.embed(HudMenu.Page.FRIENDS);
            MenuPage page = this.menu.pageOf(HudMenu.Page.FRIENDS);
            if (page instanceof FriendsPage) {
                ((FriendsPage)page).dock(new Consumer<String>(){

                    @Override
                    public void accept(String text) {
                        HubSocial.say(text);
                    }
                });
            }
        }
        return this.menu;
    }

    private FriendsPage page() {
        HudMenu shown = this.menu();
        MenuPage page = shown == null ? null : shown.pageOf(HudMenu.Page.FRIENDS);
        return page instanceof FriendsPage ? (FriendsPage)page : null;
    }

    @Override
    void tick(long now) {
        HubSocial.watch(now);
    }

    @Override
    void render(HubFrame frame, int x, int y, int width, int height) {
        FriendsPage page;
        FriendsFeed feed = HubSocial.friends();
        if (!HubSocial.signedIn(feed)) {
            frame.signIn(x, y, width, height, "msg", Lang.tr("hub.app.chat"), "hub:chat:signin");
            return;
        }
        if (frame.live) {
            feed.visible(true);
            this.shownNow = true;
        }
        if (!((page = this.page()) == null || this.selected == null || this.selected.equals(page.shownChat()) && this.selectedRoom == page.shownRoom())) {
            page.show(this.selected, this.selectedRoom);
        } else if (page != null && page.shownChat() != null) {
            this.selected = page.shownChat();
            this.selectedRoom = page.shownRoom();
        }
        float listW = Math.min(frame.u(250.0f), (float)width * 0.38f);
        this.list(frame, feed, x, y, listW, height);
        this.listRight = (float)x + listW;
        float gap = frame.u(12.0f);
        int cx = Math.round((float)x + listW + gap);
        int cw = Math.round((float)width - listW - gap);
        HudMenu shown = this.menu();
        if (shown != null) {
            shown.renderEmbedded(frame.canvas, frame.look, frame.screenWidth, frame.screenHeight, cx, y, cw, height, frame.mouseX >= cx ? frame.mouseX : -100000, frame.mouseX >= cx ? frame.mouseY : -100000, frame.now);
        }
    }

    private List<Entry> entries(FriendsFeed feed, long now) {
        String needle = this.search.text().trim().toLowerCase(Locale.ROOT);
        ArrayList<Entry> out = new ArrayList<Entry>();
        for (FriendsCodec.Friend friend : feed.friends()) {
            boolean found;
            boolean talked = friend.lastMessageAt > 0L || friend.unread > 0;
            boolean bl = found = !needle.isEmpty() && FriendsPage.matching(Collections.singletonList(friend), needle).size() == 1;
            if ((!needle.isEmpty() || !talked) && !found) continue;
            out.add(new Entry(friend.userId, false, HubSocial.name(friend), HubSocial.head(friend), HubSocial.status(feed, friend, now), friend.unread, friend.lastMessageAt, HubSocial.dot(friend)));
        }
        for (FriendsCodec.Room room : feed.rooms()) {
            if (!needle.isEmpty() && !room.title.toLowerCase(Locale.ROOT).contains(needle)) continue;
            out.add(new Entry(room.id, true, room.title, null, FriendsPage.members(room.members), room.unread, room.lastMessageAt, 0));
        }
        Collections.sort(out, new Comparator<Entry>(){

            @Override
            public int compare(Entry a, Entry b) {
                return Long.compare(b.at, a.at);
            }
        });
        return out;
    }

    private void list(HubFrame frame, FriendsFeed feed, float x, float y, float w, float h) {
        float fieldH = frame.u(34.0f);
        frame.look.field(frame.canvas, x, y, w, fieldH, this.search.text(), Lang.tr("hub.chat.search"), this.searching, frame.now);
        frame.hit(x, y, w, fieldH, new Runnable(){

            @Override
            public void run() {
                HubChatApp.this.searching = true;
            }
        });
        float top = y + fieldH + frame.u(8.0f);
        float bottom = y + h;
        if (!feed.loaded()) {
            frame.empty(x, top, w, bottom - top, "msg", Lang.tr("menu.friends.loading"), "");
            return;
        }
        List<Entry> entries = this.entries(feed, System.currentTimeMillis());
        if (entries.isEmpty()) {
            frame.empty(x, top, w, bottom - top, "msg", this.search.text().isEmpty() ? Lang.tr("hub.chat.none") : Lang.tr("menu.friends.not_found"), this.search.text().isEmpty() ? Lang.tr("hub.chat.none_hint") : "");
            return;
        }
        float rowH = frame.u(56.0f);
        int max = Math.max(0, Math.round((float)entries.size() * (rowH + frame.u(4.0f)) - (bottom - top)));
        this.listScroll = Math.max(0, Math.min(this.listScroll, max));
        HubFrame inner = frame.within(x, top, w, bottom - top);
        frame.canvas.clip(Math.round(x), Math.round(top), Math.round(x + w), Math.round(bottom));
        float ry = top - (float)this.listScroll;
        for (Entry entry : entries) {
            if (ry + rowH >= top && ry <= bottom) {
                this.row(inner, entry, x, ry, w, rowH);
            }
            ry += rowH + frame.u(4.0f);
        }
        frame.canvas.unclip();
    }

    private void row(HubFrame frame, final Entry entry, float x, float y, float w, float h) {
        boolean on = entry.id.equals(this.selected) && entry.room == this.selectedRoom;
        boolean over = frame.over(x, y, w, h);
        float lit = frame.hover("hub:chat:" + entry.id, over);
        int fill = on ? (frame.modern() ? -14671580 : -14013650) : MenuLook.mix(frame.modern() ? -15066339 : -14474201, frame.modern() ? -14671580 : -14013650, lit);
        frame.plate(x, y, w, h, fill);
        if (on) {
            frame.rect(x, y + frame.u(8.0f), frame.u(3.0f), h - frame.u(16.0f), MenuLook.ACCENT);
        }
        float head = frame.u(34.0f);
        float hx = x + frame.u(10.0f);
        float hy = y + (h - head) / 2.0f;
        if (entry.head != null) {
            Heads.draw(frame.canvas, entry.head, hx, hy, head);
            float dot = frame.u(10.0f);
            frame.rect(hx + head - dot + frame.u(2.0f), hy + head - dot + frame.u(2.0f), dot, dot, -16777216);
            frame.rect(hx + head - dot + frame.u(4.0f), hy + head - dot + frame.u(4.0f), dot - frame.u(4.0f), dot - frame.u(4.0f), entry.dot);
        } else {
            frame.look.iconPlate(frame.canvas, hx, hy, head, head, 0.0f, false);
            frame.icon("users", hx + frame.u(8.0f), hy + frame.u(8.0f), head - frame.u(16.0f), -1460801554);
        }
        float tx = hx + head + frame.u(10.0f);
        float right = x + w - frame.u(10.0f);
        if (entry.unread > 0) {
            String count = entry.unread > 99 ? "99+" : String.valueOf(entry.unread);
            float size = frame.u(11.0f);
            float cw = frame.width(count, size, true) + frame.u(10.0f);
            float cy = y + (h - frame.u(18.0f)) / 2.0f;
            Gfx.notch(frame.canvas, right - cw, cy, cw, frame.u(18.0f), frame.u(2.0f), -1750963);
            frame.bold(count, right - cw + frame.u(5.0f), cy + frame.u(2.0f), size, -1);
            right -= cw + frame.u(8.0f);
        }
        float room = right - tx;
        frame.bold(frame.fit(entry.title, frame.u(13.0f), true, room), tx, y + frame.u(10.0f), frame.u(13.0f), entry.unread > 0 ? -1183762 : MenuLook.mix(-1460801554, -1183762, on ? 1.0f : lit));
        frame.text(frame.fit(entry.sub, frame.u(11.0f), false, room), tx, y + frame.u(10.0f) + frame.u(13.0f) * 1.3f + frame.u(2.0f), frame.u(11.0f), -2131890194);
        frame.hit(x, y, w, h, new Runnable(){

            @Override
            public void run() {
                HubChatApp.this.select(entry.id, entry.room);
            }
        });
    }

    @Override
    boolean click(int x, int y, int button) {
        if ((float)x < this.listRight) {
            this.searching = false;
            return true;
        }
        this.searching = false;
        HudMenu shown = this.menu();
        return shown != null && shown.click(x, y, button);
    }

    @Override
    boolean drag(int x, int y) {
        HudMenu shown = this.menu();
        return shown != null && shown.drag(x, y);
    }

    @Override
    void release() {
        HudMenu shown = this.menu();
        if (shown != null) {
            shown.release();
        }
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        if ((float)x < this.listRight) {
            this.listScroll = Math.max(0, this.listScroll + (amount > 0.0 ? -40 : 40));
            return true;
        }
        HudMenu shown = this.menu();
        return shown != null && shown.scroll(x, y, amount);
    }

    @Override
    boolean typing() {
        if (this.searching) {
            return true;
        }
        HudMenu shown = this.menu;
        return shown != null && shown.typing();
    }

    @Override
    boolean key(int code, boolean enter) {
        if (this.searching) {
            if (enter) {
                this.searching = false;
            }
            return enter;
        }
        HudMenu shown = this.menu();
        return shown != null && shown.keyEmbedded(code);
    }

    @Override
    boolean type(char character) {
        if (this.searching) {
            if (character >= ' ' && character != '\u007f' && this.search.type(character)) {
                this.listScroll = 0;
            }
            return true;
        }
        HudMenu shown = this.menu();
        return shown != null && shown.typeEmbedded(character);
    }

    @Override
    boolean backspace() {
        if (this.searching) {
            this.search.backspace();
            this.listScroll = 0;
            return true;
        }
        HudMenu shown = this.menu();
        return shown != null && shown.backspace();
    }

    @Override
    int badge() {
        FriendsFeed feed = HubSocial.friends();
        return HubSocial.signedIn(feed) ? feed.unreadTotal() : 0;
    }

    @Override
    void closed() {
        this.hidden();
    }

    @Override
    void hidden() {
        this.searching = false;
        FriendsFeed feed = HubSocial.friends();
        if (this.shownNow && feed != null) {
            feed.visible(false);
        }
        this.shownNow = false;
        HudMenu shown = this.menu;
        if (shown != null) {
            shown.closed();
        }
    }

    @Override
    boolean pinnable() {
        return false;
    }

    private static final class Entry {
        final String id;
        final boolean room;
        final String title;
        final String head;
        final String sub;
        final int unread;
        final long at;
        final int dot;

        Entry(String id, boolean room, String title, String head, String sub, int unread, long at, int dot) {
            this.id = id;
            this.room = room;
            this.title = title;
            this.head = head;
            this.sub = sub;
            this.unread = unread;
            this.at = at;
            this.dot = dot;
        }
    }
}

