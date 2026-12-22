/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * FabiClient stub for Velo's SocialClient (account-linked friends & parties).
 * FabiClient has no social backend: friends lists are empty and every party action
 * reports "unavailable", so the ported menus render exactly like Velo's would for an
 * offline account - minus the backend.
 * Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class SocialClient {

    /** Friend record shape read by the ported menus (public fields, like Velo's). */
    public static final class Friend {
        public String uuid;
        public String username;
        public boolean online;
        public long lastOnline;
        public String status;
        public String world;
    }

    /** Snapshot shape read by TitleMenu's footer badge. */
    public static final class State {
        public List<Friend> friends = List.of();
        public List<Object> incoming = List.of();
    }

    private SocialClient() {
    }

    public static String myUuidPublic() {
        var profile = Minecraft.getInstance().getGameProfile();
        return profile == null ? null : String.valueOf(profile.id());
    }

    public static JsonObject party() {
        return null;
    }

    public static List<JsonObject> partyInvites() {
        return List.of();
    }

    public static List<Friend> friends() {
        return List.of();
    }

    public static State snapshot() {
        return null;
    }

    public static int totalUnread() {
        return 0;
    }

    public static boolean isPartyLeader() {
        return false;
    }

    public static java.util.concurrent.CompletableFuture<String> partyRespond(String partyId, boolean accept) {
        return java.util.concurrent.CompletableFuture.completedFuture("FabiClient no tiene social todavia");
    }

    public static CompletableFuture<String> partyCreate() {
        return CompletableFuture.completedFuture("FabiClient no tiene social todavia");
    }

    public static CompletableFuture<String> partyInvite(String uuid) {
        return CompletableFuture.completedFuture("FabiClient no tiene social todavia");
    }

    public static CompletableFuture<String> partyLeave() {
        return CompletableFuture.completedFuture("FabiClient no tiene social todavia");
    }
}
