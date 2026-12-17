/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.anim;

import java.util.Random;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;

public final class ScreenShards {
    static final int PIECES = 14;
    static final int TEXTURE = 48;
    static final long SEED = 6211149L;
    static final int GLASS = 1019796720;
    static final int EDGE = -654311425;
    static final int CRACK = -2130706433;
    static final float EDGE_WIDTH = 1.6f;
    static final float FLIGHT = 0.55f;
    static final float GRAVITY = 0.35f;
    static final float FLASH_UNTIL = 0.18f;
    static final int FLASH = 0x40FFFFFF;
    static final float CINEMA_BAR = 0.12f;
    static final int CINEMA_BAR_COLOR = -16777216;
    private static final Shard[] SHARDS = ScreenShards.build();

    private ScreenShards() {
    }

    static Shard[] build() {
        Random random = new Random(6211149L);
        float[] angles = new float[14];
        for (int i = 0; i < 14; ++i) {
            angles[i] = (float)((double)((float)i + 0.25f + random.nextFloat() * 0.5f) * Math.PI * 2.0 / 14.0);
        }
        float impactX = 0.5f + (random.nextFloat() - 0.5f) * 0.08f;
        float impactY = 0.5f + (random.nextFloat() - 0.5f) * 0.08f;
        Shard[] out = new Shard[14];
        for (int i = 0; i < 14; ++i) {
            float[] a = ScreenShards.edgePoint(impactX, impactY, angles[i]);
            float[] b = ScreenShards.edgePoint(impactX, impactY, angles[(i + 1) % 14]);
            out[i] = new Shard(i, new float[]{impactX, a[0], b[0]}, new float[]{impactY, a[1], b[1]}, (random.nextFloat() - 0.5f) * 0.3f);
        }
        return out;
    }

    static float[] edgePoint(float fromX, float fromY, float angle) {
        float dx = (float)Math.cos(angle);
        float dy = (float)Math.sin(angle);
        float reach = Float.MAX_VALUE;
        if (dx > 1.0E-5f) {
            reach = Math.min(reach, (1.0f - fromX) / dx);
        } else if (dx < -1.0E-5f) {
            reach = Math.min(reach, -fromX / dx);
        }
        if (dy > 1.0E-5f) {
            reach = Math.min(reach, (1.0f - fromY) / dy);
        } else if (dy < -1.0E-5f) {
            reach = Math.min(reach, -fromY / dy);
        }
        return new float[]{ScreenShards.clamp01(fromX + dx * reach), ScreenShards.clamp01(fromY + dy * reach)};
    }

    static int[] raster(Shard shard) {
        int[] out = new int[2304];
        float width = Math.max(1.0E-4f, shard.right - shard.left);
        float height = Math.max(1.0E-4f, shard.bottom - shard.top);
        float[] px = new float[3];
        float[] py = new float[3];
        for (int i = 0; i < 3; ++i) {
            px[i] = (shard.xs[i] - shard.left) / width * 47.0f;
            py[i] = (shard.ys[i] - shard.top) / height * 47.0f;
        }
        float midX = (px[1] + px[2]) / 2.0f;
        float midY = (py[1] + py[2]) / 2.0f;
        for (int y = 0; y < 48; ++y) {
            for (int x = 0; x < 48; ++x) {
                int color;
                float inside = Math.min(ScreenShards.edge(px[0], py[0], px[1], py[1], x, y, px[2], py[2]), Math.min(ScreenShards.edge(px[1], py[1], px[2], py[2], x, y, px[0], py[0]), ScreenShards.edge(px[2], py[2], px[0], py[0], x, y, px[1], py[1])));
                if (inside < 0.0f) continue;
                int n = color = inside < 1.6f ? -654311425 : 1019796720;
                if (inside >= 1.6f && ScreenShards.distanceToSegment(px[0], py[0], midX, midY, x, y) < 0.7f) {
                    color = -2130706433;
                }
                out[y * 48 + x] = color;
            }
        }
        return out;
    }

