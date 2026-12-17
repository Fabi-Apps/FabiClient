/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.gfx;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import net.millida.core.font.GlyphRaster;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Atlas;
import net.millida.core.hud.gfx.Gfx;

public final class Type {
    private static volatile Family family = Family.GEIST;
    private static final int MAX_PIXELS = 96;
    private static final GlyphTable GLYPHS = new GlyphTable();
    private static final Map<String, Float> MIDDLES = new HashMap<String, Float>();
    private static boolean broken;
    static final float FIT_SLACK = 0.01f;

    public static void family(Family value) {
        if (value != null) {
            family = value;
        }
    }

    public static Family family() {
        return family;
    }

    private Type() {
    }

    private static synchronized Font font(Face face) {
        String file = family.file(face);
        if (broken || file == null) {
            return null;
        }
        try {
            return GlyphRaster.load(file);
        }
        catch (Throwable unreadable) {
            broken = true;
            return null;
        }
    }

    static int pixels(HudCanvas canvas, float size) {
        return Math.max(4, Math.min(96, Math.round(size * (float)Math.max(1, canvas.guiScale()))));
    }

    private static synchronized Glyph glyph(HudCanvas canvas, Face face, int pixels, int codePoint) {
        Family current = family;
        long id = (long)current.ordinal() << 48 | (long)face.ordinal() << 40 | (long)pixels << 24 | (long)codePoint & 0xFFFFFFL;
        Glyph known = GLYPHS.get(id);
        if (known != null) {
            return known.texture == null && known.slot == null && known.advance < 0.0f ? null : known;
        }
        String key = "g" + current.file(face) + "." + pixels + "." + codePoint;
        Glyph made = Type.rasterise(canvas, face, pixels, codePoint, key);
        GLYPHS.put(id, made == null ? new Glyph(null, 0, 0, -1.0f, 0) : made);
        return made;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static Glyph rasterise(HudCanvas canvas, Face face, int pixels, int codePoint, String key) {
        Font base = Type.font(face);
        if (base == null) {
            return null;
        }
        if (!Character.isWhitespace(codePoint) && !base.canDisplay(codePoint)) {
            return null;
        }
        try {
            Atlas.Slot slot;
            Font sized = base.deriveFont((float)pixels);
            BufferedImage probe = new BufferedImage(1, 1, 2);
            Graphics2D measure = probe.createGraphics();
            Type.hints(measure);
            measure.setFont(sized);
            FontMetrics metrics = measure.getFontMetrics();
            String text = new String(Character.toChars(codePoint));
            float advance = (float)sized.getStringBounds(text, measure.getFontRenderContext()).getWidth();
            int ascent = metrics.getAscent();
            int height = ascent + metrics.getDescent();
            measure.dispose();
            int pad = Math.max(1, pixels / 8);
            int width = (int)Math.ceil(advance) + pad * 2;
            if (width <= 0 || height <= 0) {
                return null;
            }
            if (Character.isWhitespace(codePoint)) {
                return new Glyph(null, width, height, advance, pad);
            }
            BufferedImage image = new BufferedImage(width, height, 2);
            Graphics2D g = image.createGraphics();
            Type.hints(g);
            g.setFont(sized);
            g.setColor(Color.WHITE);
            g.drawString(text, (float)pad, (float)ascent);
            g.dispose();
            int[] argb = image.getRGB(0, 0, width, height, null, 0, width);
            if (Atlas.supported(canvas) && (slot = Atlas.place(canvas, family.file(face) + "." + pixels, width, height, argb)) != null) {
                Glyph packed = new Glyph(null, width, height, advance, pad);
                packed.slot = slot;
                return packed;
            }
            final int[] pixelsOut = argb;
            Object texture = Gfx.texture(canvas, key, width, height, new Gfx.Source(){

                @Override
                public int[] pixels() {
                    return pixelsOut;
                }
            });
            if (texture == null) {
                return null;
            }
            return new Glyph(texture, width, height, advance, pad);
        }
        catch (Throwable awtUnavailable) {
            Class<Type> clazz = Type.class;
            synchronized (Type.class) {
                broken = true;
                // ** MonitorExit[var7_9] (shouldn't be in output)
                return null;
            }
        }
    }

    private static void hints(Graphics2D g) {
        GlyphRaster.hints(g);
    }

    public static boolean smooth(HudCanvas canvas) {
        return Type.glyph(canvas, Face.REGULAR, Type.pixels(canvas, 8.0f), 65) != null;
    }

    public static float width(HudCanvas canvas, String text, Face face, float size) {
        if (text == null || text.isEmpty()) {
            return 0.0f;
        }
        int scale = Math.max(1, canvas.guiScale());
        int px = Type.pixels(canvas, size);
        float total = 0.0f;
        int i = 0;
        while (i < text.length()) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            Glyph glyph = Type.glyph(canvas, face, px, cp);
            if (glyph == null) {
                return Type.fallbackWidth(canvas, text, size);
            }
            total += glyph.advance;
        }
        return total / (float)scale;
    }

