/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.millida.core.hud.view.HubToasts;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuFeeds;
import net.millida.core.menu.MenuHost;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.Room;
import net.millida.core.menu.RoomLogic;
import net.millida.core.menu.RoomsNet;
import net.millida.core.menu.ServerRow;

public final class RoomInvites {
    static final long MENU_NANOS = 10000000000L;
    static final long GAME_NANOS = 30000000000L;
    private static final long TOAST_MILLIS = 20000L;
    private static final long MENU_SEEN_NANOS = 2000000000L;
    private static volatile MenuFeeds feeds;
    private static volatile MenuHost host;
    private static volatile List<Invite> pending;
    private static final Set<String> announced;
    private static RoomsNet net;
    private static long polledAt;
    private static volatile long menuSeenAt;
    private static volatile boolean busy;

    private RoomInvites() {
    }

    public static synchronized void bind(MenuFeeds menuFeeds, MenuHost menuHost) {
        feeds = menuFeeds;
        host = menuHost;
        net = new RoomsNet(menuFeeds);
    }

    static synchronized void unbind() {
        feeds = null;
        host = null;
        net = null;
        pending = Collections.emptyList();
        announced.clear();
        polledAt = 0L;
    }

    public static void tick(boolean inMenu) {
        boolean menuOpen;
        MenuFeeds source = feeds;
        if (source == null) {
            return;
        }
        long now = System.nanoTime();
        if (inMenu) {
            menuSeenAt = now;
        }
        net.drain();
        boolean bl = menuOpen = now - menuSeenAt < 2000000000L;
        if (!inMenu && menuOpen) {
            return;
        }
        if (busy || now - polledAt < (menuOpen ? 10000000000L : 30000000000L) || !source.signedInOrMock()) {
            return;
        }
        polledAt = now;
        busy = true;
        net.invites(new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                busy = false;
                if (ok) {
                    RoomInvites.accept(RoomInvites.read(body), System.nanoTime() - menuSeenAt >= 2000000000L);
                }
            }
        });
    }

    static List<Invite> read(String body) {
        ArrayList<Invite> out = new ArrayList<Invite>();
        try {
            for (JsonValue item : Json.parse(body).get("invites").items()) {
                String id = item.get("id").asString("");
                String from = item.get("from").asString("");
                String roomId = item.get("roomId").asString("");
                if (!RoomLogic.validToken(id) || from.isEmpty() || !RoomLogic.validToken(roomId)) continue;
                String name = item.get("roomName").asString(roomId);
                out.add(new Invite(id, RoomInvites.cut(from, 32), roomId, RoomInvites.cut(name, 48)));
            }
        }
        catch (RuntimeException unreadable) {
            out.clear();
        }
        return out;
    }

    private static String cut(String value, int max) {
        return value.length() > max ? value.substring(0, max) : value;
    }

    static void accept(List<Invite> list, boolean gameCard) {
        pending = list;
        for (final Invite invite : list) {
            if (!announced.add(invite.id) || !gameCard) continue;
            HubToasts.post(HubToasts.Kind.PARTY, MenuLang.text("menu23.invite.text").replace("{nick}", invite.from).replace("{room}", invite.roomName), "", null, Collections.singletonList(invite.from), 20000L, null, new HubToasts.Action(MenuLang.text("menu23.invite.join"), true, new Runnable(){

                @Override
                public void run() {
                    RoomInvites.join(invite);
                }
            }), new HubToasts.Action(MenuLang.text("menu23.invite.no"), false, new Runnable(){

                @Override
                public void run() {
                    RoomInvites.decline(invite);
                }
            }));
        }
    }

    static Invite shown() {
        List<Invite> list = pending;
        return list.isEmpty() ? null : list.get(0);
    }

    static boolean suits(Invite invite) {
        Room room = RoomInvites.roomOf(invite);
        MenuHost game = host;
        return room != null && game != null && RoomLogic.fits(room, game.gameVersion(), game.mods());
    }

    private static Room roomOf(Invite invite) {
        MenuFeeds source = feeds;
        if (source == null) {
            return null;
        }
        for (Room room : source.rooms()) {
            if (!room.id.equals(invite.roomId)) continue;
            return room;
        }
        return null;
    }

    static void join(final Invite invite) {
        RoomInvites.remove(invite);
        final Room room = RoomInvites.roomOf(invite);
        final MenuHost game = host;
        if (game == null) {
            return;
        }
        if (room == null || !RoomInvites.suits(invite) || room.address.isEmpty()) {
            game.openLink("millida://room/" + invite.roomId);
            return;
        }
        net.reserve(room, game.nick(), game.uuid(), new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                if (ok) {
                    game.connect(new ServerRow(ServerRow.Source.TOP, room.title, room.address, -1));
                } else {
                    game.openLink("millida://room/" + invite.roomId);
                }
            }
        });
    }

    static void decline(Invite invite) {
        RoomInvites.remove(invite);
        net.declineInvite(invite.id);
    }

    private static void remove(Invite invite) {
        ArrayList<Invite> left = new ArrayList<Invite>(pending);
        left.remove(invite);
        pending = left;
    }

    static void render(Ds d, Hits hits) {
        Invite invite = RoomInvites.shown();
        if (invite == null) {
            return;
        }
        String line = RoomInvites.line(invite);
        float w = Math.min(d.width - 32.0f, d.measure(line, Ds.BOLD, 16.0f) + 330.0f + 40.0f);
        RoomInvites.render(d, hits, (d.width - w) / 2.0f, d.height - 180.0f, w);
    }

    private static String line(Invite invite) {
        return MenuLang.text("menu23.invite.text").replace("{nick}", invite.from).replace("{room}", invite.roomName);
    }

    static void render(Ds d, Hits hits, float x, float y, float w) {
        final Invite invite = RoomInvites.shown();
        if (invite == null) {
            return;
        }
        String line = RoomInvites.line(invite);
        boolean launcher = !RoomInvites.suits(invite);
        String yes = MenuLang.text(launcher ? "menu23.rooms.launcher" : "menu23.invite.join");
        String no = MenuLang.text("menu23.invite.no");
        float yesW = Math.min(d.measure(yes, Ds.BOLD, 15.0f) + 48.0f, w * 0.45f);
        float noW = d.measure(no, Ds.BOLD, 15.0f) + 40.0f;
        d.plate(x, y, w, 60.0f, 5.0f, -267120883, 1207952584, 2.0f, 0, 0.0f, 0x40000000, 3.0f);
        d.icon("users", x + 14.0f, y + 20.0f, 20.0f, -14029);
        d.textMid(d.fit(line, Ds.BOLD, 16.0f, w - yesW - noW - 100.0f), x + 46.0f, y + 30.0f, Ds.BOLD, 16.0f, -527894);
        Kit.button(d, hits, x + w - noW - 10.0f, y + 10.0f, noW, 40.0f, no, null, Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                RoomInvites.decline(invite);
            }
        });
        Kit.button(d, hits, x + w - noW - yesW - 20.0f, y + 10.0f, yesW, 40.0f, d.fit(yes, Ds.BOLD, 15.0f, yesW - 24.0f), launcher ? "ext" : null, Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                RoomInvites.join(invite);
            }
        });
    }

    static {
        pending = Collections.emptyList();
        announced = new HashSet<String>();
    }

    public static final class Invite {
        final String id;
        final String from;
        final String roomId;
        final String roomName;

        Invite(String id, String from, String roomId, String roomName) {
            this.id = id;
            this.from = from;
            this.roomId = roomId;
            this.roomName = roomName;
        }
    }
}

