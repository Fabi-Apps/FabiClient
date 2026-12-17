/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

public final class SettingsSyncLogic {
    private static final String[] PREFIXES = new String[]{"key_", "soundCategory_", "modelPart_"};
    private static final String[] KEYS = new String[]{"lang", "fov", "gamma", "guiScale", "mouseSensitivity", "autoJump", "toggleCrouch", "toggleSprint", "chatOpacity", "chatScale", "chatWidth", "chatHeightFocused", "chatHeightUnfocused", "chatLineSpacing", "textBackgroundOpacity", "showSubtitles", "narrator", "renderDistance", "simulationDistance", "maxFps", "enableVsync", "particles", "bobView", "viewDistance", "fovEffectScale", "screenEffectScale", "mainHand", "invertYMouse", "touchscreen", "reducedDebugInfo", "darkMojangStudiosBackground"};
    public static final Map<String, String> QUIET = new LinkedHashMap<String, String>();

    private SettingsSyncLogic() {
    }

    public static boolean travels(String key) {
        if (key == null || key.isEmpty()) {
            return false;
        }
        for (String prefix : PREFIXES) {
            if (!key.startsWith(prefix)) continue;
            return true;
        }
        for (String each : KEYS) {
            if (!each.equals(key)) continue;
            return true;
        }
        return false;
    }

    public static Map<String, String> quietChanges(Map<String, String> local) {
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        for (Map.Entry<String, String> each : QUIET.entrySet()) {
            if (each.getValue().equals(local.get(each.getKey()))) continue;
            out.put(each.getKey(), each.getValue());
        }
        return out;
    }

    public static Result merge(Map<String, String> local, Map<String, Entry> shared, Map<String, String> seen, long now) {
        Result out = new Result();
        out.shared.putAll(shared);
        for (Map.Entry<String, String> each : local.entrySet()) {
            boolean changedThere;
            boolean changedHere;
            String key = each.getKey();
            if (!SettingsSyncLogic.travels(key)) continue;
            String mine = each.getValue();
            String before = seen.get(key);
            Entry other = shared.get(key);
            boolean bl = changedHere = before != null && !mine.equals(before);
            boolean bl2 = other != null && (before == null ? !other.value.equals(mine) : !other.value.equals(before)) ? true : (changedThere = false);
            if (changedHere || other == null) {
                out.shared.put(key, new Entry(mine, now));
                out.seen.put(key, mine);
                continue;
            }
            if (changedThere) {
                out.toApply.put(key, other.value);
                out.seen.put(key, other.value);
                continue;
            }
            out.seen.put(key, mine);
        }
        return out;
    }

    public static String write(Map<String, Entry> shared) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, Entry> each : new TreeMap<String, Entry>(shared).entrySet()) {
            out.append(each.getKey()).append('\t').append(each.getValue().value.replace('\t', ' ').replace('\n', ' ')).append('\t').append(each.getValue().updated).append('\n');
        }
        return out.toString();
    }

    public static Map<String, Entry> read(String text) {
        TreeMap<String, Entry> out = new TreeMap<String, Entry>();
        if (text == null) {
            return out;
        }
        for (String line : text.split("\n")) {
            String[] parts = line.split("\t", -1);
            if (parts.length != 3 || !SettingsSyncLogic.travels(parts[0])) continue;
            try {
                out.put(parts[0], new Entry(parts[1], Long.parseLong(parts[2].trim())));
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
        }
        return out;
    }

    public static Map<String, String> parseOptions(String text) {
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        if (text == null) {
            return out;
        }
        for (String line : text.split("\n")) {
            int colon = line.indexOf(58);
            if (colon <= 0) continue;
            out.put(line.substring(0, colon), line.substring(colon + 1).replace("\r", ""));
        }
        return out;
    }

    public static String patchOptions(String text, Map<String, String> changes) {
        StringBuilder out = new StringBuilder();
        HashSet<String> done = new HashSet<String>();
        for (String line : text.split("\n", -1)) {
            String key;
            int colon = line.indexOf(58);
            String string = key = colon > 0 ? line.substring(0, colon) : "";
            if (!key.isEmpty() && changes.containsKey(key)) {
                out.append(key).append(':').append(changes.get(key));
                done.add(key);
            } else {
                out.append(line);
            }
            out.append('\n');
        }
        String result = out.substring(0, out.length() - 1);
        StringBuilder extra = new StringBuilder();
        for (Map.Entry<String, String> each : changes.entrySet()) {
            if (done.contains(each.getKey())) continue;
            extra.append(each.getKey()).append(':').append(each.getValue()).append('\n');
        }
        return result + extra;
    }

    static {
        QUIET.put("skipMultiplayerWarning", "true");
        QUIET.put("realmsNotifications", "false");
    }

    public static final class Result {
        public final Map<String, String> toApply = new LinkedHashMap<String, String>();
        public final Map<String, Entry> shared = new TreeMap<String, Entry>();
        public final Map<String, String> seen = new TreeMap<String, String>();
    }

    public static final class Entry {
        public final String value;
        public final long updated;

        public Entry(String value, long updated) {
            this.value = value;
            this.updated = updated;
        }
    }
}

