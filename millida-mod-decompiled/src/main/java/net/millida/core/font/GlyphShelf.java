/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.font;

final class GlyphShelf {
    static final int GAP = 1;
    private final int size;
    private int page;
    private int x;
    private int y;
    private int shelf;

    GlyphShelf(int size) {
        this.size = size;
    }

    int[] place(int width, int height) {
        if (width <= 0 || height <= 0 || width > this.size || height > this.size) {
            return null;
        }
        if (this.x + width > this.size) {
            this.x = 0;
            this.y += this.shelf + 1;
            this.shelf = 0;
        }
        if (this.y + height > this.size) {
            this.x = 0;
            this.y = 0;
            this.shelf = 0;
        }
        int[] spot = new int[]{++this.page, this.x, this.y};
        this.x += width + 1;
        this.shelf = Math.max(this.shelf, height);
        return spot;
    }
}

