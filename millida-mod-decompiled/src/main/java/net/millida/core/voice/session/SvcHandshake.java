/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.session;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.voice.session.VoiceSession;
import net.millida.core.voice.wire.VoiceBuffer;
import net.millida.core.voice.wire.VoiceProtocol;

public final class SvcHandshake {
    public static final String NOTICE_KEY = "message.voicechat.incompatible_version";
    public static final int MAX_VOICE_HOST_CHARS = Short.MAX_VALUE;
    private static final Pattern GAME_VERSION = Pattern.compile("^(\\d+)\\.(\\d+)(?:\\.(\\d+))?");
    private static final Pattern MOD_VERSION = Pattern.compile("(?<![0-9.])2\\.(\\d+)(?:\\.(\\d+|x))?");

    private SvcHandshake() {
    }

    public static String namespace(String gameVersion) {
        int[] parsed = SvcHandshake.parse(gameVersion);
        return parsed != null && parsed[0] == 1 && parsed[1] < 13 ? "vc" : "voicechat";
    }

    public static String requestSecretChannel(String gameVersion) {
        return SvcHandshake.namespace(gameVersion) + ":request_secret";
    }

    public static String secretChannel(String gameVersion) {
        return SvcHandshake.namespace(gameVersion) + ":secret";
    }

    public static String updateStateChannel(String gameVersion) {
        return SvcHandshake.namespace(gameVersion) + ":update_state";
    }

    public static List<String> incomingChannels(String gameVersion) {
        String ns = SvcHandshake.namespace(gameVersion);
        return Collections.unmodifiableList(Arrays.asList(ns + ":secret", ns + ":state", ns + ":states", ns + ":remove_state", ns + ":player_state", ns + ":player_states", ns + ":" + "add_group", ns + ":" + "remove_group", ns + ":" + "joined_group"));
    }

    public static List<String> outgoingChannels(String gameVersion) {
        String ns = SvcHandshake.namespace(gameVersion);
        return Collections.unmodifiableList(Arrays.asList(ns + ":request_secret", ns + ":update_state", ns + ":" + "create_group", ns + ":" + "set_group", ns + ":" + "leave_group"));
    }

    public static List<Integer> compatibilityVersionsFor(String gameVersion) {
        int[] v = SvcHandshake.parse(gameVersion);
        if (v == null) {
            return Arrays.asList(20, 18, 17);
        }
        if (v[0] != 1) {
            return Collections.singletonList(20);
        }
        if (v[1] < 20 || v[1] == 20 && v[2] <= 4) {
            return Arrays.asList(20, 18, 17);
        }
        if (v[1] == 20 || v[1] == 21 && v[2] <= 8) {
            return Arrays.asList(20, 18);
        }
        return Collections.singletonList(20);
    }

    public static List<Integer> compatibilityVersions(String gameVersion, int installedSimpleVoiceChat) {
        return installedSimpleVoiceChat > 0 ? Collections.singletonList(installedSimpleVoiceChat) : SvcHandshake.compatibilityVersionsFor(gameVersion);
    }

    public static boolean mayAsk(int version, int installedSimpleVoiceChat) {
        return installedSimpleVoiceChat <= 0 || version == installedSimpleVoiceChat;
    }

    public static int versionFromNotice(String text) {
        if (text == null) {
            return -1;
        }
        Matcher matcher = MOD_VERSION.matcher(text);
        int found = -1;
        while (matcher.find()) {
            int minor = Integer.parseInt(matcher.group(1));
            if (minor <= 4) {
                found = 17;
                continue;
            }
            if (minor == 5) {
                found = 18;
                continue;
            }
            found = 20;
        }
        return found;
    }

    public static byte[] requestSecret(int compatibilityVersion) {
        return new VoiceBuffer().writeInt(compatibilityVersion).toBytes();
    }

    public static byte[] updateState(boolean disabled) {
        return new VoiceBuffer().writeBoolean(disabled).toBytes();
    }

    public static Grant decodeSecret(byte[] data, List<Integer> requested) {
        if (data == null || requested == null || requested.isEmpty()) {
            return null;
        }
        ArrayList<Integer> lengths = new ArrayList<Integer>();
        for (int i = requested.size() - 1; i >= 0; --i) {
            VoiceProtocol protocol = VoiceProtocol.of(requested.get(i));
            if (protocol == null || lengths.contains(protocol.secretBytes())) continue;
            lengths.add(protocol.secretBytes());
        }
        Iterator iterator = lengths.iterator();
        while (iterator.hasNext()) {
            int length = (Integer)iterator.next();
            Grant grant = SvcHandshake.tryDecode(data, length, SvcHandshake.protocolsWithSecret(requested, length));
            if (grant == null) continue;
            return grant;
        }
        return null;
    }

