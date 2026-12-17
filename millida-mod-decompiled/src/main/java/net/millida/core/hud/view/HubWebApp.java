/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.hud.Clipboard;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubLinks;
import net.millida.core.hud.view.HubNotesApp;
import net.millida.core.hud.view.HubWindow;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;
import net.millida.core.web.Web;
import net.millida.core.web.WebBundle;
import net.millida.core.web.WebCursor;
import net.millida.core.web.WebEngine;
import net.millida.core.web.WebHandoff;

final class HubWebApp
extends HubApp {
    static final int MAX_TABS = 8;
    static final int MAX_HISTORY = 50;
    static final int MAX_ADDRESS = 2048;
    static final String HOME = "";
    static final String UNKNOWN = "about:invalid";
    static final String[][] BOOKMARKS = new String[][]{{"millida.net", "https://millida.net/", "star"}, {"YouTube", "https://www.youtube.com/", "play"}, {"hub.web.bm_wiki", "https://ru.minecraft.wiki/", "book"}};
    static final String[][] PERMISSIONS = new String[][]{{"notifications", "bell"}, {"microphone", "mic"}, {"camera", "cam"}, {"geolocation", "map"}, {"popups", "ext"}};
    static final String ASK = "ask";
    static final String ALLOW = "allow";
    static final String BLOCK = "block";
    private static final int BACKSPACE_GLFW = 259;
    private static final int BACKSPACE_LWJGL = 14;
    private static final long LOADING_CYCLE_MILLIS = 1200L;
    private static final float LOADING_SPAN = 0.3f;
    private static final long HANDOFF_WAIT_MILLIS = 4000L;
    private boolean handedOff;
    private final List<Tab> tabs = new ArrayList<Tab>();
    private final Map<String, Map<String, String>> permissions = new HashMap<String, Map<String, String>>();
    private int current;
    private String address = "";
    private boolean addressFocus;
    private boolean pageFocus;
    private boolean pagePressed;
    private boolean siteOpen;
    private float lockX;
    private float lockY;
    private int dragFrom = -1;
    private int dragTo = -1;
    private float dragStartX;
    private float dragX;
    private boolean dragging;
    private int tabSerial;
    private float pageX;
    private float pageY;
    private float pageW;
    private float pageH;
    private WebEngine.Menu menu;
    private Tab menuOn;
    private WebEngine.Page hovered;

    HubWebApp() {
        super("web", "hub.app.web", "h-web", -9667329, 1040, 680);
        this.tabs.add(new Tab(++this.tabSerial));
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return HubWindow.centred(hubWidth, hubHeight, Math.min(1040, hubWidth - 120), Math.min(680, hubHeight - 220), 1);
    }

    private Tab tab() {
        this.current = Math.max(0, Math.min(this.current, this.tabs.size() - 1));
        return this.tabs.get(this.current);
    }

    @Override
    void hidden() {
        this.addressFocus = false;
        this.focusPage(false);
        this.hover(null);
        this.siteOpen = false;
        this.menu = null;
        this.release();
    }

    @Override
    void closed() {
        this.hidden();
        for (Tab each : this.tabs) {
            if (each.page == null) continue;
            each.page.close();
            each.page = null;
        }
    }

    @Override
    void render(HubFrame frame, int x, int y, int width, int height) {
        WebEngine.Menu opened;
        String asked;
        float cy = y;
        this.tabsRow(frame, x, cy, width);
        this.bar(frame, x, cy += frame.u(34.0f) + frame.u(8.0f), width);
        cy += frame.u(36.0f) + frame.u(8.0f);
        Tab tab = this.tab();
        String url = tab.url();
        String string = asked = tab.page == null ? null : tab.page.askedPermission();
        if (asked != null && Web.millida(tab.page.url()) && Web.messenger(tab.page.popupTarget())) {
            HubWebApp.openMessenger(frame, tab, asked);
            asked = null;
        }
        if (!(asked == null || asked.isEmpty() || HOME.equals(url) || UNKNOWN.equals(url))) {
            this.ask(frame, tab, asked, x, cy, width);
            cy += frame.u(46.0f) + frame.u(8.0f);
        }
        this.bookmarks(frame, x, cy, width);
        float viewH = (float)(y + height) - (cy += frame.u(26.0f) + frame.u(8.0f));
        this.page(frame, tab, x, cy, width, viewH);
        WebEngine.Menu menu = opened = tab.page == null ? null : tab.page.menu();
        if (opened != null) {
            this.menu = opened;
            this.menuOn = tab;
            this.siteOpen = false;
        }
        if (this.siteOpen) {
            this.site(frame, tab);
        }
        if (this.menu != null && this.menuOn != tab) {
            this.menu = null;
        }
        if (this.menu != null) {
            this.contextMenu(frame, tab, this.menu, x, y, width, height);
        }
    }

    private void contextMenu(HubFrame frame, final Tab tab, final WebEngine.Menu shown, float areaX, float areaY, float areaW, float areaH) {
        frame.hit(areaX, areaY, areaW, areaH, new Runnable(){

            @Override
            public void run() {
                HubWebApp.this.menu = null;
            }
        });
        float pad = frame.u(6.0f);
        float rowH = frame.u(32.0f);
        float gap = frame.u(9.0f);
        float w = frame.u(240.0f);
        float h = pad * 2.0f;
        for (WebEngine.Menu.Item item : shown.items) {
            h += rowH + (item.groupStart ? gap : 0.0f);
        }
        float x = this.pageX + shown.x;
        float y = this.pageY + shown.y;
        if (x + w > areaX + areaW) {
            x -= w;
        }
        if (y + h > areaY + areaH) {
            y -= h;
        }
        x = Math.max(areaX, Math.min(areaX + areaW - w, x));
        y = Math.max(areaY, Math.min(areaY + areaH - h, y));
        frame.look.popup(frame.canvas, x, y, w, h);
        frame.hit(x, y, w, h, new Runnable(){

            @Override
            public void run() {
            }
        });
        float size = frame.u(13.0f);
        float ry = y + pad;
        for (int i = 0; i < shown.items.size(); ++i) {
            final WebEngine.Menu.Item item = shown.items.get(i);
            if (item.groupStart) {
                frame.line(x + pad, ry + (gap - frame.u(1.0f)) / 2.0f, w - pad * 2.0f);
                ry += gap;
            }
            boolean over = item.enabled && frame.over(x + pad, ry, w - pad * 2.0f, rowH);
            frame.look.popupRow(frame.canvas, x + pad, ry, w - pad * 2.0f, rowH, false, frame.hover("hub:web:menu:" + item.command, over));
            frame.text(Lang.tr("hub.web.menu_" + item.command), x + pad + frame.u(10.0f), ry + (rowH - size * 1.2f) / 2.0f, size, item.enabled ? -1183762 : -2131890194);
            if (item.enabled) {
                frame.hit(x + pad, ry, w - pad * 2.0f, rowH, new Runnable(){

                    @Override
                    public void run() {
                        HubWebApp.this.menuCommand(tab, shown, item.command);
                    }
                });
            }
            ry += rowH;
        }
    }

    private void menuCommand(Tab tab, WebEngine.Menu shown, String command) {
        this.menu = null;
        if ("back".equals(command)) {
            this.back(tab);
        } else if ("forward".equals(command)) {
            this.forward(tab);
        } else if ("reload".equals(command)) {
            if (tab.page != null) {
                tab.page.reload();
            }
        } else if ("open_link".equals(command)) {
            this.openBeside(shown.link);
        } else if ("open_image".equals(command)) {
            this.openBeside(shown.image);
        } else if ("copy_link".equals(command)) {
            Clipboard.set(shown.link);
        } else if ("copy_image".equals(command)) {
            Clipboard.set(shown.image);
        } else if (tab.page != null) {
            this.focusPage(true);
            tab.page.edit(command);
        }
    }

    private void openBeside(String raw) {
        String url = Web.normalize(raw);
        if (url == null) {
            return;
        }
        if (this.tabs.size() >= 8) {
            this.go(url);
            return;
        }
        Tab added = new Tab(++this.tabSerial);
        added.history.add(url);
        added.index = added.history.size() - 1;
        this.tabs.add(this.current + 1, added);
    }

    private void tabsRow(HubFrame frame, float x, float y, float w) {
        float h = frame.u(32.0f);
        float plus = frame.u(28.0f);
        float room = w - plus - frame.u(4.0f);
        float gap = frame.u(4.0f);
        int count = this.tabs.size();
        float each = Math.min(frame.u(200.0f), (room - gap * (float)(count - 1)) / (float)Math.max(1, count));
        float step = each + gap;
        boolean moving = this.dragging && this.dragFrom >= 0 && this.dragFrom < count;
        float grabbed = 0.0f;
        if (moving) {
            grabbed = Math.max(0.0f, Math.min(step * (float)(count - 1), step * (float)this.dragFrom + this.dragX - this.dragStartX));
            this.dragTo = Math.max(0, Math.min(count - 1, Math.round(grabbed / step)));
        }
        for (int i = 0; i < count; ++i) {
            String key = "hub:web:tab:x:" + this.tabs.get((int)i).serial;
            if (moving && i == this.dragFrom) {
                frame.snap(key, grabbed);
                continue;
            }
            this.drawTab(frame, i, x + frame.ease(key, step * (float)this.slot(i, moving)), y, each, h, count > 1);
        }
        if (moving) {
            this.drawTab(frame, this.dragFrom, x + grabbed, y, each, h, count > 1);
        }
        if (count < 8) {
            frame.glyphButton(x + step * (float)count, y + (h - plus) / 2.0f, plus, "plus", false, "hub:web:new", new Runnable(){

                @Override
                public void run() {
                    HubWebApp.this.tabs.add(new Tab(++HubWebApp.this.tabSerial));
                    HubWebApp.this.select(HubWebApp.this.tabs.size() - 1);
                    HubWebApp.this.addressFocus = true;
                    HubWebApp.this.address = HubWebApp.HOME;
                }
            });
        }
    }

    private int slot(int index, boolean moving) {
        if (!moving) {
            return index;
        }
        if (this.dragFrom < this.dragTo && index > this.dragFrom && index <= this.dragTo) {
            return index - 1;
        }
        if (this.dragTo < this.dragFrom && index >= this.dragTo && index < this.dragFrom) {
            return index + 1;
        }
        return index;
    }

    private void drawTab(HubFrame frame, final int index, float tx, float y, float each, float h, boolean closable) {
        Tab item = this.tabs.get(index);
        boolean on = index == this.current;
        boolean over = frame.over(tx, y, each, h);
        float lit = frame.hover("hub:web:tab:" + index, over);
        int fill = on ? (frame.modern() ? -13947856 : -14013392) : MenuLook.mix(frame.modern() ? -15855856 : -15461097, frame.modern() ? -14474201 : -14737373, lit);
        frame.plate(tx, y, each, h, fill);
        String url = item.url();
        float icon = frame.u(14.0f);
        if (HubWebApp.loading(item)) {
            frame.spinner(tx + frame.u(10.0f) + icon / 2.0f, y + h / 2.0f, icon / 2.0f - frame.u(1.0f), on ? -1183762 : -1460801554);
        } else {
            frame.icon(HOME.equals(url) ? "star" : "link", tx + frame.u(10.0f), y + (h - icon) / 2.0f, icon, on ? -1183762 : -1460801554);
        }
        float close = frame.u(18.0f);
        float labelX = tx + frame.u(10.0f) + icon + frame.u(8.0f);
        float labelW = each - (labelX - tx) - (closable ? close + frame.u(6.0f) : frame.u(8.0f));
        frame.bold(frame.fit(this.title(item), frame.u(12.0f), true, labelW), labelX, y + (h - frame.u(12.0f) * 1.2f) / 2.0f, frame.u(12.0f), on ? -1183762 : -1460801554);
        final float startX = frame.mouseX;
        frame.hit(tx, y, each, h, new Hits.Action(){

            @Override
            public void run(int button) {
                if (button == 2) {
                    HubWebApp.this.closeTab(index);
                    return;
                }
                HubWebApp.this.select(index);
                if (button == 0) {
                    HubWebApp.this.dragFrom = index;
                    HubWebApp.this.dragTo = index;
                    HubWebApp.this.dragStartX = startX;
                    HubWebApp.this.dragX = startX;
                    HubWebApp.this.dragging = false;
                }
            }
        });
        if (closable) {
            frame.glyphButton(tx + each - close - frame.u(6.0f), y + (h - close) / 2.0f, close, "x", false, "hub:web:close:" + index, new Runnable(){

                @Override
                public void run() {
                    HubWebApp.this.closeTab(index);
                }
            });
        }
    }

    private void bar(HubFrame frame, float x, float y, float w) {
        String shown;
        String url;
        final Tab tab = this.tab();
        float size = frame.u(36.0f);
        frame.iconButton(x, y, size, "arrow-l", "hub:web:back", new Runnable(){

            @Override
            public void run() {
                HubWebApp.this.back(tab);
            }
        });
        frame.iconButton(x + size + frame.u(6.0f), y, size, "arrow-r", "hub:web:forward", new Runnable(){

            @Override
            public void run() {
                HubWebApp.this.forward(tab);
            }
        });
        final boolean loading = HubWebApp.loading(tab);
        frame.iconButton(x + (size + frame.u(6.0f)) * 2.0f, y, size, loading ? "x" : "restart", "hub:web:reload", new Runnable(){

            @Override
            public void run() {
                if (tab.page == null) {
                    return;
                }
                if (loading) {
                    tab.page.stop();
                } else {
                    tab.page.reload();
                }
            }
        });
        float fx = x + (size + frame.u(6.0f)) * 3.0f;
        float fw = x + w - fx;
        frame.look.fieldBox(frame.canvas, fx, y, fw, size, this.addressFocus);
        if (loading) {
            this.loadingBar(frame, fx, y + size + frame.u(3.0f), fw);
        }
        boolean real = !HOME.equals(url = tab.url()) && !UNKNOWN.equals(url);
        float icon = frame.u(14.0f);
        float lockSize = frame.u(28.0f);
        float lx = fx + frame.u(4.0f);
        float ly = y + (size - lockSize) / 2.0f;
        if (real) {
            boolean secure = Web.secure(url);
            this.lockX = lx;
            this.lockY = y + size + frame.u(4.0f);
            frame.glyphButton(lx, ly, lockSize, secure ? "lock" : "alert", this.siteOpen, "hub:web:lock", new Runnable(){

                @Override
                public void run() {
                    HubWebApp.this.siteOpen = !HubWebApp.this.siteOpen;
                }
            });
        } else {
            frame.icon("search", lx + (lockSize - icon) / 2.0f, y + (size - icon) / 2.0f, icon, -2131890194);
        }
        float tx = lx + lockSize + frame.u(6.0f);
        float tw = fx + fw - tx - frame.u(12.0f);
        float textSize = frame.u(13.0f);
        float ty = y + (size - textSize * 1.2f) / 2.0f;
        String string = this.addressFocus ? this.address : (shown = real ? url : HOME);
        if (shown.isEmpty()) {
            frame.text(frame.fit(Lang.tr("hub.web.address"), textSize, false, tw), tx, ty, textSize, -2131890194);
        } else {
            String visible = this.addressFocus ? this.tail(frame, shown, textSize, tw) : frame.fit(shown, textSize, false, tw);
            float drawn = frame.text(visible, tx, ty, textSize, -1183762);
            if (this.addressFocus && frame.live && frame.now / 500L % 2L == 0L) {
                frame.rect(tx + drawn + frame.u(1.0f), ty, frame.u(2.0f), textSize * 1.2f, -1183762);
            }
        }
        if (this.addressFocus && shown.isEmpty() && frame.live && frame.now / 500L % 2L == 0L) {
            frame.rect(tx, ty, frame.u(2.0f), textSize * 1.2f, -1183762);
        }
        frame.hit(tx, y, fx + fw - tx, size, new Runnable(){

            @Override
            public void run() {
                if (!HubWebApp.this.addressFocus) {
                    String now = HubWebApp.this.tab().url();
                    HubWebApp.this.address = HubWebApp.HOME.equals(now) || HubWebApp.UNKNOWN.equals(now) ? HubWebApp.HOME : now;
                }
                HubWebApp.this.addressFocus = true;
                HubWebApp.this.focusPage(false);
                HubWebApp.this.siteOpen = false;
            }
        });
    }

    private static boolean loading(Tab item) {
        return item.page != null && item.page.loading();
    }

    private void loadingBar(HubFrame frame, float x, float y, float w) {
        float h = frame.u(2.0f);
        float run = (float)(frame.now % 1200L) / 1200.0f;
        float span = w * 0.3f;
        float from = Math.max(x, x - span + (w + span) * run);
        float to = Math.min(x + w, x - span + (w + span) * run + span);
        if (to > from) {
            frame.rect(from, y, to - from, h, this.colour());
        }
    }

    private String tail(HubFrame frame, String text, float size, float width) {
        int from;
        if (frame.width(text, size, false) <= width) {
            return text;
        }
        for (from = 0; from < text.length() - 1 && frame.width(text.substring(from), size, false) > width; ++from) {
        }
        return text.substring(from);
    }

    private void ask(final HubFrame frame, final Tab tab, final String permission, float x, float y, float w) {
        float h = frame.u(46.0f);
        frame.plate(x, y, w, h, frame.modern() ? -15066339 : -14474201);
        float icon = frame.u(18.0f);
        frame.icon(HubWebApp.permissionIcon(permission), x + frame.u(14.0f), y + (h - icon) / 2.0f, icon, this.colour());
        String allow = Lang.tr("hub.web.allow");
        String block = Lang.tr("hub.web.block");
        float aw = frame.buttonWidth(allow);
        float bw = frame.buttonWidth(block);
        float later = frame.u(26.0f);
        float right = aw + bw + later + frame.u(16.0f);
        float tx = x + frame.u(14.0f) + icon + frame.u(12.0f);
        float tw = w - (tx - x) - right - frame.u(12.0f);
        String host = Web.host(tab.url());
        frame.bold(frame.fit(Lang.tr("hub.web.asks", host), frame.u(13.0f), true, tw), tx, y + frame.u(6.0f), frame.u(13.0f), -1183762);
        frame.text(frame.fit(Lang.tr("hub.web.perm_ask_" + permission), frame.u(11.0f), false, tw), tx, y + frame.u(6.0f) + frame.u(13.0f) * 1.3f, frame.u(11.0f), -2131890194);
        float bx = x + w - frame.u(8.0f) - later - frame.u(8.0f) - aw - frame.u(6.0f) - bw;
        float by = y + (h - frame.u(30.0f)) / 2.0f;
        frame.button(bx, by, bw, frame.u(30.0f), block, MenuLook.Kind.DARK, "hub:web:ask:block", new Runnable(){

            @Override
            public void run() {
                HubWebApp.this.decide(tab, permission, HubWebApp.BLOCK);
            }
        });
        frame.button(bx + bw + frame.u(6.0f), by, aw, frame.u(30.0f), allow, MenuLook.Kind.GREEN, "hub:web:ask:allow", new Runnable(){

            @Override
            public void run() {
                if (tab.page != null && Web.messenger(tab.page.popupTarget())) {
                    HubWebApp.openMessenger(frame, tab, permission);
                    return;
                }
                HubWebApp.this.decide(tab, permission, HubWebApp.ALLOW);
            }
        });
        frame.glyphButton(x + w - frame.u(8.0f) - later, y + (h - later) / 2.0f, later, "x", false, "hub:web:ask:later", new Runnable(){

            @Override
            public void run() {
                if (tab.page != null) {
                    tab.page.answer(permission, false);
                }
            }
        });
    }

    private static void openMessenger(HubFrame frame, Tab tab, String permission) {
        String target = tab.page.popupTarget();
        tab.page.answer(permission, false);
        if (!HubLinks.open(target)) {
            frame.say(Lang.tr("hub.web.external_failed"));
        }
    }

    private void decide(Tab tab, String permission, String verdict) {
        this.site(Web.host(tab.url())).put(permission, verdict);
        if (tab.page != null) {
            tab.page.answer(permission, ALLOW.equals(verdict));
        }
    }

    private void bookmarks(HubFrame frame, float x, float y, float w) {
        float h = frame.u(26.0f);
        float bx = x;
        for (final String[] mark : BOOKMARKS) {
            String name = HubWebApp.bookmarkName(mark);
            float icon = frame.u(14.0f);
            float bw = frame.u(8.0f) + icon + frame.u(6.0f) + frame.width(name, frame.u(12.0f), true) + frame.u(8.0f);
            if (bx + bw > x + w) break;
            boolean over = frame.over(bx, y, bw, h);
            float lit = frame.hover("hub:web:bm:" + mark[1], over);
            if (lit > 0.0f) {
                frame.plate(bx, y, bw, h, Math.round(lit * 16.0f) << 24 | 0xFFFFFF);
            }
            frame.icon(mark[2], bx + frame.u(8.0f), y + (h - icon) / 2.0f, icon, MenuLook.mix(-1460801554, -1183762, lit));
            frame.bold(name, bx + frame.u(8.0f) + icon + frame.u(6.0f), y + (h - frame.u(12.0f) * 1.2f) / 2.0f, frame.u(12.0f), MenuLook.mix(-1460801554, -1183762, lit));
            frame.hit(bx, y, bw, h, new Runnable(){

                @Override
                public void run() {
                    HubWebApp.this.go(mark[1]);
                }
            });
            bx += bw + frame.u(4.0f);
        }
    }

    private static String bookmarkName(String[] mark) {
        return mark[0].startsWith("hub.") ? Lang.tr(mark[0]) : mark[0];
    }

    private void page(HubFrame frame, Tab tab, float x, float y, float w, float h) {
        this.pageX = x;
        this.pageY = y;
        this.pageW = w;
        this.pageH = h;
        String url = tab.url();
        frame.plate(x, y, w, h, -15790063);
        if (UNKNOWN.equals(url)) {
            frame.empty(x, y, w, h, "alert", Lang.tr("hub.web.bad_title"), Lang.tr("hub.web.bad_hint"));
            return;
        }
        if (HOME.equals(url)) {
            this.home(frame, x, y, w, h);
            return;
        }
        WebEngine engine = Web.engine();
        if (engine != null && engine.stage() == WebEngine.Stage.READY) {
            if (tab.handoffFor != null) {
                String load = tab.handoffLoad;
                if (load == null && System.currentTimeMillis() - tab.handoffSince > 4000L) {
                    load = tab.handoffFor;
                }
                if (load == null) {
                    frame.empty(x, y, w, h, "link", Lang.tr("hub.web.loading"), Web.host(url));
                    return;
                }
                this.handedOff |= !load.equals(tab.handoffFor);
                tab.cancelHandoff();
                if (tab.page == null) {
                    tab.page = engine.open(load);
                } else {
                    tab.page.load(load);
                }
            }
            if (tab.page == null) {
                tab.page = engine.open(url);
            }
            if (tab.page != null) {
                if (frame.over(x, y, w, h)) {
                    this.hover(tab.page);
                    tab.page.mouseMoved((float)frame.mouseX - x, (float)frame.mouseY - y);
                } else {
                    this.hover(null);
                }
                if (!tab.page.draw(frame.canvas, x, y, w, h)) {
                    frame.empty(x, y, w, h, "link", Lang.tr("hub.web.loading"), Web.host(url));
                }
                return;
            }
        }
        this.missing(frame, engine, url, x, y, w, h);
    }

    private void home(HubFrame frame, float x, float y, float w, float h) {
        float pad = frame.u(24.0f);
        frame.caption(Lang.tr("hub.web.bookmarks"), x + pad, y + pad);
        float top = y + pad + frame.u(24.0f);
        float gap = frame.u(8.0f);
        int columns = Math.max(1, (int)((w - pad * 2.0f + gap) / (frame.u(170.0f) + gap)));
        float tw = (w - pad * 2.0f - gap * (float)(columns - 1)) / (float)columns;
        float th = frame.u(96.0f);
        for (int i = 0; i < BOOKMARKS.length; ++i) {
            final String[] mark = BOOKMARKS[i];
            float tx = x + pad + (float)(i % columns) * (tw + gap);
            float ty = top + (float)(i / columns) * (th + gap);
            boolean over = frame.over(tx, ty, tw, th);
            float lit = frame.hover("hub:web:tile:" + mark[1], over);
            frame.plate(tx, ty, tw, th, MenuLook.mix(frame.modern() ? -15066339 : -14474201, frame.modern() ? -14671580 : -14013650, lit));
            float plate = frame.u(36.0f);
            frame.plate(tx + frame.u(14.0f), ty + frame.u(14.0f), plate, plate, this.colour());
            float icon = frame.u(22.0f);
            frame.icon(mark[2], tx + frame.u(14.0f) + (plate - icon) / 2.0f, ty + frame.u(14.0f) + (plate - icon) / 2.0f, icon, -1);
            float ny = ty + frame.u(14.0f) + plate + frame.u(8.0f);
            frame.bold(frame.fit(HubWebApp.bookmarkName(mark), frame.u(13.0f), true, tw - frame.u(28.0f)), tx + frame.u(14.0f), ny, frame.u(13.0f), -1183762);
            frame.text(frame.fit(mark[1].replaceFirst("^https://", HOME), frame.u(11.0f), false, tw - frame.u(28.0f)), tx + frame.u(14.0f), ny + frame.u(13.0f) * 1.3f, frame.u(11.0f), -2131890194);
            frame.hit(tx, ty, tw, th, new Runnable(){

                @Override
                public void run() {
                    HubWebApp.this.go(mark[1]);
                }
            });
        }
    }

    private void missing(final HubFrame frame, final WebEngine engine, final String url, float x, float y, float w, float h) {
        String hint;
        String title;
        WebEngine.Stage stage;
        WebEngine.Stage stage2 = stage = engine == null ? WebEngine.Stage.MISSING : engine.stage();
        if (stage == WebEngine.Stage.INSTALLING) {
            float done = engine.progress();
            title = done < 0.0f ? Lang.tr("hub.web.starting") : Lang.tr("hub.web.installing", Math.round(done));
            hint = Lang.tr("hub.web.installing_hint");
        } else if (stage == WebEngine.Stage.RESTART) {
            String reason = engine.failure();
            title = Lang.tr("hub.web.restart");
            hint = Lang.tr(reason == null || reason.isEmpty() ? "hub.web.restart_hint" : reason);
        } else if (stage == WebEngine.Stage.FAILED) {
            String reason = engine.failure();
            title = Lang.tr("hub.web.install_failed");
            hint = Lang.tr(reason == null || reason.isEmpty() ? "hub.web.install_failed_hint" : reason);
        } else if (engine == null) {
            title = Lang.tr("hub.web.outside", Web.host(url));
            hint = Lang.tr("hub.web.outside_hint");
        } else {
            title = Lang.tr("hub.web.missing", Web.host(url));
            hint = Lang.tr(engine == null ? "hub.web.unsupported_hint" : "hub.web.missing_hint");
        }
        float buttons = frame.u(34.0f) + frame.u(16.0f);
        frame.empty(x, y, w, h - buttons, "link", title, hint);
        if (stage == WebEngine.Stage.INSTALLING) {
            this.progress(frame, engine.progress(), x, y + h - buttons - frame.u(14.0f), w);
        }
        long bytes = engine == null ? WebBundle.totalBytes() : engine.downloadBytes();
        String install = stage == WebEngine.Stage.FAILED ? Lang.tr("hub.web.retry") : Lang.tr("hub.web.install", Math.round((double)bytes / 1048576.0));
        String external = Lang.tr("hub.web.external");
        boolean canInstall = engine != null && (stage == WebEngine.Stage.MISSING || stage == WebEngine.Stage.FAILED);
        float iw = canInstall ? frame.buttonWidth(install) : 0.0f;
        float ew = frame.buttonWidth(external);
        float total = iw + ew + (canInstall ? frame.u(8.0f) : 0.0f);
        float bx = x + (w - total) / 2.0f;
        float by = y + h - buttons;
        if (canInstall) {
            frame.button(bx, by, iw, frame.u(34.0f), install, MenuLook.Kind.GREEN, "hub:web:install", new Runnable(){

                @Override
                public void run() {
                    if (engine == null) {
                        frame.say(Lang.tr("hub.web.install_later"));
                        return;
                    }
                    engine.install();
                }
            });
            bx += iw + frame.u(8.0f);
        }
        frame.button(bx, by, ew, frame.u(34.0f), external, MenuLook.Kind.DARK, "hub:web:external", new Runnable(){

            @Override
            public void run() {
                if (!HubLinks.open(url)) {
                    frame.say(Lang.tr("hub.web.external_failed"));
                }
            }
        });
    }

    private void progress(HubFrame frame, float done, float x, float y, float w) {
        float bw = Math.min(frame.u(300.0f), w - frame.u(48.0f));
        float bx = x + (w - bw) / 2.0f;
        float bh = frame.u(4.0f);
        frame.plate(bx, y, bw, bh, 0x24FFFFFF);
        if (done > 0.0f) {
            frame.plate(bx, y, bw * Math.min(1.0f, done / 100.0f), bh, this.colour());
        }
    }

    private void site(final HubFrame frame, final Tab tab) {
        String certHint;
        String certTitle;
        String url = tab.url();
        if (HOME.equals(url) || UNKNOWN.equals(url)) {
            this.siteOpen = false;
            return;
        }
        final String host = Web.host(url);
        boolean secure = Web.secure(url);
        float w = frame.u(360.0f);
        float pad = frame.u(14.0f);
        float rowH = frame.u(34.0f);
        float h = pad + frame.u(40.0f) + frame.u(10.0f) + frame.u(48.0f) + frame.u(10.0f) + frame.u(20.0f) + rowH * (float)PERMISSIONS.length + frame.u(28.0f) + frame.u(10.0f) + frame.u(20.0f) + frame.u(44.0f) + pad;
        float x = this.lockX;
        float y = this.lockY;
        frame.look.popup(frame.canvas, x, y, w, h);
        frame.hit(x, y, w, h, new Runnable(){

            @Override
            public void run() {
            }
        });
        float cy = y + pad;
        float icon = frame.u(18.0f);
        frame.icon(secure ? "lock" : "alert", x + pad, cy + frame.u(6.0f), icon, secure ? MenuLook.ACCENT : -1750963);
        float tx = x + pad + icon + frame.u(12.0f);
        float tw = w - (tx - x) - pad;
        frame.bold(frame.fit(host, frame.u(14.0f), true, tw), tx, cy, frame.u(14.0f), -1183762);
        frame.text(Lang.tr(secure ? "hub.web.secure" : "hub.web.insecure"), tx, cy + frame.u(14.0f) * 1.3f, frame.u(11.0f), -2131890194);
        frame.line(x + pad, (cy += frame.u(40.0f) + frame.u(10.0f)) - frame.u(5.0f), w - pad * 2.0f);
        WebEngine.Certificate certificate = tab.page == null ? null : tab.page.certificate();
        frame.icon("shield", x + pad, cy + frame.u(4.0f), frame.u(16.0f), -1460801554);
        if (!secure) {
            certTitle = Lang.tr("hub.web.no_cert");
            certHint = Lang.tr("hub.web.no_cert_hint");
        } else if (certificate == null && tab.page != null) {
            certTitle = Lang.tr("hub.web.cert_unknown");
            certHint = Lang.tr("hub.web.cert_no_data");
        } else if (certificate == null) {
            certTitle = Lang.tr("hub.web.cert_unknown");
            certHint = Lang.tr("hub.web.cert_unknown_hint");
        } else {
            String until;
            certTitle = Lang.tr(certificate.valid ? "hub.web.cert_valid" : "hub.web.cert_invalid");
            String string = until = certificate.validUntil > 0L ? new SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).format(new Date(certificate.validUntil)) : HOME;
            certHint = !certificate.valid && certificate.validUntil <= 0L ? Lang.tr("hub.web.cert_rejected", certificate.issuer) : Lang.tr("hub.web.cert_detail", certificate.subject.isEmpty() ? host : certificate.subject, certificate.issuer, until);
        }
        frame.bold(frame.fit(certTitle, frame.u(13.0f), true, tw), tx, cy, frame.u(13.0f), -1183762);
        frame.text(frame.fit(certHint, frame.u(11.0f), false, tw), tx, cy + frame.u(13.0f) * 1.3f, frame.u(11.0f), -2131890194);
        frame.line(x + pad, (cy += frame.u(48.0f) + frame.u(10.0f)) - frame.u(5.0f), w - pad * 2.0f);
        frame.caption(Lang.tr("hub.web.permissions"), x + pad, cy);
        cy += frame.u(20.0f);
        final Map<String, String> chosen = this.site(host);
        for (final String[] permission : PERMISSIONS) {
            boolean relayed;
            frame.icon(permission[1], x + pad, cy + (rowH - frame.u(16.0f)) / 2.0f, frame.u(16.0f), -1460801554);
            frame.text(Lang.tr("hub.web.perm_" + permission[0]), tx, cy + (rowH - frame.u(13.0f) * 1.2f) / 2.0f, frame.u(13.0f), -1183762);
            boolean bl = relayed = tab.page == null || tab.page.relays(permission[0]);
            String state = !relayed ? BLOCK : (chosen.containsKey(permission[0]) ? chosen.get(permission[0]) : ASK);
            String label = Lang.tr("hub.web.state_" + state);
            float lw = frame.width(label, frame.u(11.0f), true) + frame.u(16.0f);
            float lx = x + w - pad - lw;
            float ly = cy + (rowH - frame.u(24.0f)) / 2.0f;
            boolean over = relayed && frame.over(lx, ly, lw, frame.u(24.0f));
            float lit = frame.hover("hub:web:perm:" + permission[0], over);
            int ink = ALLOW.equals(state) ? MenuLook.ACCENT : (BLOCK.equals(state) ? -1750963 : -1460801554);
            frame.plate(lx, ly, lw, frame.u(24.0f), MenuLook.mix(0x14FFFFFF, 0x24FFFFFF, lit));
            frame.bold(label, lx + frame.u(8.0f), ly + (frame.u(24.0f) - frame.u(11.0f) * 1.2f) / 2.0f, frame.u(11.0f), ink);
            if (!relayed) {
                cy += rowH;
                continue;
            }
            frame.hit(lx, ly, lw, frame.u(24.0f), new Runnable(){

                @Override
                public void run() {
                    String now;
                    String string = now = chosen.containsKey(permission[0]) ? (String)chosen.get(permission[0]) : HubWebApp.ASK;
                    String next = HubWebApp.ASK.equals(now) ? HubWebApp.ALLOW : (HubWebApp.ALLOW.equals(now) ? HubWebApp.BLOCK : HubWebApp.ASK);
                    chosen.put(permission[0], next);
                    if (tab.page != null && !HubWebApp.ASK.equals(next)) {
                        tab.page.answer(permission[0], HubWebApp.ALLOW.equals(next));
                    }
                }
            });
            cy += rowH;
        }
        String reset = Lang.tr("hub.web.reset_perms");
        float rw = frame.width(reset, frame.u(12.0f), true);
        boolean overReset = frame.over(x + pad, cy + frame.u(4.0f), rw, frame.u(20.0f));
        frame.bold(reset, x + pad, cy + frame.u(6.0f), frame.u(12.0f), MenuLook.mix(-1460801554, -1183762, frame.hover("hub:web:reset", overReset)));
        frame.hit(x + pad, cy + frame.u(4.0f), rw, frame.u(20.0f), new Runnable(){

            @Override
            public void run() {
                chosen.clear();
            }
        });
        frame.line(x + pad, (cy += frame.u(28.0f) + frame.u(10.0f)) - frame.u(5.0f), w - pad * 2.0f);
        frame.caption(Lang.tr("hub.web.data"), x + pad, cy);
        final int cookies = tab.page == null ? 0 : Math.max(0, tab.page.cookies());
        frame.icon("box", x + pad, (cy += frame.u(20.0f)) + frame.u(4.0f), frame.u(16.0f), -1460801554);
        String remove = Lang.tr("hub.web.remove");
        float dw = frame.buttonWidth(remove);
        float dtw = w - (tx - x) - pad - dw - frame.u(8.0f);
        frame.bold(frame.fit(cookies > 0 ? Lang.tr("hub.web.cookies", cookies) : Lang.tr("hub.web.no_data"), frame.u(13.0f), true, dtw), tx, cy, frame.u(13.0f), -1183762);
        frame.text(frame.fit(Lang.tr("hub.web.data_hint"), frame.u(11.0f), false, dtw), tx, cy + frame.u(13.0f) * 1.3f, frame.u(11.0f), -2131890194);
        frame.button(x + w - pad - dw, cy + frame.u(4.0f), dw, frame.u(30.0f), remove, cookies > 0 ? MenuLook.Kind.DANGER : MenuLook.Kind.DARK, "hub:web:clear", new Runnable(){

            @Override
            public void run() {
                if (tab.page == null || cookies == 0) {
                    frame.say(Lang.tr("hub.web.no_data"));
                    return;
                }
                tab.page.clearSiteData();
                frame.say(Lang.tr("hub.web.cleared", host));
            }
        });
    }

    private Map<String, String> site(String host) {
        Map<String, String> found = this.permissions.get(host);
        if (found == null) {
            found = new HashMap<String, String>();
            this.permissions.put(host, found);
        }
        return found;
    }

    private static String permissionIcon(String permission) {
        for (String[] each : PERMISSIONS) {
            if (!each[0].equals(permission)) continue;
            return each[1];
        }
        return "shield";
    }

    private String title(Tab item) {
        String title;
        String url = item.url();
        if (HOME.equals(url)) {
            return Lang.tr("hub.web.new_tab");
        }
        if (UNKNOWN.equals(url)) {
            return Lang.tr("hub.web.bad_title");
        }
        String string = title = item.page == null ? null : item.page.title();
        if (title != null && !title.trim().isEmpty()) {
            return title.trim();
        }
        for (String[] mark : BOOKMARKS) {
            if (!mark[1].equals(url)) continue;
            return HubWebApp.bookmarkName(mark);
        }
        String host = Web.host(url);
        return host.isEmpty() ? url : host;
    }

    private void select(int index) {
        if (index == this.current) {
            return;
        }
        this.focusPage(false);
        this.hover(null);
        this.current = Math.max(0, Math.min(index, this.tabs.size() - 1));
        this.addressFocus = false;
        this.siteOpen = false;
    }

    private void closeTab(int index) {
        if (this.tabs.size() <= 1 || index < 0 || index >= this.tabs.size()) {
            return;
        }
        Tab gone = this.tabs.remove(index);
        if (gone.page != null) {
            gone.page.close();
        }
        if (this.current >= index) {
            this.current = Math.max(0, this.current - 1);
        }
        this.siteOpen = false;
        this.dragFrom = -1;
    }

    void visit(String url) {
        this.go(url);
    }

    private void go(String raw) {
        String url;
        Tab tab = this.tab();
        String string = url = raw == null || raw.trim().isEmpty() ? HOME : Web.normalize(raw);
        if (url == null) {
            url = UNKNOWN;
        }
        this.addressFocus = false;
        this.siteOpen = false;
        tab.cancelHandoff();
        if (!this.handedOff && this.handoff(tab, url)) {
            this.remember(tab, url);
            return;
        }
        if (tab.page != null && !HOME.equals(url) && !UNKNOWN.equals(url)) {
            tab.page.load(url);
        } else if (tab.page != null) {
            tab.page.close();
            tab.page = null;
        }
        this.remember(tab, url);
    }

    private void remember(Tab tab, String url) {
        while (tab.history.size() > tab.index + 1) {
            tab.history.remove(tab.history.size() - 1);
        }
        tab.history.add(url);
        while (tab.history.size() > 50) {
            tab.history.remove(0);
        }
        tab.index = tab.history.size() - 1;
    }

    private boolean handoff(final Tab tab, String url) {
        WebEngine engine = Web.engine();
        if (!WebHandoff.available() || !WebHandoff.covers(url) || engine == null || engine.stage() != WebEngine.Stage.READY) {
            return false;
        }
        final int ticket = tab.handoffTicket;
        tab.handoffFor = url;
        tab.handoffSince = System.currentTimeMillis();
        WebHandoff.request(url, new WebHandoff.Done(){

            @Override
            public void done(String load) {
                if (tab.handoffTicket == ticket) {
                    tab.handoffLoad = load;
                }
            }
        });
        return true;
    }

    private void back(Tab tab) {
        if (tab.page != null && tab.page.canBack()) {
            tab.page.back();
            return;
        }
        if (tab.index > 0) {
            this.step(tab, tab.index - 1);
        }
    }

    private void forward(Tab tab) {
        if (tab.page != null && tab.page.canForward()) {
            tab.page.forward();
            return;
        }
        if (tab.index < tab.history.size() - 1) {
            this.step(tab, tab.index + 1);
        }
    }

    private void step(Tab tab, int index) {
        tab.cancelHandoff();
        tab.index = index;
        String url = tab.history.get(index);
        this.siteOpen = false;
        if (tab.page != null) {
            if (HOME.equals(url) || UNKNOWN.equals(url)) {
                tab.page.close();
                tab.page = null;
            } else {
                tab.page.load(url);
            }
        }
    }

    private void hover(WebEngine.Page page) {
        if (this.hovered != null && this.hovered != page) {
            this.hovered.mouseLeft();
        }
        this.hovered = page;
    }

    private void focusPage(boolean value) {
        Tab tab;
        this.pageFocus = value;
        Tab tab2 = tab = this.tabs.isEmpty() ? null : this.tab();
        if (tab != null && tab.page != null) {
            if (!value) {
                tab.pressed.clear();
            }
            tab.page.focus(value);
        }
    }

    private boolean inPage(int x, int y) {
        return (float)x >= this.pageX && (float)x < this.pageX + this.pageW && (float)y >= this.pageY && (float)y < this.pageY + this.pageH;
    }

    @Override
    boolean silentAt(int x, int y) {
        return this.tab().page != null && this.inPage(x, y);
    }

    @Override
    boolean escape() {
        if (this.menu == null) {
            return false;
        }
        this.menu = null;
        return true;
    }

    @Override
    boolean click(int x, int y, int button) {
        if (this.menu != null) {
            this.menu = null;
            return true;
        }
        this.siteOpen = false;
        this.addressFocus = false;
        Tab tab = this.tab();
        if (tab.page != null && this.inPage(x, y)) {
            this.focusPage(true);
            this.pagePressed = true;
            tab.page.mouse((float)x - this.pageX, (float)y - this.pageY, button, true);
            return true;
        }
        this.focusPage(false);
        return true;
    }

    @Override
    boolean drag(int x, int y) {
        if (this.dragFrom >= 0) {
            this.dragX = x;
            if (!this.dragging && Math.abs((float)x - this.dragStartX) > 6.0f) {
                this.dragging = true;
            }
            return true;
        }
        Tab tab = this.tab();
        if (this.pagePressed && tab.page != null) {
            tab.page.mouseMoved((float)x - this.pageX, (float)y - this.pageY);
            return true;
        }
        return false;
    }

    @Override
    void release() {
        if (this.dragging && this.dragFrom >= 0 && this.dragTo >= 0 && this.dragFrom < this.tabs.size() && this.dragTo < this.tabs.size() && this.dragFrom != this.dragTo) {
            Tab chosen = this.tabs.get(this.current);
            Tab moved = this.tabs.remove(this.dragFrom);
            this.tabs.add(this.dragTo, moved);
            this.current = this.tabs.indexOf(chosen);
        }
        this.dragFrom = -1;
        this.dragTo = -1;
        this.dragging = false;
        if (this.pagePressed) {
            Tab tab;
            this.pagePressed = false;
            Tab tab2 = tab = this.tabs.isEmpty() ? null : this.tab();
            if (tab != null && tab.page != null) {
                tab.page.mouse(-1.0f, -1.0f, 0, false);
            }
        }
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        this.menu = null;
        Tab tab = this.tab();
        if (tab.page != null && this.inPage(x, y)) {
            tab.page.scroll((float)x - this.pageX, (float)y - this.pageY, amount);
            return true;
        }
        return false;
    }

    @Override
    boolean typing() {
        Tab tab = this.tabs.isEmpty() ? null : this.tab();
        return this.addressFocus || this.pageFocus && tab != null && tab.page != null;
    }

    @Override
    boolean key(int code, boolean enter) {
        if (this.addressFocus) {
            if (enter) {
                this.go(this.address);
                return true;
            }
            if (HubNotesApp.pasteKey(code)) {
                return this.type('\u0016');
            }
            return false;
        }
        Tab tab = this.tab();
        if (this.pageFocus && tab.page != null) {
            tab.pressed.add(code);
            tab.page.key(code, true);
            return true;
        }
        return false;
    }

    @Override
    void keyUp(int code) {
        Tab tab;
        Tab tab2 = tab = this.tabs.isEmpty() ? null : this.tab();
        if (tab != null && tab.page != null && tab.pressed.remove(code)) {
            tab.page.key(code, false);
        }
    }

    @Override
    WebCursor cursor(int x, int y) {
        Tab tab = this.tabs.isEmpty() ? null : this.tab();
        return tab == null || tab.page == null || this.menu != null || this.siteOpen || !this.pagePressed && !this.inPage(x, y) ? WebCursor.ARROW : tab.page.cursor();
    }

    @Override
    boolean type(char character) {
        if (this.addressFocus) {
            if (character == '\u0016') {
                String pasted = Clipboard.get();
                if (pasted != null) {
                    this.append(pasted.replace('\n', ' ').replace('\r', ' ').trim());
                }
                return true;
            }
            if (character < ' ' || character == '\u007f') {
                return false;
            }
            this.append(String.valueOf(character));
            return true;
        }
        Tab tab = this.tab();
        if (this.pageFocus && tab.page != null) {
            tab.page.type(character);
            return true;
        }
        return false;
    }

    private void append(String text) {
        String next = this.address + text;
        this.address = next.length() > 2048 ? next.substring(0, 2048) : next;
    }

    @Override
    boolean backspace() {
        if (this.addressFocus) {
            if (!this.address.isEmpty()) {
                this.address = this.address.substring(0, this.address.length() - 1);
            }
            return true;
        }
        Tab tab = this.tab();
        if (this.pageFocus && tab.page != null) {
            Hud hud = HudHooks.hud();
            int code = hud != null && "glfw".equals(hud.keySpace()) ? 259 : 14;
            tab.pressed.add(code);
            tab.page.key(code, true);
            return true;
        }
        return false;
    }

    @Override
    boolean pinnable() {
        return false;
    }

    private static final class Tab {
        final List<String> history = new ArrayList<String>();
        final Set<Integer> pressed = new HashSet<Integer>();
        final int serial;
        int index;
        WebEngine.Page page;
        volatile int handoffTicket;
        String handoffFor;
        long handoffSince;
        volatile String handoffLoad;

        Tab(int serial) {
            this.serial = serial;
            this.history.add(HubWebApp.HOME);
        }

        String url() {
            String live;
            String string = live = this.page == null ? null : this.page.url();
            if (live != null && !live.isEmpty() && !WebHandoff.hides(live)) {
                return live;
            }
            return this.history.get(this.index);
        }

        void cancelHandoff() {
            ++this.handoffTicket;
            this.handoffFor = null;
            this.handoffLoad = null;
        }
    }
}

