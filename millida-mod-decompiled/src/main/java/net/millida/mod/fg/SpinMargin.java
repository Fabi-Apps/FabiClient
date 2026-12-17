/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import java.util.Arrays;

final class SpinMargin {
    private static final int WINDOW = 256;
    private static final double PERCENTILE = 0.98;
    private static final int MIN_SAMPLES = 32;
    private static final long SLACK_NANOS = 100000L;
    private final long floorNanos;
    private final long capNanos;
    private final long[] oversleeps = new long[256];
    private final long[] sorted = new long[256];
    private long recorded;
    private long marginNanos;
    private long spunNanos;
    private long lateWakes;
    private long samples;

    SpinMargin(long floorNanos, long capNanos) {
        this.floorNanos = floorNanos;
        this.capNanos = capNanos;
        this.marginNanos = capNanos;
    }

    long margin() {
        return this.marginNanos;
    }

    void recordPark(long wakeAt, long wokeAt, long deadline) {
        long oversleep;
        this.oversleeps[(int)(this.recorded % 256L)] = oversleep = Math.max(0L, wokeAt - wakeAt);
        ++this.recorded;
        if (this.recorded >= 32L && (this.recorded & 0xFL) == 0L) {
            int filled = (int)Math.min(this.recorded, 256L);
            System.arraycopy(this.oversleeps, 0, this.sorted, 0, filled);
            Arrays.sort(this.sorted, 0, filled);
            long wanted = this.sorted[Math.min(filled - 1, (int)((double)filled * 0.98))] + 100000L;
            this.marginNanos = Math.max(this.floorNanos, Math.min(this.capNanos, wanted));
        }
        ++this.samples;
        if (wokeAt > deadline) {
            ++this.lateWakes;
        }
    }

    void recordSpin(long nanos) {
        this.spunNanos += nanos;
    }

    long takeSpunNanos() {
        long spun = this.spunNanos;
        this.spunNanos = 0L;
        return spun;
    }

    long takeLateWakes() {
        long late = this.lateWakes;
        this.lateWakes = 0L;
        return late;
    }

    long takeSamples() {
        long n = this.samples;
        this.samples = 0L;
        return n;
    }
}

