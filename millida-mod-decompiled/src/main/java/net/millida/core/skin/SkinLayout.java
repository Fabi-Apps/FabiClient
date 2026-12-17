/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import net.millida.core.skin.PngImage;
import net.millida.core.skin.TextureFetcher;

public enum SkinLayout {
    SQUARE,
    LEGACY;

    private static final int BASE = 64;
    private static final int OPAQUE = -16777216;
    private static final int[][] BODY_AREAS;
    private static final int[][] MIRRORED_LIMBS;

    public static SkinLayout forGame(String version) {
        int end;
        if (version == null || !version.startsWith("1.")) {
            return SQUARE;
        }
        for (end = 2; end < version.length() && Character.isDigit(version.charAt(end)); ++end) {
        }
        if (end == 2) {
            return SQUARE;
        }
        return Integer.parseInt(version.substring(2, end)) < 8 ? LEGACY : SQUARE;
    }

    public byte[] fit(byte[] png) {
        int[] size = TextureFetcher.sizeOfPng(png);
        if (size == null || !SkinLayout.isSkin(size[0], size[1])) {
            return png;
        }
        PngImage image = PngImage.read(png);
        if (image == null) {
            return png;
        }
        PngImage fitted = this.fit(image);
        if (fitted == image) {
            return png;
        }
        byte[] out = fitted.toPng();
        return out == null ? png : out;
    }

    public PngImage fit(PngImage image) {
        if (!SkinLayout.isSkin(image.width(), image.height())) {
            return image;
        }
        if (this.reshapes(image.width(), image.height())) {
            return this == SQUARE ? SkinLayout.square(image) : SkinLayout.solidBody(SkinLayout.topHalf(image));
        }
        return SkinLayout.solidBody(image);
    }

    boolean reshapes(int width, int height) {
        if (width <= 0 || width % 64 != 0) {
            return false;
        }
        return this == SQUARE ? width == height * 2 : width == height;
    }

    private static boolean isSkin(int width, int height) {
        return width > 0 && width % 64 == 0 && (width == height || width == height * 2);
    }

    private static PngImage solidBody(PngImage skin) {
        int width = skin.width();
        int height = skin.height();
        int scale = width / 64;
        if (SkinLayout.isSolid(skin.pixels(), width, height, scale)) {
            return skin;
        }
        int[] out = (int[])skin.pixels().clone();
        for (int[] area : BODY_AREAS) {
            SkinLayout.setOpaque(out, width, area[0] * scale, area[1] * scale, area[2] * scale, Math.min(area[3] * scale, height));
        }
        return new PngImage(width, height, out);
    }

    private static boolean isSolid(int[] pixels, int width, int height, int scale) {
        for (int[] area : BODY_AREAS) {
            int bottom = Math.min(area[3] * scale, height);
            for (int y = area[1] * scale; y < bottom; ++y) {
                for (int x = area[0] * scale; x < area[2] * scale; ++x) {
                    if ((pixels[y * width + x] & 0xFF000000) == -16777216) continue;
                    return false;
                }
            }
        }
        return true;
    }

    private static PngImage square(PngImage legacy) {
        int size = legacy.width();
        int scale = size / 64;
        int[] out = new int[size * size];
        System.arraycopy(legacy.pixels(), 0, out, 0, size * legacy.height());
        for (int[] limb : MIRRORED_LIMBS) {
            SkinLayout.copyMirrored(out, size, limb[0] * scale, limb[1] * scale, limb[2] * scale, limb[3] * scale, limb[4] * scale, limb[5] * scale);
        }
        SkinLayout.clearWhenFullyOpaque(out, size, 32 * scale, 0, 64 * scale, 32 * scale);
        for (int[] area : BODY_AREAS) {
            SkinLayout.setOpaque(out, size, area[0] * scale, area[1] * scale, area[2] * scale, area[3] * scale);
        }
        return new PngImage(size, size, out);
    }

    private static PngImage topHalf(PngImage square) {
        int width = square.width();
        int height = width / 2;
        int[] out = new int[width * height];
        System.arraycopy(square.pixels(), 0, out, 0, width * height);
        return new PngImage(width, height, out);
    }

    private static void copyMirrored(int[] pixels, int stride, int x, int y, int dx, int dy, int w, int h) {
        for (int row = 0; row < h; ++row) {
            for (int col = 0; col < w; ++col) {
                int source = (y + row) * stride + x + col;
                int target = (y + dy + row) * stride + x + dx + (w - 1 - col);
                pixels[target] = pixels[source];
            }
        }
    }

    private static void setOpaque(int[] pixels, int stride, int x0, int y0, int x1, int y1) {
        for (int y = y0; y < y1; ++y) {
            for (int x = x0; x < x1; ++x) {
                int n = y * stride + x;
                pixels[n] = pixels[n] | 0xFF000000;
            }
        }
    }

    private static void clearWhenFullyOpaque(int[] pixels, int stride, int x0, int y0, int x1, int y1) {
        int x;
        int y;
        for (y = y0; y < y1; ++y) {
            for (x = x0; x < x1; ++x) {
                if (pixels[y * stride + x] >>> 24 >= 128) continue;
                return;
            }
        }
        for (y = y0; y < y1; ++y) {
            for (x = x0; x < x1; ++x) {
                int n = y * stride + x;
                pixels[n] = pixels[n] & 0xFFFFFF;
            }
        }
    }

    static {
        BODY_AREAS = new int[][]{{0, 0, 32, 16}, {0, 16, 64, 32}, {16, 48, 48, 64}};
        MIRRORED_LIMBS = new int[][]{{4, 16, 16, 32, 4, 4}, {8, 16, 16, 32, 4, 4}, {0, 20, 24, 32, 4, 12}, {4, 20, 16, 32, 4, 12}, {8, 20, 8, 32, 4, 12}, {12, 20, 16, 32, 4, 12}, {44, 16, -8, 32, 4, 4}, {48, 16, -8, 32, 4, 4}, {40, 20, 0, 32, 4, 12}, {44, 20, -8, 32, 4, 12}, {48, 20, -16, 32, 4, 12}, {52, 20, -8, 32, 4, 12}};
    }
}

