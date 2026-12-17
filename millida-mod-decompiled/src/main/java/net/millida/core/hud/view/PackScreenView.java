/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.io.File;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.DragScroll;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.InstalledPacks;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.Motion;
import net.millida.core.hud.view.PackBrowser;
import net.millida.core.i18n.Lang;
import net.millida.core.packs.PackCatalog;
import net.millida.core.packs.PackLibrary;
import net.millida.core.packs.PvpLibrary;
import net.millida.core.sound.UiSounds;

public final class PackScreenView {
    private final Hud hud;
    private final Host host;
    private final InstalledPacks installed;
    private final PackBrowser catalog;
    private final Hits hits = new Hits();
    private final Motion motion = new Motion();
    private MenuLook look = new MenuLook(0.66f);
    private int view;
    private PackBrowser pvp;
    private long frame;
    private long openedAt;
    private String notice;
    private long noticeAt;
    private int windowX;
    private int windowY;
    private int windowW;
    private int windowH;
    private int pressX;
    private int pressY;
    private final DragScroll dragScroll = new DragScroll(new DragScroll.Area(){

        @Override
        public int step(int x, int y) {
            PackBrowser browser = PackScreenView.this.active();
            return browser != null ? browser.wheelStep() : 0;
        }

        @Override
        public void turn(int x, int y, double amount) {
            PackScreenView.this.scroll(x, y, amount);
        }
    });

    public PackScreenView(Hud hud, final PackLibrary library, PackCatalog packs, String gameVersion, final Host host) {
        this.hud = hud;
        this.host = host;
        this.installed = new InstalledPacks(library, packs);
        PackBrowser.Host browsers = new PackBrowser.Host(){

            @Override
            public void close() {
                host.close();
            }

            @Override
            public void open(String url) {
                host.open(url);
            }

            @Override
            public File packFolder() {
                return library.folder();
            }

            @Override
            public String added(String fileName) {
                return library.added(fileName);
            }

            @Override
            public int resourceFormat() {
                return library.resourceFormat();
            }
        };
        this.catalog = new PackBrowser(hud, packs, gameVersion, browsers);
        PvpLibrary collection = PvpLibrary.find();
        if (collection != null) {
            this.pvp = new PackBrowser(hud, new PackCatalog(collection), gameVersion, browsers, collection);
        }
    }

    private PackBrowser active() {
        return this.view == 1 ? this.pvp : (this.view == 2 ? this.catalog : null);
    }

    MenuLook look() {
        return this.look;
    }

    Hits hits() {
        return this.hits;
    }

    Motion motion() {
        return this.motion;
    }

    long frame() {
        return this.frame;
    }

    void say(String text) {
        this.notice = text;
        this.noticeAt = System.currentTimeMillis();
    }

    int pressX() {
        return this.pressX;
    }

    int pressY() {
        return this.pressY;
    }

    void find(PackCatalog.Pack known, String query) {
        this.catalog.find(known, query);
        this.view = 2;
        UiSounds.tab();
    }

    float hover(String key, boolean over, long now) {
        return this.motion.to(key, over ? 1.0f : 0.0f, now, 120L);
    }

