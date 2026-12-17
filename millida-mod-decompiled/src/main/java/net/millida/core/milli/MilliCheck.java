/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.KeyBinding;
import net.millida.core.json.JsonValue;
import net.millida.core.milli.MilliBook;
import net.millida.core.milli.MilliChange;
import net.millida.core.text.SafeText;

public final class MilliCheck {
    public static final int MAX_CHANGES = 24;
    static final int MAX_LABEL = 80;
    static final int MAX_NAME = 32;
    static final int MAX_NICK = 16;
    static final int TIMER_MAX = 86400;
    static final int CLIP_MIN = 5;
    static final int CLIP_MAX = 120;
    static final double COORD_LIMIT = 3.0E7;

    private MilliCheck() {
    }

    public static Result check(JsonValue changes, MilliBook book) {
        ArrayList<MilliChange> accepted = new ArrayList<MilliChange>();
        ArrayList<String> dropped = new ArrayList<String>();
        if (!changes.isArray()) {
            if (!changes.isNull()) {
                dropped.add("changes is not a list");
            }
            return new Result(accepted, dropped);
        }
        HashSet<String> targets = new HashSet<String>();
        int index = 0;
        for (JsonValue raw : changes.items()) {
            String why;
            ++index;
            if (accepted.size() >= 24) {
                dropped.add("#" + index + ": more than " + 24 + " changes");
                continue;
            }
            MilliChange change = null;
            try {
                Object made = MilliCheck.one(raw, book);
                if (made instanceof MilliChange) {
                    change = (MilliChange)made;
                    why = null;
                } else {
                    why = (String)made;
                }
            }
            catch (RuntimeException broken) {
                why = "unreadable: " + broken.getClass().getSimpleName();
            }
            if (change != null && !targets.add(change.target())) {
                why = "second change of " + change.target();
                change = null;
            }
            if (change == null) {
                dropped.add("#" + index + ": " + why);
                continue;
            }
            accepted.add(change);
        }
        MilliCheck.dropConflicts(accepted, dropped, book);
        return new Result(accepted, dropped);
    }

    private static Object one(JsonValue raw, MilliBook book) {
        if (!raw.isObject()) {
            return "not an object";
        }
        String type = raw.get("t").asString("");
        if ("mod".equals(type)) {
            String id = raw.get("id").asString(null);
            if (id == null || !book.module(id)) {
                return "unknown module " + id;
            }
            if (!raw.get("to").isBoolean()) {
                return "mod " + id + ": to is not a boolean";
            }
            return MilliChange.module(id, raw.get("to").asBoolean(false));
        }
        if ("opt".equals(type)) {
            return MilliCheck.option(raw, book);
        }
        if ("bind".equals(type)) {
            String id = raw.get("id").asString(null);
            if (id == null || !book.module(id) || !book.bindable(id)) {
                return "no key for module " + id;
            }
            if (!book.glfw()) {
                return "bind " + id + ": keys of this game are not GLFW";
            }
            String key = MilliCheck.key(raw.get("to"));
            if (key == null) {
                return "bind " + id + ": bad key " + raw.get("to").toJson();
            }
            return MilliChange.bind(id, key);
        }
        if ("act".equals(type)) {
            return MilliCheck.act(raw, book);
        }
        return "unknown type " + type;
    }

    private static Object option(JsonValue raw, MilliBook book) {
        String id = raw.get("id").asString(null);
        String name = raw.get("opt").asString(null);
        if (id == null || name == null || !book.module(id)) {
            return "unknown module " + id;
        }
        HudOption option = book.option(id, name);
        if (option == null) {
            return "unknown setting " + id + "/" + name;
        }
        JsonValue to = raw.get("to");
        Object value = MilliCheck.value(option, to, book);
        if (value == null) {
            return "setting " + id + "/" + name + ": " + to.toJson() + " does not fit";
        }
        if (book.locked(id, option, value)) {
            return "setting " + id + "/" + name + ": " + value + " needs PLUS";
        }
        return MilliChange.option(id, name, value);
    }

    static Object value(HudOption option, JsonValue to, MilliBook book) {
        if (option instanceof HudOption.Toggle) {
            return to.isBoolean() ? Boolean.valueOf(to.asBoolean(false)) : null;
        }
        if (option instanceof HudOption.Range) {
            HudOption.Range range = (HudOption.Range)option;
            if (!to.isNumber()) {
                return null;
            }
            double number = to.asDouble(Double.NaN);
            if (number != Math.rint(number)) {
                return null;
            }
            long whole = (long)number;
            if (whole < (long)range.min || whole > (long)range.max || (whole - (long)range.min) % (long)range.step != 0L) {
                return null;
            }
            return (int)whole;
        }
        if (option instanceof HudOption.Choice) {
            String chosen = to.asString(null);
            return chosen != null && to.isString() && ((HudOption.Choice)option).values.contains(chosen) ? chosen : null;
        }
        if (option instanceof HudOption.Color) {
            return MilliCheck.colour(to);
        }
        if (option instanceof HudOption.Key) {
            return book.glfw() ? MilliCheck.key(to) : null;
        }
        return null;
    }

