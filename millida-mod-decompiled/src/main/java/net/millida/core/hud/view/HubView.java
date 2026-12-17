/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubApps;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HubStore;
import net.millida.core.hud.view.HubToasts;
import net.millida.core.hud.view.HubWheel;
import net.millida.core.hud.view.HubWindow;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.MilliView;
import net.millida.core.hud.view.Motion;
import net.millida.core.i18n.Lang;
import net.millida.core.web.Web;
import net.millida.core.web.WebCursor;

public final class HubView {
    static final float REF_WIDTH = 1440.0f;
    static final float REF_HEIGHT = 810.0f;
    static final float MAX_K = 0.66f;
    static final long INTRO_MILLIS = 160L;
    static final long NOTICE_MILLIS = 2500L;
    static final int MOUSE_LEFT = 0;
    static final int MOUSE_RIGHT = 1;
    static final int MOUSE_MIDDLE = 2;
    static final int HEADER = 46;
    static final int HEADER_DROP = 4;
    static final int DIM_DEFAULT = 55;
    static final int PIN_OPACITY_DEFAULT = 85;
    static final int MENU_WIDTH = 240;
    static final int OPACITY_STEP = 5;
    private static final int KEY_ENTER_GLFW = 257;
    private static final int KEY_PAD_ENTER_GLFW = 335;
    private static final int KEY_ENTER_LWJGL = 28;
    private static final int KEY_PAD_ENTER_LWJGL = 156;
    private final Hud hud;
    private final HubApps apps;
    private final Hits hits = new Hits();
    private final Hits pinnedHits = new Hits();
    private final Motion motion = new Motion();
    private final HubWheel wheel = HubWheel.shared();
    private MenuLook look = new MenuLook(0.6f);
    private int width;
    private int height;
    private long openedAt;
    private boolean shown;
    private Runnable closer;
    private Runnable quitter;
    private String focused;
    private Drag dragging;
    private HubFrame.Slide slide;
    private float slideX;
    private float slideWidth;
    private int pressX;
    private int pressY;
    private String notice;
    private long noticeAt;
    private boolean capturing;
    private boolean wheelHere;
    private String menuFor;
    private int menuX;
    private int menuY;
    private int[] menuRect;
    private float[] dockEdge;
    private boolean milliHere;
    static final float HOTBAR_WIDTH = 182.0f;
    static final float HOTBAR_HEIGHT = 22.0f;

    HubView(Hud hud, HubApps apps) {
        this.hud = hud;
        this.apps = apps;
    }

    Hud hud() {
        return this.hud;
    }

    HubApps apps() {
        return this.apps;
    }

    public void onClose(Runnable value) {
        this.closer = value;
    }

    public void onQuit(Runnable value) {
        this.quitter = value;
    }

    public void opened() {
        this.shown = true;
        this.openedAt = 0L;
        Hub.shown(true);
        Web.warm();
    }

    public void closed() {
        this.shown = false;
        Hub.shown(false);
        this.dragging = null;
        this.slide = null;
        this.capturing = false;
        this.menuFor = null;
        this.menuRect = null;
        if (this.wheelHere) {
            this.wheel.cancel();
            this.wheelHere = false;
        }
        for (HubApp app : this.apps.all()) {
            app.hidden();
        }
        Web.cool();
        HubStore.get().save();
    }

    void close() {
        Runnable close = this.closer;
        if (close != null) {
            close.run();
        }
    }

    static MenuLook look(int width, int height, Hud hud) {
        HudSettings settings = hud == null ? null : hud.settings();
        boolean modern = settings != null && MenuLook.modern(settings.theme());
        float scale = (float)(settings == null ? 100 : settings.menuScale()) / 100.0f;
        float room = Math.min((float)width / 1440.0f, (float)height / 810.0f);
        float k = Math.min(room, Math.min(0.66f, room) * scale);
        return new MenuLook(Math.max(0.3f, k), modern);
    }

    int hubWidth() {
        return Math.round((float)this.width / this.look.k);
    }

    int hubHeight() {
        return Math.round((float)this.height / this.look.k);
    }

    HubWindow window(String id) {
        return HubStore.get().window(id);
    }

    boolean capturing() {
        return this.capturing;
    }

    void capture(boolean value) {
        this.capturing = value;
    }

    static int option(String id, int fallback) {
        return HudHooks.integer("control_hub", id, fallback);
    }

    private void milli(HudCanvas canvas, int screenWidth, int screenHeight, int mouseX, int mouseY, long now) {
        float[] fArray;
        MilliView.Scene scene;
        boolean alone = Hub.milliOnly();
        MilliView.Scene scene2 = scene = alone ? MilliView.Scene.GAME : MilliView.Scene.HUB;
        if (alone) {
            float[] fArray2 = new float[3];
            fArray2[0] = ((float)screenWidth - 182.0f) / 2.0f;
            fArray2[1] = (float)screenHeight - 22.0f;
            fArray = fArray2;
            fArray2[2] = 182.0f;
        } else {
            fArray = this.dockEdge;
        }
        float[] edge = fArray;
        boolean bl = this.milliHere = edge != null && MilliView.wanted(scene);
        if (!this.milliHere) {
            if (alone) {
                this.close();
            }
            return;
        }
        MilliView view = MilliView.shared();
        view.closer(alone ? new Runnable(){

            @Override
            public void run() {
                HubView.this.close();
            }
        } : null);
        view.frame(scene, canvas, this.look, null, edge[0], edge[1], edge[2], screenWidth, screenHeight, mouseX, mouseY, now);
    }

