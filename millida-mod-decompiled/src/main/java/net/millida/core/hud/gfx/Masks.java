/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.gfx;

public final class Masks {
    static final int SAMPLES = 4;

    private Masks() {
    }

    public static int[] corner(int radius) {
        int[] out = new int[radius * radius];
        for (int y = 0; y < radius; ++y) {
            for (int x = 0; x < radius; ++x) {
                out[y * radius + x] = Masks.white(Masks.coverage(x, y, radius, radius, 0.0f));
            }
        }
        return out;
    }

    public static int[] ring(int radius, float thickness) {
        int[] out = new int[radius * radius];
        float inner = Math.max(0.0f, (float)radius - thickness);
        for (int y = 0; y < radius; ++y) {
            for (int x = 0; x < radius; ++x) {
                float outer = Masks.coverage(x, y, radius, radius, 0.0f);
                float hole = inner <= 0.0f ? 0.0f : Masks.coverage(x, y, radius, radius, (float)radius - inner);
                out[y * radius + x] = Masks.white(Math.max(0.0f, outer - hole));
            }
        }
        return out;
    }

    public static int[] shadowCorner(int radius, int blur) {
        int size = radius + blur;
        int[] out = new int[size * size];
        for (int y = 0; y < size; ++y) {
            for (int x = 0; x < size; ++x) {
                float cx = (float)size - ((float)x + 0.5f);
                float cy = (float)size - ((float)y + 0.5f);
                float distance = (float)Math.sqrt(cx * cx + cy * cy) - (float)radius;
                out[y * size + x] = Masks.white(Masks.falloff(distance, blur));
            }
        }
        return out;
    }

    public static int[] shadowEdge(int blur) {
        int[] out = new int[blur];
        for (int y = 0; y < blur; ++y) {
            out[y] = Masks.white(Masks.falloff((float)blur - ((float)y + 0.5f), blur));
        }
        return out;
    }

    static float falloff(float distance, int blur) {
        if (distance <= 0.0f) {
            return 0.0f;
        }
        if (distance >= (float)blur) {
            return 0.0f;
        }
        float t = 1.0f - distance / (float)blur;
        return t * t * (3.0f - 2.0f * t);
    }

    static float coverage(int x, int y, int width, int height, float inset) {
        float limit = (float)width - inset;
        if (limit <= 0.0f) {
            return 0.0f;
        }
        int inside = 0;
        for (int sy = 0; sy < 4; ++sy) {
            for (int sx = 0; sx < 4; ++sx) {
                float px = (float)width - ((float)x + ((float)sx + 0.5f) / 4.0f);
                float py = (float)height - ((float)y + ((float)sy + 0.5f) / 4.0f);
                if (!(px * px + py * py <= limit * limit)) continue;
                ++inside;
            }
        }
        return (float)inside / 16.0f;
    }

    static int white(float alpha) {
        int a = Math.round(Math.max(0.0f, Math.min(1.0f, alpha)) * 255.0f);
        return a << 24 | 0xFFFFFF;
    }

    public static int[] mirror(int[] mask, int width, int height, boolean flipX, boolean flipY) {
        int[] out = new int[mask.length];
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                int sx = flipX ? width - 1 - x : x;
                int sy = flipY ? height - 1 - y : y;
                out[y * width + x] = mask[sy * width + sx];
            }
        }
        return out;
    }

    public static int[] transpose(int[] mask, int width, int height) {
        int[] out = new int[mask.length];
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                out[x * height + y] = mask[y * width + x];
            }
        }
        return out;
    }
}

