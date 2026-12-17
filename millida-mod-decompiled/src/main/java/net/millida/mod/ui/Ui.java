/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.theme.Themes;
import net.millida.core.wardrobe.PixelArt;
import net.millida.mod.ui.Paint;

final class Ui {
    static int BG = -15329512;
    static int SURFACE = -14803168;
    static int SURFACE_2 = -14276822;
    static int RAISED = -14013650;
    static int INSET = -15527148;
    static int BORDER = 317583342;
    static int BORDER_STRONG = 619573230;
    static int FG = -1183762;
    static int FG_MUTED = -856821778;
    static int FG_SUBTLE = -1460801554;
    static int FG_FAINT = -2048004114;
    static int ACCENT = -10566067;
    static int ACCENT_HOVER = -9382561;
    static int ON_ACCENT = -16375794;
    static int PLATE_TOP = 183365614;
    static int ACCENT_SOFT = 559859277;
    static int SEG = 183365614;
    static int SEG_HOVER = 351137774;
    static int SEG_ON = 535687150;
    static int STRIPES = 82702318;
    static int BORDER_ON_RAISED = -13289926;
    static int BORDER_ON_SURFACE = -13947859;
    static int ACCENT_EDGE_SOLID = -12620231;
    static final int DANGER = -38050;
    static final int SCRIM = -1728053248;
    private static final int LINE = 9;
    private static final int CAP = 7;
    private static final float EM = 7.5f;
    private static final float FIELD_TEXT = 7.5f;
    private static final int WIDTHS_MOST = 4096;
    private static final Map<String, Float> WIDTHS = new HashMap<String, Float>();
    private static final Map<String, Object> HANDLES = new HashMap<String, Object>();
    final Paint paint;
    final float k;
    final int ts;
    final float width;
    final float height;
    final float mouseX;
    final float mouseY;
    final Theme theme;
    private final int scale;
    private final boolean plus;

    Ui(Paint paint, int realWidth, int realHeight, int realMouseX, int realMouseY) {
        this(paint, realWidth, realHeight, realMouseX, realMouseY, Ui.baseUnit(realHeight));
    }

    Ui(Paint paint, int realWidth, int realHeight, int realMouseX, int realMouseY, float unit) {
        this.paint = paint;
        this.k = Math.max(0.5f, unit);
        this.ts = Math.max(1, Math.round(this.k * 1.6f));
        this.width = (float)realWidth / this.k;
        this.height = (float)realHeight / this.k;
        this.mouseX = (float)realMouseX / this.k;
        this.mouseY = (float)realMouseY / this.k;
        Hud hud = HudHooks.started() ? HudHooks.hud() : null;
        this.theme = hud != null ? hud.theme() : Themes.get(Themes.fallbackId());
        this.plus = hud != null && hud.plus();
        this.scale = Math.max(1, paint.guiScale());
        Ui.palette(this.theme);
    }

    private static void palette(Theme theme) {
        int fg = theme.textColor();
        int accent = theme.accentColor();
        BG = theme.backgroundColor();
        SURFACE = theme.surfaceColor();
        RAISED = theme.raisedColor();
        SURFACE_2 = Ui.mix(SURFACE, RAISED, 0.5f);
        INSET = theme.insetColor();
        BORDER_ON_RAISED = Ui.over(theme.edgeColor(), RAISED);
        BORDER_ON_SURFACE = Ui.over(Ui.fade(theme.edgeColor(), 0.5f), SURFACE);
        FG = fg;
        FG_MUTED = Ui.tint(fg, 204);
        FG_SUBTLE = Ui.tint(fg, 168);
        FG_FAINT = Ui.tint(fg, 133);
        BORDER = Ui.tint(fg, 18);
        BORDER_STRONG = Ui.tint(fg, 36);
        SEG = Ui.tint(fg, 10);
        SEG_HOVER = Ui.tint(fg, 20);
        SEG_ON = Ui.tint(fg, 31);
        STRIPES = Ui.tint(fg, 4);
        PLATE_TOP = Ui.tint(fg, 10);
        ACCENT = accent;
        ACCENT_HOVER = theme.accentHoverColor();
        ON_ACCENT = theme.onAccentColor();
        ACCENT_SOFT = Ui.tint(accent, 33);
        ACCENT_EDGE_SOLID = Ui.over(Ui.tint(accent, 96), RAISED);
    }

