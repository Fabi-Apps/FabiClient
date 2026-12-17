/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.chat;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class EmojiCodes {
    static final int MAX_CODE = 16;
    private static final Map<String, String> CODES;

    private EmojiCodes() {
    }

    public static Map<String, String> codes() {
        return CODES;
    }

    public static String complete(String line) {
        if (line == null || line.length() < 3 || line.charAt(line.length() - 1) != ':' || line.startsWith("/")) {
            return null;
        }
        int open = line.lastIndexOf(58, line.length() - 2);
        if (open < 0 || line.length() - open - 2 > 16) {
            return null;
        }
        String symbol = CODES.get(line.substring(open + 1, line.length() - 1));
        return symbol == null ? null : line.substring(0, open) + symbol;
    }

    static {
        LinkedHashMap<String, String> codes = new LinkedHashMap<String, String>();
        codes.put("heart", "\u2764");
        codes.put("star", "\u2605");
        codes.put("smile", "\u263a");
        codes.put("sad", "\u2639");
        codes.put("sun", "\u2600");
        codes.put("cloud", "\u2601");
        codes.put("umbrella", "\u2602");
        codes.put("snowman", "\u2603");
        codes.put("snow", "\u2744");
        codes.put("music", "\u266b");
        codes.put("note", "\u266a");
        codes.put("zap", "\u26a1");
        codes.put("swords", "\u2694");
        codes.put("skull", "\u2620");
        codes.put("peace", "\u270c");
        codes.put("coffee", "\u2615");
        codes.put("check", "\u2714");
        codes.put("cross", "\u2716");
        codes.put("flower", "\u273f");
        codes.put("diamond", "\u2666");
        codes.put("spade", "\u2660");
        codes.put("club", "\u2663");
        codes.put("arrow", "\u279c");
        codes.put("mail", "\u2709");
        codes.put("warn", "\u26a0");
        codes.put("yinyang", "\u262f");
        codes.put("crown", "\u265b");
        codes.put("pencil", "\u270e");
        codes.put("hourglass", "\u231b");
        codes.put("infinity", "\u221e");
        CODES = Collections.unmodifiableMap(codes);
    }
}

