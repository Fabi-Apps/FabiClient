/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hosting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import net.millida.core.text.SafeText;

public final class HostingConsole {
    public static final int MAX_LINES = 400;
    static final int LINE_MAX = 400;
    public static final int TEXT = -3092272;
    public static final int WARN = -10166;
    public static final int ERROR = -38037;
    private static final Pattern ANSI = Pattern.compile("\u001b\\[[0-9;?]*[A-Za-z]");
    private static final Pattern NOISE = Pattern.compile("^\\s*(\\[init\\]|\\[mc-image-helper\\]|Starting org\\.bukkit|\\*\\*\\* |WARNING: |OpenJDK|Picked up |\\d{4}-\\d{2}-\\d{2}T[\\d:.]+Z\\s+(\\w+\\s+)?(mc-server-runner|mc-image-helper|ServerMain)\\b)");
    private static final Pattern WARN_LINE = Pattern.compile("(?i)(/WARN\\]|\\bWARN(ING)?\\b)");
    private static final Pattern ERROR_LINE = Pattern.compile("(?i)(/ERROR\\]|/FATAL\\]|\\bERROR\\b|Exception)");
    private final List<String> lines = new ArrayList<String>();
    private List<String> window = Collections.emptyList();

    public int take(List<String> raw) {
        List<String> fresh = HostingConsole.clean(raw);
        int overlap = HostingConsole.overlap(this.window, fresh);
        int added = 0;
        if (overlap == 0 && !this.window.isEmpty() && !fresh.isEmpty() && HostingConsole.contains(this.window, fresh)) {
            this.window = fresh;
            return 0;
        }
        for (int i = overlap; i < fresh.size(); ++i) {
            this.lines.add(fresh.get(i));
            ++added;
        }
        this.window = fresh;
        this.trim();
        return added;
    }

    public List<String> lines() {
        return Collections.unmodifiableList(this.lines);
    }

    public void clear() {
        this.lines.clear();
        this.window = Collections.emptyList();
    }

    public static int colour(String line) {
        if (ERROR_LINE.matcher(line).find()) {
            return -38037;
        }
        if (WARN_LINE.matcher(line).find()) {
            return -10166;
        }
        return -3092272;
    }

    static List<String> clean(List<String> raw) {
        ArrayList<String> out = new ArrayList<String>(raw.size());
        for (String line : raw) {
            String text;
            String plain = ANSI.matcher(line).replaceAll("");
            if (plain.trim().isEmpty() || NOISE.matcher(plain).find() || (text = SafeText.clean(plain, 400)).isEmpty()) continue;
            out.add(text);
        }
        return out;
    }

    static int overlap(List<String> before, List<String> after) {
        int max;
        for (int k = max = Math.min(before.size(), after.size()); k > 0; --k) {
            boolean same = true;
            int start = before.size() - k;
            for (int i = 0; i < k && same; ++i) {
                same = before.get(start + i).equals(after.get(i));
            }
            if (!same) continue;
            return k;
        }
        return 0;
    }

    private static boolean contains(List<String> outer, List<String> inner) {
        return Collections.indexOfSubList(outer, inner) >= 0;
    }

    private void trim() {
        int extra = this.lines.size() - 400;
        if (extra > 0) {
            this.lines.subList(0, extra).clear();
        }
    }
}

