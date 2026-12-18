/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.party;

import java.util.Locale;
import java.util.regex.Pattern;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyFeed;

public final class PartyFollow {
    public static final String OPTION = "followLeader";
    public static final long COUNTDOWN_MILLIS = 5000L;
    static final long SNEAK_GRACE_MILLIS = 300L;
    static final String DEFAULT_PORT = ":25565";
    private static final String LABEL = "[a-z0-9]([a-z0-9-]*[a-z0-9])?";
    private static final Pattern ADDRESS = Pattern.compile("[a-z0-9]([a-z0-9-]*[a-z0-9])?(\\.[a-z0-9]([a-z0-9-]*[a-z0-9])?)*(:\\d{1,5})?");
    private static final PartyFollow CLIENT = new PartyFollow();
    private String pending;
    private long startedAt;
    private long deadline;
    private String declined;
    private String connect;

    PartyFollow() {
    }

    public static PartyFollow client() {
        return CLIENT;
    }

    public void tick(long now, PartyFeed party, FriendsFeed friends, HudSnapshot game) {
        boolean enabled = HudHooks.active("party") && HudHooks.bool("party", OPTION) && HudHooks.hud() != null && HudHooks.hud().provided("party.follow");
        PartyCodec.Party current = party == null ? null : party.party();
        String leader = current == null ? null : current.leaderId;
        this.step(enabled, party == null ? null : party.me(), leader, PartyFollow.leaderServer(party, friends, leader), game == null ? null : game.server, game != null && game.inWorld, game != null && game.sneaking, now);
    }

    static String leaderServer(PartyFeed party, FriendsFeed friends, String leader) {
        PartyCodec.Share share;
        if (leader == null) {
            return null;
        }
        PartyCodec.Share share2 = share = party == null ? null : party.share(leader);
        if (share != null) {
            return share.server;
        }
        FriendsCodec.Friend friend = friends == null ? null : friends.friend(leader);
        return friend != null && friend.playing ? friend.serverName : null;
    }

    void step(boolean enabled, String me, String leader, String leaderServer, String myServer, boolean inWorld, boolean sneaking, long now) {
        String target = PartyFollow.address(leaderServer);
        String here = PartyFollow.address(myServer);
        if (!enabled || me == null || leader == null || me.equals(leader) || !inWorld || here == null || target == null) {
            this.pending = null;
            return;
        }
        if (target.equals(here)) {
            this.pending = null;
            this.declined = null;
            return;
        }
        if (target.equals(this.declined)) {
            return;
        }
        if (!target.equals(this.pending)) {
            this.pending = target;
            this.startedAt = now;
            this.deadline = now + 5000L;
        }
        if (sneaking && now - this.startedAt >= 300L) {
            this.declined = this.pending;
            this.pending = null;
            return;
        }
        if (now >= this.deadline) {
            this.connect = this.pending;
            this.declined = this.pending;
            this.pending = null;
        }
    }

    public String pending() {
        return this.pending;
    }

    public int secondsLeft(long now) {
        return this.pending == null ? 0 : (int)Math.max(1L, (this.deadline - now + 999L) / 1000L);
    }

    public String takeConnect() {
        String out = this.connect;
        this.connect = null;
        return out;
    }

    static String address(String raw) {
        if (raw == null) {
            return null;
        }
        String clean = raw.trim().toLowerCase(Locale.ROOT);
        if (clean.endsWith(DEFAULT_PORT)) {
            clean = clean.substring(0, clean.length() - DEFAULT_PORT.length());
        }
        if (clean.endsWith(".")) {
            clean = clean.substring(0, clean.length() - 1);
        }
        return clean.length() <= 253 && ADDRESS.matcher(clean).matches() ? clean : null;
    }
}

