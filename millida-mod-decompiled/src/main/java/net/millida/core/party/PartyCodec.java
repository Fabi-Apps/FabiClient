/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.party;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.party.PartyLook;
import net.millida.core.text.SafeText;

public final class PartyCodec {
    static final int MAX_MEMBERS = 16;
    static final int MAX_INVITES = 20;
    static final int MAX_SHARES = 16;
    public static final int MAX_ITEMS = 46;
    public static final int MAX_MARKS = 32;
    static final int MAX_NICK = 32;
    static final int MAX_TITLE = 48;
    static final int MAX_SERVER = 96;
    static final int MAX_ITEM_NAME = 64;
    static final int MAX_MARK_NAME = 32;
    static final int MAX_RESOURCE = 96;
    static final int MAX_DIMENSION = 64;
    static final int MAX_COUNT = 127;
    static final double COORD_LIMIT = 3.0E7;
    static final double MAX_HEALTH = 2048.0;
    static final int MAX_FOOD = 20;
    public static final int MAX_COOLDOWNS = 8;
    static final double MAX_COOLDOWN_SECONDS = 3600.0;
    static final int MAX_CODE = 32;
    private static final Pattern CODE = Pattern.compile("[A-Za-z0-9-]{4,32}");
    public static final int HOTBAR_FIRST = 0;
    public static final int STORAGE_FIRST = 9;
    public static final int ARMOR_FIRST = 36;
    public static final int OFFHAND = 40;
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final Pattern MARK_ID = Pattern.compile("[A-Za-z0-9_-]{1,40}");
    private static final Pattern RESOURCE = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");

    private PartyCodec() {
    }

    public static State state(String body) {
        JsonValue root;
        JsonValue jsonValue = root = body == null ? JsonValue.NULL : Json.parse(body);
        if (!root.isObject() || !root.keys().contains("party")) {
            return null;
        }
        String me = root.get("me").asString(null);
        return new State(PartyCodec.id(me) ? me : null, PartyCodec.party(root.get("party")), PartyCodec.invites(root.get("invites")));
    }

    static Party party(JsonValue raw) {
        String partyId;
        String string = partyId = raw.isObject() ? raw.get("id").asString(null) : null;
        if (!PartyCodec.id(partyId) || !raw.get("members").isArray()) {
            return null;
        }
        String leader = raw.get("leaderId").asString(null);
        ArrayList<Member> members = new ArrayList<Member>();
        HashSet<String> seen = new HashSet<String>();
        for (JsonValue each : raw.get("members").items()) {
            if (members.size() >= 16) break;
            String user = each.get("userId").asString(null);
            if (!PartyCodec.id(user) || !seen.add(user)) continue;
            boolean isLeader = user.equals(leader) || "leader".equals(each.get("role").asString(null));
            members.add(new Member(user, PartyCodec.text(each.get("nickname").asString(null), 32, user), isLeader));
        }
        return new Party(partyId, PartyCodec.id(leader) ? leader : null, Collections.unmodifiableList(members), PartyLook.of(raw));
    }

    static List<Invite> invites(JsonValue list) {
        if (!list.isArray()) {
            return Collections.emptyList();
        }
        ArrayList<Invite> out = new ArrayList<Invite>();
        for (JsonValue raw : list.items()) {
            if (out.size() >= 20) break;
            String inviteId = raw.get("id").asString(null);
            JsonValue from = raw.get("from");
            String fromId = from.get("userId").asString(null);
            if (!PartyCodec.id(inviteId) || !PartyCodec.id(fromId)) continue;
            String title = SafeText.clean(raw.get("title").asString(null), 48);
            out.add(new Invite(inviteId, fromId, PartyCodec.text(from.get("nickname").asString(null), 32, fromId), PartyCodec.bounded(raw.get("size"), 0, 16), PartyCodec.bounded(raw.get("capacity"), 0, 16), title.isEmpty() ? null : title));
        }
        return Collections.unmodifiableList(out);
    }

