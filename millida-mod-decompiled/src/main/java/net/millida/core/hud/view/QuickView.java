/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.Motion;

public abstract class QuickView {
    final Hud hud;
    final Host host;
    final Hits hits = new Hits();
    final Motion motion = new Motion();
    MenuLook look = new MenuLook(0.66f);
    private long openedAt;
    private String notice;
    private long noticeAt;
    int windowX;
    int windowY;
    int windowW;
    int windowH;

    QuickView(Hud hud, Host host) {
        this.hud = hud;
        this.host = host;
    }

    abstract float width();

    abstract float height();

    abstract String title();

    abstract void body(HudCanvas var1, float var2, float var3, float var4, float var5, int var6, int var7, long var8);

    float hover(String key, boolean over, long now) {
        return this.motion.to(key, over ? 1.0f : 0.0f, now, 120L);
    }

    void say(String text) {
        this.notice = text;
        this.noticeAt = System.currentTimeMillis();
    }

    public synchronized void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        this.hits.clear();
        Theme theme = this.hud.theme();
        this.motion.frame(theme, false, now);
        if (this.openedAt == 0L) {
            this.openedAt = now;
        }
        float intro = theme.curve(Math.min(1.0f, (float)(now - this.openedAt) / 180.0f));
        Gfx.pushAlpha(intro);
        theme.backdrop(canvas, width, height);
        HudSettings settings = this.hud.settings();
        this.look = MenuLook.fit(width, height, settings != null && MenuLook.modern(settings.theme()), (float)(settings == null ? 100 : settings.menuScale()) / 100.0f);
        this.windowW = Math.min(width - 16, this.look.ui(this.width()));
        this.windowH = Math.min(height - 16, this.look.ui(this.height()));
        this.windowX = (width - this.windowW) / 2;
        this.windowY = (height - this.windowH) / 2;
        canvas.push();
        canvas.translate(0.0f, (1.0f - intro) * this.look.u(14.0f));
        this.look.window(canvas, this.windowX, this.windowY, this.windowW, this.windowH);
        float x = (float)this.windowX + this.look.u(24.0f);
        float w = (float)this.windowW - this.look.u(48.0f);
        float y = (float)this.windowY + this.look.u(20.0f);
        float logo = this.look.u(28.0f);
        Brand.draw(canvas, Brand.status(), x, y + this.look.u(4.0f), logo);
        float nameX = x + logo + this.look.u(12.0f);
        float nameW = Type.draw(canvas, "MILLIDA", nameX, y + (this.look.u(36.0f) - this.look.u(18.0f) * 1.2f) / 2.0f, Type.Face.BRAND, this.look.u(18.0f), -1183762);
        Type.draw(canvas, this.title(), nameX + nameW + this.look.u(16.0f), y + this.look.u(10.0f), Type.Face.BOLD, this.look.u(14.0f), -1460801554);
        float close = this.look.u(34.0f);
        float cx = x + w - close;
        boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(y), Math.round(close), Math.round(close));
        this.look.iconButton(canvas, cx, y, close, close, "x", this.hover("q:close", over, now), false);
        this.hits.add(Math.round(cx), Math.round(y), Math.round(close), Math.round(close), new Runnable(){

            @Override
            public void run() {
                QuickView.this.host.close();
            }
        });
        this.body(canvas, x, y + this.look.u(56.0f), w, (float)(this.windowY + this.windowH) - this.look.u(20.0f), mouseX, mouseY, now);
        canvas.pop();
        this.toast(canvas, width, (float)(this.windowY + this.windowH) - this.look.u(24.0f), now);
        Gfx.popAlpha();
    }

    private void toast(HudCanvas canvas, int width, float y, long now) {
        if (this.notice == null || now - this.noticeAt > 2400L) {
            return;
        }
        float fade = Math.min(1.0f, Math.min((float)(now - this.noticeAt) / 160.0f, (float)(2400L - (now - this.noticeAt)) / 300.0f));
        Gfx.pushAlpha(fade);
        float size = this.look.u(13.0f);
        float w = Type.width(canvas, this.notice, Type.Face.BOLD, size) + this.look.u(40.0f);
        float h = this.look.u(40.0f);
        this.look.toast(canvas, ((float)width - w) / 2.0f, y - h, w, h);
        Type.draw(canvas, this.notice, ((float)width - w) / 2.0f + this.look.u(20.0f), y - h + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -1183762);
        Gfx.popAlpha();
    }

    public synchronized boolean click(int x, int y, int button) {
        if (!Hits.over(x, y, this.windowX, this.windowY, this.windowW, this.windowH)) {
            this.host.close();
            return true;
        }
        this.clicked();
        this.hits.click(x, y, button);
        return true;
    }

    void clicked() {
    }

    public synchronized boolean scroll(int x, int y, double amount) {
        return false;
    }

    public synchronized boolean type(char character) {
        return false;
    }

    public synchronized boolean backspace() {
        return false;
    }

    public synchronized boolean key(int code, boolean enter, int digit) {
        return false;
    }

    public synchronized void back() {
        if (!this.stepBack()) {
            this.host.close();
        }
    }

    boolean stepBack() {
        return false;
    }

    public static interface Host {
        public void close();
    }
}

