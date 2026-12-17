/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.menu;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.platform.Resources;

public final class MenuWordmark {
    public static final int WIDTH = 253;
    public static final int HEIGHT = 44;
    static final int FULL_CELL = 7;
    private static final String PATH = "/assets/millida/textures/gui/menu_logo.png";
    private static final Object MISSING = new Object();
    private static final Map<String, int[]> SIZED = new HashMap<String, int[]>();
    private static Object source;

    private MenuWordmark() {
    }

    public static int width(int cell) {
        return Math.round((float)(253 * cell) / 7.0f);
    }

    public static int height(int cell) {
        return Math.round((float)(44 * cell) / 7.0f);
    }

    private static synchronized BufferedImage source() {
        if (source == null) {
            BufferedImage read;
            try (InputStream in = Resources.open(PATH);){
                read = in == null ? null : ImageIO.read(in);
            }
            catch (Exception unreadable) {
                read = null;
            }
            source = read == null ? MISSING : read;
        }
        return source == MISSING ? null : (BufferedImage)source;
    }

    static int[] resample(BufferedImage image, int width, int height) {
        int sw = image.getWidth();
        int sh = image.getHeight();
        int[] in = image.getRGB(0, 0, sw, sh, null, 0, sw);
        int[] out = new int[width * height];
        for (int y = 0; y < height; ++y) {
            int y0 = y * sh / height;
            int y1 = Math.max(y0 + 1, (y + 1) * sh / height);
            for (int x = 0; x < width; ++x) {
                int x0 = x * sw / width;
                int x1 = Math.max(x0 + 1, (x + 1) * sw / width);
                long a = 0L;
                long r = 0L;
                long g = 0L;
                long b = 0L;
                int n = 0;
                for (int yy = y0; yy < y1; ++yy) {
                    for (int xx = x0; xx < x1; ++xx) {
                        int p = in[yy * sw + xx];
                        int pa = p >>> 24;
                        a += (long)pa;
                        r += (long)(p >> 16 & 0xFF) * (long)pa;
                        g += (long)(p >> 8 & 0xFF) * (long)pa;
                        b += (long)(p & 0xFF) * (long)pa;
                        ++n;
                    }
                }
                if (a == 0L) continue;
                out[y * width + x] = (int)(a / (long)n) << 24 | (int)(r / a) << 16 | (int)(g / a) << 8 | (int)(b / a);
            }
        }
        return out;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean paint(HudCanvas canvas, int x, int y, int cell, float alpha) {
        if (cell < 1 || alpha <= 0.0f) {
            return true;
        }
        int w = MenuWordmark.width(cell);
        int h = MenuWordmark.height(cell);
        int scale = Math.max(1, canvas.guiScale());
        int pw = Math.max(8, w * scale);
        int ph = Math.max(2, h * scale);
        try {
            BufferedImage image = MenuWordmark.source();
            if (image == null) {
                return false;
            }
            int level = Math.round(Math.min(1.0f, alpha) * 255.0f);
            String key = "menu.logo." + pw + "x" + ph + "." + level;
            Class<MenuWordmark> clazz = MenuWordmark.class;
            synchronized (MenuWordmark.class) {
                int[] argb = SIZED.get(key);
                if (argb == null) {
                    argb = MenuWordmark.resample(image, pw, ph);
                    for (int i = 0; i < argb.length; ++i) {
                        int a = (argb[i] >>> 24) * level / 255;
                        argb[i] = a << 24 | argb[i] & 0xFFFFFF;
                    }
                    SIZED.put(key, argb);
                }
                // ** MonitorExit[var14_14] (shouldn't be in output)
                return Gfx.image(canvas, key, argb, pw, ph, x, y, w, h);
            }
        }
        catch (Throwable awtUnavailable) {
            return false;
        }
    }
}

