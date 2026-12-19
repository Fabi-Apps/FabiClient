/*
 * Decompiled with CFR 0.152.
 */
package net.millida.vendor.rnnoise;

final class Pitch {
    private static final int[] SECOND_CHECK = new int[]{0, 0, 3, 2, 3, 2, 5, 2, 3, 2, 3, 2, 5, 2, 3, 2};
    private final float[] xLp4;
    private final float[] yLp4;
    private final float[] xcorr;
    private final float[] yyLookup;
    private final float[] ac = new float[5];
    private final float[] lpc = new float[4];
    private final float[] lpc2 = new float[5];
    private final int[] bestPitch = new int[2];
    private final float[] dual = new float[2];

    Pitch(int frameSize, int maxPeriod, int maxPitch) {
        this.xLp4 = new float[frameSize >> 2];
        this.yLp4 = new float[frameSize + maxPitch >> 2];
        this.xcorr = new float[maxPitch >> 1];
        this.yyLookup = new float[maxPeriod / 2 + 1];
    }

    void downsample(float[] x, float[] xLp, int len) {
        int i;
        int half = len >> 1;
        for (i = 1; i < half; ++i) {
            xLp[i] = 0.5f * (0.5f * (x[2 * i - 1] + x[2 * i + 1]) + x[2 * i]);
        }
        xLp[0] = 0.5f * (0.5f * x[1] + x[0]);
        Pitch.autocorr(xLp, this.ac, 4, half);
        this.ac[0] = this.ac[0] * 1.0001f;
        for (i = 1; i <= 4; ++i) {
            int n = i;
            this.ac[n] = this.ac[n] - this.ac[i] * (0.008f * (float)i) * (0.008f * (float)i);
        }
        Pitch.lpc(this.lpc, this.ac, 4);
        float tmp = 1.0f;
        for (int i2 = 0; i2 < 4; ++i2) {
            tmp = 0.9f * tmp;
            this.lpc[i2] = this.lpc[i2] * tmp;
        }
        float c1 = 0.8f;
        this.lpc2[0] = this.lpc[0] + 0.8f;
        this.lpc2[1] = this.lpc[1] + c1 * this.lpc[0];
        this.lpc2[2] = this.lpc[2] + c1 * this.lpc[1];
        this.lpc2[3] = this.lpc[3] + c1 * this.lpc[2];
        this.lpc2[4] = c1 * this.lpc[3];
        Pitch.fir5(xLp, this.lpc2, half);
    }

    private static void fir5(float[] x, float[] num, int n) {
        float num0 = num[0];
        float num1 = num[1];
        float num2 = num[2];
        float num3 = num[3];
        float num4 = num[4];
        float mem0 = 0.0f;
        float mem1 = 0.0f;
        float mem2 = 0.0f;
        float mem3 = 0.0f;
        float mem4 = 0.0f;
        for (int i = 0; i < n; ++i) {
            float sum = x[i];
            sum += num0 * mem0;
            sum += num1 * mem1;
            sum += num2 * mem2;
            sum += num3 * mem3;
            sum += num4 * mem4;
            mem4 = mem3;
            mem3 = mem2;
            mem2 = mem1;
            mem1 = mem0;
            mem0 = x[i];
            x[i] = sum;
        }
    }

    private static void autocorr(float[] x, float[] ac, int lag, int n) {
        int k;
        int fastN = n - lag;
        for (k = 0; k <= lag; ++k) {
            ac[k] = Pitch.innerProduct(x, 0, x, k, fastN);
        }
        k = 0;
        while (k <= lag) {
            float d = 0.0f;
            for (int i = k + fastN; i < n; ++i) {
                d += x[i] * x[i - k];
            }
            int n2 = k++;
            ac[n2] = ac[n2] + d;
        }
    }

