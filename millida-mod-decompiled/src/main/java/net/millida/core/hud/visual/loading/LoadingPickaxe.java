/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.visual.loading.LoadingBlocks;
import net.millida.core.hud.visual.loading.LoadingEase;
import net.millida.core.hud.visual.loading.LoadingFrame;
import net.millida.core.hud.visual.loading.LoadingLayout;
import net.millida.core.hud.visual.loading.LoadingLogo;
import net.millida.core.hud.visual.loading.LoadingNoise;
import net.millida.core.hud.visual.loading.LoadingTerrain;

final class LoadingPickaxe {
    static final float PLACE_SPREAD_MS = 360.0f;
    static final float PLACE_JITTER_MS = 80.0f;
    static final float PLACE_MS = 160.0f;
    static final float PLACE_FROM = 0.6f;
    static final float STAGE_MS = 40.0f;
    static final float CRACK_MS = 400.0f;
    static final float MINE_START_MS = 640.0f;
    static final float MINE_SPREAD_MS = 780.0f;
    static final int MINE_JITTER_STAGES = 3;
    static final float BUILD_END_MS = 1900.0f;
    static final float POP_LEAD_MS = 40.0f;
    static final float POP_SPREAD_MS = 520.0f;
    static final float LAST_POP_MS = 2540.0f;
    static final float INTRO_MS = 2660.0f;
    static final int SIDE = 2;
    static final int CAP = 1;
    static final float DEPTH = 0.22f;
    static final int MAX_STEPS = 3;
    static final float BACK_SHADE = 0.34f;
    static final float NEAR_SHADE = 0.58f;
    static final float SHADOW_ALPHA = 0.28f;
    static final int CHIPS = 10;
    static final float CHIP_LIFE_MS = 420.0f;
    static final float CHIP_LIFE_SPREAD_MS = 420.0f;
    static final float CHIP_SIZE = 0.12f;
    static final float CHIP_SIZE_SPREAD = 0.08f;
    static final float CHIP_SPEED_X = 2.6f;
    static final float CHIP_SPEED_UP = 3.2f;
    static final float CHIP_GRAVITY = 14.0f;
    static final float CHIP_SHADE = 0.72f;
    static final float CHIP_FADE = 0.2f;
    static final float SHAKE_MS = 150.0f;
    static final float SHAKE_REACH = 0.045f;
    static final float LEAVE_SPREAD = 0.22f;
    static final float LEAVE_CRACK = 0.1f;
    static final float LEAVE_FADE_AT = 0.32f;
    static final float LEAVE_FADE = 0.32f;
    static final float LEAVE_KICK = 0.3f;
    static final float LEAVE_GRAVITY = 4.2f;
    static final float LEAVE_DRIFT = 0.45f;
    static final float ORE_IRON = 0.035f;
    static final float ORE_COAL = 0.1f;
    static final float ANDESITE_SHARE = 0.3f;
    private final int seed;
    private LoadingFrame timing;
    private Object atlas;
    private boolean monochrome;
    private float alpha;
    private float block;
    private float originX;
    private float originY;
    private int columns;
    private int rows;
    private int holeColumns;
    private int holeRows;
    private float centreX;
    private float centreY;
    private float screenHeight;
    private float shakeX;
    private float shakeY;
    private float cellX;
    private float cellY;
    private float cellSize;
    private float cellAlpha;
    private int cellStage;

    LoadingPickaxe(int seed) {
        this.seed = seed;
    }

