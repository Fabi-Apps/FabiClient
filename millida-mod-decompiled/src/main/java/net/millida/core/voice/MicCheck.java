/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

public final class MicCheck {
    public static final long DURATION_MILLIS = 5000L;
    public static final double HEARD_DB = -40.0;
    public static final double QUIET_DB = -65.0;
    private long startedAt = Long.MIN_VALUE;
    private boolean running;
    private boolean finished;
    private boolean live;
    private double peak = -127.0;

    public synchronized void start(long now) {
        this.startedAt = now;
        this.running = true;
        this.finished = false;
        this.live = false;
        this.peak = -127.0;
    }

    public synchronized void sample(double levelDb, boolean connected, long now) {
        if (!this.running) {
            return;
        }
        if (connected) {
            this.live = true;
            this.peak = Math.max(this.peak, levelDb);
        }
        if (now - this.startedAt >= 5000L || now < this.startedAt) {
            this.running = false;
            this.finished = true;
        }
    }

    public synchronized boolean running() {
        return this.running;
    }

    public synchronized int secondsLeft(long now) {
        if (!this.running) {
            return 0;
        }
        long left = Math.max(0L, 5000L - (now - this.startedAt));
        return (int)((left + 999L) / 1000L);
    }

    public synchronized double peakDb() {
        return this.peak;
    }

    public synchronized Verdict verdict(boolean voiceActivation, double thresholdDb, boolean micMuted) {
        if (this.running) {
            return Verdict.RUNNING;
        }
        if (!this.finished) {
            return Verdict.NONE;
        }
        if (!this.live) {
            return Verdict.OFFLINE;
        }
        if (this.peak < -65.0) {
            return Verdict.SILENT;
        }
        if (this.peak < -40.0) {
            return Verdict.QUIET;
        }
        if (voiceActivation && this.peak <= thresholdDb) {
            return Verdict.BELOW_THRESHOLD;
        }
        return micMuted ? Verdict.MUTED : Verdict.OK;
    }

    public static enum Verdict {
        NONE,
        RUNNING,
        OFFLINE,
        SILENT,
        QUIET,
        BELOW_THRESHOLD,
        MUTED,
        OK;

    }
}