    public synchronized void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        this.hits.clear();
        ++this.frame;
        this.catalog.settle();
        if (this.pvp != null) {
            this.pvp.settle();
        }
        Theme theme = this.hud.theme();
        this.motion.frame(theme, false, now);
        if (this.openedAt == 0L) {
            this.openedAt = now;
        }
        float intro = theme.curve(Math.min(1.0f, (float)(now - this.openedAt) / 220.0f));
        Gfx.pushAlpha(intro);
        theme.backdrop(canvas, width, height);
        HudSettings settings = this.hud.settings();
        this.look = MenuLook.fit(width, height, settings != null && MenuLook.modern(settings.theme()), (float)(settings == null ? 100 : settings.menuScale()) / 100.0f);
        int ww = this.look.ui(1200.0f);
        int wh = this.look.ui(780.0f);
        int wx = (width - ww) / 2;
        int wy = (height - wh) / 2;
        this.windowX = wx;
        this.windowY = wy;
        this.windowW = ww;
        this.windowH = wh;
        canvas.push();
        canvas.translate(0.0f, (1.0f - intro) * this.look.u(16.0f));
        this.look.window(canvas, wx, wy, ww, wh);
        float x = (float)wx + this.look.u(24.0f);
        float w = this.look.u(1152.0f);
        this.titleBar(canvas, x, (float)wy + this.look.u(22.0f), w, mouseX, mouseY, now);
        float top = (float)wy + this.look.u(88.0f);
        float bottom = (float)(wy + wh) - this.look.u(22.0f);
        PackBrowser browser = this.active();
        if (browser != null) {
            browser.body(canvas, theme, this, x, top, w, bottom, mouseX, mouseY, now);
        } else {
            this.installed.body(canvas, this, x, top, w, bottom, mouseX, mouseY, now);
        }
        canvas.pop();
        this.toast(canvas, width, (float)(wy + wh) - this.look.u(30.0f), now);
        Gfx.popAlpha();
    }

    private void titleBar(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
        float logo = this.look.u(32.0f);
        Brand.draw(canvas, Brand.status(), x + this.look.u(2.0f), y + this.look.u(8.0f), logo);
        float nameX = x + this.look.u(2.0f) + logo + this.look.u(12.0f);
        float nameSize = this.look.u(20.0f);
        float nameW = Type.draw(canvas, "MILLIDA", nameX, y + (this.look.u(48.0f) - nameSize * 1.2f) / 2.0f, Type.Face.BRAND, nameSize, -1183762);
        Type.draw(canvas, "\u00ae", nameX + nameW + this.look.u(3.0f), y + this.look.u(14.0f), Type.Face.BRAND, this.look.u(10.0f), -1460801554);
        Type.draw(canvas, Lang.tr("packs.title"), nameX + nameW + this.look.u(25.0f), y + this.look.u(16.0f), Type.Face.BOLD, this.look.u(14.0f), -1460801554);
        this.switcher(canvas, x, y + this.look.u(4.0f), width, mouseX, mouseY, now);
    }

    private void switcher(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
        float sx;
        int[] nArray;
        String[] stringArray;
        String[] stringArray2;
        if (this.pvp != null) {
            String[] stringArray3 = new String[3];
            stringArray3[0] = Lang.tr("packs.tab.mine");
            stringArray3[1] = Lang.tr("packs.tab.pvp");
            stringArray2 = stringArray3;
            stringArray3[2] = Lang.tr("packs.tab.catalog");
        } else {
            String[] stringArray4 = new String[2];
            stringArray4[0] = Lang.tr("packs.tab.mine");
            stringArray2 = stringArray4;
            stringArray4[1] = Lang.tr("packs.tab.catalog");
        }
        String[] labels = stringArray2;
        if (this.pvp != null) {
            String[] stringArray5 = new String[3];
            stringArray5[0] = "folder";
            stringArray5[1] = "sword";
            stringArray = stringArray5;
            stringArray5[2] = "bag";
        } else {
            String[] stringArray6 = new String[2];
            stringArray6[0] = "folder";
            stringArray = stringArray6;
            stringArray6[1] = "bag";
        }
        String[] icons = stringArray;
        if (this.pvp != null) {
            int[] nArray2 = new int[3];
            nArray2[0] = 0;
            nArray2[1] = 1;
            nArray = nArray2;
            nArray2[2] = 2;
        } else {
            int[] nArray3 = new int[2];
            nArray3[0] = 0;
            nArray = nArray3;
            nArray3[1] = 2;
        }
        int[] targets = nArray;
        float h = this.look.u(36.0f);
        float size = this.look.u(13.5f);
        float icon = this.look.u(18.0f);
        float pad = this.look.u(6.0f);
        float gap = this.look.u(8.0f);
        float[] widths = new float[labels.length];
        float total = -gap;
        for (int i = 0; i < labels.length; ++i) {
            widths[i] = this.look.u(38.0f) + icon + Type.width(canvas, labels[i], Type.Face.BOLD, size);
            total += widths[i] + gap;
        }
        float cx = sx = x + (width - total) / 2.0f;
        for (int i = 0; i < labels.length; ++i) {
            final int target = targets[i];
            float w = widths[i];
            float sy = y + this.look.u(6.0f);
            boolean on = this.view == target;
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(sy), Math.round(w), Math.round(h));
            float lit = this.hover("tab:" + target, over, now);
            this.look.switchTab(canvas, cx, sy, w, h, on, lit);
            int ink = on ? MenuLook.ACCENT : MenuLook.mix(-2131890194, -1183762, lit);
            float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
            float ix = cx + this.look.u(16.0f);
            boolean colour = "bag".equals(icons[i]) || "sword".equals(icons[i]) || "folder".equals(icons[i]);
            Gfx.pushAlpha(on ? 1.0f : 0.75f + 0.25f * lit);
            PxArt.icon(canvas, icons[i], ix, sy + (h - icon) / 2.0f - lift, icon, !colour, ink);
            Gfx.popAlpha();
            Type.draw(canvas, labels[i], ix + icon + this.look.u(10.0f), sy + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, ink);
            this.hits.add(Math.round(cx), Math.round(sy), Math.round(w), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    if (PackScreenView.this.view != target) {
                        UiSounds.tab();
                    }
                    PackScreenView.this.view = target;
                }
            });
            cx += w + gap;
        }
    }

    private float chipWidth(HudCanvas canvas, String label, String count) {
        float lw = Type.width(canvas, label, Type.Face.BOLD, this.look.u(13.0f));
        float cw = count == null ? 0.0f : Type.width(canvas, count, Type.Face.REGULAR, this.look.u(13.0f)) + this.look.u(10.0f);
        return this.look.u(32.0f) + lw + cw;
    }

    private void tab(HudCanvas canvas, float x, float y, String label, String count, boolean on, int mouseX, int mouseY, long now, final int target) {
        float w = this.look.chip(canvas, x, y, label, count, on, 0.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), this.look.ui(34.0f));
        float lit = this.hover("tab:" + target, over, now);
        if (lit > 0.01f) {
            Gfx.pushAlpha(lit);
            this.look.chip(canvas, x, y, label, count, on, 1.0f);
            Gfx.popAlpha();
        }
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), this.look.ui(34.0f), new Runnable(){

            @Override
            public void run() {
                if (PackScreenView.this.view != target) {
                    UiSounds.tab();
                }
                PackScreenView.this.view = target;
            }
        });
    }

    private void toast(HudCanvas canvas, int width, float y, long now) {
        if (this.notice == null || now - this.noticeAt > 2600L) {
            return;
        }
        float fade = Math.min(1.0f, Math.min((float)(now - this.noticeAt) / 160.0f, (float)(2600L - (now - this.noticeAt)) / 300.0f));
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
            this.installed.done();
            return true;
        }
        this.pressX = x;
        this.pressY = y;
        PackBrowser browser = this.active();
        if (browser != null && browser.press(x, y)) {
            return true;
        }
        this.dragScroll.press(x, y, button, new DragScroll.Press(){

            @Override
            public boolean run(int px, int py, int pressed) {
                PackScreenView.this.catalog.clicked();
                if (PackScreenView.this.pvp != null) {
                    PackScreenView.this.pvp.clicked();
                }
                PackScreenView.this.installed.clicked();
                PackScreenView.this.hits.click(px, py, pressed);
                return true;
            }
        });
        return true;
    }

    public synchronized boolean drag(int x, int y) {
        if (this.dragScroll.drag(x, y)) {
            return true;
        }
        PackBrowser browser = this.active();
        return browser != null ? browser.drag(x, y) : this.installed.drag(x, y);
    }

    public synchronized void release(int x, int y) {
        this.dragScroll.release();
        PackBrowser browser = this.active();
        if (browser != null) {
            browser.release();
        } else {
            this.installed.release(x, y);
        }
    }

    public synchronized boolean scroll(int x, int y, double amount) {
        PackBrowser browser = this.active();
        return browser != null ? browser.scroll(x, y, amount) : this.installed.scroll(x, y, amount);
    }

    public synchronized boolean type(char character) {
        PackBrowser browser = this.active();
        return browser != null ? browser.type(character) : this.installed.type(character);
    }

    public synchronized boolean backspace() {
        PackBrowser browser = this.active();
        return browser != null ? browser.backspace() : this.installed.backspace();
    }

    public synchronized boolean key(int code, boolean enter, int arrow) {
        PackBrowser browser = this.active();
        return browser != null ? browser.key(code, enter, arrow) : this.installed.key(enter);
    }

    public synchronized boolean back() {
        PackBrowser browser = this.active();
        if (browser != null ? browser.back() : this.installed.back()) {
            return true;
        }
        this.installed.done();
        return true;
    }

    public synchronized void showCatalog() {
        this.view = 2;
    }

    public static interface Host {
        public void close();

        public void open(String var1);
    }
}

