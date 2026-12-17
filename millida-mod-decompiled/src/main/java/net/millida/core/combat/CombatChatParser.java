/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.combat;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.text.SafeText;

public final class CombatChatParser {
    public static final int MAX_LINE = 256;
    public static final int NO_SECONDS = -1;
    private static final int FLAGS = 66;
    private static final String PREFIX = "^(?:(?:\\[[^\\[\\]]{1,24}\\]|\\([^()]{1,24}\\)|[^\\p{L}\\p{N}\\s\\[\\]()<]{1,3})\\s*){0,4}";
    private static final String END = "(?![\\p{L}\\p{N}])";
    private static final String OPPONENT = "([^.!]{1,48}?)";
    private static final Pattern[] TAGS = new Pattern[]{CombatChatParser.body("you are being attacked by ([^.!]{1,48}?)\\s*\\.\\s*do not log out"), CombatChatParser.body("you are attacking ([^.!]{1,48}?)\\s*\\.\\s*do not log out"), CombatChatParser.body("you tagged ([^.!]{1,48}?)\\s*!\\s*do not log out"), CombatChatParser.body("tagged by ([^.!]{1,48}?)\\s*!\\s*do not log out"), CombatChatParser.body("you are now in combat(?![\\p{L}\\p{N}])"), CombatChatParser.body("you(?:'re| are) in combat for \\d{1,4}\\s?(?:s|secs?|seconds?)(?![\\p{L}\\p{N}])"), CombatChatParser.body("\u0432\u044b \u0431\u044b\u043b\u0438 \u0430\u0442\u0430\u043a\u043e\u0432\u0430\u043d\u044b ([^.!]{1,48}?)\\s*\\.\\s*\u043d\u0435 \u0432\u044b\u0445\u043e\u0434\u0438\u0442\u0435 \u0438\u0437 \u0438\u0433\u0440\u044b"), CombatChatParser.body("\u0432\u044b \u0430\u0442\u0430\u043a\u043e\u0432\u0430\u043b\u0438 ([^.!]{1,48}?)\\s*\\.\\s*\u043d\u0435 \u0432\u044b\u0445\u043e\u0434\u0438\u0442\u0435 \u0438\u0437 \u0438\u0433\u0440\u044b"), CombatChatParser.body("\u0432\u044b \u0431\u0440\u043e\u0441\u0438\u043b\u0438 pvp \u0432\u044b\u0437\u043e\u0432 \u0438\u0433\u0440\u043e\u043a\u0443 ([^.!]{1,48}?)\\s*!\\s*\u043d\u0435 \u0432\u044b\u0445\u043e\u0434\u0438\u0442\u0435"), CombatChatParser.body("\u0432\u0430\u043c \u0431\u044b\u043b \u0431\u0440\u043e\u0448\u0435\u043d pvp \u0432\u044b\u0437\u043e\u0432 \u0438\u0433\u0440\u043e\u043a\u043e\u043c ([^.!]{1,48}?)\\s*!\\s*\u043d\u0435 \u0432\u044b\u0445\u043e\u0434\u0438\u0442\u0435"), CombatChatParser.body("\u0432\u044b \u043d\u0430\u0445\u043e\u0434\u0438\u0442\u0435\u0441\u044c \u0432 \u0431\u043e\u044e(?![\\p{L}\\p{N}])"), CombatChatParser.body("\u0432\u044b \u0432\u043e\u0448\u043b\u0438 \u0432 (?:\u0440\u0435\u0436\u0438\u043c )?(?:pvp|\u043f\u0432\u043f|\u0431\u043e\u044f|\u0431\u043e\u0439)(?![\\p{L}\\p{N}])"), CombatChatParser.body("\u0432\u044b (?:\u0441\u0435\u0439\u0447\u0430\u0441 )?\u0432 (?:\u0440\u0435\u0436\u0438\u043c\u0435 (?:\u0431\u043e\u044f|pvp|\u043f\u0432\u043f)|\u0431\u043e\u044e)(?![\\p{L}\\p{N}])"), CombatChatParser.body("you(?:'re| are) in combat(?![\\p{L}\\p{N}])")};
    private static final Pattern[] UNTAGS = new Pattern[]{CombatChatParser.body("you are no longer in combat(?![\\p{L}\\p{N}])"), CombatChatParser.body("\u0432\u044b \u0432\u044b\u0448\u043b\u0438 \u0438\u0437 (?:\u0440\u0435\u0436\u0438\u043c\u0430 )?(?:\u0431\u043e\u044f|pvp|\u043f\u0432\u043f)(?![\\p{L}\\p{N}])"), CombatChatParser.body("\u0432\u044b \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 (?:\u043d\u0430\u0445\u043e\u0434\u0438\u0442\u0435\u0441\u044c )?\u0432 \u0431\u043e\u044e(?![\\p{L}\\p{N}])"), CombatChatParser.body("\u0432\u044b \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u0432 \u0440\u0435\u0436\u0438\u043c\u0435 (?:\u0431\u043e\u044f|pvp|\u043f\u0432\u043f)(?![\\p{L}\\p{N}])"), CombatChatParser.body("\u0432\u044b \u043f\u043e\u043a\u0438\u043d\u0443\u043b\u0438 \u0440\u0435\u0436\u0438\u043c (?:\u0431\u043e\u044f|pvp|\u043f\u0432\u043f)(?![\\p{L}\\p{N}])"), CombatChatParser.body("\u0440\u0435\u0436\u0438\u043c (?:\u0431\u043e\u044f|pvp|\u043f\u0432\u043f) (?:\u0437\u0430\u043a\u043e\u043d\u0447\u0438\u043b\u0441\u044f|\u043e\u043a\u043e\u043d\u0447\u0435\u043d|\u0437\u0430\u0432\u0435\u0440\u0448\u0451\u043d|\u0437\u0430\u0432\u0435\u0440\u0448\u0435\u043d|\u0441\u043d\u044f\u0442)(?![\\p{L}\\p{N}])")};
    private static final Pattern SECONDS = Pattern.compile("(\\d{1,4})\\s?(?:s|secs?|seconds?|\u0441|\u0441\u0435\u043a|\u0441\u0435\u043a\u0443\u043d\u0434[\u0430\u0443\u044b]?)(?![\\p{L}\\p{N}])", 66);
    private static final String[] HINTS = new String[]{"combat", "log out", "\u0431\u043e", "pvp", "\u043f\u0432\u043f", "\u0430\u0442\u0430\u043a"};