    private MilliView milliView() {
        return this.milliHere ? MilliView.shared() : null;
    }

    public void render(HudCanvas canvas, int screenWidth, int screenHeight, int mouseX, int mouseY, long now) {
        boolean wheelOpen;
        this.width = screenWidth;
        this.height = screenHeight;
        this.hits.clear();
        if (Hub.milliOnly()) {
            this.look = HubView.look(screenWidth, screenHeight, this.hud);
            MenuLook.paint(this.hud.theme());
            this.milli(canvas, screenWidth, screenHeight, mouseX, mouseY, now);
            return;
        }
        Theme theme = this.hud.theme();
        MenuLook.paint(theme);
        this.motion.frame(theme, false, now);
        this.look = HubView.look(screenWidth, screenHeight, this.hud);
        if (this.openedAt == 0L) {
            this.openedAt = now;
        }
        this.tick(now);
        boolean bl = wheelOpen = this.wheelHere && this.wheel.isOpen();
        if (this.wheelHere && !wheelOpen) {
            this.wheelHere = false;
        }
        float intro = Math.min(1.0f, (float)(now - this.openedAt) / 160.0f);
        Gfx.pushAlpha(intro);
        this.backdrop(canvas, screenWidth, screenHeight);
        HubFrame frame = new HubFrame(this, canvas, theme, this.look, this.hits, this.motion, wheelOpen ? -100000 : mouseX, wheelOpen ? -100000 : mouseY, now, true, screenWidth, screenHeight);
        this.top(frame);
        this.bottom(frame);
        this.windows(frame);
        this.windowMenu(frame);
        HubToasts.draw(frame);
        this.say(frame);
        if (wheelOpen) {
            this.wheel.draw(canvas, this.look, screenWidth, screenHeight, mouseX, mouseY);
        } else {
            this.milli(canvas, screenWidth, screenHeight, mouseX, mouseY, now);
        }
        Gfx.popAlpha();
    }

    void drawPinned(HudCanvas canvas, int screenWidth, int screenHeight, long now) {
        this.tick(now);
        boolean anyPinned = false;
        for (HubWindow window : HubStore.get().windows()) {
            anyPinned |= window.open && window.pinned && this.apps.find(window.id) != null;
        }
        if (!anyPinned && !HubToasts.any(now)) {
            return;
        }
        this.width = screenWidth;
        this.height = screenHeight;
        this.pinnedHits.clear();
        Theme theme = this.hud.theme();
        MenuLook.paint(theme);
        this.motion.frame(theme, false, now);
        this.look = HubView.look(screenWidth, screenHeight, this.hud);
        HubFrame frame = new HubFrame(this, canvas, theme, this.look, this.pinnedHits, this.motion, -100000, -100000, now, false, screenWidth, screenHeight);
        if (anyPinned) {
            for (HubWindow window : this.ordered()) {
                HubApp app = this.apps.find(window.id);
                if (app == null || !window.open || !window.pinned) continue;
                Gfx.pushAlpha((float)HubView.opacity(window) / 100.0f);
                this.drawWindow(frame, window, app, false);
                Gfx.popAlpha();
            }
        }
        HubToasts.draw(frame);
    }

    static int opacity(HubWindow window) {
        int value = window.opacity >= 0 ? window.opacity : HubView.option("pin_opacity", 85);
        return Math.max(30, Math.min(100, value));
    }

    private void tick(long now) {
        for (HubApp app : this.apps.all()) {
            app.tick(now);
        }
    }

    private void backdrop(HudCanvas canvas, int screenWidth, int screenHeight) {
        if (!HudHooks.active("menu_blur")) {
            canvas.blur(0, 0, screenWidth, screenHeight);
        }
        int dim = Math.max(0, Math.min(90, HubView.option("dim", 55)));
        canvas.fill(0, 0, screenWidth, screenHeight, Gfx.fade(Math.round((float)dim * 2.55f) << 24 | 0x60709));
    }

