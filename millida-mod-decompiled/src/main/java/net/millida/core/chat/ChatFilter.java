/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.chat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import net.millida.core.text.SafeText;

public final class ChatFilter {
    public static final int MAX_TABS = 6;
    public static final int MAX_NAME = 16;
    public static final int MAX_TERMS = 8;
    public static final int MAX_TERM = 48;
    static final int MAX_SCANNED = 512;
    static final int STEP_BUDGET = 20000;
    public final String name;
    private final List<String> words;
    private final List<Pattern> patterns;

    private ChatFilter(String name, List<String> words, List<Pattern> patterns) {
        this.name = name;
        this.words = words;
        this.patterns = patterns;
    }

    public static List<ChatFilter> parse(String spec) {
        if (spec == null || spec.trim().isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<ChatFilter> out = new ArrayList<ChatFilter>();
        HashSet<String> names = new HashSet<String>();
        for (String entry : spec.split(",")) {
            if (out.size() >= 6) break;
            ChatFilter filter = ChatFilter.one(entry);
            if (filter == null || !names.add(filter.name.toLowerCase(Locale.ROOT))) continue;
            out.add(filter);
        }
        return Collections.unmodifiableList(out);
    }

    public static ChatFilter one(String entry) {
        int eq;
        int n = eq = entry == null ? -1 : entry.indexOf(61);
        if (eq <= 0) {
            return null;
        }
        String name = SafeText.clean(entry.substring(0, eq), 16);
        if (name.isEmpty()) {
            return null;
        }
        ArrayList<String> words = new ArrayList<String>();
        ArrayList<Pattern> patterns = new ArrayList<Pattern>();
        for (String raw : entry.substring(eq + 1).split("\\|")) {
            if (words.size() + patterns.size() >= 8) break;
            String term = raw.trim();
            if (term.isEmpty() || term.length() > 48) continue;
            if (term.length() > 2 && term.startsWith("/") && term.endsWith("/")) {
                Pattern pattern = ChatFilter.compile(term.substring(1, term.length() - 1));
                if (pattern == null) continue;
                patterns.add(pattern);
                continue;
            }
            words.add(term.toLowerCase(Locale.ROOT));
        }
        if (words.isEmpty() && patterns.isEmpty()) {
            return null;
        }
        return new ChatFilter(name, Collections.unmodifiableList(words), Collections.unmodifiableList(patterns));
    }

    private static Pattern compile(String regex) {
        try {
            return Pattern.compile(regex, 66);
        }
        catch (PatternSyntaxException invalid) {
            return null;
        }
    }

    public boolean matches(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        String scanned = text.length() > 512 ? text.substring(0, 512) : text;
        String lower = scanned.toLowerCase(Locale.ROOT);
        for (String word : this.words) {
            if (!lower.contains(word)) continue;
            return true;
        }
        for (Pattern pattern : this.patterns) {
            try {
                if (!pattern.matcher(new Budgeted(scanned, 20000)).find()) continue;
                return true;
            }
            catch (OutOfSteps tooSlow) {
            }
        }
        return false;
    }

    private static final class Budgeted
    implements CharSequence {
        private final String text;
        private final int[] left;

        Budgeted(String text, int budget) {
            this(text, new int[]{budget});
        }

        private Budgeted(String text, int[] left) {
            this.text = text;
            this.left = left;
        }

        @Override
        public int length() {
            return this.text.length();
        }

        @Override
        public char charAt(int index) {
            this.left[0] = this.left[0] - 1;
            if (this.left[0] < 0) {
                throw new OutOfSteps();
            }
            return this.text.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return new Budgeted(this.text.substring(start, end), this.left);
        }

        @Override
        public String toString() {
            return this.text;
        }
    }

    private static final class OutOfSteps
    extends RuntimeException {
        OutOfSteps() {
            super(null, null, false, false);
        }
    }
}

