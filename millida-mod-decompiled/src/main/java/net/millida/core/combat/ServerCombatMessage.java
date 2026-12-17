/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.combat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Pattern;
import net.millida.core.combat.ServerEvents;
import net.millida.core.json.JsonValue;
import net.millida.core.text.SafeText;

public final class ServerCombatMessage {
    public static final int MAX_COMBAT_SECONDS = 3600;
    public static final int MAX_OPPONENT = 48;
    public static final int MAX_EVENTS = 16;
    public static final int MAX_ID = 64;
    public static final int MAX_NAME = 64;
    public static final int MAX_PLACE = 64;
    public static final int MAX_ICON = 96;
    public static final int MAX_JOIN = 256;
    public static final int MAX_STARTS_IN = 86400;
    private static final Pattern ID = Pattern.compile("[A-Za-z0-9_.:-]{1,64}");
    private static final Pattern ICON = Pattern.compile("(?:[a-z0-9_.-]{1,32}:)?[a-z0-9_/.-]{1,64}");
    public final boolean session;
    public final boolean hasCombat;
    public final int combatSeconds;
    public final String opponent;
    public final boolean hasEvents;
    public final List<ServerEvents.Event> events;

    private ServerCombatMessage(boolean session, boolean hasCombat, int combatSeconds, String opponent, boolean hasEvents, List<ServerEvents.Event> events) {
        this.session = session;
        this.hasCombat = hasCombat;
        this.combatSeconds = combatSeconds;
        this.opponent = opponent;
        this.hasEvents = hasEvents;
        this.events = events;
    }

    public static ServerCombatMessage parse(JsonValue root, long now) {
        if (root == null || !root.isObject()) {
            return new ServerCombatMessage(false, false, 0, "", false, Collections.emptyList());
        }
        boolean session = root.get("policy").isObject();
        JsonValue combat = root.get("combat");
        int seconds = combat.isObject() ? ServerCombatMessage.wholeNumber(combat.get("seconds"), 0, 3600) : -1;
        String opponent = seconds >= 0 ? ServerCombatMessage.text(combat.get("opponent"), 48) : null;
        boolean hasCombat = seconds >= 0;
        JsonValue list = root.get("events");
        List<ServerEvents.Event> events = list.isArray() ? ServerCombatMessage.events(list, now) : Collections.emptyList();
        return new ServerCombatMessage(session, hasCombat, hasCombat ? seconds : 0, opponent == null ? "" : opponent, list.isArray(), events);
    }

    private static List<ServerEvents.Event> events(JsonValue list, long now) {
        ArrayList<ServerEvents.Event> out = new ArrayList<ServerEvents.Event>();
        HashSet<String> ids = new HashSet<String>();
        List<JsonValue> items = list.items();
        for (int i = 0; i < items.size() && i < 16; ++i) {
            ServerEvents.Event event = ServerCombatMessage.event(items.get(i), now);
            if (event == null || !ids.add(event.id)) continue;
            out.add(event);
        }
        return Collections.unmodifiableList(out);
    }

    private static ServerEvents.Event event(JsonValue item, long now) {
        if (!item.isObject()) {
            return null;
        }
        String id = item.get("id").asString(null);
        if (id == null || !ID.matcher(id).matches()) {
            return null;
        }
        String name = ServerCombatMessage.text(item.get("name"), 64);
        String place = ServerCombatMessage.text(item.get("place"), 64);
        String icon = ServerCombatMessage.icon(item.get("icon"));
        String join = ServerCombatMessage.join(item.get("join"));
        int startsIn = ServerCombatMessage.wholeNumber(item.get("startsIn"), 0, 86400);
        if (name == null || name.isEmpty() || place == null || icon == null || join == null || startsIn < 0) {
            return null;
        }
        return new ServerEvents.Event(id, name, place, icon, now + (long)startsIn * 1000L, join);
    }

    private static int wholeNumber(JsonValue value, int min, int max) {
        if (!value.isNumber()) {
            return -1;
        }
        double number = value.asDouble(-1.0);
        if (Double.isNaN(number) || number < (double)min || number > (double)max || number != Math.floor(number)) {
            return -1;
        }
        return (int)number;
    }

    private static String text(JsonValue value, int max) {
        if (value.isNull()) {
            return "";
        }
        String raw = value.asString(null);
        if (raw == null || SafeText.length(raw) > max) {
            return null;
        }
        return SafeText.clean(raw, max);
    }

    private static String icon(JsonValue value) {
        if (value.isNull()) {
            return "";
        }
        String raw = value.asString(null);
        if (raw == null || raw.length() > 96) {
            return null;
        }
        if (raw.isEmpty()) {
            return "";
        }
        if (!ICON.matcher(raw).matches()) {
            return null;
        }
        return raw.indexOf(58) < 0 ? "minecraft:" + raw : raw;
    }

    private static String join(JsonValue value) {
        if (value.isNull()) {
            return "";
        }
        String raw = value.asString(null);
        if (raw == null) {
            return null;
        }
        if (raw.isEmpty()) {
            return "";
        }
        if (raw.length() > 256 || raw.length() < 2 || raw.charAt(0) != '/') {
            return null;
        }
        for (int i = 0; i < raw.length(); ++i) {
            char c = raw.charAt(i);
            if (c >= ' ' && c != '\u007f' && c != '\u00a7') continue;
            return null;
        }
        return raw;
    }
}