    private void top(HubFrame frame) {
        long now = frame.now;
        float left = frame.u(48.0f);
        float right = (float)this.width - frame.u(48.0f);
        float y = frame.u(44.0f);
        Date date = new Date(now);
        Locale locale = Lang.russian() ? new Locale("ru", "RU") : Locale.ENGLISH;
        String time = new SimpleDateFormat("HH:mm", locale).format(date);
        frame.bold(time, left, y, frame.u(34.0f), -1183762);
        String day = new SimpleDateFormat("EEEE, d MMMM yyyy", locale).format(date);
        day = day.isEmpty() ? day : day.substring(0, 1).toUpperCase(locale) + day.substring(1);
        float ty = y + frame.u(34.0f) * 1.05f + frame.u(10.0f);
        frame.text(day, left, ty, frame.u(15.0f), -1183762);
        long minutes = Math.max(0L, (now - Hub.sessionStart(now)) / 60000L);
        String length = minutes < 60L ? Lang.tr("hub.minutes", minutes) : Lang.tr("hub.hours", minutes / 60L, (minutes % 60L < 10L ? "0" : "") + minutes % 60L);
        frame.text(Lang.tr("hub.session", length), left, ty += frame.u(15.0f) * 1.3f + frame.u(4.0f), frame.u(13.0f), -1460801554);
        String quit = Lang.tr("hub.quit");
        float quitW = frame.u(22.0f) + frame.width(quit, frame.u(13.0f), false);
        boolean overQuit = frame.over(left, (ty += frame.u(13.0f) * 1.3f + frame.u(14.0f)) - frame.u(4.0f), quitW, frame.u(24.0f));
        int quitInk = MenuLook.mix(-2131890194, -30080, frame.hover("hub:quit", overQuit));
        frame.icon("logout", left, ty, frame.u(14.0f), quitInk);
        frame.text(quit, left + frame.u(22.0f), ty, frame.u(13.0f), quitInk);
        frame.hit(left, ty - frame.u(4.0f), quitW, frame.u(24.0f), new Runnable(){

            @Override
            public void run() {
                Runnable quitNow = HubView.this.quitter;
                if (quitNow != null) {
                    quitNow.run();
                }
            }
        });
        this.me(frame);
        float x = frame.u(36.0f);
        float xLeft = right - x;
        float xTop = y;
        frame.glyphButton(xLeft, xTop, x, "x", false, "hub:x", new Runnable(){

            @Override
            public void run() {
                HubView.this.close();
            }
        });
        String back = Lang.tr("hub.back");
        float backSize = frame.u(26.0f);
        float backRight = xLeft - frame.u(16.0f);
        float backW = frame.width(back, backSize, true);
        List<String> caps = Hub.keyLabels();
        float capH = frame.u(26.0f);
        float capsW = 0.0f;
        for (String cap : caps) {
            capsW += this.capW(frame, cap) + frame.u(4.0f);
        }
        float blockW = Math.max(backW, capsW);
        float blockH = backSize * 1.1f + frame.u(8.0f) + capH;
        boolean overBack = frame.over(backRight - blockW, y, blockW, blockH);
        float lit = frame.hover("hub:back", overBack);
        frame.bold(back, backRight - backW, y, backSize, MenuLook.mix(-1183762, -1, lit));
        if (lit > 0.0f) {
            frame.rect(backRight - backW, y + backSize * 1.1f + frame.u(2.0f), backW * lit, frame.u(2.0f), -1);
        }
        float cx = backRight - capsW + frame.u(4.0f);
        float cy = y + backSize * 1.1f + frame.u(8.0f);
        for (String cap : caps) {
            float w = this.capW(frame, cap);
            this.look.keyCap(frame.canvas, cx, cy, w, capH, cap, frame.u(12.0f));
            cx += w + frame.u(4.0f);
        }
        frame.hit(backRight - blockW, y, blockW, blockH, new Runnable(){

            @Override
            public void run() {
                HubView.this.close();
            }
        });
    }

    private float capW(HubFrame frame, String cap) {
        return Math.max(frame.u(26.0f), frame.width(cap, frame.u(12.0f), true) + frame.u(14.0f));
    }

    private void me(HubFrame frame) {
        HudSnapshot game = this.hud.game();
        String nick = game.self != null && game.self.name != null && !game.self.name.isEmpty() ? game.self.name : Lang.tr("hub.player");
        String status = Lang.tr("hub.status.game", HubView.server(game));
        float head = frame.u(40.0f);
        float nameSize = frame.u(15.0f);
        float statusSize = frame.u(12.0f);
        float textW = Math.max(frame.width(nick, nameSize, true), frame.width(status, statusSize, false) + frame.u(14.0f));
        float w = frame.u(6.0f) + head + frame.u(10.0f) + textW + frame.u(12.0f);
        float h = frame.u(54.0f);
        float x = ((float)this.width - w) / 2.0f;
        float y = frame.u(44.0f);
        float lit = frame.hover("hub:me", frame.over(x, y, w, h));
        if (lit > 0.0f) {
            int wash = Math.round(lit * 15.0f) << 24 | 0xFFFFFF;
            if (frame.modern()) {
                Gfx.roundRect(frame.canvas, x, y, w, h, frame.u(10.0f), wash);
            } else {
                Gfx.notch(frame.canvas, x, y, w, h, frame.u(5.0f), wash);
            }
        }
        float hx = x + frame.u(6.0f);
        float hy = y + (h - head) / 2.0f;
        Heads.draw(frame.canvas, nick, hx, hy, head);
        float dot = frame.u(12.0f);
        frame.rect(hx + head - dot + frame.u(3.0f), hy + head - dot + frame.u(3.0f), dot, dot, -16777216);
        frame.rect(hx + head - dot + frame.u(5.0f), hy + head - dot + frame.u(5.0f), dot - frame.u(4.0f), dot - frame.u(4.0f), -10566067);
        float tx = hx + head + frame.u(10.0f);
        frame.bold(nick, tx, y + frame.u(8.0f), nameSize, -1183762);
        float sy = y + frame.u(8.0f) + nameSize * 1.25f + frame.u(3.0f);
        frame.rect(tx, sy + statusSize * 0.3f, frame.u(8.0f), frame.u(8.0f), -10566067);
        frame.text(status, tx + frame.u(14.0f), sy, statusSize, -1460801554);
        frame.hit(x, y, w, h, new Runnable(){

            @Override
            public void run() {
                HubView.this.open("friends");
            }
        });
    }

