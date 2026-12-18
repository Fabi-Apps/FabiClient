/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.view.FriendsPage;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubChatApp;
import net.millida.core.hud.view.HubToasts;
import net.millida.core.hud.view.HubView;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.PartyView;
import net.millida.core.i18n.Lang;
import net.millida.core.menu.RoomInvites;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyFeed;

final class HubSocial {
    static final int DOT_PLAYING = -9649335;
    static final int DOT_ONLINE = -11563521;
    static final int DOT_OFFLINE = -10855325;
    static final long MESSAGE_DELAY_MILLIS = 1500L;
    static final long LAUNCHER_NOTICE_MILLIS = 6000L;
    static final long PARTY_TOAST_MILLIS = 14000L;
    static final String SHOP_LINK = "millida://shop";
    private static final Set<String> online = new HashSet<String>();
    private static final Map<String, Integer> unread = new HashMap<String, Integer>();
    private static final Set<String> invites = new HashSet<String>();
    private static final List<String[]> waiting = new ArrayList<String[]>();
    private static long friendsVersion = -1L;
    private static long partyVersion = -1L;
    private static boolean friendsSeeded;
    private static boolean partySeeded;
    private static long waitingSince;

    private HubSocial() {
    }

    static FriendsFeed friends() {
        return HudMenu.feed();
    }

    static PartyFeed party() {
        return PartyView.feed();
    }

    static boolean signedIn(FriendsFeed feed) {
        return feed != null && feed.signedIn();
    }

    static String name(FriendsCodec.Friend friend) {
        return FriendsPage.nameOf(friend);
    }

    static String head(FriendsCodec.Friend friend) {
        return Heads.pick(friend.nickname, friend.gameNick);
    }

    static boolean canJoin(FriendsCodec.Friend friend) {
        return friend.playing && FriendsPage.serverAddress(HubSocial.address(friend));
    }

    static String address(FriendsCodec.Friend friend) {
        return friend.serverIp != null ? friend.serverIp : friend.serverName;
    }

    static int dot(FriendsCodec.Friend friend) {
        return friend.playing ? -9649335 : (friend.online ? -11563521 : -10855325);
    }

    static String status(FriendsFeed feed, FriendsCodec.Friend friend, long now) {
        if (feed != null && feed.typing(friend.userId, now)) {
            return Lang.tr("menu.friends.typing");
        }
        if (friend.playing && friend.serverName != null) {
            return Lang.tr("hub.friends.playing", friend.serverName);
        }
        if (friend.status != null && !friend.status.isEmpty()) {
            return friend.status;
        }
        if (!friend.online) {
            return Lang.tr("menu.friends.offline");
        }
        if ("launcher".equals(friend.place)) {
            return Lang.tr("hub.friends.launcher");
        }
        if ("web".equals(friend.place)) {
            return Lang.tr("hub.friends.web");
        }
        return Lang.tr("menu.friends.online");
    }

    static void open(String link) {
        if (link != null) {
            Hub.openLink(link);
        }
    }

    static void join(FriendsCodec.Friend friend) {
        String address = HubSocial.address(friend);
        if (FriendsPage.serverAddress(address)) {
            HubSocial.open("millida://join/" + address);
        }
    }

    static List<String[]> servers(FriendsFeed feed) {
        ArrayList<String[]> out = new ArrayList<String[]>();
        LinkedHashSet<String> seen = new LinkedHashSet<String>();
        String here = FriendsPage.currentServer();
        if (here != null && seen.add(here.toLowerCase(Locale.ROOT))) {
            out.add(new String[]{here, Lang.tr("hub.chat.server_here", here)});
        }
        if (feed != null) {
            for (FriendsCodec.Friend friend : feed.friends()) {
                String address = HubSocial.address(friend);
                if (!friend.playing || !FriendsPage.serverAddress(address) || !seen.add(address.toLowerCase(Locale.ROOT))) continue;
                String label = friend.serverName != null ? friend.serverName : address;
                out.add(new String[]{address, Lang.tr("hub.chat.server_friend", label, HubSocial.name(friend))});
            }
        }
        return out;
    }

    static HubView view() {
        return Hub.view();
    }

    static void openChat(String id, boolean room) {
        HubView view = HubSocial.view();
        if (view == null) {
            return;
        }
        HubApp app = view.apps().find("chat");
        if (app instanceof HubChatApp) {
            ((HubChatApp)app).select(id, room);
        }
        view.open("chat");
    }

    static void openApp(String id) {
        HubView view = HubSocial.view();
        if (view != null) {
            view.open(id);
        }
    }

    static void watch(long now) {
        RoomInvites.tick(false);
        FriendsFeed feed = HubSocial.friends();
        if (HubSocial.signedIn(feed) && feed.loaded() && feed.version() != friendsVersion) {
            friendsVersion = feed.version();
            HubSocial.friendsChanged(feed);
        }
        HubSocial.flushMessages(now);
        PartyFeed party = HubSocial.party();
        if (party != null && party.loaded() && party.version() != partyVersion) {
            partyVersion = party.version();
            HubSocial.partyChanged(party);
        }
    }

