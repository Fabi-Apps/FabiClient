/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class CommandGuard {
    private static final Set<String> CLEAR = CommandGuard.words("clear", "clearinventory", "ci", "eclear", "clean", "eclean", "clearinvent", "eclearinventory");
    private static final Set<String> KILL = CommandGuard.words("kill", "suicide", "ekill", "esuicide", "killall", "ekillall", "butcher");
    private static final Set<String> ADMIN = CommandGuard.words("op", "deop", "ban", "ban-ip", "banip", "tempban", "ipban", "pardon", "pardon-ip", "unban", "kick", "stop", "restart", "reload", "rl", "whitelist", "save-off", "difficulty", "gamerule", "deleteworld", "mvdelete", "mvremove", "rg", "region");
    static final long SAME_SEND_MILLIS = 50L;
    private String pending;
    private long pendingAt;
    private String checked;
    private long checkedAt;
    private boolean verdict;

    private static Set<String> words(String ... values) {
        return new HashSet<String>(Arrays.asList(values));
    }

    public static Kind kind(String line) {
        if (line == null) {
            return null;
        }
        String text = line.trim().toLowerCase(Locale.ROOT);
        if (!text.startsWith("/") || text.length() < 2) {
            return null;
        }
        if (text.startsWith("//")) {
            return text.length() > 2 ? Kind.WORLD_EDIT : null;
        }
        String root = text.substring(1).split("\\s+", 2)[0];
        int colon = root.indexOf(58);
        if (colon >= 0) {
            root = root.substring(colon + 1);
        }
        if (CLEAR.contains(root)) {
            return Kind.CLEAR;
        }
        if (KILL.contains(root)) {
            return Kind.KILL;
        }
        return ADMIN.contains(root) ? Kind.ADMIN : null;
    }

    public synchronized boolean confirmed(String line, long now, long windowMillis) {
        String text = line.trim();
        if (text.equals(this.checked) && now >= this.checkedAt && now - this.checkedAt <= 50L) {
            return this.verdict;
        }
        this.checked = text;
        this.checkedAt = now;
        if (text.equals(this.pending) && now >= this.pendingAt && now - this.pendingAt <= windowMillis) {
            this.pending = null;
            this.verdict = true;
            return true;
        }
        this.pending = text;
        this.pendingAt = now;
        this.verdict = false;
        return false;
    }

    public static String root(String line) {
        return line.trim().split("\\s+", 2)[0];
    }

    public static enum Kind {
        CLEAR("clear"),
        KILL("kill"),
        ADMIN("admin"),
        WORLD_EDIT("worldEdit");

        public final String option;

        private Kind(String option) {
            this.option = option;
        }
    }
}