    static String server(HudSnapshot game) {
        return game.server == null || game.server.trim().isEmpty() ? Lang.tr("hub.singleplayer") : game.server;
    }

    private void bottom(HubFrame frame) {
        HudSnapshot game = this.hud.game();
        float left = frame.u(48.0f);
        float right = (float)this.width - frame.u(48.0f);
        float base = (float)this.height - frame.u(34.0f);
        float label = frame.u(12.0f);
        float value = frame.u(16.0f);
        float valueY = base - value * 1.25f;
        float labelY = valueY - frame.u(4.0f) - label * 1.25f;
        frame.caption(Lang.tr("hub.server"), left, labelY);
        String server = HubView.server(game);
        frame.bold(frame.fit(server, value, true, (float)this.width / 2.0f - frame.u(300.0f)), left, valueY, value, -1183762);
        String fps = String.valueOf(this.hud.fps());
        String ping = game.ping == Integer.MIN_VALUE ? "\u2014" : Lang.tr("hub.ms", game.ping);
        float pingW = Math.max(frame.width(ping, value, true), frame.width(Lang.tr("hub.ping"), label, true) + frame.u(4.0f));
        float fpsW = Math.max(frame.width(fps, value, true), frame.width("FPS", label, true));
        float px = right - pingW;
        frame.caption(Lang.tr("hub.ping"), right - frame.width(Lang.tr("hub.ping").toUpperCase(Locale.ROOT), label, true), labelY);
        frame.bold(ping, right - frame.width(ping, value, true), valueY, value, -1183762);
        float fx = px - frame.u(28.0f) - fpsW;
        frame.caption("FPS", fx + fpsW - frame.width("FPS", label, true), labelY);
        frame.bold(fps, fx + fpsW - frame.width(fps, value, true), valueY, value, -1183762);
        this.dock(frame, base);
    }

    private void dock(HubFrame frame, float base) {
        List<HubApp> list = this.apps.all();
        float tile = frame.u(46.0f);
        float gap = frame.u(8.0f);
        float pad = frame.u(12.0f);
        float separator = frame.u(6.0f);
        int separators = 0;
        for (int i = 0; i < list.size(); ++i) {
            if (!this.apps.startsGroup(i)) continue;
            ++separators;
        }
        float w = pad * 2.0f + (float)list.size() * tile + (float)Math.max(0, list.size() - 1) * gap + (float)separators * (separator + gap);
        float h = tile + pad * 2.0f;
        float x = ((float)this.width - w) / 2.0f;
        float y = base - h;
        this.dockEdge = new float[]{x, y, w};
        if (frame.modern()) {
            Gfx.roundRect(frame.canvas, x, y, w, h, frame.u(16.0f), -15592684);
            Gfx.outline(frame.canvas, x, y, w, h, frame.u(16.0f), Math.max(frame.u(1.0f), 1.0f / (float)Math.max(1, frame.canvas.guiScale())), 0x14FFFFFF);
        } else {
            Px.framed(frame.canvas, x, y, w, h, frame.u(5.0f), -16777216, frame.u(3.0f), frame.u(4.0f), -15000545, 0xAFFFFFF, frame.u(3.0f), 0x73000000, frame.u(5.0f));
        }
        float tx = x + pad;
        HubApp tipApp = null;
        float tipX = 0.0f;
        for (int i = 0; i < list.size(); ++i) {
            final HubApp app = list.get(i);
            if (this.apps.startsGroup(i)) {
                frame.rect(tx + frame.u(2.0f), y + pad + frame.u(6.0f), frame.u(2.0f), tile - frame.u(12.0f), -13947599);
                tx += separator + gap;
            }
            HubWindow window = this.window(app.id());
            boolean over = frame.over(tx, y + pad, tile, tile);
            float lit = frame.hover("hub:dock:" + app.id(), over);
            this.tile(frame, app, tx, y + pad, tile, window.open, lit);
            int badge = app.badge();
            if (badge > 0) {
                String count = badge > 9 ? "9+" : String.valueOf(badge);
                float bw = Math.max(frame.u(18.0f), frame.width(count, frame.u(11.0f), true) + frame.u(8.0f));
                float bx = tx + tile + frame.u(6.0f) - bw;
                float by = y + pad - frame.u(6.0f);
                frame.plate(bx, by, bw, frame.u(18.0f), -1750963);
                frame.bold(count, bx + (bw - frame.width(count, frame.u(11.0f), true)) / 2.0f, by + frame.u(3.0f), frame.u(11.0f), -1);
            }
            if (window.pinned) {
                frame.rect(tx + tile / 2.0f - frame.u(3.0f), y + pad + tile + frame.u(6.0f), frame.u(6.0f), frame.u(3.0f), -1);
            }
            if (over) {
                tipApp = app;
                tipX = tx + tile / 2.0f;
            }
            frame.hit(tx, y + pad, tile, tile, new Runnable(){

                @Override
                public void run() {
                    HubView.this.dock(app.id());
                }
            });
            tx += tile + gap;
        }
        if (tipApp != null) {
            String tip = tipApp.title() + (this.window((String)tipApp.id()).pinned ? Lang.tr("hub.pinned") : "");
            float size = frame.u(12.0f);
            float tw = frame.width(tip, size, true) + frame.u(20.0f);
            float th = frame.u(28.0f);
            float tipLeft = Math.max(frame.u(8.0f), Math.min((float)this.width - frame.u(8.0f) - tw, tipX - tw / 2.0f));
            float tipTop = y - frame.u(14.0f) - th;
            if (frame.modern()) {
                Gfx.roundRect(frame.canvas, tipLeft, tipTop, tw, th, frame.u(8.0f), -15790063);
            } else {
                Gfx.notch(frame.canvas, tipLeft, tipTop, tw, th, frame.u(4.0f), -15790063);
            }
            frame.bold(tip, tipLeft + frame.u(10.0f), tipTop + (th - size * 1.2f) / 2.0f, size, -1183762);
        }
    }

