/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.sky.SkyDome;
import net.millida.core.hud.visual.sky.SkyFigures;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyFeed;

final class SkyFriends {
    static final long POLL_MS = 2000L;
    static final String OFF = "off";
    static final String CLASSIC = "classic";
    static final String FRIENDS = "friends";
    private final SkyFigures figures = new SkyFigures();
    private final Set<String> online = new HashSet<String>();
    private final List<String> arrived = new ArrayList<String>();
    private final Map<String, Long> flashes = new HashMap<String, Long>();
    private final float[] center = new float[3];
    private String mode = "off";
    private long polledAt = -4611686018427387904L;
    private boolean primed;

    SkyFriends() {
    }

    SkyFigures figures() {
        return this.figures;
    }

    void reset() {
        this.figures.clear();
        this.online.clear();
        this.flashes.clear();
        this.primed = false;
        this.mode = OFF;
        this.polledAt = -4611686018427387904L;
    }

    SkyFigures update(String wanted, boolean announce, SkyDome dome, long wall) {
        boolean changed;
        if (wanted == null || wanted.isEmpty() || OFF.equals(wanted)) {
            if (!OFF.equals(this.mode)) {
                this.reset();
            }
            return null;
        }
        boolean bl = changed = !wanted.equals(this.mode);
        if (!changed && wall - this.polledAt < 2000L && wall >= this.polledAt) {
            return this.figures;
        }
        this.mode = wanted;
        this.polledAt = wall;
        this.figures.clear();
        if (FRIENDS.equals(wanted)) {
            this.people(announce, dome, wall);
        } else {
            this.online.clear();
            this.primed = false;
        }
        if (this.figures.count() == 0) {
            this.figures.classic();
        }
        return this.figures;
    }

    private void people(boolean announce, SkyDome dome, long wall) {
        FriendsFeed feed;
        PartyFeed party;
        HudHooks.Sources sources = HudHooks.sources();
        HashSet<String> nowOnline = new HashSet<String>();
        this.arrived.clear();
        PartyFeed partyFeed = party = sources == null ? null : sources.party();
        if (party != null) {
            for (PartyCodec.Member member : party.others()) {
                this.figures.friend(member.userId, member.nickname, true);
            }
        }
        FriendsFeed friendsFeed = feed = sources == null ? null : sources.friends();
        if (feed != null) {
            for (FriendsCodec.Friend friend : feed.friends()) {
                if (!friend.online) continue;
                nowOnline.add(friend.userId);
                if (!this.primed || this.online.contains(friend.userId)) continue;
                this.arrived.add(friend.userId);
            }
            for (FriendsCodec.Friend friend : feed.friends()) {
                if (!friend.online) continue;
                this.figures.friend(friend.userId, friend.nickname, true);
            }
            for (FriendsCodec.Friend friend : feed.friends()) {
                if (friend.online) continue;
                this.figures.friend(friend.userId, friend.nickname, false);
            }
        }
        this.online.clear();
        this.online.addAll(nowOnline);
        this.primed = true;
        for (String id : this.arrived) {
            this.flashes.put(id, wall);
            if (!announce || !this.figures.center(id, this.center)) continue;
            dome.meteorToward(this.center[0], this.center[1], this.center[2]);
        }
        Iterator<Map.Entry<String, Long>> iterator = this.flashes.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Long> entry = iterator.next();
            long at = entry.getValue();
            if (wall - at > 6000L || wall < at) {
                iterator.remove();
                continue;
            }
            this.figures.flash(entry.getKey(), at);
        }
    }
}

