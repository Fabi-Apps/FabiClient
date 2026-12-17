/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public final class Lrc {
    public static final int MAX_LINES = 400;
    public static final int MAX_TEXT = 160;
    public static final long UNTIMED = -1L;
    private static final Comparator<Line> BY_TIME = new Comparator<Line>(){

        @Override
        public int compare(Line a, Line b) {
            return a.at < b.at ? -1 : (a.at > b.at ? 1 : 0);
        }
    };

    private Lrc() {
    }

    public static Lyrics lyrics(String synced, String plain) {
        List<Line> timed = Lrc.parse(synced);
        if (Lrc.hasWords(timed)) {
            return new Lyrics(timed, true);
        }
        List<Line> untimed = Lrc.plain(plain);
        return Lrc.hasWords(untimed) ? new Lyrics(untimed, false) : Lyrics.NONE;
    }

    public static List<Line> parse(String text) {
        if (text == null || text.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<Line> found = new ArrayList<Line>();
        for (String raw : text.split("\r\n|\r|\n")) {
            long stamp;
            int close;
            ArrayList<Long> stamps = new ArrayList<Long>();
            int at = 0;
            String line = raw.trim();
            while (at < line.length() && line.charAt(at) == '[' && (close = line.indexOf(93, at)) >= 0 && (stamp = Lrc.stamp(line.substring(at + 1, close))) >= 0L) {
                stamps.add(stamp);
                at = close + 1;
            }
            if (stamps.isEmpty()) continue;
            String words = Lrc.clean(line.substring(at));
            for (Long stamp2 : stamps) {
                found.add(new Line(stamp2, words));
                if (found.size() < 400) continue;
                break;
            }
            if (found.size() >= 400) break;
        }
        Collections.sort(found, BY_TIME);
        return Lrc.squeeze(found);
    }

    public static List<Line> plain(String text) {
        if (text == null || text.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<Line> found = new ArrayList<Line>();
        for (String raw : text.split("\r\n|\r|\n")) {
            found.add(new Line(-1L, Lrc.clean(raw)));
            if (found.size() >= 400) break;
        }
        return Lrc.squeeze(found);
    }

    public static long stamp(String body) {
        if (body == null) {
            return -1L;
        }
        int colon = body.indexOf(58);
        if (colon < 1 || colon > 3) {
            return -1L;
        }
        long minutes = Lrc.digits(body, 0, colon);
        int secondsEnd = colon + 3;
        if (minutes < 0L || body.length() < secondsEnd) {
            return -1L;
        }
        long seconds = Lrc.digits(body, colon + 1, secondsEnd);
        if (seconds < 0L || seconds >= 60L) {
            return -1L;
        }
        long millis = 0L;
        if (body.length() > secondsEnd) {
            char mark = body.charAt(secondsEnd);
            int fraction = body.length() - secondsEnd - 1;
            if (mark != '.' && mark != ':' || fraction < 1 || fraction > 3) {
                return -1L;
            }
            long part = Lrc.digits(body, secondsEnd + 1, body.length());
            if (part < 0L) {
                return -1L;
            }
            millis = fraction == 1 ? part * 100L : (fraction == 2 ? part * 10L : part);
        }
        return (minutes * 60L + seconds) * 1000L + millis;
    }

    public static int active(List<Line> lines, long position) {
        if (lines == null || lines.isEmpty() || lines.get((int)0).at == -1L || position < lines.get((int)0).at) {
            return -1;
        }
        int low = 0;
        int high = lines.size() - 1;
        while (low < high) {
            int middle = low + high + 1 >>> 1;
            if (lines.get((int)middle).at <= position) {
                low = middle;
                continue;
            }
            high = middle - 1;
        }
        return low;
    }

    private static long digits(String text, int from, int to) {
        if (from >= to) {
            return -1L;
        }
        long value = 0L;
        for (int i = from; i < to; ++i) {
            char c = text.charAt(i);
            if (c < '0' || c > '9') {
                return -1L;
            }
            value = value * 10L + (long)(c - 48);
        }
        return value;
    }

    static String clean(String raw) {
        StringBuilder out = new StringBuilder();
        boolean gap = false;
        int i = 0;
        while (i < raw.length()) {
            int close;
            char c = raw.charAt(i);
            if (c == '<' && (close = raw.indexOf(62, i)) > i && Lrc.stamp(raw.substring(i + 1, close)) >= 0L) {
                i = close + 1;
                continue;
            }
            ++i;
            if (c <= ' ' || c == '\u007f' || c == '\u00a7') {
                gap = out.length() > 0;
                continue;
            }
            if (gap) {
                out.append(' ');
                gap = false;
            }
            out.append(c);
        }
        if (out.length() > 160) {
            int cut = Character.isHighSurrogate(out.charAt(159)) ? 159 : 160;
            out.setLength(cut);
        }
        return out.toString();
    }

    private static List<Line> squeeze(List<Line> lines) {
        ArrayList<Line> out = new ArrayList<Line>();
        for (Line line : lines) {
            boolean afterGap;
            boolean bl = afterGap = out.isEmpty() || ((Line)out.get(out.size() - 1)).gap();
            if (line.gap() && afterGap) continue;
            out.add(line);
        }
        while (!out.isEmpty() && ((Line)out.get(out.size() - 1)).gap() && ((Line)out.get((int)(out.size() - 1))).at == -1L) {
            out.remove(out.size() - 1);
        }
        return out;
    }

    private static boolean hasWords(List<Line> lines) {
        for (Line line : lines) {
            if (line.gap()) continue;
            return true;
        }
        return false;
    }

    public static final class Lyrics {
        public static final Lyrics NONE = new Lyrics(Collections.emptyList(), false);
        public final List<Line> lines;
        public final boolean synced;

        Lyrics(List<Line> lines, boolean synced) {
            this.lines = Collections.unmodifiableList(new ArrayList<Line>(lines));
            this.synced = synced && !lines.isEmpty();
        }

        public boolean empty() {
            return this.lines.isEmpty();
        }
    }

    public static final class Line {
        public final long at;
        public final String text;

        public Line(long at, String text) {
            this.at = at;
            this.text = text == null ? "" : text;
        }

        public boolean gap() {
            return this.text.isEmpty();
        }
    }
}

