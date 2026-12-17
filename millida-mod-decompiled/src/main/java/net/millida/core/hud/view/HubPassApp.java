/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubLinks;
import net.millida.core.hud.view.HubWindow;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;
import net.millida.core.pass.SeasonPass;

final class HubPassApp
extends HubApp {
    static final String LAUNCHER_LINK = "millida://shop";
    static final String PLUS_LINK = "millida://plus?tier=plus";
    static final int SCROLL_STEP = 40;
    static final float COLUMN = 104.0f;
    private float scroll;
    private float scrollMax;
    private float trackScroll;
    private float trackMax;
    private float trackTop = -1.0f;
    private float trackBottom = -1.0f;
    private boolean trackPlaced;

    HubPassApp() {
        super("pass", "hub.app.pass", "h-pass", -2055640, 800, 640);
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return HubWindow.centred(hubWidth, hubHeight, 800, Math.min(640, hubHeight - 220), 1);
    }

    @Override
    void opened() {
        this.trackPlaced = false;
        SeasonPass pass = SeasonPass.get();
        if (pass != null) {
            pass.refresh(System.currentTimeMillis(), true);
        }
    }

    @Override
    int badge() {
        SeasonPass pass = SeasonPass.get();
        if (pass == null || pass.status() != SeasonPass.Status.READY) {
            return 0;
        }
        SeasonPass.View view = pass.view();
        return view.seasonal() ? view.ready() : (view.claimable() ? 1 : 0);
    }

    @Override
    void render(HubFrame frame, int x, int y, int width, int height) {
        SeasonPass pass = SeasonPass.get();
        if (pass == null) {
            frame.empty(x, y, width, height, "trophy", Lang.tr("hub.pass.offline"), Lang.tr("hub.pass.offline_hint"));
            return;
        }
        pass.refresh(frame.now, false);
        String failure = pass.takeFailure();
        if (failure != null) {
            frame.say(Lang.tr("hub.pass.fail_" + failure));
        }
        SeasonPass.Status status = pass.status();
        SeasonPass.View view = pass.view();
        if (status != SeasonPass.Status.READY) {
            this.gate(frame, pass, status, x, y, width, height);
            return;
        }
        HubFrame inside = frame.within(x, y, width, height);
        float cy = (float)y - this.scroll;
        cy = this.header(inside, view, x, cy, width);
        cy += frame.u(16.0f);
        if (view.seasonal()) {
            inside.caption(Lang.tr("hub.pass.rewards"), x, cy);
            cy += frame.u(22.0f);
            cy = this.track(inside, view, x, cy, width);
            cy += frame.u(16.0f);
        }
        cy = this.daily(inside, pass, view, x, cy, width);
        cy += frame.u(16.0f);
        cy = this.tasks(inside, pass, x, cy, width);
        this.scrollMax = Math.max(0.0f, cy + this.scroll - (float)(y + height));
        this.scroll = Math.max(0.0f, Math.min(this.scroll, this.scrollMax));
    }

    private void gate(final HubFrame frame, final SeasonPass pass, SeasonPass.Status status, int x, int y, int width, int height) {
        String hint;
        String title;
        String action = null;
        Runnable run = null;
        if (status == SeasonPass.Status.LOADING) {
            title = Lang.tr("hub.pass.loading");
            hint = Lang.tr("hub.pass.loading_hint");
        } else if (status == SeasonPass.Status.SIGNED_OUT) {
            title = Lang.tr("hub.app.pass");
            hint = null;
            action = Lang.tr("hub.signin");
            run = HubFrame.SIGN_IN;
        } else if (status == SeasonPass.Status.DENIED) {
            title = Lang.tr("hub.pass.denied");
            hint = Lang.tr("hub.pass.denied_hint");
            if (HubLinks.available()) {
                action = Lang.tr("hub.pass.open_launcher");
                run = new Runnable(){

                    @Override
                    public void run() {
                        if (!HubLinks.open(HubPassApp.LAUNCHER_LINK)) {
                            frame.say(Lang.tr("hub.pass.fail_offline"));
                        }
                    }
                };
            }
        } else {
            title = Lang.tr("hub.pass.offline");
            hint = Lang.tr("hub.pass.offline_hint");
            action = Lang.tr("hub.pass.retry");
            run = new Runnable(){

                @Override
                public void run() {
                    pass.refresh(System.currentTimeMillis(), true);
                }
            };
        }
        float room = action == null ? 0.0f : frame.u(34.0f) + frame.u(16.0f);
        frame.empty(x, y, width, (float)height - room, "trophy", title, hint);
        if (action != null) {
            float bw = frame.buttonWidth(action);
            frame.button((float)x + ((float)width - bw) / 2.0f, (float)(y + height) - room, bw, frame.u(34.0f), action, MenuLook.Kind.GREEN, "hub:pass:gate", run);
        }
    }

    private float header(final HubFrame frame, SeasonPass.View view, float x, float y, float w) {
        float h = frame.u(84.0f);
        frame.panel(x, y, w, h);
        float badge = frame.u(56.0f);
        float bx = x + frame.u(14.0f);
        float by = y + (h - badge) / 2.0f;
        frame.plate(bx, by, badge, badge, -2055640);
        String level = String.valueOf(view.level);
        float size = frame.u(22.0f);
        frame.bold(level, bx + (badge - frame.width(level, size, true)) / 2.0f, by + (badge - size * 1.2f) / 2.0f, size, -14999780);
        float tx = bx + badge + frame.u(14.0f);
        String action = view.plus ? null : Lang.tr("hub.pass.get_plus");
        float aw = action == null ? frame.width("PLUS", frame.u(12.0f), true) + frame.u(20.0f) : frame.buttonWidth(action);
        float tw = x + w - frame.u(14.0f) - aw - frame.u(14.0f) - tx;
        String title = Lang.tr(view.festive ? "hub.pass.season_winter" : "hub.pass.season");
        frame.bold(frame.fit(title, frame.u(16.0f), true, tw), tx, y + frame.u(14.0f), frame.u(16.0f), -1183762);
        String ends = HubPassApp.date(view.endsAt);
        if (ends != null) {
            float titleW = frame.width(frame.fit(title, frame.u(16.0f), true, tw), frame.u(16.0f), true);
            frame.text(frame.fit(" \u00b7 " + Lang.tr("hub.pass.until", ends), frame.u(12.0f), false, tw - titleW), tx + titleW, y + frame.u(17.0f), frame.u(12.0f), -2131890194);
        }
        float barY = y + frame.u(14.0f) + frame.u(16.0f) * 1.3f + frame.u(8.0f);
        float fraction = view.levels <= 0 ? 0.0f : Math.min(1.0f, (float)view.level / (float)view.levels);
        HubPassApp.bar(frame, tx, barY, tw, fraction, -2055640);
        String left = Lang.tr(view.festive ? "hub.pass.fire" : "hub.pass.day", view.level, view.levels);
        frame.text(frame.fit(left, frame.u(11.0f), false, tw), tx, barY + frame.u(10.0f), frame.u(11.0f), -2131890194);
        if (view.streak > 0) {
            String streak = Lang.tr("hub.pass.streak", view.streak);
            frame.text(streak, tx + tw - frame.width(streak, frame.u(11.0f), false), barY + frame.u(10.0f), frame.u(11.0f), -2131890194);
        }
        float ax = x + w - frame.u(14.0f) - aw;
        float ay = y + (h - frame.u(34.0f)) / 2.0f;
        if (action == null) {
            frame.plate(ax, ay + frame.u(5.0f), aw, frame.u(24.0f), -2055640);
            frame.bold("PLUS", ax + frame.u(10.0f), ay + frame.u(5.0f) + (frame.u(24.0f) - frame.u(12.0f) * 1.2f) / 2.0f, frame.u(12.0f), -14999780);
        } else {
            frame.button(ax, ay, aw, frame.u(34.0f), action, MenuLook.Kind.GREEN, "hub:pass:plus", new Runnable(){

                @Override
                public void run() {
                    if (!HubLinks.open(HubPassApp.PLUS_LINK)) {
                        frame.say(Lang.tr("hub.pass.fail_offline"));
                    }
                }
            });
        }
        return y + h;
    }

    private float track(HubFrame frame, SeasonPass.View view, float x, float y, float w) {
        int i;
        float label = frame.u(86.0f);
        float column = frame.u(104.0f);
        float gap = frame.u(6.0f);
        float cell = frame.u(78.0f);
        float head = frame.u(20.0f);
        float h = head + cell * 2.0f + gap;
        frame.text(Lang.tr("hub.pass.free"), x, y + head + (cell - frame.u(12.0f) * 1.2f) / 2.0f, frame.u(12.0f), -1460801554);
        frame.bold("PLUS", x, y + head + cell + gap + (cell - frame.u(12.0f) * 1.2f) / 2.0f, frame.u(12.0f), -2055640);
        float lx = x + label;
        float lw = w - label;
        List<SeasonPass.Column> columns = view.columns;
        this.trackMax = Math.max(0.0f, (float)columns.size() * (column + gap) - gap - lw);
        if (!this.trackPlaced) {
            this.trackPlaced = true;
            int at = 0;
            for (i = 0; i < columns.size(); ++i) {
                if (columns.get((int)i).mark > view.level) continue;
                at = i;
            }
            this.trackScroll = (float)at * (column + gap) - lw / 3.0f;
        }
        this.trackScroll = Math.max(0.0f, Math.min(this.trackMax, this.trackScroll));
        this.trackTop = y;
        this.trackBottom = y + h;
        HubFrame band = frame.within(lx, y, lw, h);
        for (i = 0; i < columns.size(); ++i) {
            SeasonPass.Column each = columns.get(i);
            float cx = lx + (float)i * (column + gap) - this.trackScroll;
            if (cx + column < lx || cx > lx + lw) continue;
            boolean now = each.mark == view.level;
            String mark = String.valueOf(each.mark);
            band.bold(mark, cx + (column - frame.width(mark, frame.u(12.0f), true)) / 2.0f, y, frame.u(12.0f), now ? -2055640 : -2131890194);
            this.cell(band, each.free, each.freeState, false, cx, y + head, column, cell);
            this.cell(band, each.plus, each.plusState, true, cx, y + head + cell + gap, column, cell);
        }
        if (this.trackMax > 0.0f) {
            float barW = lw * lw / (lw + this.trackMax);
            float barX = lx + (lw - barW) * (this.trackScroll / this.trackMax);
            frame.rect(lx, y + h + frame.u(4.0f), lw, frame.u(3.0f), 0xAFFFFFF);
            frame.rect(barX, y + h + frame.u(4.0f), barW, frame.u(3.0f), 0x33FFFFFF);
            return y + h + frame.u(8.0f);
        }
        return y + h;
    }

    private void cell(HubFrame frame, List<SeasonPass.Reward> rewards, SeasonPass.Cell state, boolean plus, float x, float y, float w, float h) {
        String corner;
        int ink;
        int fill = frame.modern() ? -15066339 : -14474201;
        frame.plate(x, y, w, h, fill);
        if (state == SeasonPass.Cell.READY) {
            frame.rect(x, y + h - frame.u(3.0f), w, frame.u(3.0f), MenuLook.ACCENT);
        }
        int n = ink = state == SeasonPass.Cell.MISSED || state == SeasonPass.Cell.LOCKED ? -2131890194 : -1183762;
        if (rewards.isEmpty()) {
            frame.text("\u2014", x + (w - frame.width("\u2014", frame.u(12.0f), false)) / 2.0f, y + (h - frame.u(12.0f) * 1.2f) / 2.0f, frame.u(12.0f), -2131890194);
            return;
        }
        SeasonPass.Reward first = rewards.get(0);
        float icon = frame.u(26.0f);
        frame.icon(HubPassApp.icon(first.kind), x + (w - icon) / 2.0f, y + frame.u(10.0f), icon, plus ? -2055640 : MenuLook.mix(-1460801554, -1183762, 0.5f));
        String text = frame.fit(HubPassApp.label(first) + (rewards.size() > 1 ? " +" + (rewards.size() - 1) : ""), frame.u(11.0f), false, w - frame.u(8.0f));
        frame.text(text, x + (w - frame.width(text, frame.u(11.0f), false)) / 2.0f, y + frame.u(10.0f) + icon + frame.u(8.0f), frame.u(11.0f), ink);
        String string = state == SeasonPass.Cell.CLAIMED ? "check" : (corner = state == SeasonPass.Cell.LOCKED ? "lock" : null);
        if (corner != null) {
            float size = frame.u(14.0f);
            frame.icon(corner, x + w - size - frame.u(5.0f), y + frame.u(5.0f), size, corner.equals("check") ? MenuLook.ACCENT : -2131890194);
        }
    }

    private float daily(final HubFrame frame, final SeasonPass pass, SeasonPass.View view, float x, float y, float w) {
        int ready;
        float h = frame.u(34.0f);
        frame.caption(Lang.tr("hub.pass.daily"), x, y + (h - frame.u(12.0f)) / 2.0f);
        boolean claimable = view.claimable();
        int n = ready = view.seasonal() ? view.ready() : 1;
        String label = pass.claiming() ? Lang.tr("hub.pass.claiming") : (claimable ? (ready > 1 ? Lang.tr("hub.pass.claim_n", ready) : Lang.tr("hub.pass.claim")) : Lang.tr("hub.pass.claimed"));
        float bw = frame.buttonWidth(label);
        frame.button(x + w - bw, y, bw, h, label, claimable ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, "hub:pass:claim", new Runnable(){

            @Override
            public void run() {
                if (!pass.view().claimable()) {
                    frame.say(Lang.tr("hub.pass.claimed"));
                    return;
                }
                pass.claim();
            }
        });
        return y + h;
    }

    private float tasks(HubFrame frame, final SeasonPass pass, float x, float y, float w) {
        List<SeasonPass.Task> tasks = pass.tasks();
        frame.caption(Lang.tr("hub.pass.tasks"), x, y);
        y += frame.u(22.0f);
        if (tasks.isEmpty()) {
            frame.text(Lang.tr("hub.pass.no_tasks"), x, y, frame.u(13.0f), -2131890194);
            return y + frame.u(13.0f) * 1.3f;
        }
        float rowH = frame.u(52.0f);
        for (final SeasonPass.Task task : tasks) {
            frame.plate(x, y, w, rowH, frame.modern() ? -15066339 : -14474201);
            float icon = frame.u(20.0f);
            frame.icon(task.claimed || task.finished ? "check" : "clock", x + frame.u(12.0f), y + (rowH - icon) / 2.0f, icon, task.claimed || task.finished ? MenuLook.ACCENT : -2055640);
            float tx = x + frame.u(12.0f) + icon + frame.u(12.0f);
            String reward = Lang.tr("hub.pass.task_reward", task.rubies);
            float right = frame.u(110.0f);
            float tw = w - (tx - x) - right - frame.u(12.0f);
            frame.bold(frame.fit(task.title, frame.u(13.0f), true, tw), tx, y + frame.u(9.0f), frame.u(13.0f), -1183762);
            float fraction = task.hours <= 0.0 ? 1.0f : (float)Math.min(1.0, task.done / task.hours);
            HubPassApp.bar(frame, tx, y + frame.u(9.0f) + frame.u(13.0f) * 1.3f + frame.u(6.0f), tw, fraction, task.finished ? MenuLook.ACCENT : -2055640);
            float rx = x + w - right;
            if (task.finished && !task.claimed) {
                String take = Lang.tr("hub.pass.claim");
                float bw = Math.min(right - frame.u(12.0f), frame.buttonWidth(take));
                frame.button(x + w - frame.u(10.0f) - bw, y + (rowH - frame.u(30.0f)) / 2.0f, bw, frame.u(30.0f), take, MenuLook.Kind.GREEN, "hub:pass:task:" + task.code, new Runnable(){

                    @Override
                    public void run() {
                        pass.claimTask(task.code);
                    }
                });
            } else {
                String progress = task.claimed ? Lang.tr("hub.pass.task_done") : HubPassApp.hours(task.done) + " / " + HubPassApp.hours(task.hours);
                frame.text(progress, rx, y + frame.u(9.0f), frame.u(12.0f), -2131890194);
                frame.text(frame.fit(reward, frame.u(11.0f), false, right - frame.u(12.0f)), rx, y + frame.u(9.0f) + frame.u(12.0f) * 1.3f + frame.u(2.0f), frame.u(11.0f), -2055640);
            }
            y += rowH + frame.u(6.0f);
        }
        return y;
    }

    private static void bar(HubFrame frame, float x, float y, float w, float fraction, int colour) {
        float h = frame.u(6.0f);
        frame.rect(x, y, w, h, 0x24FFFFFF);
        frame.rect(x, y, w * Math.max(0.0f, Math.min(1.0f, fraction)), h, colour);
    }

    static String icon(String kind) {
        if ("RUBIES".equals(kind)) {
            return "gem";
        }
        if ("SHARDS".equals(kind)) {
            return "shard";
        }
        if ("CHEST".equals(kind)) {
            return "chest";
        }
        if ("FRAGMENTS".equals(kind)) {
            return "sparkle";
        }
        return "star";
    }

    static String label(SeasonPass.Reward reward) {
        if ("RUBIES".equals(reward.kind)) {
            return Lang.tr("hub.pass.rubies", reward.amount);
        }
        if ("SHARDS".equals(reward.kind)) {
            return Lang.tr("hub.pass.shards", reward.amount);
        }
        if ("CHEST".equals(reward.kind)) {
            return Lang.tr("hub.pass.chest");
        }
        if ("FRAGMENTS".equals(reward.kind)) {
            return Lang.tr("hub.pass.fragments", reward.amount);
        }
        return reward.name == null || reward.name.isEmpty() ? Lang.tr("hub.pass.item") : reward.name;
    }

    static String hours(double value) {
        double rounded = (double)Math.round(value * 10.0) / 10.0;
        return rounded == Math.floor(rounded) ? String.valueOf((long)rounded) + Lang.tr("hub.pass.hours_short") : String.valueOf(rounded).replace('.', ',') + Lang.tr("hub.pass.hours_short");
    }

    static String date(String iso) {
        if (iso == null || iso.length() < 10) {
            return null;
        }
        SimpleDateFormat in = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ROOT);
        in.setTimeZone(TimeZone.getTimeZone("UTC"));
        try {
            Date at = in.parse(iso.length() >= 19 ? iso.substring(0, 19) : iso.substring(0, 10) + "T00:00:00");
            return new SimpleDateFormat("dd.MM", Locale.ROOT).format(at);
        }
        catch (ParseException malformed) {
            return null;
        }
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        if ((float)y >= this.trackTop && (float)y <= this.trackBottom && this.trackMax > 0.0f) {
            this.trackScroll = Math.max(0.0f, Math.min(this.trackMax, this.trackScroll + (float)(amount > 0.0 ? -40 : 40)));
            return true;
        }
        this.scroll = Math.max(0.0f, Math.min(this.scrollMax, this.scroll + (float)(amount > 0.0 ? -40 : 40)));
        return true;
    }

    @Override
    boolean pinnable() {
        return false;
    }
}

