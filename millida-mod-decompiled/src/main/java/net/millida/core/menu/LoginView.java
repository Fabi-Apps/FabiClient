/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import net.millida.core.menu.Ds;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.MenuLogin;

final class LoginView {
    private static final float W = 460.0f;
    private final MenuApp app;
    private Runnable after;
    private String why = "menu23.login.why";

    LoginView(MenuApp app) {
        this.app = app;
    }

    void opened(Runnable next, String whyKey) {
        this.after = next;
        this.why = whyKey == null ? "menu23.login.why" : whyKey;
    }

    void render(Ds d) {
        MenuLogin login = this.app.login;
        if (this.app.feeds.signedIn()) {
            Runnable next = this.after;
            this.after = null;
            this.app.open(MenuApp.Page.MAIN);
            if (next != null) {
                next.run();
            }
            return;
        }
        boolean waiting = login.state() == MenuLogin.State.WAITING;
        boolean failed = login.state() == MenuLogin.State.FAILED;
        float h = waiting ? 404.0f : 332.0f;
        float cx = d.width / 2.0f;
        float x = cx - 230.0f;
        float y = Math.max(120.0f, d.height / 2.0f - h / 2.0f);
        d.plate(x, y, 460.0f, h, 10.0f, -233566451, 1207952584, 2.0f, 0x14FFFFFF, 2.0f, 0x59000000, 4.0f);
        float tile = 72.0f;
        d.plate(cx - tile / 2.0f, y + 28.0f, tile, tile, 5.0f, 559859277, -1285634483, 2.0f, 0, 0.0f, 0, 0.0f);
        d.icon("lock", cx - 18.0f, y + 28.0f + tile / 2.0f - 18.0f, 36.0f, -10566067);
        d.textMidCentered(MenuLang.text("menu23.login.title"), cx, y + 134.0f, Ds.BOLD, 26.0f, -527894);
        String line = d.fit(MenuLang.text(this.why), Ds.TEXT, 15.0f, 412.0f);
        d.textMidCentered(line, cx, y + 168.0f, Ds.TEXT, 15.0f, -1711803926);
        float by = y + 196.0f;
        if (waiting && !login.code().isEmpty()) {
            d.plate(x + 24.0f, by, 412.0f, 76.0f, 5.0f, -871757817, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            d.textMidCentered(login.code(), cx, by + 38.0f, Ds.BOLD, 40.0f, -10566067);
            d.textMidCentered(MenuLang.text("menu23.login.wait"), cx, by + 98.0f, Ds.TEXT, 14.0f, -1711803926);
            final String link = login.link();
            Kit.button(d, this.app.hits, x + 24.0f, by + 120.0f, 412.0f, 48.0f, MenuLang.text("menu23.login.again"), "ext", Kit.Look.DARK, !link.isEmpty(), new Runnable(){

                @Override
                public void run() {
                    ((LoginView)LoginView.this).app.host.openLink(link);
                }
            });
            by += 184.0f;
        } else if (!waiting) {
            if (failed) {
                d.textMidCentered(MenuLang.text("menu23.login.failed"), cx, by - 6.0f, Ds.TEXT, 14.0f, -38050);
            }
            Kit.button(d, this.app.hits, x + 24.0f, by + 8.0f, 412.0f, 56.0f, MenuLang.text("menu23.login.btn"), null, Kit.Look.GREEN, true, new Runnable(){

                @Override
                public void run() {
                    ((LoginView)LoginView.this).app.login.start();
                }
            });
            by += 76.0f;
        }
        Kit.button(d, this.app.hits, x + 24.0f, by, 412.0f, 48.0f, MenuLang.text("menu23.btn.back"), "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                LoginView.this.after = null;
                LoginView.this.app.back();
            }
        });
    }
}