    private void tile(HubFrame frame, HubApp app, float x, float y, float size, boolean on, float lit) {
        float glyph = frame.u(26.0f);
        float gx = x + (size - glyph) / 2.0f;
        float gy = y + (size - glyph) / 2.0f;
        if (frame.modern()) {
            int fill = on ? app.colour() : MenuLook.mix(-15066339, -14474201, lit);
            Gfx.roundRect(frame.canvas, x, y, size, size, frame.u(12.0f), fill);
            if (!on) {
                Gfx.outline(frame.canvas, x, y, size, size, frame.u(12.0f), Math.max(frame.u(1.0f), 1.0f / (float)Math.max(1, frame.canvas.guiScale())), 0xFFFFFFF);
            }
            frame.icon(app.icon(), gx, gy, glyph, on ? -1 : app.colour());
            return;
        }
        int fill = on ? app.colour() : MenuLook.mix(Px.dim(app.colour(), 0.8f, 0.78f), app.colour(), lit);
        Px.bevel(frame.canvas, x, y, size, size, frame.u(5.0f), fill, 0x40FFFFFF, frame.u(3.0f), 0x4D000000, frame.u(6.0f));
        if (on) {
            Gfx.notchRing(frame.canvas, x, y, size, size, frame.u(5.0f), frame.u(3.0f), -1);
        }
        frame.icon(app.icon(), gx, gy - frame.u(1.0f), glyph, -1);
    }

    private List<HubWindow> ordered() {
        ArrayList<HubWindow> out = new ArrayList<HubWindow>(HubStore.get().windows());
        Collections.sort(out, new Comparator<HubWindow>(){

            @Override
            public int compare(HubWindow a, HubWindow b) {
                return Integer.compare(a.z, b.z);
            }
        });
        return out;
    }

    private HubWindow windowAt(int x, int y) {
        List<HubWindow> list = this.ordered();
        for (int i = list.size() - 1; i >= 0; --i) {
            HubWindow window = list.get(i);
            if (!window.open || this.apps.find(window.id) == null || !Hits.over(x, y, this.look.ui(window.x), this.look.ui(window.y), this.look.ui(window.width), this.look.ui(window.height))) continue;
            return window;
        }
        return null;
    }

    private void windows(HubFrame frame) {
        HubWindow top = this.windowAt(frame.mouseX, frame.mouseY);
        for (HubWindow window : this.ordered()) {
            HubApp app = this.apps.find(window.id);
            if (app == null || !window.open) continue;
            if (!window.placed) {
                window.place(app.place(this.hubWidth(), this.hubHeight()));
            }
            window.clamp(this.hubWidth(), this.hubHeight());
            HubFrame own = window == top ? frame : frame.pointer(-100000, -100000);
            this.drawWindow(own, window, app, true);
        }
    }

