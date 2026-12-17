/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.theme;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.ModuleStyle;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Curves;

public interface Theme {
    public String id();

    public String name();

    public int padding();

    public void modulePlate(HudCanvas var1, int var2, int var3, int var4, int var5, ModuleStyle var6);

    public void text(HudCanvas var1, String var2, int var3, int var4, int var5, boolean var6, boolean var7, long var8);

    public void keyTile(HudCanvas var1, int var2, int var3, int var4, int var5, boolean var6, ModuleStyle var7);

    public void meter(HudCanvas var1, int var2, int var3, int var4, int var5, float var6, int var7);

    default public void meter(HudCanvas canvas, int x, int y, int width, int height, float fraction, float trail, int color, int trailColor) {
        this.meter(canvas, x, y, width, height, fraction, color);
    }

    public void backdrop(HudCanvas var1, int var2, int var3);

    public void window(HudCanvas var1, int var2, int var3, int var4, int var5);

    public void card(HudCanvas var1, int var2, int var3, int var4, int var5, boolean var6, boolean var7);

    public void button(HudCanvas var1, int var2, int var3, int var4, int var5, String var6, boolean var7, boolean var8);

    public void tab(HudCanvas var1, int var2, int var3, int var4, int var5, String var6, boolean var7, boolean var8);

    public void toggle(HudCanvas var1, int var2, int var3, boolean var4, boolean var5);

    public void field(HudCanvas var1, int var2, int var3, int var4, int var5, String var6, String var7, boolean var8);

    public void swatch(HudCanvas var1, int var2, int var3, int var4, int var5, boolean var6);

    public void grid(HudCanvas var1, int var2, int var3, int var4);

    public void guide(HudCanvas var1, int var2, int var3, int var4, int var5);

    public void selection(HudCanvas var1, int var2, int var3, int var4, int var5, boolean var6);

    public int textColor();

    public int mutedColor();

    public int accentColor();

    public int toggleWidth();

    public int toggleHeight();

    default public int textWidth(HudCanvas canvas, String text) {
        return text == null ? 0 : canvas.textWidth(text);
    }

    default public boolean premium() {
        return false;
    }

    default public void label(HudCanvas canvas, String text, float x, float y, float size, boolean bold, int color) {
        Type.draw(canvas, text, x, y, bold ? Type.Face.BOLD : Type.Face.REGULAR, size, color);
    }

    default public float labelWidth(HudCanvas canvas, String text, float size, boolean bold) {
        return Type.width(canvas, text, bold ? Type.Face.BOLD : Type.Face.REGULAR, size);
    }

    default public void icon(HudCanvas canvas, int codePoint, float x, float y, float size, int color) {
        Type.icon(canvas, codePoint, x, y, size, color);
    }

    default public void divider(HudCanvas canvas, int x, int y, int width) {
        canvas.fill(x, y, x + width, y + 1, Gfx.fade(this.mutedColor() & 0xFFFFFF | 0x30000000));
    }

    default public void brand(HudCanvas canvas, int centreX, int y, String title, boolean plus) {
        float size = 15.0f;
        float mark = 17.0f;
        float width = this.labelWidth(canvas, title, size, true);
        float total = mark + 5.0f + width;
        float x = (float)centreX - total / 2.0f;
        if (!Brand.draw(canvas, Brand.status(), x, (float)y + 1.0f, mark)) {
            this.label(canvas, title, x += (mark + 5.0f) / 2.0f, (float)y + (mark + 2.0f - size * 1.2f) / 2.0f, size, true, this.textColor());
            return;
        }
        this.label(canvas, title, x + mark + 5.0f, (float)y + (mark + 2.0f - size * 1.2f) / 2.0f, size, true, this.textColor());
    }

    default public void dock(HudCanvas canvas, int x, int y, int width, int height) {
        this.window(canvas, x, y, width, height);
    }

    default public void dockButton(HudCanvas canvas, int x, int y, int size, int iconCodePoint, boolean selected, boolean hover) {
        this.card(canvas, x, y, size, size, hover, selected);
        this.icon(canvas, iconCodePoint, (float)x + (float)size / 4.0f, (float)y + (float)size / 4.0f, (float)size / 2.0f, selected ? this.textColor() : this.mutedColor());
    }

    default public void segmentTrack(HudCanvas canvas, int x, int y, int width, int height) {
        canvas.fill(x, y, x + width, y + height, Gfx.fade(this.insetColor()));
    }

    default public void segmentThumb(HudCanvas canvas, float x, int y, float width, int height) {
        canvas.fill(Math.round(x), y, Math.round(x + width), y + height, Gfx.fade(this.accentColor()));
    }

    default public void dockIndicator(HudCanvas canvas, float x, int y, int size) {
    }

    default public void dockSlot(HudCanvas canvas, int x, int y, int size, int iconCodePoint, boolean selected, boolean hover) {
        this.dockButton(canvas, x, y, size, iconCodePoint, selected, hover);
    }

    default public void moduleCard(HudCanvas canvas, int x, int y, int width, int height, boolean hover, boolean on, boolean usable) {
        this.card(canvas, x, y, width, height, hover, on && usable);
    }

    default public void section(HudCanvas canvas, String label, float x, float y, boolean selected, boolean hover) {
        this.label(canvas, label, x, y, 8.0f, false, selected ? this.textColor() : (hover ? this.textColor() & 0xB0FFFFFF : this.mutedColor()));
    }

