/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.ui;

import java.util.List;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HostInvite {
    public static final String LAN_URL = "https://millida.net/hosting/new?utm_source=millida-mod&utm_medium=lan";
    public static final String MULTIPLAYER_URL = "https://millida.net/hosting/new?utm_source=millida-mod&utm_medium=multiplayer";
    public static final String LAN_KEY = "millida.host.lan";
    public static final String EMPTY_KEY = "millida.host.empty";
    public static final String CREATE_KEY = "millida.host.create";
    public static final int TEXT_ARGB = -6250336;
    public static final int BUTTON_HEIGHT = 20;
    public static final int BUTTON_WIDTH = 150;
    private static final int MIN_BUTTON_WIDTH = 100;
    private static final int GAP = 4;
    private static final int LIST_TOP = 32;
    private static final int LIST_FOOTER = 64;
    private static final int TEXT_HEIGHT = 9;
    private static final int TEXT_GAP = 6;
    private static final int HEADER_Y = 6;
    private static final int LABEL_PAD = 10;

    private HostInvite() {
    }

    public static int[] headerButton(int screenWidth, int titleWidth, int labelWidth, List<int[]> widgets) {
        int titleRight;
        int width = Math.min(150, labelWidth + 20);
        int x = screenWidth - 4 - width;
        if (x < (titleRight = (screenWidth + titleWidth + 1) / 2) + 4) {
            return null;
        }
        for (int[] widget : widgets) {
            if (!HostInvite.clashes(widget, x, 6, width)) continue;
            return null;
        }
        return new int[]{x, 6, width};
    }

    private static boolean clashes(int[] widget, int x, int y, int width) {
        return widget[0] + widget[2] > x && widget[0] < x + width && widget[1] + widget[3] > y && widget[1] < y + 20;
    }

    public static int[] lanButton(int screenWidth, int screenHeight, List<int[]> widgets) {
        Object widget2;
        int width = Math.min(150, screenWidth - 8);
        if (width < 100) {
            return null;
        }
        int rowY = Integer.MIN_VALUE;
        for (int[] widget2 : widgets) {
            if (widget2[3] < 20) continue;
            rowY = Math.max(rowY, widget2[1]);
        }
        if (rowY == Integer.MIN_VALUE) {
            rowY = screenHeight;
        }
        int above = 0;
        java.util.Iterator<int[]> widgetIt = widgets.iterator();
        while (widgetIt.hasNext()) {
            int[] widget3 = widgetIt.next();
            if (widget3[1] + widget3[3] > rowY) continue;
            above = Math.max(above, widget3[1] + widget3[3]);
        }
        int bandBottom = rowY - 4;
        int bandTop = above + 4;
        if (bandBottom - bandTop < 20) {
            return null;
        }
        int x = (screenWidth - width) / 2;
        int y = bandTop + (bandBottom - bandTop - 20) / 2;
        for (int[] widget4 : widgets) {
            if (!HostInvite.clashes(widget4, x, y, width)) continue;
            return null;
        }
        return new int[]{x, y, width};
    }

    public static int[] emptyList(int screenWidth, int screenHeight) {
        int width = Math.min(150, screenWidth - 8);
        int top = 32;
        int bottom = screenHeight - 64;
        int block = 35;
        if (width < 100 || bottom - top < block + 8) {
            return null;
        }
        int textY = top + (bottom - top - block) / 2;
        int buttonY = textY + 9 + 6;
        return new int[]{screenWidth / 2, textY, (screenWidth - width) / 2, buttonY, width};
    }
}

