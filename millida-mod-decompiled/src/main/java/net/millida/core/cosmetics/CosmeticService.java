/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.millida.core.cache.TimedCache;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.cosmetics.CosmeticSource;
import net.millida.core.cosmetics.PlayerBadge;
import net.millida.core.cosmetics.PlayerFlair;
import net.millida.core.platform.Scheduler;
import net.millida.core.telemetry.ModTelemetry;

public final class CosmeticService {
    public static final long WATCH_MILLIS = 120000L;
    public static final long LIVE_UNCOVERED_REFRESH_MILLIS = 300000L;
    public static final long RETRY_FIRST_MILLIS = 5000L;
    public static final long RETRY_MAX_MILLIS = 120000L;
    public static final long CATCH_UP_SPREAD_MILLIS = 30000L;
    private static final Predicate<UUID> NOBODY_KNOWN = new Predicate<UUID>(){

        @Override
        public boolean test(UUID player) {
            return false;
        }
    };
    private static final Live NOTHING_LIVE = new Live(){

        @Override
        public boolean covers(UUID player) {
            return false;
        }
    };
    private final List<CosmeticSource> sources;
    private final TimedCache<UUID, CosmeticSet> cache;
    private final Scheduler scheduler;
    private final TimedCache.Clock clock;
    private final Set<UUID> pending = Collections.newSetFromMap(new ConcurrentHashMap());
    private final Set<UUID> inFlight = Collections.newSetFromMap(new ConcurrentHashMap());
    private final Map<UUID, Long> heldUntil = new ConcurrentHashMap<UUID, Long>();
    private final Map<UUID, Long> askedAt = new ConcurrentHashMap<UUID, Long>();
    private final Map<UUID, Long> answeredAt = new ConcurrentHashMap<UUID, Long>();
    private volatile Live live = NOTHING_LIVE;
    private volatile Predicate<UUID> strangers = NOBODY_KNOWN;
    private final long negativeTtlMillis;
    private final long flushIntervalMillis;
    private volatile long lastFlush;
    private final Share share;
    private final Object retryLock = new Object();
    private int failedInARow;
    private volatile long retryNotBefore;
    private volatile long catchUpAt;
    private static final Share RANDOM_SHARE = new Share(){

        @Override
        public double next() {
            return Math.random();
        }
    };

    public CosmeticService(List<CosmeticSource> sources, TimedCache<UUID, CosmeticSet> cache, Scheduler scheduler) {
        this(sources, cache, scheduler, 60000L, 500L, new TimedCache.Clock(){

            @Override
            public long millis() {
                return System.currentTimeMillis();
            }
        });
    }

    public CosmeticService(List<CosmeticSource> sources, TimedCache<UUID, CosmeticSet> cache, Scheduler scheduler, long negativeTtlMillis, long flushIntervalMillis, TimedCache.Clock clock) {
        this(sources, cache, scheduler, negativeTtlMillis, flushIntervalMillis, clock, RANDOM_SHARE);
    }

    public CosmeticService(List<CosmeticSource> sources, TimedCache<UUID, CosmeticSet> cache, Scheduler scheduler, long negativeTtlMillis, long flushIntervalMillis, TimedCache.Clock clock, Share share) {
        this.sources = new ArrayList<CosmeticSource>(sources);
        this.cache = cache;
        this.scheduler = scheduler;
        this.negativeTtlMillis = negativeTtlMillis;
        this.flushIntervalMillis = flushIntervalMillis;
        this.clock = clock;
        this.share = share == null ? RANDOM_SHARE : share;
        this.lastFlush = clock.millis();
    }

    public static long retryDelayMillis(int failures, double share) {
        if (failures <= 0) {
            return 0L;
        }
        long ceiling = 5000L;
        for (int i = 1; i < failures && ceiling < 120000L; ceiling *= 2L, ++i) {
        }
        ceiling = Math.min(ceiling, 120000L);
        double clamped = Math.max(0.0, Math.min(1.0, share));
        return ceiling / 2L + Math.round(clamped * (double)(ceiling / 2L));
    }

