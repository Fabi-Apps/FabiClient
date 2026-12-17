/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.List;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuFeeds;
import net.millida.core.menu.MenuLang;
import net.millida.core.sound.UiSounds;

final class InviteView {
    private static final float ROW = 64.0f;
    private static final float GAP = 8.0f;
    private final MenuApp app;
    private long copiedAt;

    InviteView(MenuApp app) {
        this.app = app;
    }

    void render(Ds d) {
        Hits hits = this.app.hits;
        Kit.button(d, hits, 48.0f, 48.0f, 56.0f, 56.0f, null, "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                InviteView.this.app.back();
            }
        });
        d.textMid(MenuLang.text("menu23.invite.page"), 124.0f, 76.0f, Ds.BOLD, 30.0f, -527894);
        final String[][] invite = this.app.feeds.invite();
        MenuFeeds.Ladder ladder = this.app.feeds.ladder();
        float pw = Math.min(720.0f, d.width - 96.0f);
        float px = (d.width - pw) / 2.0f;
        float y = 136.0f;
        if (invite == null || ladder == null) {
            for (int i = 0; i < 4; ++i) {
                d.plate(px, y + (float)i * 72.0f, pw, 64.0f, 5.0f, 0x33FFFFFF, 0, 0.0f, 0, 0.0f, 0, 0.0f);
            }
            return;
        }
        float barH = 72.0f;
        d.plate(px, y, pw, barH, 10.0f, -15592419, -11174, 2.0f, 0x14FFFFFF, 2.0f, 0x59000000, 4.0f);
        String count = String.valueOf(ladder.qualified);
        d.textMid(count, px + 20.0f, y + 34.0f, Ds.BOLD, 34.0f, -11174);
        float cw = d.measure(count, Ds.BOLD, 34.0f);
        d.textMid(MenuLang.text("menu23.invite.counted"), px + 20.0f + cw + 12.0f, y + 34.0f, Ds.BOLD, 16.0f, -527894);
        if (ladder.nextFriends > 0) {
            float bx = px + pw * 0.45f;
            float bw = pw * 0.55f - 20.0f;
            float done = Math.max(0.0f, Math.min(1.0f, (float)ladder.qualified / (float)ladder.nextFriends));
            d.textMid(MenuLang.text("menu23.invite.left").replace("{n}", String.valueOf(ladder.nextLeft)), bx, y + 22.0f, Ds.BOLD, 14.0f, -1711803926);
            d.rect(bx, y + 42.0f, bw, 10.0f, 0x33FFFFFF);
            d.rect(bx, y + 42.0f, bw * done, 10.0f, -11174);
        }
        y += barH + 16.0f;
        List<String[]> steps = ladder.steps;
        float listBottom = d.height - 40.0f - 56.0f - 16.0f;
        for (int i = 0; i < steps.size() && y + 64.0f <= listBottom; ++i) {
            this.step(d, steps.get(i), ladder.qualified, px, y, pw);
            y += 72.0f;
        }
        boolean copied = System.currentTimeMillis() - this.copiedAt < 2000L;
        String label = MenuLang.text(copied ? "menu23.invite.copied" : "menu23.invite.copy");
        Kit.button(d, hits, px, d.height - 40.0f - 56.0f, pw, 56.0f, label, "link", Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                UiSounds.click();
                ((InviteView)InviteView.this).app.host.copy(invite[0][0]);
                InviteView.this.copiedAt = System.currentTimeMillis();
            }
        });
    }

    private void step(Ds d, String[] step, int qualified, float x, float y, float w) {
        int friends = InviteView.parse(step[0]);
        boolean granted = !step[4].isEmpty();
        boolean reached = granted || qualified >= friends;
        d.plate(x, y, w, 64.0f, 5.0f, reached ? -14996966 : -871100659, reached ? -10566067 : 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        String n = String.valueOf(friends);
        d.plate(x + 10.0f, y + 10.0f, 44.0f, 44.0f, 5.0f, reached ? -10566067 : -13947078, 0, 0.0f, 0, 0.0f, 0, 0.0f);
        float nw = d.measure(n, Ds.BOLD, 20.0f);
        d.textMid(n, x + 10.0f + (44.0f - nw) / 2.0f, y + 32.0f, Ds.BOLD, 20.0f, reached ? -16375539 : -527894);
        float cx = x + 64.0f + 6.0f;
        int days = InviteView.parse(step[1]);
        if (days > 0) {
            cx = InviteView.gift(d, "crown", "PLUS " + MenuLang.text("menu23.invite.days").replace("{n}", String.valueOf(days)), cx, y);
        }
        if (!step[2].isEmpty()) {
            cx = InviteView.gift(d, "chest", step[2], cx, y);
        }
        if (!step[3].isEmpty()) {
            InviteView.gift(d, "trophy", step[3], cx, y);
        }
        if (reached) {
            d.icon("check", x + w - 34.0f, y + 32.0f - 9.0f, 18.0f, -10566067);
        } else {
            d.icon("lock", x + w - 34.0f, y + 32.0f - 9.0f, 18.0f, -1711803926);
        }
    }

    private static float gift(Ds d, String icon, String name, float x, float y) {
        PxArt.icon(d.canvas, icon, (x + 8.0f) * d.u, (y + 32.0f - 14.0f) * d.u, 28.0f * d.u, false, -1);
        String shown = d.fit(name, Ds.BOLD, 15.0f, 200.0f);
        d.textMid(shown, x + 42.0f, y + 32.0f, Ds.BOLD, 15.0f, -527894);
        return x + 42.0f + d.measure(shown, Ds.BOLD, 15.0f) + 18.0f;
    }

    private static int parse(String value) {
        try {
            return Integer.parseInt(value);
        }
        catch (NumberFormatException none) {
            return 0;
        }
    }
}

