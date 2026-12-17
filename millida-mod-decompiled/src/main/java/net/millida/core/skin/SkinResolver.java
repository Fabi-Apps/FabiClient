/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import net.millida.core.cache.TimedCache;
import net.millida.core.platform.Scheduler;
import net.millida.core.skin.PlayerIdentity;
import net.millida.core.skin.SkinProfile;
import net.millida.core.skin.SkinSource;
import net.millida.core.telemetry.ModTelemetry;

public final class SkinResolver {
    static final long BATCH_WINDOW_MILLIS = 300L;
    private static final Map<SkinSource, Map<UUID, SkinProfile>> NO_BATCH = Collections.emptyMap();
    private final List<SkinSource> sources;
    private final TimedCache<UUID, SkinProfile> cache;
    private final Scheduler scheduler;
    private final Set<UUID> inFlight = Collections.newSetFromMap(new ConcurrentHashMap());
    private final List<Listener> listeners = new ArrayList<Listener>();
    private final long negativeTtlMillis;
    private final boolean allowNameLookup;
    private final long batchWindowMillis;
    private final Queue<PlayerIdentity> queued = new ConcurrentLinkedQueue<PlayerIdentity>();
    private final AtomicBoolean draining = new AtomicBoolean();
    private final Runnable drain = new Runnable(){

        @Override
        public void run() {
            SkinResolver.this.drainQueued();
        }
    };

    public SkinResolver(List<SkinSource> sources, TimedCache<UUID, SkinProfile> cache, Scheduler scheduler) {
        this(sources, cache, scheduler, 120000L, false);
    }

    public SkinResolver(List<SkinSource> sources, TimedCache<UUID, SkinProfile> cache, Scheduler scheduler, long negativeTtlMillis, boolean allowNameLookup) {
        this(sources, cache, scheduler, negativeTtlMillis, allowNameLookup, 300L);
    }

    SkinResolver(List<SkinSource> sources, TimedCache<UUID, SkinProfile> cache, Scheduler scheduler, long negativeTtlMillis, boolean allowNameLookup, long batchWindowMillis) {
        this.sources = new ArrayList<SkinSource>(sources);
        this.cache = cache;
        this.scheduler = scheduler;
        this.negativeTtlMillis = negativeTtlMillis;
        this.allowNameLookup = allowNameLookup;
        this.batchWindowMillis = batchWindowMillis;
    }

    public List<SkinSource> sources() {
        return Collections.unmodifiableList(this.sources);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void onResolved(Listener listener) {
        List<Listener> list = this.listeners;
        synchronized (list) {
            this.listeners.add(listener);
        }
    }

    public SkinProfile cached(UUID uuid) {
        if (uuid == null) {
            return null;
        }
        SkinProfile profile = this.cache.get(uuid);
        return profile == null || profile.isEmpty() ? null : profile;
    }

    public SkinProfile peek(PlayerIdentity identity) {
        if (identity == null || identity.uuid() == null) {
            return null;
        }
        SkinProfile known = this.cache.get(identity.uuid());
        if (known == null && !this.cache.knows(identity.uuid())) {
            this.request(identity);
            return null;
        }
        return known == null || known.isEmpty() ? null : known;
    }

    public void request(PlayerIdentity identity) {
        if (identity == null || identity.uuid() == null) {
            return;
        }
        if (!this.inFlight.add(identity.uuid())) {
            return;
        }
        if (!this.batching()) {
            this.resolveLater(identity, NO_BATCH);
            return;
        }
        this.queued.add(identity);
        if (this.draining.compareAndSet(false, true)) {
            this.scheduler.runOffThread(this.drain);
        }
    }

    private boolean batching() {
        for (SkinSource source : this.sources) {
            if (!source.enabled() || !source.batches()) continue;
            return true;
        }
        return false;
    }

    private void drainQueued() {
        PlayerIdentity next;
        if (this.batchWindowMillis > 0L) {
            try {
                Thread.sleep(this.batchWindowMillis);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        ArrayList<PlayerIdentity> batch = new ArrayList<PlayerIdentity>();
        while (batch.size() < 256 && (next = this.queued.poll()) != null) {
            batch.add(next);
        }
        this.draining.set(false);
        if (!this.queued.isEmpty() && this.draining.compareAndSet(false, true)) {
            this.scheduler.runOffThread(this.drain);
        }
        if (batch.isEmpty()) {
            return;
        }
        IdentityHashMap<SkinSource, Map<UUID, SkinProfile>> answers = new IdentityHashMap<SkinSource, Map<UUID, SkinProfile>>();
        for (SkinSource source : this.sources) {
            if (!source.enabled() || !source.batches()) continue;
            try {
                Map<UUID, SkinProfile> answer = source.fetchBatch(batch);
                if (answer == null) continue;
                answers.put(source, answer);
            }
            catch (RuntimeException e) {
                ModTelemetry.error("skin", e);
                answers.put(source, Collections.emptyMap());
            }
        }
        for (PlayerIdentity identity : batch) {
            this.resolveLater(identity, answers);
        }
    }

    private void resolveLater(final PlayerIdentity identity, final Map<SkinSource, Map<UUID, SkinProfile>> answers) {
        this.scheduler.runOffThread(new Runnable(){

            @Override
            public void run() {
                try {
                    SkinProfile profile = SkinResolver.this.collect(identity, answers);
                    SkinResolver.this.notifyListeners(identity);
                    if (profile.isEmpty()) {
                        SkinResolver.this.cache.putFor(identity.uuid(), SkinProfile.EMPTY, SkinResolver.this.negativeTtlMillis);
                    } else {
                        SkinResolver.this.cache.put(identity.uuid(), profile);
                    }
                }
                finally {
                    SkinResolver.this.inFlight.remove(identity.uuid());
                }
            }
        });
    }

    public SkinProfile collect(PlayerIdentity identity) {
        return this.collect(identity, NO_BATCH);
    }

    private SkinProfile collect(PlayerIdentity identity, Map<SkinSource, Map<UUID, SkinProfile>> answers) {
        SkinProfile merged = SkinProfile.EMPTY;
        for (SkinSource source : this.sources) {
            SkinProfile answer;
            if (!source.enabled() || source.resolvesByName() && !this.allowNameLookup) continue;
            Map<UUID, SkinProfile> batched = answers.get(source);
            try {
                answer = batched != null ? batched.get(identity.uuid()) : source.fetch(identity);
            }
            catch (RuntimeException e) {
                ModTelemetry.error("skin", e);
                answer = null;
            }
            if (answer == null || (merged = merged.isEmpty() ? answer : merged.merge(answer)).skin() == null || merged.cape() == null) continue;
            break;
        }
        return merged;
    }

    public void invalidate(UUID uuid) {
        if (uuid != null) {
            this.cache.invalidate(uuid);
        }
    }

    public void refresh(UUID uuid) {
        if (uuid == null) {
            return;
        }
        for (SkinSource source : this.sources) {
            source.forgetAbsence(uuid);
        }
        this.cache.invalidate(uuid);
    }

    public void invalidateAll() {
        this.cache.clear();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void notifyListeners(PlayerIdentity identity) {
        ArrayList<Listener> copy;
        List<Listener> list = this.listeners;
        synchronized (list) {
            copy = new ArrayList<Listener>(this.listeners);
        }
        for (Listener listener : copy) {
            try {
                listener.resolved(identity);
            }
            catch (RuntimeException runtimeException) {}
        }
    }

    public static interface Listener {
        public void resolved(PlayerIdentity var1);
    }
}

