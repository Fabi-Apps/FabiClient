/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import net.millida.core.hud.Anchor;

public final class Placement {
    public static final int MAX_OFFSET = 4096;
    public final Anchor anchor;
    public final int dx;
    public final int dy;

    public Placement(Anchor anchor, int dx, int dy) {
        this.anchor = anchor == null ? Anchor.TOP_LEFT : anchor;
        this.dx = Placement.clampOffset(dx);
        this.dy = Placement.clampOffset(dy);
    }

    private static int clampOffset(int value) {
        return Math.max(-4096, Math.min(4096, value));
    }

    public int x(int width, int screenWidth) {
        int raw = Anchor.point(this.anchor.column, screenWidth) - Anchor.point(this.anchor.column, width) + this.dx;
        return Placement.clamp(raw, width, screenWidth);
    }

    public int y(int height, int screenHeight) {
        int raw = Anchor.point(this.anchor.row, screenHeight) - Anchor.point(this.anchor.row, height) + this.dy;
        return Placement.clamp(raw, height, screenHeight);
    }

    private static int clamp(int start, int size, int span) {
        if (size >= span) {
            return 0;
        }
        return Math.max(0, Math.min(span - size, start));
    }

    public static Placement at(int x, int y, int width, int height, int screenWidth, int screenHeight) {
        int column = Placement.third(x + width / 2, screenWidth);
        int row = Placement.third(y + height / 2, screenHeight);
        Anchor anchor = Anchor.of(column, row);
        int dx = x - (Anchor.point(column, screenWidth) - Anchor.point(column, width));
        int dy = y - (Anchor.point(row, screenHeight) - Anchor.point(row, height));
        return new Placement(anchor, dx, dy);
    }

    private static int third(int centre, int span) {
        if (span <= 0) {
            return 0;
        }
        if (centre * 3 < span) {
            return 0;
        }
        return centre * 3 < span * 2 ? 1 : 2;
    }

    public boolean equals(Object other) {
        if (!(other instanceof Placement)) {
            return false;
        }
        Placement that = (Placement)other;
        return this.anchor == that.anchor && this.dx == that.dx && this.dy == that.dy;
    }

    public int hashCode() {
        return (this.anchor.ordinal() * 31 + this.dx) * 31 + this.dy;
    }

    public String toString() {
        return this.anchor.id() + "(" + this.dx + "," + this.dy + ")";
    }
}

