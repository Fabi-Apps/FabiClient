/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class ChatHeads {
    public static final String BEFORE_MESSAGE = "message";
    public static final String BEFORE_NAME = "name";
    public static final String NONE = "none";
    private static final String[] SEPARATORS = new String[]{":", "\u00bb", ">", "\u203a", "->", "|", "\u2192"};
    private static final int HEADER_LIMIT = 64;

    private ChatHeads() {
    }

    private static ModuleState on() {
        Hud hud = HudHooks.hud();
        return hud != null && hud.active("chat_heads") ? hud.state("chat_heads") : null;
    }

    public static String chatMode() {
        ModuleState state = ChatHeads.on();
        String mode = state == null ? NONE : state.text("position");
        return BEFORE_NAME.equals(mode) || BEFORE_MESSAGE.equals(mode) ? mode : null;
    }

    public static boolean tabHeads() {
        ModuleState state = ChatHeads.on();
        return state != null && state.bool("tab");
    }

    public static String sender(String line, Collection<String> names) {
        if (line == null || names == null || names.isEmpty()) {
            return null;
        }
        String text = ChatHeads.plain(line);
        ArrayList<String> sorted = new ArrayList<String>(names);
        Collections.sort(sorted, new Comparator<String>(){

            @Override
            public int compare(String a, String b) {
                return b.length() - a.length();
            }
        });
        String best = null;
        int bestAt = Integer.MAX_VALUE;
        for (String name : sorted) {
            int at = ChatHeads.nameAt(text, name);
            if (at < 0 || at >= bestAt) continue;
            best = name;
            bestAt = at;
        }
        return best;
    }

    public static int nameAt(String line, String name) {
        if (line == null || name == null || name.isEmpty()) {
            return -1;
        }
        String text = ChatHeads.plain(line);
        int at = text.indexOf(name);
        while (at >= 0 && at < 64) {
            int end = at + name.length();
            if (ChatHeads.bounded(text, at, end) && (ChatHeads.opened(text, at) || ChatHeads.separated(text, end))) {
                return at;
            }
            at = text.indexOf(name, at + 1);
        }
        return -1;
    }

    private static boolean bounded(String text, int start, int end) {
        return !(start != 0 && ChatHeads.nameChar(text.charAt(start - 1)) || end < text.length() && ChatHeads.nameChar(text.charAt(end)));
    }

    private static boolean nameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private static boolean opened(String text, int start) {
        return start > 0 && text.charAt(start - 1) == '<';
    }

    private static boolean separated(String text, int end) {
        int at;
        for (at = end; at < text.length() && (text.charAt(at) == ' ' || text.charAt(at) == ']' || text.charAt(at) == ')'); ++at) {
        }
        for (String separator : SEPARATORS) {
            if (!text.startsWith(separator, at)) continue;
            return true;
        }
        return false;
    }

    static String plain(String line) {
        StringBuilder out = new StringBuilder(line.length());
        for (int i = 0; i < line.length(); ++i) {
            char c = line.charAt(i);
            if (c == '\u00a7' && i + 1 < line.length()) {
                ++i;
                continue;
            }
            out.append(c);
        }
        return out.toString();
    }
}

