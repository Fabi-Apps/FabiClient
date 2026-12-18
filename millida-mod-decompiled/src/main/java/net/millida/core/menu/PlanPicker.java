/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Collections;
import java.util.List;
import net.millida.core.menu.Ds;
import net.millida.core.menu.HostData;
import net.millida.core.menu.HostPlanLogic;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.RoomLogic;
import net.millida.core.menu.RoomWizardLogic;
import net.millida.core.menu.RoomsNet;

final class PlanPicker {
    private static final int SQUARE_OFF = 0x24FFFFFF;
    private static final String[] METER_KEYS = new String[]{"menu23.wiz.m.smooth", "menu23.wiz.m.mods", "menu23.wiz.m.world", "menu23.wiz.m.phones"};
    private final MenuApp app;
    int players = 8;
    int months = 1;
    private boolean mods;
    private String picked = "";
    private boolean started;
    private volatile boolean planFailed;
    private volatile List<HostData.Plan> plans = Collections.emptyList();
    private volatile List<RoomWizardLogic.Quote> quotes = Collections.emptyList();
    private volatile boolean plansIn;
    private List<HostPlanLogic.View> shelf = Collections.emptyList();
    private int shelfOf = -1;

    PlanPicker(MenuApp app) {
        this.app = app;
    }

    void reset(int startPlayers, boolean modded) {
        this.players = startPlayers;
        this.mods = modded;
        this.months = 1;
        this.picked = "";
        this.started = false;
        this.planFailed = false;
        this.plansIn = false;
        this.plans = Collections.emptyList();
        this.quotes = Collections.emptyList();
        this.shelf = Collections.emptyList();
        this.shelfOf = -1;
    }

    boolean failed() {
        return this.planFailed;
    }

