/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.time.OffsetDateTime;
import net.millida.core.i18n.Lang;

public final class PlusPromo {
    public static final String DAYS_KEY = "menu.plus.promo_days";
    public static final String HOURS_KEY = "menu.plus.promo_hours";
    public static final String MINUTES_KEY = "menu.plus.promo_minutes";
    private static final long MINUTE = 60000L;
    private static final long HOUR = 3600000L;
    private static final long DAY = 86400000L;

    private PlusPromo() {
    }

    public static long parseIso(String stamp) {
        if (stamp == null || stamp.isEmpty()) {
            return 0L;
        }
        try {
            return OffsetDateTime.parse(stamp).toInstant().toEpochMilli();
        }
        catch (RuntimeException malformed) {
            return 0L;
        }
    }

    public static String key(long left) {
        if (left >= 86400000L) {
            return DAYS_KEY;
        }
        return left >= 3600000L ? HOURS_KEY : MINUTES_KEY;
    }

    public static int[] parts(long left) {
        long rest = Math.max(0L, left);
        if (rest >= 86400000L) {
            return new int[]{(int)(rest / 86400000L), (int)(rest % 86400000L / 3600000L)};
        }
        if (rest >= 3600000L) {
            return new int[]{(int)(rest / 3600000L), (int)(rest % 3600000L / 60000L)};
        }
        return new int[]{(int)(rest / 60000L)};
    }

    public static String text(long left) {
        long shown = left > 0L && left < 60000L ? 60000L : left;
        int[] parts = PlusPromo.parts(shown);
        String key = PlusPromo.key(shown);
        return parts.length == 2 ? Lang.tr(key, parts[0], parts[1]) : Lang.tr(key, parts[0]);
    }
}

