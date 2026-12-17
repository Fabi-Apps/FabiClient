/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.chat;

import net.millida.core.chat.ChatSource;

public final class ChatLine {
    public final long seq;
    public final ChatSource source;
    public final String text;
    public final long at;
    final int count;
    boolean superseded;

    ChatLine(long seq, ChatSource source, String text, long at, int count) {
        this.seq = seq;
        this.source = source;
        this.text = text;
        this.at = at;
        this.count = count;
    }

    public int count() {
        return this.count;
    }

    public boolean superseded() {
        return this.superseded;
    }
}