    void paint(HudCanvas canvas, LoadingFrame frame, LoadingLayout layout, Object logo, boolean monochrome, int screenHeightGui) {
        int row;
        this.alpha = frame.arrival;
        if (this.alpha <= 0.0f) {
            return;
        }
        int scale = Math.max(1, canvas.guiScale());
        this.monochrome = monochrome;
        this.atlas = LoadingTerrain.texture(canvas);
        this.measure(layout, scale, screenHeightGui);
        this.timing = frame;
        float leave = frame.fadeOut >= 1.0f ? frame.fadeOut - 1.0f : -1.0f;
        this.shake(leave);
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        if (leave < 0.0f) {
            this.shadow(canvas);
        }
        if (this.atlas != null) {
            for (row = this.rows - 1; row >= 0; --row) {
                for (int column = 0; column < this.columns; ++column) {
                    if (!this.cell(column, row, leave)) continue;
                    this.sides(canvas, column, row);
                }
            }
        }
        if (frame.since(1900.0f) >= 0.0f || leave >= 0.0f) {
            float w = layout.logoWidth * frame.logoScale * (float)scale;
            float h = layout.logoHeight * frame.logoScale * (float)scale;
            canvas.push();
            canvas.scale(scale);
            LoadingLogo.mojang(canvas, logo, (this.centreX - w / 2.0f) / (float)scale, (this.centreY - h / 2.0f) / (float)scale, w / (float)scale, h / (float)scale, LoadingNoise.argb(0xFFFFFF, frame.logoAlpha));
            canvas.pop();
        }
        for (row = this.rows - 1; row >= 0; --row) {
            for (int column = 0; column < this.columns; ++column) {
                if (!this.cell(column, row, leave)) continue;
                this.front(canvas, column, row);
            }
        }
        if (leave < 0.0f) {
            this.chips(canvas);
        }
        canvas.pop();
    }

    private void measure(LoadingLayout layout, int scale, int screenHeightGui) {
        float logoW = layout.logoWidth * (float)scale;
        float logoH = layout.logoHeight * (float)scale;
        float target = logoH / 3.0f;
        this.block = target >= 16.0f ? 16.0f * (float)Math.ceil(target / 16.0f) : Math.max(4.0f, (float)Math.ceil(target));
        this.holeColumns = Math.max(1, (int)Math.ceil(logoW / this.block - 0.05f));
        this.holeRows = Math.max(1, (int)Math.ceil(logoH / this.block - 0.05f));
        this.columns = this.holeColumns + 4;
        this.rows = this.holeRows + 2;
        this.centreX = layout.centreX * (float)scale;
        this.centreY = layout.centreY * (float)scale;
        this.originX = Math.round(this.centreX - (float)this.columns * this.block / 2.0f);
        this.originY = Math.round(this.centreY - (float)this.rows * this.block / 2.0f);
        this.screenHeight = screenHeightGui * scale;
    }

    boolean hole(int column, int row) {
        return column >= 2 && column < 2 + this.holeColumns && row >= 1 && row < 1 + this.holeRows;
    }

    boolean present(int column, int row) {
        boolean cap;
        if (this.hole(column, row)) {
            return true;
        }
        int out = column < 2 ? 2 - column : (column >= 2 + this.holeColumns ? column - 2 - this.holeColumns + 1 : 0);
        boolean bl = cap = row < 1 || row >= 1 + this.holeRows;
        float keep = !cap ? (out <= 1 ? 1.0f : 0.7f) : (out == 0 ? 1.0f : (out == 1 ? 0.78f : 0.3f));
        return LoadingNoise.unit(this.seed, this.index(column, row), 21) < keep;
    }

    float placeAt(int column, int row) {
        float dx = ((float)column + 0.5f) / (float)this.columns * 2.0f - 1.0f;
        float dy = ((float)row + 0.5f) / (float)this.rows * 2.0f - 1.0f;
        float distance = Math.min(1.0f, (float)Math.sqrt(dx * dx * 0.75f + dy * dy * 0.25f));
        return distance * 360.0f + LoadingNoise.unit(this.seed, this.index(column, row), 22) * 80.0f;
    }

    float mineAt(int column, int row) {
        if (!this.hole(column, row)) {
            return -1.0f;
        }
        return 640.0f + this.beat(column, 780.0f) + (float)this.jitter(column, row, 23) * 40.0f;
    }

    float popAt(int column, int row) {
        if (!this.hole(column, row)) {
            return Float.MAX_VALUE;
        }
        return 1940.0f + this.beat(column, 520.0f) + (float)this.jitter(column, row, 29) * 40.0f;
    }

