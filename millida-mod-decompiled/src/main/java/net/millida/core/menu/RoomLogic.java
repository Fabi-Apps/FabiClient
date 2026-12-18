/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.menu.Room;
import net.millida.core.menu.RoomCheck;

final class RoomLogic {
    static final int PING_SHOWN = 110;
    static final int PING_BAD = 180;
    private static final Pattern CODE = Pattern.compile("^[A-Za-z0-9]{4,12}$");
    private static final Pattern TOKEN = Pattern.compile("^[A-Za-z0-9_-]{1,64}$");
    static final String MOCK = "{\"rooms\":[" + RoomLogic.room("r1", "Millida SMP", "smp.millida.net", 48, 100, "1.21.11", "millida", "ru", "msk", "vanilla", true, 0, 40, "") + "," + RoomLogic.room("r2", "\u041d\u043e\u0447\u043d\u043e\u0439 \u0440\u0435\u0439\u0434", "raid.millida.host", 7, 12, "1.21.11", "hosting", "ru", "msk", "catalog", true, 0, 25, "owner") + "," + RoomLogic.room("r3", "BedWars Arena", "bw.millida.host", 11, 16, "1.21.11", "hosting", "en", "fra", "vanilla", true, 0, 210, "") + "," + RoomLogic.room("r4", "Create Town", "create.millida.host", 3, 40, "1.20.1", "hosting", "uk", "ams", "catalog", true, 0, 60, "") + "," + RoomLogic.room("r5", "\u0421\u0432\u043e\u0438 \u043c\u043e\u0434\u044b", "own.millida.host", 2, 10, "1.21.11", "hosting", "ru", "msk", "custom", false, 4, 130, "mod") + "," + RoomLogic.room("r6", "Skyblock Pals", "sky.millida.host", 12, 12, "1.21.11", "hosting", "de", "fra", "vanilla", true, 0, 45, "") + ",{\"id\":\"r7\",\"name\":\"\u0417\u0430\u043a\u0440\u044b\u0442\u0430\u044f\",\"private\":true,\"source\":\"hosting\",\"online\":4,\"max\":8,\"version\":\"1.21.11\",\"lang\":\"ru\",\"region\":\"msk\",\"pack\":{\"type\":\"vanilla\",\"verified\":true}}],\"total\":7}";
    static final String MOCK_PLAYERS = "{\"me\":\"owner\",\"players\":[{\"name\":\"Alex\",\"role\":\"owner\",\"minutes\":84},{\"name\":\"Steve\",\"role\":\"mod\",\"minutes\":51},{\"name\":\"Creeper_Fan\",\"minutes\":32},{\"name\":\"Notch2\",\"minutes\":12},{\"name\":\"Herobrine\",\"minutes\":3}]}";

    private RoomLogic() {
    }

    private static String room(String id, String name, String address, int online, int max, String version, String source, String lang, String region, String pack, boolean verified, int unknown, int ping, String role) {
        return "{\"id\":\"" + id + "\",\"name\":\"" + name + "\",\"address\":\"" + address + "\",\"online\":" + online + ",\"max\":" + max + ",\"version\":\"" + version + "\",\"source\":\"" + source + "\",\"lang\":\"" + lang + "\",\"region\":\"" + region + "\",\"pack\":{\"type\":\"" + pack + "\",\"verified\":" + verified + ",\"name\":\"\"},\"unknownMods\":" + unknown + ",\"onlineMode\":true,\"private\":false,\"reserved\":" + (id.equals("r1") ? 1 : 0) + ",\"full\":" + id.equals("r6") + ",\"ping\":" + ping + ",\"myRole\":\"" + role + "\"}";
    }

    static void extras(Room room, JsonValue item) {
        JsonValue pack = item.get("pack");
        room.source = item.get("source").asString("");
        room.code = item.get("code").asString(room.id);
        room.region = item.get("region").asString("").toLowerCase(Locale.ROOT);
        room.packType = pack.get("type").asString(room.modded ? "custom" : "vanilla");
        room.packName = pack.get("name").asString("");
        room.packVerified = !"custom".equals(room.packType) || pack.get("verified").asBoolean(false);
        room.unknownMods = Math.max(0, item.get("unknownMods").asInt(0));
        room.onlineMode = item.get("onlineMode").asBoolean(false);
        room.reserved = Math.max(0, item.get("reserved").asInt(0));
        room.fullFlag = item.get("full").asBoolean(false);
        room.ping = item.has("ping") ? item.get("ping").asInt(-1) : -1;
        String role = item.get("myRole").asString(item.get("role").asString(""));
        room.role = "owner".equals(role) || "mod".equals(role) ? role : "";
    }

    static int pingBars(int ms) {
        if (ms < 110) {
            return 0;
        }
        return ms < 180 ? 2 : 1;
    }

    static String modeKey(Room room) {
        if (room.mode.toLowerCase(Locale.ROOT).contains("minigame")) {
            return "menu23.rooms.minigame";
        }
        if (!(room.modded || "custom".equals(room.packType) || "catalog".equals(room.packType))) {
            return "menu23.rooms.vanilla";
        }
        return "custom".equals(room.packType) ? "menu23.rooms.ownpack" : "menu23.rooms.modded";
    }

