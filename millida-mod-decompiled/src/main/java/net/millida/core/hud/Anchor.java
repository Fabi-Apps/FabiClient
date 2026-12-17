/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.Locale;

public enum Anchor {
    TOP_LEFT(0, 0),
    TOP_CENTER(1, 0),
    TOP_RIGHT(2, 0),
    MIDDLE_LEFT(0, 1),
    CENTER(1, 1),
    MIDDLE_RIGHT(2, 1),
    BOTTOM_LEFT(0, 2),
    BOTTOM_CENTER(1, 2),
    BOTTOM_RIGHT(2, 2);

    final int column;
    final int row;

    private Anchor(int column, int row) {
        this.column = column;
        this.row = row;
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public static Anchor parse(String text, Anchor fallback) {
        if (text == null) {
            return fallback;
        }
        for (Anchor anchor : Anchor.values()) {
            if (!anchor.id().equalsIgnoreCase(text.trim())) continue;
            return anchor;
        }
        return fallback;
    }

    static Anchor of(int column, int row) {
        for (Anchor anchor : Anchor.values()) {
            if (anchor.column != column || anchor.row != row) continue;
            return anchor;
        }
        return TOP_LEFT;
    }

    static int point(int part, int span) {
        if (part == 0) {
            return 0;
        }
        return part == 1 ? span / 2 : span;
    }
}

