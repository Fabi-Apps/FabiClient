/*
 * Decompiled with CFR 0.152.
 */
package net.millida.vendor.rnnoise;

final class KissFft {
    private static final int MAX_FACTORS = 8;
    final int nfft;
    private final float scale;
    private final int[] factors = new int[16];
    private final int[] fstride = new int[9];
    private final int stages;
    private final int[] bitrev;
    private final float[] twr;
    private final float[] twi;

    KissFft(int nfft) {
        int m;
        this.nfft = nfft;
        this.scale = 1.0f / (float)nfft;
        this.twr = new float[nfft];
        this.twi = new float[nfft];
        double pi = Math.PI;
        for (int i = 0; i < nfft; ++i) {
            double phase = -2.0 * pi / (double)nfft * (double)i;
            this.twr[i] = (float)Math.cos(phase);
            this.twi[i] = (float)Math.sin(phase);
        }
        if (!KissFft.factor(nfft, this.factors)) {
            throw new IllegalArgumentException("fft size " + nfft + " has a prime factor above 5");
        }
        this.bitrev = new int[nfft];
        this.computeBitrev(0, 0, 1, 1, 0);
        this.fstride[0] = 1;
        int count = 0;
        do {
            int p = this.factors[2 * count];
            m = this.factors[2 * count + 1];
            this.fstride[count + 1] = this.fstride[count] * p;
            ++count;
        } while (m != 1);
        this.stages = count;
    }

    void forward(float[] inR, float[] inI, float[] outR, float[] outI) {
        for (int i = 0; i < this.nfft; ++i) {
            outR[this.bitrev[i]] = this.scale * inR[i];
            outI[this.bitrev[i]] = this.scale * inI[i];
        }
        int m = this.factors[2 * this.stages - 1];
        for (int i = this.stages - 1; i >= 0; --i) {
            int m2 = i != 0 ? this.factors[2 * i - 1] : 1;
            switch (this.factors[2 * i]) {
                case 2: {
                    KissFft.bfly2(outR, outI, m, this.fstride[i]);
                    break;
                }
                case 4: {
                    this.bfly4(outR, outI, this.fstride[i], m, this.fstride[i], m2);
                    break;
                }
                case 3: {
                    this.bfly3(outR, outI, this.fstride[i], m, this.fstride[i], m2);
                    break;
                }
                default: {
                    this.bfly5(outR, outI, this.fstride[i], m, this.fstride[i], m2);
                }
            }
            m = m2;
        }
    }

    private void computeBitrev(int fout, int f, int stride, int inStride, int factor) {
        int p = this.factors[factor];
        int m = this.factors[factor + 1];
        if (m == 1) {
            for (int j = 0; j < p; ++j) {
                this.bitrev[f] = fout + j;
                f += stride * inStride;
            }
        } else {
            for (int j = 0; j < p; ++j) {
                this.computeBitrev(fout, f, stride * p, inStride, factor + 2);
                f += stride * inStride;
                fout += m;
            }
        }
    }

    private static boolean factor(int n, int[] facbuf) {
        int i;
        int p = 4;
        int stages = 0;
        int nbak = n;
        while (true) {
            if (n % p != 0) {
                switch (p) {
                    case 4: {
                        p = 2;
                        break;
                    }
                    case 2: {
                        p = 3;
                        break;
                    }
                    default: {
                        p += 2;
                    }
                }
                if (p <= 32000 && (long)p * (long)p <= (long)n) continue;
                p = n;
                continue;
            }
            n /= p;
            if (p > 5) {
                return false;
            }
            facbuf[2 * stages] = p;
            if (p == 2 && stages > 1) {
                facbuf[2 * stages] = 4;
                facbuf[2] = 2;
            }
            ++stages;
            if (n <= 1) break;
        }
        n = nbak;
        for (i = 0; i < stages / 2; ++i) {
            int tmp = facbuf[2 * i];
            facbuf[2 * i] = facbuf[2 * (stages - i - 1)];
            facbuf[2 * (stages - i - 1)] = tmp;
        }
        for (i = 0; i < stages; ++i) {
            facbuf[2 * i + 1] = n /= facbuf[2 * i];
        }
        return true;
    }