    static List<String> languages(List<Room> rooms) {
        LinkedHashSet<String> out = new LinkedHashSet<String>();
        for (Room room : rooms) {
            String lang = RoomLogic.base(room.language);
            if (lang.isEmpty()) continue;
            out.add(lang);
        }
        return new ArrayList<String>(out);
    }

    static String base(String lang) {
        String clean = lang == null ? "" : lang.toLowerCase(Locale.ROOT);
        int dash = clean.indexOf(45);
        return dash > 0 ? clean.substring(0, dash) : clean;
    }

    static List<Room> filter(List<Room> rooms, String lang) {
        ArrayList<Room> out = new ArrayList<Room>();
        for (Room room : rooms) {
            if (!lang.isEmpty() && !room.language.isEmpty() && !RoomLogic.base(room.language).equals(lang)) continue;
            out.add(room);
        }
        return out;
    }

    static Room quick(List<Room> rooms, String lang) {
        Room best = null;
        for (Room room : rooms) {
            if (room.locked || room.full() || room.risky() || room.size <= 0 || !room.language.isEmpty() && !RoomLogic.base(room.language).equals(lang) || best != null && room.size <= best.size) continue;
            best = room;
        }
        return best;
    }

    static boolean needsLicense(Room room, boolean licensed) {
        return room.onlineMode && !licensed;
    }

    static boolean wrongVersion(Room room, String gameVersion) {
        return !room.manageable() && room.otherVersion(gameVersion);
    }

    static String blocked(Room room, String gameVersion, boolean licensed) {
        return RoomLogic.needsLicense(room, licensed) ? "license" : (RoomLogic.wrongVersion(room, gameVersion) ? "version" : "");
    }

    static Room quickPick(List<Room> rooms, String gameVersion, Set<String> installed, String lang, boolean licensed) {
        ArrayList<Room> fitting = new ArrayList<Room>();
        for (Room each : rooms) {
            if (!RoomLogic.modsOk(each, installed) || !RoomLogic.fits(each, gameVersion, installed) || RoomLogic.needsLicense(each, licensed) || RoomLogic.wrongVersion(each, gameVersion)) continue;
            fitting.add(each);
        }
        return RoomLogic.quick(fitting, lang);
    }

    static boolean fits(Room room, String gameVersion, Set<String> installed) {
        if (room.manageable()) {
            return true;
        }
        if (RoomCheck.needed(room, gameVersion, installed)) {
            return false;
        }
        return !room.modded || !room.mods.isEmpty();
    }

    static boolean modsOk(Room room, Set<String> installed) {
        if (room.manageable()) {
            return true;
        }
        for (String[] mod : room.mods) {
            if (RoomCheck.has(installed, mod[0])) continue;
            return false;
        }
        return !room.modded || !room.mods.isEmpty();
    }

    static boolean validCode(String code) {
        return code != null && CODE.matcher(code).matches();
    }

    static boolean validToken(String value) {
        return value != null && TOKEN.matcher(value).matches();
    }

    static String roomLink(Room room) {
        return RoomLogic.validToken(room.code) ? "millida://room/" + room.code : null;
    }

    static String errorKey(String code) {
        if ("ROOM_BANNED".equals(code)) {
            return "menu23.rooms.err.banned";
        }
        if ("ROOM_FULL".equals(code) || "ROOM_QUEUE_FULL".equals(code)) {
            return "menu23.rooms.err.full";
        }
        if ("ROOM_OWNER_ONLY".equals(code)) {
            return "menu23.rooms.err.owner";
        }
        if ("ROOM_PLAYER_PROTECTED".equals(code)) {
            return "menu23.rooms.err.protected";
        }
        if ("ROOM_BAD_NICK".equals(code)) {
            return "menu23.rooms.err.nick";
        }
        if ("ROOM_NOT_FOUND".equals(code)) {
            return "menu23.rooms.err.code";
        }
        if ("ROOM_SERVER_NOT_RUNNING".equals(code)) {
            return "menu23.rooms.err.notrunning";
        }
        if ("PARTY_SHOWCASE_PAID_ONLY".equals(code)) {
            return "menu23.rooms.err.paidonly";
        }
        return "menu23.rooms.err.general";
    }

    static String errorCode(String body) {
        try {
            return Json.parse(body).get("code").asString("");
        }
        catch (RuntimeException unreadable) {
            return "";
        }
    }

    static List<Player> players(String body, String[] me) {
        ArrayList<Player> out = new ArrayList<Player>();
        try {
            JsonValue root = Json.parse(body);
            me[0] = "mod".equals(root.get("me").asString("")) ? "mod" : "owner";
            for (JsonValue item : root.get("players").items()) {
                String name = item.get("name").asString("");
                if (name.isEmpty() || name.length() > 32) continue;
                String role = item.get("myRole").asString(item.get("role").asString(""));
                out.add(new Player(name, "owner".equals(role) || "mod".equals(role) ? role : "", Math.max(0, item.get("minutes").asInt(0))));
            }
        }
        catch (RuntimeException unreadable) {
            out.clear();
        }
        return out;
    }

    static final class Player {
        final String name;
        final String role;
        final int minutes;

        Player(String name, String role, int minutes) {
            this.name = name;
            this.role = role;
            this.minutes = minutes;
        }
    }
}

