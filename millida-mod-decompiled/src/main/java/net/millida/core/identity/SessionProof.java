/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.identity;

import net.millida.core.voice.VoiceLog;
import net.millida.core.voice.session.TicketClient;

public final class SessionProof {
    static final long FRESH_MILLIS = 100000L;
    private final Challenges challenges;
    private final Clock clock;
    private Attempt current = new Attempt(null);

    public SessionProof(Challenges challenges, Clock clock) {
        this.challenges = challenges;
        this.clock = clock;
    }

    public synchronized void connected(String connection) {
        Attempt existing = this.current;
        if (existing != null && existing.open && SessionProof.same(existing.connection, connection)) {
            return;
        }
        if (existing != null) {
            existing.open = false;
        }
        this.current = new Attempt(connection);
    }

    public synchronized void disconnected() {
        Attempt existing = this.current;
        if (existing != null) {
            existing.open = false;
        }
        this.current = null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public Proof obtain(Session session) {
        Attempt attempt;
        Object object = this;
        synchronized (object) {
            attempt = this.current;
        }
        if (attempt == null || session == null) {
            return Proof.NONE;
        }
        object = attempt;
        synchronized (object) {
            if (!attempt.done) {
                this.prove(attempt, session);
            }
            if (!attempt.done) {
                return Proof.NONE;
            }
            return new Proof(attempt.challenge, attempt.nonce, attempt.joined, this.clock.millis() - attempt.requestedAt >= 100000L);
        }
    }

    private void prove(Attempt attempt, Session session) {
        long requestedAt = this.clock.millis();
        String challenge = this.challenges.challenge();
        if (challenge == null || !attempt.open) {
            return;
        }
        String nonce = TicketClient.newNonce();
        boolean joined = SessionProof.join(session, TicketClient.joinServerId(challenge, nonce));
        attempt.challenge = challenge;
        attempt.nonce = nonce;
        attempt.joined = joined;
        attempt.requestedAt = requestedAt;
        attempt.done = true;
    }

    private static boolean join(Session session, String serverId) {
        try {
            return session.join(serverId);
        }
        catch (RuntimeException failed) {
            return false;
        }
        catch (LinkageError missing) {
            VoiceLog.once("join session", missing);
            return false;
        }
    }

    private static boolean same(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    private static final class Attempt {
        final String connection;
        volatile boolean open = true;
        boolean done;
        String challenge;
        String nonce;
        boolean joined;
        long requestedAt;

        Attempt(String connection) {
            this.connection = connection;
        }
    }

    public static interface Challenges {
        public String challenge();
    }

    public static interface Clock {
        public long millis();
    }

    public static final class Proof {
        static final Proof NONE = new Proof(null, null, false, false);
        public final String challenge;
        public final String nonce;
        public final boolean joined;
        public final boolean stale;

        Proof(String challenge, String nonce, boolean joined, boolean stale) {
            this.challenge = challenge;
            this.nonce = nonce;
            this.joined = joined;
            this.stale = stale;
        }

        public String challengeToSend() {
            return this.joined && !this.stale ? this.challenge : null;
        }

        public String nonceToSend() {
            return this.joined && !this.stale ? this.nonce : null;
        }
    }

    public static interface Session {
        public boolean join(String var1);
    }
}