    private static void bfly2(float[] r, float[] im, int m, int n) {
        if (m == 1) {
            int f = 0;
            for (int i = 0; i < n; ++i) {
                float tr = r[f + 1];
                float ti = im[f + 1];
                r[f + 1] = r[f] - tr;
                im[f + 1] = im[f] - ti;
                int n2 = f;
                r[n2] = r[n2] + tr;
                int n3 = f;
                im[n3] = im[n3] + ti;
                f += 2;
            }
            return;
        }
        float tw = 0.70710677f;
        int f = 0;
        for (int i = 0; i < n; ++i) {
            int f2 = f + 4;
            float tr = r[f2];
            float ti = im[f2];
            r[f2] = r[f] - tr;
            im[f2] = im[f] - ti;
            int n4 = f;
            r[n4] = r[n4] + tr;
            int n5 = f;
            im[n5] = im[n5] + ti;
            tr = (r[f2 + 1] + im[f2 + 1]) * tw;
            ti = (im[f2 + 1] - r[f2 + 1]) * tw;
            r[f2 + 1] = r[f + 1] - tr;
            im[f2 + 1] = im[f + 1] - ti;
            int n6 = f + 1;
            r[n6] = r[n6] + tr;
            int n7 = f + 1;
            im[n7] = im[n7] + ti;
            tr = im[f2 + 2];
            ti = -r[f2 + 2];
            r[f2 + 2] = r[f + 2] - tr;
            im[f2 + 2] = im[f + 2] - ti;
            int n8 = f + 2;
            r[n8] = r[n8] + tr;
            int n9 = f + 2;
            im[n9] = im[n9] + ti;
            tr = (im[f2 + 3] - r[f2 + 3]) * tw;
            ti = -(im[f2 + 3] + r[f2 + 3]) * tw;
            r[f2 + 3] = r[f + 3] - tr;
            im[f2 + 3] = im[f + 3] - ti;
            int n10 = f + 3;
            r[n10] = r[n10] + tr;
            int n11 = f + 3;
            im[n11] = im[n11] + ti;
            f += 8;
        }
    }

    private void bfly4(float[] r, float[] im, int stride, int m, int n, int mm) {
        if (m == 1) {
            int f = 0;
            for (int i = 0; i < n; ++i) {
                float s0r = r[f] - r[f + 2];
                float s0i = im[f] - im[f + 2];
                int n2 = f;
                r[n2] = r[n2] + r[f + 2];
                int n3 = f;
                im[n3] = im[n3] + im[f + 2];
                float s1r = r[f + 1] + r[f + 3];
                float s1i = im[f + 1] + im[f + 3];
                r[f + 2] = r[f] - s1r;
                im[f + 2] = im[f] - s1i;
                int n4 = f;
                r[n4] = r[n4] + s1r;
                int n5 = f;
                im[n5] = im[n5] + s1i;
                s1r = r[f + 1] - r[f + 3];
                s1i = im[f + 1] - im[f + 3];
                r[f + 1] = s0r + s1i;
                im[f + 1] = s0i - s1r;
                r[f + 3] = s0r - s1i;
                im[f + 3] = s0i + s1r;
                f += 4;
            }
            return;
        }
        int m2 = 2 * m;
        int m3 = 3 * m;
        for (int i = 0; i < n; ++i) {
            int f = i * mm;
            int tw1 = 0;
            int tw2 = 0;
            int tw3 = 0;
            for (int j = 0; j < m; ++j) {
                float s0r = r[f + m] * this.twr[tw1] - im[f + m] * this.twi[tw1];
                float s0i = r[f + m] * this.twi[tw1] + im[f + m] * this.twr[tw1];
                float s1r = r[f + m2] * this.twr[tw2] - im[f + m2] * this.twi[tw2];
                float s1i = r[f + m2] * this.twi[tw2] + im[f + m2] * this.twr[tw2];
                float s2r = r[f + m3] * this.twr[tw3] - im[f + m3] * this.twi[tw3];
                float s2i = r[f + m3] * this.twi[tw3] + im[f + m3] * this.twr[tw3];
                float s5r = r[f] - s1r;
                float s5i = im[f] - s1i;
                int n6 = f;
                r[n6] = r[n6] + s1r;
                int n7 = f;
                im[n7] = im[n7] + s1i;
                float s3r = s0r + s2r;
                float s3i = s0i + s2i;
                float s4r = s0r - s2r;
                float s4i = s0i - s2i;
                r[f + m2] = r[f] - s3r;
                im[f + m2] = im[f] - s3i;
                tw1 += stride;
                tw2 += stride * 2;
                tw3 += stride * 3;
                int n8 = f;
                r[n8] = r[n8] + s3r;
                int n9 = f;
                im[n9] = im[n9] + s3i;
                r[f + m] = s5r + s4i;
                im[f + m] = s5i - s4r;
                r[f + m3] = s5r - s4i;
                im[f + m3] = s5i + s4r;
                ++f;
            }
        }
    }

