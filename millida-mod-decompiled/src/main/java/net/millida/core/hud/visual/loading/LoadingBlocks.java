/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.visual.loading.LoadingEase;
import net.millida.core.hud.visual.loading.LoadingFrame;
import net.millida.core.hud.visual.loading.LoadingMosaic;
import net.millida.core.hud.visual.loading.LoadingNoise;

final class LoadingBlocks {
    static final float INTRO_MS = 1820.0f;
    static final float DROP_COLUMN_SPREAD_MS = 620.0f;
    static final float DROP_ROW_SPREAD_MS = 210.0f;
    static final float DROP_JITTER_MS = 80.0f;
    static final float BUILD_END_MS = 910.0f;
    static final float FALL_MS = 400.0f;
    static final float BOUNCE_MS = 150.0f;
    static final float SETTLE_MS = 90.0f;
    static final float LANDED_MS = 640.0f;
    static final float BOUNCE_HEIGHT = 0.35f;
    static final float SETTLE_HEIGHT = 0.1f;
    static final float SQUASH_MS = 110.0f;
    static final float SQUASH = 0.22f;
    static final float FLIP_START_MS = 1000.0f;
    static final float FLIP_COLUMN_SPREAD_MS = 380.0f;
    static final float FLIP_ROW_SPREAD_MS = 60.0f;
    static final float FLIP_MS = 260.0f;
    static final float DEPTH = 0.32f;
    static final float GAP = 0.08f;
    static final float SOLID = 0.45f;
    static final int MAX_STEPS = 3;
    static final float BACK_SHADE = 0.36f;
    static final float NEAR_SHADE = 0.62f;
    static final float TOP_SHADE = 1.22f;
    static final float SIDE_SHADE = 0.68f;
    static final float SPECK = 0.2f;
    static final int SPECKS = 1;
    static final float DUST_MS = 520.0f;
    static final int DUST = 3;
    static final float DUST_ALPHA = 0.6f;
    static final int DUST_RGB = 15591391;
    static final float SHAKE_MS = 120.0f;
    static final float SHAKE_GAIN = 0.05f;
    static final float SHAKE_REACH = 0.14f;
    static final float SHADOW_ALPHA = 0.24f;
    static final float LEAVE_SPREAD = 0.18f;
    static final float LEAVE_CENTRE = 0.12f;
    static final float LEAVE_POP = 0.08f;
    static final float LEAVE_FADE_AT = 0.3f;
    static final float LEAVE_FADE = 0.35f;
    static final float LEAVE_KICK = 0.35f;
    static final float LEAVE_GRAVITY = 4.0f;
    static final float LEAVE_DRIFT = 0.5f;
    static final int LOGO_RGB = 0xFFFFFF;
    static final int STONE = 8026230;
    static final int STONE_RANGE = 36;
    static final int DEEPSLATE = 5000018;
    static final float DEEPSLATE_SHARE = 0.14f;
    private final int seed;
    private LoadingMosaic mosaic;
    private Object texture;
    private boolean monochrome;
    private float left;
    private float top;
    private float cellPx;
    private float depthPx;
    private float screenHeight;
    private float shakeX;
    private float shakeY;
    private float alpha;
    private LoadingFrame timing;

    LoadingBlocks(int seed) {
        this.seed = seed;
    }

    void paint(HudCanvas canvas, LoadingFrame frame, LoadingMosaic mosaic, Object texture, boolean monochrome, float centreX, float centreY, float width, float height, int screenHeightGui) {
        this.alpha = frame.arrival;
        if (this.alpha <= 0.0f || mosaic == null) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        this.mosaic = mosaic;
        this.texture = texture;
        this.monochrome = monochrome;
        this.left = (centreX - width / 2.0f) * (float)scale;
        this.top = (centreY - height / 2.0f) * (float)scale;
        this.cellPx = width * (float)scale / (float)mosaic.columns;
        this.depthPx = this.cellPx * 0.32f;
        this.screenHeight = screenHeightGui * scale;
        this.timing = frame;
        float leave = frame.fadeOut >= 1.0f ? frame.fadeOut - 1.0f : -1.0f;
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        if (leave < 0.0f && frame.since(1820.0f) >= 0.0f && texture != null) {
            this.whole(canvas, width * (float)scale, height * (float)scale);
            canvas.pop();
            return;
        }
        this.shake(leave);
        if (leave < 0.0f && mosaic.known) {
            this.shadows(canvas);
        }
        for (int row = mosaic.rows - 1; row >= 0; --row) {
            for (int column = 0; column < mosaic.columns; ++column) {
                if (!(mosaic.coverage(column, row) > 0.0f)) continue;
                this.cell(canvas, column, row, leave);
            }
        }
        if (leave < 0.0f && mosaic.known) {
            this.dust(canvas);
        }
        canvas.pop();
    }

