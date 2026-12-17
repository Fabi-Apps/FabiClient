/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.identity;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import net.millida.core.identity.SessionProof;

public final class PlayedProfileReporter {
    static final long FIRST_RETRY_MILLIS = 30000L;
    static final long MAX_RETRY_MILLIS = 1800000L;
    private final Api api;
    private final SessionProof proofs;
    private final Executor background;
    private final TokenCheck token;
    private final Reported reported;
    private final Clock clock;
    private final Set<UUID> done = new HashSet<UUID>();
    private final Set<UUID> running = new HashSet<UUID>();
    private final Map<UUID, Integer> failures = new HashMap<UUID, Integer>();
    private final Map<UUID, Long> retryAt = new HashMap<UUID, Long>();

    public PlayedProfileReporter(Api api, SessionProof proofs, Executor background, TokenCheck token, Reported reported, Clock clock) {
        this.api = api;
        this.proofs = proofs;
        this.background = background;
        this.token = token;
        this.reported = reported;
        this.clock = clock;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void joined(final UUID player, final String name, final SessionProof.Session session) {
        if (player == null || name == null || name.isEmpty() || !this.token.hasToken()) {
            return;
        }
        PlayedProfileReporter playedProfileReporter = this;
        synchronized (playedProfileReporter) {
            if (this.done.contains(player) || this.running.contains(player)) {
                return;
            }
            Long wait = this.retryAt.get(player);
            if (wait != null && this.clock.millis() < wait) {
                return;
            }
            this.running.add(player);
        }
        try {
            this.background.execute(new Runnable(){

                @Override
                public void run() {
                    PlayedProfileReporter.this.finished(player, PlayedProfileReporter.this.attempt(player, name, session));
                }
            });
        }
        catch (RejectedExecutionException shuttingDown) {
            PlayedProfileReporter playedProfileReporter2 = this;
            synchronized (playedProfileReporter2) {
                this.running.remove(player);
            }
        }
    }

    private int attempt(UUID player, String name, SessionProof.Session session) {
        try {
            SessionProof.Proof proof = this.proofs.obtain(session);
            return this.api.report(player, name, proof.challengeToSend(), proof.nonceToSend());
        }
        catch (RuntimeException failed) {
            return 0;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void finished(UUID player, int status) {
        boolean success = status >= 200 && status < 300;
        PlayedProfileReporter playedProfileReporter = this;
        synchronized (playedProfileReporter) {
            this.running.remove(player);
            if (success || PlayedProfileReporter.refused(status)) {
                this.done.add(player);
                this.failures.remove(player);
                this.retryAt.remove(player);
            } else {
                int count = this.failures.containsKey(player) ? this.failures.get(player) : 0;
                this.failures.put(player, count + 1);
                this.retryAt.put(player, this.clock.millis() + PlayedProfileReporter.retryDelay(count));
            }
        }
        if (success) {
            this.reported.reported(player);
        }
    }

    static boolean refused(int status) {
        return status == 400 || status == 403 || status == 404;
    }

    static long retryDelay(int failuresBefore) {
        int shift = Math.min(Math.max(failuresBefore, 0), 16);
        return Math.min(30000L << shift, 1800000L);
    }

    public static interface Api {
        public int report(UUID var1, String var2, String var3, String var4);
    }

    public static interface TokenCheck {
        public boolean hasToken();
    }

    public static interface Reported {
        public void reported(UUID var1);
    }

    public static interface Clock {
        public long millis();
    }
}

