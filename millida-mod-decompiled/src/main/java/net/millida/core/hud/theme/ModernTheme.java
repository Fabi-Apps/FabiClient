/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.theme;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.ModuleStyle;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.PixelTheme;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.theme.ThemeColors;
import net.millida.core.hud.theme.Themes;

public final class ModernTheme
implements Theme {
    public static final String ID = "modern";
    static final int SCRIM = -1341716727;
    static final int WINDOW = -15987696;
    static final int WINDOW_EDGE = 0x14FFFFFF;
    static final int CARD = -15592937;
    static final int CARD_HOVER = -15329764;
    static final int CARD_ON = -15395811;
    static final int CARD_EDGE = 0xDFFFFFF;
    static final int CARD_EDGE_ON = 0x1AFFFFFF;
    static final int INSET = -15790316;
    static final int FG = -855305;
    static final int FG_DIM = -7697767;
    static final int FG_MUTED = -11842728;
    static final int ACCENT = -10566067;
    static final int ACCENT_SOFT = -8660885;
    static final int ACCENT_GLOW = -2141272499;
    static final int ON_ACCENT = -16375794;
    static final int KNOB_ON = -720910;
    static final int TRACK_OFF = -14671830;
    static final int KNOB_OFF = -11908520;
    static final int PLATE = -670299120;
    static final int PLATE_EDGE = 0x12FFFFFF;
    static final int GRID = 0xCFFFFFF;
    static final float TEXT_SIZE = 7.5f;
    static final int TOGGLE_WIDTH = 22;
    static final int TOGGLE_HEIGHT = 12;
    static final long CHROMA_PERIOD_MILLIS = 4000L;
    private static final ThemeColors OWN = ThemeColors.modern().build();
    private volatile ThemeColors tinted;
    static final float BUTTON_RADIUS = 4.0f;

    private ThemeColors colors() {
        int accent = Themes.accentOverride();
        if (accent == 0) {
            return OWN;
        }
        ThemeColors read = this.tinted;
        if (read == null || read.accent != (accent | 0xFF000000)) {
            this.tinted = read = OWN.withAccent(accent);
        }
        return read;
    }

    private static float r(float radius) {
        return radius * Themes.cornerScale();
    }

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String name() {
        return "\u0421\u043e\u0432\u0440\u0435\u043c\u0435\u043d\u043d\u0430\u044f";
    }

    @Override
    public int padding() {
        return 4;
    }

    @Override
    public void modulePlate(HudCanvas canvas, int x, int y, int width, int height, ModuleStyle style) {
        float radius = Math.min(ModernTheme.r(6.0f), (float)height / 2.0f);
        if (style.background) {
            Gfx.roundRect(canvas, x, y, width, height, radius, style.backgroundColor == -1726605544 ? this.colors().plate : style.backgroundColor, style.square);
        }
        if (style.border) {
            Gfx.outline(canvas, x, y, width, height, radius, Math.max(0.5f, (float)style.borderWidth * 0.5f), style.borderColor, style.square);
        } else if (style.background) {
            Gfx.outline(canvas, x, y, width, height, radius, 0.5f, this.colors().plateEdge, style.square);
        }
    }

    @Override
    public void text(HudCanvas canvas, String text, int x, int y, int color, boolean shadow, boolean chroma, long now) {
        if (text == null || text.isEmpty()) {
            return;
        }
        if (!chroma) {
            if (shadow) {
                Type.draw(canvas, text, (float)x + 0.5f, (float)y + 0.5f, Type.Face.REGULAR, 7.5f, Integer.MIN_VALUE);
            }
            Type.draw(canvas, text, x, y, Type.Face.REGULAR, 7.5f, color);
            return;
        }
        float cursor = x;
        float phase = (float)(now % 4000L) / 4000.0f;
        int i = 0;
        while (i < text.length()) {
            int end = i + Character.charCount(text.codePointAt(i));
            String glyph = text.substring(i, end);
            int tint = color & 0xFF000000 | PixelTheme.hsv(phase - cursor * 0.012f) & 0xFFFFFF;
            cursor += Type.draw(canvas, glyph, cursor, y, Type.Face.REGULAR, 7.5f, tint);
            i = end;
        }
    }

    @Override
    public int textWidth(HudCanvas canvas, String text) {
        return Math.round(Type.width(canvas, text, Type.Face.REGULAR, 7.5f));
    }

    @Override
    public void keyTile(HudCanvas canvas, int x, int y, int width, int height, boolean pressed, ModuleStyle style) {
        float radius = Math.min(ModernTheme.r(5.0f), (float)height / 2.0f);
        if (pressed) {
            Gfx.roundRect(canvas, x, y, width, height, radius, this.colors().accent);
        } else if (style.background) {
            ModernTheme.framed(canvas, x, y, width, height, radius, style.backgroundColor == -1726605544 ? this.colors().plate : style.backgroundColor, this.colors().plateEdge);
        }
    }

    @Override
    public void meter(HudCanvas canvas, int x, int y, int width, int height, float fraction, int color) {
        float radius = (float)height / 2.0f;
        Gfx.roundRect(canvas, x, y, width, height, radius, this.colors().trackOff);
        float filled = (float)width * Math.max(0.0f, Math.min(1.0f, fraction));
        if (filled > 0.0f) {
            Gfx.roundRect(canvas, x, y, Math.max((float)height, filled), height, radius, color);
        }
    }

    @Override
    public void meter(HudCanvas canvas, int x, int y, int width, int height, float fraction, float trail, int color, int trailColor) {
        float radius = (float)height / 2.0f;
        Gfx.roundRect(canvas, x, y, width, height, radius, this.colors().trackOff);
        float filled = (float)width * Math.max(0.0f, Math.min(1.0f, fraction));
        float lagging = (float)width * Math.max(0.0f, Math.min(1.0f, trail));
        if (lagging > filled) {
            Gfx.roundRect(canvas, x, y, Math.max((float)height, lagging), height, radius, trailColor);
        }
        if (filled > 0.0f) {
            Gfx.roundRect(canvas, x, y, Math.max((float)height, filled), height, radius, color);
        }
    }

    @Override
    public void backdrop(HudCanvas canvas, int width, int height) {
        canvas.blur(0, 0, width, height);
        canvas.fill(0, 0, width, height, Gfx.fade(this.colors().scrim));
    }

    @Override
    public void window(HudCanvas canvas, int x, int y, int width, int height) {
        Gfx.shadow(canvas, x, y, width, height, ModernTheme.r(12.0f), 14.0f, 0x38000000);
        ModernTheme.framed(canvas, x, y, width, height, ModernTheme.r(12.0f), this.colors().window, this.colors().windowEdge);
    }

    @Override
    public void card(HudCanvas canvas, int x, int y, int width, int height, boolean hover, boolean active) {
        ModernTheme.framed(canvas, x, y, width, height, ModernTheme.r(7.0f), active ? this.colors().cardOn : (hover ? this.colors().cardHover : this.colors().card), active || hover ? this.colors().cardEdgeOn : this.colors().cardEdge);
    }

    @Override
    public void moduleCard(HudCanvas canvas, int x, int y, int width, int height, boolean hover, boolean on, boolean usable) {
        this.card(canvas, x, y, width, height, hover, on && usable);
    }

    @Override
    public void button(HudCanvas canvas, int x, int y, int width, int height, String label, boolean hover, boolean primary) {
        float radius = Math.min(ModernTheme.r(6.0f), (float)height / 2.0f);
        if (primary) {
            Gfx.roundRect(canvas, x, y, width, height, radius, hover ? this.colors().accentSoft : this.colors().accent);
        } else {
            ModernTheme.framed(canvas, x, y, width, height, radius, hover ? this.colors().cardHover : this.colors().card, hover ? this.colors().cardEdgeOn : this.colors().cardEdge);
        }
        float size = PixelTheme.labelSize(height);
        float textWidth = Type.width(canvas, label, Type.Face.REGULAR, size);
        Type.draw(canvas, label, (float)x + ((float)width - textWidth) / 2.0f, (float)y + ((float)height - size * 1.2f) / 2.0f, Type.Face.REGULAR, size, primary ? this.colors().onAccent : (hover ? this.colors().fg : this.colors().fgDim));
    }

    @Override
    public void tab(HudCanvas canvas, int x, int y, int width, int height, String label, boolean hover, boolean selected) {
        if (selected || hover) {
            Gfx.roundRect(canvas, x, y, width, height, ModernTheme.r(6.0f), selected ? this.colors().cardOn : this.colors().cardHover);
        }
        float size = PixelTheme.labelSize(height);
        Type.draw(canvas, label, x + 6, (float)y + ((float)height - size * 1.2f) / 2.0f, Type.Face.REGULAR, size, selected ? this.colors().fg : this.colors().fgDim);
    }

    @Override
    public void toggle(HudCanvas canvas, int x, int y, boolean on, boolean hover) {
        this.toggleAt(canvas, x, y, on ? 1.0f : 0.0f, hover);
    }

    @Override
    public void toggleAt(HudCanvas canvas, int x, int y, float progress, boolean hover) {
        float t = Math.max(0.0f, Math.min(1.0f, progress));
        float radius = 6.0f;
        Gfx.roundRect(canvas, x, y, 22.0f, 12.0f, radius, ModernTheme.mix(this.colors().trackOff, this.colors().accent, t));
        if (t < 1.0f) {
            Gfx.outline(canvas, x, y, 22.0f, 12.0f, radius, 0.5f, Math.round(20.0f * (1.0f - t)) << 24 | 0xFFFFFF);
        }
        float knob = 9.0f;
        float travel = 10.0f;
        float kx = (float)x + 1.5f + travel * t;
        int color = ModernTheme.mix(hover ? -10592658 : this.colors().knobOff, this.colors().knobOn, t);
        Gfx.circle(canvas, kx + knob / 2.0f, (float)y + 6.0f, knob / 2.0f, color);
    }

    static void framed(HudCanvas canvas, float x, float y, float width, float height, float radius, int fill, int edge) {
        if (fill >>> 24 < 240) {
            Gfx.roundRect(canvas, x, y, width, height, radius, fill);
            Gfx.outline(canvas, x, y, width, height, radius, 0.5f, edge);
            return;
        }
        float pixel = 1.0f / (float)Math.max(1, canvas.guiScale());
        Gfx.roundRect(canvas, x - pixel, y - pixel, width + pixel * 2.0f, height + pixel * 2.0f, radius + pixel, edge);
        Gfx.roundRect(canvas, x, y, width, height, radius, fill);
    }

    static int mix(int from, int to, float t) {
        int a = Math.round((float)(from >>> 24 & 0xFF) * (1.0f - t) + (float)(to >>> 24 & 0xFF) * t);
        int r = Math.round((float)(from >> 16 & 0xFF) * (1.0f - t) + (float)(to >> 16 & 0xFF) * t);
        int g = Math.round((float)(from >> 8 & 0xFF) * (1.0f - t) + (float)(to >> 8 & 0xFF) * t);
        int b = Math.round((float)(from & 0xFF) * (1.0f - t) + (float)(to & 0xFF) * t);
        return a << 24 | r << 16 | g << 8 | b;
    }

    @Override
    public void field(HudCanvas canvas, int x, int y, int width, int height, String text, String placeholder, boolean focused) {
        this.textBox(canvas, x, y, width, height, text, placeholder, focused, true);
    }

    @Override
    public void input(HudCanvas canvas, int x, int y, int width, int height, String text, String placeholder, boolean focused) {
        this.textBox(canvas, x, y, width, height, text, placeholder, focused, false);
    }

    private void textBox(HudCanvas canvas, int x, int y, int width, int height, String text, String placeholder, boolean focused, boolean search) {
        float radius = Math.min(ModernTheme.r(7.0f), (float)height / 2.0f);
        ModernTheme.framed(canvas, x, y, width, height, radius, this.colors().inset, this.colors().cardEdge);
        float iconSize = (float)height * 0.5f;
        float textX = x + 8;
        if (search) {
            Type.icon(canvas, 57685, x + 6, (float)y + ((float)height - iconSize) / 2.0f, iconSize, this.colors().fgMuted);
            textX = (float)(x + 9) + iconSize;
        }
        boolean empty = text == null || text.isEmpty();
        float size = PixelTheme.labelSize(height);
        float textY = (float)y + ((float)height - size * 1.2f) / 2.0f;
        float drawn = Type.draw(canvas, Type.fit(canvas, empty ? placeholder : text, Type.Face.REGULAR, size, (float)width - (textX - (float)x) - 6.0f), textX, textY, Type.Face.REGULAR, size, empty ? this.colors().fgMuted : this.colors().fg);
        if (focused && System.currentTimeMillis() / 500L % 2L == 0L) {
            Gfx.rect(canvas, textX + (empty ? 0.0f : drawn) + 0.5f, textY, 0.5f, size * 1.2f, this.colors().fgDim);
        }
    }

    @Override
    public void swatch(HudCanvas canvas, int x, int y, int size, int color, boolean selected) {
        if (selected) {
            Gfx.outline(canvas, (float)x - 1.5f, (float)y - 1.5f, (float)size + 3.0f, (float)size + 3.0f, 3.5f, 1.0f, this.colors().fg);
        }
        ModernTheme.framed(canvas, x, y, size, size, 2.5f, color | 0xFF000000, this.colors().cardEdgeOn);
    }

    @Override
    public void grid(HudCanvas canvas, int width, int height, int step) {
        if (step < 2) {
            return;
        }
        for (int x = step; x < width; x += step) {
            canvas.fill(x, 0, x + 1, height, this.colors().grid);
        }
        for (int y = step; y < height; y += step) {
            canvas.fill(0, y, width, y + 1, this.colors().grid);
        }
    }

    @Override
    public void guide(HudCanvas canvas, int x1, int y1, int x2, int y2) {
        canvas.fill(Math.min(x1, x2), Math.min(y1, y2), Math.max(x1, x2) + 1, Math.max(y1, y2) + 1, this.colors().accentSoft);
    }

    @Override
    public void selection(HudCanvas canvas, int x, int y, int width, int height, boolean dragging) {
        if (dragging) {
            Gfx.roundRect(canvas, x - 1, y - 1, width + 2, height + 2, ModernTheme.r(6.0f), this.colors().accentAlpha(48));
        }
        Gfx.outline(canvas, x - 1, y - 1, width + 2, height + 2, ModernTheme.r(6.0f), 1.0f, this.colors().accentSoft);
    }

    @Override
    public void label(HudCanvas canvas, String text, float x, float y, float size, boolean bold, int color) {
        Type.draw(canvas, text, x, y, bold ? Type.Face.BOLD : Type.Face.REGULAR, size, color);
    }

    @Override
    public float labelWidth(HudCanvas canvas, String text, float size, boolean bold) {
        return Type.width(canvas, text, bold ? Type.Face.BOLD : Type.Face.REGULAR, size);
    }

    @Override
    public void divider(HudCanvas canvas, int x, int y, int width) {
        Gfx.rect(canvas, x, y, width, 0.5f, 0x14FFFFFF);
    }

    @Override
    public void brand(HudCanvas canvas, int centreX, int y, String title, boolean plus) {
        float size = 16.0f;
        float mark = 20.0f;
        float textWidth = Type.width(canvas, title, Type.Face.BOLD, size);
        float total = mark + 6.0f + textWidth;
        float x = (float)centreX - total / 2.0f;
        Brand.Mark kind = Brand.status();
        if (!Brand.draw(canvas, kind, x, y, mark)) {
            Type.draw(canvas, title, x += (mark + 6.0f) / 2.0f, (float)y + (mark - size * 1.2f) / 2.0f, Type.Face.BOLD, size, this.colors().fg);
            return;
        }
        Type.draw(canvas, title, x + mark + 6.0f, (float)y + (mark - size * 1.2f) / 2.0f, Type.Face.BOLD, size, this.colors().fg);
    }

    @Override
    public void dock(HudCanvas canvas, int x, int y, int width, int height) {
        Gfx.shadow(canvas, x, y, width, height, ModernTheme.r(10.0f), 12.0f, 0x30000000);
        ModernTheme.framed(canvas, x, y, width, height, ModernTheme.r(10.0f), this.colors().window, this.colors().windowEdge);
    }

    @Override
    public void dockButton(HudCanvas canvas, int x, int y, int size, int iconCodePoint, boolean selected, boolean hover) {
        float radius = ModernTheme.r(6.0f);
        if (selected) {
            ModernTheme.framed(canvas, x, y, size, size, radius, this.colors().accent, 0x33FFFFFF);
        } else {
            ModernTheme.framed(canvas, x, y, size, size, radius, hover ? this.colors().cardHover : this.colors().card, this.colors().cardEdge);
        }
        float iconSize = (float)size * 0.5f;
        Type.icon(canvas, iconCodePoint, (float)x + ((float)size - iconSize) / 2.0f, (float)y + ((float)size - iconSize) / 2.0f, iconSize, selected ? this.colors().fg : (hover ? this.colors().fgDim : this.colors().fgMuted));
    }

    @Override
    public void segmentTrack(HudCanvas canvas, int x, int y, int width, int height) {
        float radius = (float)height / 2.0f;
        ModernTheme.framed(canvas, x, y, width, height, radius, this.colors().inset, this.colors().cardEdge);
    }

    @Override
    public void segmentThumb(HudCanvas canvas, float x, int y, float width, int height) {
        Gfx.roundRect(canvas, x, y, width, height, (float)height / 2.0f, this.colors().accent);
    }

    @Override
    public void dockIndicator(HudCanvas canvas, float x, int y, int size) {
        Gfx.roundRect(canvas, x, y, size, size, ModernTheme.r(6.0f), this.colors().accent);
    }

    @Override
    public void dockSlot(HudCanvas canvas, int x, int y, int size, int iconCodePoint, boolean selected, boolean hover) {
        if (!selected && hover) {
            Gfx.roundRect(canvas, x, y, size, size, ModernTheme.r(6.0f), this.colors().cardHover);
        }
        float iconSize = (float)size * 0.5f;
        Type.icon(canvas, iconCodePoint, (float)x + ((float)size - iconSize) / 2.0f, (float)y + ((float)size - iconSize) / 2.0f, iconSize, selected ? this.colors().onAccent : (hover ? this.colors().fgDim : this.colors().fgMuted));
    }

    @Override
    public void section(HudCanvas canvas, String label, float x, float y, boolean selected, boolean hover) {
        Type.draw(canvas, label, x, y, Type.Face.REGULAR, 7.5f, selected ? this.colors().fg : (hover ? this.colors().fgDim : this.colors().fgMuted));
    }

    @Override
    public void scrollbar(HudCanvas canvas, int x, int y, int height, int thumbY, int thumbHeight) {
        Gfx.roundRect(canvas, x, thumbY, 1.5f, thumbHeight, 0.75f, 0x40FFFFFF);
    }

    @Override
    public void slider(HudCanvas canvas, int x, int y, int width, float fraction, boolean hover) {
        float f = Math.max(0.0f, Math.min(1.0f, fraction));
        float trackY = (float)y + 4.0f;
        Gfx.roundRect(canvas, x, trackY, width, 2.0f, 1.0f, this.colors().trackOff);
        Gfx.roundRect(canvas, x, trackY, Math.max(2.0f, (float)width * f), 2.0f, 1.0f, this.colors().accent);
        float knobX = (float)x + (float)width * f;
        Gfx.circle(canvas, knobX, (float)y + 5.0f, 3.5f, hover ? this.colors().fg : this.colors().knobOn);
    }

    @Override
    public void chip(HudCanvas canvas, int x, int y, int width, int height, String text, boolean accent) {
        float radius = (float)height / 2.0f;
        ModernTheme.framed(canvas, x, y, width, height, radius, accent ? this.colors().accentAlpha(48) : this.colors().cardHover, accent ? this.colors().accentAlpha(96) : this.colors().cardEdgeOn);
        float size = height >= 15 ? 7.5f : 6.5f;
        float textWidth = Type.width(canvas, text, Type.Face.BOLD, size);
        Type.draw(canvas, text, (float)x + ((float)width - textWidth) / 2.0f, (float)y + ((float)height - size * 1.2f) / 2.0f, Type.Face.BOLD, size, accent ? this.colors().accentSoft : this.colors().fgDim);
    }

    @Override
    public void pill(HudCanvas canvas, float x, float y, float width, float height, ModuleStyle style) {
        int fill;
        float radius = Math.min(height / 2.0f, ModernTheme.r(14.0f));
        int n = fill = style.backgroundColor == -1726605544 ? this.colors().plate : style.backgroundColor;
        if (style.background) {
            Gfx.roundRect(canvas, x, y, width, height, radius, fill);
        }
        if (style.border) {
            Gfx.outline(canvas, x, y, width, height, radius, Math.max(0.5f, (float)style.borderWidth * 0.5f), style.borderColor);
        } else if (style.background) {
            Gfx.outline(canvas, x, y, width, height, radius, 0.5f, this.colors().plateEdge);
        }
    }

    @Override
    public void picture(HudCanvas canvas, String key, int[] argb, int pixelsWide, int pixelsHigh, float x, float y, float size, float radius) {
        if (!Gfx.picture(canvas, key, argb, pixelsWide, pixelsHigh, x, y, size, radius)) {
            Gfx.roundRect(canvas, x, y, size, size, radius, 0x40FFFFFF & (this.colors().fgDim | 0xFF000000));
        }
    }

    @Override
    public void coverArt(HudCanvas canvas, String key, int[] argb, int pixelsWide, int pixelsHigh, float x, float y, float size) {
        this.picture(canvas, key, argb, pixelsWide, pixelsHigh, x, y, size, ModernTheme.coverRadius(size));
    }

    static float coverRadius(float size) {
        return Math.max(2.0f, size * 0.18f);
    }

    @Override
    public void hudTile(HudCanvas canvas, float x, float y, float size, int color) {
        Gfx.roundRect(canvas, x, y, size, size, ModernTheme.coverRadius(size), color);
    }

    @Override
    public void islandButton(HudCanvas canvas, float x, float y, float size, boolean primary, boolean hover, float press) {
        float radius = Math.min(ModernTheme.r(4.0f), size / 2.0f);
        int fill = primary ? (hover ? this.colors().accentSoft : this.colors().accent) : (hover ? 0x2EFFFFFF : 0x14FFFFFF);
        Gfx.roundRect(canvas, x, y, size, size, radius, fill);
        if (press > 0.0f) {
            Gfx.roundRect(canvas, x, y, size, size, radius, Math.round(80.0f * Math.min(1.0f, press)) << 24 | 0xFFFFFF);
        }
    }

    @Override
    public boolean roundedCorners() {
        return true;
    }

    @Override
    public int backgroundColor() {
        return this.colors().background;
    }

    @Override
    public int surfaceColor() {
        return this.colors().card;
    }

    @Override
    public int raisedColor() {
        return this.colors().cardHover;
    }

    @Override
    public int insetColor() {
        return this.colors().inset;
    }

    @Override
    public int edgeColor() {
        return this.colors().cardEdgeOn;
    }

    @Override
    public int onAccentColor() {
        return this.colors().onAccent;
    }

    @Override
    public int accentHoverColor() {
        return this.colors().accentSoft;
    }

    @Override
    public int textColor() {
        return this.colors().fg;
    }

    @Override
    public int mutedColor() {
        return this.colors().fgDim;
    }

    @Override
    public int accentColor() {
        return this.colors().accent;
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

