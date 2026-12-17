/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.session;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class SvcPackets {
    public static final String SECRET = "SecretPacket";
    public static final String REQUEST_SECRET = "RequestSecretPacket";
    private static final Map<String, String> INCOMING = SvcPackets.table("SecretPacket", "secret", "PlayerStatePacket", "state", "PlayerStatesPacket", "states", "RemovePlayerStatePacket", "remove_state", "AddGroupPacket", "add_group", "RemoveGroupPacket", "remove_group", "JoinedGroupPacket", "joined_group");
    private static final Map<String, String> OUTGOING = SvcPackets.table("request_secret", "RequestSecretPacket", "update_state", "UpdateStatePacket", "set_group", "JoinGroupPacket", "create_group", "CreateGroupPacket", "leave_group", "LeaveGroupPacket");

    private SvcPackets() {
    }

    public static String channel(String packetClass, String namespace) {
        String path = packetClass == null ? null : INCOMING.get(packetClass);
        return path == null ? null : namespace + ":" + path;
    }

    public static String packetClass(String channel) {
        int colon = channel == null ? -1 : channel.indexOf(58);
        return colon < 0 ? null : OUTGOING.get(channel.substring(colon + 1));
    }

    private static Map<String, String> table(String ... pairs) {
        HashMap<String, String> out = new HashMap<String, String>();
        int i = 0;
        while (i + 1 < pairs.length) {
            out.put(pairs[i], pairs[i + 1]);
            i += 2;
        }
        return Collections.unmodifiableMap(out);
    }
}