    private void drawWindow(HubFrame frame, final HubWindow window, final HubApp app, boolean live) {
        if (!window.placed) {
            window.place(app.place(this.hubWidth(), this.hubHeight()));
        }
        window.clamp(this.hubWidth(), this.hubHeight());
        float x = this.look.ui(window.x);
        float y = this.look.ui(window.y);
        float w = this.look.ui(window.width);
        float h = this.look.ui(window.height);
        if (live) {
            frame.hit(x, y, w, h, new Hits.Action(){

                @Override
                public void run(int button) {
                    HubView.this.focus(window.id);
                    app.click(HubView.this.pressX, HubView.this.pressY, button);
                }

                @Override
                public boolean sounds(int px, int py) {
                    return !app.silentAt(px, py);
                }
            });
        }
        this.look.window(frame.canvas, x, y, w, h);
        float plate = frame.u(28.0f);
        float hx = x + frame.u(12.0f);
        float hy = y + frame.u(4.0f) + (frame.u(46.0f) - plate) / 2.0f;
        frame.plate(hx, hy, plate, plate, app.colour());
        frame.icon(app.icon(), hx + (plate - frame.u(18.0f)) / 2.0f, hy + (plate - frame.u(18.0f)) / 2.0f, frame.u(18.0f), -1);
        float button = frame.u(28.0f);
        float buttons = live ? frame.u(8.0f) + button * (app.pinnable() ? 2.0f : 1.0f) + frame.u(2.0f) : frame.u(12.0f);
        float titleX = hx + plate + frame.u(10.0f);
        float titleSize = frame.u(15.0f);
        frame.bold(frame.fit(app.title(), titleSize, true, x + w - buttons - titleX), titleX, y + frame.u(4.0f) + (frame.u(46.0f) - titleSize * 1.2f) / 2.0f, titleSize, -1183762);
        if (live) {
            frame.hit(x, y, w - buttons, frame.u(50.0f), new Runnable(){

                @Override
                public void run() {
                    HubView.this.focus(window.id);
                    HubView.this.dragging = new Drag(window, DragMode.MOVE, HubView.this.pressX, HubView.this.pressY, window.x, window.y);
                }
            });
        }
        float cx = x + frame.u(12.0f);
        float cy = y + frame.u(52.0f);
        float cw = w - frame.u(24.0f);
        float ch = h - frame.u(64.0f);
        frame.canvas.clip(Math.round(cx) - 1, Math.round(cy), Math.round(cx + cw) + 1, Math.round(cy + ch));
        app.render(frame.within(cx, cy, cw, ch), Math.round(cx), Math.round(cy), Math.round(cw), Math.round(ch));
        frame.canvas.unclip();
        if (!live) {
            return;
        }
        float bx = x + w - frame.u(8.0f) - button;
        float by = y + frame.u(4.0f) + (frame.u(46.0f) - button) / 2.0f;
        frame.glyphButton(bx, by, button, "x", false, "hub:close:" + window.id, new Runnable(){

            @Override
            public void run() {
                HubView.this.closeWindow(window.id);
            }
        });
        if (app.pinnable()) {
            frame.glyphButton(bx - button - frame.u(2.0f), by, button, "h-pin", window.pinned, "hub:pin:" + window.id, new Runnable(){

                @Override
                public void run() {
                    HubView.this.pin(window.id, !window.pinned);
                }
            });
        }
        float grip = frame.u(16.0f);
        float gx = x + w - frame.u(4.0f) - grip;
        float gy = y + h - frame.u(4.0f) - grip;
        int ink = MenuLook.mix(-2131890194, -1183762, frame.hover("hub:grip:" + window.id, frame.over(gx, gy, grip, grip)));
        frame.rect(gx + frame.u(12.0f), gy + frame.u(4.0f), frame.u(2.0f), frame.u(10.0f), ink);
        frame.rect(gx + frame.u(4.0f), gy + frame.u(12.0f), frame.u(10.0f), frame.u(2.0f), ink);
        frame.rect(gx + frame.u(8.0f), gy + frame.u(8.0f), frame.u(2.0f), frame.u(2.0f), ink);
        frame.hit(gx, gy, grip, grip, new Runnable(){

            @Override
            public void run() {
                HubView.this.focus(window.id);
                HubView.this.dragging = new Drag(window, DragMode.SIZE, HubView.this.pressX, HubView.this.pressY, window.width, window.height);
            }
        });
    }

    private void windowMenu(HubFrame frame) {
        this.menuRect = null;
        if (this.menuFor == null) {
            return;
        }
        final HubWindow window = this.window(this.menuFor);
        if (!window.open || !window.pinned || this.apps.find(window.id) == null) {
            this.menuFor = null;
            return;
        }
        float pad = frame.u(6.0f);
        float labelH = frame.u(28.0f);
        float sliderH = frame.u(30.0f);
        float gap = frame.u(9.0f);
        float rowH = frame.u(36.0f);
        float w = frame.u(240.0f);
        float h = pad * 2.0f + labelH + sliderH + gap + rowH;
        float x = Math.max(frame.u(8.0f), Math.min((float)this.width - frame.u(8.0f) - w, (float)this.menuX));
        float y = Math.max(frame.u(8.0f), Math.min((float)this.height - frame.u(8.0f) - h, (float)this.menuY));
        this.menuRect = new int[]{Math.round(x), Math.round(y), Math.round(w), Math.round(h)};
        this.look.popup(frame.canvas, x, y, w, h);
        frame.hit(x, y, w, h, new Runnable(){

            @Override
            public void run() {
            }
        });
        float inner = x + pad + frame.u(10.0f);
        float innerW = w - pad * 2.0f - frame.u(20.0f);
        float size = frame.u(13.0f);
        int range = 70;
        int transparency = 100 - HubView.opacity(window);
        String value = transparency + "%";
        float ly = y + pad + (labelH - size * 1.2f) / 2.0f;
        frame.text(Lang.tr("hub.window.transparency"), inner, ly, size, -1183762);
        frame.text(value, inner + innerW - frame.width(value, size, false), ly, size, -1460801554);
        frame.slider(inner, y + pad + labelH + (sliderH - frame.u(22.0f)) / 2.0f, innerW, (float)transparency / 70.0f, "hub:menu:opacity", new HubFrame.Slide(){

            @Override
            public void to(float fraction) {
                float clamped = Math.max(0.0f, Math.min(1.0f, fraction));
                int picked = Math.round(clamped * 70.0f / 5.0f) * 5;
                window.opacity = 100 - Math.max(0, Math.min(70, picked));
            }
        });
        float sy = y + pad + labelH + sliderH;
        frame.line(x + pad, sy + (gap - frame.u(1.0f)) / 2.0f, w - pad * 2.0f);
        float ry = sy + gap;
        boolean over = frame.over(x + pad, ry, w - pad * 2.0f, rowH);
        this.look.popupRow(frame.canvas, x + pad, ry, w - pad * 2.0f, rowH, false, frame.hover("hub:menu:unpin", over));
        float icon = frame.u(14.0f);
        frame.icon("h-pin", inner, ry + (rowH - icon) / 2.0f, icon, -1460801554);
        frame.text(Lang.tr("hub.window.unpin"), inner + icon + frame.u(10.0f), ry + (rowH - size * 1.2f) / 2.0f, size, -1183762);
        frame.hit(x + pad, ry, w - pad * 2.0f, rowH, new Runnable(){

            @Override
            public void run() {
                HubView.this.menuFor = null;
                HubView.this.pin(window.id, false);
            }
        });
    }

