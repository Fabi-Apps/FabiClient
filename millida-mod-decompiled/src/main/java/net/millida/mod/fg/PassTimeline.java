/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.opengl.GL15
 *  org.lwjgl.opengl.GL32
 *  org.lwjgl.opengl.GL33
 */
package net.millida.mod.fg;

import java.util.Arrays;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FramePacer;
import net.millida.mod.fg.PresentClock;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL33;

public final class PassTimeline {
    public static final int NO_PLAN = -1;
    public static final int WAIT = 0;
    public static final int PRESENT = 1;
    private static final int RECORDS = 4;
    private static final int MAX_STAMPS = 128;
    private static final int PER_RECORD = 129;
    private static final long MAX_CYCLE_NANOS = 250000000L;
    private static final int STALE_RECORDS = 8;
    private static final double EVEN_TOLERANCE = 0.25;
    static PresentClock.Stamps stamps = new GlStamps(516);
    private static final long[] seqOf = new long[4];
    private static final int[] stampCount = new int[4];
    private static final int[] passCount = new int[4];
    private static final int[] frameCount = new int[4];
    private static final boolean[] pending = new boolean[4];
    private static final int[][] ordinalOf = new int[4][128];
    private static final boolean[][] showableAt = new boolean[4][128];
    private static long started;
    private static int current;
    private static boolean open;
    private static int stride;
    private static final int[] refOrdinal;
    private static final double[] refShare;
    private static final boolean[] refShowable;
    private static int refCount;
    private static int refPasses;
    private static long refSeq;
    private static double refCycleMs;
    private static final int[] planOrdinal;
    private static final double[] planShare;
    private static int planCount;
    private static boolean planned;
    private static final double[] candShare;
    private static final int[] candOrdinal;
    private static final double[][] best;
    private static final int[][] from;
    private static final int MAP_BINS = 20;
    private static int presentedPlanned;
    private static int presentedUnplanned;
    private static boolean failed;

    private PassTimeline() {
    }

    public static void onCycleEnd() {
        if (!failed) {
            if (FramePacer.wantsTimeline()) {
                try {
                    PassTimeline.collect();
                    if (open) {
                        PassTimeline.pending[PassTimeline.current] = true;
                    }
                    int r = (int)(started % 4L);
                    PassTimeline.pending[r] = false;
                    stamps.issue(r * 129);
                    PassTimeline.seqOf[r] = started++;
                    PassTimeline.stampCount[r] = 0;
                    PassTimeline.passCount[r] = 0;
                    PassTimeline.frameCount[r] = 0;
                    current = r;
                    open = true;
                    stride = refPasses > 128 ? (refPasses + 128 - 1) / 128 : 1;
                    PassTimeline.plan();
                }
                catch (Throwable var1) {
                    PassTimeline.fail(var1);
                }
            } else if (open || refSeq >= 0L) {
                PassTimeline.forget();
            }
        }
    }

    public static void onFrame() {
        if (open) {
            int n = current;
            frameCount[n] = frameCount[n] + 1;
        }
    }

    public static boolean isRecording() {
        return open && !failed;
    }

    public static boolean isPlanning() {
        return open && planned && !failed;
    }

    public static int onPassBoundary(boolean showable) {
        if (open && !failed) {
            int r;
            int n = r = current;
            int n2 = passCount[n];
            passCount[n] = n2 + 1;
            int p = n2;
            if (p % stride == 0 && stampCount[r] < 128) {
                try {
                    stamps.issue(r * 129 + 1 + stampCount[r]);
                }
                catch (Throwable var4) {
                    PassTimeline.fail(var4);
                    return -1;
                }
                PassTimeline.ordinalOf[r][PassTimeline.stampCount[r]] = p;
                PassTimeline.showableAt[r][PassTimeline.stampCount[r]] = showable;
                int n3 = r;
                stampCount[n3] = stampCount[n3] + 1;
            }
            return PassTimeline.decide(p);
        }
        return -1;
    }

    public static int decideAgain() {
        return open && !failed ? PassTimeline.decide(passCount[current] - 1) : -1;
    }

    private static int decide(int ordinal) {
        if (!planned) {
            return -1;
        }
        if (!FramePacer.isMidPending()) {
            return 0;
        }
        int k = FramePacer.midIndex();
        return k < planCount && ordinal >= planOrdinal[k] ? 1 : 0;
    }

    public static void notePresented(boolean byPlan) {
        if (byPlan) {
            ++presentedPlanned;
        } else {
            ++presentedUnplanned;
        }
    }

