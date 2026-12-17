/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.font;

import java.awt.Font;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.millida.core.font.FontPack;
import net.millida.core.font.GameFont;
import net.millida.core.font.GlyphRaster;
import net.millida.core.font.GlyphShelf;
import net.millida.core.font.GlyphSurface;
import net.millida.core.font.TextCodes;

public final class GlyphText {
    static final int PAGE = 512;
    static final float STRIKE_TOP = 3.0f;
    static final float UNDERLINE_TOP = 8.0f;
    static final float LINE = 1.0f;
    static final float ITALIC_TOP = 1.0f;
    static final float ITALIC_LEAN = 0.25f;
    private static final String SCRAMBLE = "!\"#$%&'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_`abcdefghijklmnopqrstuvwxyz{|}~\u0410\u0411\u0412\u0413\u0414\u0415\u0416\u0417\u0418\u0419\u041a\u041b\u041c\u041d\u041e\u041f\u0420\u0421\u0422\u0423\u0424\u0425\u0426\u0427\u0428\u0429\u042a\u042b\u042c\u042d\u042e\u042f\u0430\u0431\u0432\u0433\u0434\u0435\u0436\u0437\u0438\u0439\u043a\u043b\u043c\u043d\u043e\u043f\u0440\u0441\u0442\u0443\u0444\u0445\u0446\u0447\u0448\u0449\u044a\u044b\u044c\u044d\u044e\u044f";
    private static final Glyph FALLBACK = new Glyph(true, 0, -1, 0, 0, 0, 0, 0.0f, 0.0f, 0.0f, 0.0f, null);
    private final GlyphSurface surface;
    private final Font sized;
    private final int scale;
    private final int oversample;
    private final float offset;
    private final Glyph[] glyphs = new Glyph[65536];
    private final GlyphShelf shelf = new GlyphShelf(512);
    private final List<Object> pages = new ArrayList<Object>();
    private final List<Glyph> pending = new ArrayList<Glyph>();
    private final Random random = new Random();
    private Map<Integer, List<Glyph>> scramble;
    private boolean broken;

    GlyphText(Font font, int guiScale, GlyphSurface surface) {
        this.surface = surface;
        this.scale = Math.max(1, guiScale);
        this.oversample = FontPack.oversampleFor(this.scale);
        this.sized = font.deriveFont((float)(9 * this.oversample));
        this.offset = (float)Math.max(1, Math.round((float)this.scale / 2.0f)) / (float)this.scale;
    }

    public static GlyphText create(GameFont font, int guiScale, GlyphSurface surface) {
        try {
            Font base = GlyphRaster.load(font.file);
            return base == null ? null : new GlyphText(base, guiScale, surface);
        }
        catch (Throwable unreadable) {
            return null;
        }
    }

    public synchronized boolean broken() {
        return this.broken;
    }

    public synchronized void release() {
        for (Object page : this.pages) {
            if (page == null) continue;
            this.surface.deletePage(page);
        }
        this.pages.clear();
    }

    public synchronized int charWidth(char c) {
        if (c == '\u00a7') {
            return -1;
        }
        Glyph glyph = this.glyph(c);
        return glyph.fallback ? this.surface.fallbackWidth(c) : glyph.advance;
    }

    public synchronized int width(String text) {
        if (text == null) {
            return 0;
        }
        int total = 0;
        boolean bold = false;
        int length = text.length();
        for (int i = 0; i < length; ++i) {
            char c = text.charAt(i);
            if (c == '\u00a7') {
                int code;
                if (i + 1 >= length) continue;
                if (TextCodes.colour(code = TextCodes.code(text.charAt(++i))) || code == 21) {
                    bold = false;
                    continue;
                }
                if (code != 17) continue;
                bold = true;
                continue;
            }
            int width = Math.max(0, this.charWidth(c));
            total += bold && width > 0 ? width + 1 : width;
        }
        return total;
    }

    public synchronized int draw(String text, float x, float y, int color, boolean shadow) {
        if (text == null) {
            return 0;
        }
        this.prepare(text);
        int argb = TextCodes.opaque(color);
        int end = 0;
        if (shadow) {
            end = this.pass(text, x + this.offset, y + this.offset, TextCodes.shadow(argb), true, false);
        }
        return Math.max(end, this.pass(text, x, y, argb, false, shadow));
    }

