/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

public final class BiteSprite {
    public static final int OPAQUE = 26;
    public static final int UNTINTED = 0;
    public static final int EMPTY_GLASS = 1357444351;
    static final float RADIUS_SHARE = 0.2f;
    static final float MIN_RADIUS = 1.6f;
    static final float KEEP_SHARE = 0.18f;
    static final float RIM_DARKEN = 0.72f;
    static final float STEP_ANGLE = 0.95f;

    private BiteSprite() {
    }

    public static Picture compose(int width, int height, int[][] layers, int[] tints) {
        int count = width * height;
        int[] out = new int[count];
        boolean[] liquid = new boolean[count];
        for (int layer = 0; layer < layers.length; ++layer) {
            int[] pixels = layers[layer];
            if (pixels == null || pixels.length < count) continue;
            int tint = tints == null || layer >= tints.length ? 0 : tints[layer];
            for (int i = 0; i < count; ++i) {
                int src;
                int n = src = tint == 0 ? pixels[i] : BiteSprite.multiply(pixels[i], tint);
                if (src >>> 24 < 26) continue;
                out[i] = BiteSprite.over(src, out[i]);
                liquid[i] = tint != 0;
            }
        }
        return new Picture(width, height, out, liquid);
    }

    public static int[] bite(int[] argb, int width, int height, long seed, int bites) {
        float dy;
        float angle;
        float dx;
        float[] edge;
        int[] out = (int[])argb.clone();
        int total = BiteSprite.opaque(out);
        if (bites <= 0 || total == 0) {
            return out;
        }
        float cx = 0.0f;
        float cy = 0.0f;
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                if (out[y * width + x] >>> 24 < 26) continue;
                cx += (float)x;
                cy += (float)y;
            }
        }
        cx /= (float)total;
        cy /= (float)total;
        float base = (float)((double)(seed >>> 8 & 0xFFFFL) / 65536.0 * Math.PI * 2.0);
        int direction = (seed & 1L) == 0L ? 1 : -1;
        float size = Math.max(width, height);
        int keep = Math.max(1, Math.round((float)total * 0.18f));
        for (int bite = 0; bite < bites && (edge = BiteSprite.edge(out, width, height, cx, cy, dx = (float)Math.cos(angle = base + (float)(direction * bite) * 0.95f), dy = (float)Math.sin(angle))) != null; ++bite) {
            float jitter = (float)(seed >>> 16 + bite * 5 % 40 & 7L) / 7.0f;
            float radius = Math.max(1.6f, size * 0.2f * (0.85f + 0.3f * jitter));
            float bx = edge[0] + dx * radius * 0.35f;
            float by = edge[1] + dy * radius * 0.35f;
            if (BiteSprite.opaque(out) - BiteSprite.inside(out, width, height, bx, by, radius) < keep) break;
            BiteSprite.carve(out, width, height, bx, by, radius);
        }
        return out;
    }

    public static int[] drain(Picture picture, int level, int levels) {
        int[] out = (int[])picture.argb.clone();
        if (level <= 0 || levels <= 0) {
            return out;
        }
        int width = picture.width;
        int top = -1;
        int bottom = -1;
        for (int i = 0; i < out.length; ++i) {
            if (!picture.liquid[i]) continue;
            int row = i / width;
            top = top < 0 ? row : Math.min(top, row);
            bottom = Math.max(bottom, row);
        }
        if (top < 0) {
            return out;
        }
        int rows = bottom - top + 1;
        int gone = Math.min(rows, Math.round((float)(rows * Math.min(level, levels)) / (float)(levels + 1)));
        int surface = top + gone;
        for (int i = 0; i < out.length; ++i) {
            if (!picture.liquid[i] || i / width >= surface) continue;
            out[i] = 1357444351;
        }
        return out;
    }

    public static long seed(String itemId) {
        long hash = 1125899906842597L;
        String text = itemId == null ? "" : itemId;
        for (int i = 0; i < text.length(); ++i) {
            hash = 31L * hash + (long)text.charAt(i);
        }
        hash ^= hash >>> 33;
        hash *= -49064778989728563L;
        hash ^= hash >>> 33;
        return hash;
    }

    static int opaque(int[] argb) {
        int count = 0;
        for (int pixel : argb) {
            if (pixel >>> 24 < 26) continue;
            ++count;
        }
        return count;
    }

    private static float[] edge(int[] argb, int width, int height, float cx, float cy, float dx, float dy) {
        float[] last = null;
        float reach = Math.max(width, height);
        for (float t = 0.0f; t <= reach; t += 0.25f) {
            int x = Math.round(cx + dx * t);
            int y = Math.round(cy + dy * t);
            if (x < 0 || y < 0 || x >= width || y >= height) break;
            if (argb[y * width + x] >>> 24 < 26) continue;
            last = new float[]{x, y};
        }
        return last;
    }

    private static int inside(int[] argb, int width, int height, float bx, float by, float radius) {
        int count = 0;
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                if (argb[y * width + x] >>> 24 < 26 || !BiteSprite.within(x, y, bx, by, radius)) continue;
                ++count;
            }
        }
        return count;
    }

    private static void carve(int[] argb, int width, int height, float bx, float by, float radius) {
        int x;
        int y;
        for (y = 0; y < height; ++y) {
            for (x = 0; x < width; ++x) {
                if (!BiteSprite.within(x, y, bx, by, radius)) continue;
                argb[y * width + x] = 0;
            }
        }
        for (y = 0; y < height; ++y) {
            for (x = 0; x < width; ++x) {
                int i = y * width + x;
                if (argb[i] >>> 24 < 26 || BiteSprite.within(x, y, bx, by, radius) || !BiteSprite.within(x, y, bx, by, radius + 1.0f)) continue;
                argb[i] = BiteSprite.darken(argb[i], 0.72f);
            }
        }
    }

    private static boolean within(int x, int y, float bx, float by, float radius) {
        float dx = (float)x + 0.5f - (bx + 0.5f);
        float dy = (float)y + 0.5f - (by + 0.5f);
        return dx * dx + dy * dy <= radius * radius;
    }

    static int multiply(int argb, int tint) {
        int a = argb >>> 24;
        int r = (argb >> 16 & 0xFF) * (tint >> 16 & 0xFF) / 255;
        int g = (argb >> 8 & 0xFF) * (tint >> 8 & 0xFF) / 255;
        int b = (argb & 0xFF) * (tint & 0xFF) / 255;
        return a << 24 | r << 16 | g << 8 | b;
    }

    static int over(int top, int bottom) {
        int ta = top >>> 24;
        if (ta >= 255 || bottom >>> 24 == 0) {
            return top;
        }
        float t = (float)ta / 255.0f;
        int ba = bottom >>> 24;
        int a = Math.min(255, Math.round((float)ta + (float)ba * (1.0f - t)));
        int r = Math.round((float)(top >> 16 & 0xFF) * t + (float)(bottom >> 16 & 0xFF) * (1.0f - t));
        int g = Math.round((float)(top >> 8 & 0xFF) * t + (float)(bottom >> 8 & 0xFF) * (1.0f - t));
        int b = Math.round((float)(top & 0xFF) * t + (float)(bottom & 0xFF) * (1.0f - t));
        return a << 24 | r << 16 | g << 8 | b;
    }

    private static int darken(int argb, float factor) {
        int r = Math.round((float)(argb >> 16 & 0xFF) * factor);
        int g = Math.round((float)(argb >> 8 & 0xFF) * factor);
        int b = Math.round((float)(argb & 0xFF) * factor);
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    public static final class Picture {
        public final int width;
        public final int height;
        public final int[] argb;
        public final boolean[] liquid;

        public Picture(int width, int height, int[] argb, boolean[] liquid) {
            this.width = width;
            this.height = height;
            this.argb = argb;
            this.liquid = liquid;
        }

        public boolean hasLiquid() {
            for (boolean each : this.liquid) {
                if (!each) continue;
                return true;
            }
            return false;
        }
    }
}