    private float beat(int column, float spread) {
        float half = (float)this.holeColumns / 2.0f;
        int beat = (int)Math.floor(Math.abs((float)(column - 2) + 0.5f - half));
        int lastBeat = (int)Math.floor(Math.abs(0.5f - half));
        float beatMs = lastBeat > 0 ? spread / (float)lastBeat : 0.0f;
        return (float)Math.floor((float)beat * beatMs / 40.0f) * 40.0f;
    }

    private int jitter(int column, int row, int salt) {
        return Math.min(2, (int)(LoadingNoise.unit(this.seed, this.index(column, row), salt) * 3.0f));
    }

    int tile(int column, int row) {
        float n = LoadingNoise.unit(this.seed, this.index(column, row), 24);
        if (this.monochrome) {
            return n < 0.3f ? 1 : 0;
        }
        if (n < 0.035f) {
            return 3;
        }
        if (n < 0.135f) {
            return 2;
        }
        return n < 0.435f ? 1 : 0;
    }

    int hits(float step) {
        int count = 0;
        for (int row = 1; row < 1 + this.holeRows; ++row) {
            for (int column = 2; column < 2 + this.holeColumns; ++column) {
                float mining = this.timing == null ? -1.0f : this.timing.since(this.mineAt(column, row));
                for (int stage = 0; stage < 10; ++stage) {
                    float since = mining - (float)stage * 40.0f;
                    if (!(since >= 0.0f) || !(since < step)) continue;
                    ++count;
                }
            }
        }
        return count;
    }

    int pops(float step) {
        int count = 0;
        for (int row = 1; row < 1 + this.holeRows; ++row) {
            for (int column = 2; column < 2 + this.holeColumns; ++column) {
                float since;
                float f = since = this.timing == null ? -1.0f : this.timing.since(this.popAt(column, row));
                if (!(since >= 0.0f) || !(since < step)) continue;
                ++count;
            }
        }
        return count;
    }

    int columns() {
        return this.columns;
    }

    int rows() {
        return this.rows;
    }

    private int index(int column, int row) {
        return row * 97 + column;
    }

    private void shake(float leave) {
        this.shakeX = 0.0f;
        this.shakeY = 0.0f;
        if (leave >= 0.0f || this.timing.since(1900.0f) < 0.0f || this.timing.since(2540.0f) > 150.0f) {
            return;
        }
        float energy = 0.0f;
        for (int row = 1; row < 1 + this.holeRows; ++row) {
            for (int column = 2; column < 2 + this.holeColumns; ++column) {
                float since = this.timing.since(this.popAt(column, row));
                if (!(since >= 0.0f) || !(since < 150.0f)) continue;
                float k = 1.0f - since / 150.0f;
                energy += k * k;
            }
        }
        float amplitude = Math.min(1.0f, energy * 0.5f) * this.block * 0.045f;
        float clock = this.timing.cue.paced();
        this.shakeX = Math.round(amplitude * (float)Math.sin(clock * 0.21f));
        this.shakeY = Math.round(amplitude * (float)Math.cos(clock * 0.29f));
    }