    private void bfly3(float[] r, float[] im, int stride, int m, int n, int mm) {
        int m2 = 2 * m;
        float epi3i = this.twi[stride * m];
        for (int i = 0; i < n; ++i) {
            int f = i * mm;
            int tw1 = 0;
            int tw2 = 0;
            int k = m;
            do {
                float s1r = r[f + m] * this.twr[tw1] - im[f + m] * this.twi[tw1];
                float s1i = r[f + m] * this.twi[tw1] + im[f + m] * this.twr[tw1];
                float s2r = r[f + m2] * this.twr[tw2] - im[f + m2] * this.twi[tw2];
                float s2i = r[f + m2] * this.twi[tw2] + im[f + m2] * this.twr[tw2];
                float s3r = s1r + s2r;
                float s3i = s1i + s2i;
                float s0r = s1r - s2r;
                float s0i = s1i - s2i;
                tw1 += stride;
                tw2 += stride * 2;
                r[f + m] = r[f] - s3r * 0.5f;
                im[f + m] = im[f] - s3i * 0.5f;
                s0r *= epi3i;
                int n2 = f;
                r[n2] = r[n2] + s3r;
                int n3 = f;
                im[n3] = im[n3] + s3i;
                r[f + m2] = r[f + m] + (s0i *= epi3i);
                im[f + m2] = im[f + m] - s0r;
                int n4 = f + m;
                r[n4] = r[n4] - s0i;
                int n5 = f + m;
                im[n5] = im[n5] + s0r;
                ++f;
            } while (--k != 0);
        }
    }

    private void bfly5(float[] r, float[] im, int stride, int m, int n, int mm) {
        float yar = this.twr[stride * m];
        float yai = this.twi[stride * m];
        float ybr = this.twr[stride * 2 * m];
        float ybi = this.twi[stride * 2 * m];
        for (int i = 0; i < n; ++i) {
            int f0 = i * mm;
            int f1 = f0 + m;
            int f2 = f0 + 2 * m;
            int f3 = f0 + 3 * m;
            int f4 = f0 + 4 * m;
            for (int u = 0; u < m; ++u) {
                float s0r = r[f0];
                float s0i = im[f0];
                int t1 = u * stride;
                int t2 = 2 * u * stride;
                int t3 = 3 * u * stride;
                int t4 = 4 * u * stride;
                float s1r = r[f1] * this.twr[t1] - im[f1] * this.twi[t1];
                float s1i = r[f1] * this.twi[t1] + im[f1] * this.twr[t1];
                float s2r = r[f2] * this.twr[t2] - im[f2] * this.twi[t2];
                float s2i = r[f2] * this.twi[t2] + im[f2] * this.twr[t2];
                float s3r = r[f3] * this.twr[t3] - im[f3] * this.twi[t3];
                float s3i = r[f3] * this.twi[t3] + im[f3] * this.twr[t3];
                float s4r = r[f4] * this.twr[t4] - im[f4] * this.twi[t4];
                float s4i = r[f4] * this.twi[t4] + im[f4] * this.twr[t4];
                float s7r = s1r + s4r;
                float s7i = s1i + s4i;
                float s10r = s1r - s4r;
                float s10i = s1i - s4i;
                float s8r = s2r + s3r;
                float s8i = s2i + s3i;
                float s9r = s2r - s3r;
                float s9i = s2i - s3i;
                r[f0] = r[f0] + (s7r + s8r);
                im[f0] = im[f0] + (s7i + s8i);
                float s5r = s0r + (s7r * yar + s8r * ybr);
                float s5i = s0i + (s7i * yar + s8i * ybr);
                float s6r = s10i * yai + s9i * ybi;
                float s6i = -(s10r * yai + s9r * ybi);
                r[f1] = s5r - s6r;
                im[f1] = s5i - s6i;
                r[f4] = s5r + s6r;
                im[f4] = s5i + s6i;
                float s11r = s0r + (s7r * ybr + s8r * yar);
                float s11i = s0i + (s7i * ybr + s8i * yar);
                float s12r = s9i * yai - s10i * ybi;
                float s12i = s10r * ybi - s9r * yai;
                r[f2] = s11r + s12r;
                im[f2] = s11i + s12i;
                r[f3] = s11r - s12r;
                im[f3] = s11i - s12i;
                ++f0;
                ++f1;
                ++f2;
                ++f3;
                ++f4;
            }
        }
    }
}

