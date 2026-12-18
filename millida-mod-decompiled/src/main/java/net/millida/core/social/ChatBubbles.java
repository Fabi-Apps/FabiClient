/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.social;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.hud.HudHooks;
import net.millida.core.social.VoicePhrases;

public final class ChatBubbles {
    public static final String MODULE_ID = "speech_bubbles";
    public static final long MAX_SHOW_MILLIS = 15000L;
    public static final int MAX_TEXT = 120;
    public static final int MAX_PLAYERS = 32;
    private static final Pattern[] SENDERS = new Pattern[]{Pattern.compile("^<(?:[^>]{0,24} )?([A-Za-z0-9_]{3,16})> (.+)$"), Pattern.compile("^(?:\\[[^\\]]{1,24}\\] ?)*(?:[^ \\[\\]]{1,16} )?([A-Za-z0-9_]{3,16}) ?(?:\u00bb|>>|>|:|\u2192|\u27a4|\\|) ?(.+)$")};
    private static final Pattern CODES = Pattern.compile("\u00a7.");
    private static final Map<String, Bubble> BY_NAME = new LinkedHashMap<String, Bubble>();

    private ChatBubbles() {
    }

    public static void heard(String plain, long now) {
        if (!HudHooks.active(MODULE_ID) && !HudHooks.active("autotext")) {
            return;
        }
        if (plain == null) {
            return;
        }
        String[] said = ChatBubbles.parse(plain);
        if (said == null) {
            return;
        }
        boolean phrase = VoicePhrases.heard(said[0], said[1], now);
        if (phrase || HudHooks.active(MODULE_ID)) {
            ChatBubbles.put(said[0], said[1], now);
        }
    }

    public static String[] parse(String plain) {
        if (plain == null) {
            return null;
        }
        String line = CODES.matcher(plain).replaceAll("").trim();
        if (line.isEmpty() || line.length() > 512) {
            return null;
        }
        for (Pattern sender : SENDERS) {
            Matcher match = sender.matcher(line);
            if (!match.matches()) continue;
            String text = match.group(2).trim();
            if (text.isEmpty()) {
                return null;
            }
            if (text.length() > 120) {
                text = text.substring(0, 119) + "\u2026";
            }
            return new String[]{match.group(1), text};
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void put(String name, String text, long now) {
        String key = name.toLowerCase(Locale.ROOT);
        Map<String, Bubble> map = BY_NAME;
        synchronized (map) {
            BY_NAME.remove(key);
            BY_NAME.put(key, new Bubble(name, text, now));
            Iterator<Map.Entry<String, Bubble>> oldest = BY_NAME.entrySet().iterator();
            while (BY_NAME.size() > 32 && oldest.hasNext()) {
                oldest.next();
                oldest.remove();
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Bubble of(String name, long now, long showMillis) {
        if (name == null) {
            return null;
        }
        Map<String, Bubble> map = BY_NAME;
        synchronized (map) {
            Bubble bubble = BY_NAME.get(name.toLowerCase(Locale.ROOT));
            return bubble == null || now - bubble.at > Math.min(showMillis, 15000L) || now < bubble.at ? null : bubble;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean any(long now, long showMillis) {
        Map<String, Bubble> map = BY_NAME;
        synchronized (map) {
            for (Bubble bubble : BY_NAME.values()) {
                if (now - bubble.at > showMillis) continue;
                return true;
            }
            return false;
        }
    }

    public static List<String> wrap(String text, int lineChars, int maxLines) {
        if (text == null || text.isEmpty() || lineChars < 4 || maxLines < 1) {
            return Collections.emptyList();
        }
        ArrayList<String> lines = new ArrayList<String>();
        StringBuilder line = new StringBuilder();
        String[] stringArray = text.split(" ");
        int n = stringArray.length;
        for (int i = 0; i < n; ++i) {
            String word;
            String rest = word = stringArray[i];
            while (rest.length() > lineChars) {
                if (line.length() > 0) {
                    lines.add(line.toString());
                    line.setLength(0);
                }
                lines.add(rest.substring(0, lineChars));
                rest = rest.substring(lineChars);
            }
            if (line.length() > 0 && line.length() + 1 + rest.length() > lineChars) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) {
                line.append(' ');
            }
            line.append(rest);
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        if (lines.size() > maxLines) {
            ArrayList<String> cut = new ArrayList<String>(lines.subList(0, maxLines));
            String last = (String)cut.get(maxLines - 1);
            cut.set(maxLines - 1, (last.length() >= lineChars ? last.substring(0, lineChars - 1) : last) + "\u2026");
            return cut;
        }
        return lines;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void clear() {
        Map<String, Bubble> map = BY_NAME;
        synchronized (map) {
            BY_NAME.clear();
        }
    }

    public static final class Bubble {
        public final String name;
        public final String text;
        public final long at;

        Bubble(String name, String text, long at) {
            this.name = name;
            this.text = text;
            this.at = at;
        }
    }
}