    float dropDelay(int column, int row) {
        return LoadingBlocks.spread(column, this.mosaic.columns) * 620.0f + LoadingBlocks.spread(this.mosaic.rows - 1 - row, this.mosaic.rows) * 210.0f + LoadingNoise.unit(this.seed, row * this.mosaic.columns + column, 1) * 80.0f;
    }

    int landed(float step) {
        if (this.mosaic == null || this.timing == null) {
            return 0;
        }
        int count = 0;
        for (int row = 0; row < this.mosaic.rows; ++row) {
            for (int column = 0; column < this.mosaic.columns; ++column) {
                float since = this.timing.since(this.dropDelay(column, row)) - 400.0f;
                if (!(this.mosaic.coverage(column, row) > 0.0f) || !(since >= 0.0f) || !(since < step)) continue;
                ++count;
            }
        }
        return count;
    }

    float flipped(float step) {
        if (this.mosaic == null || this.timing == null) {
            return -1.0f;
        }
        float furthest = -1.0f;
        for (int row = 0; row < this.mosaic.rows; ++row) {
            for (int column = 0; column < this.mosaic.columns; ++column) {
                float since = this.timing.since(this.flipStart(column, row));
                if (!(this.mosaic.coverage(column, row) > 0.0f) || !(since >= 0.0f) || !(since < step)) continue;
                furthest = Math.max(furthest, LoadingBlocks.spread(column, this.mosaic.columns));
            }
        }
        return furthest;
    }

    float flipStart(int column, int row) {
        float wave = 1000.0f + LoadingBlocks.spread(column, this.mosaic.columns) * 380.0f + LoadingBlocks.spread(row, this.mosaic.rows) * 60.0f;
        return Math.max(wave, this.dropDelay(column, row) + 640.0f);
    }

    float leaveDelay(int column, int row) {
        float dx = LoadingBlocks.spread(column, this.mosaic.columns) * 2.0f - 1.0f;
        float dy = LoadingBlocks.spread(row, this.mosaic.rows) * 2.0f - 1.0f;
        float distance = Math.min(1.0f, (float)Math.sqrt(dx * dx * 0.7f + dy * dy * 0.3f));
        return LoadingNoise.unit(this.seed, row * this.mosaic.columns + column, 2) * 0.18f + distance * 0.12f;
    }

    static float drop(float since, float fallFrom, float cell) {
        if (since < 400.0f) {
            float t = since / 400.0f;
            return -fallFrom * (1.0f - t * t);
        }
        float bounce = since - 400.0f;
        if (bounce < 150.0f) {
            float u = bounce / 150.0f;
            return -0.35f * cell * 4.0f * u * (1.0f - u);
        }
        float settle = bounce - 150.0f;
        if (settle < 90.0f) {
            float u = settle / 90.0f;
            return -0.1f * cell * 4.0f * u * (1.0f - u);
        }
        return 0.0f;
    }

    private static float spread(int index, int count) {
        return count <= 1 ? 0.0f : (float)index / (float)(count - 1);
    }

