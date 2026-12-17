/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.irc;

public final class IrcMessage {
    public final long id;
    public final String userId;
    public final String nick;
    public final String text;
    public final long ts;

    public IrcMessage(long id, String userId, String nick, String text, long ts) {
        this.id = id;
        this.userId = userId;
        this.nick = nick;
        this.text = text;
        this.ts = ts;
    }
}

