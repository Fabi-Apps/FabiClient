/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.combat;

public final class CombatTag {
    private static volatile State server;
    private static volatile State chat;
    private static volatile State local;

    private CombatTag() {
    }

    public static State current(long now) {
        State fromServer = server;
        if (fromServer != null) {
            return fromServer.open(now) ? fromServer : null;
        }
        State fromChat = chat;
        if (fromChat != null && fromChat.open(now)) {
            return fromChat;
        }
        State fromLocal = local;
        return fromLocal != null && fromLocal.open(now) ? fromLocal : null;
    }

    public static boolean serverDriven() {
        return server != null;
    }

    public static State server() {
        return server;
    }

    public static State chat() {
        return chat;
    }

    public static State local() {
        return local;
    }

    public static void fromServer(State state) {
        server = state;
    }

    public static void fromChat(State state) {
        chat = state;
    }

    public static void fromLocal(State state) {
        local = state;
    }

    public static void reset() {
        server = null;
        chat = null;
        local = null;
    }

    public static final class State {
        public final long since;
        public final long until;
        public final Source source;
        public final String opponent;

        public State(long since, long until, Source source, String opponent) {
            this.since = since;
            this.until = until;
            this.source = source;
            this.opponent = opponent == null ? "" : opponent;
        }

        public long remaining(long now) {
            return Math.max(0L, this.until - now);
        }

        public boolean open(long now) {
            return this.until > now;
        }
    }

    public static enum Source {
        SERVER,
        CHAT,
        LOCAL;

    }
}