    static Integer colour(JsonValue to) {
        String text;
        String string = text = to.isString() ? to.asString("") : "";
        if (!text.matches("#[0-9A-Fa-f]{8}")) {
            return null;
        }
        return (int)Long.parseLong(text.substring(1), 16);
    }

    static String key(JsonValue to) {
        if (!to.isString()) {
            return null;
        }
        String text = to.asString("");
        if (text.isEmpty()) {
            return "";
        }
        if (!text.matches("glfw:[0-9]{1,3}")) {
            return null;
        }
        int code = KeyBinding.code(text);
        return code >= 32 && code <= 348 ? text : null;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private static Object act(JsonValue raw, MilliBook book) {
        String kind = raw.get("kind").asString("");
        JsonValue args = raw.get("args");
        if (!args.isObject() && !args.isNull()) {
            return "act " + kind + ": args is not an object";
        }
        String label = SafeText.clean(raw.get("label").asString(""), 80);
        LinkedHashMap<String, Object> out = new LinkedHashMap<String, Object>();
        if ("mark".equals(kind)) {
            boolean any;
            String name = SafeText.clean(args.get("name").asString(""), 32);
            if (name.isEmpty()) {
                return "mark without a name";
            }
            out.put("name", name);
            boolean bl = any = args.has("x") || args.has("y") || args.has("z");
            if (any) {
                for (String axis : new String[]{"x", "y", "z"}) {
                    JsonValue v = args.get(axis);
                    double d = v.asDouble(Double.NaN);
                    if (!v.isNumber() || Double.isNaN(d) || Double.isInfinite(d) || Math.abs(d) > 3.0E7) {
                        return "mark: bad " + axis;
                    }
                    out.put(axis, d);
                }
            }
            if (book.inWorld()) return MilliChange.act(kind, out, label);
            return "mark outside a world";
        }
        if ("timer".equals(kind)) {
            Integer sec = MilliCheck.whole(args.get("sec"), 1, 86400);
            if (sec == null) {
                return "timer: bad sec";
            }
            out.put("sec", sec);
            String name = SafeText.clean(args.get("name").asString(""), 32);
            if (name.isEmpty()) return MilliChange.act(kind, out, label);
            out.put("name", name);
            return MilliChange.act(kind, out, label);
        } else if ("clip".equals(kind)) {
            Integer sec = MilliCheck.whole(args.get("sec"), 5, 120);
            if (sec == null) {
                return "clip: bad sec";
            }
            if (!book.canClip()) {
                return "clip: nothing is being recorded";
            }
            out.put("sec", sec);
            return MilliChange.act(kind, out, label);
        } else {
            if (!"party".equals(kind)) return "unknown action " + kind;
            String action = args.get("action").asString("");
            if ("invite".equals(action)) {
                String nick = args.get("nick").asString("");
                if (!nick.matches("[A-Za-z0-9_]{1,16}")) {
                    return "party invite: bad nick";
                }
                String userId = book.friend(nick);
                if (userId == null) {
                    return "party invite: " + nick + " is not a friend";
                }
                out.put("action", action);
                out.put("nick", nick);
                out.put("user", userId);
                return MilliChange.act(kind, out, label);
            } else {
                if (!"leave".equals(action)) return "party: unknown action " + action;
                if (!book.inParty()) {
                    return "party leave outside a party";
                }
                out.put("action", action);
            }
        }
        return MilliChange.act(kind, out, label);
    }

    private static Integer whole(JsonValue v, int min, int max) {
        if (!v.isNumber()) {
            return null;
        }
        double d = v.asDouble(Double.NaN);
        if (d != Math.rint(d) || d < (double)min || d > (double)max) {
            return null;
        }
        return (int)d;
    }

    private static void dropConflicts(List<MilliChange> accepted, List<String> dropped, MilliBook book) {
        boolean again = true;
        block0: while (again) {
            again = false;
            HashMap<String, String> plan = new HashMap<String, String>(book.binds());
            for (MilliChange change : accepted) {
                if (change.type != MilliChange.Type.BIND) continue;
                plan.put(change.id, (String)change.to);
            }
            for (int i = 0; i < accepted.size(); ++i) {
                String key;
                MilliChange change;
                change = accepted.get(i);
                String string = change.type == MilliChange.Type.BIND ? (String)change.to : (key = change.type == MilliChange.Type.OPT && change.to instanceof String && book.option(change.id, change.option) instanceof HudOption.Key ? (String)change.to : null);
                if (key == null || key.isEmpty()) continue;
                String why = book.reserved(key);
                if (why == null) {
                    for (Map.Entry other : plan.entrySet()) {
                        if (((String)other.getKey()).equals(change.id) || !key.equals(other.getValue())) continue;
                        why = "taken by " + (String)other.getKey();
                        break;
                    }
                }
                if (why == null) continue;
                dropped.add(change.target() + ": " + key + " " + why);
                accepted.remove(i);
                again = true;
                continue block0;
            }
        }
    }

    public static final class Result {
        public final List<MilliChange> accepted;
        public final List<String> dropped;

        Result(List<MilliChange> accepted, List<String> dropped) {
            this.accepted = Collections.unmodifiableList(accepted);
            this.dropped = Collections.unmodifiableList(dropped);
        }
    }
}