    private static void collect() {
        for (long s = Math.max(0L, started - 4L); s < started - 1L; ++s) {
            int r = (int)(s % 4L);
            if (!pending[r] || seqOf[r] != s) continue;
            int next = (int)((s + 1L) % 4L);
            int last = r * 129 + stampCount[r];
            if (!stamps.ready(next * 129) || !stamps.ready(last)) {
                return;
            }
            PassTimeline.pending[r] = false;
            if (frameCount[r] != 1 || stampCount[r] == 0) continue;
            long opened = stamps.read(r * 129);
            long cycle = stamps.read(next * 129) - opened;
            if (cycle <= 0L || cycle > 250000000L) continue;
            int n = stampCount[r];
            for (int j = 0; j < n; ++j) {
                double share = (double)(stamps.read(r * 129 + 1 + j) - opened) / (double)cycle;
                PassTimeline.refShare[j] = Math.max(0.0, Math.min(1.0, share));
                PassTimeline.refOrdinal[j] = ordinalOf[r][j];
                PassTimeline.refShowable[j] = showableAt[r][j];
            }
            refCount = n;
            refPasses = passCount[r];
            refSeq = s;
            refCycleMs = (double)cycle / 1000000.0;
        }
    }

    private static void plan() {
        planned = false;
        planCount = 0;
        if (refSeq >= 0L && started - 1L - refSeq <= 8L) {
            int m = FramePacer.multiplier();
            int images = Math.min(m - 1, planOrdinal.length);
            int n = 0;
            for (int j = 0; j < refCount; ++j) {
                if (!refShowable[j]) continue;
                PassTimeline.candShare[n] = refShare[j];
                PassTimeline.candOrdinal[n] = refOrdinal[j];
                ++n;
            }
            if (images > 0) {
                if (n < images) {
                    for (int i = 0; i < images; ++i) {
                        PassTimeline.planOrdinal[i] = i < n ? candOrdinal[i] : Integer.MAX_VALUE;
                        PassTimeline.planShare[i] = i < n ? candShare[i] : 1.0;
                    }
                    planCount = images;
                    planned = true;
                } else {
                    double slot = 1.0 / (double)m;
                    for (int jx = 0; jx < n; ++jx) {
                        double d = candShare[jx] - slot;
                        PassTimeline.best[0][jx] = d * d;
                        PassTimeline.from[0][jx] = -1;
                    }
                    for (int k = 1; k < images; ++k) {
                        for (int jx = 0; jx < n; ++jx) {
                            PassTimeline.best[k][jx] = Double.MAX_VALUE;
                            PassTimeline.from[k][jx] = -1;
                            for (int i = k - 1; i < jx; ++i) {
                                double d;
                                double c;
                                if (best[k - 1][i] == Double.MAX_VALUE || !((c = best[k - 1][i] + (d = candShare[jx] - candShare[i] - slot) * d) < best[k][jx])) continue;
                                PassTimeline.best[k][jx] = c;
                                PassTimeline.from[k][jx] = i;
                            }
                        }
                    }
                    int last = -1;
                    double lastCost = Double.MAX_VALUE;
                    for (int jx = images - 1; jx < n; ++jx) {
                        double d;
                        double c;
                        if (best[images - 1][jx] == Double.MAX_VALUE || !((c = best[images - 1][jx] + (d = 1.0 - candShare[jx] - slot) * d) < lastCost)) continue;
                        lastCost = c;
                        last = jx;
                    }
                    if (last >= 0) {
                        int jxx = last;
                        for (int k = images - 1; k >= 0; --k) {
                            PassTimeline.planOrdinal[k] = candOrdinal[jxx];
                            PassTimeline.planShare[k] = candShare[jxx];
                            jxx = from[k][jxx];
                        }
                        planCount = images;
                        planned = true;
                    }
                }
            }
        }
    }