    private boolean cell(int column, int row, float leave) {
        if (!this.present(column, row)) {
            return false;
        }
        float x = this.originX + (float)column * this.block;
        float y = this.originY + (float)row * this.block;
        if (leave >= 0.0f) {
            if (this.timing.since(this.popAt(column, row)) >= 0.0f) {
                return false;
            }
            float since = leave - LoadingNoise.unit(this.seed, this.index(column, row), 25) * 0.22f;
            this.cellSize = this.block;
            this.cellX = x;
            this.cellY = y;
            this.cellAlpha = this.alpha;
            this.cellStage = -1;
            if (since <= 0.0f) {
                return true;
            }
            this.cellStage = Math.min(9, (int)(since / 0.1f * 10.0f));
            float fall = Math.max(0.0f, since - 0.1f);
            float drift = (LoadingNoise.unit(this.seed, this.index(column, row), 26) - 0.5f) * 0.45f * this.screenHeight * fall;
            this.cellX = x + drift;
            this.cellY = y + this.screenHeight * (4.2f * fall * fall - 0.3f * fall);
            this.cellAlpha = this.alpha * (1.0f - LoadingEase.smooth((since - 0.32f) / 0.32f));
            return this.cellAlpha > 0.0f;
        }
        float placed = this.timing.since(this.placeAt(column, row));
        if (placed < 0.0f || this.timing.since(this.popAt(column, row)) >= 0.0f) {
            return false;
        }
        float grow = 0.6f + 0.39999998f * LoadingEase.outBack(placed / 160.0f);
        float mining = this.timing.since(this.mineAt(column, row));
        this.cellStage = -1;
        if (this.hole(column, row) && mining >= 0.0f) {
            this.cellStage = Math.min(9, (int)(mining / 40.0f));
        }
        this.cellSize = Math.round(this.block * grow);
        this.cellX = Math.round(x + (this.block - this.cellSize) / 2.0f + this.shakeX);
        this.cellY = Math.round(y + (this.block - this.cellSize) / 2.0f + this.shakeY);
        this.cellAlpha = this.alpha * LoadingEase.clamp(placed / 56.0f);
        return this.cellAlpha > 0.0f;
    }

    private void shadow(HudCanvas canvas) {
        float strength = 0.28f * this.alpha * LoadingEase.smooth(this.timing.since(0.0f) / 520.0f);
        if (strength <= 0.004f) {
            return;
        }
        float depth = this.block * 0.22f;
        for (int row = 0; row < this.rows; ++row) {
            for (int column = 0; column < this.columns; ++column) {
                if (!this.present(column, row) || this.timing.since(this.placeAt(column, row)) < 80.0f || this.timing.since(this.popAt(column, row)) >= 0.0f) continue;
                float x = this.originX + (float)column * this.block - depth * 0.6f + this.shakeX;
                float y = this.originY + (float)row * this.block + depth * 0.8f + this.shakeY;
                canvas.fill(Math.round(x), Math.round(y), Math.round(x + this.block), Math.round(y + this.block), LoadingNoise.argb(0, strength));
            }
        }
    }

    private void sides(HudCanvas canvas, int column, int row) {
        float depth = this.cellSize * 0.22f;
        int step = Math.max(1, Math.round(depth / 3.0f));
        int steps = depth < 0.5f ? 0 : Math.max(1, Math.round(depth / (float)step));
        int x0 = Math.round(this.cellX);
        int y0 = Math.round(this.cellY);
        int size = Math.round(this.cellSize);
        int u = this.tile(column, row) * 16;
        for (int k = steps; k >= 1; --k) {
            float shade = steps == 1 ? 0.58f : 0.34f + 0.23999998f * (float)(steps - k) / (float)(steps - 1);
            canvas.imageRegion(this.atlas, x0 + k * step, y0 - k * step, size, size, LoadingTerrain.WIDTH, 16, u, 0, 16, 16, LoadingNoise.argb(LoadingNoise.shade(0xFFFFFF, shade), this.cellAlpha));
        }
    }

    private void front(HudCanvas canvas, int column, int row) {
        int x0 = Math.round(this.cellX);
        int y0 = Math.round(this.cellY);
        int size = Math.round(this.cellSize);
        if (size <= 0) {
            return;
        }
        int tile = this.tile(column, row);
        if (this.atlas == null) {
            LoadingBlocks.solid(canvas, x0, y0, size, size, (float)size * 0.22f, LoadingTerrain.FLAT[tile], this.cellAlpha);
        } else {
            canvas.imageRegion(this.atlas, x0, y0, size, size, LoadingTerrain.WIDTH, 16, tile * 16, 0, 16, 16, LoadingNoise.argb(0xFFFFFF, this.cellAlpha));
        }
        if (this.cellStage >= 0) {
            this.crack(canvas, column, row, x0, y0, size);
        }
    }