    private void prepare(String text) {
        int length = text.length();
        for (int i = 0; i < length; ++i) {
            char c = text.charAt(i);
            if (c != '\u00a7') {
                this.glyph(c);
                continue;
            }
            if (i + 1 >= length || TextCodes.code(text.charAt(++i)) != 16) continue;
            this.scrambleTable();
        }
        this.upload();
    }

    private int pass(String text, float x, float y, int argb, boolean shadowPass, boolean dropShadow) {
        int alpha = argb & 0xFF000000;
        int colour = argb;
        boolean obfuscated = false;
        boolean bold = false;
        boolean strikethrough = false;
        boolean underline = false;
        boolean italic = false;
        float pen = x;
        boolean open = false;
        StringBuilder run = new StringBuilder();
        float runX = 0.0f;
        String runStyle = "";
        int length = text.length();
        for (int i = 0; i < length; ++i) {
            int width;
            char c = text.charAt(i);
            if (c == '\u00a7') {
                int code;
                if (i + 1 >= length) continue;
                open = this.flush(run, runStyle, runX, y, colour, dropShadow, open);
                if (TextCodes.colour(code = TextCodes.code(text.charAt(++i)))) {
                    italic = false;
                    underline = false;
                    strikethrough = false;
                    bold = false;
                    obfuscated = false;
                    colour = alpha | TextCodes.rgb(code, shadowPass);
                    continue;
                }
                if (code == 16) {
                    obfuscated = true;
                    continue;
                }
                if (code == 17) {
                    bold = true;
                    continue;
                }
                if (code == 18) {
                    strikethrough = true;
                    continue;
                }
                if (code == 19) {
                    underline = true;
                    continue;
                }
                if (code == 20) {
                    italic = true;
                    continue;
                }
                italic = false;
                underline = false;
                strikethrough = false;
                bold = false;
                obfuscated = false;
                colour = argb;
                continue;
            }
            Glyph glyph = this.glyph(c);
            if (glyph.fallback) {
                width = this.surface.fallbackWidth(c);
                if (!shadowPass) {
                    if (run.length() == 0) {
                        runX = pen;
                        runStyle = TextCodes.styles(obfuscated, bold, strikethrough, underline, italic);
                    }
                    run.append(c);
                }
                pen += bold && width > 0 ? (float)(width + 1) : (float)width;
                continue;
            }
            open = this.flush(run, runStyle, runX, y, colour, dropShadow, open);
            if (obfuscated) {
                glyph = this.scrambled(glyph);
            }
            if (!open) {
                this.surface.begin();
                open = true;
            }
            if (glyph.page >= 0) {
                this.quad(glyph, pen, y, italic, colour);
                if (bold) {
                    this.quad(glyph, pen + this.offset, y, italic, colour);
                }
            }
            int n = width = bold ? glyph.advance + 1 : glyph.advance;
            if (strikethrough) {
                this.surface.rect(pen, y + 3.0f, pen + (float)width, y + 3.0f + 1.0f, colour);
            }
            if (underline) {
                this.surface.rect(pen - 1.0f, y + 8.0f, pen + (float)width, y + 8.0f + 1.0f, colour);
            }
            pen += (float)width;
        }
        if (open = this.flush(run, runStyle, runX, y, colour, dropShadow, open)) {
            this.surface.end();
        }
        return (int)pen;
    }

    private boolean flush(StringBuilder run, String style, float x, float y, int colour, boolean shadow, boolean open) {
        if (run.length() == 0) {
            return open;
        }
        if (open) {
            this.surface.end();
        }
        this.surface.fallback(style + run, x, y, colour, shadow);
        run.setLength(0);
        return false;
    }

