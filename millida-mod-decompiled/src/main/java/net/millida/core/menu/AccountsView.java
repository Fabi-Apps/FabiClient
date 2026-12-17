/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Collections;
import java.util.List;
import net.millida.core.account.AccountEntry;
import net.millida.core.account.AccountSource;
import net.millida.core.account.AccountSources;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;

final class AccountsView {
    private static final float ROW = 64.0f;
    private static final float GAP = 8.0f;
    private final MenuApp app;
    private AccountSource source;
    private volatile List<AccountEntry> rows = Collections.emptyList();
    private volatile boolean loading;
    private volatile boolean busy;
    private float scroll;
    private float maxScroll;

    AccountsView(MenuApp app) {
        this.app = app;
    }

    void opened() {
        this.source = AccountSources.detect(this.app.host.nick(), this.app.feeds != null && this.app.feeds.signedIn());
        this.scroll = 0.0f;
        this.refresh();
    }

    void use(AccountSource value) {
        this.source = value;
        this.refresh();
    }

    private void refresh() {
        final AccountSource s = this.source;
        this.loading = true;
        Thread t = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    List<AccountEntry> got = s.list();
                    AccountsView.this.rows = got;
                }
                finally {
                    AccountsView.this.loading = false;
                }
            }
        }, "millida-accounts");
        t.setDaemon(true);
        t.start();
    }

    private void act(final String what, final String id) {
        if (this.busy) {
            return;
        }
        this.busy = true;
        final AccountSource s = this.source;
        Thread t = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    AccountSource.Result r;
                    AccountSource.Result result = "switch".equals(what) ? s.switchTo(id) : (r = "add".equals(what) ? s.add() : s.remove(id));
                    if (r.ok) {
                        AccountsView.this.app.toast(MenuLang.text("switch".equals(what) ? "account.restarting" : ("add".equals(what) ? "account.add_opened" : "account.removed")));
                        if ("remove".equals(what)) {
                            AccountsView.this.refresh();
                        }
                    } else {
                        AccountsView.this.app.toast(MenuLang.text(r.errorKey));
                    }
                }
                finally {
                    AccountsView.this.busy = false;
                }
            }
        }, "millida-accounts-act");
        t.setDaemon(true);
        t.start();
    }

    boolean scroll(float amount) {
        this.scroll = Math.max(0.0f, Math.min(this.maxScroll, this.scroll - amount * 40.0f));
        return true;
    }

    void render(Ds d) {
        Hits hits = this.app.hits;
        Kit.button(d, hits, 48.0f, 48.0f, 56.0f, 56.0f, null, "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                AccountsView.this.app.back();
            }
        });
        d.textMid(MenuLang.text("account.title"), 124.0f, 76.0f, Ds.BOLD, 30.0f, -527894);
        float pw = Math.min(720.0f, d.width - 96.0f);
        float px = (d.width - pw) / 2.0f;
        float top = 128.0f;
        float addH = 56.0f;
        float bottom = d.height - 40.0f - addH - 16.0f;
        List<AccountEntry> list = this.rows;
        AccountSource s = this.source;
        boolean managed = s != null && s.managed();
        float visible = bottom - top;
        float total = (float)list.size() * 72.0f;
        this.maxScroll = Math.max(0.0f, total - visible);
        this.scroll = Math.min(this.scroll, this.maxScroll);
        hits.clip(px, top, pw, visible);
        for (int i = 0; i < list.size(); ++i) {
            float y = top + (float)i * 72.0f - this.scroll;
            if (y + 64.0f < top || y > bottom) continue;
            this.row(d, hits, list.get(i), px, y, pw, managed);
        }
        hits.unclip();
        if (list.isEmpty() && !this.loading) {
            d.textMid(MenuLang.text("account.empty"), px, top + 32.0f, Ds.BOLD, 18.0f, -1711803926);
        }
        Kit.button(d, hits, px, d.height - 40.0f - addH, pw, addH, MenuLang.text("account.add"), "plus", Kit.Look.GREEN, managed && !this.busy, new Runnable(){

            @Override
            public void run() {
                AccountsView.this.act("add", null);
            }
        });
        if (!managed) {
            d.textMid(MenuLang.text("account.err.no_launcher"), px, d.height - 40.0f - addH - 16.0f - 4.0f, Ds.BOLD, 14.0f, -1711803926);
        }
    }

    private void row(Ds d, Hits hits, final AccountEntry a, float x, float y, float w, boolean managed) {
        boolean hover;
        boolean bl = hover = hits.over(x, y, w, 64.0f) && !a.current && managed;
        d.plate(x, y, w, 64.0f, 5.0f, a.current ? -1587624371 : (hover ? -433578213 : -871100659), a.current ? -10566067 : 570418376, 2.0f, 0x14FFFFFF, 2.0f, 0x59000000, 4.0f);
        Heads.draw(d.canvas, a.nick, (x + 12.0f) * d.u, (y + 12.0f) * d.u, 40.0f * d.u);
        String nick = d.fit(a.nick, Ds.BOLD, 20.0f, w - 12.0f - 40.0f - 14.0f - 160.0f - 80.0f);
        d.textMid(nick, x + 66.0f, y + 32.0f, Ds.BOLD, 20.0f, -527894);
        float tx = x + 66.0f + d.measure(nick, Ds.BOLD, 20.0f) + 14.0f;
        d.icon(a.kind.icon(), tx, y + 32.0f - 8.0f, 16.0f, -1711803926);
        Kit.tag(d, tx + 22.0f, y + 32.0f, MenuLang.text(a.kind.langKey()), -1711803926, 0x22FFFFFF);
        if (a.current) {
            d.icon("check", x + w - 40.0f, y + 32.0f - 12.0f, 24.0f, -10566067);
        } else if (managed) {
            Kit.button(d, hits, x + w - 56.0f, y + 8.0f, 48.0f, 48.0f, null, "trash", Kit.Look.DARK, !this.busy, new Runnable(){

                @Override
                public void run() {
                    AccountsView.this.act("remove", a.id);
                }
            });
            hits.add(x, y, w - 64.0f, 64.0f, new Runnable(){

                @Override
                public void run() {
                    AccountsView.this.act("switch", a.id);
                }
            });
        }
    }
}