    private void whole(HudCanvas canvas, float width, float height) {
        int x0 = Math.round(this.left);
        int y0 = Math.round(this.top);
        int x1 = Math.round(this.left + width);
        int y1 = Math.round(this.top + height);
        int tint = LoadingNoise.argb(0xFFFFFF, this.alpha);
        int units = this.mosaic.units;
        if (this.mosaic.halves) {
            int middle = Math.round(this.left + width / 2.0f);
            canvas.imageRegion(this.texture, x0, y0, middle - x0, y1 - y0, units, units, 0, 0, units, units / 2, tint);
            canvas.imageRegion(this.texture, middle, y0, x1 - middle, y1 - y0, units, units, 0, units / 2, units, units / 2, tint);
        } else {
            canvas.imageRegion(this.texture, x0, y0, x1 - x0, y1 - y0, units, units, 0, 0, units, units, tint);
        }
    }

    private void shake(float leave) {
        this.shakeX = 0.0f;
        this.shakeY = 0.0f;
        if (leave >= 0.0f || this.timing.since(1820.0f) >= 0.0f) {
            return;
        }
        float energy = 0.0f;
        for (int row = 0; row < this.mosaic.rows; ++row) {
            for (int column = 0; column < this.mosaic.columns; ++column) {
                float since;
                if (!this.grounding(column, row) || !((since = this.timing.since(this.dropDelay(column, row)) - 400.0f) >= 0.0f) || !(since < 120.0f)) continue;
                energy += 1.0f - since / 120.0f;
            }
        }
        float amplitude = Math.min(1.0f, energy * 0.05f) * this.cellPx * 0.14f;
        float clock = this.timing.cue.paced();
        this.shakeY = amplitude * (float)Math.sin(clock * 0.13f);
        this.shakeX = amplitude * 0.5f * (float)Math.cos(clock * 0.17f);
    }

    private boolean solid(int column, int row) {
        return this.mosaic.known && this.mosaic.coverage(column, row) >= 0.45f;
    }

    private boolean grounding(int column, int row) {
        if (!this.mosaic.known) {
            return row == this.mosaic.rows - 1;
        }
        return this.solid(column, row) && !this.solid(column, row + 1);
    }

    private void shadows(HudCanvas canvas) {
        for (int row = 0; row < this.mosaic.rows; ++row) {
            for (int column = 0; column < this.mosaic.columns; ++column) {
                float flip;
                float land;
                float strength;
                float since;
                if (!this.solid(column, row) || (since = this.timing.since(this.dropDelay(column, row))) < 0.0f || (strength = 0.24f * (land = since < 400.0f ? since / 400.0f * (since / 400.0f) : 1.0f) * (1.0f - LoadingEase.clamp((flip = LoadingEase.clamp(this.timing.since(this.flipStart(column, row)) / 260.0f)) * 2.0f)) * this.alpha) <= 0.004f) continue;
                float x = this.left + (float)column * this.cellPx - this.depthPx * 0.4f + this.shakeX;
                float y = this.top + (float)row * this.cellPx + this.depthPx * 0.5f + this.shakeY;
                canvas.fill(Math.round(x), Math.round(y), Math.round(x + this.cellPx), Math.round(y + this.cellPx), LoadingNoise.argb(0, strength));
            }
        }
    }

    private void dust(HudCanvas canvas) {
        for (int row = 0; row < this.mosaic.rows; ++row) {
            for (int column = 0; column < this.mosaic.columns; ++column) {
                float age;
                if (!this.grounding(column, row) || (age = this.timing.since(this.dropDelay(column, row)) - 400.0f) < 0.0f || age >= 520.0f) continue;
                float q = age / 520.0f;
                float out = LoadingEase.outCubic(q);
                int index = row * this.mosaic.columns + column;
                float baseX = this.left + ((float)column + 0.5f) * this.cellPx + this.shakeX;
                float baseY = this.top + ((float)row + 1.0f) * this.cellPx + this.shakeY;
                for (int puff = 0; puff < 3; ++puff) {
                    float n = LoadingNoise.unit(this.seed, index * 3 + puff, 3);
                    float side = puff == 0 ? -1.0f : (puff == 1 ? 1.0f : (n < 0.5f ? -1.0f : 1.0f));
                    float x = baseX + side * (0.3f + 0.9f * n) * this.cellPx * out;
                    float y = baseY - this.cellPx * 0.12f - out * this.cellPx * (0.15f + 0.45f * n);
                    float size = Math.max(1.0f, this.cellPx * (0.12f + 0.1f * n) * (1.0f + q));
                    float strength = 0.6f * (1.0f - q) * (1.0f - q) * this.alpha;
                    canvas.fill(Math.round(x - size / 2.0f), Math.round(y - size / 2.0f), Math.round(x + size / 2.0f), Math.round(y + size / 2.0f), LoadingNoise.argb(15591391, strength));
                }
            }
        }
    }