    void dock(String id) {
        HubWindow window = this.window(id);
        if (!window.open) {
            this.open(id);
        } else if (window.z != this.topZ()) {
            this.focus(id);
        } else {
            this.closeWindow(id);
        }
    }

    void open(String id) {
        HubApp app = this.apps.find(id);
        if (app == null) {
            return;
        }
        HubWindow window = this.window(id);
        boolean was = window.open;
        window.open = true;
        if (!window.placed) {
            window.place(app.place(this.hubWidth(), this.hubHeight()));
        }
        this.focus(id);
        if (!was) {
            app.opened();
        }
        HubStore.get().save();
    }

    void closeWindow(String id) {
        HubWindow window = this.window(id);
        if (!window.open) {
            return;
        }
        window.open = false;
        HubApp app = this.apps.find(id);
        if (app != null) {
            app.closed();
        }
        if (id.equals(this.focused)) {
            this.focused = null;
        }
        HubStore.get().save();
    }

    void pin(String id, boolean value) {
        HubApp app = this.apps.find(id);
        if (app == null || !app.pinnable()) {
            return;
        }
        this.window((String)id).pinned = value;
        HubStore.get().save();
    }

    void resetWindows() {
        for (HubWindow window : HubStore.get().windows()) {
            window.reset();
        }
        HubStore.get().save();
    }

    private int topZ() {
        int top = 0;
        for (HubWindow window : HubStore.get().windows()) {
            if (!window.open) continue;
            top = Math.max(top, window.z);
        }
        return top;
    }

    private void focus(String id) {
        HubWindow window = this.window(id);
        if (!this.aloneOnTop(window)) {
            window.z = this.topZ() + 1;
        }
        this.focused = id;
    }

    private boolean aloneOnTop(HubWindow window) {
        if (window.z == 0) {
            return false;
        }
        for (HubWindow other : HubStore.get().windows()) {
            if (other == window || !other.open || other.z < window.z) continue;
            return false;
        }
        return true;
    }

    private HubApp focusedApp() {
        if (this.focused == null) {
            return null;
        }
        HubWindow window = this.window(this.focused);
        return window.open ? this.apps.find(this.focused) : null;
    }

    void slider(HubFrame frame, float x, float y, float w, float h, final HubFrame.Slide action) {
        final float trackX = x;
        final float trackW = w;
        frame.hit(x, y - frame.u(4.0f), w, h + frame.u(8.0f), new Runnable(){

            @Override
            public void run() {
                HubView.this.slide = action;
                HubView.this.slideX = trackX;
                HubView.this.slideWidth = trackW;
                action.to(((float)HubView.this.pressX - trackX) / Math.max(1.0f, trackW));
            }
        });
    }

    void say(String text, long now) {
        this.notice = text;
        this.noticeAt = now;
    }

    private void say(HubFrame frame) {
        if (this.notice == null || frame.now - this.noticeAt > 2500L) {
            return;
        }
        float size = frame.u(13.0f);
        float w = frame.width(this.notice, size, false) + frame.u(36.0f);
        float h = frame.u(40.0f);
        float x = ((float)this.width - w) / 2.0f;
        float y = (float)this.height - frame.u(128.0f) - h;
        this.look.toast(frame.canvas, x, y, w, h);
        frame.text(this.notice, x + frame.u(18.0f), y + (h - size * 1.2f) / 2.0f, size, -1183762);
    }

    public boolean click(int x, int y, int button) {
        MilliView milli = this.milliView();
        if (milli != null && milli.press(x, y, button)) {
            return true;
        }
        this.pressX = x;
        this.pressY = y;
        if (this.wheelHere && this.wheel.isOpen()) {
            if (!this.wheel.holding() && button == 0) {
                this.wheel.commit(System.currentTimeMillis());
                this.wheelHere = false;
            }
            return true;
        }
        if (this.menuFor != null) {
            int[] rect = this.menuRect;
            if (rect != null && Hits.over(x, y, rect[0], rect[1], rect[2], rect[3])) {
                this.hits.click(x, y, button);
            } else {
                this.menuFor = null;
            }
            return true;
        }
        HubWindow under = this.windowAt(x, y);
        if (button == 2 && under == null) {
            this.wheel.open(true);
            this.wheelHere = true;
            return true;
        }
        if (button == 1 && under != null && under.pinned) {
            this.focus(under.id);
            this.menuFor = under.id;
            this.menuX = x;
            this.menuY = y;
            return true;
        }
        if (under != null) {
            this.focus(under.id);
        }
        if (this.hits.click(x, y, button)) {
            return true;
        }
        this.focused = null;
        return true;
    }

