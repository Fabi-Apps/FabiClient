/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class HiddenBlocks {
    private final ConcurrentHashMap<Long, AtomicInteger> blocks = new ConcurrentHashMap();
    private final ConcurrentHashMap<Long, Boolean> watched = new ConcurrentHashMap();
    private volatile boolean anyHidden;
    private volatile boolean anyWatched;

    public boolean hidden(long key) {
        Boolean seen;
        if (this.anyWatched && (seen = this.watched.get(key)) != null && !seen.booleanValue()) {
            this.watched.put(key, Boolean.TRUE);
        }
        if (!this.anyHidden) {
            return false;
        }
        AtomicInteger count = this.blocks.get(key);
        return count != null && count.get() > 0;
    }

    synchronized void hide(long key) {
        AtomicInteger count = this.blocks.get(key);
        if (count == null) {
            this.blocks.put(key, new AtomicInteger(1));
        } else {
            count.incrementAndGet();
        }
        this.anyHidden = true;
    }

    synchronized boolean show(long key) {
        AtomicInteger count = this.blocks.get(key);
        if (count == null) {
            return false;
        }
        if (count.decrementAndGet() <= 0) {
            this.blocks.remove(key);
            this.anyHidden = !this.blocks.isEmpty();
            return true;
        }
        return false;
    }

    void watch(long key) {
        this.watched.put(key, Boolean.FALSE);
        this.anyWatched = true;
    }

    boolean meshed(long key) {
        return Boolean.TRUE.equals(this.watched.get(key));
    }

    void unwatch(long key) {
        this.watched.remove(key);
        this.anyWatched = !this.watched.isEmpty();
    }

    synchronized void clear() {
        this.blocks.clear();
        this.watched.clear();
        this.anyHidden = false;
        this.anyWatched = false;
    }

    int size() {
        return this.blocks.size();
    }
}