    private void cell(HudCanvas canvas, int column, int row, float leave) {
        float flip;
        float x = this.left + (float)column * this.cellPx;
        float y = this.top + (float)row * this.cellPx;
        if (leave >= 0.0f) {
            float since = leave - this.leaveDelay(column, row);
            int index = row * this.mosaic.columns + column;
            if (since <= 0.0f) {
                if (this.texture == null) {
                    this.cube(canvas, x, y, this.cellPx, this.cellPx, 0.0f, 0xFFFFFF, this.alpha, -1);
                } else {
                    this.fragment(canvas, column, row, x, y, this.cellPx, this.cellPx, 0.0f, 0xFFFFFF, this.alpha);
                }
                return;
            }
            float drift = (LoadingNoise.unit(this.seed, index, 4) - 0.5f) * 0.5f * this.screenHeight * since;
            float fall = this.screenHeight * (4.0f * since * since - 0.35f * since);
            float fade = this.alpha * (1.0f - LoadingEase.smooth((since - 0.3f) / 0.35f));
            if (fade <= 0.0f) {
                return;
            }
            float depth = this.depthPx * Math.min(1.0f, since / 0.08f);
            float gap = this.cellPx * 0.08f * Math.min(1.0f, since / 0.08f);
            if (this.texture == null) {
                this.cube(canvas, x + drift + gap / 2.0f, y + fall + gap / 2.0f, this.cellPx - gap, this.cellPx - gap, depth, 0xFFFFFF, fade, -1);
                return;
            }
            this.fragment(canvas, column, row, x + drift + gap / 2.0f, y + fall + gap / 2.0f, this.cellPx - gap, this.cellPx - gap, depth, 0xFFFFFF, fade);
            return;
        }
        float since = this.timing.since(this.dropDelay(column, row));
        if (since < 0.0f) {
            return;
        }
        float fallFrom = y + this.cellPx + this.depthPx + this.cellPx;
        float offset = LoadingBlocks.drop(since, fallFrom, this.cellPx);
        float squash = 0.0f;
        if (since >= 400.0f && since < 510.0f) {
            squash = 0.22f * LoadingEase.bell((since - 400.0f) / 110.0f);
        }
        float reveal = (flip = LoadingEase.clamp(this.timing.since(this.flipStart(column, row)) / 260.0f)) < 0.5f ? 0.0f : LoadingEase.smooth((flip - 0.5f) * 2.0f);
        float gap = this.cellPx * 0.08f * (1.0f - reveal);
        float w = (this.cellPx - gap) * (1.0f + squash * 0.5f);
        float fullHeight = (this.cellPx - gap) * (1.0f - squash);
        float face = (float)Math.abs(Math.cos(Math.PI * (double)flip));
        float h = fullHeight * face;
        float cx = x + this.cellPx / 2.0f + this.shakeX;
        float bottom = y + this.cellPx - gap / 2.0f + offset + this.shakeY;
        float fx = cx - w / 2.0f;
        float fy = bottom - fullHeight / 2.0f - h / 2.0f;
        if (h < 0.5f) {
            return;
        }
        int index = row * this.mosaic.columns + column;
        if (flip < 0.5f) {
            int base = this.before(index);
            if (this.solid(column, row) || this.texture == null) {
                this.cube(canvas, fx, fy, w, h, this.depthPx * face, base, this.alpha, index);
            } else {
                this.fragment(canvas, column, row, fx, fy, w, h, this.depthPx * face, base, this.alpha);
            }
            return;
        }
        float depth = this.depthPx * (1.0f - reveal) * face;
        if (this.texture == null) {
            this.cube(canvas, fx, fy, w, h, depth, 0xFFFFFF, this.alpha, -1);
        } else {
            this.fragment(canvas, column, row, fx, fy, w, h, depth, 0xFFFFFF, this.alpha);
        }
    }

