/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL
 *  org.lwjgl.opengl.GL30C
 *  org.lwjgl.opengl.GL32C
 *  org.lwjgl.opengl.GL33C
 */
package net.millida.mod.fg;

import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;
import net.millida.mod.fg.PreciseSleep;
import net.millida.mod.fg.PresentPacing;
import net.millida.mod.fg.SpinMargin;
import net.millida.mod.fg.VramMonitor;
import net.millida.mod.fg.WglShare;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.opengl.GL32C;
import org.lwjgl.opengl.GL33C;

public final class AsyncPresenter {
    private static final long MAX_CYCLE_NANOS = 250000000L;
    private static final long DRAIN_WAIT_NANOS = 40000000L;
    private static final long DRAIN_FORCE_NANOS = 500000000L;
    private static final long IDLE_RELEASE_NANOS = 100000000L;
    private static final long SPIN_NANOS = 600000L;
    private static final SpinMargin SPIN = new SpinMargin(150000L, 600000L);
    private static final PreciseSleep SLEEP = new PreciseSleep("\u043f\u043e\u0442\u043e\u043a \u043f\u043e\u043a\u0430\u0437\u0430");
    private static final double CYCLE_ALPHA = 0.5;
    private static final double LEAD_ALPHA = 0.1;
    private static final double MAX_LEAD_SHARE = 0.35;
    private static final int QUERIES = 64;
    static final int PROBE_BINS = 20;
    static final double PROBE_SPAN = 0.8;
    private static final double PROBE_BLOCKED_MS = 2.5;
    private static final int PROBES = 8;
    private static final Object PROBE_LOCK = new Object();
    private static final int[] probeSamples = new int[20];
    private static final int[] probeOver = new int[20];
    private static final int[] probeQueries = new int[8];
    private static final long[] probeSubmit = new long[8];
    private static final int[] probeBin = new int[8];
    private static long probesIssued;
    private static long probesRead;
    private static int probeTurn;
    private static volatile double leadShare;
    private static final Object LOCK;
    private static WglShare share;
    private static Thread thread;
    private static volatile boolean failed;
    private static volatile boolean stalled;
    private static volatile boolean abandon;
    private static long stalledAtNanos;
    private static int stalls;
    private static final int MAX_STALLS = 2;
    private static int swapFailures;
    private static final int MAX_SWAP_FAILURES = 50;
    private static volatile boolean quit;
    private static boolean loggedStart;
    private static long jobSeq;
    private static long jobFence;
    private static int jobCount;
    private static final int[] jobTex;
    private static int jobWidth;
    private static int jobHeight;
    private static int jobMultiplier;
    private static long jobSlotHint;
    private static long endFence;
    private static long doneSeq;
    private static long doneFence;
    private static volatile boolean flushNow;
    private static final ConcurrentLinkedQueue<long[]> presented;
    private static final ConcurrentLinkedQueue<long[]> shown;
    private static final AtomicInteger unreported;
    private static volatile double latencyMsEma;
    private static volatile double leadMsEma;
    private static final AtomicInteger forced;
    private static final AtomicInteger dropped;

    private AsyncPresenter() {
    }

    public static boolean isActive() {
        return thread != null && !failed && !stalled;
    }