    private static void lpc(float[] lpc, float[] ac, int p) {
        int i;
        float error = ac[0];
        for (i = 0; i < p; ++i) {
            lpc[i] = 0.0f;
        }
        if (ac[0] == 0.0f) {
            return;
        }
        for (i = 0; i < p; ++i) {
            float r;
            float rr = 0.0f;
            for (int j = 0; j < i; ++j) {
                rr += lpc[j] * ac[i - j];
            }
            lpc[i] = r = -(rr += ac[i + 1]) / error;
            for (int j = 0; j < i + 1 >> 1; ++j) {
                float tmp1 = lpc[j];
                float tmp2 = lpc[i - 1 - j];
                lpc[j] = tmp1 + r * tmp2;
                lpc[i - 1 - j] = tmp2 + r * tmp1;
            }
            if ((error -= r * r * error) < 0.001f * ac[0]) break;
        }
    }

    static float innerProduct(float[] x, int xo, float[] y, int yo, int n) {
        float xy = 0.0f;
        for (int i = 0; i < n; ++i) {
            xy += x[xo + i] * y[yo + i];
        }
        return xy;
    }

    private void dualInnerProduct(float[] x, int xo, int y1, int y2, int n) {
        float xy1 = 0.0f;
        float xy2 = 0.0f;
        for (int i = 0; i < n; ++i) {
            xy1 += x[xo + i] * x[y1 + i];
            xy2 += x[xo + i] * x[y2 + i];
        }
        this.dual[0] = xy1;
        this.dual[1] = xy2;
    }

    private void findBestPitch(float[] xcorr, float[] y, int yo, int len, int maxPitch) {
        float syy = 1.0f;
        float bestNum0 = -1.0f;
        float bestNum1 = -1.0f;
        float bestDen0 = 0.0f;
        float bestDen1 = 0.0f;
        this.bestPitch[0] = 0;
        this.bestPitch[1] = 1;
        for (int j = 0; j < len; ++j) {
            syy += y[yo + j] * y[yo + j];
        }
        for (int i = 0; i < maxPitch; ++i) {
            if (xcorr[i] > 0.0f) {
                float num;
                float xcorr16 = xcorr[i];
                if ((num = (xcorr16 *= 1.0E-12f) * xcorr16) * bestDen1 > bestNum1 * syy) {
                    if (num * bestDen0 > bestNum0 * syy) {
                        bestNum1 = bestNum0;
                        bestDen1 = bestDen0;
                        this.bestPitch[1] = this.bestPitch[0];
                        bestNum0 = num;
                        bestDen0 = syy;
                        this.bestPitch[0] = i;
                    } else {
                        bestNum1 = num;
                        bestDen1 = syy;
                        this.bestPitch[1] = i;
                    }
                }
            }
            syy = 1.0f > (syy += y[yo + i + len] * y[yo + i + len] - y[yo + i] * y[yo + i]) ? 1.0f : syy;
        }
    }

    int search(float[] buf, int xo, int yo, int len, int maxPitch) {
        float b;
        float a;
        float c;
        int j;
        int lag = len + maxPitch;
        for (j = 0; j < len >> 2; ++j) {
            this.xLp4[j] = buf[xo + 2 * j];
        }
        for (j = 0; j < lag >> 2; ++j) {
            this.yLp4[j] = buf[yo + 2 * j];
        }
        for (int i = 0; i < maxPitch >> 2; ++i) {
            this.xcorr[i] = Pitch.innerProduct(this.xLp4, 0, this.yLp4, i, len >> 2);
        }
        this.findBestPitch(this.xcorr, this.yLp4, 0, len >> 2, maxPitch >> 2);
        int best0 = this.bestPitch[0];
        int best1 = this.bestPitch[1];
        for (int i = 0; i < maxPitch >> 1; ++i) {
            this.xcorr[i] = 0.0f;
            if (Math.abs(i - 2 * best0) > 2 && Math.abs(i - 2 * best1) > 2) continue;
            float sum = Pitch.innerProduct(buf, xo, buf, yo + i, len >> 1);
            this.xcorr[i] = -1.0f > sum ? -1.0f : sum;
        }
        this.findBestPitch(this.xcorr, buf, yo, len >> 1, maxPitch >> 1);
        int offset = this.bestPitch[0] > 0 && this.bestPitch[0] < (maxPitch >> 1) - 1 ? ((c = this.xcorr[this.bestPitch[0] + 1]) - (a = this.xcorr[this.bestPitch[0] - 1]) > 0.7f * ((b = this.xcorr[this.bestPitch[0]]) - a) ? 1 : (a - c > 0.7f * (b - c) ? -1 : 0)) : 0;
        return 2 * this.bestPitch[0] - offset;
    }

