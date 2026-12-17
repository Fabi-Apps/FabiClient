/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.theme;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.ModuleStyle;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Curves;
import net.millida.core.hud.theme.Theme;

public final class PixelTheme
implements Theme {
    public static final String ID = "pixel";
    static final int BG = -15329512;
    static final int SCRIM = -1728053248;
    static final int SURFACE = -266461408;
    static final int SURFACE_2 = -14276822;
    static final int RAISED = -14013650;
    static final int INSET = -15527148;
    static final int EDGE = -13289926;
    static final int EDGE_SOFT = -13947859;
    static final int FG = -1183762;
    static final int FG_MUTED = -5723223;
    static final int ACCENT = -10566067;
    static final int ACCENT_HOVER = -9382561;
    static final int ACCENT_EDGE = -12620231;
    static final int ON_ACCENT = -16375794;
    static final int FACE_TOP = 0x4DFFFFFF;
    static final int FACE_BOTTOM = 0x52000000;
    static final int GRID = 351137774;
    static final int GUIDE = -866204083;
    static final int SELECT = -10566067;
    static final int SELECT_SOFT = 1079952973;
    static final int TOGGLE_WIDTH = 22;
    static final int TOGGLE_HEIGHT = 12;
    static final long CHROMA_PERIOD_MILLIS = 4000L;
    static final float CHROMA_SPREAD = 0.012f;
    static final int PLATE_EDGE = 619573230;
    static final int PLATE_FACE = 0x10FFFFFF;
    static final float TEXT_SIZE = 8.0f;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String name() {
        return "\u041f\u0438\u043a\u0441\u0435\u043b\u044c";
    }

    @Override
    public int padding() {
        return 3;
    }

    static void notched(HudCanvas canvas, int left, int top, int right, int bottom, int step, int color) {
        color = Gfx.fade(color);
        if (right <= left || bottom <= top || color >>> 24 == 0) {
            return;
        }
        int cut = Math.max(0, Math.min(step, Math.min(right - left, bottom - top) / 3));
        if (cut == 0) {
            canvas.fill(left, top, right, bottom, color);
            return;
        }
        canvas.fill(left + cut, top, right - cut, bottom, color);
        canvas.fill(left, top + cut, left + cut, bottom - cut, color);
        canvas.fill(right - cut, top + cut, right, bottom - cut, color);
    }

    static void ring(HudCanvas canvas, int left, int top, int right, int bottom, int step, int color) {
        color = Gfx.fade(color);
        if (right - left < 3 || bottom - top < 3 || color >>> 24 == 0) {
            return;
        }
        int cut = Math.max(0, Math.min(step, Math.min(right - left, bottom - top) / 3));
        canvas.fill(left + cut, top, right - cut, top + 1, color);
        canvas.fill(left + cut, bottom - 1, right - cut, bottom, color);
        canvas.fill(left, top + cut, left + 1, bottom - cut, color);
        canvas.fill(right - 1, top + cut, right, bottom - cut, color);
        if (cut > 0) {
            canvas.fill(left + cut - 1, top + 1, left + cut, top + cut, color);
            canvas.fill(left + 1, top + cut - 1, left + cut, top + cut, color);
            canvas.fill(right - cut, top + 1, right - cut + 1, top + cut, color);
            canvas.fill(right - cut, top + cut - 1, right - 1, top + cut, color);
            canvas.fill(left + cut - 1, bottom - cut, left + cut, bottom - 1, color);
            canvas.fill(left + 1, bottom - cut, left + cut, bottom - cut + 1, color);
            canvas.fill(right - cut, bottom - cut, right - cut + 1, bottom - 1, color);
            canvas.fill(right - cut, bottom - cut, right - 1, bottom - cut + 1, color);
        }
    }

    @Override
    public void modulePlate(HudCanvas canvas, int x, int y, int width, int height, ModuleStyle style) {
        PixelTheme.hudPlate(canvas, x, y, width, height, style, style.square);
    }

    static void hudPlate(HudCanvas canvas, int x, int y, int width, int height, ModuleStyle style, int square) {
        int cut = Math.round(Theme.plateCut(width, height));
        if (style.background) {
            Gfx.notch(canvas, x, y, width, height, cut, style.backgroundColor, square);
            if (height > cut * 2 + 2) {
                Gfx.rect(canvas, x + cut, y + 1, width - cut * 2, 1.0f, 0x10FFFFFF);
            }
        }
        if (style.border) {
            Gfx.notchRing(canvas, x, y, width, height, cut, style.borderWidth, style.borderColor, square);
        } else if (style.background) {
            Gfx.notchRing(canvas, x, y, width, height, cut, 1.0f, 619573230, square);
        }
    }

    @Override
    public void pill(HudCanvas canvas, float x, float y, float width, float height, ModuleStyle style) {
        PixelTheme.hudPlate(canvas, Math.round(x), Math.round(y), Math.round(width), Math.round(height), style, 0);
    }

    @Override
    public void islandButton(HudCanvas canvas, float x, float y, float size, boolean primary, boolean hover, float press) {
        int left = Math.round(x);
        int top = Math.round(y) + (press >= 0.5f ? 1 : 0);
        int side = Math.round(size);
        int cut = Math.round(Theme.buttonCut(side));
        int fill = primary ? (hover ? -9382561 : -10566067) : (hover ? -14013650 : -14276822);
        Gfx.notch(canvas, left, top, side, side, cut, fill);
        Gfx.rect(canvas, left + cut, top + 1, side - cut * 2, 1.0f, 0x4DFFFFFF);
        if (press < 0.5f) {
            Gfx.rect(canvas, left + cut, top + side - 2, side - cut * 2, 1.0f, 0x52000000);
        }
        Gfx.notchRing(canvas, left, top, side, side, cut, 1.0f, primary ? -12620231 : -13289926);
    }

    @Override
    public void text(HudCanvas canvas, String text, int x, int y, int color, boolean shadow, boolean chroma, long now) {
        if (text == null || text.isEmpty()) {
            return;
        }
        if (!chroma) {
            if (shadow) {
                Type.draw(canvas, text, x + 1, y + 1, Type.Face.REGULAR, 8.0f, PixelTheme.shadowOf(color));
            }
            Type.draw(canvas, text, x, y, Type.Face.REGULAR, 8.0f, color);
            return;
        }
        float cursor = x;
        float phase = (float)(now % 4000L) / 4000.0f;
        int i = 0;
        while (i < text.length()) {
            int end = i + Character.charCount(text.codePointAt(i));
            String glyph = text.substring(i, end);
            int tint = color & 0xFF000000 | PixelTheme.hsv(phase - cursor * 0.012f) & 0xFFFFFF;
            if (shadow) {
                Type.draw(canvas, glyph, cursor + 1.0f, y + 1, Type.Face.REGULAR, 8.0f, PixelTheme.shadowOf(tint));
            }
            cursor += Type.draw(canvas, glyph, cursor, y, Type.Face.REGULAR, 8.0f, tint);
            i = end;
        }
    }

    @Override
    public int textWidth(HudCanvas canvas, String text) {
        return Math.round(Type.width(canvas, text, Type.Face.REGULAR, 8.0f));
    }

    static int shadowOf(int color) {
        return color & 0xFF000000 | (color & 0xFCFCFC) >> 2;
    }

    static int hsv(float hue) {
        float b;
        float g;
        float r;
        float h = hue - (float)Math.floor(hue);
        float sector = h * 6.0f;
        int index = (int)sector;
        float f = sector - (float)index;
        float q = 1.0f - f;
        switch (index) {
            case 0: {
                r = 1.0f;
                g = f;
                b = 0.0f;
                break;
            }
            case 1: {
                r = q;
                g = 1.0f;
                b = 0.0f;
                break;
            }
            case 2: {
                r = 0.0f;
                g = 1.0f;
                b = f;
                break;
            }
            case 3: {
                r = 0.0f;
                g = q;
                b = 1.0f;
                break;
            }
            case 4: {
                r = f;
                g = 0.0f;
                b = 1.0f;
                break;
            }
            default: {
                r = 1.0f;
                g = 0.0f;
                b = q;
            }
        }
        return (int)(r * 255.0f) << 16 | (int)(g * 255.0f) << 8 | (int)(b * 255.0f);
    }

    @Override
    public void keyTile(HudCanvas canvas, int x, int y, int width, int height, boolean pressed, ModuleStyle style) {
        int fill = pressed ? -856821778 : (style.background ? style.backgroundColor : 0);
        int cut = Math.round(Theme.buttonCut(Math.min(width, height)));
        Gfx.notch(canvas, x, y, width, height, cut, fill);
        if (style.border || pressed) {
            Gfx.notchRing(canvas, x, y, width, height, cut, 1.0f, pressed ? -10566067 : style.borderColor);
        } else if (style.background) {
            Gfx.notchRing(canvas, x, y, width, height, cut, 1.0f, 619573230);
        }
    }

    @Override
    public void meter(HudCanvas canvas, int x, int y, int width, int height, float fraction, int color) {
        canvas.fill(x, y, x + width, y + height, Gfx.fade(-13289926));
        int filled = Math.round((float)width * Math.max(0.0f, Math.min(1.0f, fraction)));
        canvas.fill(x, y, x + filled, y + height, Gfx.fade(color));
    }

    @Override
    public void meter(HudCanvas canvas, int x, int y, int width, int height, float fraction, float trail, int color, int trailColor) {
        canvas.fill(x, y, x + width, y + height, Gfx.fade(-13289926));
        int filled = Math.round((float)width * Math.max(0.0f, Math.min(1.0f, fraction)));
        int lagging = Math.round((float)width * Math.max(0.0f, Math.min(1.0f, trail)));
        if (lagging > filled) {
            canvas.fill(x + filled, y, x + lagging, y + height, Gfx.fade(trailColor));
        }
        canvas.fill(x, y, x + filled, y + height, Gfx.fade(color));
    }

    @Override
    public void backdrop(HudCanvas canvas, int width, int height) {
        canvas.fill(0, 0, width, height, Gfx.fade(-1728053248));
    }

    @Override
    public void window(HudCanvas canvas, int x, int y, int width, int height) {
        PixelTheme.notched(canvas, x, y, x + width, y + height, 3, -13947859);
        PixelTheme.notched(canvas, x + 1, y + 1, x + width - 1, y + height - 1, 2, -266461408);
    }

    @Override
    public void card(HudCanvas canvas, int x, int y, int width, int height, boolean hover, boolean active) {
        PixelTheme.notched(canvas, x, y, x + width, y + height, 2, active ? -12620231 : (hover ? -13289926 : -13947859));
        PixelTheme.notched(canvas, x + 1, y + 1, x + width - 1, y + height - 1, 1, hover ? -14013650 : -14276822);
    }

    @Override
    public void button(HudCanvas canvas, int x, int y, int width, int height, String label, boolean hover, boolean primary) {
        int fill = primary ? (hover ? -9382561 : -10566067) : (hover ? -14013650 : -14276822);
        PixelTheme.notched(canvas, x, y, x + width, y + height, 2, primary ? -12620231 : -13289926);
        PixelTheme.notched(canvas, x + 1, y + 1, x + width - 1, y + height - 1, 1, fill);
        canvas.fill(x + 2, y + 1, x + width - 2, y + 2, Gfx.fade(0x4DFFFFFF));
        canvas.fill(x + 2, y + height - 3, x + width - 2, y + height - 1, Gfx.fade(0x52000000));
        float size = PixelTheme.labelSize(height);
        float textWidth = Type.width(canvas, label, Type.Face.REGULAR, size);
        Type.draw(canvas, label, (float)x + ((float)width - textWidth) / 2.0f, (float)y + ((float)height - size * 1.2f) / 2.0f, Type.Face.REGULAR, size, primary ? -16375794 : -1183762);
    }

    @Override
    public void tab(HudCanvas canvas, int x, int y, int width, int height, String label, boolean hover, boolean selected) {
        if (selected) {
            PixelTheme.notched(canvas, x, y, x + width, y + height, 1, 559859277);
            canvas.fill(x, y + 2, x + 2, y + height - 2, Gfx.fade(-10566067));
        } else if (hover) {
            PixelTheme.notched(canvas, x, y, x + width, y + height, 1, 351137774);
        }
        float size = PixelTheme.labelSize(height);
        Type.draw(canvas, label, x + 6, (float)y + ((float)height - size * 1.2f) / 2.0f, Type.Face.REGULAR, size, selected ? -1183762 : -5723223);
    }

    @Override
    public void toggle(HudCanvas canvas, int x, int y, boolean on, boolean hover) {
        this.toggleAt(canvas, x, y, on ? 1.0f : 0.0f, hover);
    }

    @Override
    public void toggleAt(HudCanvas canvas, int x, int y, float progress, boolean hover) {
        float t = Curves.clamp01(progress);
        boolean on = t >= 0.5f;
        int travel = 10;
        int knob = x + 1 + Math.round((float)travel * t);
        PixelTheme.notched(canvas, x, y, x + 22, y + 12, 1, on ? -12620231 : -13289926);
        PixelTheme.notched(canvas, x + 1, y + 1, x + 22 - 1, y + 12 - 1, 1, hover ? -14013650 : -15527148);
        if (t > 0.0f) {
            int fillRight = Math.min(x + 22 - 1, knob + 12 - 2);
            PixelTheme.notched(canvas, x + 1, y + 1, fillRight, y + 12 - 1, 1, hover ? -9382561 : -10566067);
        }
        canvas.fill(knob + 1, y + 2, knob + 12 - 3, y + 12 - 2, Gfx.fade(on ? -16375794 : -5723223));
    }

    @Override
    public float curve(float linear) {
        return Curves.steps(linear, 4);
    }

    @Override
    public float offset(float distance) {
        return Math.round(distance);
    }

    @Override
    public float introScale() {
        return 0.0f;
    }

    @Override
    public void pressed(HudCanvas canvas, float x, float y, float width, float height, float amount) {
        if (amount >= 0.5f) {
            canvas.translate(0.0f, 1.0f);
        }
    }

    static float labelSize(int height) {
        return height >= 17 ? 9.0f : 7.5f;
    }

    @Override
    public void field(HudCanvas canvas, int x, int y, int width, int height, String text, String placeholder, boolean focused) {
        PixelTheme.notched(canvas, x, y, x + width, y + height, 1, focused ? -12620231 : -13289926);
        PixelTheme.notched(canvas, x + 1, y + 1, x + width - 1, y + height - 1, 1, -15527148);
        boolean empty = text == null || text.isEmpty();
        String shown = empty ? placeholder : text;
        float size = PixelTheme.labelSize(height);
        int textY = height >= 17 ? Math.round((float)y + ((float)height - size * 1.2f) / 2.0f) : y + (height - 8) / 2;
        Type.draw(canvas, shown, x + 5, textY, Type.Face.REGULAR, size, empty ? -5723223 : -1183762);
        if (focused && System.currentTimeMillis() / 500L % 2L == 0L) {
            int caret = x + 5 + (empty ? 0 : Math.round(Type.width(canvas, text, Type.Face.REGULAR, size)));
            canvas.fill(caret, textY - 1, caret + 1, textY + Math.round(size * 1.2f), Gfx.fade(-1183762));
        }
    }

    @Override
    public void swatch(HudCanvas canvas, int x, int y, int size, int color, boolean selected) {
        PixelTheme.notched(canvas, x, y, x + size, y + size, 1, selected ? -1183762 : -13289926);
        canvas.fill(x + 1, y + 1, x + size - 1, y + size - 1, Gfx.fade(-16777216));
        canvas.fill(x + 1, y + 1, x + size - 1, y + size - 1, Gfx.fade(color));
    }

    @Override
    public void grid(HudCanvas canvas, int width, int height, int step) {
        if (step < 2) {
            return;
        }
        for (int x = step; x < width; x += step) {
            canvas.fill(x, 0, x + 1, height, 351137774);
        }
        for (int y = step; y < height; y += step) {
            canvas.fill(0, y, width, y + 1, 351137774);
        }
    }

    @Override
    public void guide(HudCanvas canvas, int x1, int y1, int x2, int y2) {
        canvas.fill(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2) + 1, Math.max(y1, y2) + 1, -866204083);
    }

    @Override
    public void selection(HudCanvas canvas, int x, int y, int width, int height, boolean dragging) {
        if (dragging) {
            canvas.fill(x, y, x + width, y + height, 1079952973);
        }
        PixelTheme.ring(canvas, x - 1, y - 1, x + width + 1, y + height + 1, 0, -10566067);
    }

    @Override
    public void segmentTrack(HudCanvas canvas, int x, int y, int width, int height) {
        PixelTheme.notched(canvas, x, y, x + width, y + height, 2, -13289926);
        PixelTheme.notched(canvas, x + 1, y + 1, x + width - 1, y + height - 1, 1, -15527148);
    }

    @Override
    public void segmentThumb(HudCanvas canvas, float x, int y, float width, int height) {
        int left = Math.round(x);
        int right = Math.round(x + width);
        PixelTheme.notched(canvas, left, y, right, y + height, 1, -10566067);
        canvas.fill(left + 1, y, right - 1, y + 1, Gfx.fade(0x4DFFFFFF));
    }

    @Override
    public void dockIndicator(HudCanvas canvas, float x, int y, int size) {
        this.card(canvas, Math.round(x), y, size, size, false, true);
    }

    @Override
    public void dockSlot(HudCanvas canvas, int x, int y, int size, int iconCodePoint, boolean selected, boolean hover) {
        if (!selected) {
            this.dockButton(canvas, x, y, size, iconCodePoint, false, hover);
            return;
        }
        this.icon(canvas, iconCodePoint, (float)x + (float)size / 4.0f, (float)y + (float)size / 4.0f, (float)size / 2.0f, this.textColor());
    }

    @Override
    public int onAccentColor() {
        return -16375794;
    }

    @Override
    public int insetColor() {
        return -15527148;
    }

    @Override
    public int textColor() {
        return -1183762;
    }

    @Override
    public int mutedColor() {
        return -5723223;
    }

    @Override
    public int accentColor() {
        return -10566067;
    }

    @Override
    public int toggleWidth() {
        return 22;
    }

    @Override
    public int toggleHeight() {
        return 12;
    }
}

