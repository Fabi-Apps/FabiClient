/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.MenuPage;
import net.millida.core.i18n.Lang;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyFeed;
import net.millida.core.sound.UiSounds;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointScope;
import net.millida.core.waypoints.WaypointService;

final class PartyView {
    static final int MEMBERS = 0;
    static final int MARKS = 1;
    static final int MAX_INVITE_ROWS = 30;
    static final int SLOT_EMPTY = -14013392;
    static final int SLOT_EDGE = 0x1FFFFFFF;
    static final int SUBTLE = -1930563602;
    static final int DIVIDER = 0xFFFFFFF;
    private static final String[] DIRECTIONS = new String[]{"party.dir.s", "party.dir.sw", "party.dir.w", "party.dir.nw", "party.dir.n", "party.dir.ne", "party.dir.e", "party.dir.se"};
    private final MenuPage page;
    private int section = 0;
    private String inventoryOf;
    private boolean busy;

    PartyView(MenuPage page) {
        this.page = page;
    }

    static PartyFeed feed() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.party();
    }

    static String count(PartyFeed party) {
        PartyCodec.Party current = party.party();
        if (current != null) {
            return String.valueOf(current.members.size());
        }
        int invites = party.invites().size();
        return invites > 0 ? String.valueOf(invites) : null;
    }

    boolean back() {
        if (this.inventoryOf != null) {
            this.inventoryOf = null;
            this.page.scroll = 0;
            return true;
        }
        return false;
    }

    void render(HudCanvas canvas, Theme theme, FriendsFeed friends, PartyFeed party, float x, int top, float width, int bottom, int mouseX, int mouseY, long now) {
        party.seen(now);
        if (!party.loaded()) {
            boolean failed = party.error() != null;
            this.page.empty(canvas, theme, Math.round(x), top, Math.round(width), bottom, failed ? Lang.tr("party.load_failed") : Lang.tr("party.loading"), failed ? party.error() : "");
            return;
        }
        PartyCodec.Party current = party.party();
        if (current == null) {
            this.inventoryOf = null;
        }
        if (this.inventoryOf != null && current != null && current.member(this.inventoryOf) != null) {
            this.inventory(canvas, theme, party, x, top, width, bottom, mouseX, mouseY, now);
            return;
        }
        this.inventoryOf = null;
        MenuLook look = this.page.menu.look();
        ArrayList<Entry> entries = new ArrayList<Entry>();
        if (current == null) {
            this.outside(canvas, look, party, x, width, now, entries);
        } else {
            entries.add(this.tabs(canvas, look, x, now));
            if (!party.active()) {
                entries.add(this.note(canvas, look, x, width, PartyView.blocked() ? Lang.tr("party.forbidden") : Lang.tr("party.module_off")));
            }
            if (this.section == 1) {
                this.marks(canvas, look, party, x, width, now, entries);
            } else {
                this.members(canvas, look, friends, party, current, x, width, now, entries);
            }
        }
        this.list(canvas, theme, entries, x, top, width, bottom, mouseX, mouseY);
    }

    private static boolean blocked() {
        Hud hud = HudHooks.hud();
        HudModule module = hud == null ? null : hud.registry().get("party");
        return module != null && hud.blockedByServer(module);
    }

    private void list(HudCanvas canvas, Theme theme, List<Entry> entries, float x, int top, float width, int bottom, int mouseX, int mouseY) {
        MenuLook look = this.page.menu.look();
        float total = 0.0f;
        for (Entry entry : entries) {
            total += entry.height;
        }
        int content = Math.round(total);
        this.page.scrollMax = Math.max(0, content - (bottom - top));
        this.page.scroll = Math.max(0, Math.min(this.page.scroll, this.page.scrollMax));
        canvas.clip(Math.round(x - look.u(14.0f)), top - look.ui(8.0f), Math.round(x + width + look.u(14.0f)), bottom);
        boolean live = mouseY >= top && mouseY < bottom;
        float y = top - this.page.scroll;
        for (Entry entry : entries) {
            if (y + entry.height >= (float)top && y <= (float)bottom) {
                boolean inside = live && y >= (float)(top - 1) && y + entry.height <= (float)(bottom + 1);
                entry.draw(y, inside ? mouseX : -100000, inside ? mouseY : -100000, inside);
            }
            y += entry.height;
        }
        canvas.unclip();
        this.page.scrollbar(canvas, theme, Math.round(x + width + look.u(8.0f)), top, bottom - top, content);
    }

    private Entry tabs(final HudCanvas canvas, final MenuLook look, final float x, final long now) {
        return new Entry(look.u(50.0f)){

            @Override
            void draw(float y, int mouseX, int mouseY, boolean live) {
                float cx = x;
                cx += PartyView.this.chip(canvas, look, cx, y, Lang.tr("party.members"), 0, mouseX, mouseY, live, now) + look.u(6.0f);
                PartyView.this.chip(canvas, look, cx, y, Lang.tr("party.marks"), 1, mouseX, mouseY, live, now);
            }
        };
    }

    private float chip(HudCanvas canvas, MenuLook look, float x, float y, String label, final int value, int mouseX, int mouseY, boolean live, long now) {
        float w = look.chip(canvas, x, y, label, null, this.section == value, 0.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), look.ui(34.0f));
        float lit = this.page.menu.hover("party:tab:" + value, over, now);
        if (lit > 0.01f) {
            Gfx.pushAlpha(lit);
            look.chip(canvas, x, y, label, null, this.section == value, 1.0f);
            Gfx.popAlpha();
        }
        if (live) {
            this.page.hits.add(Math.round(x), Math.round(y), Math.round(w), look.ui(34.0f), new Runnable(){

                @Override
                public void run() {
                    if (PartyView.this.section != value) {
                        UiSounds.tab();
                    }
                    PartyView.this.section = value;
                    ((PartyView)PartyView.this).page.scroll = 0;
                }
            });
        }
        return w;
    }

    private Entry caption(final HudCanvas canvas, final MenuLook look, final String text, final float x) {
        return new Entry(look.u(30.0f)){

            @Override
            void draw(float y, int mouseX, int mouseY, boolean live) {
                look.caption(canvas, text, x, y + look.u(6.0f));
            }
        };
    }

    private Entry note(final HudCanvas canvas, final MenuLook look, final float x, float width, String text) {
        final List<String> lines = PartyView.wrap(canvas, text, width, look.u(12.0f));
        return new Entry(look.u(10.0f) + (float)lines.size() * look.u(17.0f)){

            @Override
            void draw(float y, int mouseX, int mouseY, boolean live) {
                float ly = y + look.u(4.0f);
                for (String line : lines) {
                    Type.draw(canvas, line, x, ly, Type.Face.REGULAR, look.u(12.0f), -1460801554);
                    ly += look.u(17.0f);
                }
            }
        };
    }

    static List<String> wrap(HudCanvas canvas, String text, float width, float size) {
        ArrayList<String> out = new ArrayList<String>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate;
            String string = candidate = line.length() == 0 ? word : line + " " + word;
            if (line.length() == 0 || Type.width(canvas, candidate, Type.Face.REGULAR, size) <= width) {
                line.setLength(0);
                line.append(candidate);
                continue;
            }
            out.add(line.toString());
            line.setLength(0);
            line.append(word);
        }
        if (line.length() > 0) {
            out.add(line.toString());
        }
        return out;
    }

    private float button(HudCanvas canvas, MenuLook look, float right, float y, String label, MenuLook.Kind kind, String key, int mouseX, int mouseY, boolean live, long now, Runnable action) {
        float size = look.u(12.0f);
        float w = Type.width(canvas, label, Type.Face.BOLD, size) + look.u(32.0f);
        float h = look.u(38.0f);
        float left = right - w;
        boolean over = Hits.over(mouseX, mouseY, Math.round(left), Math.round(y), Math.round(w), Math.round(h));
        look.button(canvas, left, y, w, h, label, kind, this.page.menu.hover(key, over, now), false, size);
        if (live && action != null) {
            this.page.hits.add(Math.round(left), Math.round(y), Math.round(w), Math.round(h), action);
        }
        return left;
    }

    private void line(HudCanvas canvas, MenuLook look, String title, String sub, float textX, float right, float y, int titleColor) {
        float room = right - textX - look.u(16.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, title, room, look.u(15.0f)), textX, y + look.u(16.0f), Type.Face.BOLD, look.u(15.0f), titleColor);
        if (sub != null && !sub.isEmpty()) {
            Type.draw(canvas, HudMenu.fitBold(canvas, sub, room, look.u(12.0f)), textX, y + look.u(38.0f), Type.Face.REGULAR, look.u(12.0f), -1930563602);
        }
    }

    private void outside(final HudCanvas canvas, final MenuLook look, final PartyFeed party, final float x, final float width, final long now, List<Entry> entries) {
        entries.add(new Entry(look.u(64.0f)){

            @Override
            void draw(float y, int mouseX, int mouseY, boolean live) {
                float right = x + width;
                right = PartyView.this.button(canvas, look, right, y + look.u(12.0f), Lang.tr("party.create"), MenuLook.Kind.GREEN, "party:create", mouseX, mouseY, live, now, new Runnable(){

                    @Override
                    public void run() {
                        if (!PartyView.this.busy) {
                            PartyView.this.busy = true;
                            party.create(null, PartyView.this.done(Lang.tr("party.created")));
                        }
                    }
                });
                PartyView.this.line(canvas, look, Lang.tr("party.none_title"), null, x, right, y, -1183762);
            }
        });
        entries.add(this.note(canvas, look, x, width, Lang.tr("party.none_hint")));
        List<PartyCodec.Invite> invites = party.invites();
        if (invites.isEmpty()) {
            return;
        }
        entries.add(this.caption(canvas, look, Lang.tr("party.invites"), x));
        for (final PartyCodec.Invite invite : invites) {
            entries.add(new Entry(look.u(68.0f)){

                @Override
                void draw(float y, int mouseX, int mouseY, boolean live) {
                    Heads.draw(canvas, invite.fromNick, x, y + look.u(14.0f), look.u(40.0f));
                    float by = y + look.u(15.0f);
                    float right = PartyView.this.button(canvas, look, x + width, by, Lang.tr("party.decline"), MenuLook.Kind.DARK, "party:dec:" + invite.id, mouseX, mouseY, live, now, new Runnable(){

                        @Override
                        public void run() {
                            party.decline(invite.id, PartyView.this.done(null));
                        }
                    });
                    right = PartyView.this.button(canvas, look, right - look.u(8.0f), by, Lang.tr("party.accept"), MenuLook.Kind.GREEN, "party:acc:" + invite.id, mouseX, mouseY, live, now, new Runnable(){

                        @Override
                        public void run() {
                            party.accept(invite.id, PartyView.this.done(Lang.tr("party.joined")));
                        }
                    });
                    PartyView.this.line(canvas, look, invite.fromNick, invite.title != null ? invite.title : Lang.tr("party.invite_size", invite.size, invite.capacity), x + look.u(54.0f), right, y, -1183762);
                    Gfx.rect(canvas, x, y + look.u(68.0f) - look.u(1.0f), width, look.u(1.0f), 0xFFFFFFF);
                }
            });
        }
    }

    private void members(final HudCanvas canvas, final MenuLook look, FriendsFeed friends, final PartyFeed party, PartyCodec.Party current, final float x, final float width, final long now, List<Entry> entries) {
        final String me = party.me();
        if (party.others().isEmpty()) {
            entries.add(this.note(canvas, look, x, width, Lang.tr("party.alone")));
        }
        for (final PartyCodec.Member member : current.members) {
            entries.add(new Entry(look.u(68.0f)){

                @Override
                void draw(float y, int mouseX, int mouseY, boolean live) {
                    PartyView.this.memberRow(canvas, look, party, member, member.userId.equals(me), x, y, width, mouseX, mouseY, live, now);
                }
            });
        }
        ArrayList<FriendsCodec.Friend> invitable = new ArrayList<FriendsCodec.Friend>();
        if (friends != null) {
            for (final FriendsCodec.Friend friend : friends.friends()) {
                if (current.member(friend.userId) != null || !friend.online) continue;
                invitable.add(friend);
            }
            for (final FriendsCodec.Friend friend : friends.friends()) {
                if (current.member(friend.userId) != null || friend.online) continue;
                invitable.add(friend);
            }
        }
        if (!invitable.isEmpty()) {
            entries.add(this.caption(canvas, look, Lang.tr("party.invite_friends"), x));
            for (final FriendsCodec.Friend friend : invitable.subList(0, Math.min(30, invitable.size()))) {
                entries.add(new Entry(look.u(60.0f)){

                    @Override
                    void draw(float y, int mouseX, int mouseY, boolean live) {
                        Heads.draw(canvas, Heads.pick(friend.nickname, friend.gameNick), x, y + look.u(10.0f), look.u(36.0f));
                        float right = PartyView.this.button(canvas, look, x + width, y + look.u(11.0f), Lang.tr("party.invite"), MenuLook.Kind.DARK, "party:inv:" + friend.userId, mouseX, mouseY, live, now, new Runnable(){

                            @Override
                            public void run() {
                                party.invite(friend.userId, PartyView.this.done(Lang.tr("party.invited", friend.nickname)));
                            }
                        });
                        PartyView.this.line(canvas, look, friend.displayName, friend.online ? Lang.tr("menu.friends.online") : Lang.tr("menu.friends.offline"), x + look.u(50.0f), right, y - look.u(4.0f), friend.online ? -1183762 : -1460801554);
                        Gfx.rect(canvas, x, y + look.u(60.0f) - look.u(1.0f), width, look.u(1.0f), 0xFFFFFFF);
                    }
                });
            }
        }
        entries.add(new Entry(look.u(64.0f)){

            @Override
            void draw(float y, int mouseX, int mouseY, boolean live) {
                PartyView.this.button(canvas, look, x + width, y + look.u(14.0f), Lang.tr("party.leave"), MenuLook.Kind.DANGER, "party:leave", mouseX, mouseY, live, now, new Runnable(){

                    @Override
                    public void run() {
                        if (!PartyView.this.busy) {
                            PartyView.this.busy = true;
                            party.leave(PartyView.this.done(Lang.tr("party.left")));
                        }
                    }
                });
            }
        });
    }

    private void memberRow(HudCanvas canvas, MenuLook look, PartyFeed party, final PartyCodec.Member member, boolean self, float x, float y, float width, int mouseX, int mouseY, boolean live, long now) {
        PartyCodec.Share share;
        Heads.draw(canvas, member.nickname, x, y + look.u(14.0f), look.u(40.0f));
        float right = x + width;
        PartyCodec.Share share2 = share = self ? null : party.share(member.userId);
        if (share != null && party.seesInventory() && share.inventory != null && !share.inventory.isEmpty()) {
            right = this.button(canvas, look, right, y + look.u(15.0f), Lang.tr("party.inventory"), MenuLook.Kind.DARK, "party:bag:" + member.userId, mouseX, mouseY, live, now, new Runnable(){

                @Override
                public void run() {
                    PartyView.this.inventoryOf = member.userId;
                    ((PartyView)PartyView.this).page.scroll = 0;
                }
            }) - look.u(8.0f);
        }
        String title = member.nickname + (member.leader ? " \u00b7 " + Lang.tr("party.leader") : "") + (self ? " \u00b7 " + Lang.tr("party.you") : "");
        String sub = self ? PartyView.mine(party) : PartyView.where(party, share);
        this.line(canvas, look, title, sub, x + look.u(54.0f), right, y, -1183762);
        Gfx.rect(canvas, x, y + look.u(68.0f) - look.u(1.0f), width, look.u(1.0f), 0xFFFFFFF);
    }

    private static String mine(PartyFeed party) {
        if (!party.active()) {
            return Lang.tr("party.sharing_nothing");
        }
        ArrayList<String> parts = new ArrayList<String>();
        if (party.seesCoords() && party.option("shareCoords")) {
            parts.add(Lang.tr("party.sharing_coords"));
            if (party.seesInventory() && party.option("shareInventory")) {
                parts.add(Lang.tr("party.sharing_inventory"));
            }
            if (party.seesMarks() && party.option("shareMarks")) {
                parts.add(Lang.tr("party.sharing_marks"));
            }
        }
        if (parts.isEmpty()) {
            return Lang.tr("party.sharing_nothing");
        }
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            out.append(out.length() == 0 ? "" : ", ").append(part);
        }
        return Lang.tr("party.sharing", out.toString());
    }

    static String where(PartyFeed party, PartyCodec.Share share) {
        boolean here;
        if (share == null) {
            return Lang.tr("party.no_share");
        }
        StringBuilder out = new StringBuilder();
        HudSnapshot game = PartyView.game();
        boolean bl = here = game != null && game.inWorld && PartyFeed.samePlace(share.server, share.dimension, game.server, game.dimension);
        if (here && party.seesCoords()) {
            out.append(PartyView.coords(share.x, share.y, share.z)).append(" \u00b7 ").append(Lang.tr("menu.waypoints.meters", Math.round(PartyView.distance(game, share.x, share.y, share.z)))).append(' ').append(PartyView.direction(game, share.x, share.z));
        } else {
            out.append(share.server == null ? Lang.tr("party.singleplayer") : Lang.tr("party.on_server", share.server));
            out.append(" \u00b7 ").append(PartyView.dimensionName(share.dimension));
        }
        if (share.health >= 0.0f) {
            out.append(" \u00b7 ").append(Lang.tr("party.health", PartyView.healthShown(share.health), Math.round(share.maxHealth > 0.0f ? share.maxHealth : 20.0f)));
        }
        return out.toString();
    }

    static int healthShown(float health) {
        return (int)Math.ceil(health);
    }

    static String coords(double x, double y, double z) {
        return String.format(Locale.ROOT, "X %d \u00b7 Y %d \u00b7 Z %d", Math.round(Math.floor(x)), Math.round(Math.floor(y)), Math.round(Math.floor(z)));
    }

    static double distance(HudSnapshot game, double x, double y, double z) {
        double dx = x - game.x;
        double dy = y - game.y;
        double dz = z - game.z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    static String direction(HudSnapshot game, double x, double z) {
        double angle = Math.toDegrees(Math.atan2(-(x - game.x), z - game.z));
        int index = (int)Math.floor(((angle % 360.0 + 360.0) % 360.0 + 22.5) / 45.0) % 8;
        return Lang.tr(DIRECTIONS[index]);
    }

    static String dimensionName(String dimension) {
        if ("minecraft:overworld".equals(dimension)) {
            return Lang.tr("party.dim.overworld");
        }
        if ("minecraft:the_nether".equals(dimension)) {
            return Lang.tr("party.dim.nether");
        }
        if ("minecraft:the_end".equals(dimension)) {
            return Lang.tr("party.dim.end");
        }
        return dimension;
    }

    private static HudSnapshot game() {
        Hud hud = HudHooks.hud();
        return hud == null ? null : hud.game();
    }

    private void marks(final HudCanvas canvas, final MenuLook look, final PartyFeed party, final float x, final float width, final long now, List<Entry> entries) {
        String scope;
        entries.add(this.caption(canvas, look, Lang.tr("party.marks.shared"), x));
        int before = entries.size();
        if (party.seesMarks()) {
            for (final PartyCodec.Member member : party.others()) {
                PartyCodec.Share share = party.share(member.userId);
                if (share == null) continue;
                for (final PartyCodec.Mark mark : share.markList()) {
                    final String server = share.server;
                    entries.add(new Entry(look.u(64.0f)){

                        @Override
                        void draw(float y, int mouseX, int mouseY, boolean live) {
                            PartyView.this.friendMark(canvas, look, party, member, server, mark, x, y, width, mouseX, mouseY, live, now);
                        }
                    });
                }
            }
        }
        if (entries.size() == before) {
            entries.add(this.note(canvas, look, x, width, Lang.tr("party.marks.none")));
        }
        entries.add(this.caption(canvas, look, Lang.tr("party.marks.mine"), x));
        WaypointService service = WaypointHooks.service();
        String string = scope = service == null ? null : service.scope();
        if (scope == null || !scope.startsWith("server:")) {
            entries.add(this.note(canvas, look, x, width, Lang.tr("party.marks.server_only")));
            return;
        }
        if (!party.option("shareMarks") || !party.seesMarks()) {
            entries.add(this.note(canvas, look, x, width, Lang.tr("party.marks.sharing_off")));
        }
        String place = WaypointService.place(scope);
        int mine = entries.size();
        for (final String key : service.scopes()) {
            if (!place.equals(WaypointService.place(key))) continue;
            for (final Waypoint mark : service.list(key)) {
                entries.add(new Entry(look.u(56.0f)){

                    @Override
                    void draw(float y, int mouseX, int mouseY, boolean live) {
                        PartyView.this.ownMark(canvas, look, party, key, mark, x, y, width, mouseX, mouseY, live, now);
                    }
                });
            }
        }
        if (entries.size() == mine) {
            entries.add(this.note(canvas, look, x, width, Lang.tr("party.marks.mine_none")));
        }
    }

    private void friendMark(HudCanvas canvas, MenuLook look, final PartyFeed party, final PartyCodec.Member member, String server, final PartyCodec.Mark mark, float x, float y, float width, int mouseX, int mouseY, boolean live, long now) {
        boolean here;
        float box = look.u(16.0f);
        Gfx.rect(canvas, x, y + look.u(18.0f), box, box, 0xFF000000 | mark.color);
        float right = x + width;
        final boolean shown = party.markShown(member.userId, mark.id);
        right = this.button(canvas, look, right, y + look.u(13.0f), shown ? Lang.tr("party.hide") : Lang.tr("party.show"), MenuLook.Kind.DARK, "party:mk:" + member.userId + ":" + mark.id, mouseX, mouseY, live, now, new Runnable(){

            @Override
            public void run() {
                party.showMark(member.userId, mark.id, !shown);
            }
        });
        final WaypointService service = WaypointHooks.service();
        String scope = service == null ? null : service.scope();
        boolean bl = here = scope != null && scope.equals(WaypointScope.key(server, null, mark.dimension));
        if (here) {
            right = this.button(canvas, look, right - look.u(8.0f), y + look.u(13.0f), Lang.tr("party.save"), MenuLook.Kind.DARK, "party:sv:" + member.userId + ":" + mark.id, mouseX, mouseY, live, now, new Runnable(){

                @Override
                public void run() {
                    Waypoint saved = service.add(mark.name, mark.x, mark.y, mark.z, mark.color);
                    PartyView.this.say(saved != null ? Lang.tr("party.saved", mark.name) : Lang.tr("party.save_failed"));
                }
            });
        }
        HudSnapshot game = PartyView.game();
        String sub = PartyView.coords(mark.x, mark.y, mark.z);
        sub = here && game != null && game.inWorld && party.seesCoords() ? sub + " \u00b7 " + Lang.tr("menu.waypoints.meters", Math.round(PartyView.distance(game, mark.x, mark.y, mark.z))) : sub + " \u00b7 " + (server == null ? Lang.tr("party.singleplayer") : server) + " \u00b7 " + PartyView.dimensionName(mark.dimension);
        this.line(canvas, look, member.nickname + ": " + mark.name, sub, x + box + look.u(14.0f), right, y - look.u(2.0f), -1183762);
        Gfx.rect(canvas, x, y + look.u(64.0f) - look.u(1.0f), width, look.u(1.0f), 0xFFFFFFF);
    }

    private void ownMark(HudCanvas canvas, MenuLook look, final PartyFeed party, final String key, final Waypoint mark, float x, float y, float width, int mouseX, int mouseY, boolean live, long now) {
        float box = look.u(16.0f);
        Gfx.rect(canvas, x, y + look.u(16.0f), box, box, mark.color);
        final boolean on = party.marks() != null && party.marks().shared(key, mark.id);
        float tw = look.u(42.0f);
        float tx = x + width - tw - look.u(4.0f);
        look.toggle(canvas, tx, y + (look.u(56.0f) - look.u(22.0f)) / 2.0f, this.page.menu.motion().to("party:own:" + key + ":" + mark.id, on ? 1.0f : 0.0f, now));
        if (live && party.marks() != null) {
            this.page.hits.add(Math.round(tx - look.u(4.0f)), Math.round(y), look.ui(50.0f), Math.round(look.u(56.0f)), new Runnable(){

                @Override
                public void run() {
                    party.marks().share(key, mark.id, !on);
                    UiSounds.toggle(!on);
                }
            });
        }
        String sub = PartyView.coords(mark.x, mark.y, mark.z) + " \u00b7 " + PartyView.dimensionName(WaypointService.dimension(key)) + (on ? " \u00b7 " + Lang.tr("party.marks.in_party") : "");
        this.line(canvas, look, mark.name, sub, x + box + look.u(14.0f), tx - look.u(8.0f), y - look.u(6.0f), -1183762);
        Gfx.rect(canvas, x, y + look.u(56.0f) - look.u(1.0f), width, look.u(1.0f), 0xFFFFFFF);
    }

    private void inventory(HudCanvas canvas, Theme theme, PartyFeed party, float x, int top, float width, int bottom, int mouseX, int mouseY, long now) {
        int col;
        MenuLook look = this.page.menu.look();
        PartyCodec.Member member = party.member(this.inventoryOf);
        PartyCodec.Share share = party.share(this.inventoryOf);
        boolean live = mouseY >= top && mouseY < bottom;
        int mx = live ? mouseX : -100000;
        int my = live ? mouseY : -100000;
        float right = this.button(canvas, look, x + width, top, Lang.tr("party.back"), MenuLook.Kind.DARK, "party:back", mx, my, live, now, new Runnable(){

            @Override
            public void run() {
                PartyView.this.back();
            }
        });
        this.line(canvas, look, Lang.tr("party.inventory_of", member == null ? "" : member.nickname), share == null ? null : PartyView.where(party, share), x, right, (float)top - look.u(14.0f), -1183762);
        this.page.scrollMax = 0;
        this.page.scroll = 0;
        if (share == null || !party.seesInventory() || share.items().isEmpty()) {
            this.page.empty(canvas, theme, Math.round(x), Math.round((float)top + look.u(60.0f)), Math.round(width), bottom, Lang.tr("party.inventory_empty"), "");
            return;
        }
        PartyCodec.Item[] slots = new PartyCodec.Item[46];
        Iterator<PartyCodec.Item> iterator = share.items().iterator();
        while (iterator.hasNext()) {
            PartyCodec.Item item;
            slots[item.slot] = item = iterator.next();
        }
        float available = width - look.u(24.0f);
        float cell = Math.max(look.u(28.0f), Math.min(look.u(46.0f), available / 11.0f));
        float gap = look.u(4.0f);
        float gridX = x;
        float gridY = (float)top + look.u(62.0f);
        PartyCodec.Item hovered = null;
        for (int row = 0; row < 3; ++row) {
            for (col = 0; col < 9; ++col) {
                PartyCodec.Item item = slots[9 + row * 9 + col];
                hovered = this.slot(canvas, look, item, gridX + (float)col * (cell + gap), gridY + (float)row * (cell + gap), cell, mx, my, hovered);
            }
        }
        float hotbarY = gridY + 3.0f * (cell + gap) + look.u(10.0f);
        for (col = 0; col < 9; ++col) {
            hovered = this.slot(canvas, look, slots[0 + col], gridX + (float)col * (cell + gap), hotbarY, cell, mx, my, hovered);
        }
        float sideX = gridX + 9.0f * (cell + gap) + look.u(18.0f);
        for (int i = 0; i < 4; ++i) {
            hovered = this.slot(canvas, look, slots[36 + i], sideX, gridY + (float)i * (cell + gap), cell, mx, my, hovered);
        }
        if ((hovered = this.slot(canvas, look, slots[40], sideX, hotbarY, cell, mx, my, hovered)) != null) {
            String name = hovered.name.isEmpty() ? hovered.id : hovered.name;
            String detail = name + (hovered.count > 1 ? " \u00d7" + hovered.count : "") + (hovered.damage >= 0.0 ? " \u00b7 " + Lang.tr("party.durability", Math.round((1.0 - hovered.damage) * 100.0)) : "");
            Type.draw(canvas, HudMenu.fitBold(canvas, detail, width, look.u(13.0f)), x, hotbarY + cell + look.u(18.0f), Type.Face.BOLD, look.u(13.0f), -1460801554);
        }
    }

    private PartyCodec.Item slot(HudCanvas canvas, MenuLook look, PartyCodec.Item item, float x, float y, float size, int mouseX, int mouseY, PartyCodec.Item hovered) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(size), Math.round(size));
        Gfx.rect(canvas, x, y, size, size, -14013392);
        Gfx.rect(canvas, x, y, size, look.u(1.0f), 0x1FFFFFFF);
        if (item == null) {
            return hovered;
        }
        if (over) {
            Gfx.rect(canvas, x, y, size, size, 0x14FFFFFF);
        }
        Object stack = PartyView.stack(canvas, item.id);
        boolean drawn = false;
        if (stack != null) {
            float scale = size * 0.75f / 16.0f;
            canvas.push();
            canvas.translate(x + (size - 16.0f * scale) / 2.0f, y + (size - 16.0f * scale) / 2.0f);
            canvas.scale(scale);
            drawn = canvas.item(stack, 0, 0);
            canvas.pop();
        }
        if (!drawn) {
            String label = PartyView.shortName(item);
            Type.draw(canvas, HudMenu.fitBold(canvas, label, size - look.u(6.0f), look.u(10.0f)), x + look.u(3.0f), y + look.u(4.0f), Type.Face.BOLD, look.u(10.0f), -1460801554);
        }
        if (item.count > 1) {
            String count = String.valueOf(item.count);
            float cw = Type.width(canvas, count, Type.Face.BOLD, look.u(11.0f));
            Type.draw(canvas, count, x + size - cw - look.u(3.0f), y + size - look.u(15.0f), Type.Face.BOLD, look.u(11.0f), -1183762);
        }
        if (item.damage > 0.0) {
            float bar = (size - look.u(6.0f)) * (float)(1.0 - item.damage);
            Gfx.rect(canvas, x + look.u(3.0f), y + size - look.u(4.0f), bar, look.u(2.0f), item.damage > 0.75 ? -1750963 : MenuLook.ACCENT);
        }
        return over ? item : hovered;
    }

    static Object stack(HudCanvas canvas, String resource) {
        Object built = canvas.itemStack(resource);
        if (built != null) {
            return built;
        }
        HudSnapshot game = PartyView.game();
        HudSnapshot.Item own = game == null ? null : game.kinds.get(PartyCodec.gameIdOf(resource));
        return own == null ? null : own.stack;
    }

    static String shortName(PartyCodec.Item item) {
        if (!item.name.isEmpty()) {
            return item.name;
        }
        int colon = item.id.indexOf(58);
        return item.id.substring(colon + 1).replace('_', ' ');
    }

    private PartyFeed.Done done(final String success) {
        return new PartyFeed.Done(){

            @Override
            public void done(String error) {
                PartyView.this.busy = false;
                if (error != null || success != null) {
                    PartyView.this.say(error != null ? error : success);
                }
            }
        };
    }

    private void say(String text) {
        this.page.say(text, System.currentTimeMillis());
    }

    private static abstract class Entry {
        final float height;

        Entry(float height) {
            this.height = height;
        }

        abstract void draw(float var1, int var2, int var3, boolean var4);
    }
}

