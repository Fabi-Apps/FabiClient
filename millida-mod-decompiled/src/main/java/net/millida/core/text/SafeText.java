/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.text;

public final class SafeText {
    private SafeText() {
    }

    public static String clean(String raw, int maxCodePoints) {
        if (raw == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(Math.min(raw.length(), maxCodePoints * 2 + 2));
        boolean space = false;
        int kept = 0;
        int i = 0;
        while (i < raw.length() && kept < maxCodePoints) {
            int c = raw.codePointAt(i);
            i += Character.charCount(c);
            if (c == 167) {
                if (i >= raw.length()) continue;
                i += Character.charCount(raw.codePointAt(i));
                continue;
            }
            if (Character.isWhitespace(c) || SafeText.hidden(c)) {
                space = out.length() > 0;
                continue;
            }
            if (space) {
                out.append(' ');
                space = false;
                if (++kept >= maxCodePoints) break;
            }
            out.appendCodePoint(c);
            ++kept;
        }
        return out.toString();
    }

    public static int length(String text) {
        return text == null ? 0 : text.codePointCount(0, text.length());
    }

    static boolean hidden(int c) {
        return Character.isISOControl(c) || c == 173 || c >= 8203 && c <= 8207 || c >= 8232 && c <= 8238 || c >= 8288 && c <= 8303 || c == 65279 || Character.getType(c) == 18 || Character.getType(c) == 0;
    }
}