    static float fallbackWidth(HudCanvas canvas, String text, float size) {
        return (float)canvas.textWidth(text) * Type.fallbackScale(size);
    }

    static float fallbackScale(float size) {
        return size / 8.0f;
    }

    public static float draw(HudCanvas canvas, String text, float x, float y, Face face, float size, int argb) {
        int cp;
        int cp2;
        argb = Gfx.fade(argb);
        if (text == null || text.isEmpty() || argb >>> 24 == 0) {
            return 0.0f;
        }
        int scale = Math.max(1, canvas.guiScale());
        int px = Type.pixels(canvas, size);
        for (int i = 0; i < text.length(); i += Character.charCount(cp2)) {
            cp2 = text.codePointAt(i);
            if (Type.glyph(canvas, face, px, cp2) != null || Character.isWhitespace(cp2)) continue;
            return Type.fallback(canvas, text, x, y, size, argb);
        }
        Atlas.flush(canvas);
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(1.0f / (float)scale);
        float pen = 0.0f;
        for (int i = 0; i < text.length(); i += Character.charCount(cp)) {
            cp = text.codePointAt(i);
            Glyph glyph = Type.glyph(canvas, face, px, cp);
            if (glyph == null) continue;
            Type.paint(canvas, glyph, Math.round(pen) - glyph.originX, 0, argb);
            pen += glyph.advance;
        }
        canvas.pop();
        return pen / (float)scale;
    }

    private static float fallback(HudCanvas canvas, String text, float x, float y, float size, int argb) {
        float factor = Type.fallbackScale(size);
        canvas.push();
        canvas.translate(x, y + size * 0.1f);
        canvas.scale(factor);
        canvas.text(text, 0, 0, argb);
        canvas.pop();
        return (float)canvas.textWidth(text) * factor;
    }

    private static void paint(HudCanvas canvas, Glyph glyph, int x, int y, int argb) {
        if (glyph.slot != null) {
            canvas.imageRegion(glyph.slot.page.handle, x, y, glyph.width, glyph.height, 512, 512, glyph.slot.u, glyph.slot.v, glyph.width, glyph.height, argb);
        } else if (glyph.texture != null) {
            canvas.image(glyph.texture, x, y, glyph.width, glyph.height, argb);
        }
    }

    public static void icon(HudCanvas canvas, int codePoint, float x, float y, float size, int argb) {
        argb = Gfx.fade(argb);
        int scale = Math.max(1, canvas.guiScale());
        int px = Type.pixels(canvas, size);
        Glyph glyph = Type.glyph(canvas, Face.ICON, px, codePoint);
        if (glyph == null || glyph.texture == null && glyph.slot == null) {
            return;
        }
        Atlas.flush(canvas);
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(1.0f / (float)scale);
        int box = Math.round(size * (float)scale);
        int gx = Math.round(((float)box - glyph.advance) / 2.0f) - glyph.originX;
        int gy = Math.round((float)(box - glyph.height) / 2.0f);
        Type.paint(canvas, glyph, gx, gy, argb);
        canvas.pop();
    }

