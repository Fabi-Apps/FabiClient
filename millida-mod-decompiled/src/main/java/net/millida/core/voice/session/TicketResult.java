/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.session;

import net.millida.core.voice.session.VoiceSession;

public final class TicketResult {
    public static final int NO_ANSWER = 0;
    private final VoiceSession session;
    private final int status;
    private final String message;

    private TicketResult(VoiceSession session, int status, String message) {
        this.session = session;
        this.status = status;
        this.message = message;
    }

    public static TicketResult issued(VoiceSession session) {
        if (session == null) {
            throw new IllegalArgumentException("an issued ticket needs a session");
        }
        return new TicketResult(session, 200, null);
    }

    public static TicketResult failed(int status, String message) {
        return new TicketResult(null, status, message);
    }

    public VoiceSession session() {
        return this.session;
    }

    public int status() {
        return this.status;
    }

    public String message() {
        return this.message;
    }
}

