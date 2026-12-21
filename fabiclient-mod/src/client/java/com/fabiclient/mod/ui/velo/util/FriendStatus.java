/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

import com.fabiclient.mod.ui.velo.util.SocialClient.Friend;

/** FabiClient shim for Velo's FriendStatus (friend rows in the pause menu people card). */
public final class FriendStatus {

    private FriendStatus() {
    }

    public static String describe(Friend friend) {
        if (friend.world != null && !friend.world.isEmpty()) {
            return friend.world;
        }
        return friend.online ? "Online" : "Offline";
    }

    public static int dotColor(Friend friend) {
        return friend.online ? 0xFF4CD07D : 0xFF9A9AA6;
    }
}
