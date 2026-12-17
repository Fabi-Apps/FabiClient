/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

public final class TextureFrames {
    private static final float SLACK = 0.02f;
    private static final int MOST = 512;

    private TextureFrames() {
    }

    public static float widthShare(int sheetWidth, float modelWidth) {
        if (sheetWidth <= 0 || modelWidth <= 0.0f) {
            return 1.0f;
        }
        float times = (float)sheetWidth / modelWidth;
        if (Math.abs(times - (float)Math.round(times)) < 1.0E-4f) {
            return 1.0f;
        }
        return modelWidth / (float)sheetWidth;
    }

    public static int of(int sheetWidth, int sheetHeight, float modelWidth, float modelHeight) {
        float frameHeight;
        if (sheetWidth <= 0 || sheetHeight <= 0 || modelWidth <= 0.0f || modelHeight <= 0.0f) {
            return 1;
        }
        if (TextureFrames.sameScale(sheetWidth, modelWidth, sheetHeight, modelHeight)) {
            return 1;
        }
        int whole = TextureFrames.wholeHeight(modelHeight);
        if (whole > 0 && sheetHeight % whole == 0) {
            int count = sheetHeight / whole;
            if (count >= 2 && count <= 512) {
                return count;
            }
            if (count == 1) {
                return 1;
            }
        }
        if ((frameHeight = (float)sheetWidth * modelHeight / modelWidth) <= 0.0f) {
            return 1;
        }
        int count = Math.round((float)sheetHeight / frameHeight);
        if (count < 2 || count > 512) {
            return 1;
        }
        if (Math.abs((float)sheetHeight / (float)count - frameHeight) > 0.02f * frameHeight) {
            return 1;
        }
        return count;
    }

    private static int wholeHeight(float modelHeight) {
        int rounded = Math.round(modelHeight);
        return rounded > 0 && Math.abs(modelHeight - (float)rounded) < 0.001f ? rounded : 0;
    }

    private static boolean sameScale(int sheetWidth, float modelWidth, int sheetHeight, float modelHeight) {
        int width = TextureFrames.wholeHeight(modelWidth);
        int height = TextureFrames.wholeHeight(modelHeight);
        if (width <= 0 || height <= 0 || sheetWidth % width != 0 || sheetHeight % height != 0) {
            return false;
        }
        int across = sheetWidth / width;
        return across >= 2 && across == sheetHeight / height;
    }
}

