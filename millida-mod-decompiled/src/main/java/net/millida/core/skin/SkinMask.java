/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import java.util.EnumSet;
import net.millida.core.skin.SkinPart;

public final class SkinMask {
    public static final int MASK_SIZE = 64;
    public static final int DARK = 128;
    public static final float FULLY = 0.95f;
    public static final float MOSTLY = 0.6f;

    private SkinMask() {
    }

    public static void apply(int[] skin, int skinWidth, int skinHeight, int[] mask, int maskWidth, int maskHeight) {
        if (skin == null || mask == null || skinWidth <= 0 || skinHeight <= 0 || maskWidth <= 0 || maskHeight <= 0) {
            return;
        }
        if (skin.length < skinWidth * skinHeight || mask.length < maskWidth * maskHeight) {
            return;
        }
        int layoutHeight = skinWidth == skinHeight * 2 ? skinHeight * 2 : skinHeight;
        for (int y = 0; y < skinHeight; ++y) {
            int maskY = y * maskHeight / layoutHeight;
            for (int x = 0; x < skinWidth; ++x) {
                int maskX = x * maskWidth / skinWidth;
                if (!SkinMask.covered(mask[maskY * maskWidth + maskX])) continue;
                skin[y * skinWidth + x] = 0;
            }
        }
    }

    public static boolean covered(int argb) {
        int alpha = argb >>> 24 & 0xFF;
        if (alpha == 0) {
            return false;
        }
        int red = argb >>> 16 & 0xFF;
        int green = argb >>> 8 & 0xFF;
        int blue = argb & 0xFF;
        return red < 128 && green < 128 && blue < 128;
    }

    private static boolean secondLayer(SkinPart part) {
        return part == SkinPart.HAT || part == SkinPart.JACKET || part == SkinPart.RIGHT_SLEEVE || part == SkinPart.LEFT_SLEEVE || part == SkinPart.RIGHT_PANTS || part == SkinPart.LEFT_PANTS;
    }

    public static EnumSet<SkinPart> coveredParts(int[] mask, int width, int height, boolean slim) {
        EnumSet<SkinPart> parts = EnumSet.noneOf(SkinPart.class);
        if (mask == null || width <= 0 || height <= 0 || mask.length < width * height) {
            return parts;
        }
        for (SkinPart part : SkinPart.values()) {
            float enough;
            int seen = 0;
            int hidden = 0;
            for (int[] rect : part.rects(slim)) {
                for (int y = rect[1]; y < rect[3]; ++y) {
                    int maskY = y * height / 64;
                    for (int x = rect[0]; x < rect[2]; ++x) {
                        int maskX = x * width / 64;
                        ++seen;
                        if (!SkinMask.covered(mask[maskY * width + maskX])) continue;
                        ++hidden;
                    }
                }
            }
            float f = enough = SkinMask.secondLayer(part) ? 0.6f : 0.95f;
            if (seen <= 0 || !((float)hidden >= (float)seen * enough)) continue;
            parts.add(part);
        }
        return parts;
    }

    public static boolean hidesAnything(int[] mask) {
        if (mask == null) {
            return false;
        }
        for (int pixel : mask) {
            if (!SkinMask.covered(pixel)) continue;
            return true;
        }
        return false;
    }
}