    public static void ensureStarted() {
        if (thread == null && !failed && FgConfig.get().isFrameGenAsyncPresent() && WglShare.isSupportedPlatform()) {
            try {
                share = WglShare.createFromCurrent();
            }
            catch (Throwable var1) {
                AsyncPresenter.fail("\u043d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u0441\u043e\u0437\u0434\u0430\u0442\u044c \u0432\u0442\u043e\u0440\u043e\u0439 \u043a\u043e\u043d\u0442\u0435\u043a\u0441\u0442 OpenGL", var1);
                return;
            }
            quit = false;
            thread = new Thread(AsyncPresenter::run, "GGTU present");
            thread.setDaemon(true);
            thread.setPriority(10);
            thread.start();
            if (!loggedStart) {
                loggedStart = true;
                Fg.LOGGER.info("FabiClient FG: \u0441\u0433\u0435\u043d\u0435\u0440\u0438\u0440\u043e\u0432\u0430\u043d\u043d\u044b\u0435 \u043a\u0430\u0434\u0440\u044b \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u044e\u0442\u0441\u044f \u0438\u0437 \u043e\u0442\u0434\u0435\u043b\u044c\u043d\u043e\u0433\u043e \u043f\u043e\u0442\u043e\u043a\u0430 \u0438 \u043a\u043e\u043d\u0442\u0435\u043a\u0441\u0442\u0430 OpenGL \u2014 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u0430 \u0432\u0441\u0442\u0430\u0432\u043b\u044f\u0435\u0442 \u0438\u0445 \u043f\u043e\u0441\u0440\u0435\u0434\u0438 \u0440\u0430\u0431\u043e\u0442\u044b \u043a\u0430\u0434\u0440\u0430, \u0438 \u0440\u0430\u0437\u043d\u043e\u0441 \u0431\u043e\u043b\u044c\u0448\u0435 \u043d\u0435 \u0437\u0430\u0432\u0438\u0441\u0438\u0442 \u043e\u0442 \u043f\u0440\u043e\u0445\u043e\u0434\u043e\u0432 \u0448\u0435\u0439\u0434\u0435\u0440\u043f\u0430\u043a\u0430 (\u0438\u043d\u0442\u0435\u0440\u0432\u0430\u043b \u043e\u0431\u043c\u0435\u043d\u0430 \u0438\u0433\u0440\u044b {})", (Object)AsyncPresenter.share.swapInterval);
            }
        }
    }

