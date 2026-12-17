/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl;

import java.util.Locale;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.i18n.Lang;

public final class Plates {
    public static final int PAD = 5;
    public static final int HEADER = 12;
    public static final int ROW = 12;
    public static final int ICON = 9;
    public static final int GAP = 4;
    public static final int MIN_WIDTH = 92;
    public static final float TITLE_SIZE = 8.0f;
    public static final String HEADER_OPTION = "header";
    public static final String HEADER_LABEL = "\u0417\u0430\u0433\u043e\u043b\u043e\u0432\u043e\u043a";
    private static final String ITEM_PREFIX = "item.minecraft.";

    private Plates() {
    }

    public static boolean header(HudContext context) {
        HudOption option = context.state.module().option(HEADER_OPTION);
        return option == null || context.state.bool(HEADER_OPTION);
    }

    public static int headerWidth(HudContext context, String title) {
        return 13 + (int)Math.ceil(context.theme.labelWidth(context.canvas, title, 8.0f, true));
    }

    public static int top(HudContext context) {
        return 5 + (Plates.header(context) ? 15 : 0);
    }

    public static int height(HudContext context, int rows) {
        return Plates.top(context) + Math.max(1, rows) * 12 + 5 - 2;
    }

    public static int width(HudContext context, String title, int content) {
        int inner = Math.max(content, Plates.header(context) ? Plates.headerWidth(context, title) : 0);
        return Math.max(Plates.header(context) ? 92 : 0, inner + 10);
    }

    public static void plate(HudContext context, int width, int height, int icon, String title) {
        context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
        if (!Plates.header(context)) {
            return;
        }
        context.theme.icon(context.canvas, icon, 5.0f, 6.0f, 9.0f, context.theme.accentColor() | 0xFF000000);
        context.theme.label(context.canvas, title, 18.0f, 5.0f, 8.0f, true, context.style.textColor);
        context.theme.divider(context.canvas, 5, 18, width - 10);
    }

    public static int rowY(HudContext context, int row) {
        return Plates.top(context) + row * 12;
    }

    public static int textY(int rowY) {
        return rowY + 2;
    }

    public static void right(HudContext context, String text, int width, int rowY, int color) {
        context.text(text, width - 5 - context.width(text), Plates.textY(rowY), color);
    }

    public static void item(HudContext context, Object stack, String name, int x, int y, int size) {
        if (stack != null) {
            context.canvas.push();
            context.canvas.translate(x, y);
            context.canvas.scale((float)size / 16.0f);
            boolean drawn = context.canvas.item(stack, 0, 0);
            context.canvas.pop();
            if (drawn) {
                return;
            }
        }
        context.theme.keyTile(context.canvas, x, y, size, size, false, context.style);
        String initial = name == null || name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT);
        float letter = Math.max(5.0f, (float)size * 0.55f);
        float w = context.theme.labelWidth(context.canvas, initial, letter, true);
        context.theme.label(context.canvas, initial, (float)x + ((float)size - w) / 2.0f, (float)y + ((float)size - letter * 1.2f) / 2.0f, letter, true, context.theme.mutedColor());
    }

    public static Object stack(HudContext context, HudSnapshot.Item item) {
        if (item.stack != null || item.id == null || !item.id.startsWith(ITEM_PREFIX)) {
            return item.stack;
        }
        return context.canvas.itemStack("minecraft:" + item.id.substring(ITEM_PREFIX.length()));
    }

    public static int muted(HudContext context) {
        return context.theme.mutedColor();
    }

    public static String seconds(long millis) {
        if (millis < 0L) {
            return "";
        }
        if (millis >= 60000L) {
            long s = millis / 1000L;
            return s / 60L + ":" + (s % 60L < 10L ? "0" : "") + s % 60L;
        }
        long tenths = (millis + 50L) / 100L;
        return Lang.tr("hud.seconds_short", tenths / 10L + "," + tenths % 10L);
    }

    public static String fit(HudContext context, String text, float size, boolean bold, float width) {
        if (context.theme.labelWidth(context.canvas, text, size, bold) <= width) {
            return text;
        }
        String cut = text;
        while (cut.length() > 1) {
            StringBuilder stringBuilder = new StringBuilder();
            if (!(context.theme.labelWidth(context.canvas, stringBuilder.append(cut).append("\u2026").toString(), size, bold) > width)) break;
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "\u2026";
    }

    public static float labelWidth(HudContext context, String text, float size, boolean bold) {
        return context.theme.labelWidth(context.canvas, text, size, bold);
    }

    public static int alpha(int color, float fraction) {
        int a = Math.round((float)(color >>> 24) * Math.max(0.0f, Math.min(1.0f, fraction)));
        return a << 24 | color & 0xFFFFFF;
    }
}

