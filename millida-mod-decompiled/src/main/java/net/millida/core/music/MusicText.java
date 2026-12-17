/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.music;

import net.millida.core.menu.MenuLang;

public final class MusicText {
    private MusicText() {
    }

    public static void language(String id) {
    }

    public static String t(String key) {
        return MenuLang.text("music." + key);
    }

    public static String clock(long millis) {
        long total = Math.max(0L, millis) / 1000L;
        return total / 60L + ":" + (total % 60L < 10L ? "0" : "") + total % 60L;
    }
}