    default public void scrollbar(HudCanvas canvas, int x, int y, int height, int thumbY, int thumbHeight) {
        canvas.fill(x, y, x + 2, y + height, Gfx.fade(this.mutedColor() & 0xFFFFFF | 0x20000000));
        canvas.fill(x, thumbY, x + 2, thumbY + thumbHeight, Gfx.fade(this.mutedColor() & 0xFFFFFF | 0xA0000000));
    }

    default public void slider(HudCanvas canvas, int x, int y, int width, float fraction, boolean hover) {
        this.meter(canvas, x, y + 3, width, 3, fraction, this.accentColor());
        int knob = x + Math.round((float)(width - 4) * Math.max(0.0f, Math.min(1.0f, fraction)));
        canvas.fill(knob, y, knob + 4, y + 9, Gfx.fade(hover ? this.textColor() : this.mutedColor()));
    }

    default public void chip(HudCanvas canvas, int x, int y, int width, int height, String text, boolean accent) {
        this.button(canvas, x, y, width, height, text, false, accent);
    }

    default public void pill(HudCanvas canvas, float x, float y, float width, float height, ModuleStyle style) {
        this.modulePlate(canvas, Math.round(x), Math.round(y), Math.round(width), Math.round(height), style);
    }

    default public void picture(HudCanvas canvas, String key, int[] argb, int pixelsWide, int pixelsHigh, float x, float y, float size, float radius) {
        if (!Gfx.picture(canvas, key, argb, pixelsWide, pixelsHigh, x, y, size, 0.0f)) {
            canvas.fill(Math.round(x), Math.round(y), Math.round(x + size), Math.round(y + size), this.mutedColor() & 0xFFFFFF | 0x40000000);
        }
    }

    default public void input(HudCanvas canvas, int x, int y, int width, int height, String text, String placeholder, boolean focused) {
        this.field(canvas, x, y, width, height, text, placeholder, focused);
    }

    default public boolean roundedCorners() {
        return false;
    }

    default public int backgroundColor() {
        return -15329512;
    }

    default public int surfaceColor() {
        return -14803168;
    }

    default public int raisedColor() {
        return -14013650;
    }

    default public int insetColor() {
        return -15527148;
    }

    default public int edgeColor() {
        return -13289926;
    }

    default public int onAccentColor() {
        return -16375794;
    }

    default public int accentHoverColor() {
        return -9382561;
    }

    default public float curve(float linear) {
        return Curves.easeOut(linear);
    }

    default public float offset(float distance) {
        return distance;
    }

    default public float introScale() {
        return 0.06f;
    }

    default public void toggleAt(HudCanvas canvas, int x, int y, float progress, boolean hover) {
        this.toggle(canvas, x, y, progress >= 0.5f, hover);
    }

    default public void pressed(HudCanvas canvas, float x, float y, float width, float height, float amount) {
        float centreX = x + width / 2.0f;
        float centreY = y + height / 2.0f;
        canvas.translate(centreX, centreY);
        canvas.scale(1.0f - (width > 120.0f ? 0.015f : 0.03f) * amount);
        canvas.translate(-centreX, -centreY);
    }

    default public int menuTextHeight() {
        return 8;
    }

    public static float plateCut(float width, float height) {
        float side = Math.min(width, height);
        return side >= 40.0f ? 4.0f : (side >= 14.0f ? 3.0f : 2.0f);
    }

    public static float pictureCut(float size) {
        return size >= 24.0f ? 3.0f : (size >= 12.0f ? 2.0f : 1.0f);
    }

    default public void coverArt(HudCanvas canvas, String key, int[] argb, int pixelsWide, int pixelsHigh, float x, float y, float size) {
        float cut = Theme.pictureCut(size);
        if (!Gfx.notchedPicture(canvas, key, argb, pixelsWide, pixelsHigh, x, y, size, cut)) {
            Gfx.notch(canvas, x, y, size, size, cut, this.mutedColor() & 0xFFFFFF | 0x40000000);
        }
    }

    public static float buttonCut(float size) {
        return size >= 12.0f ? 2.0f : 1.0f;
    }

    default public void islandButton(HudCanvas canvas, float x, float y, float size, boolean primary, boolean hover, float press) {
        float cut = Theme.buttonCut(size);
        int fill = primary ? (hover ? this.accentHoverColor() : this.accentColor() | 0xFF000000) : this.textColor() & 0xFFFFFF | (hover ? 0x2E000000 : 0x14000000);
        Gfx.notch(canvas, x, y, size, size, cut, fill);
        if (press > 0.0f) {
            Gfx.notch(canvas, x, y, size, size, cut, Math.round(80.0f * Math.min(1.0f, press)) << 24 | 0xFFFFFF);
        }
    }

    default public void hudTile(HudCanvas canvas, float x, float y, float size, int color) {
        Gfx.notch(canvas, x, y, size, size, Theme.pictureCut(size), color);
    }

    default public void seekBar(HudCanvas canvas, float x, float y, float width, float height, float fraction, boolean active) {
        float f = Math.max(0.0f, Math.min(1.0f, fraction));
        float radius = height / 2.0f;
        Gfx.roundRect(canvas, x, y, width, height, radius, this.mutedColor() & 0xFFFFFF | 0x47000000);
        if (f > 0.0f) {
            Gfx.roundRect(canvas, x, y, Math.max(height, width * f), height, radius, this.accentColor() | 0xFF000000);
        }
        if (active) {
            Gfx.circle(canvas, x + width * f, y + height / 2.0f, height / 2.0f + 2.0f, this.textColor() | 0xFF000000);
        }
    }
}

