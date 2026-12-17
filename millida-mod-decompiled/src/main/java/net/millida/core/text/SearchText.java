/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.text;

public final class SearchText {
    private static final String LAYOUT_EN = "qwertyuiop[]asdfghjkl;'zxcvbnm,./`";
    private static final String LAYOUT_RU = "\u0439\u0446\u0443\u043a\u0435\u043d\u0433\u0448\u0449\u0437\u0445\u044a\u0444\u044b\u0432\u0430\u043f\u0440\u043e\u043b\u0434\u0436\u044d\u044f\u0447\u0441\u043c\u0438\u0442\u044c\u0431\u044e.\u0451";

    private SearchText() {
    }

    public static String normalize(String text) {
        if (text == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); ++i) {
            char c = Character.toLowerCase(text.charAt(i));
            if (c == '\u0451') {
                c = '\u0435';
            }
            boolean kept = c >= '0' && c <= '9' || c >= 'a' && c <= 'z' || c >= '\u0430' && c <= '\u044f';
            out.append(kept ? c : (char)' ');
        }
        return out.toString();
    }

    public static String layout(String text, boolean toRussian) {
        String from = toRussian ? LAYOUT_EN : LAYOUT_RU;
        String to = toRussian ? LAYOUT_RU : LAYOUT_EN;
        StringBuilder out = new StringBuilder(text.length());
        for (int i = 0; i < text.length(); ++i) {
            char c = Character.toLowerCase(text.charAt(i));
            int at = from.indexOf(c);
            out.append(at < 0 ? c : to.charAt(at));
        }
        return out.toString();
    }

    public static boolean hasLatin(String text) {
        for (int i = 0; i < text.length(); ++i) {
            char c = Character.toLowerCase(text.charAt(i));
            if (c < 'a' || c > 'z') continue;
            return true;
        }
        return false;
    }

    public static boolean hasCyrillic(String text) {
        for (int i = 0; i < text.length(); ++i) {
            char c = Character.toLowerCase(text.charAt(i));
            if ((c < '\u0430' || c > '\u044f') && c != '\u0451') continue;
            return true;
        }
        return false;
    }
}

