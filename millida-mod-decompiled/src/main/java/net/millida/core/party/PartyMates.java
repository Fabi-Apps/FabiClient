/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.party;

import net.millida.core.friends.FriendsCodec;
import net.millida.core.friends.FriendsFeed;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyFeed;

public final class PartyMates {
    static final double NEAR_BLOCKS = 64.0;

    private PartyMates() {
    }

    public static PartyCodec.Member of(PartyFeed party, FriendsFeed friends, String name, double x, double y, double z, String server, String dimension) {
        if (party == null || name == null || !party.active() || !party.seesCoords() || party.party() == null) {
            return null;
        }
        for (PartyCodec.Member member : party.others()) {
            double dz;
            double dy;
            double dx;
            PartyCodec.Share share = party.share(member.userId);
            if (share == null || !PartyMates.named(member, friends, name) || !PartyFeed.samePlace(server, PartyFeed.dimension(dimension), share.server, share.dimension) || !((dx = share.x - x) * dx + (dy = share.y - y) * dy + (dz = share.z - z) * dz <= 4096.0)) continue;
            return member;
        }
        return null;
    }

    static boolean named(PartyCodec.Member member, FriendsFeed friends, String name) {
        if (name.equalsIgnoreCase(member.nickname)) {
            return true;
        }
        if (friends == null || !friends.signedIn()) {
            return false;
        }
        for (FriendsCodec.Friend friend : friends.friends()) {
            if (!friend.userId.equals(member.userId)) continue;
            return name.equalsIgnoreCase(friend.gameNick);
        }
        return false;
    }

    public static PartyCodec.Item armorItem(PartyCodec.Share share, int index) {
        if (share == null) {
            return null;
        }
        for (PartyCodec.Item item : share.items()) {
            if (item.slot != 36 + index) continue;
            return item;
        }
        return null;
    }

    public static int armor(PartyCodec.Share share, int index) {
        PartyCodec.Item item = PartyMates.armorItem(share, index);
        return item == null ? -1 : (item.damage < 0.0 ? 100 : (int)Math.round((1.0 - item.damage) * 100.0));
    }

    public static int hearts(float health, float max) {
        if (health <= 0.0f) {
            return 0;
        }
        float scaled = max > 0.0f ? health / max * 20.0f : health;
        return Math.max(1, (int)Math.ceil(Math.min(20.0f, scaled)));
    }

    public static int armorInk(int percent) {
        return percent > 60 ? -10566067 : (percent > 30 ? -18432 : -1750963);
    }
}

