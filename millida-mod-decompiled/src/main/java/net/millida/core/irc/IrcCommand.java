/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.irc;

import java.util.Locale;
import net.millida.core.text.SafeText;

public final class IrcCommand {
    public static final String COMMAND = "/irc";
    public static final String DOT_COMMAND = ".irc";
    public static final String DOT_HELP = ".help";
    public static final String PREFIX = "$";
    public static final int MAX_LENGTH = 256;
    static final int MAX_INPUT = 4096;
    public final Kind kind;
    public final String text;

    private IrcCommand(Kind kind, String text) {
        this.kind = kind;
        this.text = text;
    }

    public boolean ours() {
        return this.kind != Kind.NONE;
    }

    public static IrcCommand parse(String line, boolean toggleMode) {
        if (line == null) {
            return new IrcCommand(Kind.NONE, null);
        }
        String trimmed = line.trim();
        if (trimmed.equalsIgnoreCase(DOT_HELP)) {
            return new IrcCommand(Kind.CLIENT_HELP, null);
        }
        if (trimmed.startsWith(PREFIX)) {
            String rest = trimmed.substring(PREFIX.length()).trim();
            return rest.isEmpty() ? new IrcCommand(Kind.HELP, null) : IrcCommand.message(rest);
        }
        if (IrcCommand.isCommand(trimmed, COMMAND) || IrcCommand.isCommand(trimmed, DOT_COMMAND)) {
            String rest = trimmed.substring(COMMAND.length()).trim();
            if (rest.isEmpty()) {
                return new IrcCommand(Kind.HELP, null);
            }
            if (rest.toLowerCase(Locale.ROOT).equals("toggle")) {
                return new IrcCommand(Kind.TOGGLE, null);
            }
            return IrcCommand.message(rest);
        }
        if (toggleMode && !trimmed.isEmpty() && !trimmed.startsWith("/") && !trimmed.startsWith(".")) {
            return IrcCommand.message(trimmed);
        }
        return new IrcCommand(Kind.NONE, null);
    }

    static boolean isCommand(String trimmed, String command) {
        if (!trimmed.regionMatches(true, 0, command, 0, command.length())) {
            return false;
        }
        return trimmed.length() == command.length() || Character.isWhitespace(trimmed.charAt(command.length()));
    }

    private static IrcCommand message(String raw) {
        String text = SafeText.clean(raw.length() > 4096 ? raw.substring(0, 4096) : raw, 257);
        if (text.isEmpty()) {
            return new IrcCommand(Kind.HELP, null);
        }
        if (SafeText.length(text) > 256) {
            return new IrcCommand(Kind.TOO_LONG, null);
        }
        return new IrcCommand(Kind.SEND, text);
    }

    public static enum Kind {
        NONE,
        SEND,
        TOGGLE,
        HELP,
        CLIENT_HELP,
        TOO_LONG;

    }
}