    private static void friendsChanged(FriendsFeed feed) {
        boolean reading;
        Integer before;
        FriendsFeed.Conversation open = feed.conversation();
        HashSet<String> nowOnline = new HashSet<String>();
        for (FriendsCodec.Friend friend : feed.friends()) {
            if (friend.online) {
                nowOnline.add(friend.userId);
                if (friendsSeeded && !online.contains(friend.userId)) {
                    HubSocial.toastOnline(friend);
                }
            }
            before = unread.put(friend.userId, friend.unread);
            boolean bl = reading = open != null && !open.room && open.id.equals(friend.userId) && Hub.shown();
            if (!friendsSeeded || reading || friend.unread <= (before == null ? 0 : before)) continue;
            HubSocial.queueMessage(friend.userId, false, HubSocial.name(friend), HubSocial.head(friend));
        }
        for (FriendsCodec.Room room : feed.rooms()) {
            before = unread.put("room:" + room.id, room.unread);
            boolean bl = reading = open != null && open.room && open.id.equals(room.id) && Hub.shown();
            if (!friendsSeeded || reading || room.unread <= (before == null ? 0 : before)) continue;
            HubSocial.queueMessage(room.id, true, room.title, null);
        }
        online.clear();
        online.addAll(nowOnline);
        friendsSeeded = true;
    }

    private static void toastOnline(final FriendsCodec.Friend friend) {
        final String userId = friend.userId;
        Runnable open = new Runnable(){

            @Override
            public void run() {
                HubSocial.openChat(userId, false);
            }
        };
        if (friend.playing && friend.serverName != null) {
            HubToasts.Action join = HubSocial.canJoin(friend) ? new HubToasts.Action(Lang.tr("hub.friends.join"), true, new Runnable(){

                @Override
                public void run() {
                    HubSocial.join(friend);
                }
            }) : null;
            String title = Lang.tr("hub.toast.friend_playing", HubSocial.name(friend));
            String text = Lang.tr("hub.friends.playing", friend.serverName);
            if (join != null) {
                HubToasts.post(HubToasts.Kind.PLAY, title, text, null, Arrays.asList(HubSocial.head(friend)), 7000L, open, join);
            } else {
                HubToasts.post(HubToasts.Kind.PLAY, title, text, null, Arrays.asList(HubSocial.head(friend)), 7000L, open, new HubToasts.Action[0]);
            }
            return;
        }
        HubToasts.post(HubToasts.Kind.ONLINE, Lang.tr("hub.toast.friend_online", HubSocial.name(friend)), HubSocial.status(null, friend, 0L), null, Arrays.asList(HubSocial.head(friend)), 7000L, open, new HubToasts.Action[0]);
    }

    private static void queueMessage(String id, boolean room, String title, String head) {
        for (String[] each : waiting) {
            if (!each[0].equals(id) || !each[1].equals(String.valueOf(room))) continue;
            return;
        }
        if (waiting.isEmpty()) {
            waitingSince = System.currentTimeMillis();
        }
        waiting.add(new String[]{id, String.valueOf(room), title, head});
    }

    private static void flushMessages(long now) {
        if (waiting.isEmpty() || now - waitingSince < 1500L) {
            return;
        }
        ArrayList<String[]> due = new ArrayList<String[]>(waiting);
        waiting.clear();
        if (HubToasts.recent(HubToasts.Kind.MESSAGE, 6000L)) {
            return;
        }
        for (final String[] each : due) {
            final boolean room = Boolean.parseBoolean(each[1]);
            Runnable open = new Runnable(){

                @Override
                public void run() {
                    HubSocial.openChat(each[0], room);
                }
            };
            List<String> heads = each[3] == null ? null : Arrays.asList(each[3]);
            HubToasts.post(HubToasts.Kind.MESSAGE, each[2], Lang.tr(room ? "hub.toast.room_message" : "hub.toast.message"), room ? "msg" : null, heads, 7000L, open, new HubToasts.Action(Lang.tr("hub.toast.reply"), true, open));
        }
    }

    private static void partyChanged(final PartyFeed party) {
        HashSet<String> now = new HashSet<String>();
        for (final PartyCodec.Invite invite : party.invites()) {
            now.add(invite.id);
            if (!partySeeded || invites.contains(invite.id)) continue;
            String text = invite.title != null ? invite.title : Lang.tr("party.invite_size", invite.size, invite.capacity);
            HubToasts.post(HubToasts.Kind.PARTY, Lang.tr("hub.toast.party_invite", invite.fromNick), text, null, Arrays.asList(invite.fromNick), 14000L, new Runnable(){

                @Override
                public void run() {
                    HubSocial.openApp("party");
                }
            }, new HubToasts.Action(Lang.tr("party.accept"), true, new Runnable(){

                @Override
                public void run() {
                    party.accept(invite.id, HubSocial.sayDone(Lang.tr("party.joined")));
                }
            }), new HubToasts.Action(Lang.tr("party.decline"), false, new Runnable(){

                @Override
                public void run() {
                    party.decline(invite.id, HubSocial.sayDone(null));
                }
            }));
        }
        invites.clear();
        invites.addAll(now);
        partySeeded = true;
    }

    static PartyFeed.Done sayDone(final String success) {
        return new PartyFeed.Done(){

            @Override
            public void done(String error) {
                HubSocial.say(error != null ? error : success);
            }
        };
    }

    static void say(String text) {
        HubView view = HubSocial.view();
        if (text != null && view != null) {
            view.say(text, System.currentTimeMillis());
        }
    }
}