    public static void onCycleEndSwapped() {
        if (AsyncPresenter.isActive()) {
            if (endFence != 0L) {
                GL32C.glDeleteSync((long)endFence);
            }
            endFence = GL32C.glFenceSync((int)37143, (int)0);
            GL32C.glFlush();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean submit(int[] textures, int count, int width, int height, int multiplier, long slotHintNanos) {
        if (AsyncPresenter.isActive() && endFence != 0L && count > 0) {
            Object object = LOCK;
            synchronized (object) {
                if (doneSeq != jobSeq) {
                    return false;
                }
                jobFence = endFence;
                endFence = 0L;
                jobCount = Math.min(count, jobTex.length);
                System.arraycopy(textures, 0, jobTex, 0, jobCount);
                jobWidth = width;
                jobHeight = height;
                jobMultiplier = multiplier;
                jobSlotHint = slotHintNanos;
                flushNow = false;
                ++jobSeq;
                LOCK.notifyAll();
                return true;
            }
        }
        return false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static long drain() {
        long[] e;
        if (thread == null) {
            return 0L;
        }
        if (stalled) {
            presented.clear();
            AsyncPresenter.tryRecover();
            return 0L;
        }
        GL32C.glFlush();
        long fence = 0L;
        long start = System.nanoTime();
        Object object = LOCK;
        synchronized (object) {
            boolean asked = false;
            while (doneSeq != jobSeq && !failed) {
                long waited = System.nanoTime() - start;
                if (!asked && waited > 40000000L) {
                    asked = true;
                    flushNow = true;
                    forced.incrementAndGet();
                }
                if (waited > 500000000L) {
                    stalled = true;
                    abandon = true;
                    stalledAtNanos = System.nanoTime() - waited;
                    if (++stalls >= 2) {
                        failed = true;
                    }
                    Fg.LOGGER.warn("FabiClient FG: \u043f\u043e\u0442\u043e\u043a \u043f\u043e\u043a\u0430\u0437\u0430 \u043d\u0435 \u0437\u0430\u043a\u043e\u043d\u0447\u0438\u043b \u0440\u0430\u0431\u043e\u0442\u0443 \u0437\u0430 {} \u043c\u0441 \u2014 {}; {}; \u043f\u043e\u0442\u043e\u043a \u043f\u043e\u043a\u0430\u0437\u0430 \u0441\u0435\u0439\u0447\u0430\u0441: {}", new Object[]{500L, failed ? "\u0437\u0430\u0441\u0442\u0440\u0435\u0432\u0430\u043d\u0438\u0435 " + stalls + "-\u0435 \u0437\u0430 \u0441\u0435\u0430\u043d\u0441, \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0438 \u0434\u043e \u043a\u043e\u043d\u0446\u0430 \u0441\u0435\u0430\u043d\u0441\u0430 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442 \u043f\u043e\u0442\u043e\u043a \u0440\u0435\u043d\u0434\u0435\u0440\u0430" : "\u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0438 \u0432\u0440\u0435\u043c\u0435\u043d\u043d\u043e \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442 \u043f\u043e\u0442\u043e\u043a \u0440\u0435\u043d\u0434\u0435\u0440\u0430", VramMonitor.describe(), AsyncPresenter.where(thread)});
                    break;
                }
                try {
                    LOCK.wait(1L);
                }
                catch (InterruptedException var10) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            fence = doneFence;
            doneFence = 0L;
        }
        if (fence != 0L) {
            GL32C.glWaitSync((long)fence, (int)0, (long)-1L);
            GL32C.glDeleteSync((long)fence);
        }
        while ((e = presented.poll()) != null) {
            PresentPacing.onPresented((int)e[0], e[1]);
            PresentPacing.noteSwapBlock((int)e[0], e[2]);
        }
        return System.nanoTime() - start;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void tryRecover() {
        long fence;
        Object object = LOCK;
        synchronized (object) {
            if (doneSeq != jobSeq || failed) {
                return;
            }
            fence = doneFence;
            doneFence = 0L;
            abandon = false;
            stalled = false;
        }
        if (fence != 0L) {
            GL32C.glWaitSync((long)fence, (int)0, (long)-1L);
            GL32C.glDeleteSync((long)fence);
        }
        Fg.LOGGER.info("FabiClient FG: \u043f\u043e\u0442\u043e\u043a \u043f\u043e\u043a\u0430\u0437\u0430 \u0441\u043d\u043e\u0432\u0430 \u043e\u0442\u0432\u0435\u0447\u0430\u0435\u0442 (\u0441\u0442\u043e\u044f\u043b {} \u043c\u0441, \u0437\u0430\u0441\u0442\u0440\u0435\u0432\u0430\u043d\u0438\u0439 \u0437\u0430 \u0441\u0435\u0430\u043d\u0441 {}; {}) \u2014 \u0441\u0433\u0435\u043d\u0435\u0440\u0438\u0440\u043e\u0432\u0430\u043d\u043d\u044b\u0435 \u043a\u0430\u0434\u0440\u044b \u0441\u043d\u043e\u0432\u0430 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u044e\u0442\u0441\u044f \u0438\u0437 \u043e\u0442\u0434\u0435\u043b\u044c\u043d\u043e\u0433\u043e \u043a\u043e\u043d\u0442\u0435\u043a\u0441\u0442\u0430", new Object[]{(System.nanoTime() - stalledAtNanos) / 1000000L, stalls, VramMonitor.describe()});
    }

    private static String where(Thread t) {
        if (t == null) {
            return "\u043d\u0435\u0442";
        }
        StackTraceElement[] stack = t.getStackTrace();
        StringBuilder out = new StringBuilder(t.getState().toString());
        for (int i = 0; i < Math.min(5, stack.length); ++i) {
            out.append(i == 0 ? " \u0432 " : " <- ").append(stack[i].getClassName().replaceAll(".*\\.", "")).append('.').append(stack[i].getMethodName());
        }
        return out.toString();
    }

    private static void probe(int bin) {
        if (probesIssued - probesRead < 8L) {
            int p = (int)(probesIssued % 8L);
            AsyncPresenter.probeSubmit[p] = GL32C.glGetInteger64((int)36392);
            AsyncPresenter.probeBin[p] = bin;
            GL33C.glQueryCounter((int)probeQueries[p], (int)36392);
            GL32C.glFlush();
            ++probesIssued;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void readProbes() {
        while (probesRead < probesIssued) {
            int p = (int)(probesRead % 8L);
            if (GL33C.glGetQueryObjecti((int)probeQueries[p], (int)34919) == 0) {
                return;
            }
            long at = GL33C.glGetQueryObjecti64((int)probeQueries[p], (int)34918);
            double ms = (double)Math.max(0L, at - probeSubmit[p]) / 1000000.0;
            int bin = probeBin[p];
            Object object = PROBE_LOCK;
            synchronized (object) {
                AsyncPresenter.probeOver[bin] = (probeOver[bin] << 1 | (ms > 2.5 ? 1 : 0)) & 7;
                int n = bin;
                probeSamples[n] = probeSamples[n] + 1;
            }
            ++probesRead;
        }
    }

    private static boolean overTwoOfThree(int bin) {
        return Integer.bitCount(probeOver[bin]) >= 2;
    }

    private static boolean binBlocked(int bin) {
        return probeSamples[bin] < 3 || AsyncPresenter.overTwoOfThree(bin);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static int windowSafeMultiplier(int max) {
        if (!AsyncPresenter.isActive()) {
            return max;
        }
        double lead = leadShare;
        Object object = PROBE_LOCK;
        synchronized (object) {
            boolean anyBlocked = false;
            for (int bin = 0; bin < 20; ++bin) {
                anyBlocked |= probeSamples[bin] >= 3 && AsyncPresenter.overTwoOfThree(bin);
            }
            if (!anyBlocked) {
                return max;
            }
            for (int m = max; m >= 2; --m) {
                boolean clear = true;
                for (int k = 1; k < m && clear; ++k) {
                    double phase = Math.max(0.0, (double)k / (double)m - lead);
                    int bin = (int)Math.min(19.0, phase / 0.8 * 20.0);
                    clear = !AsyncPresenter.binBlocked(bin);
                }
                if (!clear) continue;
                return m;
            }
            return max;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static String windowProfile() {
        StringBuilder out = new StringBuilder(20);
        Object object = PROBE_LOCK;
        synchronized (object) {
            for (int bin = 0; bin < 20; ++bin) {
                out.append((char)(probeSamples[bin] < 3 ? 63 : (AsyncPresenter.overTwoOfThree(bin) ? 35 : 46)));
            }
        }
        return out.toString();
    }

    static long[] peekShown() {
        return shown.peek();
    }

    static void pollShown() {
        shown.poll();
    }

    static boolean hasUnreported() {
        return thread != null && !failed && !stalled && unreported.get() > 0;
    }

    public static String describe(double seconds) {
        return !AsyncPresenter.isActive() ? null : String.format("\u043f\u043e\u043a\u0430\u0437 \u0438\u0437 \u043e\u0442\u0434\u0435\u043b\u044c\u043d\u043e\u0433\u043e \u043a\u043e\u043d\u0442\u0435\u043a\u0441\u0442\u0430 \u2014 \u0437\u0430\u0434\u0435\u0440\u0436\u043a\u0430 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u044b %.2f \u043c\u0441, \u0443\u043f\u0440\u0435\u0436\u0434\u0435\u043d\u0438\u0435 %.2f \u043c\u0441, \u0434\u043e\u0441\u0440\u043e\u0447\u043d\u043e %d/\u0441, \u0441\u0431\u0440\u043e\u0448\u0435\u043d\u043e %d/\u0441 | \u043e\u043a\u043d\u043e \u0442\u044f\u0436\u0451\u043b\u043e\u0433\u043e \u043f\u0440\u043e\u0445\u043e\u0434\u0430 \u043f\u043e \u0444\u0430\u0437\u0430\u043c \u0446\u0438\u043a\u043b\u0430 0\u201380 %% [%s]", latencyMsEma, leadMsEma, Math.round((double)forced.getAndSet(0) / seconds), Math.round((double)dropped.getAndSet(0) / seconds), AsyncPresenter.windowProfile());
    }

    private static void fail(String what, Throwable t) {
        failed = true;
        Fg.LOGGER.warn("FabiClient FG: {} \u2014 \u0441\u0433\u0435\u043d\u0435\u0440\u0438\u0440\u043e\u0432\u0430\u043d\u043d\u044b\u0435 \u043a\u0430\u0434\u0440\u044b \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u044e\u0442\u0441\u044f \u0438\u0437 \u043f\u043e\u0442\u043e\u043a\u0430 \u0440\u0435\u043d\u0434\u0435\u0440\u0430, \u043a\u0430\u043a \u0440\u0430\u043d\u044c\u0448\u0435", (Object)what, (Object)t);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    private static void run() {
        boolean current = false;
        int fbo = 0;
        int[] queries = new int[64];
        int[] querySlot = new int[64];
        long[] submitGpu = new long[64];
        long issued = 0L;
        long read = 0L;
        long lastEnd = 0L;
        double cycleEma = 0.0;
        int rejected = 0;
        long idleSince = System.nanoTime();
        try {
            while (!quit) {
                long cycle;
                int status;
                if (failed) return;
                int[] tex = new int[4];
                Object object = LOCK;
                // MONITORENTER : object
                while (jobSeq == doneSeq && !quit && !failed) {
                    if (current && (read = AsyncPresenter.report(queries, querySlot, submitGpu, issued, read)) == issued && System.nanoTime() - idleSince > 100000000L) {
                        WglShare.release();
                        current = false;
                    }
                    LOCK.wait(1L);
                }
                if (quit || failed) {
                    // MONITOREXIT : object
                    return;
                }
                long seq = jobSeq;
                long fence = jobFence;
                int count = jobCount;
                System.arraycopy(jobTex, 0, tex, 0, count);
                int width = jobWidth;
                int height = jobHeight;
                int m = jobMultiplier;
                long hint = jobSlotHint;
                // MONITOREXIT : object
                if (!current) {
                    if (!share.makeCurrent()) {
                        throw new IllegalStateException("wglMakeCurrent \u043e\u0442\u043a\u0430\u0437\u0430\u043b");
                    }
                    current = true;
                    if (fbo == 0) {
                        GL.createCapabilities();
                        share.applySwapInterval();
                        fbo = GL30C.glGenFramebuffers();
                        GL33C.glGenQueries((int[])queries);
                        GL33C.glGenQueries((int[])probeQueries);
                    }
                }
                long waitStart = System.nanoTime();
                boolean endRan = true;
                while ((status = GL32C.glClientWaitSync((long)fence, (int)0, (long)2000000L)) == 37147) {
                    read = AsyncPresenter.report(queries, querySlot, submitGpu, issued, read);
                    if (!flushNow && !abandon && System.nanoTime() - waitStart <= 250000000L) continue;
                    endRan = false;
                    break;
                }
                if (status == 37149) {
                    endRan = false;
                }
                GL32C.glDeleteSync((long)fence);
                if (!endRan) {
                    dropped.incrementAndGet();
                    count = 0;
                }
                long end = System.nanoTime();
                if (endRan && lastEnd != 0L && (cycle = end - lastEnd) < 250000000L && (cycleEma == 0.0 || (double)cycle < cycleEma * 1.8 || ++rejected >= 3)) {
                    cycleEma = cycleEma == 0.0 ? (double)cycle : cycleEma + 0.5 * ((double)cycle - cycleEma);
                    rejected = 0;
                }
                lastEnd = endRan ? end : 0L;
                double slot = cycleEma > 0.0 ? cycleEma / (double)m : (double)hint;
                double lead = Math.min(leadMsEma * 1000000.0, slot * 0.35);
                double cycleLen = slot * (double)m;
                leadShare = cycleLen > 0.0 ? lead / cycleLen : 0.0;
                boolean probing = endRan && FgConfig.get().isFrameGenAvoidHeavyPass();
                int probeBinNow = probeTurn;
                probeTurn = (probeTurn + 7) % 20;
                long probeAt = end + (long)(((double)probeBinNow + 0.5) / 20.0 * 0.8 * cycleLen);
                for (int i = 0; i < count; ++issued, ++i) {
                    if (abandon) {
                        probing = false;
                        break;
                    }
                    long target = end + (long)((double)(i + 1) * slot - lead);
                    if (probing && probeAt < target) {
                        read = AsyncPresenter.waitUntil(probeAt, queries, querySlot, submitGpu, issued, read);
                        if (!flushNow) {
                            AsyncPresenter.probe(probeBinNow);
                        }
                        probing = false;
                    }
                    read = AsyncPresenter.waitUntil(target, queries, querySlot, submitGpu, issued, read);
                    int q = (int)(issued % 64L);
                    submitGpu[q] = GL32C.glGetInteger64((int)36392);
                    querySlot[q] = i + 1;
                    GL30C.glBindFramebuffer((int)36008, (int)fbo);
                    GL30C.glFramebufferTexture2D((int)36008, (int)36064, (int)3553, (int)tex[i], (int)0);
                    GL30C.glBindFramebuffer((int)36009, (int)0);
                    GL30C.glBlitFramebuffer((int)0, (int)0, (int)width, (int)height, (int)0, (int)0, (int)width, (int)height, (int)16384, (int)9728);
                    GL33C.glQueryCounter((int)queries[q], (int)36392);
                    long before = System.nanoTime();
                    if (share.swapBuffers()) {
                        swapFailures = 0;
                        long after = System.nanoTime();
                        unreported.incrementAndGet();
                        presented.add(new long[]{i + 1, before, after - before});
                        continue;
                    }
                    if (++swapFailures < 50) break;
                    throw new IllegalStateException("SwapBuffers \u043e\u0442\u043a\u0430\u0437\u0430\u043b " + swapFailures + " \u0440\u0430\u0437 \u043f\u043e\u0434\u0440\u044f\u0434");
                }
                if (probing) {
                    read = AsyncPresenter.waitUntil(probeAt, queries, querySlot, submitGpu, issued, read);
                    if (!flushNow) {
                        AsyncPresenter.probe(probeBinNow);
                    }
                }
                long done = WglShare.fence();
                GL32C.glFlush();
                idleSince = System.nanoTime();
                Object object2 = LOCK;
                // MONITORENTER : object2
                doneFence = done;
                doneSeq = seq;
                flushNow = false;
                LOCK.notifyAll();
                // MONITOREXIT : object2
            }
            return;
        }
        catch (Throwable var62) {
            AsyncPresenter.fail("\u043f\u043e\u0442\u043e\u043a \u043f\u043e\u043a\u0430\u0437\u0430 \u043e\u0441\u0442\u0430\u043d\u043e\u0432\u043b\u0435\u043d \u043e\u0448\u0438\u0431\u043a\u043e\u0439", var62);
            Object object = LOCK;
            // MONITORENTER : object
            LOCK.notifyAll();
            // MONITOREXIT : object
            return;
        }
        finally {
            SLEEP.close();
            if (current) {
                WglShare.release();
            }
        }
    }

    private static long waitUntil(long target, int[] queries, int[] querySlot, long[] submitGpu, long issued, long read) {
        long left;
        while (!flushNow && (left = target - System.nanoTime()) > 0L) {
            read = AsyncPresenter.report(queries, querySlot, submitGpu, issued, read);
            long margin = SPIN.margin();
            if (left > margin) {
                long before = System.nanoTime();
                long request = Math.min(left - margin, 1000000L);
                SLEEP.sleep(request);
                SPIN.recordPark(before + request, System.nanoTime(), target);
                continue;
            }
            Thread.onSpinWait();
        }
        return read;
    }

    private static long report(int[] queries, int[] querySlot, long[] submitGpu, long issued, long read) {
        int q;
        AsyncPresenter.readProbes();
        while (read < issued && GL33C.glGetQueryObjecti((int)queries[q = (int)(read % 64L)], (int)34919) != 0) {
            long at = GL33C.glGetQueryObjecti64((int)queries[q], (int)34918);
            double ms = (double)Math.max(0L, at - submitGpu[q]) / 1000000.0;
            leadMsEma = latencyMsEma = latencyMsEma == 0.0 ? ms : latencyMsEma + 0.1 * (ms - latencyMsEma);
            shown.add(new long[]{querySlot[q], at});
            unreported.decrementAndGet();
            ++read;
        }
        return read;
    }

    static {
        LOCK = new Object();
        jobTex = new int[4];
        presented = new ConcurrentLinkedQueue();
        shown = new ConcurrentLinkedQueue();
        unreported = new AtomicInteger();
        forced = new AtomicInteger();
        dropped = new AtomicInteger();
    }
}

