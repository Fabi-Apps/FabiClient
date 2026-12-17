/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class NameMask {
    public static final int SHORTEST_NAME = 3;
    static final int LONGEST_NAME = 32;
    static final int REMEMBERED = 512;
    private static final char CODE = '\u00a7';
    private static final Match[] NONE = new Match[0];
    private final Map<String, String> replacements = new LinkedHashMap<String, String>();
    private final Map<String, Match[]> found = new LinkedHashMap<String, Match[]>(64, 0.75f, true){

        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Match[]> eldest) {
            return this.size() > 512;
        }
    };
    private final int shortest;
    private final int longest;

    public NameMask(Map<String, String> byName) {
        int low = Integer.MAX_VALUE;
        int high = 0;
        for (Map.Entry<String, String> entry : byName.entrySet()) {
            String key = NameMask.key(entry.getKey());
            if (key == null || entry.getValue() == null || this.replacements.containsKey(key)) continue;
            this.replacements.put(key, entry.getValue());
            low = Math.min(low, key.length());
            high = Math.max(high, key.length());
        }
        this.shortest = low;
        this.longest = high;
    }

    public boolean isEmpty() {
        return this.replacements.isEmpty();
    }

    public static String key(String name) {
        int start;
        if (name == null) {
            return null;
        }
        for (start = 0; start < name.length() && !NameMask.word(name.charAt(start)); ++start) {
        }
        int length = name.length() - start;
        if (length < 3 || length > 32) {
            return null;
        }
        for (int i = start; i < name.length(); ++i) {
            if (NameMask.word(name.charAt(i))) continue;
            return null;
        }
        return name.substring(start).toLowerCase(Locale.ROOT);
    }

    public String apply(String text) {
        if (text == null || text.isEmpty()) {
            return text;
        }
        List<Piece> pieces = this.apply(Collections.singletonList(text));
        if (pieces == null) {
            return text;
        }
        StringBuilder joined = new StringBuilder(text.length());
        for (Piece piece : pieces) {
            joined.append(piece.text);
        }
        return joined.toString();
    }

    public List<Piece> apply(List<String> runs) {
        if (this.replacements.isEmpty() || runs == null || runs.isEmpty()) {
            return null;
        }
        String raw = NameMask.join(runs);
        if (raw.length() < this.shortest) {
            return null;
        }
        Match[] matches = this.matches(raw);
        return matches.length == 0 ? null : NameMask.pieces(runs, raw, matches);
    }

    private static String join(List<String> runs) {
        if (runs.size() == 1) {
            String only = runs.get(0);
            return only == null ? "" : only;
        }
        StringBuilder joined = new StringBuilder();
        for (String run : runs) {
            if (run == null) continue;
            joined.append(run);
        }
        return joined.toString();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private Match[] matches(String raw) {
        Map<String, Match[]> map = this.found;
        synchronized (map) {
            Match[] known = this.found.get(raw);
            if (known != null) {
                return known;
            }
        }
        Match[] fresh = this.scan(raw);
        Map<String, Match[]> map2 = this.found;
        synchronized (map2) {
            this.found.put(raw, fresh);
        }
        return fresh;
    }

    private Match[] scan(String raw) {
        ArrayList<Match> out = null;
        StringBuilder token = new StringBuilder(this.longest + 1);
        int start = -1;
        int end = -1;
        int length = raw.length();
        int i = 0;
        while (i <= length) {
            char c;
            char c2 = c = i < length ? (char)raw.charAt(i) : (char)' ';
            if (c == '\u00a7' && i + 1 < length) {
                i += 2;
                continue;
            }
            if (i < length && NameMask.word(c)) {
                if (start < 0) {
                    start = i;
                    token.setLength(0);
                }
                if (token.length() <= this.longest) {
                    token.append(NameMask.lower(c));
                }
                end = i + 1;
                ++i;
                continue;
            }
            if (start >= 0) {
                String with;
                int size = token.length();
                String string = with = size >= this.shortest && size <= this.longest ? this.replacements.get(token.toString()) : null;
                if (with != null) {
                    if (out == null) {
                        out = new ArrayList<Match>(2);
                    }
                    out.add(new Match(start, end, with));
                }
                start = -1;
            }
            ++i;
        }
        return out == null ? NONE : out.toArray(new Match[0]);
    }

    private static List<Piece> pieces(List<String> runs, String raw, Match[] matches) {
        boolean[] codes = NameMask.codes(raw);
        ArrayList<Piece> out = new ArrayList<Piece>(runs.size() + 1);
        int offset = 0;
        int next = 0;
        for (int run = 0; run < runs.size(); ++run) {
            String text = runs.get(run) == null ? "" : runs.get(run);
            StringBuilder piece = new StringBuilder(text.length() + 8);
            for (int k = 0; k < text.length(); ++k) {
                int at = offset + k;
                while (next < matches.length && at >= matches[next].end) {
                    ++next;
                }
                if (next < matches.length && at >= matches[next].start) {
                    if (at == matches[next].start) {
                        piece.append(matches[next].with);
                    }
                    if (!codes[at]) continue;
                    piece.append(text.charAt(k));
                    continue;
                }
                piece.append(text.charAt(k));
            }
            offset += text.length();
            if (piece.length() <= 0) continue;
            out.add(new Piece(run, piece.toString()));
        }
        return out;
    }

    private static boolean[] codes(String raw) {
        boolean[] codes = new boolean[raw.length()];
        int i = 0;
        while (i + 1 < raw.length()) {
            if (raw.charAt(i) == '\u00a7') {
                codes[i] = true;
                codes[i + 1] = true;
                ++i;
            }
            ++i;
        }
        return codes;
    }

    private static boolean word(char c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_';
    }

    private static char lower(char c) {
        return c >= 'A' && c <= 'Z' ? (char)(c + 32) : c;
    }

    public static final class Piece {
        public final int run;
        public final String text;

        Piece(int run, String text) {
            this.run = run;
            this.text = text;
        }
    }

    private static final class Match {
        final int start;
        final int end;
        final String with;

        Match(int start, int end, String with) {
            this.start = start;
            this.end = end;
            this.with = with;
        }
    }
}

