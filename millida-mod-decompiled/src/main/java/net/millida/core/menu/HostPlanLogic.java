/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.menu.HostData;
import net.millida.core.menu.RoomWizardLogic;

final class HostPlanLogic {
    static final int[] PLAYER_STEPS = new int[]{1, 2, 3, 4, 5, 6, 8, 10, 12, 15, 20, 25, 30, 40, 50, 60, 75, 100, 125, 150, 200, 250};
    static final int DEFAULT_PLAYERS = 8;
    private static final int[][] MARKET = new int[][]{{2, 3}, {3, 4}, {4, 6}, {5, 8}, {6, 12}, {8, 16}, {10, 24}, {12, 36}, {14, 42}, {16, 48}, {20, 64}, {24, 90}, {32, 99}, {64, 250}};
    static final int MODDED_MIN_GB = 6;
    static final int ADVISE_MIN_MB = 8192;
    static final int ADVISE_MIN_FROM_PLAYERS = 8;
    private static final int TOP_GB = 48;
    static final String[] METERS = new String[]{"smooth", "modpack", "world", "geyser"};

    private HostPlanLogic() {
    }

    static List<View> views(List<HostData.Plan> plans, List<RoomWizardLogic.Quote> quotes) {
        ArrayList<View> out = new ArrayList<View>();
        for (HostData.Plan each : RoomWizardLogic.paid(plans)) {
            RoomWizardLogic.Quote quote = RoomWizardLogic.quoteOf(quotes, each.code);
            if (quote == null) {
                out.add(new View(each, "RUB", each.priceKopecks, 0L, 0));
                continue;
            }
            out.add(new View(each, quote.currency, quote.month, quote.year, quote.discountBps));
        }
        return out;
    }

    static HostData.Plan free(List<HostData.Plan> plans) {
        for (HostData.Plan each : plans) {
            if (!each.free() || each.hidden) continue;
            return each;
        }
        return null;
    }

    static int marketPlayers(int ramMb) {
        float gb = (float)ramMb / 1024.0f;
        int best = 0;
        for (int[] row : MARKET) {
            if (!(gb >= (float)row[0])) continue;
            best = row[1];
        }
        return best;
    }

    static View fit(List<View> shelf, int players, boolean mods) {
        int need = Math.min(players, PLAYER_STEPS[PLAYER_STEPS.length - 1]);
        for (View each : shelf) {
            if (each.ramMb() < (players >= 8 ? 8192 : 0) || mods && !((float)each.ramMb() / 1024.0f >= 6.0f) || HostPlanLogic.marketPlayers(each.ramMb()) < need) continue;
            return each;
        }
        return shelf.isEmpty() ? null : shelf.get(shelf.size() - 1);
    }

    private static int[] steps(String use, boolean mods) {
        if ("smooth".equals(use)) {
            int[] nArray;
            if (mods) {
                int[] nArray2 = new int[4];
                nArray2[0] = 4;
                nArray2[1] = 10;
                nArray2[2] = 16;
                nArray = nArray2;
                nArray2[3] = 48;
            } else {
                int[] nArray3 = new int[4];
                nArray3[0] = 2;
                nArray3[1] = 4;
                nArray3[2] = 12;
                nArray = nArray3;
                nArray3[3] = 48;
            }
            return nArray;
        }
        if ("world".equals(use)) {
            return new int[]{3, 8, 16, 48};
        }
        if ("modpack".equals(use)) {
            return new int[]{6, 8, 16, 48};
        }
        return new int[]{3, 6, 16, 48};
    }

    static int meter(int ramMb, String use, boolean mods) {
        float gb = (float)ramMb / 1024.0f;
        int level = 1;
        for (int step : HostPlanLogic.steps(use, mods)) {
            if (!(gb >= (float)step)) continue;
            ++level;
        }
        return level;
    }

    static long fromPrice(View view) {
        if (view.hasYear() && view.year / 12L < view.month) {
            return HostPlanLogic.shown(view.year / 12L, view.currency);
        }
        return HostPlanLogic.shown(view.month, view.currency);
    }

    static boolean fromIsYear(View view) {
        return view.hasYear() && view.year / 12L < view.month;
    }

    private static long shown(long minor, String currency) {
        return "USD".equals(currency) ? minor : Math.round((double)minor / 100.0) * 100L;
    }

    static long pay(View view, int months) {
        return months == 12 && view.hasYear() ? view.year : view.month;
    }

    static String text(long minor, String currency) {
        return RoomWizardLogic.money(minor, currency);
    }

    static int stepOf(int players) {
        for (int i = 0; i < PLAYER_STEPS.length; ++i) {
            if (PLAYER_STEPS[i] < players) continue;
            return i;
        }
        return PLAYER_STEPS.length - 1;
    }

    static final class View {
        final HostData.Plan plan;
        final String currency;
        final long month;
        final long year;
        final int discountBps;

        View(HostData.Plan plan, String currency, long month, long year, int discountBps) {
            this.plan = plan;
            this.currency = currency;
            this.month = month;
            this.year = year;
            this.discountBps = discountBps;
        }

        String code() {
            return this.plan.code;
        }

        int ramMb() {
            return this.plan.ramMb;
        }

        boolean hasYear() {
            return this.year > 0L;
        }
    }
}

