/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.font;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.millida.core.font.GameFont;
import net.millida.core.platform.Resources;

public final class GlyphRaster {
    public static final String FONT_ROOT = "/assets/millida/font/";
    static final int PAD = 1;
    private static final Map<String, Font> FONTS = new HashMap<String, Font>();
    private static Boolean works;

    private GlyphRaster() {
    }

    public static synchronized Font load(String file) throws IOException, FontFormatException {
        Font known = FONTS.get(file);
        if (known != null) {
            return known;
        }
        try (InputStream in = Resources.open(FONT_ROOT + file);){
            if (in == null) {
                Font font = null;
                return font;
            }
            Font made = Font.createFont(0, in);
            FONTS.put(file, made);
            Font font = made;
            return font;
        }
    }

    public static void hints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }

    public static synchronized boolean works() {
        if (works == null) {
            boolean result;
            try {
                Font font = GlyphRaster.load(GameFont.GEIST.file);
                result = font != null && GlyphRaster.rasterise(font.deriveFont(18.0f), 'A') != null;
            }
            catch (Throwable unavailable) {
                result = false;
            }
            works = result;
        }
        return works;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Glyph rasterise(Font sized, char c) {
        if (!sized.canDisplay(c)) {
            return null;
        }
        FontRenderContext context = new FontRenderContext(null, true, true);
        GlyphVector vector = sized.createGlyphVector(context, new char[]{c});
        float advance = vector.getGlyphMetrics(0).getAdvanceX();
        Rectangle bounds = vector.getGlyphPixelBounds(0, context, 0.0f, 0.0f);
        if (bounds.width <= 0 || bounds.height <= 0) {
            return new Glyph(null, 0, 0, 0, 0, advance);
        }
        int width = bounds.width + 2;
        int height = bounds.height + 2;
        BufferedImage image = new BufferedImage(width, height, 2);
        Graphics2D g = image.createGraphics();
        try {
            GlyphRaster.hints(g);
            g.setColor(Color.WHITE);
            g.drawGlyphVector(vector, 1 - bounds.x, 1 - bounds.y);
        }
        finally {
            g.dispose();
        }
        int[] argb = image.getRGB(0, 0, width, height, null, 0, width);
        return new Glyph(argb, width, height, bounds.x - 1, bounds.y - 1, advance);
    }

    public static final class Glyph {
        public final int[] argb;
        public final int width;
        public final int height;
        public final int left;
        public final int top;
        public final float advance;

        Glyph(int[] argb, int width, int height, int left, int top, float advance) {
            this.argb = argb;
            this.width = width;
            this.height = height;
            this.left = left;
            this.top = top;
            this.advance = advance;
        }
    }
}