    private static List<VoiceProtocol> protocolsWithSecret(List<Integer> requested, int length) {
        ArrayList<VoiceProtocol> out = new ArrayList<VoiceProtocol>();
        for (int i = requested.size() - 1; i >= 0; --i) {
            VoiceProtocol protocol = VoiceProtocol.of(requested.get(i));
            if (protocol == null || protocol.secretBytes() != length || out.contains((Object)protocol)) continue;
            out.add(protocol);
        }
        return out;
    }

    private static Grant tryDecode(byte[] data, int secretLength, List<VoiceProtocol> protocols) {
        try {
            VoiceBuffer in = new VoiceBuffer(data);
            byte[] secret = in.readBytes(secretLength);
            int port = in.readInt();
            UUID player = in.readUuid();
            int codec = in.readUnsignedByte();
            int mtu = in.readInt();
            double distance = in.readDouble();
            int keepAlive = in.readInt();
            boolean groups = in.readBoolean();
            String voiceHost = in.readUtf(Short.MAX_VALUE);
            boolean recording = in.readBoolean();
            if (in.readable() != 0 || port < 0 || port > 65535 || codec > 2 || mtu <= 0 || keepAlive <= 0) {
                return null;
            }
            return new Grant(secret, port, player, codec, mtu, distance, keepAlive, groups, voiceHost, recording, protocols);
        }
        catch (VoiceBuffer.Malformed broken) {
            return null;
        }
    }

    public static PlayerState decodeState(byte[] data) {
        try {
            return SvcHandshake.readState(new VoiceBuffer(data));
        }
        catch (VoiceBuffer.Malformed broken) {
            return null;
        }
    }

    public static List<PlayerState> decodeStates(byte[] data) {
        try {
            VoiceBuffer in = new VoiceBuffer(data);
            int count = in.readInt();
            if (count < 0 || count > 4096) {
                return null;
            }
            ArrayList<PlayerState> out = new ArrayList<PlayerState>(count);
            for (int i = 0; i < count; ++i) {
                out.add(SvcHandshake.readState(in));
            }
            return out;
        }
        catch (VoiceBuffer.Malformed broken) {
            return null;
        }
    }

    public static UUID decodeRemovedState(byte[] data) {
        try {
            return new VoiceBuffer(data).readUuid();
        }
        catch (VoiceBuffer.Malformed broken) {
            return null;
        }
    }

    private static PlayerState readState(VoiceBuffer in) {
        boolean disabled = in.readBoolean();
        boolean disconnected = in.readBoolean();
        UUID player = in.readUuid();
        String name = in.readUtf(Short.MAX_VALUE);
        UUID group = in.readBoolean() ? in.readUuid() : null;
        return new PlayerState(player, disabled, disconnected, name, group);
    }

    static int[] parse(String gameVersion) {
        if (gameVersion == null) {
            return null;
        }
        Matcher matcher = GAME_VERSION.matcher(gameVersion.trim());
        if (!matcher.find()) {
            return null;
        }
        int patch = matcher.group(3) == null ? 0 : Integer.parseInt(matcher.group(3));
        return new int[]{Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2)), patch};
    }

    public static final class Grant {
        public final byte[] secret;
        public final int port;
        public final UUID player;
        public final int codec;
        public final int mtu;
        public final double distance;
        public final int keepAlive;
        public final boolean groupsEnabled;
        public final String voiceHost;
        public final boolean allowRecording;
        public final List<VoiceProtocol> protocols;

        Grant(byte[] secret, int port, UUID player, int codec, int mtu, double distance, int keepAlive, boolean groupsEnabled, String voiceHost, boolean allowRecording, List<VoiceProtocol> protocols) {
            this.secret = secret;
            this.port = port;
            this.player = player;
            this.codec = codec;
            this.mtu = mtu;
            this.distance = distance;
            this.keepAlive = keepAlive;
            this.groupsEnabled = groupsEnabled;
            this.voiceHost = voiceHost;
            this.allowRecording = allowRecording;
            this.protocols = Collections.unmodifiableList(protocols);
        }

        public VoiceSession toSession(String serverHost) {
            String[] endpoint = VoiceSession.voiceEndpoint(this.voiceHost, serverHost, this.port);
            return new VoiceSession(VoiceSession.Mode.SVC, this.protocols, this.secret, endpoint[0], Integer.parseInt(endpoint[1]), this.player, this.codec, this.mtu, this.distance, this.keepAlive, this.groupsEnabled, this.allowRecording, null, 0L, serverHost);
        }
    }

    public static final class PlayerState {
        public final UUID player;
        public final boolean disabled;
        public final boolean disconnected;
        public final String name;
        public final UUID group;

        PlayerState(UUID player, boolean disabled, boolean disconnected, String name, UUID group) {
            this.player = player;
            this.disabled = disabled;
            this.disconnected = disconnected;
            this.name = name;
            this.group = group;
        }
    }
}