    public static List<Share> shares(String body) {
        JsonValue list;
        JsonValue jsonValue = list = body == null ? JsonValue.NULL : Json.parse(body).get("shares");
        if (!list.isArray()) {
            return null;
        }
        ArrayList<Share> out = new ArrayList<Share>();
        for (JsonValue raw : list.items()) {
            if (out.size() >= 16) break;
            Share share = PartyCodec.share(raw);
            if (share == null) continue;
            out.add(share);
        }
        return Collections.unmodifiableList(out);
    }

    public static Share share(JsonValue raw) {
        if (raw == null || !raw.isObject()) {
            return null;
        }
        String from = raw.get("from").asString(null);
        String dimension = PartyCodec.dimension(raw.get("dimension").asString(null));
        JsonValue pos = raw.get("pos");
        double x = PartyCodec.coordinate(pos.get("x"));
        double y = PartyCodec.coordinate(pos.get("y"));
        double z = PartyCodec.coordinate(pos.get("z"));
        if (!PartyCodec.id(from) || dimension == null || Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z)) {
            return null;
        }
        String server = SafeText.clean(raw.get("server").asString(null), 96);
        double at = raw.get("at").asDouble(0.0);
        return new Share(from, PartyCodec.finite(at) && at > 0.0 ? (long)at : 0L, server.isEmpty() ? null : server, dimension, x, y, z, (float)PartyCodec.amount(raw.get("health"), 2048.0), (float)PartyCodec.amount(raw.get("maxHealth"), 2048.0), raw.get("food").isNumber() ? PartyCodec.bounded(raw.get("food"), -1, 20) : -1, raw.get("inventory").isArray() ? PartyCodec.items(raw.get("inventory")) : null, raw.get("marks").isArray() ? PartyCodec.marks(raw.get("marks")) : null, raw.get("cooldowns").isObject() ? PartyCodec.cooldowns(raw.get("cooldowns")) : null);
    }

    static Map<String, Long> cooldowns(JsonValue raw) {
        LinkedHashMap<String, Long> out = new LinkedHashMap<String, Long>();
        for (String key : raw.keys()) {
            double seconds;
            if (out.size() >= 8) break;
            JsonValue left = raw.get(key);
            double d = seconds = left.isNumber() ? left.asDouble(-1.0) : -1.0;
            if (!PartyCodec.resource(key, 96) || !PartyCodec.finite(seconds) || !(seconds >= 0.0) || !(seconds <= 3600.0)) continue;
            out.put(key, Math.round(seconds * 1000.0));
        }
        return Collections.unmodifiableMap(out);
    }

    public static String cooldownsJson(Map<String, Long> left) {
        StringBuilder out = new StringBuilder("{");
        int written = 0;
        for (Map.Entry<String, Long> each : left.entrySet()) {
            Long millis = each.getValue();
            if (written >= 8 || millis == null || millis < 0L || !PartyCodec.resource(each.getKey(), 96)) continue;
            double seconds = Math.min(3600.0, (double)millis.longValue() / 1000.0);
            out.append(written++ == 0 ? "" : ",").append('\"').append(Json.escape(each.getKey())).append("\":").append(String.format(Locale.ROOT, "%.1f", seconds));
        }
        return out.append('}').toString();
    }

    public static String codeOf(String body) {
        String code = body == null ? null : Json.parse(body).get("code").asString(null);
        return code != null && CODE.matcher(code).matches() ? code : null;
    }

    public static String joinBody(String code) {
        return "{\"code\":\"" + Json.escape(SafeText.clean(code, 32)) + "\"}";
    }

    public static boolean code(String value) {
        return value != null && CODE.matcher(value.trim()).matches();
    }

    public static String gone(JsonValue raw) {
        String from = raw == null ? null : raw.get("from").asString(null);
        return PartyCodec.id(from) ? from : null;
    }

    static List<Item> items(JsonValue list) {
        ArrayList<Item> out = new ArrayList<Item>();
        HashSet<Integer> slots = new HashSet<Integer>();
        for (JsonValue raw : list.items()) {
            if (out.size() >= 46) break;
            JsonValue slot = raw.get("slot");
            String itemId = raw.get("id").asString(null);
            JsonValue count = raw.get("count");
            if (!PartyCodec.whole(slot, 0, 45) || !PartyCodec.resource(itemId, 96) || !PartyCodec.whole(count, 1, 127) || !slots.add(slot.asInt(0))) continue;
            JsonValue damage = raw.get("damage");
            double wear = damage.isNumber() && PartyCodec.finite(damage.asDouble(0.0)) ? damage.asDouble(0.0) : -1.0;
            out.add(new Item(slot.asInt(0), itemId, count.asInt(1), SafeText.clean(raw.get("name").asString(null), 64), raw.get("enchanted").isBoolean() && raw.get("enchanted").asBoolean(false), wear >= 0.0 && wear <= 1.0 ? wear : -1.0));
        }
        return Collections.unmodifiableList(out);
    }

    static List<Mark> marks(JsonValue list) {
        ArrayList<Mark> out = new ArrayList<Mark>();
        HashSet<String> ids = new HashSet<String>();
        for (JsonValue raw : list.items()) {
            if (out.size() >= 32) break;
            String markId = raw.get("id").asString(null);
            String name = SafeText.clean(raw.get("name").asString(null), 32);
            String dimension = PartyCodec.dimension(raw.get("dimension").asString(null));
            double x = PartyCodec.coordinate(raw.get("x"));
            double y = PartyCodec.coordinate(raw.get("y"));
            double z = PartyCodec.coordinate(raw.get("z"));
            JsonValue color = raw.get("color");
            if (markId == null || !MARK_ID.matcher(markId).matches() || name.isEmpty() || dimension == null || Double.isNaN(x) || Double.isNaN(y) || Double.isNaN(z) || !PartyCodec.whole(color, 0, 0xFFFFFF) || !ids.add(markId)) continue;
            out.add(new Mark(markId, name, x, y, z, color.asInt(0), dimension));
        }
        return Collections.unmodifiableList(out);
    }

    public static String shareBody(String server, String dimension, double x, double y, double z, float health, float maxHealth, int food, String inventory, String marks) {
        return PartyCodec.shareBody(server, dimension, x, y, z, health, maxHealth, food, inventory, marks, null);
    }

    public static String shareBody(String server, String dimension, double x, double y, double z, float health, float maxHealth, int food, String inventory, String marks, String cooldowns) {
        String place = SafeText.clean(server, 96);
        StringBuilder out = new StringBuilder(256);
        out.append("{\"server\":").append(place.isEmpty() ? "null" : "\"" + Json.escape(place) + "\"");
        out.append(",\"dimension\":\"").append(Json.escape(dimension)).append('\"');
        out.append(",\"pos\":{\"x\":").append(PartyCodec.number(x)).append(",\"y\":").append(PartyCodec.number(y)).append(",\"z\":").append(PartyCodec.number(z)).append('}');
        if (health >= 0.0f && (double)health <= 2048.0) {
            out.append(",\"health\":").append(PartyCodec.number(health));
        }
        if (maxHealth > 0.0f && (double)maxHealth <= 2048.0) {
            out.append(",\"maxHealth\":").append(PartyCodec.number(maxHealth));
        }
        if (food >= 0 && food <= 20) {
            out.append(",\"food\":").append(food);
        }
        if (inventory != null) {
            out.append(",\"inventory\":").append(inventory);
        }
        if (marks != null) {
            out.append(",\"marks\":").append(marks);
        }
        if (cooldowns != null) {
            out.append(",\"cooldowns\":").append(cooldowns);
        }
        return out.append('}').toString();
    }

    public static String itemsJson(List<Item> items) {
        StringBuilder out = new StringBuilder("[");
        int written = 0;
        for (Item item : items) {
            if (written >= 46 || item.slot < 0 || item.slot >= 46 || !PartyCodec.resource(item.id, 96) || item.count < 1) continue;
            out.append(written++ == 0 ? "" : ",").append("{\"slot\":").append(item.slot).append(",\"id\":\"").append(Json.escape(item.id)).append("\",\"count\":").append(Math.min(127, item.count));
            String name = SafeText.clean(item.name, 64);
            if (!name.isEmpty()) {
                out.append(",\"name\":\"").append(Json.escape(name)).append('\"');
            }
            if (item.enchanted) {
                out.append(",\"enchanted\":true");
            }
            if (item.damage >= 0.0 && item.damage <= 1.0) {
                out.append(",\"damage\":").append(String.format(Locale.ROOT, "%.3f", item.damage));
            }
            out.append('}');
        }
        return out.append(']').toString();
    }

    public static String marksJson(List<Mark> marks) {
        StringBuilder out = new StringBuilder("[");
        int written = 0;
        for (Mark mark : marks) {
            String name = SafeText.clean(mark.name, 32);
            if (written >= 32 || mark.id == null || !MARK_ID.matcher(mark.id).matches() || name.isEmpty() || PartyCodec.dimension(mark.dimension) == null || Double.isNaN(PartyCodec.coordinate(mark.x)) || Double.isNaN(PartyCodec.coordinate(mark.y)) || Double.isNaN(PartyCodec.coordinate(mark.z))) continue;
            out.append(written++ == 0 ? "" : ",").append("{\"id\":\"").append(mark.id).append("\",\"name\":\"").append(Json.escape(name)).append("\",\"x\":").append(PartyCodec.number(mark.x)).append(",\"y\":").append(PartyCodec.number(mark.y)).append(",\"z\":").append(PartyCodec.number(mark.z)).append(",\"color\":").append(mark.color & 0xFFFFFF).append(",\"dimension\":\"").append(mark.dimension).append("\"}");
        }
        return out.append(']').toString();
    }

    public static String userIdBody(String userId) {
        return "{\"userId\":\"" + Json.escape(userId) + "\"}";
    }

    public static String resourceOf(String gameId) {
        if (gameId == null || gameId.isEmpty()) {
            return null;
        }
        String id = gameId.toLowerCase(Locale.ROOT);
        if (id.indexOf(58) < 0) {
            int dot = id.indexOf(46);
            id = dot > 0 ? id.substring(0, dot) + ":" + id.substring(dot + 1) : "minecraft:" + id;
        }
        return PartyCodec.resource(id, 96) ? id : null;
    }

    public static String gameIdOf(String resource) {
        if (resource == null) {
            return "";
        }
        return resource.startsWith("minecraft:") ? resource.substring("minecraft:".length()) : resource.replace(':', '.');
    }

    public static boolean id(String value) {
        return value != null && ID.matcher(value).matches();
    }

    static String dimension(String raw) {
        return PartyCodec.resource(raw, 64) ? raw : null;
    }

    static boolean resource(String raw, int max) {
        return raw != null && raw.length() <= max && RESOURCE.matcher(raw).matches();
    }

    private static double coordinate(JsonValue raw) {
        return raw.isNumber() ? PartyCodec.coordinate(raw.asDouble(Double.NaN)) : Double.NaN;
    }

    private static double coordinate(double value) {
        return PartyCodec.finite(value) && Math.abs(value) <= 3.0E7 ? value : Double.NaN;
    }

    private static double amount(JsonValue raw, double max) {
        double value = raw.isNumber() ? raw.asDouble(-1.0) : -1.0;
        return PartyCodec.finite(value) && value >= 0.0 && value <= max ? value : -1.0;
    }

    private static boolean whole(JsonValue raw, int min, int max) {
        if (!raw.isNumber()) {
            return false;
        }
        double value = raw.asDouble(Double.NaN);
        return PartyCodec.finite(value) && value == Math.rint(value) && value >= (double)min && value <= (double)max;
    }

    private static int bounded(JsonValue raw, int min, int max) {
        double value = raw.isNumber() ? raw.asDouble(min) : (double)min;
        return PartyCodec.finite(value) ? (int)Math.max((double)min, Math.min((double)max, value)) : min;
    }

    private static boolean finite(double value) {
        return !Double.isNaN(value) && !Double.isInfinite(value);
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    private static String text(String raw, int max, String fallback) {
        String clean = SafeText.clean(raw, max);
        return clean.isEmpty() ? fallback : clean;
    }

    public static final class State {
        public final String me;
        public final Party party;
        public final List<Invite> invites;

        State(String me, Party party, List<Invite> invites) {
            this.me = me;
            this.party = party;
            this.invites = invites;
        }
    }

    public static final class Party {
        public final String id;
        public final String leaderId;
        public final List<Member> members;
        public final PartyLook look;

        Party(String id, String leaderId, List<Member> members) {
            this(id, leaderId, members, null);
        }

        Party(String id, String leaderId, List<Member> members, PartyLook look) {
            this.id = id;
            this.leaderId = leaderId;
            this.members = members;
            this.look = look;
        }

        public Member member(String userId) {
            for (Member each : this.members) {
                if (!each.userId.equals(userId)) continue;
                return each;
            }
            return null;
        }
    }

    public static final class Member {
        public final String userId;
        public final String nickname;
        public final boolean leader;

        Member(String userId, String nickname, boolean leader) {
            this.userId = userId;
            this.nickname = nickname;
            this.leader = leader;
        }
    }

    public static final class Invite {
        public final String id;
        public final String fromId;
        public final String fromNick;
        public final int size;
        public final int capacity;
        public final String title;

        Invite(String id, String fromId, String fromNick, int size, int capacity, String title) {
            this.id = id;
            this.fromId = fromId;
            this.fromNick = fromNick;
            this.size = size;
            this.capacity = capacity;
            this.title = title;
        }
    }

    public static final class Share {
        public final String from;
        public final long at;
        public final String server;
        public final String dimension;
        public final double x;
        public final double y;
        public final double z;
        public final float health;
        public final float maxHealth;
        public final int food;
        public final List<Item> inventory;
        public final List<Mark> marks;
        public final Map<String, Long> cooldowns;

        Share(String from, long at, String server, String dimension, double x, double y, double z, float health, float maxHealth, int food, List<Item> inventory, List<Mark> marks) {
            this(from, at, server, dimension, x, y, z, health, maxHealth, food, inventory, marks, null);
        }

        Share(String from, long at, String server, String dimension, double x, double y, double z, float health, float maxHealth, int food, List<Item> inventory, List<Mark> marks, Map<String, Long> cooldowns) {
            this.from = from;
            this.at = at;
            this.server = server;
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.health = health;
            this.maxHealth = maxHealth;
            this.food = food;
            this.inventory = inventory;
            this.marks = marks;
            this.cooldowns = cooldowns;
        }

        Share over(Share before) {
            if (before == null || this.inventory != null && this.marks != null && this.cooldowns != null) {
                return this;
            }
            return new Share(this.from, this.at, this.server, this.dimension, this.x, this.y, this.z, this.health, this.maxHealth, this.food, this.inventory != null ? this.inventory : before.inventory, this.marks != null ? this.marks : before.marks, this.cooldowns != null ? this.cooldowns : before.cooldowns);
        }

        public List<Item> items() {
            return this.inventory == null ? Collections.emptyList() : this.inventory;
        }

        public List<Mark> markList() {
            return this.marks == null ? Collections.emptyList() : this.marks;
        }
    }

    public static final class Item {
        public final int slot;
        public final String id;
        public final int count;
        public final String name;
        public final boolean enchanted;
        public final double damage;

        public Item(int slot, String id, int count, String name, boolean enchanted, double damage) {
            this.slot = slot;
            this.id = id;
            this.count = count;
            this.name = name == null ? "" : name;
            this.enchanted = enchanted;
            this.damage = damage;
        }
    }

    public static final class Mark {
        public final String id;
        public final String name;
        public final double x;
        public final double y;
        public final double z;
        public final int color;
        public final String dimension;

        public Mark(String id, String name, double x, double y, double z, int color, String dimension) {
            this.id = id;
            this.name = name;
            this.x = x;
            this.y = y;
            this.z = z;
            this.color = color & 0xFFFFFF;
            this.dimension = dimension;
        }
    }
}

