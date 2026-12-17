/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.session;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.voice.session.TicketResult;
import net.millida.core.voice.session.TicketSource;
import net.millida.core.voice.session.VoiceSession;
import net.millida.core.voice.wire.VoiceProtocol;

public final class TicketClient
implements TicketSource {
    static final int MAX_MESSAGE_CHARS = 300;
    static final int MAX_FALLBACK_ADDRESSES = 4;
    static final long ASSUMED_TTL_MILLIS = 43200000L;
    private static final SecureRandom RANDOM = new SecureRandom();
    private final HttpTransport transport;
    private final String url;
    private final String challengeUrl;
    static final int MAX_PARTY_MEMBERS = 16;
    static final int MAX_NICKNAME_CHARS = 32;

    public TicketClient(HttpTransport transport, String apiRoot) {
        String root;
        this.transport = transport;
        String string = root = apiRoot == null ? "" : apiRoot.trim();
        while (root.endsWith("/")) {
            root = root.substring(0, root.length() - 1);
        }
        this.url = root + "/voice/ticket";
        this.challengeUrl = root + "/voice/challenge";
    }

    @Override
    public String challenge() {
        HttpTransport.Reply reply = this.transport.getTextSignedReply(this.challengeUrl);
        return reply.success() ? TicketClient.parseChallenge(reply.body()) : null;
    }

    public static String newNonce() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        StringBuilder hex = new StringBuilder(32);
        for (byte b : bytes) {
            hex.append(Character.forDigit(b >> 4 & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
        }
        return hex.toString();
    }

    public static String joinServerId(String challenge, String nonce) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-1").digest(("millida-voice|" + challenge + "|" + nonce).getBytes(StandardCharsets.UTF_8));
            return new BigInteger(digest).toString(16);
        }
        catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    static String parseChallenge(String body) {
        JsonValue root = Json.parse(body);
        if (!root.isObject()) {
            return null;
        }
        String serverId = root.get("serverId").asString(null);
        return serverId != null && serverId.matches("[0-9a-f]{40}") ? serverId : null;
    }

    @Override
    public TicketResult fetch(String server, UUID player, String name, String challenge, String nonce) {
        String body = "{\"server\":\"" + Json.escape(server) + "\",\"uuid\":\"" + player + "\",\"name\":\"" + Json.escape(name == null ? "" : name) + "\"" + (challenge == null || nonce == null ? "" : ",\"challenge\":\"" + Json.escape(challenge) + "\",\"nonce\":\"" + Json.escape(nonce) + "\"") + "}";
        HttpTransport.Reply reply = this.transport.postJsonReply(this.url, body, true);
        if (reply.success()) {
            VoiceSession session = TicketClient.parse(reply.body(), player, System.currentTimeMillis());
            return session == null ? TicketResult.failed(reply.status(), null) : TicketResult.issued(session);
        }
        return TicketResult.failed(reply.status(), TicketClient.errorMessage(reply.body()));
    }

    @Override
    public TicketResult fetchParty(String party) {
        String body = "{\"party\":\"" + Json.escape(party) + "\"}";
        HttpTransport.Reply reply = this.transport.postJsonReply(this.url, body, true);
        if (reply.success()) {
            VoiceSession session = TicketClient.parseParty(reply.body(), System.currentTimeMillis());
            return session == null ? TicketResult.failed(reply.status(), null) : TicketResult.issued(session);
        }
        return TicketResult.failed(reply.status(), TicketClient.errorMessage(reply.body()));
    }

    static VoiceSession parseParty(String body, long receivedAt) {
        if (body == null) {
            return null;
        }
        JsonValue root = Json.parse(body);
        if (!root.isObject() || !root.get("group").asBoolean(false)) {
            return null;
        }
        VoiceSession session = TicketClient.parse(body, null, receivedAt);
        return session == null ? null : session.withPartyNames(TicketClient.partyNames(root.get("members")));
    }

    static Map<UUID, String> partyNames(JsonValue members) {
        HashMap<UUID, String> out = new HashMap<UUID, String>();
        if (members == null || !members.isArray()) {
            return out;
        }
        for (JsonValue item : members.items()) {
            UUID id = TicketClient.uuid(item.get("playerUuid").asString(null));
            String name = TicketClient.clean(item.get("nickname").asString(""));
            if (id == null || name.isEmpty() || name.length() > 32 || out.size() >= 16) continue;
            out.put(id, name);
        }
        return out;
    }

    static String errorMessage(String body) {
        JsonValue root = Json.parse(body);
        if (!root.isObject()) {
            return null;
        }
        JsonValue message = root.get("message");
        StringBuilder text = new StringBuilder();
        if (message.isString()) {
            text.append(message.asString(""));
        } else if (message.isArray()) {
            for (JsonValue item : message.items()) {
                String line = TicketClient.clean(item.asString(""));
                if (line.isEmpty()) continue;
                text.append(text.length() == 0 ? "" : "; ").append(line);
            }
        }
        String result = TicketClient.clean(text.toString());
        if (result.length() > 300) {
            result = result.substring(0, 299).trim() + "\u2026";
        }
        return result.isEmpty() ? null : result;
    }

    private static String clean(String raw) {
        StringBuilder out = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); ++i) {
            char c = raw.charAt(i);
            out.append(Character.isISOControl(c) ? (char)' ' : (char)c);
        }
        return out.toString().replaceAll(" {2,}", " ").trim();
    }

    static VoiceSession parse(String body, UUID expectedPlayer) {
        return TicketClient.parse(body, expectedPlayer, System.currentTimeMillis());
    }

    static VoiceSession parse(String body, UUID expectedPlayer, long receivedAt) {
        if (body == null) {
            return null;
        }
        JsonValue root = Json.parse(body);
        if (!root.isObject()) {
            return null;
        }
        byte[] ticket = TicketClient.base64(root.get("ticket").asString(null));
        byte[] secret = TicketClient.base64(root.get("secret").asString(null));
        String host = root.get("host").asString("").trim();
        int port = root.get("port").asInt(-1);
        UUID player = TicketClient.uuid(root.get("playerUuid").asString(null));
        long expires = TicketClient.localExpiry(TicketClient.instant(root.get("expiresAt").asString(null)), TicketClient.instant(root.get("now").asString(null)), receivedAt);
        if (ticket == null || ticket.length == 0 || ticket.length > 1024 || secret == null || secret.length != VoiceProtocol.V20.secretBytes() || !host.matches("[A-Za-z0-9.-]{1,253}") || port <= 0 || port > 65535 || player == null || expectedPlayer != null && !expectedPlayer.equals(player) || expires <= 0L) {
            return null;
        }
        String codec = root.get("codec").asString("VOIP");
        int codecId = "AUDIO".equals(codec) ? 1 : ("RESTRICTED_LOWDELAY".equals(codec) ? 2 : 0);
        return new VoiceSession(VoiceSession.Mode.MILLIDA, Collections.singletonList(VoiceProtocol.V20), secret, host, port, player, codecId, root.get("mtu").asInt(1024), root.get("distance").asDouble(48.0), root.get("keepAlive").asInt(1000), root.get("groupsEnabled").asBoolean(false), root.get("allowRecording").asBoolean(true), ticket, expires, null, TicketClient.addressLiterals(root.get("addresses")));
    }

    static List<String> addressLiterals(JsonValue value) {
        ArrayList<String> out = new ArrayList<String>();
        if (value == null || !value.isArray()) {
            return out;
        }
        for (JsonValue item : value.items()) {
            String literal = item.asString("").trim();
            if (out.size() >= 4 || !TicketClient.ipLiteral(literal) || out.contains(literal)) continue;
            out.add(literal);
        }
        return out;
    }

    static boolean ipLiteral(String value) {
        if (value.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}")) {
            for (String part : value.split("\\.")) {
                if (Integer.parseInt(part) <= 255) continue;
                return false;
            }
            return true;
        }
        return value.length() <= 39 && value.indexOf(58) >= 0 && value.matches("[0-9A-Fa-f:]+");
    }

    static long localExpiry(long expiresAt, long serverNow, long receivedAt) {
        long lifetime;
        if (expiresAt <= 0L) {
            return -1L;
        }
        long l = lifetime = serverNow > 0L ? expiresAt - serverNow : 43200000L;
        if (lifetime <= 0L) {
            return -1L;
        }
        return receivedAt + Math.min(lifetime, 43200000L);
    }

    private static byte[] base64(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Base64.getDecoder().decode(value.trim());
        }
        catch (IllegalArgumentException broken) {
            return null;
        }
    }

    private static UUID uuid(String value) {
        if (value == null) {
            return null;
        }
        try {
            return UUID.fromString(value.trim());
        }
        catch (IllegalArgumentException broken) {
            return null;
        }
    }

    private static long instant(String value) {
        if (value == null) {
            return -1L;
        }
        try {
            return OffsetDateTime.parse(value.trim()).toInstant().toEpochMilli();
        }
        catch (RuntimeException broken) {
            return -1L;
        }
    }
}