    private void quad(Glyph glyph, float pen, float y, boolean italic, int colour) {
        Object page = this.pages.get(glyph.page);
        if (page == null) {
            return;
        }
        float topShift = italic ? 1.0f - 0.25f * glyph.top : 0.0f;
        float bottomShift = italic ? 1.0f - 0.25f * glyph.bottom : 0.0f;
        this.surface.glyph(page, pen + glyph.left, y + glyph.top, pen + glyph.right, y + glyph.bottom, topShift, bottomShift, (float)glyph.x / 512.0f, (float)glyph.y / 512.0f, (float)(glyph.x + glyph.width) / 512.0f, (float)(glyph.y + glyph.height) / 512.0f, colour);
    }

    Glyph glyph(char c) {
        Glyph known = this.glyphs[c];
        if (known == null) {
            this.glyphs[c] = known = this.make(c);
        }
        return known;
    }

    private Glyph make(char c) {
        GlyphRaster.Glyph raster;
        if (c < ' ' || Character.isSurrogate(c)) {
            return FALLBACK;
        }
        try {
            raster = GlyphRaster.rasterise(this.sized, c);
        }
        catch (Throwable awtUnavailable) {
            return FALLBACK;
        }
        if (raster == null) {
            return FALLBACK;
        }
        float real = raster.advance / (float)this.oversample;
        if (raster.argb == null) {
            return Glyph.blank(Math.max(0, Math.round(real)));
        }
        int advance = Math.max(1, Math.round(real));
        int[] spot = this.shelf.place(raster.width, raster.height);
        if (spot == null) {
            return FALLBACK;
        }
        float left = this.snap((float)raster.left / (float)this.oversample + ((float)advance - real) / 2.0f);
        float top = this.snap(7.0f + (float)raster.top / (float)this.oversample);
        Glyph made = new Glyph(false, advance, spot[0], spot[1], spot[2], raster.width, raster.height, left, top, left + (float)raster.width / (float)this.oversample, top + (float)raster.height / (float)this.oversample, raster.argb);
        this.pending.add(made);
        return made;
    }

    private float snap(float value) {
        return (float)Math.round(value * (float)this.scale) / (float)this.scale;
    }

    private void upload() {
        if (this.pending.isEmpty()) {
            return;
        }
        for (Glyph glyph : this.pending) {
            Object page;
            while (this.pages.size() <= glyph.page) {
                Object object = page = this.broken ? null : this.surface.createPage(512);
                if (page == null) {
                    this.broken = true;
                }
                this.pages.add(page);
            }
            page = this.pages.get(glyph.page);
            if (page != null) {
                this.surface.upload(page, glyph.x, glyph.y, glyph.width, glyph.height, glyph.argb);
            }
            glyph.argb = null;
        }
        this.pending.clear();
    }

    private void scrambleTable() {
        if (this.scramble != null) {
            return;
        }
        this.scramble = new HashMap<Integer, List<Glyph>>();
        for (int i = 0; i < SCRAMBLE.length(); ++i) {
            Glyph glyph = this.glyph(SCRAMBLE.charAt(i));
            if (glyph.fallback || glyph.page < 0) continue;
            List<Glyph> same = this.scramble.get(glyph.advance);
            if (same == null) {
                same = new ArrayList<Glyph>();
                this.scramble.put(glyph.advance, same);
            }
            same.add(glyph);
        }
    }

    private Glyph scrambled(Glyph glyph) {
        List<Glyph> same = this.scramble == null ? null : this.scramble.get(glyph.advance);
        return same == null || same.isEmpty() ? glyph : same.get(this.random.nextInt(same.size()));
    }

    static final class Glyph {
        final boolean fallback;
        final int advance;
        final int page;
        final int x;
        final int y;
        final int width;
        final int height;
        final float left;
        final float top;
        final float right;
        final float bottom;
        int[] argb;

        Glyph(boolean fallback, int advance, int page, int x, int y, int width, int height, float left, float top, float right, float bottom, int[] argb) {
            this.fallback = fallback;
            this.advance = advance;
            this.page = page;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
            this.left = left;
            this.top = top;
            this.right = right;
            this.bottom = bottom;
            this.argb = argb;
        }

        static Glyph blank(int advance) {
            return new Glyph(false, advance, -1, 0, 0, 0, 0, 0.0f, 0.0f, 0.0f, 0.0f, null);
        }
    }
}

