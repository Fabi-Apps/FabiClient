/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.music;

import java.util.Calendar;
import java.util.Locale;

public final class MusicSeason {
    public static final String STATION = "ny";

    private MusicSeason() {
    }

    public static boolean festive(String backgroundId, Calendar today) {
        String bg;
        String string = bg = backgroundId == null ? "" : backgroundId.toLowerCase(Locale.ROOT);
        if (bg.contains("snow") || bg.contains(STATION) || bg.contains("winter") || bg.contains("xmas") || bg.contains("newyear") || bg.contains("holiday")) {
            return true;
        }
        int month = today.get(2);
        int day = today.get(5);
        return month == 11 && day >= 1 || month == 0 && day <= 14;
    }
}