    public static String fit(HudCanvas canvas, String text, Face face, float size, float width) {
        if (text == null) {
            return "";
        }
        if (Type.width(canvas, text, face, size) <= width + 0.01f) {
            return text;
        }
        String cut = text;
        while (!cut.isEmpty()) {
            StringBuilder stringBuilder = new StringBuilder();
            if (!(Type.width(canvas, stringBuilder.append(cut).append("\u2026").toString(), face, size) > width)) break;
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "\u2026";
    }

    public static synchronized float figureMiddle(HudCanvas canvas, Face face, float size) {
        Font base;
        int px = Type.pixels(canvas, size);
        Font font = base = Type.glyph(canvas, face, px, 48) == null ? null : Type.font(face);
        if (base == null) {
            return size * 0.1f + 3.5f * Type.fallbackScale(size);
        }
        String key = base.getFontName() + "." + px + "." + canvas.guiScale();
        Float known = MIDDLES.get(key);
        if (known != null) {
            return known.floatValue();
        }
        try {
            Font sized = base.deriveFont((float)px);
            BufferedImage probe = new BufferedImage(1, 1, 2);
            Graphics2D measure = probe.createGraphics();
            Type.hints(measure);
            measure.setFont(sized);
            int ascent = measure.getFontMetrics().getAscent();
            Rectangle2D figure = sized.createGlyphVector(measure.getFontRenderContext(), "0").getVisualBounds();
            measure.dispose();
            float middle = (float)((double)ascent + figure.getCenterY()) / (float)Math.max(1, canvas.guiScale());
            MIDDLES.put(key, Float.valueOf(middle));
            return middle;
        }
        catch (Throwable awtUnavailable) {
            return size * 0.1f + 3.5f * Type.fallbackScale(size);
        }
    }

    public static synchronized void forget() {
        GLYPHS.clear();
        Atlas.forget();
    }

    public static enum Family {
        GEIST("geist", "Geist, \u043a\u0430\u043a \u0432 \u043b\u0430\u0443\u043d\u0447\u0435\u0440\u0435", "ui-geist-medium.ttf.bin", "ui-geist-semibold.ttf.bin"),
        INTER("inter", "Inter", "ui-medium.ttf.bin", "ui-semibold.ttf.bin"),
        MINECRAFT("minecraft", "\u0428\u0440\u0438\u0444\u0442 Minecraft", null, null);

        public final String id;
        public final String label;
        final String regular;
        final String bold;

        private Family(String id, String label, String regular, String bold) {
            this.id = id;
            this.label = label;
            this.regular = regular;
            this.bold = bold;
        }

        public static Family of(String id) {
            for (Family each : Family.values()) {
                if (!each.id.equals(id)) continue;
                return each;
            }
            return GEIST;
        }

        String file(Face face) {
            if (face == Face.ICON) {
                return "ui-icons.ttf.bin";
            }
            if (face == Face.BRAND) {
                return "ui-unbounded-medium.ttf.bin";
            }
            return face == Face.BOLD ? this.bold : this.regular;
        }
    }

    public static enum Face {
        REGULAR,
        BOLD,
        ICON,
        BRAND;

    }

    private static final class GlyphTable {
        private long[] keys = new long[512];
        private Glyph[] values = new Glyph[512];
        private int size;

        private GlyphTable() {
        }

        Glyph get(long key) {
            int mask = this.keys.length - 1;
            int at = GlyphTable.slot(key, mask);
            while (this.keys[at] != 0L) {
                if (this.keys[at] == key) {
                    return this.values[at];
                }
                at = at + 1 & mask;
            }
            return null;
        }

        void put(long key, Glyph value) {
            if ((this.size + 1) * 2 > this.keys.length) {
                this.grow();
            }
            int mask = this.keys.length - 1;
            int at = GlyphTable.slot(key, mask);
            while (this.keys[at] != 0L && this.keys[at] != key) {
                at = at + 1 & mask;
            }
            if (this.keys[at] == 0L) {
                ++this.size;
            }
            this.keys[at] = key;
            this.values[at] = value;
        }

        void clear() {
            Arrays.fill(this.keys, 0L);
            Arrays.fill(this.values, null);
            this.size = 0;
        }

        private void grow() {
            long[] oldKeys = this.keys;
            Glyph[] oldValues = this.values;
            this.keys = new long[oldKeys.length * 2];
            this.values = new Glyph[oldKeys.length * 2];
            this.size = 0;
            for (int i = 0; i < oldKeys.length; ++i) {
                if (oldKeys[i] == 0L) continue;
                this.put(oldKeys[i], oldValues[i]);
            }
        }

        private static int slot(long key, int mask) {
            long mixed = key * -7046029254386353131L;
            return (int)(mixed ^ mixed >>> 32) & mask;
        }
    }

    static final class Glyph {
        final Object texture;
        final int width;
        final int height;
        final float advance;
        final int originX;
        Atlas.Slot slot;

        Glyph(Object texture, int width, int height, float advance, int originX) {
            this.texture = texture;
            this.width = width;
            this.height = height;
            this.advance = advance;
            this.originX = originX;
        }
    }
}

