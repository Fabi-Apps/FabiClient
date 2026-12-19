/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import java.util.Locale;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.FgConfig;

public final class TemporalJitter {
    private static final float REFERENCE_FPS = 120.0f;
    private static final float MIN_RATE_SCALE = 0.15f;
    private static final float NATURAL_MIN_RATE_SCALE = 0.75f;
    private static final float ORDER_COVERAGE = 0.438f;
    private static final float HISTORY_SECONDS = 0.052f;
    private static final float ORDER_HYSTERESIS = 1.12f;
    private static final float ORDER_MAX_OUTPUT_SWING = 0.74f;
    private static final float CRAWL_BUDGET = 0.1f;
    public static final int ORDER_NATURAL = 0;
    public static final int ORDER_WALK = 1;
    public static final int ORDER_BOUNDED = 2;
    private static int frameIndex = 0;
    private static boolean smoothActive = false;
    private static boolean fullCover = false;
    private static int forcedOrder = -1;
    private static long stateLogNanos;
    private static int loggedOrder;
    private static int loggedForced;
    private static int activeOrder;
    private static int[] smoothOrder;
    private static int smoothOrderLength;
    private static int[] boundedOrder;
    private static int boundedOrderLength;
    private static float boundedOrderScale;
    private static float activeScale;

    public static int cycleForcedOrder() {
        forcedOrder = forcedOrder >= 2 ? -1 : forcedOrder + 1;
        return forcedOrder;
    }

    public static int forcedOrder() {
        return forcedOrder;
    }

    public static void logState(float sustainedFps, int points, int width, int height, float renderScale) {
        long now = System.nanoTime();
        boolean changed = activeOrder != loggedOrder || forcedOrder != loggedForced;
        boolean repeat = FgConfig.get().isPerformanceOverlayEnabled();
        if (changed || repeat && now - stateLogNanos >= 5000000000L) {
            stateLogNanos = now;
            loggedOrder = activeOrder;
            loggedForced = forcedOrder;
            String name = activeOrder == 1 ? "\u0445\u043e\u0434\u044c\u0431\u0430" : (activeOrder == 2 ? "\u043f\u043e\u0432\u043e\u0434\u043e\u043a" : "\u043d\u0430\u0442\u0443\u0440\u0430\u043b\u044c\u043d\u044b\u0439");
            Fg.LOGGER.info("FabiClient FG: \u0434\u0436\u0438\u0442\u0442\u0435\u0440 \u2014 \u043f\u043e\u0440\u044f\u0434\u043e\u043a {}{}, \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u0445 {} \u043a/\u0441, \u0430\u043c\u043f\u043b\u0438\u0442\u0443\u0434\u0430 {} %, \u0442\u043e\u0447\u0435\u043a {}, \u0440\u0435\u043d\u0434\u0435\u0440 {}x{} ({})", new Object[]{name, forcedOrder >= 0 ? " (\u041f\u0420\u0418\u041d\u0423\u0414\u0418\u0422\u0415\u041b\u042c\u041d\u041e, Ctrl+U)" : "", Math.round(sustainedFps), TemporalJitter.activePercent(), points, width, height, String.format(Locale.ROOT, "%.2f", Float.valueOf(renderScale))});
        }
    }

    private TemporalJitter() {
    }

    public static void reset() {
        frameIndex = 0;
        activeScale = 0.0f;
    }

    public static int activePercent() {
        return Math.round(activeScale * 100.0f);
    }

    public static void recordScale(float scale) {
        activeScale = scale;
    }

    public static float rateScale(float sustainedFps, boolean smoothOrder) {
        if (!(sustainedFps > 1.0f)) {
            return 1.0f;
        }
        float floor = smoothOrder ? 0.15f : 0.75f;
        float ratio = sustainedFps / 120.0f;
        return Math.max(floor, Math.min(1.0f, ratio * ratio));
    }

