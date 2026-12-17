/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.chat;

public final class ChatSource {
    public static final ChatSource SERVER = new ChatSource(Kind.SERVER, "", "");
    public static final ChatSource MILLIDA = new ChatSource(Kind.MILLIDA, "", "");
    public static final ChatSource PARTY = new ChatSource(Kind.PARTY, "", "");
    public final Kind kind;
    public final String key;
    public final String label;

    private ChatSource(Kind kind, String key, String label) {
        this.kind = kind;
        this.key = key;
        this.label = label;
    }

    public static ChatSource friend(String userId, String nick) {
        return new ChatSource(Kind.FRIEND, userId == null ? "" : userId, nick == null ? "" : nick);
    }

    public boolean equals(Object other) {
        if (!(other instanceof ChatSource)) {
            return false;
        }
        ChatSource that = (ChatSource)other;
        return this.kind == that.kind && this.key.equals(that.key);
    }

    public int hashCode() {
        return this.kind.hashCode() * 31 + this.key.hashCode();
    }

    public String toString() {
        return this.key.isEmpty() ? this.kind.name() : this.kind.name() + ":" + this.key;
    }

    public static enum Kind {
        SERVER,
        MILLIDA,
        FRIEND,
        PARTY;

    }
}

