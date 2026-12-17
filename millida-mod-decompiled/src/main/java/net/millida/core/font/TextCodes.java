/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.font;

final class TextCodes {
    static final char MARK = '\u00a7';
    static final int OBFUSCATED = 16;
    static final int BOLD = 17;
    static final int STRIKETHROUGH = 18;
    static final int UNDERLINE = 19;
    static final int ITALIC = 20;
    static final int RESET = 21;
    static final int WHITE = 15;
    private static final String CODES = "0123456789abcdefklmnor";

    private TextCodes() {
    }

    static int code(char letter) {
        return CODES.indexOf(Character.toLowerCase(letter));
    }

    static boolean colour(int code) {
        return code < 16;
    }

    static int rgb(int code, boolean shadow) {
        int index = code < 0 || code > 15 ? 15 : code;
        int light = (index >> 3 & 1) * 85;
        int red = (index >> 2 & 1) * 170 + light;
        int green = (index >> 1 & 1) * 170 + light;
        int blue = (index & 1) * 170 + light;
        if (index == 6) {
            red += 85;
        }
        if (shadow) {
            red /= 4;
            green /= 4;
            blue /= 4;
        }
        return (red & 0xFF) << 16 | (green & 0xFF) << 8 | blue & 0xFF;
    }

    static int opaque(int argb) {
        return (argb & 0xFC000000) == 0 ? argb | 0xFF000000 : argb;
    }

    static int shadow(int argb) {
        return (argb & 0xFCFCFC) >> 2 | argb & 0xFF000000;
    }

    static String styles(boolean obfuscated, boolean bold, boolean strikethrough, boolean underline, boolean italic) {
        StringBuilder out = new StringBuilder();
        TextCodes.append(out, obfuscated, 'k');
        TextCodes.append(out, bold, 'l');
        TextCodes.append(out, strikethrough, 'm');
        TextCodes.append(out, underline, 'n');
        TextCodes.append(out, italic, 'o');
        return out.toString();
    }

    private static void append(StringBuilder out, boolean on, char letter) {
        if (on) {
            out.append('\u00a7').append(letter);
        }
    }
}

