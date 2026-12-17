/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.Arrays;

public final class PerfReport {
    static final long STEP_MILLIS = 1000L;
    static final long WINDOW_MILLIS = 5000L;
    static final int MAX_FPS = 1000;
    private static final long MB = 0x100000L;
    private static final PerfReport CLIENT = new PerfReport(new Memory(){

        @Override
        public long usedBytes() {
            Runtime runtime = Runtime.getRuntime();
            return runtime.totalMemory() - runtime.freeMemory();
        }

        @Override
        public long maxBytes() {
            return Runtime.getRuntime().maxMemory();
        }

        @Override
        public long gcMillis() {
            try {
                long total = 0L;
                for (GarbageCollectorMXBean bean : ManagementFactory.getGarbageCollectorMXBeans()) {
                    long time = bean.getCollectionTime();
                    if (time <= 0L) continue;
                    total += time;
                }
                return total;
            }
            catch (Throwable unavailable) {
                return -1L;
            }
        }
    });
    private static volatile Sink sink;
    private final Memory memory;
    private final int[] seconds = new int[7];
    private int count;
    private boolean world = true;
    private boolean throttled;
    private long lastSecond;
    private long windowStart = -1L;
    private long gcAtStart;

    PerfReport(Memory memory) {
        this.memory = memory;
    }

    public static void link(Sink target) {
        sink = target;
    }

    public static void unlink(Sink target) {
        if (sink == target) {
            sink = null;
        }
    }

    public static void frame(int fps, boolean inWorld, boolean limited, long now) {
        Sink target = sink;
        if (target == null) {
            return;
        }
        String line = CLIENT.offer(fps, inWorld, limited, now);
        if (line != null) {
            target.send(line);
        }
    }

    synchronized String offer(int fps, boolean inWorld, boolean limited, long now) {
        long span;
        if (this.windowStart < 0L) {
            this.start(now);
        }
        if (now - this.lastSecond >= 1000L && this.count < this.seconds.length) {
            this.lastSecond = now;
            this.seconds[this.count++] = Math.max(0, Math.min(fps, 1000));
            this.world &= inWorld;
            this.throttled |= limited;
        }
        if ((span = now - this.windowStart) < 5000L || this.count == 0) {
            return null;
        }
        String line = this.line(span);
        this.start(now);
        return line;
    }

    private void start(long now) {
        this.windowStart = now;
        this.lastSecond = now - 1000L;
        this.count = 0;
        this.world = true;
        this.throttled = false;
        this.gcAtStart = this.memory.gcMillis();
    }

    private String line(long span) {
        int[] sorted = Arrays.copyOf(this.seconds, this.count);
        Arrays.sort(sorted);
        int median = sorted[this.count / 2];
        long gcNow = this.memory.gcMillis();
        long gcPct = gcNow < 0L || this.gcAtStart < 0L ? -1L : Math.min(100L, Math.max(0L, (gcNow - this.gcAtStart) * 100L / span));
        long max = this.memory.maxBytes();
        return "{\"type\":\"perf\",\"fps\":" + median + ",\"world\":" + this.world + ",\"throttled\":" + this.throttled + ",\"heapMb\":" + Math.max(0L, this.memory.usedBytes() / 0x100000L) + ",\"maxMb\":" + (max == Long.MAX_VALUE ? 0L : Math.max(0L, max / 0x100000L)) + ",\"gcPct\":" + gcPct + "}";
    }

    static interface Memory {
        public long usedBytes();

        public long maxBytes();

        public long gcMillis();
    }

    public static interface Sink {
        public void send(String var1);
    }
}

