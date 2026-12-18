/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import net.millida.core.friends.ChatContent;
import net.millida.core.friends.ChatDraft;
import net.millida.core.friends.ChatPictures;
import net.millida.core.friends.ChatVoice;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.ChatText;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubSocial;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.MenuPage;
import net.millida.core.hud.view.PartyView;
import net.millida.core.hud.view.WaypointsPage;
import net.millida.core.i18n.Lang;
import net.millida.core.party.PartyFeed;
import net.millida.core.sound.UiSounds;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointService;
import net.millida.core.waypoints.WaypointShare;

final class FriendsPage
extends MenuPage {
    static final int DRAFT_MAX = 1000;
    static final int SEARCH_MAX = 32;
    static final float CHAT_TEXT = 14.0f;
    static final float LINE = 19.0f;
    static final float BUBBLE_PAD = 12.0f;
    static final int ROW_HEIGHT = 28;
    static final float FIELD = 42.0f;
    static final float STICKER = 110.0f;
    static final float PHOTO_WIDTH = 260.0f;
    static final float PHOTO_HEIGHT = 200.0f;
    static final float VOICE_WIDTH = 240.0f;
    static final float VOICE_HEIGHT = 32.0f;
    static final float META = 11.0f;
    static final long CONFIRM_MILLIS = 4000L;
    static final long DOUBLE_CLICK_MILLIS = 350L;
    static final int OLDER_TRIGGER = 24;
    static final int MAX_LINES = 40;
    static final float BIG_EMOJI_TEXT = 30.0f;
    static final float BIG_LINE = 44.0f;
    static final float QUOTE = 40.0f;
    static final float INVITE_WIDTH = 340.0f;
    static final float INVITE_HEIGHT = 56.0f;
    static final float CALL_HEIGHT = 38.0f;
    static final float MARK_HEIGHT = 92.0f;
    static final float MARK_HEIGHT_MINE = 56.0f;
    static final float REACTION_ROW = 32.0f;
    static final float COMPOSE_BAR = 40.0f;
    static final float EMOJI_CELL = 36.0f;
    static final int EMOJI_COLUMNS = 11;
    static final int STICKER_COLUMNS = 5;
    static final int STICKER_ROWS = 3;
    static final float MENU_WIDTH = 264.0f;
    static final int KEY_LEFT_GLFW = 263;
    static final int KEY_RIGHT_GLFW = 262;
    static final int KEY_HOME_GLFW = 268;
    static final int KEY_END_GLFW = 269;
    static final int KEY_DELETE_GLFW = 261;
    static final int KEY_LEFT_LWJGL = 203;
    static final int KEY_RIGHT_LWJGL = 205;
    static final int KEY_HOME_LWJGL = 199;
    static final int KEY_END_LWJGL = 207;
    static final int KEY_DELETE_LWJGL = 211;
    private static final String[] MONTHS = new String[]{"menu.friends.month.1", "menu.friends.month.2", "menu.friends.month.3", "menu.friends.month.4", "menu.friends.month.5", "menu.friends.month.6", "menu.friends.month.7", "menu.friends.month.8", "menu.friends.month.9", "menu.friends.month.10", "menu.friends.month.11", "menu.friends.month.12"};
    private int friendsSection;
    private final PartyView partyView = new PartyView(this);
    private String chatWith;
    private boolean chatRoom;
    private final ChatDraft draft = new ChatDraft(1000);
    private final ChatDraft search = new ChatDraft(32);
    private final Field draftField = new Field();
    private final Field searchField = new Field();
    private boolean sending;
    private boolean actionsOpen;
    private String confirming;
    private long confirmUntil;
    private String viewing;
    private FriendsCodec.Message replying;
    private FriendsCodec.Message editing;
    private String menuFor;
    private int menuX;
    private int menuY;
    private boolean deleteAsked;
    private boolean emojiOpen;
    private boolean stickerTab;
    private int stickerPage;
    private int lastScrollMax;
    private int renderMouseX;
    private int renderMouseY;
    private long renderNow;
    private final Map<String, List<String>> wrapped = new HashMap<String, List<String>>();
    private int wrappedWidth = -1;
    private Type.Family wrappedFamily;
    private boolean docked;
    private Consumer<String> dockedSay;
    private final List<Unsent> unsent = new ArrayList<Unsent>();
    private boolean searching;
    private static final Pattern SERVER_ADDRESS = Pattern.compile("^[A-Za-z0-9](?:[A-Za-z0-9.-]{0,251}[A-Za-z0-9])?(?::[0-9]{1,5})?$");

    FriendsPage(HudMenu menu) {
        super(menu);
    }

    void dock(Consumer<String> say) {
        this.docked = true;
        this.dockedSay = say;
    }

    void show(String id, boolean room) {
        if (id == null) {
            if (this.chatWith != null) {
                this.closeChat();
            }
            return;
        }
        if (!id.equals(this.chatWith) || room != this.chatRoom) {
            this.openChat(id, room);
        }
    }

    String shownChat() {
        return this.chatWith;
    }

    boolean shownRoom() {
        return this.chatRoom;
    }

    @Override
    void say(String text, long now) {
        if (this.docked && this.dockedSay != null) {
            this.dockedSay.accept(text);
            return;
        }
        super.say(text, now);
    }

    @Override
    void render(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
        PartyFeed party;
        this.renderMouseX = mouseX;
        this.renderMouseY = mouseY;
        this.renderNow = now;
        FriendsFeed feed = HudMenu.feed();
        MenuLook look = this.menu.look();
        if (feed == null || !feed.signedIn()) {
            float bh = look.u(38.0f);
            this.empty(canvas, theme, x, top, width, bottom, Lang.tr("menu.friends.launcher_only"), null);
            String label = Lang.tr("hub.signin");
            float bw = Type.width(canvas, label, Type.Face.BOLD, look.u(13.0f)) + look.u(40.0f);
            float bx = (float)x + ((float)width - bw) / 2.0f;
            float by = (float)(top + bottom) / 2.0f + look.u(16.0f);
            boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh));
            look.button(canvas, bx, by, bw, bh, label, MenuLook.Kind.GREEN, this.menu.hover("fr:signin", over, now), false, look.u(13.0f));
            this.hits.add(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh), HubFrame.SIGN_IN);
            return;
        }
        feed.pictures().frame();
        feed.stickerPictures().frame();
        if (this.chatWith != null) {
            this.chatView(canvas, theme, feed, x, headerY, width, top, bottom, mouseX, mouseY, now);
            return;
        }
        if (this.docked) {
            this.empty(canvas, theme, x, top, width, bottom, Lang.tr("hub.chat.pick"), Lang.tr("hub.chat.pick_hint"));
            return;
        }
        int requests = feed.incoming().size();
        int groups = feed.rooms().size();
        float cx = x;
        float chipY = (float)headerY + look.u(2.0f);
        cx += this.tabChip(canvas, look, cx, chipY, Lang.tr("menu.friends.tab_online_short"), String.valueOf(feed.onlineCount()), 0, mouseX, mouseY, now) + look.u(6.0f);
        cx += this.tabChip(canvas, look, cx, chipY, Lang.tr("menu.friends.tab_all"), String.valueOf(feed.friends().size()), 1, mouseX, mouseY, now) + look.u(6.0f);
        cx += this.tabChip(canvas, look, cx, chipY, Lang.tr("menu.friends.tab_requests_short"), requests > 0 ? String.valueOf(requests) : null, 2, mouseX, mouseY, now) + look.u(6.0f);
        if (groups > 0) {
            cx += this.tabChip(canvas, look, cx, chipY, Lang.tr("menu.friends.tab_groups"), String.valueOf(groups), 3, mouseX, mouseY, now) + look.u(6.0f);
        }
        if ((party = PartyView.feed()) != null) {
            cx += this.tabChip(canvas, look, cx, chipY, Lang.tr("menu.party.tab"), PartyView.count(party), 4, mouseX, mouseY, now) + look.u(6.0f);
        }
        if (this.host.canOpenLinks()) {
            float w = look.chip(canvas, cx, chipY, Lang.tr("menu.friends.invite"), null, false, this.menu.hover("fr:invite", Hits.over(mouseX, mouseY, Math.round(cx), Math.round(chipY), look.ui(110.0f), look.ui(34.0f)), now));
            this.hits.add(Math.round(cx), Math.round(chipY), Math.round(w), look.ui(34.0f), new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.host.open("millida://invite");
                }
            });
        }
        String addLabel = Lang.tr("menu.friends.add");
        float addW = Type.width(canvas, addLabel, Type.Face.BOLD, look.u(13.0f)) + look.u(32.0f);
        float addX = (float)(x + width) - addW;
        float addH = look.u(38.0f);
        boolean addOver = Hits.over(mouseX, mouseY, Math.round(addX), headerY, Math.round(addW), Math.round(addH));
        look.button(canvas, addX, headerY, addW, addH, addLabel, MenuLook.Kind.GREEN, this.menu.hover("fr:add", addOver, now), false, look.u(13.0f));
        this.hits.add(Math.round(addX), headerY, Math.round(addW), Math.round(addH), new Runnable(){

            @Override
            public void run() {
                if (FriendsPage.this.host.canOpenLinks()) {
                    FriendsPage.this.host.open(FriendsFeed.friendsLink());
                }
            }
        });
        float fieldW = look.u(220.0f);
        float fieldX = addX - look.u(10.0f) - fieldW;
        look.field(canvas, fieldX, headerY, fieldW, addH, this.search.text(), Lang.tr("menu.friends.nick"), this.searching, now);
        this.hits.add(Math.round(fieldX), headerY, Math.round(fieldW), Math.round(addH), new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.searching = true;
            }
        });
        float panelY = (float)headerY + look.u(52.0f);
        float panelW = (float)width + look.u(6.0f);
        look.panel(canvas, x, panelY, panelW, (float)bottom - panelY);
        int listTop = Math.round(panelY + look.u(16.0f));
        int listBottom = Math.round((float)bottom - look.u(8.0f));
        if (feed.error() != null && !feed.loaded()) {
            this.empty(canvas, theme, x, listTop, width, bottom, Lang.tr("menu.friends.load_failed"), feed.error());
            return;
        }
        if (!feed.loaded()) {
            this.empty(canvas, theme, x, listTop, width, bottom, Lang.tr("menu.friends.loading"), Lang.tr("menu.friends.loading_hint"));
            return;
        }
        float rowX = (float)x + look.u(16.0f);
        float rowW = panelW - look.u(32.0f);
        if (this.friendsSection == 2) {
            this.requestsList(canvas, theme, feed, rowX, listTop, rowW, listBottom, mouseX, mouseY, now);
        } else if (this.friendsSection == 3) {
            this.roomsList(canvas, theme, feed, rowX, listTop, rowW, listBottom, mouseX, mouseY, now);
        } else if (this.friendsSection == 4 && party != null) {
            this.partyView.render(canvas, theme, feed, party, rowX, listTop, rowW, listBottom, mouseX, mouseY, now);
        } else {
            this.friendsList(canvas, theme, feed, rowX, listTop, rowW, listBottom, mouseX, mouseY, now);
        }
    }

    private float tabChip(HudCanvas canvas, MenuLook look, float x, float y, String label, String count, final int section, int mouseX, int mouseY, long now) {
        float w = look.chip(canvas, x, y, label, count, this.friendsSection == section, 0.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), look.ui(34.0f));
        float lit = this.menu.hover("fr:tab:" + section, over, now);
        if (lit > 0.01f) {
            Gfx.pushAlpha(lit);
            look.chip(canvas, x, y, label, count, this.friendsSection == section, 1.0f);
            Gfx.popAlpha();
        }
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), look.ui(34.0f), new Runnable(){

            @Override
            public void run() {
                if (FriendsPage.this.friendsSection != section) {
                    UiSounds.tab();
                }
                FriendsPage.this.friendsSection = section;
                FriendsPage.this.scroll = 0;
            }
        });
        return w;
    }

    private void friendsList(HudCanvas canvas, Theme theme, FriendsFeed feed, float x, int top, float width, int bottom, int mouseX, int mouseY, long now) {
        List<FriendsCodec.Friend> all = feed.friends();
        ArrayList<FriendsCodec.Friend> shown = new ArrayList<FriendsCodec.Friend>();
        for (FriendsCodec.Friend friend : FriendsPage.matching(all, this.search.text())) {
            if (this.friendsSection != 1 && !friend.online) continue;
            shown.add(friend);
        }
        if (shown.isEmpty()) {
            boolean filtered = !this.search.text().isEmpty();
            this.empty(canvas, theme, Math.round(x), top, Math.round(width), bottom, filtered ? Lang.tr("menu.friends.not_found") : (all.isEmpty() ? Lang.tr("menu.friends.none") : Lang.tr("menu.friends.nobody_online")), filtered ? Lang.tr("menu.friends.not_found_hint") : (all.isEmpty() ? Lang.tr("menu.friends.none_hint") : Lang.tr("menu.friends.nobody_online_hint")));
            return;
        }
        MenuLook look = this.menu.look();
        float rowH = look.u(68.0f);
        int content = Math.round((float)shown.size() * rowH);
        this.scrollMax = Math.max(0, content - (bottom - top));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        canvas.clip(Math.round(x - look.u(14.0f)), top - look.ui(8.0f), Math.round(x + width + look.u(14.0f)), bottom);
        float y = top - this.scroll;
        boolean live = mouseY >= top && mouseY < bottom;
        for (int i = 0; i < shown.size(); ++i) {
            if (y + rowH >= (float)top && y <= (float)bottom) {
                this.friendRow(canvas, look, feed, (FriendsCodec.Friend)shown.get(i), x, y, width, live ? mouseX : -100000, live ? mouseY : -100000, now);
                if (i < shown.size() - 1) {
                    Gfx.rect(canvas, x, y + rowH - look.u(1.0f), width, look.u(1.0f), 0xFFFFFFF);
                }
            }
            y += rowH;
        }
        canvas.unclip();
        this.scrollbar(canvas, theme, Math.round(x + width + look.u(8.0f)), top, bottom - top, content);
    }

    static List<FriendsCodec.Friend> matching(List<FriendsCodec.Friend> friends, String query) {
        String needle;
        String string = needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (needle.isEmpty()) {
            return friends;
        }
        ArrayList<FriendsCodec.Friend> out = new ArrayList<FriendsCodec.Friend>();
        for (FriendsCodec.Friend friend : friends) {
            if (!FriendsPage.contains(friend.nickname, needle) && !FriendsPage.contains(friend.displayName, needle) && !FriendsPage.contains(friend.gameNick, needle)) continue;
            out.add(friend);
        }
        return out;
    }

    private static boolean contains(String value, String needle) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
    }

    static String nameOf(FriendsCodec.Friend friend) {
        return friend.displayName != null && !friend.displayName.isEmpty() ? friend.displayName : friend.nickname;
    }

    private void friendRow(HudCanvas canvas, MenuLook look, final FriendsFeed feed, final FriendsCodec.Friend friend, float x, float y, float width, int mouseX, int mouseY, long now) {
        boolean inGame;
        float head = look.u(40.0f);
        Heads.draw(canvas, Heads.pick(friend.nickname, friend.gameNick), x, y + look.u(14.0f), head);
        float textX = x + look.u(54.0f);
        float bh = look.u(38.0f);
        float by = y + look.u(15.0f);
        float right = x + width;
        String menuKey = "fr:more:" + friend.userId;
        this.iconButton(canvas, look, right -= look.u(50.0f), by, look.u(50.0f), bh, "dots", menuKey, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.more(feed, friend);
            }
        });
        if (this.host.canOpenLinks()) {
            this.iconButton(canvas, look, right -= look.u(58.0f), by, look.u(50.0f), bh, "phone", "fr:call:" + friend.userId, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.host.open(FriendsFeed.callLink(friend.userId));
                }
            });
        }
        this.iconButton(canvas, look, right -= look.u(58.0f), by, look.u(50.0f), bh, "msg", "fr:chat:" + friend.userId, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.openChat(friend.userId, false);
            }
        });
        if (friend.unread > 0) {
            String count = friend.unread > 99 ? "99+" : String.valueOf(friend.unread);
            float cw = Type.width(canvas, count, Type.Face.BOLD, look.u(11.0f)) + look.u(10.0f);
            Gfx.notch(canvas, right + look.u(50.0f) - cw + look.u(4.0f), by - look.u(5.0f), cw, look.u(16.0f), look.u(2.0f), -1750963);
            Type.draw(canvas, count, right + look.u(50.0f) - cw + look.u(9.0f), by - look.u(5.0f) + look.u(1.0f), Type.Face.BOLD, look.u(11.0f), -1);
        }
        boolean bl = inGame = friend.playing && FriendsPage.serverAddress(friend.serverName);
        if (inGame && this.host.canOpenLinks()) {
            String join = Lang.tr("menu.friends.join");
            float jw = Type.width(canvas, join, Type.Face.BOLD, look.u(12.0f)) + look.u(32.0f);
            boolean over = Hits.over(mouseX, mouseY, Math.round(right -= look.u(8.0f) + jw), Math.round(by), Math.round(jw), Math.round(bh));
            look.button(canvas, right, by, jw, bh, join, MenuLook.Kind.GREEN, this.menu.hover("fr:join:" + friend.userId, over, now), false, look.u(12.0f));
            this.hits.add(Math.round(right), Math.round(by), Math.round(jw), Math.round(bh), new Runnable(){

                @Override
                public void run() {
                    if (friend.serverName != null && friend.serverName.matches("[A-Za-z0-9.-]{1,253}(:[0-9]{1,5})?")) {
                        FriendsPage.this.host.open("millida://join/" + friend.serverName);
                    }
                }
            });
        }
        float nameW = right - textX - look.u(16.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, FriendsPage.nameOf(friend), nameW, look.u(15.0f)), textX, y + look.u(16.0f), Type.Face.BOLD, look.u(15.0f), friend.online ? -1183762 : -1460801554);
        int dot = inGame || friend.playing ? -9649335 : (friend.online ? -11563521 : -10855325);
        Gfx.rect(canvas, textX, y + look.u(41.0f), look.u(8.0f), look.u(8.0f), dot);
        String status = feed.typing(friend.userId, System.currentTimeMillis()) ? Lang.tr("menu.friends.typing") : (friend.status == null || friend.status.isEmpty() ? (friend.online ? Lang.tr("menu.friends.online") : Lang.tr("menu.friends.offline")) : friend.status);
        Type.draw(canvas, HudMenu.fitBold(canvas, status, nameW - look.u(14.0f), look.u(12.0f)), textX + look.u(14.0f), y + look.u(38.0f), Type.Face.REGULAR, look.u(12.0f), -1930563602);
    }

    static boolean serverAddress(String value) {
        return value != null && SERVER_ADDRESS.matcher(value).matches();
    }

    private void more(final FriendsFeed feed, final FriendsCodec.Friend friend) {
        String profile;
        final ArrayList<Runnable> actions = new ArrayList<Runnable>();
        ArrayList<String> labels = new ArrayList<String>();
        String string = profile = this.host.canOpenLinks() ? FriendsFeed.profileLink(friend) : null;
        if (profile != null) {
            labels.add(Lang.tr("menu.friends.profile"));
            actions.add(new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.host.open(profile);
                }
            });
        }
        labels.add(Lang.tr("menu.friends.remove"));
        actions.add(new Runnable(){

            @Override
            public void run() {
                feed.remove(friend.userId, FriendsPage.this.leaving(Lang.tr("menu.friends.removed", FriendsPage.nameOf(friend))));
            }
        });
        labels.add(Lang.tr("menu.friends.block"));
        actions.add(new Runnable(){

            @Override
            public void run() {
                feed.block(friend.userId, FriendsPage.this.leaving(Lang.tr("menu.friends.blocked", FriendsPage.nameOf(friend))));
            }
        });
        this.menu.menuList(this.lastMouseX(), this.lastMouseY(), labels, new HudMenu.Pick(){

            @Override
            public void pick(int index) {
                ((Runnable)actions.get(index)).run();
            }
        });
    }

    private int lastMouseX() {
        return this.renderMouseX;
    }

    private int lastMouseY() {
        return this.renderMouseY;
    }

    private void iconButton(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, String icon, String key, int mouseX, int mouseY, long now, Runnable action) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        look.iconButton(canvas, x, y, w, h, icon, this.menu.hover(key, over, now), false);
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
    }

    private void roomsList(HudCanvas canvas, Theme theme, FriendsFeed feed, float x, int top, float width, int bottom, int mouseX, int mouseY, long now) {
        List<FriendsCodec.Room> rooms = feed.rooms();
        if (rooms.isEmpty()) {
            this.empty(canvas, theme, Math.round(x), top, Math.round(width), bottom, Lang.tr("menu.friends.no_groups"), Lang.tr("menu.friends.no_groups_hint"));
            return;
        }
        MenuLook look = this.menu.look();
        float rowH = look.u(68.0f);
        int content = Math.round((float)rooms.size() * rowH);
        this.scrollMax = Math.max(0, content - (bottom - top));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        canvas.clip(Math.round(x - look.u(14.0f)), top - look.ui(8.0f), Math.round(x + width + look.u(14.0f)), bottom);
        float y = top - this.scroll;
        boolean live = mouseY >= top && mouseY < bottom;
        for (int i = 0; i < rooms.size(); ++i) {
            final FriendsCodec.Room room = rooms.get(i);
            if (y + rowH >= (float)top && y <= (float)bottom) {
                float box = look.u(40.0f);
                Gfx.notch(canvas, x, y + look.u(14.0f), box, box, look.u(4.0f), -14013392);
                PxArt.icon(canvas, "users", x + look.u(8.0f), y + look.u(22.0f), box - look.u(16.0f), true, -1460801554);
                float right = x + width - look.u(50.0f);
                this.iconButton(canvas, look, right, y + look.u(15.0f), look.u(50.0f), look.u(38.0f), "msg", "fr:room:" + room.id, live ? mouseX : -100000, live ? mouseY : -100000, now, new Runnable(){

                    @Override
                    public void run() {
                        FriendsPage.this.openChat(room.id, true);
                    }
                });
                float textX = x + look.u(54.0f);
                Type.draw(canvas, HudMenu.fitBold(canvas, room.title, right - textX - look.u(16.0f), look.u(15.0f)), textX, y + look.u(16.0f), Type.Face.BOLD, look.u(15.0f), -1183762);
                String sub = FriendsPage.members(room.members) + (room.unread > 0 ? " \u00b7 " + Lang.tr("menu.friends.unread", room.unread) : "");
                Type.draw(canvas, sub, textX, y + look.u(38.0f), Type.Face.REGULAR, look.u(12.0f), -1930563602);
                if (i < rooms.size() - 1) {
                    Gfx.rect(canvas, x, y + rowH - look.u(1.0f), width, look.u(1.0f), 0xFFFFFFF);
                }
            }
            y += rowH;
        }
        canvas.unclip();
        this.scrollbar(canvas, theme, Math.round(x + width + look.u(8.0f)), top, bottom - top, content);
    }

    static String members(int count) {
        int tens = count % 100;
        int last = count % 10;
        if (!Lang.russian()) {
            return Lang.tr(count == 1 ? "menu.friends.members_one" : "menu.friends.members_many", count);
        }
        return Lang.tr(tens >= 11 && tens <= 14 ? "menu.friends.members_many" : (last == 1 ? "menu.friends.members_one" : (last >= 2 && last <= 4 ? "menu.friends.members_few" : "menu.friends.members_many")), count);
    }

    private void openChat(String id, boolean room) {
        FriendsFeed feed = HudMenu.feed();
        if (feed == null) {
            return;
        }
        this.chatWith = id;
        this.chatRoom = room;
        this.searching = false;
        this.draft.clear();
        this.draftField.start = 0;
        this.actionsOpen = false;
        this.confirming = null;
        this.viewing = null;
        this.resetCompose();
        this.scroll = 0;
        this.lastScrollMax = 0;
        if (room) {
            feed.openRoom(id);
        } else {
            feed.open(id);
        }
    }

    private void closeChat() {
        this.chatWith = null;
        this.chatRoom = false;
        this.actionsOpen = false;
        this.confirming = null;
        this.viewing = null;
        this.resetCompose();
        this.scroll = 0;
        this.wrapped.clear();
        FriendsFeed feed = HudMenu.feed();
        if (feed != null) {
            feed.close();
        }
    }

    private void requestsList(HudCanvas canvas, Theme theme, final FriendsFeed feed, float x, int top, float width, int bottom, int mouseX, int mouseY, long now) {
        List<FriendsCodec.Request> incoming = feed.incoming();
        List<FriendsCodec.Request> outgoing = feed.outgoing();
        if (incoming.isEmpty() && outgoing.isEmpty()) {
            this.empty(canvas, theme, Math.round(x), top, Math.round(width), bottom, Lang.tr("menu.friends.no_requests"), Lang.tr("menu.friends.no_requests_hint"));
            return;
        }
        MenuLook look = this.menu.look();
        float rowH = look.u(68.0f);
        float captionH = look.u(30.0f);
        int content = Math.round((float)(incoming.size() + outgoing.size()) * rowH + (incoming.isEmpty() ? 0.0f : captionH) + (outgoing.isEmpty() ? 0.0f : captionH));
        this.scrollMax = Math.max(0, content - (bottom - top));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        canvas.clip(Math.round(x - look.u(14.0f)), top - look.ui(8.0f), Math.round(x + width + look.u(14.0f)), bottom);
        boolean live = mouseY >= top && mouseY < bottom;
        float y = top - this.scroll;
        for (int pass = 0; pass < 2; ++pass) {
            List<FriendsCodec.Request> list;
            List<FriendsCodec.Request> list2 = list = pass == 0 ? incoming : outgoing;
            if (list.isEmpty()) continue;
            look.caption(canvas, Lang.tr(pass == 0 ? "menu.friends.incoming" : "menu.friends.outgoing"), x, y + look.u(6.0f));
            y += captionH;
            for (final FriendsCodec.Request request : list) {
                if (y + rowH >= (float)top && y <= (float)bottom) {
                    Heads.draw(canvas, request.nickname, x, y + look.u(14.0f), look.u(40.0f));
                    Type.draw(canvas, request.nickname, x + look.u(54.0f), y + look.u(25.0f), Type.Face.BOLD, look.u(15.0f), -1183762);
                    float bh = look.u(38.0f);
                    float by = y + look.u(15.0f);
                    if (pass == 0) {
                        String decline = Lang.tr("menu.friends.decline");
                        String accept = Lang.tr("menu.friends.accept");
                        float dw = Type.width(canvas, decline, Type.Face.BOLD, look.u(12.0f)) + look.u(32.0f);
                        float aw = Type.width(canvas, accept, Type.Face.BOLD, look.u(12.0f)) + look.u(32.0f);
                        float dx = x + width - dw;
                        float ax = dx - look.u(8.0f) - aw;
                        int mx = live ? mouseX : -100000;
                        int my = live ? mouseY : -100000;
                        look.button(canvas, ax, by, aw, bh, accept, MenuLook.Kind.GREEN, this.menu.hover("fr:acc:" + request.id, Hits.over(mx, my, Math.round(ax), Math.round(by), Math.round(aw), Math.round(bh)), now), false, look.u(12.0f));
                        look.button(canvas, dx, by, dw, bh, decline, MenuLook.Kind.DARK, this.menu.hover("fr:dec:" + request.id, Hits.over(mx, my, Math.round(dx), Math.round(by), Math.round(dw), Math.round(bh)), now), false, look.u(12.0f));
                        if (live) {
                            this.hits.add(Math.round(ax), Math.round(by), Math.round(aw), Math.round(bh), new Runnable(){

                                @Override
                                public void run() {
                                    feed.accept(request.id, FriendsPage.this.report(Lang.tr("menu.friends.accepted")));
                                }
                            });
                            this.hits.add(Math.round(dx), Math.round(by), Math.round(dw), Math.round(bh), new Runnable(){

                                @Override
                                public void run() {
                                    feed.decline(request.id, FriendsPage.this.report(null));
                                }
                            });
                        }
                    } else {
                        String waiting = Lang.tr("menu.friends.waiting");
                        float ww = Type.width(canvas, waiting, Type.Face.REGULAR, look.u(12.0f));
                        Type.draw(canvas, waiting, x + width - ww, y + look.u(27.0f), Type.Face.REGULAR, look.u(12.0f), -2131890194);
                    }
                    Gfx.rect(canvas, x, y + rowH - look.u(1.0f), width, look.u(1.0f), 0xFFFFFFF);
                }
                y += rowH;
            }
        }
        canvas.unclip();
        this.scrollbar(canvas, theme, Math.round(x + width + look.u(8.0f)), top, bottom - top, content);
    }

    private void chatView(HudCanvas canvas, Theme theme, FriendsFeed feed, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
        float cx;
        float headX;
        boolean typing;
        FriendsCodec.Room room;
        MenuLook look = this.menu.look();
        FriendsCodec.Friend friend = this.chatRoom ? null : feed.friend(this.chatWith);
        FriendsCodec.Room room2 = room = this.chatRoom ? feed.room(this.chatWith) : null;
        String name = friend != null ? FriendsPage.nameOf(friend) : (room != null ? room.title : Lang.tr("menu.friends.chat"));
        boolean bl = typing = !this.chatRoom && feed.typing(this.chatWith, System.currentTimeMillis());
        String status = this.chatRoom ? (room == null ? "" : FriendsPage.members(room.members)) : (typing ? Lang.tr("menu.friends.typing") : (friend == null ? "" : (this.docked ? HubSocial.status(feed, friend, System.currentTimeMillis()) : (friend.status == null || friend.status.isEmpty() ? (friend.online ? Lang.tr("menu.friends.online") : Lang.tr("menu.friends.offline")) : friend.status))));
        float bh = look.u(38.0f);
        float bw = look.u(48.0f);
        if (!this.docked) {
            this.chatButton(canvas, look, x, headerY, bw, bh, "arrow-l", false, "fr:back", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.closeChat();
                }
            });
        }
        float panelW = this.docked ? (float)width : (float)width + look.u(6.0f);
        float right = (float)x + panelW;
        final String target = this.chatWith;
        if (!this.chatRoom) {
            this.chatButton(canvas, look, right -= bw, headerY, bw, bh, "dots", this.actionsOpen, "fr:actions", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.actionsOpen = !FriendsPage.this.actionsOpen;
                    FriendsPage.this.confirming = null;
                }
            });
            right -= look.u(8.0f);
        }
        if (this.host.canOpenLinks()) {
            final String profile = FriendsFeed.profileLink(friend);
            if (profile != null) {
                this.chatButton(canvas, look, right -= bw, headerY, bw, bh, "info", false, "fr:profile", mouseX, mouseY, now, new Runnable(){

                    @Override
                    public void run() {
                        FriendsPage.this.host.open(profile);
                    }
                });
                right -= look.u(8.0f);
            }
            final boolean group = this.chatRoom;
            this.chatButton(canvas, look, right -= bw, headerY, bw, bh, "phone", false, "fr:call", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    if (group) {
                        FriendsPage.this.host.open(FriendsFeed.friendsLink());
                        FriendsPage.this.say(Lang.tr("menu.friends.group_call"), System.currentTimeMillis());
                    } else {
                        FriendsPage.this.host.open(FriendsFeed.callLink(target));
                    }
                }
            });
            right -= look.u(8.0f);
        }
        float head = look.u(38.0f);
        float f = headX = this.docked ? (float)x : (float)x + bw + look.u(14.0f);
        if (friend != null) {
            Heads.draw(canvas, Heads.pick(friend.nickname, friend.gameNick), headX, headerY, head);
        } else {
            look.iconPlate(canvas, headX, headerY, head, head, 0.0f, false);
            PxArt.icon(canvas, "users", headX + look.u(9.0f), (float)headerY + look.u(9.0f) - (look.modern ? 0.0f : look.u(1.0f)), look.u(20.0f), true, -1460801554);
        }
        float textX = headX + head + look.u(12.0f);
        float nameW = right - textX - look.u(4.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, name, nameW, look.u(15.0f)), textX, (float)headerY + look.u(1.0f), Type.Face.BOLD, look.u(15.0f), -1183762);
        float statusX = textX;
        if (friend != null) {
            boolean inGame = friend.playing;
            int dot = inGame ? -9649335 : (friend.online ? -11563521 : -10855325);
            Gfx.rect(canvas, textX, (float)headerY + look.u(25.0f), look.u(8.0f), look.u(8.0f), dot);
            statusX += look.u(14.0f);
        }
        Type.draw(canvas, Type.fit(canvas, status, Type.Face.REGULAR, look.u(12.0f), nameW - (statusX - textX)), statusX, (float)headerY + look.u(22.0f), Type.Face.REGULAR, look.u(12.0f), typing ? MenuLook.ACCENT : -1930563602);
        float inputH = look.u(42.0f);
        boolean composing = this.replying != null || this.editing != null;
        Unsent failed = this.docked ? this.unsentHere() : null;
        float barH = (composing ? look.u(40.0f) + look.u(8.0f) : 0.0f) + (failed != null ? look.u(40.0f) + look.u(8.0f) : 0.0f);
        float panelY = (float)headerY + look.u(52.0f);
        float panelBottom = (float)bottom - inputH - look.u(10.0f) - barH;
        look.panel(canvas, x, panelY, panelW, panelBottom - panelY);
        int innerX = Math.round((float)x + look.u(16.0f));
        int innerW = Math.round(panelW - look.u(40.0f));
        int listTop = Math.round(panelY + look.u(12.0f));
        if (this.actionsOpen && friend != null) {
            listTop = this.actions(canvas, look, feed, friend, innerX, listTop, mouseX, mouseY, now) + look.ui(12.0f);
        }
        int listBottom = Math.round(panelBottom - look.u(10.0f));
        FriendsFeed.Conversation conversation = feed.conversation();
        if (conversation == null || conversation.loading) {
            this.empty(canvas, theme, x, listTop, Math.round(panelW), listBottom, Lang.tr("menu.friends.loading_chat"), "");
        } else if (conversation.messages.isEmpty()) {
            this.empty(canvas, theme, x, listTop, Math.round(panelW), listBottom, Lang.tr("menu.friends.chat_empty"), Lang.tr("menu.friends.chat_empty_hint"));
        } else {
            this.messages(canvas, theme, look, feed, conversation, innerX, listTop, innerW, listBottom, mouseX, mouseY, Math.round((float)x + panelW - look.u(14.0f)));
        }
        float fieldY = (float)bottom - inputH;
        float side = look.u(48.0f);
        float emojiX = cx = (float)x;
        String voiceError = feed.voice().takeError();
        if (voiceError != null) {
            this.say(voiceError, now);
        }
        if (feed.recordingVoice()) {
            this.recordingBar(canvas, look, feed, x, fieldY, panelW, inputH, mouseX, mouseY, now);
        } else {
            boolean over;
            float inviteW;
            float labelSize;
            String label;
            String server;
            this.chatButton(canvas, look, cx, fieldY, side, inputH, "smile", this.emojiOpen, "fr:emoji", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.emojiOpen = !FriendsPage.this.emojiOpen;
                    FriendsPage.this.menuFor = null;
                    FriendsFeed asked = HudMenu.feed();
                    if (FriendsPage.this.emojiOpen && asked != null) {
                        asked.wantStickers(System.currentTimeMillis());
                    }
                }
            });
            cx += side + look.u(8.0f);
            String string = server = this.editing == null ? FriendsPage.currentServer() : null;
            if (this.docked && this.editing == null) {
                label = Lang.tr("hub.chat.call_to_play");
                labelSize = look.u(13.0f);
                inviteW = Type.width(canvas, label, Type.Face.BOLD, labelSize) + look.u(32.0f);
                over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(fieldY), Math.round(inviteW), Math.round(inputH));
                look.button(canvas, cx, fieldY, inviteW, inputH, label, MenuLook.Kind.DARK, this.menu.hover("fr:invite-play", over, now), false, labelSize);
                final int anchorX = Math.round(cx + inviteW);
                final int anchorY = Math.round(fieldY);
                this.hits.add(Math.round(cx), Math.round(fieldY), Math.round(inviteW), Math.round(inputH), new Runnable(){

                    @Override
                    public void run() {
                        FriendsPage.this.invitePick(anchorX, anchorY);
                    }
                });
                cx += inviteW + look.u(8.0f);
            } else if (server != null) {
                label = Lang.tr("menu.friends.invite_server");
                labelSize = look.u(13.0f);
                inviteW = Type.width(canvas, label, Type.Face.BOLD, labelSize) + look.u(32.0f);
                over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(fieldY), Math.round(inviteW), Math.round(inputH));
                look.button(canvas, cx, fieldY, inviteW, inputH, label, MenuLook.Kind.DARK, this.menu.hover("fr:invite-server", over, now), false, labelSize);
                this.hits.add(Math.round(cx), Math.round(fieldY), Math.round(inviteW), Math.round(inputH), new Runnable(){

                    @Override
                    public void run() {
                        FriendsPage.this.inviteHere(server);
                    }
                });
                cx += inviteW + look.u(8.0f);
            }
            float sendW = look.u(48.0f);
            float fieldW = (float)x + panelW - sendW - look.u(8.0f) - cx;
            this.field(canvas, look, this.draft, this.draftField, this.editing != null ? Lang.tr("menu.friends.edit_placeholder") : Lang.tr("menu.friends.message"), cx, fieldY, fieldW, inputH, this.viewing == null, now);
            float sendX = cx + fieldW + look.u(8.0f);
            boolean ready = !this.draft.isBlank() && !this.sending;
            final boolean mic = this.draft.isBlank() && this.editing == null;
            boolean sendOver = Hits.over(mouseX, mouseY, Math.round(sendX), Math.round(fieldY), Math.round(sendW), Math.round(inputH));
            look.plate(canvas, sendX, fieldY, sendW, inputH, ready ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, this.menu.hover("fr:send", sendOver, now), false);
            float sendIcon = look.u(18.0f);
            PxArt.icon(canvas, mic ? "mic" : (this.editing != null ? "check" : "send"), sendX + (sendW - sendIcon) / 2.0f, fieldY + (inputH - sendIcon) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), sendIcon, true, ready ? MenuLook.ON_ACCENT : (mic && !this.sending ? -1183762 : -2131890194));
            this.hits.add(Math.round(sendX), Math.round(fieldY), Math.round(sendW), Math.round(inputH), new Runnable(){

                @Override
                public void run() {
                    if (mic) {
                        FriendsPage.this.startVoice();
                    } else {
                        FriendsPage.this.sendDraft();
                    }
                }
            });
        }
        if (composing) {
            this.composeBar(canvas, look, conversation, x, fieldY - look.u(8.0f) - look.u(40.0f), panelW, look.u(40.0f), mouseX, mouseY, now);
        }
        if (failed != null) {
            float failedY = fieldY - (look.u(40.0f) + look.u(8.0f)) * (composing ? 2.0f : 1.0f);
            this.unsentBar(canvas, look, failed, x, failedY, panelW, look.u(40.0f), mouseX, mouseY, now);
        }
        if (this.viewing == null && this.emojiOpen) {
            this.emojiPicker(canvas, look, x, panelY, (float)x + panelW, fieldY - look.u(8.0f), emojiX, mouseX, mouseY, now);
        } else if (this.viewing == null && this.menuFor != null && conversation != null) {
            this.messageMenu(canvas, look, feed, conversation, x, panelY, (float)x + panelW, panelBottom, mouseX, mouseY, now);
        }
        if (this.viewing != null && conversation != null) {
            this.viewer(canvas, look, feed, (float)x + look.u(2.0f), panelY + look.u(2.0f), panelW - look.u(4.0f), panelBottom - panelY - look.u(4.0f));
        }
    }

    private void recordingBar(HudCanvas canvas, MenuLook look, FriendsFeed feed, float x, float y, float width, float height, int mouseX, int mouseY, long now) {
        ChatVoice voice = feed.voice();
        float side = look.u(48.0f);
        this.iconButton(canvas, look, x, y, side, height, "trash", "fr:voice:cancel", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.finishVoice(false);
            }
        });
        float sendX = x + width - side;
        float boxX = x + side + look.u(8.0f);
        float boxW = sendX - look.u(8.0f) - boxX;
        look.fieldBox(canvas, boxX, y, boxW, height, true);
        float dot = look.u(10.0f);
        float mid = y + height / 2.0f;
        if (now / 500L % 2L == 0L) {
            Gfx.rect(canvas, boxX + look.u(16.0f), mid - dot / 2.0f, dot, dot, -1750963);
        }
        long recorded = voice.recordedMillis();
        float size = look.u(14.0f);
        float textY = mid - size * 0.6f;
        float timeX = boxX + look.u(16.0f) + dot + look.u(10.0f);
        float timeW = Type.draw(canvas, FriendsPage.duration(recorded), timeX, textY, Type.Face.BOLD, size, -1183762);
        float right = boxX + boxW - look.u(16.0f);
        long left = Math.max(0L, 120000L - recorded);
        if (left < 10000L) {
            String rest = FriendsPage.duration(left);
            float restW = Type.width(canvas, rest, Type.Face.REGULAR, look.u(11.0f));
            Type.draw(canvas, rest, right - restW, mid - look.u(11.0f) * 0.6f, Type.Face.REGULAR, look.u(11.0f), -1750963);
            right -= restW + look.u(12.0f);
        }
        float waveLeft = timeX + timeW + look.u(16.0f);
        float step = Math.max(2.0f / (float)Math.max(1, canvas.guiScale()), look.u(5.0f));
        float bar = Math.max(1.0f / (float)Math.max(1, canvas.guiScale()), look.u(3.0f));
        int count = Math.max(0, (int)((right - waveLeft) / step));
        float[] levels = voice.liveLevels();
        for (int i = 0; i < count; ++i) {
            int from = levels.length - count + i;
            float level = from >= 0 ? Math.min(1.0f, (float)Math.sqrt(levels[from]) * 1.35f) : 0.0f;
            float half = look.u(1.5f) + level * look.u(9.0f);
            Gfx.rect(canvas, right - (float)(count - i) * step, mid - half, bar, half * 2.0f, from >= 0 ? MenuLook.ACCENT : 871231470);
        }
        boolean over = Hits.over(mouseX, mouseY, Math.round(sendX), Math.round(y), Math.round(side), Math.round(height));
        look.plate(canvas, sendX, y, side, height, MenuLook.Kind.GREEN, this.menu.hover("fr:voice:send", over, now), false);
        float icon = look.u(18.0f);
        PxArt.icon(canvas, "send", sendX + (side - icon) / 2.0f, y + (height - icon) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), icon, true, MenuLook.ON_ACCENT);
        this.hits.add(Math.round(sendX), Math.round(y), Math.round(side), Math.round(height), new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.finishVoice(true);
            }
        });
    }

    private void startVoice() {
        FriendsFeed feed = HudMenu.feed();
        if (feed == null || this.chatWith == null || this.sending || this.editing != null || feed.recordingVoice()) {
            return;
        }
        boolean started = feed.recordVoice(this.chatWith, this.chatRoom, this.replying == null ? null : this.replying.id, new FriendsFeed.Done(){

            @Override
            public void done(String error) {
                FriendsPage.this.sending = false;
                if (error != null) {
                    FriendsPage.this.say(error, System.currentTimeMillis());
                }
            }
        });
        if (started) {
            this.emojiOpen = false;
            this.menuFor = null;
        }
    }

    private void finishVoice(boolean send) {
        FriendsFeed feed = HudMenu.feed();
        if (feed == null || !feed.recordingVoice()) {
            return;
        }
        if (send) {
            this.sending = true;
            this.replying = null;
            this.scroll = this.scrollMax;
            this.lastScrollMax = this.scrollMax;
        }
        feed.finishVoice(send);
    }

    static String currentServer() {
        HudHooks.Sources sources = HudHooks.sources();
        String address = sources == null ? null : sources.serverAddress();
        String clean = address == null ? null : address.trim();
        return FriendsPage.serverAddress(clean) ? clean : null;
    }

    private static String gameVersion() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : ChatContent.version(sources.gameVersion());
    }

    static String joinLink(ChatContent.Invite invite) {
        if (invite == null || !FriendsPage.serverAddress(invite.address)) {
            return null;
        }
        return "millida://join/" + invite.address + (invite.version == null ? "" : "?version=" + invite.version);
    }

    private void inviteHere(String server) {
        FriendsFeed feed = HudMenu.feed();
        if (feed == null || this.chatWith == null || this.sending) {
            return;
        }
        this.sending = true;
        this.scroll = this.scrollMax;
        this.lastScrollMax = this.scrollMax;
        feed.invite(this.chatWith, this.chatRoom, server, server, FriendsPage.gameVersion(), this.report(Lang.tr("menu.friends.invite_sent")));
    }

    private void composeBar(HudCanvas canvas, MenuLook look, FriendsFeed.Conversation conversation, float x, float y, float width, float height, int mouseX, int mouseY, long now) {
        FriendsCodec.Message target = this.editing != null ? this.editing : this.replying;
        look.badge(canvas, x, y, width, height);
        float icon = look.u(16.0f);
        PxArt.icon(canvas, this.editing != null ? "edit" : "reply", x + look.u(12.0f), y + (height - icon) / 2.0f, icon, true, MenuLook.ACCENT);
        float size = look.u(12.0f);
        float ty = y + (height - size * 1.2f) / 2.0f - (look.modern ? 0.0f : look.u(1.0f));
        float tx = x + look.u(38.0f);
        String title = this.editing != null ? Lang.tr("menu.friends.editing") : Lang.tr("menu.friends.replying", this.authorOf(conversation, target.id, target.mine, target.fromNick));
        float close = height - look.u(8.0f);
        float closeX = x + width - close - look.u(4.0f);
        String shownTitle = HudMenu.fitBold(canvas, title, (closeX - tx) * 0.5f, size);
        float tw = Type.draw(canvas, shownTitle, tx, ty, Type.Face.BOLD, size, MenuLook.ACCENT);
        String quote = ChatText.fit(canvas, FriendsPage.quoteOf(target.deleted, target.text, target.attachment), Type.Face.REGULAR, size, closeX - tx - tw - look.u(20.0f));
        ChatText.draw(canvas, quote, tx + tw + look.u(10.0f), ty, Type.Face.REGULAR, size, -1460801554);
        this.iconButton(canvas, look, closeX, y + look.u(4.0f), close, close, "x", "fr:compose:x", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.cancelCompose();
            }
        });
    }

    private Unsent unsentHere() {
        for (int i = this.unsent.size() - 1; i >= 0; --i) {
            Unsent each = this.unsent.get(i);
            if (!each.chat.equals(this.chatWith) || each.room != this.chatRoom) continue;
            return each;
        }
        return null;
    }

    private void unsentBar(HudCanvas canvas, MenuLook look, final Unsent failed, float x, float y, float width, float height, int mouseX, int mouseY, long now) {
        look.badge(canvas, x, y, width, height);
        float icon = look.u(16.0f);
        PxArt.icon(canvas, "alert", x + look.u(12.0f), y + (height - icon) / 2.0f, icon, false, -1);
        float size = look.u(12.0f);
        float ty = y + (height - size * 1.2f) / 2.0f - (look.modern ? 0.0f : look.u(1.0f));
        float tx = x + look.u(38.0f);
        float close = height - look.u(8.0f);
        float closeX = x + width - close - look.u(4.0f);
        String retry = Lang.tr("hub.chat.retry");
        float retryW = Type.width(canvas, retry, Type.Face.BOLD, size) + look.u(24.0f);
        float retryX = closeX - look.u(6.0f) - retryW;
        boolean over = Hits.over(mouseX, mouseY, Math.round(retryX), Math.round(y + look.u(4.0f)), Math.round(retryW), Math.round(close));
        look.button(canvas, retryX, y + look.u(4.0f), retryW, close, retry, MenuLook.Kind.GREEN, this.menu.hover("fr:unsent:retry", over, now), false, size);
        this.hits.add(Math.round(retryX), Math.round(y + look.u(4.0f)), Math.round(retryW), Math.round(close), new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.retryUnsent(failed);
            }
        });
        String title = Lang.tr("hub.chat.unsent");
        float tw = Type.draw(canvas, HudMenu.fitBold(canvas, title, (retryX - tx) * 0.5f, size), tx, ty, Type.Face.BOLD, size, -1750963);
        String quote = ChatText.fit(canvas, ChatContent.withEmoji(failed.text), Type.Face.REGULAR, size, retryX - look.u(10.0f) - tx - tw - look.u(10.0f));
        ChatText.draw(canvas, quote, tx + tw + look.u(10.0f), ty, Type.Face.REGULAR, size, -1460801554);
        this.iconButton(canvas, look, closeX, y + look.u(4.0f), close, close, "x", "fr:unsent:x", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.unsent.remove(failed);
            }
        });
    }

    private void retryUnsent(Unsent failed) {
        FriendsFeed feed = HudMenu.feed();
        if (feed == null || this.sending) {
            return;
        }
        this.unsent.remove(failed);
        this.sending = true;
        this.scroll = this.scrollMax;
        this.lastScrollMax = this.scrollMax;
        feed.send(failed.chat, failed.room, failed.text, failed.replyTo, this.keepUnsent(failed));
    }

    private FriendsFeed.Done keepUnsent(final Unsent failed) {
        return new FriendsFeed.Done(){

            @Override
            public void done(String error) {
                FriendsPage.this.sending = false;
                if (error != null) {
                    FriendsPage.this.unsent.remove(failed);
                    FriendsPage.this.unsent.add(failed);
                    while (FriendsPage.this.unsent.size() > 20) {
                        FriendsPage.this.unsent.remove(0);
                    }
                    FriendsPage.this.say(error, System.currentTimeMillis());
                }
            }
        };
    }

    private void invitePick(int anchorX, int anchorY) {
        final FriendsFeed feed = HudMenu.feed();
        if (feed == null || this.chatWith == null) {
            return;
        }
        final List<String[]> servers = HubSocial.servers(feed);
        if (servers.isEmpty()) {
            this.say(Lang.tr("hub.chat.no_servers"), System.currentTimeMillis());
            return;
        }
        ArrayList<String> labels = new ArrayList<String>();
        for (String[] server : servers) {
            labels.add(server[1]);
        }
        final String target = this.chatWith;
        final boolean room = this.chatRoom;
        MenuLook look = this.menu.look();
        this.menu.menuList(anchorX, anchorY - look.ui(16.0f) - labels.size() * look.ui(36.0f), labels, new HudMenu.Pick(){

            @Override
            public void pick(int index) {
                String[] server = (String[])servers.get(index);
                if (FriendsPage.this.sending) {
                    return;
                }
                FriendsPage.this.sending = true;
                FriendsPage.this.scroll = FriendsPage.this.scrollMax;
                FriendsPage.this.lastScrollMax = FriendsPage.this.scrollMax;
                feed.invite(target, room, server[0], server[1], FriendsPage.gameVersion(), FriendsPage.this.report(Lang.tr("menu.friends.invite_sent")));
            }
        });
    }

    private void cancelCompose() {
        if (this.editing != null) {
            this.draft.clear();
            this.draftField.start = 0;
        }
        this.editing = null;
        this.replying = null;
    }

    private void resetCompose() {
        this.editing = null;
        this.replying = null;
        this.menuFor = null;
        this.deleteAsked = false;
        this.emojiOpen = false;
    }

    private void emojiPicker(HudCanvas canvas, MenuLook look, float left, float top, float right, float bottom, float anchorX, int mouseX, int mouseY, long now) {
        int columns = 11;
        int rows = (55 + columns - 1) / columns;
        float cell = look.u(36.0f);
        float pad = look.u(8.0f);
        float w = (float)columns * cell + pad * 2.0f;
        FriendsFeed feed = HudMenu.feed();
        List<FriendsCodec.Sticker> stickers = feed == null || this.editing != null ? Collections.emptyList() : feed.stickers();
        boolean tabs = !stickers.isEmpty();
        float tabsH = tabs ? cell + pad : 0.0f;
        float h = (float)rows * cell + pad * 2.0f + tabsH;
        float px = Math.max(left, Math.min(anchorX, right - w));
        float py = Math.max(top, bottom - h);
        this.hits.add(Math.round(left), Math.round(top), Math.round(right - left), Math.round(bottom - top), new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.emojiOpen = false;
            }
        });
        look.popup(canvas, px, py, w, h);
        if (tabs) {
            this.pickerTab(canvas, look, px + pad, py + pad, (w - pad * 3.0f) / 2.0f, cell, Lang.tr("menu.friends.emoji"), false, mouseX, mouseY, now);
            this.pickerTab(canvas, look, px + pad * 2.0f + (w - pad * 3.0f) / 2.0f, py + pad, (w - pad * 3.0f) / 2.0f, cell, Lang.tr("menu.friends.stickers"), true, mouseX, mouseY, now);
            py += tabsH;
            if (this.stickerTab) {
                this.stickerGrid(canvas, look, feed, stickers, px + pad, py + pad, w - pad * 2.0f, (float)rows * cell, mouseX, mouseY, now);
                return;
            }
        }
        float picture = look.u(26.0f);
        for (int i = 0; i < 55; ++i) {
            float ex = px + pad + (float)(i % columns) * cell;
            float ey = py + pad + (float)(i / columns) * cell;
            boolean over = Hits.over(mouseX, mouseY, Math.round(ex), Math.round(ey), Math.round(cell), Math.round(cell));
            look.popupRow(canvas, ex, ey, cell, cell, false, this.menu.hover("fr:emo:" + i, over, now));
            final char glyph = ChatContent.emojiChar(i + 1);
            ChatText.emoji(canvas, ChatContent.emojiId(glyph), ex + (cell - picture) / 2.0f, ey + (cell - picture) / 2.0f, picture);
            this.hits.add(Math.round(ex), Math.round(ey), Math.round(cell), Math.round(cell), new Runnable(){

                @Override
                public void run() {
                    if (FriendsPage.this.draft.type(glyph)) {
                        FriendsPage.this.typed();
                    }
                }
            });
        }
    }

    private void pickerTab(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, String label, final boolean stickers, int mouseX, int mouseY, long now) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        boolean selected = this.stickerTab == stickers;
        look.popupRow(canvas, x, y, w, h, selected, this.menu.hover("fr:picker:" + stickers, over, now));
        float size = look.u(13.0f);
        Type.draw(canvas, label, x + (w - Type.width(canvas, label, Type.Face.BOLD, size)) / 2.0f, y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, selected ? MenuLook.ON_ACCENT : -1183762);
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.stickerTab = stickers;
            }
        });
    }

    private void stickerGrid(HudCanvas canvas, MenuLook look, final FriendsFeed feed, List<FriendsCodec.Sticker> stickers, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        int size = 15;
        final int pages = (stickers.size() + size - 1) / size;
        this.stickerPage = Math.max(0, Math.min(this.stickerPage, pages - 1));
        float arrow = pages > 1 ? look.u(28.0f) : 0.0f;
        float cellW = (w - arrow * 2.0f) / 5.0f;
        float cellH = h / 3.0f;
        float side = Math.min(cellW, cellH) - look.u(6.0f);
        ChatPictures pictures = feed.stickerPictures();
        for (int i = 0; i < size && this.stickerPage * size + i < stickers.size(); ++i) {
            final FriendsCodec.Sticker sticker = stickers.get(this.stickerPage * size + i);
            float sx = x + arrow + (float)(i % 5) * cellW;
            float sy = y + (float)(i / 5) * cellH;
            boolean over = Hits.over(mouseX, mouseY, Math.round(sx), Math.round(sy), Math.round(cellW), Math.round(cellH));
            look.popupRow(canvas, sx, sy, cellW, cellH, false, this.menu.hover("fr:stk:" + i, over, now));
            ChatPictures.Picture picture = pictures.get(sticker.id);
            boolean drawn = false;
            if (picture != null) {
                float factor = Math.min(side / (float)picture.width, side / (float)picture.height);
                float pw = (float)picture.width * factor;
                float ph = (float)picture.height * factor;
                drawn = pictures.draw(canvas, sticker.id, picture, sx + (cellW - pw) / 2.0f, sy + (cellH - ph) / 2.0f, pw, ph);
            }
            if (!drawn) {
                float text = look.u(11.0f);
                String alt = Type.fit(canvas, sticker.alt.isEmpty() ? Lang.tr("menu.friends.sticker") : sticker.alt, Type.Face.REGULAR, text, cellW - look.u(6.0f));
                Type.draw(canvas, alt, sx + (cellW - Type.width(canvas, alt, Type.Face.REGULAR, text)) / 2.0f, sy + (cellH - text * 1.2f) / 2.0f, Type.Face.REGULAR, text, -1460801554);
            }
            this.hits.add(Math.round(sx), Math.round(sy), Math.round(cellW), Math.round(cellH), new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.sendSticker(feed, sticker);
                }
            });
        }
        if (pages > 1) {
            this.chatButton(canvas, look, x, y, arrow - look.u(4.0f), h, "arrow-l", false, "fr:stk:prev", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.stickerPage = (FriendsPage.this.stickerPage + pages - 1) % pages;
                }
            });
            this.chatButton(canvas, look, x + w - arrow + look.u(4.0f), y, arrow - look.u(4.0f), h, "arrow-r", false, "fr:stk:next", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.stickerPage = (FriendsPage.this.stickerPage + 1) % pages;
                }
            });
        }
    }

    private void sendSticker(FriendsFeed feed, FriendsCodec.Sticker sticker) {
        if (this.chatWith == null || this.sending || this.editing != null) {
            return;
        }
        String replyTo = this.replying == null ? null : this.replying.id;
        this.sending = true;
        this.emojiOpen = false;
        this.replying = null;
        this.scroll = this.scrollMax;
        this.lastScrollMax = this.scrollMax;
        feed.sendSticker(this.chatWith, this.chatRoom, sticker, replyTo, this.report(null));
    }

    private static FriendsCodec.Message find(FriendsFeed.Conversation conversation, String id) {
        for (FriendsCodec.Message message : conversation.messages) {
            if (!message.id.equals(id)) continue;
            return message;
        }
        return null;
    }

    private static boolean editable(FriendsCodec.Message message) {
        return message.mine && !message.deleted && message.attachment == null && message.invite == null && message.call == null && message.mark == null;
    }

    private void messageMenu(HudCanvas canvas, MenuLook look, final FriendsFeed feed, FriendsFeed.Conversation conversation, float left, float top, float right, float bottom, int mouseX, int mouseY, long now) {
        final FriendsCodec.Message message = FriendsPage.find(conversation, this.menuFor);
        if (message == null || message.deleted) {
            this.menuFor = null;
            return;
        }
        boolean edit = FriendsPage.editable(message);
        int rows = 1 + (edit ? 1 : 0) + (message.mine ? 1 : 0);
        float pad = look.u(6.0f);
        float row = look.u(34.0f);
        float react = look.u(40.0f);
        float w = look.u(264.0f);
        float h = pad * 2.0f + react + (float)rows * row;
        float mx = Math.max(left + look.u(4.0f), Math.min(message.mine ? (float)this.menuX - w : (float)this.menuX, right - w - look.u(4.0f)));
        float my = (float)this.menuY + look.u(4.0f);
        if (my + h > bottom) {
            my = (float)this.menuY - h - look.u(4.0f);
        }
        my = Math.max(top + look.u(4.0f), Math.min(my, bottom - h));
        this.hits.add(Math.round(left), Math.round(top), Math.round(right - left), Math.round(bottom - top), new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.menuFor = null;
            }
        });
        look.popup(canvas, mx, my, w, h);
        float cell = (w - pad * 2.0f) / (float)ChatContent.REACTIONS.length;
        float picture = look.u(22.0f);
        for (int i = 0; i < ChatContent.REACTIONS.length; ++i) {
            final String emoji = ChatContent.REACTIONS[i];
            float rx = mx + pad + (float)i * cell;
            float ry = my + pad;
            boolean over = Hits.over(mouseX, mouseY, Math.round(rx), Math.round(ry), Math.round(cell), Math.round(react));
            look.popupRow(canvas, rx + look.u(1.0f), ry, cell - look.u(2.0f), react, message.reacted(emoji), this.menu.hover("fr:react:" + i, over, now));
            ChatText.emoji(canvas, ChatContent.reactionArt(emoji), rx + (cell - picture) / 2.0f, ry + (react - picture) / 2.0f, picture);
            this.hits.add(Math.round(rx), Math.round(ry), Math.round(cell), Math.round(react), new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.menuFor = null;
                    feed.react(message.id, emoji, FriendsPage.this.report(null));
                }
            });
        }
        float ry = my + pad + react;
        float rw = w - pad * 2.0f;
        this.menuRow(canvas, look, mx + pad, ry, rw, row, "reply", Lang.tr("menu.friends.reply"), false, "fr:m:reply", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.menuFor = null;
                if (FriendsPage.this.editing != null) {
                    FriendsPage.this.draft.clear();
                    ((FriendsPage)FriendsPage.this).draftField.start = 0;
                }
                FriendsPage.this.editing = null;
                FriendsPage.this.replying = message;
            }
        });
        ry += row;
        if (edit) {
            this.menuRow(canvas, look, mx + pad, ry, rw, row, "edit", Lang.tr("menu.friends.edit"), false, "fr:m:edit", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.menuFor = null;
                    FriendsPage.this.replying = null;
                    FriendsPage.this.editing = message;
                    FriendsPage.this.draft.clear();
                    String text = message.shown();
                    for (int i = 0; i < text.length(); ++i) {
                        FriendsPage.this.draft.type(text.charAt(i));
                    }
                    ((FriendsPage)FriendsPage.this).draftField.start = 0;
                }
            });
            ry += row;
        }
        if (message.mine) {
            final boolean asked = this.deleteAsked;
            this.menuRow(canvas, look, mx + pad, ry, rw, row, "trash", asked ? Lang.tr("menu.friends.delete_confirm") : Lang.tr("menu.friends.delete"), asked, "fr:m:delete", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    if (!asked) {
                        FriendsPage.this.deleteAsked = true;
                        return;
                    }
                    FriendsPage.this.menuFor = null;
                    FriendsPage.this.deleteAsked = false;
                    if (FriendsPage.this.editing != null && ((FriendsPage)FriendsPage.this).editing.id.equals(message.id)) {
                        FriendsPage.this.cancelCompose();
                    }
                    if (FriendsPage.this.replying != null && ((FriendsPage)FriendsPage.this).replying.id.equals(message.id)) {
                        FriendsPage.this.replying = null;
                    }
                    feed.delete(message.id, FriendsPage.this.report(null));
                }
            });
        }
    }

    private void menuRow(HudCanvas canvas, MenuLook look, float x, float y, float width, float height, String icon, String label, boolean danger, String key, int mouseX, int mouseY, long now, Runnable action) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(width), Math.round(height));
        float lit = this.menu.hover(key, over, now);
        look.popupRow(canvas, x, y, width, height, false, lit);
        int ink = danger ? MenuLook.ink(MenuLook.Kind.DANGER) : MenuLook.mix(-1460801554, -1183762, lit);
        float size = look.u(13.0f);
        float iconSize = look.u(16.0f);
        PxArt.icon(canvas, icon, x + look.u(12.0f), y + (height - iconSize) / 2.0f, iconSize, true, ink);
        Type.draw(canvas, HudMenu.fitBold(canvas, label, width - look.u(52.0f), size), x + look.u(38.0f), y + (height - size * 1.2f) / 2.0f, Type.Face.BOLD, size, ink);
        this.hits.add(Math.round(x), Math.round(y), Math.round(width), Math.round(height), action);
    }

    private void openMenu(FriendsCodec.Message message) {
        if (message.deleted) {
            return;
        }
        this.menuFor = message.id;
        this.menuX = this.renderMouseX;
        this.menuY = this.renderMouseY;
        this.deleteAsked = false;
        this.emojiOpen = false;
    }

    private Hits.Action inner(final FriendsCodec.Message message, final Runnable left) {
        return new Hits.Action(){

            @Override
            public void run(int button) {
                if (button == 1) {
                    FriendsPage.this.openMenu(message);
                } else if (left != null) {
                    left.run();
                }
            }
        };
    }

    private String authorOf(FriendsFeed.Conversation conversation, String id, boolean mine, String fromNick) {
        if (mine) {
            return Lang.tr("menu.friends.you");
        }
        if (!this.chatRoom) {
            FriendsFeed feed = HudMenu.feed();
            FriendsCodec.Friend friend = feed == null ? null : feed.friend(this.chatWith);
            return friend != null ? FriendsPage.nameOf(friend) : Lang.tr("friends.default_member");
        }
        if (fromNick != null) {
            return fromNick;
        }
        FriendsCodec.Message quoted = conversation == null ? null : FriendsPage.find(conversation, id);
        return quoted != null && quoted.fromNick != null ? quoted.fromNick : Lang.tr("friends.default_member");
    }

    static String quoteOf(boolean deleted, String text, String kind) {
        if (deleted) {
            return Lang.tr("menu.friends.deleted");
        }
        if (ChatContent.invite(text) != null) {
            return Lang.tr("menu.friends.invite_title");
        }
        if (ChatContent.callLog(text) != null) {
            return Lang.tr("menu.friends.call");
        }
        WaypointShare.Shared mark = WaypointShare.parse(text);
        if (mark != null) {
            return Lang.tr("menu.friends.mark_title", mark.name);
        }
        if (text != null && !text.isEmpty()) {
            return ChatContent.withEmoji(text);
        }
        if ("voice".equals(kind)) {
            return Lang.tr("menu.friends.voice");
        }
        if ("image".equals(kind)) {
            return Lang.tr("menu.friends.picture");
        }
        if ("sticker".equals(kind)) {
            return Lang.tr("menu.friends.sticker");
        }
        return Lang.tr("menu.friends.attachment");
    }

    private void chatButton(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, String icon, boolean selected, String key, int mouseX, int mouseY, long now, Runnable action) {
        if (!selected) {
            this.iconButton(canvas, look, x, y, w, h, icon, key, mouseX, mouseY, now, action);
            return;
        }
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        look.plate(canvas, x, y, w, h, MenuLook.Kind.GREEN, this.menu.hover(key, over, now), false);
        float size = look.u(18.0f);
        PxArt.icon(canvas, icon, x + (w - size) / 2.0f, y + (h - size) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), size, true, MenuLook.ON_ACCENT);
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
    }

    private int actions(HudCanvas canvas, MenuLook look, final FriendsFeed feed, final FriendsCodec.Friend friend, float x, float top, int mouseX, int mouseY, long now) {
        boolean removeAsked;
        String profile;
        if (this.confirming != null && now > this.confirmUntil) {
            this.confirming = null;
        }
        float height = look.u(34.0f);
        float cx = x;
        String string = profile = this.host.canOpenLinks() ? FriendsFeed.profileLink(friend) : null;
        if (profile != null) {
            cx = this.actionButton(canvas, look, cx, top, height, Lang.tr("menu.friends.profile"), MenuLook.Kind.DARK, "fr:a:profile", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.host.open(profile);
                }
            });
        }
        if (this.host.canOpenLinks()) {
            cx = this.actionButton(canvas, look, cx, top, height, Lang.tr("menu.friends.open_launcher"), MenuLook.Kind.DARK, "fr:a:launcher", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.host.open(FriendsFeed.chatLink(friend.userId));
                }
            });
        }
        cx = this.actionButton(canvas, look, cx, top, height, (removeAsked = "remove".equals(this.confirming)) ? Lang.tr("menu.friends.remove_confirm") : Lang.tr("menu.friends.remove"), removeAsked ? MenuLook.Kind.DANGER : MenuLook.Kind.DARK, "fr:a:remove", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                if (!"remove".equals(FriendsPage.this.confirming)) {
                    FriendsPage.this.confirming = "remove";
                    FriendsPage.this.confirmUntil = FriendsPage.this.renderNow + 4000L;
                    return;
                }
                FriendsPage.this.confirming = null;
                feed.remove(friend.userId, FriendsPage.this.leaving(Lang.tr("menu.friends.removed", FriendsPage.nameOf(friend))));
            }
        });
        boolean blockAsked = "block".equals(this.confirming);
        this.actionButton(canvas, look, cx, top, height, blockAsked ? Lang.tr("menu.friends.block_confirm") : Lang.tr("menu.friends.block"), blockAsked ? MenuLook.Kind.DANGER : MenuLook.Kind.DARK, "fr:a:block", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                if (!"block".equals(FriendsPage.this.confirming)) {
                    FriendsPage.this.confirming = "block";
                    FriendsPage.this.confirmUntil = FriendsPage.this.renderNow + 4000L;
                    return;
                }
                FriendsPage.this.confirming = null;
                feed.block(friend.userId, FriendsPage.this.leaving(Lang.tr("menu.friends.blocked", FriendsPage.nameOf(friend))));
            }
        });
        return Math.round(top + height);
    }

    private float actionButton(HudCanvas canvas, MenuLook look, float x, float y, float height, String label, MenuLook.Kind kind, String key, int mouseX, int mouseY, long now, Runnable action) {
        float size = look.u(13.0f);
        float w = Type.width(canvas, label, Type.Face.BOLD, size) + look.u(32.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(height));
        look.button(canvas, x, y, w, height, label, kind, this.menu.hover(key, over, now), false, size);
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(height), action);
        return x + w + look.u(8.0f);
    }

    private FriendsFeed.Done leaving(final String success) {
        return new FriendsFeed.Done(){

            @Override
            public void done(String error) {
                if (error == null) {
                    FriendsPage.this.chatWith = null;
                    FriendsPage.this.actionsOpen = false;
                    FriendsPage.this.viewing = null;
                    FriendsPage.this.scroll = 0;
                    FriendsPage.this.resetCompose();
                }
                FriendsPage.this.say(error != null ? error : success, System.currentTimeMillis());
            }
        };
    }

    private void messages(HudCanvas canvas, Theme theme, MenuLook look, FriendsFeed feed, FriendsFeed.Conversation conversation, int x, int top, int width, int bottom, int mouseX, int mouseY, int barX) {
        int maxBubble = Math.round(Math.min((float)width * 0.62f, look.u(520.0f)));
        if (this.wrappedWidth != maxBubble || this.wrappedFamily != Type.family()) {
            this.wrapped.clear();
            this.wrappedWidth = maxBubble;
            this.wrappedFamily = Type.family();
        }
        List<Item> items = this.layout(canvas, look, feed, conversation, maxBubble);
        int content = 0;
        for (Item item : items) {
            content += item.height;
        }
        int viewport = bottom - top;
        int fromBottom = Math.max(0, this.lastScrollMax - this.scroll);
        this.scrollMax = Math.max(0, content - viewport);
        this.scroll = Math.max(0, Math.min(this.scrollMax, this.scrollMax - fromBottom));
        this.lastScrollMax = this.scrollMax;
        if (this.scroll <= 24 && conversation.hasMore && !conversation.loadingOlder) {
            feed.older();
        }
        int y = top + Math.max(0, viewport - content) - this.scroll;
        boolean live = mouseY >= top && mouseY < bottom && this.viewing == null;
        canvas.clip(x - look.ui(14.0f), top, x + width + look.ui(14.0f), bottom);
        for (Item item : items) {
            if (y + item.height >= top && y <= bottom) {
                this.drawItem(canvas, look, feed, conversation, item, x, y, width, mouseX, mouseY, live);
            }
            y += item.height;
        }
        canvas.unclip();
        this.scrollbar(canvas, theme, barX, top, viewport, content);
    }

    private List<Item> layout(HudCanvas canvas, MenuLook look, FriendsFeed feed, FriendsFeed.Conversation conversation, int maxBubble) {
        ArrayList<Item> items = new ArrayList<Item>();
        long wallNow = System.currentTimeMillis();
        Item head = new Item(2, null, conversation.loadingOlder ? Lang.tr("menu.friends.loading_older") : (conversation.hasMore ? Lang.tr("menu.friends.scroll_more") : Lang.tr("menu.friends.chat_start")));
        head.height = look.ui(28.0f);
        items.add(head);
        String lastDay = null;
        FriendsCodec.Message previous = null;
        for (FriendsCodec.Message message : conversation.messages) {
            String day = FriendsPage.dayOf(message.ts, wallNow);
            if (!day.equals(lastDay)) {
                Item separator = new Item(0, null, day);
                separator.height = look.ui(36.0f);
                items.add(separator);
                lastDay = day;
                previous = null;
            }
            Item item = new Item(1, message, null);
            item.author = conversation.room && !message.mine && message.fromNick != null && (previous == null || previous.mine || !message.fromNick.equals(previous.fromNick));
            this.measure(canvas, look, feed, conversation, item, maxBubble);
            boolean sameSide = previous != null && previous.mine == message.mine && !item.author;
            item.gap = sameSide ? look.ui(4.0f) : look.ui(10.0f);
            item.height += item.gap;
            items.add(item);
            previous = message;
        }
        return items;
    }

    private void measure(HudCanvas canvas, MenuLook look, FriendsFeed feed, FriendsFeed.Conversation conversation, Item item, int maxBubble) {
        int spacer;
        FriendsCodec.Message message = item.message;
        int pad = look.ui(12.0f);
        int inner = maxBubble - pad * 2;
        String text = message.deleted ? Lang.tr("menu.friends.deleted") : (message.invite != null || message.call != null || message.mark != null || message.text == null ? "" : message.shown());
        boolean big = !message.deleted && message.attachment == null && message.replyTo == null && ChatContent.emojiOnly(text);
        item.textSize = big ? look.u(30.0f) : look.u(14.0f);
        item.lineHeight = big ? look.ui(44.0f) : look.ui(19.0f);
        item.lines = text.isEmpty() ? new ArrayList<String>() : this.lines(canvas, message.id + "|" + big + "|" + text, text, inner, item.textSize);
        float widest = 0.0f;
        for (String each : item.lines) {
            widest = Math.max(widest, ChatText.width(canvas, each, Type.Face.REGULAR, item.textSize));
        }
        int contentWidth = Math.round(widest);
        int contentHeight = item.lines.size() * item.lineHeight;
        int n = spacer = item.lines.isEmpty() ? 0 : look.ui(6.0f);
        if (message.replyTo != null) {
            float quoteSize = look.u(12.0f);
            item.quoteAuthor = this.authorOf(conversation, message.replyTo.id, message.replyTo.mine, null);
            item.quoteText = FriendsPage.quoteOf(message.replyTo.deleted, message.replyTo.text, message.replyTo.kind);
            item.quoteWidth = Math.min(inner, Math.round(Math.max(Type.width(canvas, item.quoteAuthor, Type.Face.BOLD, quoteSize), ChatText.width(canvas, item.quoteText, Type.Face.REGULAR, quoteSize))) + look.ui(12.0f));
            contentWidth = Math.max(contentWidth, item.quoteWidth);
            contentHeight += look.ui(40.0f) + look.ui(6.0f);
        }
        if (message.invite != null) {
            item.cardWidth = Math.min(inner, look.ui(340.0f));
            item.cardHeight = look.ui(56.0f);
        } else if (message.call != null) {
            float size = look.u(13.0f);
            float widestLine = Math.max(Type.width(canvas, FriendsPage.callTitle(message), Type.Face.BOLD, size), Type.width(canvas, FriendsPage.callSub(message), Type.Face.REGULAR, look.u(12.0f)));
            item.cardWidth = Math.min(inner, Math.round(widestLine) + look.ui(52.0f));
            item.cardHeight = look.ui(38.0f);
        } else if (message.mark != null) {
            item.cardWidth = Math.min(inner, look.ui(340.0f));
            item.cardHeight = look.ui(message.mine ? 56.0f : 92.0f);
        }
        if (item.cardHeight > 0) {
            contentWidth = Math.max(contentWidth, item.cardWidth);
            contentHeight += item.cardHeight + spacer;
        }
        if (message.picture()) {
            boolean sticker = "sticker".equals(message.attachment);
            item.picture = feed.pictures().get(message.id);
            int boxWidth = look.ui(sticker ? 110.0f : 260.0f);
            int boxHeight = look.ui(sticker ? 110.0f : 200.0f);
            if (item.picture != null) {
                float factor = Math.min((float)boxWidth / (float)item.picture.width, (float)boxHeight / (float)item.picture.height);
                factor = sticker ? factor : Math.min(factor, 1.0f);
                item.pictureWidth = Math.max(look.ui(36.0f), Math.round((float)item.picture.width * factor));
                item.pictureHeight = Math.max(look.ui(36.0f), Math.round((float)item.picture.height * factor));
            } else {
                item.pictureWidth = sticker ? boxWidth : look.ui(180.0f);
                item.pictureHeight = sticker ? boxHeight : look.ui(120.0f);
            }
            contentWidth = Math.max(contentWidth, item.pictureWidth);
            contentHeight += item.pictureHeight + spacer;
        } else if (!message.deleted && "voice".equals(message.attachment)) {
            contentWidth = Math.max(contentWidth, Math.min(look.ui(240.0f), inner));
            contentHeight += look.ui(32.0f) + spacer;
        } else if (!message.deleted && message.attachment != null) {
            String name = message.attachmentName == null ? Lang.tr("menu.friends.file") : message.attachmentName;
            contentWidth = Math.max(contentWidth, Math.min(inner, Math.round(Type.width(canvas, name, Type.Face.BOLD, look.u(14.0f))) + look.ui(24.0f)));
            contentHeight += look.ui(19.0f) + look.ui(2.0f) + spacer;
        }
        String meta = FriendsPage.meta(message);
        int metaWidth = Math.round(Type.width(canvas, meta, Type.Face.REGULAR, look.u(11.0f))) + (this.readable(message) ? look.ui(20.0f) : 0);
        contentWidth = Math.max(contentWidth, metaWidth);
        boolean bare = FriendsPage.bare(message, item);
        item.width = bare ? contentWidth : contentWidth + pad * 2;
        item.bubbleHeight = bare ? contentHeight + look.ui(18.0f) : contentHeight + look.ui(8.0f) + look.ui(24.0f);
        item.reactionsHeight = message.reactions.isEmpty() ? 0 : look.ui(32.0f);
        item.height = item.bubbleHeight + item.reactionsHeight + (item.author ? look.ui(18.0f) : 0);
    }

    private static boolean bare(FriendsCodec.Message message, Item item) {
        return "sticker".equals(message.attachment) && message.picture() && item.lines.isEmpty() && message.replyTo == null;
    }

    private boolean readable(FriendsCodec.Message message) {
        return message.mine && !this.chatRoom && !message.deleted;
    }

    static String meta(FriendsCodec.Message message) {
        String time = FriendsPage.timeOf(message.ts);
        return message.edited && !message.deleted ? Lang.tr("menu.friends.edited", time) : time;
    }

    static String callTitle(FriendsCodec.Message message) {
        ChatContent.CallLog call = message.call;
        if ("done".equals(call.outcome)) {
            return message.mine ? Lang.tr("menu.friends.call_out") : Lang.tr("menu.friends.call_in");
        }
        if ("declined".equals(call.outcome)) {
            return message.mine ? Lang.tr("menu.friends.call_declined_out") : Lang.tr("menu.friends.call_declined_in");
        }
        if ("failed".equals(call.outcome)) {
            return Lang.tr("menu.friends.call_failed");
        }
        return message.mine ? Lang.tr("menu.friends.call_missed_out") : Lang.tr("menu.friends.call_missed_in");
    }

    static String callSub(FriendsCodec.Message message) {
        return message.call.missed() ? Lang.tr("menu.friends.call_back") : FriendsPage.duration(message.call.seconds * 1000L);
    }

    private void drawItem(HudCanvas canvas, MenuLook look, FriendsFeed feed, FriendsFeed.Conversation conversation, Item item, int x, int y, int width, int mouseX, int mouseY, boolean live) {
        if (item.kind == 2) {
            float size = look.u(12.0f);
            float w = Type.width(canvas, item.label, Type.Face.REGULAR, size);
            Type.draw(canvas, item.label, (float)x + ((float)width - w) / 2.0f, (float)y + look.u(6.0f), Type.Face.REGULAR, size, -2131890194);
            return;
        }
        if (item.kind == 0) {
            float size = look.u(11.0f);
            float w = Type.width(canvas, item.label, Type.Face.BOLD, size) + look.u(20.0f);
            float h = look.u(22.0f);
            float dx = (float)x + ((float)width - w) / 2.0f;
            float dy = (float)y + look.u(7.0f);
            look.badge(canvas, dx, dy, w, h);
            Type.draw(canvas, item.label, dx + look.u(10.0f), dy + (h - size * 1.2f) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), Type.Face.BOLD, size, -1460801554);
            return;
        }
        final FriendsCodec.Message message = item.message;
        float size = item.textSize;
        int pad = look.ui(12.0f);
        int line = item.lineHeight;
        int spacer = item.lines.isEmpty() ? 0 : look.ui(6.0f);
        int by = y + item.gap;
        if (item.author) {
            Type.draw(canvas, HudMenu.fitBold(canvas, message.fromNick, (float)width * 0.6f, look.u(12.0f)), (float)x + look.u(2.0f), by, Type.Face.BOLD, look.u(12.0f), MenuLook.ACCENT);
            by += look.ui(18.0f);
        }
        int bubbleHeight = item.bubbleHeight;
        int bx = message.mine ? x + width - item.width : x;
        boolean bare = FriendsPage.bare(message, item);
        if (!bare) {
            look.bubble(canvas, bx, by, item.width, bubbleHeight, message.mine);
        }
        if (live && !message.deleted) {
            this.hits.add(bx, by, item.width, bubbleHeight, this.inner(message, null));
            if (Hits.over(mouseX, mouseY, x, by, width, bubbleHeight) && this.menuFor == null) {
                int dots = look.ui(30.0f);
                int dx = message.mine ? bx - dots - look.ui(8.0f) : bx + item.width + look.ui(8.0f);
                this.iconButton(canvas, look, dx, by, dots, dots, "dots", "fr:msg:" + message.id, mouseX, mouseY, this.renderNow, new Runnable(){

                    @Override
                    public void run() {
                        FriendsPage.this.openMenu(message);
                    }
                });
            }
        }
        int cx = bare ? bx : bx + pad;
        int cy = bare ? by : by + look.ui(8.0f);
        int contentWidth = item.width - (bare ? 0 : pad * 2);
        if (message.replyTo != null) {
            this.quote(canvas, look, item, cx, cy, contentWidth);
            cy += look.ui(40.0f) + look.ui(6.0f);
        }
        if (message.invite != null) {
            this.inviteCard(canvas, look, message, cx, cy, contentWidth, mouseX, mouseY, live);
            cy += item.cardHeight + spacer;
        } else if (message.call != null) {
            this.callCard(canvas, look, message, cx, cy, contentWidth, mouseX, mouseY, live);
            cy += item.cardHeight + spacer;
        } else if (message.mark != null) {
            this.markCard(canvas, look, message, cx, cy, contentWidth, mouseX, mouseY, live);
            cy += item.cardHeight + spacer;
        }
        if (message.picture()) {
            int px = message.mine && bare ? bx + item.width - item.pictureWidth : cx;
            this.picture(canvas, look, feed, item, px, cy, live);
            cy += item.pictureHeight + spacer;
        } else if (!message.deleted && "voice".equals(message.attachment)) {
            this.voice(canvas, look, feed, message, cx, cy, contentWidth, mouseX, mouseY, live);
            cy += look.ui(32.0f) + spacer;
        } else if (!message.deleted && message.attachment != null) {
            String name = message.attachmentName == null ? Lang.tr("menu.friends.file") : message.attachmentName;
            float fileSize = look.u(14.0f);
            int fileLine = look.ui(19.0f);
            float icon = look.u(16.0f);
            PxArt.icon(canvas, "download", cx, (float)cy + ((float)fileLine - icon) / 2.0f, icon, true, MenuLook.ACCENT);
            Type.draw(canvas, HudMenu.fitBold(canvas, name, (float)contentWidth - look.u(24.0f), fileSize), (float)cx + look.u(24.0f), (float)cy + ((float)fileLine - fileSize * 1.2f) / 2.0f, Type.Face.BOLD, fileSize, -1183762);
            this.launcherHit(message, bx, by, item.width, bubbleHeight, live, Lang.tr("menu.friends.file_in_launcher"));
            cy += fileLine + look.ui(2.0f) + spacer;
        }
        int textColor = message.deleted ? -2131890194 : -1183762;
        for (String each : item.lines) {
            ChatText.draw(canvas, each, cx, (float)cy + ((float)line - size * 1.2f) / 2.0f, Type.Face.REGULAR, size, textColor);
            cy += line;
        }
        String meta = FriendsPage.meta(message);
        boolean marks = this.readable(message);
        float metaSize = look.u(11.0f);
        float metaWidth = Type.width(canvas, meta, Type.Face.REGULAR, metaSize) + (marks ? look.u(20.0f) : 0.0f);
        float mx = bare ? (message.mine ? (float)(bx + item.width) - metaWidth : (float)bx) : (float)(bx + item.width - pad) - metaWidth;
        float my = bare ? (float)(by + item.pictureHeight) + look.u(4.0f) : (float)(by + bubbleHeight) - look.u(21.0f);
        int metaColor = -1930563602;
        Type.draw(canvas, meta, mx, my, Type.Face.REGULAR, metaSize, metaColor);
        if (marks) {
            boolean read = conversation.peerReadAt > 0L && conversation.peerReadAt >= message.ts;
            float mark = look.u(12.0f);
            float ix = mx + metaWidth - mark;
            int markColor = read ? MenuLook.ACCENT : metaColor;
            PxArt.icon(canvas, "check", ix, my + look.u(1.0f), mark, true, markColor);
            if (read) {
                PxArt.icon(canvas, "check", ix - look.u(5.0f), my + look.u(1.0f), mark, true, markColor);
            }
        }
        if (item.reactionsHeight > 0) {
            this.reactions(canvas, look, feed, message, bx, by + bubbleHeight + look.ui(6.0f), item.width, mouseX, mouseY, live);
        }
    }

    private void quote(HudCanvas canvas, MenuLook look, Item item, int x, int y, int width) {
        float size = look.u(12.0f);
        int height = look.ui(40.0f);
        Gfx.rect(canvas, x, (float)y + look.u(2.0f), look.u(3.0f), (float)height - look.u(4.0f), MenuLook.ACCENT);
        float tx = (float)x + look.u(10.0f);
        float room = (float)width - look.u(10.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, item.quoteAuthor, room, size), tx, (float)y + look.u(2.0f), Type.Face.BOLD, size, MenuLook.ACCENT);
        ChatText.draw(canvas, ChatText.fit(canvas, item.quoteText, Type.Face.REGULAR, size, room), tx, (float)y + look.u(20.0f), Type.Face.REGULAR, size, -1460801554);
    }

    private void inviteCard(HudCanvas canvas, MenuLook look, FriendsCodec.Message message, int x, int y, int width, int mouseX, int mouseY, boolean live) {
        ChatContent.Invite invite = message.invite;
        int height = look.ui(56.0f);
        float plate = look.u(44.0f);
        float plateY = (float)y + ((float)height - plate) / 2.0f;
        look.iconPlate(canvas, x, plateY, plate, plate, 0.0f, false);
        float icon = look.u(22.0f);
        PxArt.icon(canvas, "server", (float)x + (plate - icon) / 2.0f, plateY + (plate - icon) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), icon, true, MenuLook.ACCENT);
        final String link = this.host.canOpenLinks() ? FriendsPage.joinLink(invite) : null;
        float right = x + width;
        if (link != null) {
            String join = Lang.tr("menu.friends.invite_join");
            float size = look.u(13.0f);
            float bw = Type.width(canvas, join, Type.Face.BOLD, size) + look.u(28.0f);
            float bh = look.u(32.0f);
            float bxx = right - bw;
            float byy = (float)y + ((float)height - bh) / 2.0f;
            boolean over = live && Hits.over(mouseX, mouseY, Math.round(bxx), Math.round(byy), Math.round(bw), Math.round(bh));
            look.button(canvas, bxx, byy, bw, bh, join, MenuLook.Kind.GREEN, this.menu.hover("fr:join-invite:" + message.id, over, this.renderNow), false, size);
            if (live) {
                this.hits.add(Math.round(bxx), Math.round(byy), Math.round(bw), Math.round(bh), this.inner(message, new Runnable(){

                    @Override
                    public void run() {
                        FriendsPage.this.host.open(link);
                    }
                }));
            }
            right = bxx - look.u(10.0f);
        }
        float tx = (float)x + plate + look.u(12.0f);
        float room = right - tx;
        Type.draw(canvas, HudMenu.fitBold(canvas, Lang.tr("menu.friends.invite_title"), room, look.u(13.0f)), tx, (float)y + look.u(2.0f), Type.Face.BOLD, look.u(13.0f), -1183762);
        boolean named = !invite.name.equals(invite.address);
        Type.draw(canvas, HudMenu.fitBold(canvas, named ? invite.name : invite.address, room, look.u(12.0f)), tx, (float)y + look.u(20.0f), Type.Face.REGULAR, look.u(12.0f), named ? -1183762 : -1460801554);
        if (named) {
            Type.draw(canvas, HudMenu.fitBold(canvas, invite.address, room, look.u(11.0f)), tx, (float)y + look.u(37.0f), Type.Face.REGULAR, look.u(11.0f), -2131890194);
        }
    }

    private void markCard(HudCanvas canvas, MenuLook look, FriendsCodec.Message message, int x, int y, int width, int mouseX, int mouseY, boolean live) {
        final WaypointShare.Shared mark = message.mark;
        float plate = look.u(44.0f);
        look.iconPlate(canvas, x, y, plate, plate, 0.0f, false);
        float icon = look.u(22.0f);
        PxArt.icon(canvas, "flag", (float)x + (plate - icon) / 2.0f, (float)y + (plate - icon) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), icon, true, MenuLook.ACCENT);
        final WaypointService service = WaypointHooks.service();
        String here = service == null ? null : service.scope();
        final String scope = mark.scope();
        boolean sameServer = here != null && WaypointService.place(here).equals(WaypointService.place(scope));
        float tx = (float)x + plate + look.u(12.0f);
        float room = (float)(x + width) - tx;
        Type.draw(canvas, HudMenu.fitBold(canvas, Lang.tr("menu.friends.mark_title", mark.name), room, look.u(13.0f)), tx, (float)y + look.u(2.0f), Type.Face.BOLD, look.u(13.0f), -1183762);
        String coords = String.format(Locale.ROOT, "X %d \u00b7 Y %d \u00b7 Z %d", mark.x, mark.y, mark.z);
        Type.draw(canvas, HudMenu.fitBold(canvas, coords, room, look.u(12.0f)), tx, (float)y + look.u(20.0f), Type.Face.REGULAR, look.u(12.0f), -1183762);
        String where = WaypointsPage.dimName(mark.dimension) + " \u00b7 " + mark.address();
        Type.draw(canvas, HudMenu.fitBold(canvas, sameServer ? where : Lang.tr("menu.friends.mark_other_server", where), room, look.u(11.0f)), tx, (float)y + look.u(37.0f), Type.Face.REGULAR, look.u(11.0f), -2131890194);
        if (message.mine || service == null) {
            return;
        }
        float size = look.u(13.0f);
        float bh = look.u(30.0f);
        float by = (float)y + look.u(58.0f);
        float bx = x;
        boolean saved = mark.savedIn(service.list(scope));
        String save = saved ? Lang.tr("menu.friends.mark_saved") : Lang.tr("menu.friends.mark_save");
        float sw = Type.width(canvas, save, Type.Face.BOLD, size) + look.u(28.0f);
        boolean overSave = live && !saved && Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(sw), Math.round(bh));
        look.button(canvas, bx, by, sw, bh, save, saved ? MenuLook.Kind.DARK : MenuLook.Kind.GREEN, this.menu.hover("fr:mark-save:" + message.id, overSave, this.renderNow), false, size);
        if (live && !saved) {
            this.hits.add(Math.round(bx), Math.round(by), Math.round(sw), Math.round(bh), this.inner(message, new Runnable(){

                @Override
                public void run() {
                    Waypoint made = service.addTo(scope, mark.name, mark.x, mark.y, mark.z, 6211149);
                    FriendsPage.this.say(made != null ? Lang.tr("menu.friends.mark_saved_note") : Lang.tr("menu.friends.mark_cant_save"), System.currentTimeMillis());
                }
            }));
        }
        if (!scope.equals(here)) {
            return;
        }
        final Waypoint shown = mark.preview(6210815);
        final boolean showing = WaypointHooks.previewing(scope, shown);
        String show = showing ? Lang.tr("menu.friends.mark_hide") : Lang.tr("menu.friends.mark_show");
        float vx = bx + sw + look.u(8.0f);
        float vw = Type.width(canvas, show, Type.Face.BOLD, size) + look.u(28.0f);
        boolean overShow = live && Hits.over(mouseX, mouseY, Math.round(vx), Math.round(by), Math.round(vw), Math.round(bh));
        look.button(canvas, vx, by, vw, bh, show, MenuLook.Kind.DARK, this.menu.hover("fr:mark-show:" + message.id, overShow, this.renderNow), false, size);
        if (live) {
            this.hits.add(Math.round(vx), Math.round(by), Math.round(vw), Math.round(bh), this.inner(message, new Runnable(){

                @Override
                public void run() {
                    WaypointHooks.preview(scope, showing ? null : shown);
                }
            }));
        }
    }

    private void callCard(HudCanvas canvas, MenuLook look, FriendsCodec.Message message, int x, int y, int width, int mouseX, int mouseY, boolean live) {
        int height = look.ui(38.0f);
        float plate = look.u(36.0f);
        float plateY = (float)y + ((float)height - plate) / 2.0f;
        final String link = !this.chatRoom && this.host.canOpenLinks() ? FriendsFeed.callLink(this.chatWith) : null;
        boolean over = live && link != null && Hits.over(mouseX, mouseY, x, y, width, height);
        look.iconPlate(canvas, x, plateY, plate, plate, this.menu.hover("fr:call-log:" + message.id, over, this.renderNow), false);
        float icon = look.u(18.0f);
        boolean missed = message.call.missed();
        PxArt.icon(canvas, missed ? "phone-off" : "phone", (float)x + (plate - icon) / 2.0f, plateY + (plate - icon) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), icon, true, missed ? MenuLook.ink(MenuLook.Kind.DANGER) : MenuLook.ACCENT);
        float tx = (float)x + plate + look.u(12.0f);
        float room = (float)(x + width) - tx;
        Type.draw(canvas, HudMenu.fitBold(canvas, FriendsPage.callTitle(message), room, look.u(13.0f)), tx, (float)y + look.u(1.0f), Type.Face.BOLD, look.u(13.0f), -1183762);
        Type.draw(canvas, HudMenu.fitBold(canvas, FriendsPage.callSub(message), room, look.u(12.0f)), tx, (float)y + look.u(20.0f), Type.Face.REGULAR, look.u(12.0f), -1460801554);
        if (live && link != null) {
            this.hits.add(x, y, width, height, this.inner(message, new Runnable(){

                @Override
                public void run() {
                    FriendsPage.this.host.open(link);
                }
            }));
        }
    }

    private void reactions(HudCanvas canvas, MenuLook look, final FriendsFeed feed, final FriendsCodec.Message message, int bx, int y, int bubbleWidth, int mouseX, int mouseY, boolean live) {
        float size = look.u(12.0f);
        float picture = look.u(16.0f);
        float h = look.u(26.0f);
        float total = 0.0f;
        float[] widths = new float[message.reactions.size()];
        for (int i = 0; i < widths.length; ++i) {
            widths[i] = look.u(20.0f) + picture + look.u(6.0f) + Type.width(canvas, String.valueOf(message.reactions.get((int)i).count), Type.Face.BOLD, size);
            total += widths[i] + (i == 0 ? 0.0f : look.u(6.0f));
        }
        float cx = message.mine ? (float)(bx + bubbleWidth) - total : (float)bx;
        for (int i = 0; i < widths.length; ++i) {
            final FriendsCodec.Reaction reaction = message.reactions.get(i);
            MenuLook.Kind kind = reaction.mine ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK;
            boolean over = live && Hits.over(mouseX, mouseY, Math.round(cx), y, Math.round(widths[i]), Math.round(h));
            look.plate(canvas, cx, y, widths[i], h, kind, this.menu.hover("fr:r:" + message.id + i, over, this.renderNow), false);
            ChatText.emoji(canvas, ChatContent.reactionArt(reaction.emoji), cx + look.u(10.0f), (float)y + (h - picture) / 2.0f, picture);
            Type.draw(canvas, String.valueOf(reaction.count), cx + look.u(10.0f) + picture + look.u(6.0f), (float)y + (h - size * 1.2f) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), Type.Face.BOLD, size, MenuLook.ink(kind));
            if (live) {
                this.hits.add(Math.round(cx), y, Math.round(widths[i]), Math.round(h), new Runnable(){

                    @Override
                    public void run() {
                        feed.react(message.id, reaction.emoji, FriendsPage.this.report(null));
                    }
                });
            }
            cx += widths[i] + look.u(6.0f);
        }
    }

    private void picture(HudCanvas canvas, MenuLook look, FriendsFeed feed, Item item, int x, int y, boolean live) {
        boolean drawn;
        final FriendsCodec.Message message = item.message;
        boolean bl = drawn = item.picture != null && feed.pictures().draw(canvas, message.id, item.picture, x, y, item.pictureWidth, item.pictureHeight);
        if (!drawn) {
            boolean failed;
            look.fieldBox(canvas, x, y, item.pictureWidth, item.pictureHeight, false);
            boolean bl2 = failed = feed.pictures().failed(message.id) || item.picture != null;
            String label = "sticker".equals(message.attachment) ? Lang.tr("menu.friends.sticker") : (failed ? Lang.tr("menu.friends.photo_failed") : Lang.tr("menu.friends.photo_loading"));
            float size = look.u(11.0f);
            String shown = Type.fit(canvas, label, Type.Face.REGULAR, size, (float)item.pictureWidth - look.u(12.0f));
            float w = Type.width(canvas, shown, Type.Face.REGULAR, size);
            float icon = look.u(20.0f);
            PxArt.icon(canvas, failed ? "eye" : "image", (float)x + ((float)item.pictureWidth - icon) / 2.0f, (float)y + (float)item.pictureHeight / 2.0f - look.u(22.0f), icon, true, -2131890194);
            Type.draw(canvas, shown, (float)x + ((float)item.pictureWidth - w) / 2.0f, (float)y + (float)item.pictureHeight / 2.0f + look.u(4.0f), Type.Face.REGULAR, size, -2131890194);
        }
        if (!live) {
            return;
        }
        final boolean ready = drawn;
        this.hits.add(x, y, item.pictureWidth, item.pictureHeight, this.inner(message, new Runnable(){

            @Override
            public void run() {
                if (ready && "image".equals(message.attachment)) {
                    FriendsPage.this.viewing = message.id;
                } else if (!ready) {
                    FriendsPage.this.openInLauncher(Lang.tr("menu.friends.picture_in_launcher"));
                }
            }
        }));
    }

    private void voice(HudCanvas canvas, MenuLook look, final FriendsFeed feed, final FriendsCodec.Message message, int x, int y, int width, int mouseX, int mouseY, boolean live) {
        ChatVoice.Status status = feed.voice().status(message.id, message.durationMillis);
        float size = look.u(32.0f);
        boolean over = live && Hits.over(mouseX, mouseY, x, y, Math.round(size), Math.round(size));
        MenuLook.Kind kind = message.mine ? MenuLook.Kind.DARK : MenuLook.Kind.GREEN;
        look.plate(canvas, x, y, size, size, kind, this.menu.hover("fr:voice:" + message.id, over, this.renderNow), false);
        float icon = look.u(16.0f);
        String glyph = status == null ? "play" : (status.loading ? "clock" : (status.playing ? "pause" : "play"));
        PxArt.icon(canvas, glyph, (float)x + (size - icon) / 2.0f, (float)y + (size - icon) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), icon, true, MenuLook.ink(kind));
        long total = status == null ? message.durationMillis : status.totalMillis;
        String length = FriendsPage.duration(total);
        String duration = status == null || status.loading ? length : FriendsPage.duration(Math.max(0L, total - status.positionMillis));
        float metaSize = look.u(11.0f);
        float durationWidth = Math.max(Type.width(canvas, length, Type.Face.REGULAR, metaSize), Type.width(canvas, duration, Type.Face.REGULAR, metaSize));
        final float waveX = (float)x + size + look.u(10.0f);
        final float waveWidth = Math.max(look.u(20.0f), (float)width - size - look.u(20.0f) - durationWidth);
        float step = Math.max(2.0f / (float)Math.max(1, canvas.guiScale()), look.u(5.0f));
        float bar = Math.max(1.0f / (float)Math.max(1, canvas.guiScale()), look.u(3.0f));
        int count = Math.max(4, (int)(waveWidth / step));
        int[] levels = FriendsPage.bars(message.peaks, count);
        int barColor = message.mine ? -1276252178 : MenuLook.ACCENT;
        int restColor = message.mine ? 1089335278 : 1717487181;
        float played = status == null || status.loading ? -1.0f : status.progress() * (float)count;
        float mid = (float)y + size / 2.0f;
        for (int i = 0; i < count; ++i) {
            float half = Math.max(look.u(1.0f), (float)levels[i] / 100.0f * look.u(12.0f));
            Gfx.rect(canvas, waveX + (float)i * step, mid - half, bar, half * 2.0f, played < 0.0f || (float)i < played ? barColor : restColor);
        }
        Type.draw(canvas, duration, (float)(x + width) - durationWidth, mid - metaSize * 0.6f, Type.Face.REGULAR, metaSize, -1460801554);
        if (!live) {
            return;
        }
        this.hits.add(x, y, width, Math.round(size), this.inner(message, new Runnable(){

            @Override
            public void run() {
                feed.voice().toggle(message.id);
            }
        }));
        if (status != null && !status.loading) {
            this.hits.add(Math.round(waveX), y, Math.round(waveWidth), Math.round(size), this.inner(message, new Runnable(){

                @Override
                public void run() {
                    feed.voice().seek(message.id, ((float)FriendsPage.this.renderMouseX - waveX) / waveWidth);
                }
            }));
        }
    }

    static int[] bars(int[] peaks, int count) {
        int[] out = new int[count];
        if (peaks == null || peaks.length == 0) {
            for (int i = 0; i < count; ++i) {
                out[i] = 20;
            }
            return out;
        }
        float per = (float)peaks.length / (float)count;
        for (int i = 0; i < count; ++i) {
            int from = (int)Math.floor((float)i * per);
            int to = Math.max(from + 1, (int)Math.floor((float)(i + 1) * per));
            int max = 0;
            for (int k = from; k < to && k < peaks.length; ++k) {
                max = Math.max(max, peaks[k]);
            }
            out[i] = max;
        }
        return out;
    }

    static String duration(long millis) {
        long seconds = Math.max(0L, millis / 1000L);
        return seconds / 60L + ":" + (seconds % 60L < 10L ? "0" : "") + seconds % 60L;
    }

    private void launcherHit(FriendsCodec.Message message, int x, int y, int width, int height, boolean live, final String notice) {
        if (!live) {
            return;
        }
        this.hits.add(x, y, width, height, this.inner(message, new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.openInLauncher(notice);
            }
        }));
    }

    private void openInLauncher(String notice) {
        if (!this.host.canOpenLinks()) {
            this.say(Lang.tr("menu.friends.open_chat_launcher"), System.currentTimeMillis());
            return;
        }
        this.host.open(this.chatRoom ? FriendsFeed.friendsLink() : FriendsFeed.chatLink(this.chatWith));
        this.say(notice, System.currentTimeMillis());
    }

    private void viewer(HudCanvas canvas, MenuLook look, FriendsFeed feed, float x, float top, float width, float height) {
        ChatPictures.Picture picture = feed.pictures().get(this.viewing);
        Gfx.roundRect(canvas, x, top, width, height, look.modern ? look.u(12.0f) : 0.0f, -267514096);
        this.hits.add(Math.round(x), Math.round(top), Math.round(width), Math.round(height), new Runnable(){

            @Override
            public void run() {
                FriendsPage.this.viewing = null;
            }
        });
        if (picture == null) {
            this.viewing = null;
            return;
        }
        float room = Math.min((width - look.u(32.0f)) / (float)picture.width, (height - look.u(32.0f)) / (float)picture.height);
        float factor = Math.min(room, 2.0f);
        float w = (float)picture.width * factor;
        float h = (float)picture.height * factor;
        feed.pictures().draw(canvas, this.viewing, picture, x + (width - w) / 2.0f, top + (height - h) / 2.0f, w, h);
    }

    static String timeOf(long ts) {
        Calendar at = Calendar.getInstance();
        at.setTimeInMillis(ts);
        int hour = at.get(11);
        int minute = at.get(12);
        return (hour < 10 ? "0" : "") + hour + ":" + (minute < 10 ? "0" : "") + minute;
    }

    static String dayOf(long ts, long now) {
        Calendar at = Calendar.getInstance();
        at.setTimeInMillis(ts);
        Calendar today = Calendar.getInstance();
        today.setTimeInMillis(now);
        if (FriendsPage.sameDay(at, today)) {
            return Lang.tr("menu.friends.today");
        }
        today.add(6, -1);
        if (FriendsPage.sameDay(at, today)) {
            return Lang.tr("menu.friends.yesterday");
        }
        String day = Lang.tr("menu.friends.date", at.get(5), Lang.tr(MONTHS[at.get(2)]));
        today.setTimeInMillis(now);
        return at.get(1) == today.get(1) ? day : day + " " + at.get(1);
    }

    private static boolean sameDay(Calendar a, Calendar b) {
        return a.get(1) == b.get(1) && a.get(6) == b.get(6);
    }

    private List<String> lines(HudCanvas canvas, String key, String text, float width, float size) {
        List<String> known = this.wrapped.get(key);
        if (known == null) {
            known = FriendsPage.wrapText(canvas, text, width, size);
            this.wrapped.put(key, known);
        }
        return known;
    }

    static List<String> wrapText(HudCanvas canvas, String text, float width, float size) {
        ArrayList<String> out = new ArrayList<String>();
        StringBuilder line = new StringBuilder();
        String[] stringArray = text.split(" ");
        int n = stringArray.length;
        for (int i = 0; i < n; ++i) {
            String word;
            String rest = word = stringArray[i];
            while (!rest.isEmpty()) {
                String candidate;
                String string = candidate = line.length() == 0 ? rest : line + " " + rest;
                if (ChatText.width(canvas, candidate, Type.Face.REGULAR, size) <= width) {
                    line.setLength(0);
                    line.append(candidate);
                    rest = "";
                } else if (line.length() > 0) {
                    out.add(line.toString());
                    line.setLength(0);
                } else {
                    int cut = FriendsPage.longestFit(canvas, rest, width, size);
                    out.add(rest.substring(0, cut));
                    rest = rest.substring(cut);
                }
                if (out.size() < 40) continue;
                out.set(39, ChatText.fit(canvas, (String)out.get(39) + "\u2026", Type.Face.REGULAR, size, width));
                return out;
            }
        }
        if (line.length() > 0) {
            out.add(line.toString());
        }
        return out;
    }

    private static int longestFit(HudCanvas canvas, String word, float width, float size) {
        int next;
        int end = word.offsetByCodePoints(0, 1);
        while (end < word.length() && !(ChatText.width(canvas, word.substring(0, next = word.offsetByCodePoints(end, 1)), Type.Face.REGULAR, size) > width)) {
            end = next;
        }
        return end;
    }

    private void field(HudCanvas canvas, MenuLook look, final ChatDraft value, final Field view, String placeholder, float x, float y, float width, float height, boolean focused, long now) {
        look.fieldBox(canvas, x, y, width, height, focused);
        final float size = look.u(14.0f);
        final float textX = x + look.u(14.0f);
        float inner = width - look.u(28.0f);
        float textY = y + (height - size * 1.2f) / 2.0f;
        String text = value.text();
        if (text.isEmpty()) {
            view.start = 0;
            Type.draw(canvas, Type.fit(canvas, placeholder, Type.Face.REGULAR, size, inner), textX, textY, Type.Face.REGULAR, size, -2131890194);
        }
        view.start = Math.max(0, Math.min(view.start, value.caret()));
        while (view.start < value.caret() && ChatText.width(canvas, text.substring(view.start, value.caret()), Type.Face.REGULAR, size) > inner) {
            view.start = text.offsetByCodePoints(view.start, 1);
        }
        final String shown = text.substring(view.start);
        canvas.clip(Math.round(textX - look.u(2.0f)), Math.round(y), Math.round(textX + inner + look.u(2.0f)), Math.round(y + height));
        if (value.hasSelection()) {
            int from = Math.max(value.selectionStart(), view.start) - view.start;
            int to = Math.max(value.selectionEnd(), view.start) - view.start;
            float sx = textX + ChatText.width(canvas, shown.substring(0, from), Type.Face.REGULAR, size);
            float ex = textX + ChatText.width(canvas, shown.substring(0, Math.min(to, shown.length())), Type.Face.REGULAR, size);
            Gfx.rect(canvas, sx, textY - look.u(1.0f), ex - sx, size * 1.2f + look.u(2.0f), 1717487181);
        }
        if (!text.isEmpty()) {
            ChatText.draw(canvas, shown, textX, textY, Type.Face.REGULAR, size, -1183762);
        }
        if (focused && now / 500L % 2L == 0L) {
            float cx = textX + ChatText.width(canvas, shown.substring(0, value.caret() - view.start), Type.Face.REGULAR, size);
            Gfx.rect(canvas, cx, textY - look.u(1.0f), look.u(2.0f), size * 1.2f + look.u(2.0f), -1183762);
        }
        canvas.unclip();
        final HudCanvas measure = canvas;
        this.hits.add(Math.round(x), Math.round(y), Math.round(width), Math.round(height), new Runnable(){

            @Override
            public void run() {
                long clicked = System.currentTimeMillis();
                if (clicked - view.clickedAt < 350L) {
                    value.selectAll();
                } else {
                    value.caretAt(view.start + FriendsPage.indexAt(measure, shown, (float)FriendsPage.this.renderMouseX - textX, size));
                }
                view.clickedAt = clicked;
            }
        });
    }

    static int indexAt(HudCanvas canvas, String text, float offset, float size) {
        if (offset <= 0.0f || text.isEmpty()) {
            return 0;
        }
        int index = 0;
        float before = 0.0f;
        while (index < text.length()) {
            int next = text.offsetByCodePoints(index, 1);
            float after = ChatText.width(canvas, text.substring(0, next), Type.Face.REGULAR, size);
            if (offset < (before + after) / 2.0f) {
                return index;
            }
            before = after;
            index = next;
        }
        return text.length();
    }

    private void sendDraft() {
        FriendsFeed feed = HudMenu.feed();
        if (feed == null || this.chatWith == null || this.draft.isBlank() || this.sending) {
            return;
        }
        String text = ChatContent.withCodes(this.draft.text().trim());
        if (text.length() > 1000) {
            this.say(Lang.tr("menu.friends.too_long"), System.currentTimeMillis());
            return;
        }
        this.sending = true;
        if (this.editing != null) {
            final String id = this.editing.id;
            feed.edit(id, text, new FriendsFeed.Done(){

                @Override
                public void done(String error) {
                    FriendsPage.this.sending = false;
                    if (error != null) {
                        FriendsPage.this.say(error, System.currentTimeMillis());
                        return;
                    }
                    if (FriendsPage.this.editing != null && ((FriendsPage)FriendsPage.this).editing.id.equals(id)) {
                        FriendsPage.this.editing = null;
                        FriendsPage.this.draft.clear();
                        ((FriendsPage)FriendsPage.this).draftField.start = 0;
                    }
                }
            });
            return;
        }
        String replyTo = this.replying == null ? null : this.replying.id;
        this.replying = null;
        this.draft.clear();
        this.draftField.start = 0;
        this.scroll = this.scrollMax;
        this.lastScrollMax = this.scrollMax;
        feed.send(this.chatWith, this.chatRoom, text, replyTo, this.docked ? this.keepUnsent(new Unsent(this.chatWith, this.chatRoom, text, replyTo)) : this.report(null));
    }

    private void typed() {
        FriendsFeed feed = HudMenu.feed();
        if (feed != null && this.chatWith != null && this.editing == null && !this.draft.isBlank()) {
            feed.typing(this.chatWith, this.chatRoom, System.currentTimeMillis());
        }
    }

    private FriendsFeed.Done report(final String success) {
        return new FriendsFeed.Done(){

            @Override
            public void done(String error) {
                FriendsPage.this.sending = false;
                if (error != null || success != null) {
                    FriendsPage.this.say(error != null ? error : success, System.currentTimeMillis());
                }
            }
        };
    }

    private ChatDraft focused() {
        if (this.chatWith != null) {
            FriendsFeed open = HudMenu.feed();
            return this.viewing == null && (open == null || !open.recordingVoice()) ? this.draft : null;
        }
        return this.searching ? this.search : null;
    }

    @Override
    boolean back() {
        FriendsFeed open = HudMenu.feed();
        if (this.chatWith != null && open != null && open.recordingVoice()) {
            this.finishVoice(false);
            return true;
        }
        if (this.viewing != null) {
            this.viewing = null;
            return true;
        }
        if (this.menuFor != null || this.emojiOpen) {
            this.menuFor = null;
            this.emojiOpen = false;
            return true;
        }
        if (this.chatWith != null && (this.replying != null || this.editing != null)) {
            this.cancelCompose();
            return true;
        }
        if (this.chatWith == null) {
            if (this.friendsSection == 4 && this.partyView.back()) {
                return true;
            }
            if (this.searching || !this.search.text().isEmpty()) {
                this.searching = false;
                this.search.clear();
                this.searchField.start = 0;
                return true;
            }
            return false;
        }
        this.closeChat();
        return true;
    }

    @Override
    String memory() {
        return this.friendsSection + (this.chatWith == null ? "" : (this.chatRoom ? ":r:" : ":f:") + this.chatWith);
    }

    @Override
    void recall(String value) {
        String[] parts = value.split(":", 3);
        int section = HudMenu.number(parts[0]);
        int n = this.friendsSection = section <= 4 ? section : 0;
        if (parts.length < 3 || parts[2].isEmpty()) {
            return;
        }
        FriendsFeed feed = HudMenu.feed();
        boolean room = "r".equals(parts[1]);
        if (feed == null || feed.loaded() && (room ? feed.room(parts[2]) == null : feed.friend(parts[2]) == null)) {
            return;
        }
        this.openChat(parts[2], room);
    }

    @Override
    void closed() {
        FriendsFeed feed = HudMenu.feed();
        if (feed != null) {
            feed.visible(false);
            feed.close();
        }
        this.chatWith = null;
        this.chatRoom = false;
        this.viewing = null;
        this.actionsOpen = false;
        this.resetCompose();
    }

    @Override
    boolean typing() {
        return this.focused() != null;
    }

    @Override
    boolean selectAll() {
        ChatDraft target = this.focused();
        if (target == null) {
            return false;
        }
        target.selectAll();
        return true;
    }

    @Override
    String copied() {
        ChatDraft target = this.focused();
        return target == null ? null : target.copied();
    }

    @Override
    boolean type(char character) {
        ChatDraft target = this.focused();
        if (target == null) {
            return false;
        }
        if (character == '\u0001') {
            target.selectAll();
            return true;
        }
        if (!target.type(character)) {
            return false;
        }
        if (target == this.search) {
            this.scroll = 0;
        } else {
            this.typed();
        }
        return true;
    }

    @Override
    boolean backspace() {
        ChatDraft target = this.focused();
        if (target == null || !target.backspace()) {
            return false;
        }
        if (target == this.search) {
            this.scroll = 0;
        }
        return true;
    }

    @Override
    boolean key(int code, boolean enter) {
        if (this.chatWith != null && enter && this.viewing == null) {
            FriendsFeed open = HudMenu.feed();
            if (open != null && open.recordingVoice()) {
                this.finishVoice(true);
            } else {
                this.sendDraft();
            }
            return true;
        }
        ChatDraft target = this.focused();
        if (target == null) {
            return false;
        }
        boolean glfw = "glfw".equals(this.hud.keySpace());
        if (code == (glfw ? 263 : 203)) {
            target.left();
        } else if (code == (glfw ? 262 : 205)) {
            target.right();
        } else if (code == (glfw ? 268 : 199)) {
            target.home();
        } else if (code == (glfw ? 269 : 207)) {
            target.end();
        } else if (code == (glfw ? 261 : 211)) {
            target.delete();
        } else {
            return false;
        }
        return true;
    }

    private static final class Field {
        int start;
        long clickedAt;

        private Field() {
        }
    }

    private static final class Unsent {
        final String chat;
        final boolean room;
        final String text;
        final String replyTo;

        Unsent(String chat, boolean room, String text, String replyTo) {
            this.chat = chat;
            this.room = room;
            this.text = text;
            this.replyTo = replyTo;
        }
    }

    private static final class Item {
        static final int DAY = 0;
        static final int MESSAGE = 1;
        static final int TOP = 2;
        final int kind;
        final FriendsCodec.Message message;
        final String label;
        List<String> lines;
        boolean author;
        int gap;
        int width;
        int height;
        int pictureWidth;
        int pictureHeight;
        ChatPictures.Picture picture;
        float textSize;
        int lineHeight;
        int quoteWidth;
        int cardWidth;
        int cardHeight;
        int bubbleHeight;
        int reactionsHeight;
        String quoteAuthor;
        String quoteText;

        Item(int kind, FriendsCodec.Message message, String label) {
            this.kind = kind;
            this.message = message;
            this.label = label;
        }
    }
}

