/*
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

final class MilliRaster {
    private MilliRaster() {
    }

    static void fill(int[] out, int width, int height, float[][] rings, float[] m, int argb) {
        int total = 0;
        for (float[] ring : rings) {
            total += ring.length / 2;
        }
        if (total < 3) {
            return;
        }
        float[] xs = new float[total * 2];
        float minY = Float.MAX_VALUE;
        float maxY = -3.4028235E38f;
        int[] starts = new int[rings.length + 1];
        int at = 0;
        for (int r = 0; r < rings.length; ++r) {
            starts[r] = at;
            float[] ring = rings[r];
            int k = 0;
            while (k + 1 < ring.length) {
                float x = m[0] * ring[k] + m[2] * ring[k + 1] + m[4];
                float y = m[1] * ring[k] + m[3] * ring[k + 1] + m[5];
                xs[at * 2] = x;
                xs[at * 2 + 1] = y;
                minY = Math.min(minY, y);
                maxY = Math.max(maxY, y);
                ++at;
                k += 2;
            }
        }
        starts[rings.length] = at;
        int top = Math.max(0, (int)Math.ceil(minY - 0.5f));
        int bottom = Math.min(height - 1, (int)Math.floor(maxY - 0.5f));
        float[] cross = new float[total];
        int[] winds = new int[total];
        for (int row = top; row <= bottom; ++row) {
            float cy = (float)row + 0.5f;
            int count = 0;
            for (int r = 0; r < rings.length; ++r) {
                int from = starts[r];
                int to = starts[r + 1];
                for (int k = from; k < to; ++k) {
                    float y0 = xs[k * 2 + 1];
                    int next = k + 1 < to ? k + 1 : from;
                    float y1 = xs[next * 2 + 1];
                    if (y0 == y1 || cy < Math.min(y0, y1) || cy >= Math.max(y0, y1)) continue;
                    float x0 = xs[k * 2];
                    float x1 = xs[next * 2];
                    cross[count] = x0 + (cy - y0) * (x1 - x0) / (y1 - y0);
                    winds[count] = y1 > y0 ? 1 : -1;
                    ++count;
                }
            }
            if (count < 2) continue;
            MilliRaster.sort(cross, winds, count);
            int wind = 0;
            for (int k = 0; k < count - 1; ++k) {
                if ((wind += winds[k]) == 0) continue;
                int left = Math.max(0, (int)Math.ceil(cross[k] - 0.5f));
                int right = Math.min(width, (int)Math.ceil(cross[k + 1] - 0.5f));
                for (int x = left; x < right; ++x) {
                    int i = row * width + x;
                    out[i] = MilliRaster.over(out[i], argb);
                }
            }
        }
    }

    private static void sort(float[] cross, int[] winds, int count) {
        for (int i = 1; i < count; ++i) {
            float c = cross[i];
            int w = winds[i];
            int j = i - 1;
            while (j >= 0 && cross[j] > c) {
                cross[j + 1] = cross[j];
                winds[j + 1] = winds[j];
                --j;
            }
            cross[j + 1] = c;
            winds[j + 1] = w;
        }
    }

    static int over(int under, int top) {
        int ta = top >>> 24;
        if (ta == 255) {
            return top;
        }
        if (ta == 0) {
            return under;
        }
        float t = (float)ta / 255.0f;
        int ua = under >>> 24;
        float u = (float)ua / 255.0f * (1.0f - t);
        float a = t + u;
        if (a <= 0.0f) {
            return 0;
        }
        int r = Math.round(((float)(top >> 16 & 0xFF) * t + (float)(under >> 16 & 0xFF) * u) / a);
        int g = Math.round(((float)(top >> 8 & 0xFF) * t + (float)(under >> 8 & 0xFF) * u) / a);
        int b = Math.round(((float)(top & 0xFF) * t + (float)(under & 0xFF) * u) / a);
        return Math.round(a * 255.0f) << 24 | r << 16 | g << 8 | b;
    }
}