    private void crack(HudCanvas canvas, int column, int row, int x0, int y0, int size) {
        if (this.atlas != null) {
            canvas.imageRegion(this.atlas, x0, y0, size, size, LoadingTerrain.WIDTH, 16, (LoadingTerrain.CRACK_TILE + this.cellStage) * 16, 0, 16, 16, LoadingNoise.argb(0xFFFFFF, this.cellAlpha));
            return;
        }
        float bit = Math.max(1.0f, (float)size / 8.0f);
        int marks = (this.cellStage + 1) * 2;
        for (int mark = 0; mark < marks; ++mark) {
            float mx = (float)x0 + LoadingNoise.unit(this.seed, this.index(column, row) * 31 + mark, 27) * ((float)size - bit);
            float my = (float)y0 + LoadingNoise.unit(this.seed, this.index(column, row) * 31 + mark, 28) * ((float)size - bit);
            canvas.fill(Math.round(mx), Math.round(my), Math.round(mx + bit), Math.round(my + bit), LoadingNoise.argb(0, 0.6f * this.cellAlpha));
        }
    }

    private void chips(HudCanvas canvas) {
        float longest = 840.0f;
        if (this.timing.since(1900.0f) < 0.0f || this.timing.since(2540.0f) > longest) {
            return;
        }
        for (int row = 1; row < 1 + this.holeRows; ++row) {
            for (int column = 2; column < 2 + this.holeColumns; ++column) {
                float age = this.timing.since(this.popAt(column, row));
                if (age < 0.0f || age >= longest) continue;
                for (int chip = 0; chip < 10; ++chip) {
                    this.chip(canvas, column, row, chip, age);
                }
            }
        }
    }

    private void chip(HudCanvas canvas, int column, int row, int chip, float age) {
        int key = this.index(column, row) * 10 + chip;
        float life = 420.0f + LoadingNoise.unit(this.seed, key, 30) * 420.0f;
        if (age >= life) {
            return;
        }
        float nx = LoadingNoise.unit(this.seed, key, 31);
        float ny = LoadingNoise.unit(this.seed, key, 32);
        float t = age / 1000.0f;
        float vx = (nx - 0.5f) * 2.0f * 2.6f * this.block * (0.5f + LoadingNoise.unit(this.seed, key, 33));
        float vy = -(0.25f + 0.75f * LoadingNoise.unit(this.seed, key, 34)) * 3.2f * this.block;
        float x = this.originX + ((float)column + 0.15f + 0.7f * nx) * this.block + vx * t;
        float y = this.originY + ((float)row + 0.15f + 0.7f * ny) * this.block + vy * t + 7.0f * this.block * t * t;
        float size = Math.max(2.0f, (float)Math.round(this.block * (0.12f + 0.08f * LoadingNoise.unit(this.seed, key, 35))));
        float fade = this.alpha * (1.0f - LoadingEase.smooth((age / life - 0.8f) / 0.2f));
        if (fade <= 0.0f) {
            return;
        }
        int x0 = Math.round(x - size / 2.0f);
        int y0 = Math.round(y - size / 2.0f);
        int x1 = x0 + Math.round(size);
        int y1 = y0 + Math.round(size);
        int tile = this.tile(column, row);
        float shade = 0.72f + 0.27999997f * LoadingNoise.unit(this.seed, key, 36);
        if (this.atlas == null) {
            canvas.fill(x0, y0, x1, y1, LoadingNoise.argb(LoadingNoise.shade(LoadingTerrain.FLAT[tile], shade), fade));
            return;
        }
        int u = tile * 16 + (int)(LoadingNoise.unit(this.seed, key, 37) * 12.0f);
        int v = (int)(LoadingNoise.unit(this.seed, key, 38) * 12.0f);
        canvas.imageRegion(this.atlas, x0, y0, x1 - x0, y1 - y0, LoadingTerrain.WIDTH, 16, u, v, 4, 4, LoadingNoise.argb(LoadingNoise.shade(0xFFFFFF, shade), fade));
    }
}

