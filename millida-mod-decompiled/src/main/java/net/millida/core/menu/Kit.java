/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.text.NumberFormat;
import java.util.Locale;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.MenuLang;

final class Kit {
    static final int FG = -527894;
    static final int MUTED = -1711803926;
    static final int FAINT = 1727525354;
    static final int LINE = 570418376;
    static final int STRONG = 1207952584;
    static final int GREEN = -10566067;
    static final int GREEN_HOVER = -9382561;
    static final int GREEN_INK = -16375539;
    static final int GREEN_SOFT = 559859277;
    static final int BUTTON = -871100659;
    static final int BUTTON_HOVER = -433578213;
    static final int ACCENT_FILL = -619570672;
    static final int ACCENT_RING = -1285634483;
    static final int DISCORD = -10983950;
    static final int DANGER = -38050;
    static final int GOLD = -14029;
    static final int CUT = 5;
    static final int PLATE_CUT = 10;
    static final int SOLE = 4;
    private static final NumberFormat COUNT = NumberFormat.getIntegerInstance(Locale.US);
    static volatile float[] back;

    private Kit() {
    }

    static boolean button(Ds d, Hits hits, float x, float y, float w, float h, String label, String icon, Look look, boolean enabled, Runnable action) {
        float iconWidth;
        float textWidth;
        boolean picture;
        int ring;
        int fill;
        boolean hover;
        if (label == null ? "arrow-l".equals(icon) : label.equals(MenuLang.text("menu23.btn.back"))) {
            back = new float[]{x, y, w, h};
        }
        boolean bl = hover = hits.over(x, y, w, h) && enabled;
        if (!enabled) {
            look = Look.DARK;
        }
        float lift = hover ? -1.0f : 0.0f;
        int text = -527894;
        switch (look.ordinal()) {
            case 2: {
                fill = hover ? -9382561 : -10566067;
                ring = 0x4D000000;
                text = -16375539;
                break;
            }
            case 1: {
                fill = hover ? -350607082 : -619570672;
                ring = -1285634483;
                break;
            }
            case 3: {
                fill = hover ? -433578213 : -871100659;
                ring = -1275106466;
                text = -38050;
                break;
            }
            default: {
                fill = hover ? -433578213 : -871100659;
                ring = hover ? 1509421546 : 570418376;
            }
        }
        float alpha = enabled ? 1.0f : 0.4f;
        d.plate(x, y + lift, w, h, 5.0f, fill, ring, 2.0f, 0x1AFFFFFF, 3.0f, 0x59000000, 4.0f);
        Gfx.pushAlpha(alpha);
        float size = h >= 48.0f ? 18.0f : (h >= 42.0f ? 17.0f : 15.0f);
        boolean bl2 = picture = icon != null && icon.startsWith("pic:");
        float iconSize = picture ? Math.min(32.0f, h - 16.0f) : (h >= 48.0f ? 24.0f : 20.0f);
        float iconBox = picture ? iconSize * d.aspect(icon.substring(4)) : iconSize;
        float f = textWidth = label == null ? 0.0f : d.measure(label, Ds.BOLD, size);
        float f2 = icon == null ? 0.0f : (iconWidth = iconBox + (label == null ? 0.0f : (picture ? 12.0f : 10.0f)));
        if (label != null && textWidth + iconWidth > w - 16.0f) {
            icon = null;
            picture = false;
            iconWidth = 0.0f;
            label = d.fit(label, Ds.BOLD, size, w - 16.0f);
            textWidth = d.measure(label, Ds.BOLD, size);
        }
        float left = x + (w - textWidth - iconWidth) / 2.0f;
        float middle = y + lift + (h - 2.0f) / 2.0f;
        if (picture) {
            d.picture(icon.substring(4), left, middle - iconSize / 2.0f, iconSize);
        } else if (icon != null) {
            if ("ws-ruby".equals(icon)) {
                d.picture("ruby-24.png", left, middle - iconSize / 2.0f, iconSize);
            } else {
                d.icon(icon, left, middle - iconSize / 2.0f, iconSize, text);
            }
        }
        if (label != null) {
            d.textMid(label, left + iconWidth, middle, Ds.BOLD, size, text);
        }
        Gfx.popAlpha();
        if (enabled) {
            hits.add(x, y, w, h, action);
        } else {
            hits.add(x, y, w, h, null);
        }
        return hover;
    }

