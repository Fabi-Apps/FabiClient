/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.gfx;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.platform.Resources;

public final class Brand {
    private static final Map<Mark, Object> PIXELS = new EnumMap<Mark, Object>(Mark.class);
    private static final Object MISSING = new Object();
    private static volatile Mark status = Mark.MILLIDA;
    private static final Map<String, int[]> SIZED = new HashMap<String, int[]>();

    private Brand() {
    }

    public static Mark of(boolean plus) {
        return plus ? Mark.PLUS : Mark.MILLIDA;
    }

    public static Mark status() {
        return status;
    }

    public static void status(boolean paidPlus, boolean diamond) {
        status = !paidPlus ? Mark.MILLIDA : (diamond ? Mark.DIAMOND : Mark.PLUS);
    }

    private static synchronized BufferedImage source(Mark mark) {
        Object known = PIXELS.get((Object)mark);
        if (known == null) {
            BufferedImage read;
            try (InputStream in = Resources.open(mark.path);){
                read = in == null ? null : ImageIO.read(in);
            }
            catch (Exception unreadable) {
                read = null;
            }
            known = read == null ? MISSING : read;
            PIXELS.put(mark, known);
        }
        return known == MISSING ? null : (BufferedImage)known;
    }

    private static synchronized int[] sized(Mark mark, int pixels) {
        String key = mark.name() + "." + pixels;
        int[] known = SIZED.get(key);
        if (known == null) {
            BufferedImage image = Brand.source(mark);
            if (image == null) {
                return null;
            }
            BufferedImage scaled = new BufferedImage(pixels, pixels, 2);
            Graphics2D g = scaled.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g.drawImage(image.getScaledInstance(pixels, pixels, 16), 0, 0, null);
            g.dispose();
            known = scaled.getRGB(0, 0, pixels, pixels, null, 0, pixels);
            SIZED.put(key, known);
        }
        return known;
    }

    public static boolean draw(HudCanvas canvas, Mark mark, float x, float y, float size) {
        int[] argb;
        int pixels = Math.max(8, Math.min(256, Math.round(size * (float)Math.max(1, canvas.guiScale()))));
        try {
            argb = Brand.sized(mark, pixels);
        }
        catch (Throwable awtUnavailable) {
            return false;
        }
        if (argb == null) {
            return false;
        }
        return Gfx.image(canvas, "brand." + mark.name() + "." + pixels, argb, pixels, pixels, x, y, size, size);
    }

    public static enum Mark {
        MILLIDA("/assets/millida/textures/gui/logo.png", -10566067),
        PLUS("/assets/millida/textures/gui/logo_plus.png", -2051510),
        DIAMOND("/assets/millida/textures/gui/logo_diamond.png", -11289857);

        final String path;
        public final int glow;

        private Mark(String path, int glow) {
            this.path = path;
            this.glow = glow;
        }
    }
}

