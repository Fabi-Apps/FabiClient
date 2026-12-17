/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.quick;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.prefs.Preferences;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.i18n.Lang;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class Quick {
    static final int[] GLFW_ALT = new int[]{342, 346};
    static final int[] LWJGL_ALT = new int[]{56, 184};
    static final int GLFW_L = 76;
    static final int LWJGL_L = 38;
    static final int GLFW_P = 80;
    static final int LWJGL_P = 25;
    static final int MAX_RECENT = 6;
    static final int MAX_SETS = 9;
    private static volatile Control control;
    private static boolean flipHeld;
    private static boolean setsHeld;
    static Preferences node;

    private Quick() {
    }

    private static Preferences preferences() {
        try {
            return Preferences.userRoot().node("net/millida/quick");
        }
        catch (Error | RuntimeException unavailable) {
            return null;
        }
    }

    public static void control(Control value) {
        control = value;
    }

    public static Control control() {
        return control;
    }

    public static List<String> recentLanguages() {
        ArrayList<String> out = new ArrayList<String>();
        Control current = control;
        if (current != null && current.language() != null) {
            out.add(current.language());
        }
        String stored = node == null ? "" : node.get("languages", "");
        for (String code : stored.split(",")) {
            String clean = code.trim();
            if (clean.isEmpty() || out.contains(clean) || out.size() >= 6) continue;
            out.add(clean);
        }
        return out;
    }

    public static boolean switchLanguage(String code) {
        Control current = control;
        if (current == null || code == null) {
            return false;
        }
        String before = current.language();
        if (code.equals(before)) {
            return true;
        }
        if (!current.language(code)) {
            return false;
        }
        ArrayList<String> recent = new ArrayList<String>();
        recent.add(code);
        if (before != null) {
            recent.add(before);
        }
        for (String known : Quick.recentLanguages()) {
            if (recent.contains(known) || recent.size() >= 6) continue;
            recent.add(known);
        }
        Quick.store("languages", Quick.join(recent));
        return true;
    }

    public static void switched(String code) {
        if (code == null) {
            return;
        }
        ArrayList<String> recent = new ArrayList<String>();
        recent.add(code);
        String stored = node == null ? "" : node.get("languages", "");
        for (String known : stored.split(",")) {
            String clean = known.trim();
            if (clean.isEmpty() || recent.contains(clean) || recent.size() >= 6) continue;
            recent.add(clean);
        }
        Quick.store("languages", Quick.join(recent));
    }

    public static boolean flipLanguage() {
        List<String> recent = Quick.recentLanguages();
        if (recent.size() < 2) {
            return false;
        }
        String next = recent.get(1);
        if (!Quick.switchLanguage(next)) {
            return false;
        }
        Quick.notice(Lang.tr("quick.language.switched"), Quick.name(next));
        return true;
    }

    public static String name(String code) {
        Control current = control;
        if (current != null) {
            for (String[] each : current.languages()) {
                if (!each[0].equals(code)) continue;
                return each[1] + (each[2] == null || each[2].isEmpty() ? "" : " (" + each[2] + ")");
            }
        }
        return code;
    }

    public static List<PackSet> sets() {
        ArrayList<PackSet> out = new ArrayList<PackSet>();
        String stored = Quick.readLong("packSets");
        if (stored.isEmpty()) {
            return out;
        }
        try {
            JsonValue list = Json.parse(stored);
            for (JsonValue each : list.items()) {
                ArrayList<String> packs = new ArrayList<String>();
                for (JsonValue id : each.get("packs").items()) {
                    String value = id.asString("");
                    if (value.isEmpty()) continue;
                    packs.add(value);
                }
                out.add(new PackSet(each.get("name").asString("?"), packs));
            }
        }
        catch (RuntimeException broken) {
            return new ArrayList<PackSet>();
        }
        return out;
    }

    static void writeSets(List<PackSet> sets) {
        StringBuilder out = new StringBuilder("[");
        for (int i = 0; i < sets.size(); ++i) {
            PackSet set = sets.get(i);
            out.append(i == 0 ? "" : ",").append("{\"name\":").append(Quick.quote(set.name)).append(",\"packs\":[");
            for (int j = 0; j < set.packs.size(); ++j) {
                out.append(j == 0 ? "" : ",").append(Quick.quote(set.packs.get(j)));
            }
            out.append("]}");
        }
        Quick.storeLong("packSets", out.append(']').toString());
    }

    public static PackSet saveSet(List<String> packs, String name) {
        String base;
        List<PackSet> sets = Quick.sets();
        if (sets.size() >= 9) {
            sets.remove(0);
        }
        String string = base = name == null || name.trim().isEmpty() ? Lang.tr("quick.sets.default") : name.trim();
        if (base.length() > 32) {
            base = base.substring(0, 32).trim();
        }
        String unique = base;
        int i = 2;
        while (Quick.taken(sets, unique)) {
            unique = base + " " + i;
            ++i;
        }
        PackSet made = new PackSet(unique, packs);
        sets.add(made);
        Quick.writeSets(sets);
        return made;
    }

    private static boolean taken(List<PackSet> sets, String name) {
        for (PackSet each : sets) {
            if (!each.name.equalsIgnoreCase(name)) continue;
            return true;
        }
        return false;
    }

    public static void deleteSet(int index) {
        List<PackSet> sets = Quick.sets();
        if (index >= 0 && index < sets.size()) {
            sets.remove(index);
            Quick.writeSets(sets);
        }
    }

    public static void renameSet(int index, String name) {
        List<PackSet> sets = Quick.sets();
        if (index >= 0 && index < sets.size() && name != null && !name.trim().isEmpty()) {
            PackSet old = sets.get(index);
            sets.set(index, new PackSet(name.trim().length() > 32 ? name.trim().substring(0, 32) : name.trim(), old.packs));
            Quick.writeSets(sets);
        }
    }

    public static boolean active(PackSet set) {
        Control current = control;
        return current != null && current.packs().equals(set.packs);
    }

    public static boolean applySet(PackSet set) {
        Control current = control;
        if (current == null || set == null) {
            return false;
        }
        boolean done = current.packs(set.packs);
        if (done) {
            Quick.notice(Lang.tr("quick.sets.applied"), set.name);
        }
        return done;
    }

    public static void pollKeys(Hud.KeyInput keys, String space, boolean blocked) {
        boolean sets;
        boolean flip;
        if (keys == null || control == null) {
            return;
        }
        boolean glfw = "glfw".equals(space);
        boolean alt = false;
        for (int code : glfw ? GLFW_ALT : LWJGL_ALT) {
            alt |= keys.down(code);
        }
        boolean bl = !blocked && alt && keys.down(glfw ? 76 : 38) ? true : (flip = false);
        if (flip && !flipHeld) {
            Quick.flipLanguage();
        }
        flipHeld = flip;
        boolean bl2 = !blocked && alt && keys.down(glfw ? 80 : 25) ? true : (sets = false);
        if (sets && !setsHeld) {
            control.openPackSets();
        }
        setsHeld = sets;
    }

    private static void notice(String title, String detail) {
        if (HudHooks.hud() != null) {
            HudHooks.hud().feed().post(57633, title, detail, true);
        }
    }

    static void storeLong(String key, String value) {
        if (node == null) {
            return;
        }
        int part = 4096;
        int parts = (value.length() + part - 1) / part;
        try {
            int i;
            int old = node.getInt(key + ".parts", 0);
            for (i = 0; i < parts; ++i) {
                node.put(key + "." + i, value.substring(i * part, Math.min(value.length(), (i + 1) * part)));
            }
            for (i = parts; i < old; ++i) {
                node.remove(key + "." + i);
            }
            node.putInt(key + ".parts", parts);
            node.remove(key);
            node.flush();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    static String readLong(String key) {
        if (node == null) {
            return "";
        }
        int parts = node.getInt(key + ".parts", 0);
        if (parts <= 0) {
            return node.get(key, "");
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < parts; ++i) {
            out.append(node.get(key + "." + i, ""));
        }
        return out.toString();
    }

    private static void store(String key, String value) {
        if (node == null) {
            return;
        }
        try {
            node.put(key, value);
            node.flush();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    private static String join(List<String> parts) {
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            out.append(out.length() == 0 ? "" : ",").append(part);
        }
        return out.toString();
    }

    static String quote(String text) {
        StringBuilder out = new StringBuilder("\"");
        for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            if (c == '\"' || c == '\\') {
                out.append('\\').append(c);
                continue;
            }
            if (c < ' ') {
                out.append(String.format("\\u%04x", c));
                continue;
            }
            out.append(c);
        }
        return out.append('\"').toString();
    }

    static {
        node = Quick.preferences();
    }

    public static interface Control {
        public List<String[]> languages();

        public String language();

        public boolean language(String var1);

        public void openLanguages();

        public void openPackSets();

        public List<String> packs();

        public String packTitle(String var1);

        public boolean packs(List<String> var1);
    }

    public static final class PackSet {
        public final String name;
        public final List<String> packs;

        public PackSet(String name, List<String> packs) {
            this.name = name;
            this.packs = Collections.unmodifiableList(new ArrayList<String>(packs));
        }
    }
}