    static void tab(Ds d, Hits hits, float x, float y, float w, float h, String label, String icon, boolean active, Runnable action) {
        float textWidth;
        int fill;
        boolean hover = hits.over(x, y, w, h);
        int n = active ? -1587624371 : (fill = hover ? -433578213 : -871100659);
        int ring = active ? -10566067 : (hover ? 1509421546 : 570418376);
        d.plate(x, y, w, h, 5.0f, active ? -619570672 : fill, ring, 2.0f, 0x14FFFFFF, 2.0f, 0x4D000000, 3.0f);
        int color = active ? -10566067 : -527894;
        float size = 16.0f;
        float f = textWidth = label == null ? 0.0f : d.measure(label, Ds.BOLD, size);
        float iconWidth = icon == null ? 0.0f : (label == null ? 16.0f : 22.0f);
        float left = x + (w - textWidth - iconWidth) / 2.0f;
        float middle = y + h / 2.0f;
        if (icon != null) {
            d.icon(icon, left, middle - 8.0f, 16.0f, color);
        }
        if (label != null) {
            d.textMid(label, left + iconWidth, middle, Ds.BOLD, size, color);
        }
        hits.add(x, y, w, h, action);
    }

    static float tabWidth(Ds d, String label) {
        return d.measure(label, Ds.BOLD, 16.0f) + 22.0f + 36.0f;
    }

    static float tag(Ds d, float x, float middle, String label, int color, int fill) {
        float size = 12.0f;
        float w = d.measure(label, Ds.BOLD, size) + 16.0f;
        d.notch(x, middle - 11.0f, w, 22.0f, 4.0f, fill);
        d.textMid(label, x + 8.0f, middle, Ds.BOLD, size, color);
        return w;
    }

    static void lever(Ds d, float x, float y, boolean on) {
        d.plate(x, y, 44.0f, 24.0f, 4.0f, on ? -10566067 : -15857144, on ? -13731291 : -7700359, 2.0f, 0, 0.0f, 0, 0.0f);
        float knob = on ? x + 44.0f - 20.0f : x + 4.0f;
        d.plate(knob, y + 4.0f, 16.0f, 16.0f, 3.0f, on ? -16049648 : -2501426, 0, 0.0f, 0, 0.0f, 0, 0.0f);
    }

    static void tooltip(Ds d, String text, float centreX, float bottom) {
        float w = d.measure(text, Ds.BOLD, 13.0f) + 20.0f;
        float x = Math.max(8.0f, Math.min(d.width - w - 8.0f, centreX - w / 2.0f));
        d.plate(x, bottom - 30.0f, w, 28.0f, 5.0f, -267120883, 1207952584, 2.0f, 0, 0.0f, 0, 0.0f);
        d.textMid(text, x + 10.0f, bottom - 16.0f, Ds.BOLD, 13.0f, -527894);
    }

    static void bars(Ds d, float x, float bottom, int lit) {
        for (int i = 0; i < 4; ++i) {
            float h = 4.0f + (float)i * 3.0f;
            d.rect(x + (float)i * 5.0f, bottom - h, 3.0f, h, i < lit ? -10566067 : 871887338);
        }
    }

    static String count(int value) {
        return COUNT.format(value).replace(',', ' ');
    }

    static Type.Face bold() {
        return Ds.BOLD;
    }

    static enum Look {
        DARK,
        ACCENT,
        GREEN,
        DANGER;

    }
}

