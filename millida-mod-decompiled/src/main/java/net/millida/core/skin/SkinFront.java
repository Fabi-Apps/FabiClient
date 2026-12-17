/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import net.millida.core.skin.PngImage;

public final class SkinFront {
    public static final String SKIN = "#millida-front";
    public static final String CAPE = "#millida-cape";

    private SkinFront() {
    }

    public static boolean wanted(String url) {
        return url != null && (url.endsWith(SKIN) || url.endsWith(CAPE));
    }

    public static String source(String url) {
        if (url == null) {
            return null;
        }
        if (url.endsWith(SKIN)) {
            return url.substring(0, url.length() - SKIN.length());
        }
        if (url.endsWith(CAPE)) {
            return url.substring(0, url.length() - CAPE.length());
        }
        return url;
    }

    public static byte[] render(String url, byte[] png) {
        PngImage image = PngImage.read(png);
        if (image == null) {
            return null;
        }
        PngImage out = url.endsWith(CAPE) ? SkinFront.cape(image) : SkinFront.figure(image, false);
        return out == null ? null : out.toPng();
    }

    public static PngImage figure(PngImage skin, boolean slim) {
        int scale = skin.width() / 64;
        if (scale < 1 || skin.height() != skin.width() && skin.height() * 2 != skin.width()) {
            return null;
        }
        boolean legacy = skin.height() * 2 == skin.width();
        boolean thin = slim || !legacy && SkinFront.transparent(skin, 54 * scale, 20 * scale, scale);
        int arm = thin ? 3 : 4;
        int[] out = new int[512 * scale * scale];
        int width = 16 * scale;
        SkinFront.copy(skin, out, width, 8, 8, 8, 8, 4, 0, scale, false);
        SkinFront.copy(skin, out, width, 20, 20, 8, 12, 4, 8, scale, false);
        SkinFront.copy(skin, out, width, 44, 20, arm, 12, 4 - arm, 8, scale, false);
        SkinFront.copy(skin, out, width, 4, 20, 4, 12, 4, 20, scale, false);
        if (legacy) {
            SkinFront.copy(skin, out, width, 44, 20, arm, 12, 12, 8, scale, true);
            SkinFront.copy(skin, out, width, 4, 20, 4, 12, 8, 20, scale, true);
        } else {
            SkinFront.copy(skin, out, width, 36, 52, arm, 12, 12, 8, scale, false);
            SkinFront.copy(skin, out, width, 20, 52, 4, 12, 8, 20, scale, false);
            SkinFront.copy(skin, out, width, 20, 36, 8, 12, 4, 8, scale, false);
            SkinFront.copy(skin, out, width, 44, 36, arm, 12, 4 - arm, 8, scale, false);
            SkinFront.copy(skin, out, width, 52, 52, arm, 12, 12, 8, scale, false);
            SkinFront.copy(skin, out, width, 4, 36, 4, 12, 4, 20, scale, false);
            SkinFront.copy(skin, out, width, 4, 52, 4, 12, 8, 20, scale, false);
        }
        SkinFront.copy(skin, out, width, 40, 8, 8, 8, 4, 0, scale, false);
        return new PngImage(width, 32 * scale, out);
    }

    public static PngImage cape(PngImage cape) {
        int scale = cape.width() / 64;
        if (scale < 1 || cape.height() < 17 * scale) {
            return null;
        }
        int[] out = new int[160 * scale * scale];
        SkinFront.copy(cape, out, 10 * scale, 1, 1, 10, 16, 0, 0, scale, false);
        return new PngImage(10 * scale, 16 * scale, out);
    }

    private static void copy(PngImage from, int[] to, int toWidth, int fromX, int fromY, int cellsWide, int cellsHigh, int toX, int toY, int scale, boolean mirror) {
        int[] pixels = from.pixels();
        int fromWidth = from.width();
        int toHeight = to.length / toWidth;
        for (int y = 0; y < cellsHigh * scale; ++y) {
            for (int x = 0; x < cellsWide * scale; ++x) {
                int pixel;
                int sx = fromX * scale + (mirror ? cellsWide * scale - 1 - x : x);
                int sy = fromY * scale + y;
                int dx = toX * scale + x;
                int dy = toY * scale + y;
                if (sx >= fromWidth || sy >= from.height() || dx >= toWidth || dy >= toHeight || ((pixel = pixels[sy * fromWidth + sx]) >>> 24 & 0xFF) == 0) continue;
                to[dy * toWidth + dx] = pixel;
            }
        }
    }

    private static boolean transparent(PngImage skin, int x, int y, int scale) {
        int[] pixels = skin.pixels();
        for (int dy = 0; dy < 12 * scale; ++dy) {
            for (int dx = 0; dx < 2 * scale; ++dx) {
                int index = (y + dy) * skin.width() + x + dx;
                if (index >= pixels.length || (pixels[index] >>> 24 & 0xFF) == 0) continue;
                return false;
            }
        }
        return true;
    }
}

