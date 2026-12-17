/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class AssetRetry {
    public static final long FIRST_DELAY_MILLIS = 5000L;
    public static final long MAX_DELAY_MILLIS = 600000L;
    private final Map<String, Failure> failures = new ConcurrentHashMap<String, Failure>();

    public void failed(String key, long now) {
        Failure previous = this.failures.get(key);
        int count = previous == null ? 1 : previous.count + 1;
        this.failures.put(key, new Failure(count, now + AssetRetry.delay(count)));
    }

    public boolean due(String key, long now) {
        Failure failure = this.failures.get(key);
        return failure == null || now >= failure.retryAt;
    }

    public void succeeded(String key) {
        this.failures.remove(key);
    }

    public void clear() {
        this.failures.clear();
    }

    static long delay(int failures) {
        int doublings = Math.min(Math.max(failures - 1, 0), 20);
        return Math.min(600000L, 5000L << doublings);
    }

    private static final class Failure {
        final int count;
        final long retryAt;

        Failure(int count, long retryAt) {
            this.count = count;
            this.retryAt = retryAt;
        }
    }
}