    private int before(int index) {
        float n = LoadingNoise.unit(this.seed, index, 5);
        if (this.monochrome) {
            int grey = 154 + Math.round(n * 36.0f);
            return grey << 16 | grey << 8 | grey;
        }
        if (LoadingNoise.unit(this.seed, index, 6) < 0.14f) {
            return LoadingNoise.shade(5000018, 0.92f + 0.16f * n);
        }
        return LoadingNoise.shade(8026230, 1.0f + (n - 0.5f) * 36.0f / 128.0f);
    }

    private void cube(HudCanvas canvas, float x, float y, float w, float h, float depth, int base, float strength, int specks) {
        LoadingBlocks.solid(canvas, x, y, w, h, depth, base, strength);
        if (specks < 0 || w < 6.0f) {
            return;
        }
        float size = Math.max(1.0f, (float)Math.round(w * 0.2f));
        for (int speck = 0; speck < 1; ++speck) {
            float sx = x + LoadingNoise.unit(this.seed, specks * 2 + speck, 7) * (w - size);
            float sy = y + LoadingNoise.unit(this.seed, specks * 2 + speck, 8) * (h - size);
            int colour = LoadingNoise.shade(base, speck == 0 ? 0.84f : 1.12f);
            canvas.fill(Math.round(sx), Math.round(sy), Math.round(sx + size), Math.round(sy + size), LoadingNoise.argb(colour, strength));
        }
    }

    static void solid(HudCanvas canvas, float x, float y, float w, float h, float depth, int base, float strength) {
        int k;
        int x0 = Math.round(x);
        int y0 = Math.round(y);
        int x1 = Math.round(x + w);
        int y1 = Math.round(y + h);
        int step = Math.max(1, Math.round(depth / 3.0f));
        int steps = depth < 0.5f ? 0 : Math.max(1, Math.round(depth / (float)step));
        int side = LoadingNoise.argb(LoadingNoise.shade(base, 0.68f), strength);
        int lid = LoadingNoise.argb(LoadingNoise.shade(base, 1.22f), strength);
        for (k = 1; k <= steps; ++k) {
            canvas.fill(x1 + (k - 1) * step, y0 - k * step, x1 + k * step, y1 - k * step, side);
        }
        for (k = 1; k <= steps; ++k) {
            canvas.fill(x0 + k * step, y0 - k * step, x1 + k * step, y0 - (k - 1) * step, lid);
        }
        canvas.fill(x0, y0, x1, y1, LoadingNoise.argb(base, strength));
    }

    private void fragment(HudCanvas canvas, int column, int row, float x, float y, float w, float h, float depth, int tint, float strength) {
        int steps;
        if (this.texture == null) {
            return;
        }
        int x0 = Math.round(x);
        int y0 = Math.round(y);
        int width = Math.round(x + w) - x0;
        int height = Math.round(y + h) - y0;
        if (width <= 0 || height <= 0) {
            return;
        }
        int u = this.mosaic.u(column, row);
        int v = this.mosaic.v(column, row);
        int units = this.mosaic.units;
        int cell = this.mosaic.cell;
        int step = Math.max(1, Math.round(depth / 3.0f));
        for (int k = steps = depth < 0.5f ? 0 : Math.max(1, Math.round(depth / (float)step)); k >= 1; --k) {
            float shade = steps == 1 ? 0.62f : 0.36f + 0.26f * (float)(steps - k) / (float)(steps - 1);
            canvas.imageRegion(this.texture, x0 + k * step, y0 - k * step, width, height, units, units, u, v, cell, cell, LoadingNoise.argb(LoadingNoise.shade(tint, shade), strength));
        }
        canvas.imageRegion(this.texture, x0, y0, width, height, units, units, u, v, cell, cell, LoadingNoise.argb(tint, strength));
    }
}