    private static int tint(int color, int alpha) {
        return color & 0xFFFFFF | alpha << 24;
    }

    static float baseUnit(int realHeight) {
        return Math.max(0.9f, (float)realHeight / 1000.0f);
    }

    int px(float units) {
        return Math.round(units * this.k);
    }

    float units(int pixels) {
        return (float)pixels / this.k;
    }

    boolean over(float x, float y, float w, float h) {
        return this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + h;
    }

    static boolean inside(float px, float py, float x, float y, float w, float h) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }

    private int guiLength(float from, float length) {
        return Math.max(1, Math.round((float)(this.px(from + length) - this.px(from)) / (float)this.scale));
    }

    float gui(float units) {
        return (float)this.px(units) / (float)this.scale;
    }

    void enterGui() {
        this.paint.push();
        this.paint.scale(this.scale);
    }

    void leaveGui() {
        this.paint.pop();
    }

    private void enter(float x, float y) {
        this.paint.push();
        this.paint.translate(this.px(x), this.px(y));
        this.paint.scale(this.scale);
    }

    private void leave() {
        this.paint.pop();
    }

    void rect(float x, float y, float w, float h, int color) {
        if (Ui.alpha(color) == 0) {
            return;
        }
        this.paint.fill(this.px(x), this.px(y), this.px(x + w), this.px(y + h), color);
    }

    void backdrop() {
        this.paint.push();
        this.paint.scale(this.scale);
        this.theme.backdrop(this.paint, (int)Math.ceil(this.width * this.k / (float)this.scale) + 1, (int)Math.ceil(this.height * this.k / (float)this.scale) + 1);
        this.paint.pop();
    }

    void window(float x, float y, float w, float h) {
        this.enter(x, y);
        this.theme.window(this.paint, 0, 0, this.guiLength(x, w), this.guiLength(y, h));
        this.leave();
    }

    void card(float x, float y, float w, float h, boolean hover, boolean active) {
        this.enter(x, y);
        this.theme.card(this.paint, 0, 0, this.guiLength(x, w), this.guiLength(y, h), hover, active);
        this.leave();
    }

    float brand(float x, float middle) {
        float size = this.lineHeight() * 1.4f;
        this.enter(x, middle - size / 2.0f);
        boolean drawn = Brand.draw(this.paint, Brand.status(), 0.0f, 0.0f, size * this.k / (float)this.scale);
        this.leave();
        return drawn ? size + 8.0f : 0.0f;
    }

    private int step(float radius, int left, int top, int right, int bottom) {
        if (radius <= 0.0f) {
            return 0;
        }
        float units = radius < 4.0f ? radius : (float)(this.px(radius) * 2 >= bottom - top || radius < 14.0f ? 5 : 10);
        return Math.max(0, Math.min(this.px(units), Math.min(right - left, bottom - top) / 3));
    }

    private float corner(float radius, int left, int top, int right, int bottom) {
        if (radius <= 0.0f) {
            return 0.0f;
        }
        float shortest = (float)Math.min(right - left, bottom - top) / (float)this.scale;
        float wanted = this.px(radius) * 2 >= bottom - top ? shortest / 2.0f : (radius < 4.0f ? radius * this.k / (float)this.scale : (radius < 10.0f ? 4.0f : 7.0f));
        return Math.min(wanted, shortest / 2.0f);
    }

    void round(float x, float y, float w, float h, float radius, int color) {
        if (Ui.alpha(color) == 0) {
            return;
        }
        int left = this.px(x);
        int top = this.px(y);
        int right = this.px(x + w);
        int bottom = this.px(y + h);
        if (right <= left || bottom <= top) {
            return;
        }
        if (this.theme.roundedCorners()) {
            float s = this.scale;
            this.paint.push();
            this.paint.scale(this.scale);
            Gfx.roundRect(this.paint, (float)left / s, (float)top / s, (float)(right - left) / s, (float)(bottom - top) / s, this.corner(radius, left, top, right, bottom), color);
            this.paint.pop();
            return;
        }
        this.notched(left, top, right, bottom, this.step(radius, left, top, right, bottom), color);
    }

    private void notched(int left, int top, int right, int bottom, int n, int color) {
        if (n <= 0) {
            this.paint.fill(left, top, right, bottom, color);
            return;
        }
        this.paint.fill(left + n, top, right - n, bottom, color);
        this.paint.fill(left, top + n, left + n, bottom - n, color);
        this.paint.fill(right - n, top + n, right, bottom - n, color);
    }

    private Object handle(String name) {
        Object known = HANDLES.get(name);
        if (known == null) {
            known = this.paint.texture("textures/gui/wardrobe/" + name + ".png");
            HANDLES.put(name, known);
        }
        return known;
    }

    void roundBordered(float x, float y, float w, float h, float radius, int fill, int border, int thickness) {
        this.round(x, y, w, h, radius, border);
        float inset = this.units(thickness);
        this.round(x + inset, y + inset, w - inset * 2.0f, h - inset * 2.0f, radius - inset, fill);
    }

    void ring(float x, float y, float w, float h, float radius, int thickness, int color) {
        int t;
        if (Ui.alpha(color) == 0 || thickness <= 0) {
            return;
        }
        int left = this.px(x);
        int top = this.px(y);
        int right = this.px(x + w);
        int bottom = this.px(y + h);
        if (this.theme.roundedCorners()) {
            float s = this.scale;
            this.paint.push();
            this.paint.scale(this.scale);
            Gfx.outline(this.paint, (float)left / s, (float)top / s, (float)(right - left) / s, (float)(bottom - top) / s, this.corner(radius, left, top, right, bottom), (float)thickness / s, color);
            this.paint.pop();
            return;
        }
        int n = this.step(radius, left, top, right, bottom);
        if (n <= (t = Math.min(thickness, Math.max(1, Math.min(right - left, bottom - top) / 2)))) {
            this.paint.fill(left, top, right, top + t, color);
            this.paint.fill(left, bottom - t, right, bottom, color);
            this.paint.fill(left, top + t, left + t, bottom - t, color);
            this.paint.fill(right - t, top + t, right, bottom - t, color);
            return;
        }
        this.paint.fill(left + n, top, right - n, top + t, color);
        this.paint.fill(left + n, bottom - t, right - n, bottom, color);
        this.paint.fill(left, top + n + t, left + t, bottom - n - t, color);
        this.paint.fill(right - t, top + n + t, right, bottom - n - t, color);
        this.paint.fill(left + n, top + t, left + n + t, top + n, color);
        this.paint.fill(right - n - t, top + t, right - n, top + n, color);
        this.paint.fill(left + n, bottom - n, left + n + t, bottom - t, color);
        this.paint.fill(right - n - t, bottom - n, right - n, bottom - t, color);
        this.paint.fill(left, top + n, left + n + t, top + n + t, color);
        this.paint.fill(right - n - t, top + n, right, top + n + t, color);
        this.paint.fill(left, bottom - n - t, left + n + t, bottom - n, color);
        this.paint.fill(right - n - t, bottom - n - t, right, bottom - n, color);
    }

    static int mix(int from, int to, float t) {
        int a = Math.round((float)Ui.alpha(from) + (float)(Ui.alpha(to) - Ui.alpha(from)) * t);
        int r = Math.round((float)(from >> 16 & 0xFF) + (float)((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * t);
        int g = Math.round((float)(from >> 8 & 0xFF) + (float)((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * t);
        int b = Math.round((float)(from & 0xFF) + (float)((to & 0xFF) - (from & 0xFF)) * t);
        return a << 24 | r << 16 | g << 8 | b;
    }

    static int alpha(int color) {
        return color >>> 24 & 0xFF;
    }

    static int over(int top, int bottom) {
        float a = (float)Ui.alpha(top) / 255.0f;
        return 0xFF000000 | Math.round((float)(top >> 16 & 0xFF) * a + (float)(bottom >> 16 & 0xFF) * (1.0f - a)) << 16 | Math.round((float)(top >> 8 & 0xFF) * a + (float)(bottom >> 8 & 0xFF) * (1.0f - a)) << 8 | Math.round((float)(top & 0xFF) * a + (float)(bottom & 0xFF) * (1.0f - a));
    }

    static int fade(int color, float factor) {
        return color & 0xFFFFFF | Math.round((float)Ui.alpha(color) * factor) << 24;
    }

    private float typeSize(int fontPixels) {
        return (float)fontPixels * 7.5f / (float)this.scale;
    }

    private float measured(String text, int fontPixels, boolean bold) {
        if (text == null || text.isEmpty()) {
            return 0.0f;
        }
        String key = this.theme.id() + "|" + String.valueOf((Object)Type.family()) + "|" + fontPixels + "|" + this.scale + (bold ? "|b|" : "|r|") + text;
        Float known = WIDTHS.get(key);
        if (known != null) {
            return known.floatValue();
        }
        float pixels = this.theme.labelWidth(this.paint, text, this.typeSize(fontPixels), bold) * (float)this.scale;
        if (WIDTHS.size() >= 4096) {
            WIDTHS.clear();
        }
        WIDTHS.put(key, Float.valueOf(pixels));
        return pixels;
    }

    private void label(String text, float x, float top, int color, int fontPixels, boolean bold) {
        if (text == null || text.isEmpty() || Ui.alpha(color) == 0) {
            return;
        }
        this.enter(x, top);
        this.theme.label(this.paint, text, 0.0f, 0.0f, this.typeSize(fontPixels), bold, color);
        this.leave();
    }

    float textWidth(String text) {
        return this.textWidth(text, false);
    }

    float textWidth(String text, boolean bold) {
        return this.measured(text, this.ts, bold) / this.k;
    }

    float lineHeight() {
        return (float)(9 * this.ts) / this.k;
    }

    float capHeight() {
        return (float)(7 * this.ts) / this.k;
    }

    void textMiddle(String text, float x, float middle, int color, boolean bold) {
        float size = this.typeSize(this.ts);
        float down = Type.figureMiddle(this.paint, bold ? Type.Face.BOLD : Type.Face.REGULAR, size) * (float)this.scale / this.k;
        this.label(text, x, middle - down, color, this.ts, bold);
    }

    void textTop(String text, float x, float top, int color, boolean bold) {
        this.label(text, x, top, color, this.ts, bold);
    }

    float bigTextWidth(String text, boolean bold) {
        return this.measured(text, this.ts + 1, bold) / this.k;
    }

    float bigLineHeight() {
        return (float)(9 * (this.ts + 1)) / this.k;
    }

    void bigTextTop(String text, float x, float top, int color, boolean bold) {
        this.label(text, x, top, color, this.ts + 1, bold);
    }

    String bigTrim(String text, float room, boolean bold) {
        if (this.bigTextWidth(text, bold) <= room) {
            return text;
        }
        String cut = text;
        while (cut.length() > 1 && this.bigTextWidth(cut + "\u2026", bold) > room) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "\u2026";
    }

    String trim(String text, float room) {
        return this.trim(text, room, false);
    }

    String trim(String text, float room, boolean bold) {
        if (this.textWidth(text, bold) <= room) {
            return text;
        }
        String cut = text;
        while (cut.length() > 1 && this.textWidth(cut + "\u2026", bold) > room) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "\u2026";
    }

    List<String> wrap(String text, float room, int most) {
        return this.wrap(text, room, most, false);
    }

    List<String> wrap(String text, float room, int most, boolean big) {
        ArrayList<String> lines = new ArrayList<String>();
        String line = "";
        String[] words = text.split(" ");
        for (int i = 0; i < words.length; ++i) {
            String word;
            block7: {
                String joined;
                block6: {
                    word = words[i];
                    String string = joined = line.isEmpty() ? word : line + " " + word;
                    if (line.isEmpty()) break block6;
                    float f = big ? this.bigTextWidth(joined, false) : this.textWidth(joined);
                    if (!(f <= room)) break block7;
                }
                line = joined;
                continue;
            }
            if (lines.size() == most - 1) {
                StringBuilder rest = new StringBuilder(line);
                for (int j = i; j < words.length; ++j) {
                    rest.append(' ').append(words[j]);
                }
                lines.add(big ? this.bigTrim(rest.toString(), room, false) : this.trim(rest.toString(), room));
                return lines;
            }
            lines.add(big ? this.bigTrim(line, room, false) : this.trim(line, room));
            line = word;
        }
        lines.add(big ? this.bigTrim(line, room, false) : this.trim(line, room));
        return lines;
    }

    void stripes(float x, float y, float w, float h) {
        this.paint.imageTinted(this.handle("stripes"), this.px(x), this.px(y), this.px(x + w) - this.px(x), this.px(y + h) - this.px(y), STRIPES);
    }

    void imageEdged(Object texture, float x, float y, float size) {
        int left = this.px(x);
        int top = this.px(y);
        this.paint.image(texture, left, top, this.px(x + size) - left, this.px(y + size) - top);
    }

    void image(Object texture, float x, float y, float w, float h) {
        int left = this.px(x);
        int top = this.px(y);
        this.paint.image(texture, left, top, this.px(x + w) - left, this.px(y + h) - top);
    }

    void spinner(float middleX, float middleY, float radius) {
        int dots = 8;
        long step = System.currentTimeMillis() / 90L % (long)dots;
        for (int i = 0; i < dots; ++i) {
            double angle = Math.PI * 2 * (double)i / (double)dots;
            float x = middleX + (float)Math.cos(angle) * radius;
            float y = middleY + (float)Math.sin(angle) * radius;
            float fade = (float)(((long)i - step + (long)dots) % (long)dots) / (float)dots;
            this.round(x - 2.0f, y - 2.0f, 4.0f, 4.0f, 2.0f, Ui.fade(FG_SUBTLE, 0.15f + 0.85f * fade));
        }
    }

    void icon(String name, float x, float y, float size) {
        this.paint.image(this.handle(name), this.px(x), this.px(y), this.px(x + size) - this.px(x), this.px(y + size) - this.px(y));
    }

    void ruby(float x, float y, float size) {
        this.icon("ruby", x, y, size);
    }

    float seg(float x, float y, String label, String icon, String count, boolean on) {
        int color;
        float h = 36.0f;
        float w = this.segWidth(label, icon, count);
        boolean hover = this.over(x, y, w, h);
        this.card(x, y, w, h, hover, on);
        float cursor = x + 15.0f;
        int n = color = on || hover ? FG : FG_SUBTLE;
        if (icon != null) {
            this.icon(icon + (on || hover ? "_fg" : "_subtle"), cursor, y + (h - 14.0f) / 2.0f, 14.0f);
            cursor += 21.0f;
        }
        this.textMiddle(label, cursor, y + h / 2.0f, color, false);
        cursor += this.textWidth(label);
        if (count != null) {
            this.textMiddle(count, cursor + 6.0f, y + h / 2.0f, Ui.fade(color, 0.6f), false);
        }
        return w;
    }

    float segWidth(String label, String icon, String count) {
        float w = 15.0f + this.textWidth(label) + 15.0f;
        if (icon != null) {
            w += 21.0f;
        }
        if (count != null) {
            w += 6.0f + this.textWidth(count);
        }
        return w;
    }

    private void button(float x, float y, float w, float h, boolean hover, boolean primary, boolean enabled) {
        this.enter(x, y);
        this.theme.button(this.paint, 0, 0, this.guiLength(x, w), this.guiLength(y, h), "", hover, primary);
        this.leave();
        if (!enabled) {
            this.round(x, y, w, h, 12.0f, Ui.fade(BG, 0.55f));
        }
    }

    boolean primary(float x, float y, float w, float h, String label, boolean enabled) {
        boolean hover = enabled && this.over(x, y, w, h);
        this.button(x, y, w, h, hover, true, enabled);
        int color = enabled ? ON_ACCENT : Ui.fade(ON_ACCENT, 0.6f);
        this.textMiddle(label, x + (w - this.textWidth(label, true)) / 2.0f, y + h / 2.0f, color, true);
        return hover;
    }

    boolean secondary(float x, float y, float w, float h, String label, boolean enabled) {
        boolean hover = enabled && this.over(x, y, w, h);
        this.button(x, y, w, h, hover, false, enabled);
        int color = enabled ? FG : Ui.fade(FG, 0.45f);
        this.textMiddle(label, x + (w - this.textWidth(label, true)) / 2.0f, y + h / 2.0f, color, true);
        return hover;
    }

    boolean ghost(float x, float y, float w, float h, String label) {
        boolean hover = this.over(x, y, w, h);
        if (hover) {
            this.enter(x, y);
            this.theme.tab(this.paint, 0, 0, this.guiLength(x, w), this.guiLength(y, h), "", true, false);
            this.leave();
        }
        this.textMiddle(label, x + (w - this.textWidth(label, true)) / 2.0f, y + h / 2.0f, hover ? FG : FG_MUTED, true);
        return hover;
    }

    float buttonWidth(String label) {
        return 16.0f + this.textWidth(label, true) + 16.0f;
    }

    void input(float x, float y, float w, String value, String placeholder, boolean focused) {
        float h = 40.0f;
        int gw = this.guiLength(x, w);
        int gh = this.guiLength(y, h);
        float room = (float)(gw - 16) - (float)gh / 2.0f;
        this.enter(x, y);
        float size = gh >= 17 ? 9.0f : 7.5f;
        String shown = value;
        while (shown.length() > 1 && this.theme.labelWidth(this.paint, shown, size, false) > room) {
            shown = shown.substring(1);
        }
        String hint = Type.fit(this.paint, placeholder, Type.Face.REGULAR, size, room);
        this.theme.field(this.paint, 0, 0, gw, gh, shown, hint, focused);
        this.leave();
    }

    void caption(String text, float x, float y) {
        this.textTop(text.toUpperCase(Locale.ROOT), x, y, FG_FAINT, false);
    }

    void pixel(String name, float x, float y, float size, int textColor) {
        int cells = PixelArt.size(name);
        if (cells <= 0) {
            return;
        }
        float cell = size / (float)cells;
        int dim = Ui.fade(textColor, 0.55f);
        for (PixelArt.Run run : PixelArt.runs(name)) {
            int color = run.color == 1 ? textColor : (run.color == 2 ? dim : run.color);
            this.paint.fill(this.px(x + (float)run.x * cell), this.px(y + (float)run.y * cell), this.px(x + (float)(run.x + run.width) * cell), this.px(y + (float)(run.y + 1) * cell), color);
        }
    }

    boolean tab(float x, float y, float w, float h, String label, String icon, boolean on) {
        boolean hover;
        boolean bl = hover = !on && this.over(x, y, w, h);
        if (on) {
            this.button(x, y, w, h, false, true, true);
        } else {
            this.card(x, y, w, h, hover, false);
        }
        int color = on ? ON_ACCENT : (hover ? FG : FG_SUBTLE);
        float iconSize = Math.min(32.0f, Math.max(16.0f, h * 0.4f));
        float labelHeight = this.lineHeight();
        float block = iconSize + 4.0f + labelHeight;
        float top = y + (h - block) / 2.0f;
        this.pixel(icon, x + (w - iconSize) / 2.0f, top, iconSize, color);
        String shown = this.trim(label, w - 8.0f, true);
        this.textTop(shown, x + (w - this.textWidth(shown, true)) / 2.0f, top + iconSize + 4.0f, color, true);
        return hover;
    }

    boolean primaryIcon(float x, float y, float w, float h, String label, String icon) {
        boolean hover = this.over(x, y, w, h);
        this.button(x, y, w, h, hover, true, true);
        float iconSize = Math.min(h - 16.0f, 18.0f);
        float content = iconSize + 8.0f + this.textWidth(label, true);
        float cursor = x + (w - content) / 2.0f;
        this.pixel(icon, cursor, y + (h - iconSize) / 2.0f, iconSize, ON_ACCENT);
        this.textMiddle(label, cursor + iconSize + 8.0f, y + h / 2.0f, ON_ACCENT, true);
        return hover;
    }

    float primaryIconWidth(String label) {
        return 44.0f + this.textWidth(label, true) + 18.0f;
    }

    float priceChip(float x, float y, int price) {
        String label = String.valueOf(price);
        float h = 20.0f;
        float w = 20.0f + this.textWidth(label) + 6.0f;
        this.roundBordered(x, y, w, h, h / 2.0f, RAISED, BORDER_ON_RAISED, 1);
        this.ruby(x + 6.0f, y + (h - 11.0f) / 2.0f, 11.0f);
        this.textMiddle(label, x + 6.0f + 11.0f + 3.0f, y + h / 2.0f, FG_MUTED, false);
        return w;
    }

    float plusChip(float x, float y, String label) {
        float h = 20.0f;
        float w = 6.0f + this.textWidth(label) + 6.0f;
        this.roundBordered(x, y, w, h, h / 2.0f, ACCENT_SOFT, ACCENT_EDGE_SOLID, 1);
        this.textMiddle(label, x + 6.0f, y + h / 2.0f, ACCENT, false);
        return w;
    }
}