    public long retryNotBefore() {
        return this.retryNotBefore;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void settle(boolean failed) {
        Object object = this.retryLock;
        synchronized (object) {
            if (failed) {
                ++this.failedInARow;
                this.retryNotBefore = this.clock.millis() + CosmeticService.retryDelayMillis(this.failedInARow, this.share.next());
            } else {
                this.failedInARow = 0;
                this.retryNotBefore = 0L;
            }
        }
    }

    public void strangers(Predicate<UUID> value) {
        this.strangers = value == null ? NOBODY_KNOWN : value;
    }

    public void live(Live value) {
        this.live = value == null ? NOTHING_LIVE : value;
    }

    public CosmeticSet peek(UUID player) {
        if (player == null) {
            return null;
        }
        this.askedAt.put(player, this.clock.millis());
        CosmeticSet known = this.cache.peekAny(player);
        if (!(this.cache.fresh(player) || known != null && this.answeredOverSocket(player))) {
            this.enqueue(player);
        }
        return known == null || known.isEmpty() ? null : known;
    }

    private boolean answeredOverSocket(UUID player) {
        Long at = this.answeredAt.get(player);
        if (at == null) {
            return false;
        }
        if (this.live.covers(player)) {
            return true;
        }
        return this.live.socketLive() && this.clock.millis() - at < 300000L;
    }

    public boolean known(UUID player) {
        return player != null && this.cache.peekAny(player) != null;
    }

    public void hold(UUID player, long millis) {
        if (player != null) {
            this.heldUntil.put(player, this.clock.millis() + Math.max(0L, millis));
        }
    }

    private boolean held(UUID player) {
        Long until = this.heldUntil.get(player);
        if (until == null) {
            return false;
        }
        if (this.clock.millis() >= until) {
            this.heldUntil.remove(player);
            return false;
        }
        return true;
    }

    public PlayerBadge badgeOf(UUID player) {
        CosmeticSet set = this.peek(player);
        return set == null ? PlayerBadge.NONE : set.badge();
    }

    public String markOf(UUID player) {
        CosmeticSet set = this.peek(player);
        return set == null ? null : set.mark();
    }

    public PlayerFlair flairOf(UUID player) {
        CosmeticSet set = this.peek(player);
        return set == null ? PlayerFlair.NONE : set.flair();
    }

    public void enqueue(UUID player) {
        if (player == null || this.inFlight.contains(player) || this.held(player)) {
            return;
        }
        if (this.strangers.test(player)) {
            this.cache.putFor(player, CosmeticSet.EMPTY, this.negativeTtlMillis);
            return;
        }
        this.pending.add(player);
    }

    public void accept(UUID player, CosmeticSet set) {
        if (player == null) {
            return;
        }
        this.pending.remove(player);
        this.cache.put(player, set == null ? CosmeticSet.EMPTY : set);
        this.answeredAt.put(player, this.clock.millis());
    }

    public void published(UUID player, CosmeticSet set) {
        if (player != null && !this.held(player)) {
            this.accept(player, set);
        }
    }

    public List<UUID> watched(long now, int limit) {
        ArrayList<Map.Entry<UUID, Long>> recent = new ArrayList<Map.Entry<UUID, Long>>();
        for (Map.Entry<UUID, Long> entry : this.askedAt.entrySet()) {
            if (now - entry.getValue() >= 120000L) {
                this.askedAt.remove(entry.getKey(), entry.getValue());
                this.answeredAt.remove(entry.getKey());
                continue;
            }
            recent.add(entry);
        }
        Collections.sort(recent, new Comparator<Map.Entry<UUID, Long>>(){

            @Override
            public int compare(Map.Entry<UUID, Long> left, Map.Entry<UUID, Long> right) {
                int byTime = Long.compare(right.getValue(), left.getValue());
                return byTime != 0 ? byTime : left.getKey().compareTo(right.getKey());
            }
        });
        ArrayList<UUID> out = new ArrayList<UUID>();
        for (int i = 0; i < recent.size() && out.size() < limit; ++i) {
            out.add((UUID)((Map.Entry)recent.get(i)).getKey());
        }
        return out;
    }

    public void refreshWatched() {
        this.catchUpAt = this.clock.millis() + Math.round(Math.max(0.0, Math.min(1.0, this.share.next())) * 30000.0);
    }

    private void catchUpIfDue(long now) {
        long due = this.catchUpAt;
        if (due == 0L || now < due) {
            return;
        }
        this.catchUpAt = 0L;
        for (UUID player : this.askedAt.keySet()) {
            if (!this.answeredAt.containsKey(player) || this.live.recovered(player)) continue;
            this.enqueue(player);
        }
    }

    public void invalidate(UUID player) {
        if (player != null) {
            this.cache.invalidate(player);
            this.pending.remove(player);
            this.heldUntil.remove(player);
            this.answeredAt.remove(player);
        }
    }

    public void invalidateAll() {
        this.cache.clear();
        this.pending.clear();
        this.heldUntil.clear();
        this.askedAt.clear();
        this.answeredAt.clear();
    }

    public int pendingCount() {
        return this.pending.size();
    }

    public boolean tick() {
        long now = this.clock.millis();
        this.catchUpIfDue(now);
        if (this.pending.isEmpty() || now - this.lastFlush < this.flushIntervalMillis) {
            return false;
        }
        this.lastFlush = now;
        return this.flush();
    }

    public boolean flush() {
        if (this.pending.isEmpty() || this.clock.millis() < this.retryNotBefore) {
            return false;
        }
        ArrayList<UUID> batch = new ArrayList<UUID>(new LinkedHashSet<UUID>(this.pending));
        if (batch.size() > 64) {
            batch = new ArrayList(batch.subList(0, 64));
        }
        this.pending.removeAll(batch);
        this.inFlight.addAll(batch);
        final List<UUID> request = Collections.unmodifiableList(batch);
        this.scheduler.runOffThread(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                try {
                    boolean[] failed = new boolean[1];
                    Map answers = CosmeticService.this.collect(request, failed);
                    CosmeticService.this.settle(failed[0]);
                    for (UUID player : request) {
                        if (CosmeticService.this.held(player)) continue;
                        CosmeticSet set = (CosmeticSet)answers.get(player);
                        CosmeticSet before = (CosmeticSet)CosmeticService.this.cache.peekAny(player);
                        if (set == null && failed[0]) {
                            CosmeticService.this.answeredAt.remove(player);
                        } else {
                            CosmeticService.this.answeredAt.put(player, CosmeticService.this.clock.millis());
                        }
                        if (set == null && failed[0] && before != null) {
                            CosmeticService.this.cache.putFor(player, before, CosmeticService.this.negativeTtlMillis);
                            continue;
                        }
                        if (set == null || set.isEmpty()) {
                            CosmeticService.this.cache.putFor(player, CosmeticSet.EMPTY, CosmeticService.this.negativeTtlMillis);
                            continue;
                        }
                        CosmeticService.this.cache.put(player, set);
                    }
                }
                finally {
                    CosmeticService.this.inFlight.removeAll(request);
                }
            }
        });
        return true;
    }

    public Map<UUID, CosmeticSet> collect(List<UUID> players) {
        return this.collect(players, new boolean[1]);
    }

    private Map<UUID, CosmeticSet> collect(List<UUID> players, boolean[] failed) {
        HashMap<UUID, CosmeticSet> merged = new HashMap<UUID, CosmeticSet>();
        ArrayList<UUID> missing = new ArrayList<UUID>(players);
        for (CosmeticSource source : this.sources) {
            Map<UUID, CosmeticSet> answer;
            if (missing.isEmpty()) break;
            if (!source.available()) continue;
            try {
                answer = source.fetch(new ArrayList<UUID>(missing));
            }
            catch (RuntimeException e) {
                ModTelemetry.error("network", e);
                failed[0] = true;
                continue;
            }
            for (Map.Entry<UUID, CosmeticSet> entry : answer.entrySet()) {
                if (entry.getValue() == null || entry.getValue().isEmpty()) continue;
                merged.put(entry.getKey(), entry.getValue());
            }
            missing.removeAll(merged.keySet());
        }
        return Collections.unmodifiableMap(merged);
    }

    public static interface Share {
        public double next();
    }

    public static interface Live {
        public boolean covers(UUID var1);

        default public boolean socketLive() {
            return false;
        }

        default public boolean recovered(UUID player) {
            return false;
        }
    }
}