    public static int orderForRate(boolean enabled, float sustainedFps, int sequenceLength, float renderScale) {
        if (forcedOrder >= 0) {
            smoothActive = forcedOrder != 0;
            activeOrder = forcedOrder;
            return activeOrder;
        }
        if (!enabled) {
            smoothActive = false;
            activeOrder = 0;
            return 0;
        }
        float onAbove = 0.438f * (float)sequenceLength / 0.052f;
        float offBelow = onAbove / 1.12f;
        if (smoothActive ? sustainedFps < offBelow : sustainedFps > onAbove) {
            boolean bl = smoothActive = !smoothActive;
        }
        if (!smoothActive) {
            activeOrder = 0;
            return 0;
        }
        if (0.5f / Math.max(renderScale, 0.05f) > 0.74f) {
            fullCover = false;
            activeOrder = 2;
            return activeOrder;
        }
        float coverAt = (float)sequenceLength / 0.052f;
        if (fullCover ? sustainedFps < coverAt : sustainedFps > coverAt * 1.12f) {
            fullCover = !fullCover;
        }
        activeOrder = fullCover ? 1 : 2;
        return activeOrder;
    }

    public static boolean isSmoothActive() {
        return smoothActive;
    }

    public static int activeOrderKind() {
        return activeOrder;
    }

    public static void next(int sequenceLength, int orderKind, float renderScale, float[] out) {
        int slot = frameIndex % sequenceLength;
        ++frameIndex;
        int[] permutation = orderKind == 1 ? TemporalJitter.order(sequenceLength) : (int[])(orderKind == 2 ? TemporalJitter.bounded(sequenceLength, renderScale) : null);
        int haltonIndex = (permutation != null ? permutation[slot] : slot) + 1;
        out[0] = TemporalJitter.halton(haltonIndex, 2) - 0.5f;
        out[1] = TemporalJitter.halton(haltonIndex, 3) - 0.5f;
    }

    private static int[] order(int length) {
        if (smoothOrder != null && smoothOrderLength == length) {
            return smoothOrder;
        }
        float[] px = new float[length];
        float[] py = new float[length];
        for (int i = 0; i < length; ++i) {
            px[i] = TemporalJitter.halton(i + 1, 2);
            py[i] = TemporalJitter.halton(i + 1, 3);
        }
        int[] built = new int[length];
        boolean[] used = new boolean[length];
        used[0] = true;
        for (int k = 1; k < length; ++k) {
            int prev = built[k - 1];
            int best = -1;
            float bestDistance = Float.MAX_VALUE;
            for (int c = 0; c < length; ++c) {
                float dy;
                float dx;
                float d;
                if (used[c] || !((d = (dx = px[c] - px[prev]) * dx + (dy = py[c] - py[prev]) * dy) < bestDistance)) continue;
                bestDistance = d;
                best = c;
            }
            built[k] = best;
            used[best] = true;
        }
        smoothOrder = built;
        smoothOrderLength = length;
        return built;
    }

    private static int[] bounded(int length, float renderScale) {
        if (boundedOrder != null && boundedOrderLength == length && boundedOrderScale == renderScale) {
            return boundedOrder;
        }
        float[] px = new float[length];
        float[] py = new float[length];
        for (int i = 0; i < length; ++i) {
            px[i] = TemporalJitter.halton(i + 1, 2) - 0.5f;
            py[i] = TemporalJitter.halton(i + 1, 3) - 0.5f;
        }
        int[] natural = new int[length];
        int i = 0;
        while (i < length) {
            natural[i] = i++;
        }
        i = Math.max(1, (int)Math.ceil(0.438f * (float)length));
        float budget = 0.1f * renderScale;
        float lo = 0.0f;
        float hi = 1.0f;
        int[] best = null;
        for (int ix = 0; ix < 14; ++ix) {
            float mid = 0.5f * (lo + hi);
            int[] candidate = TemporalJitter.constrained(px, py, length, i, mid);
            if (TemporalJitter.worstCrawl(px, py, candidate, i) <= budget) {
                best = candidate;
                lo = mid;
                continue;
            }
            hi = mid;
        }
        int[] chosen = best != null && !(TemporalJitter.meanStep(px, py, best) >= TemporalJitter.meanStep(px, py, natural)) ? best : natural;
        boundedOrder = chosen;
        boundedOrderLength = length;
        boundedOrderScale = renderScale;
        return chosen;
    }

