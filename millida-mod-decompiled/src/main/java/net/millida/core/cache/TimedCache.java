/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cache;

import java.util.LinkedHashMap;
import java.util.Map;

public final class TimedCache<K, V> {
    private static final Clock SYSTEM_CLOCK = new Clock(){

        @Override
        public long millis() {
            return System.currentTimeMillis();
        }
    };
    private final long ttlMillis;
    private final int capacity;
    private final Clock clock;
    private final LinkedHashMap<K, Slot<V>> entries;

    public TimedCache(long ttlMillis, int capacity) {
        this(ttlMillis, capacity, SYSTEM_CLOCK);
    }

    public TimedCache(long ttlMillis, int capacity, Clock clock) {
        this.ttlMillis = Math.max(0L, ttlMillis);
        this.capacity = Math.max(1, capacity);
        this.clock = clock;
        this.entries = new LinkedHashMap<K, Slot<V>>(16, 0.75f, true){

            @Override
            protected boolean removeEldestEntry(Map.Entry<K, Slot<V>> eldest) {
                return this.size() > TimedCache.this.capacity;
            }
        };
    }

    public synchronized V get(K key) {
        Slot<V> entry = this.entries.get(key);
        if (entry == null) {
            return null;
        }
        if (this.clock.millis() >= entry.expiresAt) {
            this.entries.remove(key);
            return null;
        }
        return entry.value;
    }

    public synchronized boolean knows(K key) {
        Slot<V> entry = this.entries.get(key);
        if (entry == null) {
            return false;
        }
        if (this.clock.millis() >= entry.expiresAt) {
            this.entries.remove(key);
            return false;
        }
        return true;
    }

    public synchronized V peekAny(K key) {
        Slot<V> entry = this.entries.get(key);
        return entry == null ? null : (V)entry.value;
    }

    public synchronized boolean fresh(K key) {
        Slot<V> entry = this.entries.get(key);
        return entry != null && this.clock.millis() < entry.expiresAt;
    }

    public synchronized void put(K key, V value) {
        this.entries.put(key, new Slot<V>(value, this.clock.millis() + this.ttlMillis));
    }

    public synchronized void putFor(K key, V value, long ttl) {
        this.entries.put(key, new Slot<V>(value, this.clock.millis() + Math.max(0L, ttl)));
    }

    public synchronized void invalidate(K key) {
        this.entries.remove(key);
    }

    public synchronized void clear() {
        this.entries.clear();
    }

    public synchronized int size() {
        return this.entries.size();
    }

    public static interface Clock {
        public long millis();
    }

    private static final class Slot<V> {
        final V value;
        final long expiresAt;

        Slot(V value, long expiresAt) {
            this.value = value;
            this.expiresAt = expiresAt;
        }
    }
}

