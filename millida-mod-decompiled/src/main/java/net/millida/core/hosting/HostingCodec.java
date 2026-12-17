/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hosting;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import net.millida.core.hosting.Hosting;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.text.SafeText;

public final class HostingCodec {
    static final int NAME_MAX = 48;
    static final int TEXT_MAX = 300;

    private HostingCodec() {
    }

    public static List<Hosting.Server> servers(String body) {
        JsonValue root = Json.parse(body);
        ArrayList<Hosting.Server> out = new ArrayList<Hosting.Server>();
        for (JsonValue item : root.items()) {
            Hosting.Server server = HostingCodec.server(item);
            if (server == null) continue;
            out.add(server);
        }
        return out;
    }

    public static Hosting.Server server(JsonValue item) {
        String id = item.get("id").asString(null);
        if (id == null || id.isEmpty()) {
            return null;
        }
        JsonValue access = item.get("access");
        boolean owner = !access.isObject() || access.get("owner").asBoolean(false);
        HashSet<String> permissions = new HashSet<String>();
        for (JsonValue permission : access.get("permissions").items()) {
            String name = permission.asString(null);
            if (name == null) continue;
            permissions.add(name);
        }
        int maxPlayers = item.get("maxPlayers").asInt(0);
        int planMax = item.get("planMaxPlayers").asInt(0);
        JsonValue wake = item.get("wakeOnJoin");
        boolean wakes = wake.get("enabled").asBoolean(false) && wake.get("blocker").isNull();
        JsonValue pending = item.get("pendingRestart");
        boolean pendingRestart = pending.isArray() ? pending.size() > 0 : (pending.isObject() ? pending.size() > 0 : pending.asBoolean(false));
        JsonValue daily = item.get("dailyLimit");
        int minutesLeft = daily.isObject() ? daily.get("remainingMinutes").asInt(-1) : -1;
        ArrayList<Hosting.Member> members = new ArrayList<Hosting.Member>();
        for (JsonValue row : item.get("players").items()) {
            String memberId = row.get("id").asString(null);
            String nickname = row.get("nickname").asString(null);
            if (memberId == null || nickname == null) continue;
            members.add(new Hosting.Member(memberId, SafeText.clean(nickname, 32), row.get("role").asString("PLAYER"), row.get("banned").asBoolean(false)));
        }
        return new Hosting.Server(id, HostingCodec.clean(item.get("name").asString(""), 48), HostingCodec.address(item), item.get("status").asString("SLEEPING"), Math.max(0, item.get("playersOnline").asInt(0)), maxPlayers > 0 ? maxPlayers : Math.max(0, planMax), item.get("core").asString(""), item.get("version").asString(""), HostingCodec.clean(item.get("planName").asString(""), 48), item.get("planPriceKopecks").asInt(0) <= 0, item.get("planBackups").asBoolean(false), owner, permissions, HostingCodec.cleanOrNull(item.get("crashReason").asString(null)), wakes, pendingRestart, minutesLeft, members);
    }

    private static String address(JsonValue item) {
        String domain = item.get("customDomain").asString(null);
        if (domain != null && !domain.isEmpty() && item.get("customDomainVerified").asBoolean(false)) {
            return domain;
        }
        return item.get("address").asString("");
    }

    public static Hosting.Live live(String body) {
        JsonValue root = Json.parse(body);
        JsonValue card = root.get("server");
        Hosting.Server server = card.isObject() ? HostingCodec.server(card) : null;
        JsonValue rawStats = root.get("stats");
        Hosting.Stats stats = rawStats.isObject() ? HostingCodec.stats(rawStats) : null;
        JsonValue rawPlayers = root.get("players");
        ArrayList<Hosting.Player> players = null;
        if (rawPlayers.isObject()) {
            players = new ArrayList<Hosting.Player>();
            for (JsonValue row : rawPlayers.get("players").items()) {
                String name = row.get("name").asString(null);
                if (name == null || name.isEmpty()) continue;
                players.add(new Hosting.Player(SafeText.clean(name, 32), row.get("ping").asInt(-1)));
            }
        }
        return new Hosting.Live(server, stats, players);
    }

    static Hosting.Stats stats(JsonValue raw) {
        return new Hosting.Stats(raw.get("running").asBoolean(false), raw.get("memoryUsedMb").asInt(0), raw.get("memoryLimitMb").asInt(0), raw.get("cpuPercent").asDouble(0.0), raw.get("cpuCores").asDouble(0.0), raw.get("diskUsedMb").asInt(0), raw.get("diskLimitMb").asInt(0));
    }

    public static List<String> logLines(String body) {
        ArrayList<String> out = new ArrayList<String>();
        for (JsonValue line : Json.parse(body).get("lines").items()) {
            String text = line.asString(null);
            if (text == null) continue;
            out.add(text);
        }
        return out;
    }

    public static List<Hosting.Backup> backups(String body) {
        ArrayList<Hosting.Backup> out = new ArrayList<Hosting.Backup>();
        for (JsonValue row : Json.parse(body).items()) {
            String id = row.get("id").asString(null);
            if (id == null) continue;
            out.add(new Hosting.Backup(id, row.get("kind").asString(""), Math.max(0, row.get("sizeMb").asInt(0)), row.get("status").asString(""), HostingCodec.instant(row.get("createdAt").asString(null)), row.get("locked").asBoolean(false)));
        }
        return Collections.unmodifiableList(out);
    }

    static long instant(String iso) {
        if (iso == null || iso.isEmpty()) {
            return 0L;
        }
        try {
            return Instant.parse(iso).toEpochMilli();
        }
        catch (RuntimeException unreadable) {
            return 0L;
        }
    }

    private static String clean(String raw, int max) {
        return SafeText.clean(raw, max);
    }

    private static String cleanOrNull(String raw) {
        if (raw == null) {
            return null;
        }
        String text = SafeText.clean(raw, 300);
        return text.isEmpty() ? null : text;
    }
}