    static float edge(float ax, float ay, float bx, float by, float x, float y, float ox, float oy) {
        float nx = by - ay;
        float ny = ax - bx;
        float length = (float)Math.sqrt(nx * nx + ny * ny);
        if (length < 1.0E-5f) {
            return -1.0f;
        }
        float side = (ox - ax) * nx + (oy - ay) * ny >= 0.0f ? 1.0f : -1.0f;
        return side * ((x - ax) * nx + (y - ay) * ny) / length;
    }

    static float distanceToSegment(float ax, float ay, float bx, float by, float x, float y) {
        float vx = bx - ax;
        float vy = by - ay;
        float span = vx * vx + vy * vy;
        float t = span < 1.0E-5f ? 0.0f : ScreenShards.clamp01(((x - ax) * vx + (y - ay) * vy) / span);
        float dx = ax + vx * t - x;
        float dy = ay + vy * t - y;
        return (float)Math.sqrt(dx * dx + dy * dy);
    }

    static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    public static void shatter(HudCanvas canvas, int width, int height, float progress) {
        float t = ScreenShards.clamp01(progress);
        if (t >= 1.0f) {
            return;
        }
        if (t < 0.18f) {
            Gfx.pushAlpha(1.0f - t / 0.18f);
            Gfx.rect(canvas, 0.0f, 0.0f, width, height, 0x40FFFFFF);
            Gfx.popAlpha();
        }
        float travel = t * t;
        Gfx.pushAlpha(1.0f - t);
        for (Shard shard : SHARDS) {
            float shrink = 1.0f - 0.35f * t;
            float w = (shard.right - shard.left) * (float)width * shrink;
            float h = (shard.bottom - shard.top) * (float)height * shrink;
            float cx = (shard.left + shard.right) / 2.0f * (float)width;
            float cy = (shard.top + shard.bottom) / 2.0f * (float)height;
            float reach = (float)Math.max(width, height) * 0.55f * travel;
            float x = cx + shard.dirX * reach + shard.spin * (float)width * travel - w / 2.0f;
            float y = cy + shard.dirY * reach + 0.35f * (float)height * travel - h / 2.0f;
            Gfx.image(canvas, shard.key, shard.pixels, 48, 48, x, y, w, h);
        }
        Gfx.popAlpha();
    }

    public static void letterbox(HudCanvas canvas, int width, int height, float progress) {
        float bar = 0.12f * (float)height * (1.0f - ScreenShards.clamp01(progress));
        if (bar < 0.5f) {
            return;
        }
        Gfx.rect(canvas, 0.0f, 0.0f, width, bar, -16777216);
        Gfx.rect(canvas, 0.0f, (float)height - bar, width, bar, -16777216);
    }

    static final class Shard {
        final float[] xs;
        final float[] ys;
        final float left;
        final float top;
        final float right;
        final float bottom;
        final float dirX;
        final float dirY;
        final float spin;
        final int[] pixels;
        final String key;

        Shard(int index, float[] xs, float[] ys, float spin) {
            this.xs = xs;
            this.ys = ys;
            this.left = Math.min(xs[0], Math.min(xs[1], xs[2]));
            this.top = Math.min(ys[0], Math.min(ys[1], ys[2]));
            this.right = Math.max(xs[0], Math.max(xs[1], xs[2]));
            this.bottom = Math.max(ys[0], Math.max(ys[1], ys[2]));
            float cx = (xs[0] + xs[1] + xs[2]) / 3.0f - 0.5f;
            float cy = (ys[0] + ys[1] + ys[2]) / 3.0f - 0.5f;
            float length = (float)Math.sqrt(cx * cx + cy * cy);
            this.dirX = length < 1.0E-4f ? 0.0f : cx / length;
            this.dirY = length < 1.0E-4f ? -1.0f : cy / length;
            this.spin = spin;
            this.pixels = ScreenShards.raster(this);
            this.key = "shard." + index;
        }
    }
}

