/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.session;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.millida.core.voice.wire.VoiceProtocol;

public final class VoiceSession {
    public static final int CODEC_VOIP = 0;
    public static final int CODEC_AUDIO = 1;
    public static final int CODEC_LOW_DELAY = 2;
    public final Mode mode;
    public final List<VoiceProtocol> protocols;
    private final byte[] secret;
    public final String host;
    public final int port;
    public final UUID player;
    public final int codec;
    public final int mtu;
    public final double distance;
    public final int keepAliveMillis;
    public final boolean groupsEnabled;
    public final boolean allowRecording;
    private final byte[] ticket;
    public final long expiresAtMillis;
    public final String gameHost;
    private final List<String> fallbackAddresses;
    private final Map<UUID, String> partyNames;

    public VoiceSession(Mode mode, List<VoiceProtocol> protocols, byte[] secret, String host, int port, UUID player, int codec, int mtu, double distance, int keepAliveMillis, boolean groupsEnabled, boolean allowRecording, byte[] ticket, long expiresAtMillis) {
        this(mode, protocols, secret, host, port, player, codec, mtu, distance, keepAliveMillis, groupsEnabled, allowRecording, ticket, expiresAtMillis, null);
    }

    public VoiceSession(Mode mode, List<VoiceProtocol> protocols, byte[] secret, String host, int port, UUID player, int codec, int mtu, double distance, int keepAliveMillis, boolean groupsEnabled, boolean allowRecording, byte[] ticket, long expiresAtMillis, String gameHost) {
        this(mode, protocols, secret, host, port, player, codec, mtu, distance, keepAliveMillis, groupsEnabled, allowRecording, ticket, expiresAtMillis, gameHost, Collections.emptyList());
    }

    public VoiceSession(Mode mode, List<VoiceProtocol> protocols, byte[] secret, String host, int port, UUID player, int codec, int mtu, double distance, int keepAliveMillis, boolean groupsEnabled, boolean allowRecording, byte[] ticket, long expiresAtMillis, String gameHost, List<String> fallbackAddresses) {
        this(mode, protocols, secret, host, port, player, codec, mtu, distance, keepAliveMillis, groupsEnabled, allowRecording, ticket, expiresAtMillis, gameHost, fallbackAddresses, null);
    }

    public VoiceSession(Mode mode, List<VoiceProtocol> protocols, byte[] secret, String host, int port, UUID player, int codec, int mtu, double distance, int keepAliveMillis, boolean groupsEnabled, boolean allowRecording, byte[] ticket, long expiresAtMillis, String gameHost, List<String> fallbackAddresses, Map<UUID, String> partyNames) {
        if (protocols == null || protocols.isEmpty()) {
            throw new IllegalArgumentException("no protocol");
        }
        this.mode = mode;
        this.protocols = Collections.unmodifiableList(new ArrayList<VoiceProtocol>(protocols));
        this.secret = (byte[])secret.clone();
        this.host = host;
        this.port = port;
        this.player = player;
        this.codec = codec < 0 || codec > 2 ? 0 : codec;
        this.mtu = Math.max(64, Math.min(4096, mtu));
        this.distance = distance > 0.0 && !Double.isNaN(distance) && !Double.isInfinite(distance) ? distance : 48.0;
        this.keepAliveMillis = Math.max(250, Math.min(60000, keepAliveMillis));
        this.groupsEnabled = groupsEnabled;
        this.allowRecording = allowRecording;
        this.ticket = ticket == null ? null : (byte[])ticket.clone();
        this.expiresAtMillis = expiresAtMillis;
        this.gameHost = gameHost;
        this.fallbackAddresses = fallbackAddresses == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<String>(fallbackAddresses));
        this.partyNames = partyNames == null ? Collections.emptyMap() : Collections.unmodifiableMap(new HashMap<UUID, String>(partyNames));
    }

    public VoiceSession withPartyNames(Map<UUID, String> names) {
        return new VoiceSession(this.mode, this.protocols, this.secret, this.host, this.port, this.player, this.codec, this.mtu, this.distance, this.keepAliveMillis, this.groupsEnabled, this.allowRecording, this.ticket, this.expiresAtMillis, this.gameHost, this.fallbackAddresses, names);
    }

    public Map<UUID, String> partyNames() {
        return this.partyNames;
    }

    public List<String> fallbackAddresses() {
        return this.fallbackAddresses;
    }

    public byte[] secret() {
        return (byte[])this.secret.clone();
    }

    public byte[] ticket() {
        return this.ticket == null ? null : (byte[])this.ticket.clone();
    }

    public int maxOpusBytes() {
        return Math.min(1275, this.mtu);
    }

    public static String[] voiceEndpoint(String voiceHost, String serverHost, int serverPort) {
        String value;
        String host = serverHost;
        int port = serverPort;
        String string = value = voiceHost == null ? "" : voiceHost.trim();
        if (value.isEmpty()) {
            return new String[]{host, Integer.toString(port)};
        }
        if (value.matches("[0-9]{1,5}")) {
            int parsed = Integer.parseInt(value);
            if (parsed > 0 && parsed <= 65535) {
                port = parsed;
            }
            return new String[]{host, Integer.toString(port)};
        }
        try {
            URI uri = new URI("voicechat://" + value);
            if (uri.getHost() != null) {
                host = uri.getHost();
            }
            if (uri.getPort() > 0) {
                port = uri.getPort();
            }
        }
        catch (Exception unparsable) {
            return new String[]{host, Integer.toString(port)};
        }
        return new String[]{VoiceSession.stripBrackets(host), Integer.toString(port)};
    }

    public static String hostOf(String address) {
        if (address == null) {
            return null;
        }
        String value = address.trim();
        if (value.startsWith("[")) {
            int close = value.indexOf(93);
            return close > 0 ? value.substring(1, close) : value;
        }
        int colon = value.indexOf(58);
        if (colon >= 0 && colon == value.lastIndexOf(58)) {
            return value.substring(0, colon);
        }
        return value;
    }

    private static String stripBrackets(String host) {
        if (host != null && host.startsWith("[") && host.endsWith("]")) {
            return host.substring(1, host.length() - 1);
        }
        return host;
    }

    public static enum Mode {
        SVC,
        MILLIDA;

    }
}