    public boolean drag(int x, int y, int button) {
        MilliView milli = this.milliView();
        if (milli != null && milli.drag(x, y)) {
            return true;
        }
        if (this.slide != null) {
            this.slide.to(((float)x - this.slideX) / Math.max(1.0f, this.slideWidth));
            return true;
        }
        if (this.dragging != null) {
            int dx = Math.round((float)(x - this.dragging.startX) / this.look.k);
            int dy = Math.round((float)(y - this.dragging.startY) / this.look.k);
            HubWindow window = this.dragging.window;
            if (this.dragging.mode == DragMode.MOVE) {
                window.x = this.dragging.fromX + dx;
                window.y = this.dragging.fromY + dy;
            } else {
                window.width = Math.max(240, this.dragging.fromX + dx);
                window.height = Math.max(180, this.dragging.fromY + dy);
            }
            window.clamp(this.hubWidth(), this.hubHeight());
            return true;
        }
        HubApp app = this.focusedApp();
        return app != null && app.drag(x, y);
    }

    public void release(int x, int y, int button) {
        HubApp app;
        MilliView milli = this.milliView();
        if (milli != null && milli.release(x, y)) {
            return;
        }
        if (this.wheelHere && this.wheel.holding() && button == 2) {
            this.wheel.commit(System.currentTimeMillis());
            this.wheelHere = false;
            return;
        }
        if (this.slide != null) {
            this.slide = null;
            this.hud.save();
            HubStore.get().save();
        }
        if (this.dragging != null) {
            this.dragging = null;
            HubStore.get().save();
        }
        if ((app = this.focusedApp()) != null) {
            app.release();
        }
    }

    public boolean scroll(int x, int y, double amount) {
        if (this.wheelHere && this.wheel.isOpen()) {
            return true;
        }
        HubWindow window = this.windowAt(x, y);
        HubApp app = window == null ? null : this.apps.find(window.id);
        return app != null && app.scroll(x, y, amount);
    }

    public boolean type(char character) {
        MilliView milli = this.milliView();
        if (milli != null && milli.typing()) {
            return milli.type(character);
        }
        if (this.capturing) {
            return true;
        }
        HubApp app = this.focusedApp();
        return app != null && app.type(character);
    }

    public boolean backspace() {
        MilliView milli = this.milliView();
        if (milli != null && milli.typing()) {
            return milli.backspace();
        }
        HubApp app = this.focusedApp();
        return app != null && app.backspace();
    }

    public boolean key(int code) {
        boolean typing;
        MilliView milli = this.milliView();
        if (milli != null && milli.typing()) {
            return milli.key(code, "glfw".equals(this.hud.keySpace()));
        }
        if (this.capturing) {
            if (!Hub.modifierKey(code, this.hud.keySpace())) {
                Hub.capture(code);
                this.capturing = false;
            }
            return true;
        }
        HubApp app = this.focusedApp();
        boolean bl = typing = app != null && app.typing();
        if ((!typing || Hub.chordKey()) && Hub.hubKey(code)) {
            Hub.keyDown();
            return true;
        }
        return app != null && app.key(code, this.enter(code));
    }

    public void keyReleased(int code) {
        for (HubApp app : this.apps.all()) {
            app.keyUp(code);
        }
    }

    public WebCursor cursor(int x, int y) {
        if (this.wheelHere && this.wheel.isOpen()) {
            return WebCursor.ARROW;
        }
        HubWindow window = this.windowAt(x, y);
        HubApp app = window == null ? null : this.apps.find(window.id);
        return app == null ? WebCursor.ARROW : app.cursor(x, y);
    }

    void openWheel() {
        this.wheel.open(false);
        this.wheelHere = true;
    }

    boolean wheelShown() {
        return this.wheelHere && this.wheel.isOpen();
    }

    public boolean escape() {
        MilliView milli = this.milliView();
        if (milli != null && milli.escape()) {
            return true;
        }
        if (Hub.milliOnly()) {
            this.close();
            return true;
        }
        if (this.wheelHere && this.wheel.isOpen()) {
            this.wheel.cancel();
            this.wheelHere = false;
            return true;
        }
        if (this.capturing) {
            this.capturing = false;
            return true;
        }
        if (this.menuFor != null) {
            this.menuFor = null;
            return true;
        }
        HubApp app = this.focusedApp();
        if (app != null && app.escape()) {
            return true;
        }
        this.close();
        return true;
    }

    public boolean typing() {
        MilliView milli = this.milliView();
        if (milli != null && milli.typing()) {
            return true;
        }
        HubApp app = this.focusedApp();
        return this.capturing || app != null && app.typing();
    }

    private boolean enter(int code) {
        if ("glfw".equals(this.hud.keySpace())) {
            return code == 257 || code == 335;
        }
        return code == 28 || code == 156;
    }

    static ModuleState state() {
        return Hub.state();
    }

    private static final class Drag {
        final HubWindow window;
        final DragMode mode;
        final int startX;
        final int startY;
        final int fromX;
        final int fromY;

        Drag(HubWindow window, DragMode mode, int startX, int startY, int fromX, int fromY) {
            this.window = window;
            this.mode = mode;
            this.startX = startX;
            this.startY = startY;
            this.fromX = fromX;
            this.fromY = fromY;
        }
    }

    private static enum DragMode {
        MOVE,
        SIZE;

    }
}

