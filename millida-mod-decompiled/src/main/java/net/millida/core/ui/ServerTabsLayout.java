/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.ui;

public final class ServerTabsLayout {
    public static final int HEIGHT = 20;
    public static final int GAP = 4;
    public static final int ICON = 16;
    public static final int ICON_GAP = 4;
    public static final int PAD = 6;
    public static final int MIN_WIDTH = 48;
    public static final int ICON_ONLY_WIDTH = 28;
    public static final int GRID = 308;
    public static final int SIDE = 8;
    public final int[] x;
    public final int[] width;
    public final int y;
    public final boolean iconOnly;
    public final int strip;

    private ServerTabsLayout(int[] x, int[] width, int y, boolean iconOnly, int strip) {
        this.x = x;
        this.width = width;
        this.y = y;
        this.iconOnly = iconOnly;
        this.strip = strip;
    }

    public static ServerTabsLayout of(int screenWidth, int listTop, int fontHeight, int[] textWidths) {
        int n = textWidths.length;
        int shown = 0;
        for (int each : textWidths) {
            shown += each >= 0 ? 1 : 0;
        }
        int room = Math.min(308, Math.max(1, screenWidth - 16));
        int[] natural = new int[n];
        int sum = Math.max(0, shown - 1) * 4;
        for (int i = 0; i < n; ++i) {
            if (textWidths[i] < 0) continue;
            natural[i] = Math.max(48, 32 + textWidths[i]);
            sum += natural[i];
        }
        boolean iconOnly = sum > room;
        int[] width = new int[n];
        int total = Math.max(0, shown - 1) * 4;
        for (int i = 0; i < n; ++i) {
            if (textWidths[i] < 0) continue;
            width[i] = iconOnly ? 28 : natural[i];
            total += width[i];
        }
        int[] x = new int[n];
        int at = (screenWidth - total) / 2;
        for (int i = 0; i < n; ++i) {
            if (textWidths[i] < 0) continue;
            x[i] = at;
            at += width[i] + 4;
        }
        int titleBottom = (listTop - fontHeight) / 2 + fontHeight;
        int y = Math.max(0, titleBottom + 4);
        int strip = y + 20 + 4 - listTop;
        return new ServerTabsLayout(x, width, y, iconOnly, Math.max(0, strip));
    }

    public static int iconX(int tabX, int tabWidth, int textWidth) {
        return tabX + (tabWidth - (20 + textWidth)) / 2;
    }

    public static int padSpaces() {
        return 5;
    }
}