    private static float pitchGain(float xy, float xx, float yy) {
        return (float)((double)xy / Math.sqrt(1.0f + xx * yy));
    }

    float removeDoubling(float[] x, int maxPeriod, int minPeriod, int n, int[] period, int prevPeriod, float prevGain) {
        int result;
        int t1;
        float g0;
        int minPeriod0 = minPeriod;
        minPeriod /= 2;
        int t0 = period[0] / 2;
        prevPeriod /= 2;
        n /= 2;
        int xo = maxPeriod /= 2;
        if (t0 >= maxPeriod) {
            t0 = maxPeriod - 1;
        }
        int t = t0;
        this.dualInnerProduct(x, xo, xo, xo - t0, n);
        float xx = this.dual[0];
        float xy = this.dual[1];
        this.yyLookup[0] = xx;
        float yy = xx;
        for (int i = 1; i <= maxPeriod; ++i) {
            this.yyLookup[i] = 0.0f > (yy = yy + x[xo - i] * x[xo - i] - x[xo + n - i] * x[xo + n - i]) ? 0.0f : yy;
        }
        yy = this.yyLookup[t0];
        float bestXy = xy;
        float bestYy = yy;
        float g = g0 = Pitch.pitchGain(xy, xx, yy);
        for (int k = 2; k <= 15 && (t1 = (2 * t0 + k) / (2 * k)) >= minPeriod; ++k) {
            int t1b = k == 2 ? (t1 + t0 > maxPeriod ? t0 : t0 + t1) : (2 * SECOND_CHECK[k] * t0 + k) / (2 * k);
            this.dualInnerProduct(x, xo, xo - t1, xo - t1b, n);
            xy = 0.5f * (this.dual[0] + this.dual[1]);
            yy = 0.5f * (this.yyLookup[t1] + this.yyLookup[t1b]);
            float g1 = Pitch.pitchGain(xy, xx, yy);
            float cont = Math.abs(t1 - prevPeriod) <= 1 ? prevGain : (Math.abs(t1 - prevPeriod) <= 2 && 5 * k * k < t0 ? 0.5f * prevGain : 0.0f);
            float thresh = Pitch.max(0.3f, 0.7f * g0 - cont);
            if (t1 < 3 * minPeriod) {
                thresh = Pitch.max(0.4f, 0.85f * g0 - cont);
            } else if (t1 < 2 * minPeriod) {
                thresh = Pitch.max(0.5f, 0.9f * g0 - cont);
            }
            if (!(g1 > thresh)) continue;
            bestXy = xy;
            bestYy = yy;
            t = t1;
            g = g1;
        }
        bestXy = 0.0f > bestXy ? 0.0f : bestXy;
        float pg = bestYy <= bestXy ? 1.0f : bestXy / (bestYy + 1.0f);
        float c0 = Pitch.innerProduct(x, xo, x, xo - (t - 1), n);
        float c1 = Pitch.innerProduct(x, xo, x, xo - t, n);
        float c2 = Pitch.innerProduct(x, xo, x, xo - (t + 1), n);
        int offset = c2 - c0 > 0.7f * (c1 - c0) ? 1 : (c0 - c2 > 0.7f * (c1 - c2) ? -1 : 0);
        if (pg > g) {
            pg = g;
        }
        period[0] = (result = 2 * t + offset) < minPeriod0 ? minPeriod0 : result;
        return pg;
    }

    private static float max(float a, float b) {
        return a > b ? a : b;
    }
}

