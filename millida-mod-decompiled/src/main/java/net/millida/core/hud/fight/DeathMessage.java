/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.fight;

public final class DeathMessage {
    public static final String KEY_PREFIX = "death.";
    static final int MAX_LINE = 256;
    static final int SPEAKER_GAP = 2;
    public final String victim;
    public final String killer;

    DeathMessage(String victim, String killer) {
        this.victim = victim;
        this.killer = killer;
    }

    public static DeathMessage structured(String key, String[] args) {
        if (key == null || !key.startsWith(KEY_PREFIX) || args == null || args.length == 0) {
            return null;
        }
        String victim = DeathMessage.clean(args[0]);
        if (victim.isEmpty()) {
            return null;
        }
        String killer = args.length > 1 ? DeathMessage.clean(args[1]) : "";
        return new DeathMessage(victim, killer.isEmpty() ? null : killer);
    }

    public boolean creditedTo(String self) {
        return this.killer != null && DeathMessage.named(this.killer, self) && !DeathMessage.named(this.victim, self);
    }

    public boolean about(String name) {
        return DeathMessage.named(this.victim, name);
    }

    public static boolean credits(String line, String victim, String self) {
        if (line == null || line.length() > 256 || DeathMessage.blank(victim) || DeathMessage.blank(self) || victim.equals(self)) {
            return false;
        }
        int at = DeathMessage.word(line, victim, 0);
        if (at < 0 || DeathMessage.spoken(line, at, victim.length())) {
            return false;
        }
        return DeathMessage.word(line, self, at + victim.length()) >= 0;
    }

    public static boolean named(String text, String name) {
        return !DeathMessage.blank(text) && !DeathMessage.blank(name) && DeathMessage.word(text, name, 0) >= 0;
    }

    static int word(String text, String name, int from) {
        int at = text.indexOf(name, Math.max(0, from));
        while (at >= 0) {
            int end = at + name.length();
            if (!DeathMessage.namePart(text, at - 1) && !DeathMessage.namePart(text, end)) {
                return at;
            }
            at = text.indexOf(name, at + 1);
        }
        return -1;
    }

    private static boolean spoken(String line, int at, int length) {
        int end;
        if (at > 0 && line.charAt(at - 1) == '<') {
            return true;
        }
        for (int i = end = at + length; i < line.length() && i <= end + 2; ++i) {
            char c = line.charAt(i);
            if (c == ':' || c == '>') {
                return true;
            }
            if (c == ' ' || c == ']' || c == ')') continue;
            return false;
        }
        return false;
    }

    private static boolean namePart(String text, int index) {
        if (index < 0 || index >= text.length()) {
            return false;
        }
        char c = text.charAt(index);
        return Character.isLetterOrDigit(c) || c == '_';
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    private static boolean blank(String value) {
        return value == null || value.trim().isEmpty();
    }
}