    private void load() {
        if (this.started) {
            return;
        }
        this.started = true;
        this.app.roomsNet().quotes(RoomLogic.base(this.app.prefs.languageId()), new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                PlanPicker.this.quotes = ok ? RoomWizardLogic.quotes(body) : Collections.emptyList();
                PlanPicker.this.shelfOf = -1;
            }
        });
        this.app.roomsNet().plans(new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                try {
                    PlanPicker.this.plans = ok ? HostData.plans(body) : Collections.emptyList();
                }
                catch (RuntimeException unreadable) {
                    PlanPicker.this.plans = Collections.emptyList();
                }
                PlanPicker.this.planFailed = PlanPicker.this.plans.isEmpty();
                PlanPicker.this.plansIn = true;
                PlanPicker.this.shelfOf = -1;
            }
        });
    }

    private List<HostPlanLogic.View> shelf() {
        int mark = this.plans.size() * 31 + this.quotes.size();
        if (this.shelfOf != mark) {
            this.shelf = HostPlanLogic.views(this.plans, this.quotes);
            this.shelfOf = mark;
            if (this.picked.isEmpty() || this.find(this.picked) == null) {
                this.refit();
            }
        }
        return this.shelf;
    }

    private HostPlanLogic.View find(String code) {
        for (HostPlanLogic.View each : this.shelf) {
            if (!each.code().equals(code)) continue;
            return each;
        }
        return null;
    }

    private void refit() {
        HostPlanLogic.View hit = HostPlanLogic.fit(this.shelf, this.players, this.mods);
        this.picked = hit == null ? "" : hit.code();
    }

    HostPlanLogic.View chosen() {
        this.shelf();
        return this.find(this.picked);
    }

    HostData.Plan freePlan() {
        return HostPlanLogic.free(this.plans);
    }

    void renderPlans(Ds d, float x, float y, float w, float h, String nextKey, Runnable next, Runnable free) {
        this.app.roomsNet().drain();
        this.load();
        List<HostPlanLogic.View> list = this.shelf();
        String advised = HostPlanLogic.fit(list, this.players, this.mods) == null ? "" : HostPlanLogic.fit(list, this.players, this.mods).code();
        d.textMid(MenuLang.text("menu23.wiz.slots"), x, y + 12.0f, Ds.BOLD, 20.0f, -527894);
        int top = HostPlanLogic.PLAYER_STEPS[HostPlanLogic.PLAYER_STEPS.length - 1];
        String count = this.players >= top ? top + "+" : String.valueOf(this.players);
        d.textMid(count, x + w - d.measure(count, Ds.BOLD, 26.0f), y + 12.0f, Ds.BOLD, 26.0f, -14029);
        int stops = HostPlanLogic.PLAYER_STEPS.length;
        int at = HostPlanLogic.stepOf(this.players);
        float seg = w / (float)stops;
        for (int i = 0; i < stops; ++i) {
            final int value = HostPlanLogic.PLAYER_STEPS[i];
            d.notch(x + (float)i * seg + 1.0f, y + 34.0f, seg - 2.0f, 14.0f, 2.0f, i <= at ? -14029 : 0x24FFFFFF);
            this.app.hits.add(x + (float)i * seg, y + 28.0f, seg, 26.0f, new Runnable(){

                @Override
                public void run() {
                    PlanPicker.this.players = value;
                    PlanPicker.this.refit();
                }
            });
        }
        float cy = y + 70.0f;
        float bottom = y + h - (free == null ? 64.0f : 92.0f);
        if (list.isEmpty()) {
            if (this.plansIn) {
                d.textMid(MenuLang.text("menu23.wiz.planfail"), x, cy + 20.0f, Ds.BOLD, 16.0f, -38050);
            } else {
                for (int i = 0; i < 2; ++i) {
                    d.notch(x, cy + (float)i * 112.0f, w, 104.0f, 4.0f, 0x14FFFFFF);
                }
            }
        } else {
            this.cards(d, x, cy, w, bottom - cy, list, advised);
        }
        float by = y + h - 56.0f;
        if (free != null && this.freePlan() != null) {
            String label = MenuLang.text("menu23.wiz.tryfree");
            float lw = d.measure(label, Ds.TEXT, 14.0f);
            d.textMid(label, x, by + 44.0f - 6.0f, Ds.TEXT, 14.0f, -1711803926);
            d.rect(x, by + 44.0f + 4.0f, lw, 1.0f, -1711803926);
            this.app.hits.add(x, by + 24.0f, lw, 28.0f, free);
        }
        Kit.button(d, this.app.hits, x + w - 240.0f, by, 240.0f, 52.0f, MenuLang.text(nextKey), "arrow-r", Kit.Look.GREEN, this.chosen() != null, next);
    }

    private void cards(Ds d, float x, float y, float w, float h, List<HostPlanLogic.View> list, String advised) {
        int cols = w >= 560.0f ? 3 : 2;
        int rows = (list.size() + cols - 1) / cols;
        float gap = 10.0f;
        float cw = (w - gap * (float)(cols - 1)) / (float)cols;
        float ch = Math.min(176.0f, (h - gap * (float)(rows - 1)) / (float)rows);
        boolean meters = ch >= 128.0f;
        for (int i = 0; i < list.size(); ++i) {
            final HostPlanLogic.View view = list.get(i);
            float cx = x + (float)(i % cols) * (cw + gap);
            float cy = y + (float)(i / cols) * (ch + gap);
            boolean on = view.code().equals(this.picked);
            d.plate(cx, cy, cw, ch, 5.0f, on ? -619570672 : -871100659, on ? -10566067 : 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            String gb = MenuLang.text("menu23.wiz.gb").replace("{n}", PlanPicker.gbText(view.ramMb()));
            d.textMid(gb, cx + 14.0f, cy + 24.0f, Ds.BOLD, 22.0f, -527894);
            if (view.code().equals(advised)) {
                String tag = MenuLang.text("menu23.wiz.fitsyou");
                float tw = d.measure(tag, Ds.BOLD, 12.0f) + 16.0f;
                Kit.tag(d, cx + cw - 10.0f - tw, cy + 24.0f, tag, -10566067, 559859277);
            }
            String price = HostPlanLogic.text(HostPlanLogic.fromPrice(view), view.currency);
            String per = MenuLang.text("menu23.wiz.per");
            float px = cx + 14.0f;
            if (HostPlanLogic.fromIsYear(view)) {
                String from = MenuLang.text("menu23.wiz.from") + " ";
                d.textMid(from, px, cy + 52.0f, Ds.TEXT, 13.0f, -1711803926);
                px += d.measure(from, Ds.TEXT, 13.0f);
            }
            d.textMid(price, px, cy + 50.0f, Ds.BOLD, 18.0f, on ? -14029 : -527894);
            d.textMid(per, px += d.measure(price, Ds.BOLD, 18.0f) + 4.0f, cy + 52.0f, Ds.TEXT, 13.0f, -1711803926);
            if (meters) {
                float step = Math.min(24.0f, (ch - 80.0f) / 4.0f);
                for (int m = 0; m < HostPlanLogic.METERS.length; ++m) {
                    float my = cy + 76.0f + (float)m * step;
                    d.textMid(MenuLang.text(METER_KEYS[m]), cx + 14.0f, my, Ds.TEXT, 12.0f, -1711803926);
                    PlanPicker.meter(d, cx + cw - 14.0f - 65.0f, my - 5.0f, HostPlanLogic.meter(view.ramMb(), HostPlanLogic.METERS[m], this.mods));
                }
            }
            this.app.hits.add(cx, cy, cw, ch, new Runnable(){

                @Override
                public void run() {
                    PlanPicker.this.picked = view.code();
                }
            });
        }
    }

    private static void meter(Ds d, float x, float y, int level) {
        int color = level <= 1 ? -38050 : (level == 2 ? -14029 : -10566067);
        for (int i = 0; i < 5; ++i) {
            d.notch(x + (float)i * 13.0f, y, 10.0f, 10.0f, 1.0f, i < level ? color : 0x24FFFFFF);
        }
    }

    static String gbText(int ramMb) {
        return ramMb % 1024 == 0 ? String.valueOf(ramMb / 1024) : String.valueOf((float)Math.round((float)ramMb / 102.4f) / 10.0f);
    }

    void renderTerm(Ds d, float x, float y, float w, String payKey, boolean busy, Runnable pay) {
        this.app.roomsNet().drain();
        HostPlanLogic.View view = this.chosen();
        d.textMid(MenuLang.text("menu23.wiz.term"), x, y + 14.0f, Ds.BOLD, 24.0f, -527894);
        if (view == null) {
            return;
        }
        d.textMid(MenuLang.text("menu23.wiz.gb").replace("{n}", PlanPicker.gbText(view.ramMb())), x, y + 48.0f, Ds.TEXT, 15.0f, -1711803926);
        boolean hasYear = view.hasYear();
        if (!hasYear) {
            this.months = 1;
        }
        float tile = hasYear ? (w - 12.0f) / 2.0f : w;
        float ty = y + 80.0f;
        boolean year = this.months == 12;
        d.plate(x, ty, tile, 130.0f, 5.0f, !year ? -619570672 : -871100659, !year ? -10566067 : 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        d.textMid(MenuLang.text("menu23.wiz.month"), x + 20.0f, ty + 28.0f, Ds.BOLD, 20.0f, -527894);
        d.textMid(MenuLang.text("menu23.wiz.permonth").replace("{n}", HostPlanLogic.text(view.month, view.currency)), x + 20.0f, ty + 84.0f, Ds.BOLD, 26.0f, -527894);
        this.app.hits.add(x, ty, tile, 130.0f, new Runnable(){

            @Override
            public void run() {
                PlanPicker.this.months = 1;
            }
        });
        if (hasYear) {
            float yx = x + tile + 12.0f;
            d.plate(yx, ty, tile, 130.0f, 5.0f, year ? -619570672 : -871100659, year ? -10566067 : 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            d.textMid(MenuLang.text("menu23.wiz.year"), yx + 20.0f, ty + 28.0f, Ds.BOLD, 20.0f, -527894);
            if (view.discountBps > 0) {
                String off = "\u2212" + Math.round((float)view.discountBps / 100.0f) + "%";
                Kit.tag(d, yx + tile - 20.0f - d.measure(off, Ds.BOLD, 12.0f) - 16.0f, ty + 28.0f, off, -10566067, 559859277);
            }
            long each = "USD".equals(view.currency) ? view.year / 12L : (view.year / 12L + 99L) / 100L * 100L;
            d.textMid(MenuLang.text("menu23.wiz.permonth").replace("{n}", HostPlanLogic.text(each, view.currency)), yx + 20.0f, ty + 84.0f, Ds.BOLD, 26.0f, -14029);
            d.textMid(MenuLang.text("menu23.wiz.foryear").replace("{n}", HostPlanLogic.text(view.year, view.currency)), yx + 20.0f, ty + 112.0f, Ds.TEXT, 14.0f, -1711803926);
            this.app.hits.add(yx, ty, tile, 130.0f, new Runnable(){

                @Override
                public void run() {
                    PlanPicker.this.months = 12;
                }
            });
        }
        String due = MenuLang.text("menu23.wiz.due").replace("{n}", HostPlanLogic.text(HostPlanLogic.pay(view, this.months), view.currency));
        d.textMid(due, x, ty + 168.0f, Ds.BOLD, 22.0f, -527894);
        Kit.button(d, this.app.hits, x + w - 260.0f, ty + 150.0f, 260.0f, 56.0f, MenuLang.text(payKey), "wallet", Kit.Look.GREEN, !busy, pay);
    }
}

