/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import net.millida.core.hud.visual.loading.LoadingArt;

final class LoadingMosaic {
    static final int MOJANG_COLUMNS = 48;
    static final int MOJANG_ROWS = 12;
    static final int MOJANG_UNITS = 240;
    static final int MOJANG_CELL = 10;
    static final int MOJANG_HALF = 120;
    static final int VISIBLE_ALPHA = 24;
    private static final Object LOCK = new Object();
    private static LoadingMosaic mojang;
    final int columns;
    final int rows;
    final int units;
    final int cell;
    final boolean halves;
    final boolean known;
    final float[] coverage;
    final int[] colour;

    LoadingMosaic(int columns, int rows, int units, int cell, boolean halves, int[] pixels, int side) {
        this.columns = columns;
        this.rows = rows;
        this.units = units;
        this.cell = cell;
        this.halves = halves;
        this.coverage = new float[columns * rows];
        this.colour = new int[columns * rows];
        this.known = pixels != null && side > 0 && pixels.length >= side * side;
        for (int row = 0; row < rows; ++row) {
            for (int column = 0; column < columns; ++column) {
                int index = row * columns + column;
                if (this.known) {
                    this.measure(index, pixels, side, this.u(column, row), this.v(column, row));
                    continue;
                }
                this.coverage[index] = 1.0f;
                this.colour[index] = 0xFFFFFF;
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static LoadingMosaic mojang() {
        Object object = LOCK;
        synchronized (object) {
            if (mojang == null) {
                mojang = new LoadingMosaic(48, 12, 240, 10, true, LoadingArt.mojang(), LoadingArt.mojangSize());
            }
            return mojang;
        }
    }

    int u(int column, int row) {
        return this.halves ? column % (this.columns / 2) * this.cell : column * this.cell;
    }

    int v(int column, int row) {
        return this.halves ? column / (this.columns / 2) * 120 + row * this.cell : row * this.cell;
    }

    float coverage(int column, int row) {
        if (column < 0 || row < 0 || column >= this.columns || row >= this.rows) {
            return 0.0f;
        }
        return this.coverage[row * this.columns + column];
    }

    private void measure(int index, int[] pixels, int side, int u, int v) {
        int x0 = u * side / this.units;
        int y0 = v * side / this.units;
        int x1 = Math.max(x0 + 1, (u + this.cell) * side / this.units);
        int y1 = Math.max(y0 + 1, (v + this.cell) * side / this.units);
        long alpha = 0L;
        long red = 0L;
        long green = 0L;
        long blue = 0L;
        int count = 0;
        for (int y = y0; y < y1 && y < side; ++y) {
            for (int x = x0; x < x1 && x < side; ++x) {
                int pixel = pixels[y * side + x];
                int a = pixel >>> 24;
                ++count;
                if (a < 24) continue;
                alpha += (long)a;
                red += (long)(pixel >> 16 & 0xFF) * (long)a;
                green += (long)(pixel >> 8 & 0xFF) * (long)a;
                blue += (long)(pixel & 0xFF) * (long)a;
            }
        }
        this.coverage[index] = count == 0 ? 0.0f : (float)alpha / (255.0f * (float)count);
        this.colour[index] = alpha == 0L ? 0xFFFFFF : (int)(red / alpha) << 16 | (int)(green / alpha) << 8 | (int)(blue / alpha);
    }
}

