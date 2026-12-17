/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

public final class TextureLimits {
    public static final int MAX_WIDTH = 1024;
    public static final int MAX_HEIGHT = 16384;
    public static final int MAX_PIXELS = 0x100000;

    private TextureLimits() {
    }

    public static boolean accepts(int width, int height) {
        return width > 0 && height > 0 && width <= 1024 && height <= 16384 && (long)width * (long)height <= 0x100000L;
    }
}