    public static String describe(double seconds) {
        if (!failed && refSeq >= 0L) {
            int shadow = 0;
            double prev = 0.0;
            double holeFrom = 0.0;
            double holeTo = 0.0;
            char[] bins = new char[20];
            Arrays.fill(bins, '.');
            for (int j = 0; j < refCount; ++j) {
                int b = Math.min(19, (int)(refShare[j] * 20.0));
                if (!refShowable[j]) {
                    ++shadow;
                    if (bins[b] != '.') continue;
                    bins[b] = 115;
                    continue;
                }
                bins[b] = 35;
                if (refShare[j] - prev > holeTo - holeFrom) {
                    holeFrom = prev;
                    holeTo = refShare[j];
                }
                prev = refShare[j];
            }
            if (1.0 - prev > holeTo - holeFrom) {
                holeFrom = prev;
                holeTo = 1.0;
            }
            int m = FramePacer.multiplier();
            StringBuilder gaps = new StringBuilder();
            int even = 0;
            double at = 0.0;
            for (int i = 0; i <= planCount; ++i) {
                double next = i < planCount ? planShare[i] : 1.0;
                double gap = next - at;
                if (Math.abs(gap * (double)m - 1.0) <= 0.25) {
                    ++even;
                }
                gaps.append(i == 0 ? "" : "/").append(Math.round(gap * 100.0));
                at = next;
            }
            String line = String.format("\u043a\u0430\u0440\u0442\u0430 \u043a\u0430\u0434\u0440\u0430 \u043d\u0430 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u0435 (\u0446\u0438\u043a\u043b %.1f \u043c\u0441) \u2014 [%s] \u043f\u0440\u043e\u0445\u043e\u0434\u043e\u0432 %d, \u0437\u0430\u043c\u0435\u0440\u043e\u0432 %d%s, \u0432 \u0442\u0435\u043d\u044f\u0445 %d | \u043f\u043b\u0430\u043d: \u043f\u0440\u043e\u043c\u0435\u0436\u0443\u0442\u043a\u0438 %s %% \u0446\u0438\u043a\u043b\u0430, \u0440\u043e\u0432\u043d\u044b\u0445 %d \u0438\u0437 %d | \u0441\u0430\u043c\u044b\u0439 \u0434\u043b\u0438\u043d\u043d\u044b\u0439 \u0443\u0447\u0430\u0441\u0442\u043e\u043a \u0431\u0435\u0437 \u043c\u0435\u0441\u0442 \u043f\u043e\u043a\u0430\u0437\u0430: %d\u2013%d %% | \u043f\u043e \u043f\u043b\u0430\u043d\u0443 %d/\u0441, \u0431\u0435\u0437 \u043f\u043b\u0430\u043d\u0430 %d/\u0441", refCycleMs, new String(bins), refPasses, refCount, stride > 1 ? " (\u043a\u0430\u0436\u0434\u044b\u0439 " + stride + "-\u0439)" : "", shadow, planCount == 0 ? "\u043d\u0435\u0442" : gaps.toString(), planCount == 0 ? 0 : even, planCount + 1, Math.round(holeFrom * 100.0), Math.round(holeTo * 100.0), Math.round((double)presentedPlanned / seconds), Math.round((double)presentedUnplanned / seconds));
            presentedPlanned = 0;
            presentedUnplanned = 0;
            return line;
        }
        return null;
    }

    public static void reset() {
        PassTimeline.forget();
        presentedPlanned = 0;
        presentedUnplanned = 0;
    }

    private static void forget() {
        open = false;
        planned = false;
        planCount = 0;
        refSeq = -1L;
        refCount = 0;
        refPasses = 0;
        stride = 1;
        for (int r = 0; r < 4; ++r) {
            PassTimeline.pending[r] = false;
        }
    }

    private static void fail(Throwable t) {
        failed = true;
        PassTimeline.forget();
        Fg.LOGGER.warn("FabiClient FG: \u043a\u0430\u0440\u0442\u0430 \u043a\u0430\u0434\u0440\u0430 \u043d\u0430 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u0435 \u043e\u0442\u043a\u043b\u044e\u0447\u0435\u043d\u0430 \u0434\u043e \u043a\u043e\u043d\u0446\u0430 \u0441\u0435\u0441\u0441\u0438\u0438 \u2014 \u043c\u0435\u0441\u0442\u0430 \u043f\u043e\u043a\u0430\u0437\u0430 \u0432\u044b\u0431\u0438\u0440\u0430\u044e\u0442\u0441\u044f \u043f\u043e \u0447\u0430\u0441\u0430\u043c \u043f\u0440\u043e\u0446\u0435\u0441\u0441\u043e\u0440\u0430", t);
    }

    static {
        stride = 1;
        refOrdinal = new int[128];
        refShare = new double[128];
        refShowable = new boolean[128];
        refSeq = -1L;
        planOrdinal = new int[4];
        planShare = new double[4];
        candShare = new double[128];
        candOrdinal = new int[128];
        best = new double[4][128];
        from = new int[4][128];
    }

    private static final class GlStamps
    implements PresentClock.Stamps {
        private final int size;
        private int[] ids;

        GlStamps(int size) {
            this.size = size;
        }

        @Override
        public void issue(int i) {
            if (this.ids == null) {
                if (GL15.glGetQueryi((int)36392, (int)34916) <= 0) {
                    throw new IllegalStateException("GL_TIMESTAMP: 0 \u0431\u0438\u0442 \u0441\u0447\u0451\u0442\u0447\u0438\u043a\u0430");
                }
                this.ids = new int[this.size];
                GL15.glGenQueries((int[])this.ids);
            }
            GL33.glQueryCounter((int)this.ids[i], (int)36392);
        }

        @Override
        public boolean ready(int i) {
            return this.ids != null && GL15.glGetQueryObjecti((int)this.ids[i], (int)34919) != 0;
        }

        @Override
        public long read(int i) {
            return GL33.glGetQueryObjecti64((int)this.ids[i], (int)34918);
        }

        @Override
        public long gpuNow() {
            return GL32.glGetInteger64((int)36392);
        }
    }
}