    private static int[] constrained(float[] px, float[] py, int length, int window, float tolerance) {
        int[] built = new int[length];
        boolean[] used = new boolean[length];
        used[0] = true;
        for (int k = 1; k < length; ++k) {
            int prev = built[k - 1];
            int best = -1;
            float bestDistance = Float.MAX_VALUE;
            int fallback = -1;
            float fallbackDrift = Float.MAX_VALUE;
            for (int c = 0; c < length; ++c) {
                float dy;
                float dx;
                float d;
                float drift;
                if (used[c]) continue;
                int count = Math.min(window, k + 1);
                float cx = px[c];
                float cy = py[c];
                for (int back = 1; back < count; ++back) {
                    cx += px[built[k - back]];
                    cy += py[built[k - back]];
                }
                if ((drift = (float)Math.sqrt((cx /= (float)count) * cx + (cy /= (float)count) * cy)) < fallbackDrift) {
                    fallbackDrift = drift;
                    fallback = c;
                }
                if (drift > tolerance || !((d = (dx = px[c] - px[prev]) * dx + (dy = py[c] - py[prev]) * dy) < bestDistance)) continue;
                bestDistance = d;
                best = c;
            }
            built[k] = best >= 0 ? best : fallback;
            used[built[k]] = true;
        }
        return built;
    }

    private static float worstCrawl(float[] px, float[] py, int[] order, int from) {
        float worst = 0.0f;
        for (int window = from; window < order.length; ++window) {
            worst = Math.max(worst, TemporalJitter.crawlAt(px, py, order, window));
        }
        return worst;
    }

    private static float crawlAt(float[] px, float[] py, int[] order, int window) {
        int n = order.length;
        int count = Math.min(window, n);
        float[] cx = new float[n];
        float[] cy = new float[n];
        for (int s = 0; s < n; ++s) {
            float sx = 0.0f;
            float sy = 0.0f;
            for (int k = 0; k < count; ++k) {
                int idx = order[(s + k) % n];
                sx += px[idx];
                sy += py[idx];
            }
            cx[s] = sx / (float)count;
            cy[s] = sy / (float)count;
        }
        float worst = 0.0f;
        for (int harmonic = 1; harmonic <= 2; ++harmonic) {
            double reX = 0.0;
            double imX = 0.0;
            double reY = 0.0;
            double imY = 0.0;
            for (int s = 0; s < n; ++s) {
                double angle = Math.PI * -2 * (double)harmonic * (double)s / (double)n;
                double cos = Math.cos(angle);
                double sin = Math.sin(angle);
                reX += (double)cx[s] * cos;
                imX += (double)cx[s] * sin;
                reY += (double)cy[s] * cos;
                imY += (double)cy[s] * sin;
            }
            double ampX = 2.0 * Math.sqrt(reX * reX + imX * imX) / (double)n;
            double ampY = 2.0 * Math.sqrt(reY * reY + imY * imY) / (double)n;
            worst = Math.max(worst, (float)Math.sqrt(ampX * ampX + ampY * ampY));
        }
        return worst;
    }

    private static float meanStep(float[] px, float[] py, int[] order) {
        int n = order.length;
        double step = 0.0;
        for (int k = 0; k < n; ++k) {
            float dx = px[order[(k + 1) % n]] - px[order[k]];
            float dy = py[order[(k + 1) % n]] - py[order[k]];
            step += Math.sqrt(dx * dx + dy * dy);
        }
        return (float)(step / (double)n);
    }

    private static float halton(int index, int base) {
        float result = 0.0f;
        float fraction = 1.0f / (float)base;
        int i = index;
        while (i > 0) {
            result += fraction * (float)(i % base);
            i /= base;
            fraction /= (float)base;
        }
        return result;
    }

    static {
        loggedOrder = -2;
        loggedForced = -2;
        activeOrder = 0;
        activeScale = 1.0f;
    }
}