    private CombatChatParser() {
    }

    private static Pattern body(String regex) {
        return Pattern.compile(PREFIX + regex, 66);
    }

    public static Verdict parse(String line) {
        String text = CombatChatParser.normalized(line);
        if (text == null || !CombatChatParser.hinted(text)) {
            return null;
        }
        for (Pattern untag : UNTAGS) {
            if (!untag.matcher(text).find()) continue;
            return new Verdict(Kind.UNTAG, -1, "");
        }
        for (Pattern tag : TAGS) {
            Matcher matcher = tag.matcher(text);
            if (!matcher.find()) continue;
            return new Verdict(Kind.TAG, CombatChatParser.seconds(text), CombatChatParser.opponent(matcher));
        }
        return null;
    }

    static String normalized(String line) {
        if (line == null || line.isEmpty() || line.length() > 1024) {
            return null;
        }
        String clean = SafeText.clean(line, 257);
        return clean.isEmpty() || SafeText.length(clean) > 256 ? null : clean;
    }

    private static boolean hinted(String text) {
        String lower = text.toLowerCase(Locale.ROOT);
        for (String hint : HINTS) {
            if (!lower.contains(hint)) continue;
            return true;
        }
        return false;
    }

    private static int seconds(String text) {
        Matcher matcher = SECONDS.matcher(text);
        if (!matcher.find()) {
            return -1;
        }
        int value = Integer.parseInt(matcher.group(1));
        return value >= 1 && value <= 3600 ? value : -1;
    }

    private static String opponent(Matcher matcher) {
        String raw = matcher.groupCount() > 0 ? matcher.group(1) : null;
        return raw == null ? "" : SafeText.clean(raw, 48);
    }

    public static final class Verdict {
        public final Kind kind;
        public final int seconds;
        public final String opponent;

        Verdict(Kind kind, int seconds, String opponent) {
            this.kind = kind;
            this.seconds = seconds;
            this.opponent = opponent == null ? "" : opponent;
        }
    }

    public static enum Kind {
        TAG,
        UNTAG;

    }
}

