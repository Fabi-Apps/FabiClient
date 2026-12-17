/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.friends;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.text.SafeText;

public final class ChatContent {
    public static final String INVITE_PREFIX = "\u27eamc-invite\u27eb";
    public static final String CALL_PREFIX = "\u27eacall\u27eb";
    public static final int EMOJI_COUNT = 55;
    public static final int MAX_SERVER_NAME = 48;
    static final int MAX_ADDRESS = 120;
    static final char EMOJI_BASE = '\ue000';
    static final int BIG_EMOJI = 3;
    public static final String[] REACTIONS = new String[]{"\ud83d\udc4d", "\ud83d\udc4e", "\u2764\ufe0f", "\ud83d\udd25", "\ud83d\ude02", "\ud83d\ude2e", "\ud83d\ude22", "\ud83c\udf89"};
    static final String[] REACTION_ART = new String[]{"23", "25", "22", "50", "27", "55", "38", "17"};
    private static final Pattern CODE = Pattern.compile(":elt_(\\d{2}):");
    private static final Pattern VERSION = Pattern.compile("^\\d{1,4}(\\.\\d{1,3}){1,2}$");

    private ChatContent() {
    }

    public static Invite invite(String text) {
        if (text == null || !text.startsWith(INVITE_PREFIX)) {
            return null;
        }
        JsonValue raw = Json.parse(text.substring(INVITE_PREFIX.length()));
        String address = SafeText.clean(raw.get("addr").asString(null), 120).trim();
        if (!raw.isObject() || address.isEmpty()) {
            return null;
        }
        String name = SafeText.clean(raw.get("name").asString(null), 48).trim();
        return new Invite(address, name.isEmpty() ? address : name, ChatContent.version(raw.get("version").asString(null)));
    }

    public static String inviteText(String address, String name, String version) {
        String clean = ChatContent.version(version);
        String label = SafeText.clean(name, 48).trim();
        return "\u27eamc-invite\u27eb{\"addr\":\"" + Json.escape(address) + "\",\"name\":\"" + Json.escape(label.isEmpty() ? address : label) + "\"" + (clean == null ? "" : ",\"version\":\"" + clean + "\"") + "}";
    }

    public static String version(String raw) {
        String value = raw == null ? "" : raw.trim();
        return VERSION.matcher(value).matches() ? value : null;
    }

    public static CallLog callLog(String text) {
        if (text == null || !text.startsWith(CALL_PREFIX)) {
            return null;
        }
        JsonValue raw = Json.parse(text.substring(CALL_PREFIX.length()));
        String outcome = raw.get("outcome").asString(null);
        if (!("done".equals(outcome) || "missed".equals(outcome) || "declined".equals(outcome) || "canceled".equals(outcome) || "failed".equals(outcome))) {
            return null;
        }
        double seconds = raw.get("seconds").asDouble(0.0);
        return new CallLog(outcome, Double.isNaN(seconds) ? 0L : Math.max(0L, Math.round(seconds)));
    }

    public static String withEmoji(String text) {
        if (text == null || text.indexOf(":elt_") < 0) {
            return text;
        }
        Matcher match = CODE.matcher(text);
        StringBuffer out = new StringBuffer(text.length());
        while (match.find()) {
            int number = Integer.parseInt(match.group(1));
            match.appendReplacement(out, number >= 1 && number <= 55 ? String.valueOf((char)(57344 + number - 1)) : Matcher.quoteReplacement(match.group()));
        }
        match.appendTail(out);
        return out.toString();
    }

    public static String withCodes(String text) {
        if (text == null) {
            return null;
        }
        StringBuilder out = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            String id = ChatContent.emojiId(c);
            if (id == null) {
                out.append(c);
                continue;
            }
            out.append(":elt_").append(id).append(':');
        }
        return out.toString();
    }

    public static char emojiChar(int number) {
        return (char)(57344 + Math.max(1, Math.min(55, number)) - 1);
    }

    public static String emojiId(char c) {
        int number = c - 57344 + 1;
        if (number < 1 || number > 55) {
            return null;
        }
        return (number < 10 ? "0" : "") + number;
    }

    public static boolean emojiOnly(String shown) {
        if (shown == null) {
            return false;
        }
        int pictures = 0;
        for (int i = 0; i < shown.length(); ++i) {
            char c = shown.charAt(i);
            if (ChatContent.emojiId(c) != null) {
                ++pictures;
                continue;
            }
            if (c == ' ') continue;
            return false;
        }
        return pictures >= 1 && pictures <= 3;
    }

    public static String reactionArt(String emoji) {
        int index = ChatContent.reactionIndex(emoji);
        return index < 0 ? null : REACTION_ART[index];
    }

    public static int reactionIndex(String emoji) {
        for (int i = 0; i < REACTIONS.length; ++i) {
            if (!REACTIONS[i].equals(emoji)) continue;
            return i;
        }
        return -1;
    }

    public static final class Invite {
        public final String address;
        public final String name;
        public final String version;

        Invite(String address, String name, String version) {
            this.address = address;
            this.name = name;
            this.version = version;
        }
    }

    public static final class CallLog {
        public final String outcome;
        public final long seconds;

        CallLog(String outcome, long seconds) {
            this.outcome = outcome;
            this.seconds = seconds;
        }

        public boolean missed() {
            return !"done".equals(this.outcome);
        }
    }
}

