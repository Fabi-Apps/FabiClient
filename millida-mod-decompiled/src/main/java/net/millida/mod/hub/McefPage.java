/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.cef.browser.CefBrowser
 *  org.cef.browser.CefFrame
 *  org.cef.callback.CefCookieVisitor
 *  org.cef.callback.CefDragData
 *  org.cef.misc.BoolRef
 *  org.cef.network.CefCookie
 *  org.cef.network.CefCookieManager
 */
package net.millida.mod.hub;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.HudCanvas;
import net.millida.core.web.Web;
import net.millida.core.web.WebCursor;
import net.millida.core.web.WebEngine;
import net.millida.core.web.WebHandoff;
import net.millida.core.web.WebTyping;
import net.millida.mod.hub.McefEngine;
import net.millida.mod.hub.McefTab;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.callback.CefCookieVisitor;
import org.cef.callback.CefDragData;
import org.cef.misc.BoolRef;
import org.cef.network.CefCookie;
import org.cef.network.CefCookieManager;

final class McefPage
implements WebEngine.Page {
    static final String POPUPS = "popups";
    private static final long DOUBLE_CLICK_MILLIS = 400L;
    private static final int CLICK_SLOP = 4;
    private static final int MAX_CLICKS = 3;
    private static final char NO_CHARACTER = '\uffff';
    private static final long COOKIES_EVERY_MILLIS = 2000L;
    private final McefEngine engine;
    private final McefTab tab;
    private final CefBrowser cef;
    private final WebTyping typing;
    private boolean closed;
    private int width;
    private int height;
    private volatile float scale = 1.0f;
    private int lastX;
    private int lastY;
    private int pressed = -1;
    private boolean inside;
    private volatile WebCursor cursor = WebCursor.ARROW;
    private volatile CefDragData dragStarting;
    private volatile int dragAllowed;
    private volatile int dragOperation;
    private boolean dragging;
    private int lastClickButton = -1;
    private long lastClickAt;
    private int lastClickX;
    private int lastClickY;
    private int clicks;
    volatile long drawnAt;
    volatile boolean paused;
    volatile String url;
    volatile String title = "";
    volatile boolean loading = true;
    volatile boolean canBack;
    volatile boolean canForward;
    private volatile WebEngine.Certificate certificate;
    private volatile String popup;
    private volatile String popupsAllowedHost;
    private volatile int cookies;
    private volatile long cookiesAt;
    private volatile CookieCount counting;
    private volatile WebEngine.Menu menu;
    private static final long SETTLE_MILLIS = 1500L;
    private static final int MAX_TRIES = 3;
    private String asked;
    private boolean askedOurs;
    private long askedAt;
    private int tries;
    private volatile boolean handoffPending;
    private volatile boolean handoffDocument;

    McefPage(McefEngine engine, final McefTab tab, String url, int width, int height) {
        this.engine = engine;
        this.tab = tab;
        this.cef = tab.cef();
        this.typing = new WebTyping(new WebTyping.Sink(){

            @Override
            public void press(int key, boolean character) {
                tab.key(key, character, true);
            }

            @Override
            public void release(int key, boolean character) {
                tab.key(key, character, false);
            }

            @Override
            public void character(char character) {
                tab.character(character);
            }
        });
        this.url = url;
        this.width = width;
        this.height = height;
        tab.resize(width, height);
    }

    CefBrowser cef() {
        return this.cef;
    }

    void poll() {
        if (this.closed) {
            return;
        }
        String now = this.cef.getURL();
        if (McefPage.real(now)) {
            this.url = now;
        }
        this.canBack = this.cef.canGoBack();
        this.canForward = this.cef.canGoForward();
        this.loading = this.cef.isLoading();
        this.settle(now);
    }

    private void settle(String now) {
        boolean waited;
        if (this.asked == null) {
            return;
        }
        if (McefPage.real(now)) {
            this.asked = null;
            return;
        }
        boolean opened = now != null && !now.isEmpty() && !this.loading;
        boolean bl = waited = System.currentTimeMillis() - this.askedAt > 1500L;
        if (this.tries == 0 ? opened || waited : opened && waited) {
            if (this.tries == 3) {
                this.asked = null;
                return;
            }
            this.send();
        }
        this.loading = true;
    }

    private void send() {
        ++this.tries;
        this.askedAt = System.currentTimeMillis();
        this.handoffPending = this.askedOurs;
        this.cef.loadURL(this.asked);
    }

    void pause(boolean value) {
        if (this.closed || this.paused == value) {
            return;
        }
        this.paused = value;
        if (value) {
            this.releaseHeld();
            this.typing.releaseAll();
        }
        this.tab.frameRate(value ? 1 : 60);
        if (value) {
            this.tab.focus(false);
        }
    }

    void titled(String value) {
        this.title = value == null ? "" : value;
    }

    void navigated(String value) {
        if (McefPage.real(value)) {
            this.url = value;
        }
    }

    private static boolean real(String value) {
        return value != null && !value.isEmpty() && !"about:blank".equals(value);
    }

    boolean handoffNavigation(String requestUrl, String initiator) {
        boolean ours = this.handoffPending && (initiator == null || initiator.isEmpty()) && WebHandoff.launches(requestUrl);
        this.handoffPending = false;
        this.handoffDocument = ours;
        return ours;
    }

    boolean handoffDocument() {
        return this.handoffDocument;
    }

    void mainFrameStarted() {
        this.certificate = null;
        this.popup = null;
    }

    void certificateRejected(String requestUrl, String error) {
        if (Web.host(requestUrl).equals(Web.host(this.url))) {
            this.certificate = new WebEngine.Certificate(false, Web.host(requestUrl), error, 0L);
        }
    }

    void popupWanted(String target) {
        String next = Web.normalize(target);
        if (next == null) {
            return;
        }
        if (Web.host(this.url).equals(this.popupsAllowedHost) && !Web.messenger(next)) {
            this.cef.loadURL(next);
            return;
        }
        this.popup = next;
    }

    void contextMenu(int x, int y, int type, String link, String source, boolean image, int edit, String selection) {
        boolean linked = (type & 4) != 0 && McefPage.present(link);
        boolean pictured = image && McefPage.present(source);
        boolean editable = (type & 0x20) != 0;
        boolean selected = (type & 0x10) != 0 && McefPage.present(selection);
        ArrayList<WebEngine.Menu.Item> items = new ArrayList<WebEngine.Menu.Item>();
        if (linked) {
            McefPage.group(items, "open_link", true);
            McefPage.item(items, "copy_link", true);
        }
        if (pictured) {
            McefPage.group(items, "open_image", true);
            McefPage.item(items, "copy_image", true);
        }
        if (editable) {
            McefPage.group(items, "cut", (edit & 4) != 0);
            McefPage.item(items, "copy", (edit & 8) != 0);
            McefPage.item(items, "paste", (edit & 0x10) != 0);
            McefPage.item(items, "select_all", (edit & 0x40) != 0);
        } else if (selected) {
            McefPage.group(items, "copy", true);
        }
        if (items.isEmpty()) {
            McefPage.item(items, "back", this.canBack);
            McefPage.item(items, "forward", this.canForward);
            McefPage.item(items, "reload", true);
        }
        float at = this.scale;
        this.menu = new WebEngine.Menu((float)x / at, (float)y / at, linked ? link : "", pictured ? source : "", items);
    }

    private static boolean present(String value) {
        return value != null && !value.isEmpty();
    }

    private static void group(List<WebEngine.Menu.Item> items, String command, boolean enabled) {
        items.add(new WebEngine.Menu.Item(command, enabled, !items.isEmpty()));
    }

    private static void item(List<WebEngine.Menu.Item> items, String command, boolean enabled) {
        items.add(new WebEngine.Menu.Item(command, enabled, false));
    }

    @Override
    public WebEngine.Menu menu() {
        WebEngine.Menu pending = this.menu;
        this.menu = null;
        return pending;
    }

    @Override
    public void edit(String command) {
        if (this.closed) {
            return;
        }
        CefFrame frame = this.cef.getFocusedFrame();
        if (frame == null) {
            frame = this.cef.getMainFrame();
        }
        if (frame == null) {
            return;
        }
        if ("cut".equals(command)) {
            frame.cut();
        } else if ("copy".equals(command)) {
            frame.copy();
        } else if ("paste".equals(command)) {
            frame.paste();
        } else if ("select_all".equals(command)) {
            this.tab.selectAll(frame);
        }
    }

    @Override
    public void load(String target) {
        if (!this.closed) {
            this.popup = null;
            this.url = target;
            this.title = "";
            this.loading = true;
            this.asked = target;
            this.askedOurs = WebHandoff.claim(target);
            this.askedAt = System.currentTimeMillis();
            this.tries = 0;
            String now = this.cef.getURL();
            if (now != null && !now.isEmpty() && !this.cef.isLoading() || McefPage.real(now)) {
                this.send();
            }
        }
    }

    @Override
    public void back() {
        if (!this.closed) {
            this.cef.goBack();
        }
    }

    @Override
    public void forward() {
        if (!this.closed) {
            this.cef.goForward();
        }
    }

    @Override
    public void reload() {
        if (!this.closed) {
            this.cef.reload();
        }
    }

    @Override
    public void stop() {
        if (!this.closed) {
            this.cef.stopLoad();
            this.loading = false;
        }
    }

    @Override
    public boolean canBack() {
        return this.canBack;
    }

    @Override
    public boolean canForward() {
        return this.canForward;
    }

    @Override
    public String url() {
        return this.url;
    }

    @Override
    public String title() {
        return this.title;
    }

    @Override
    public boolean loading() {
        return this.loading;
    }

    @Override
    public boolean draw(HudCanvas canvas, float x, float y, float w, float h) {
        if (this.closed || w < 1.0f || h < 1.0f) {
            return false;
        }
        this.drawnAt = System.currentTimeMillis();
        this.pause(false);
        this.scale = Math.max(1, canvas.guiScale());
        int pixelsW = Math.max(1, Math.round(w * this.scale));
        int pixelsH = Math.max(1, Math.round(h * this.scale));
        if (pixelsW != this.width || pixelsH != this.height) {
            this.width = pixelsW;
            this.height = pixelsH;
            this.tab.resize(this.width, this.height);
            this.engine.viewport(this.width, this.height);
        }
        this.typing.settle();
        this.advanceDrag();
        Object frame = this.tab.frame();
        if (frame == null) {
            return false;
        }
        return canvas.image(frame, Math.round(x), Math.round(y), Math.round(w), Math.round(h), -1);
    }

    @Override
    public void mouseMoved(float x, float y) {
        if (this.closed) {
            return;
        }
        this.lastX = this.px(x);
        this.lastY = this.px(y);
        if (this.advanceDrag()) {
            this.tab.dragOver(this.lastX, this.lastY, this.dragAllowed);
            return;
        }
        this.inside = this.pressed >= 0 || this.inView();
        this.tab.move(this.lastX, this.lastY, this.pressed, !this.inside);
    }

    @Override
    public void mouseLeft() {
        if (this.closed || this.pressed >= 0 || !this.inside) {
            return;
        }
        this.inside = false;
        this.tab.move(this.lastX, this.lastY, this.pressed, true);
    }

    private boolean inView() {
        return this.lastX >= 0 && this.lastY >= 0 && this.lastX < this.width && this.lastY < this.height;
    }

    boolean dragStarted(CefDragData data, int allowed) {
        if (this.closed || data == null) {
            return false;
        }
        CefDragData copy = data.clone();
        if (copy == null) {
            return false;
        }
        copy.resetFileContents();
        this.dragOperation = 0;
        this.dragAllowed = allowed;
        this.dragStarting = copy;
        return true;
    }

    void dragOperation(int operation) {
        this.dragOperation = operation;
    }

    void cursorChanged(WebCursor next) {
        this.cursor = next;
    }

    @Override
    public WebCursor cursor() {
        if (this.dragging) {
            return this.dragOperation == 0 ? WebCursor.NOT_ALLOWED : WebCursor.MOVE;
        }
        return this.cursor;
    }

    private boolean advanceDrag() {
        CefDragData starting = this.dragStarting;
        if (starting != null) {
            this.dragStarting = null;
            if (this.pressed < 0) {
                this.tab.dragFinish(this.lastX, this.lastY, 0, false);
                return this.dragging;
            }
            this.dragging = true;
            this.tab.dragEnter(starting, this.lastX, this.lastY, this.dragAllowed);
        }
        return this.dragging;
    }

    @Override
    public void mouse(float x, float y, int button, boolean down) {
        if (this.closed) {
            return;
        }
        if (x >= 0.0f && y >= 0.0f) {
            this.lastX = this.px(x);
            this.lastY = this.px(y);
        }
        if (!down) {
            this.releaseHeld();
            return;
        }
        if (this.pressed >= 0) {
            this.releaseHeld();
        }
        long now = System.currentTimeMillis();
        boolean again = button == this.lastClickButton && now - this.lastClickAt <= 400L && Math.abs(this.lastX - this.lastClickX) <= 4 && Math.abs(this.lastY - this.lastClickY) <= 4;
        this.clicks = again ? this.clicks % 3 + 1 : 1;
        this.lastClickButton = button;
        this.lastClickAt = now;
        this.lastClickX = this.lastX;
        this.lastClickY = this.lastY;
        this.pressed = button;
        this.inside = true;
        this.tab.button(this.lastX, this.lastY, button, true, this.clicks);
    }

    private void releaseHeld() {
        if (this.pressed < 0) {
            return;
        }
        this.advanceDrag();
        int button = this.pressed;
        this.pressed = -1;
        if (this.dragging) {
            this.dragging = false;
            boolean drop = this.inView() && this.dragOperation != 0;
            this.tab.dragFinish(this.lastX, this.lastY, drop ? this.dragOperation : 0, drop);
            return;
        }
        this.tab.button(this.lastX, this.lastY, button, false, Math.max(1, this.clicks));
    }

    @Override
    public void scroll(float x, float y, double amount) {
        if (!this.closed) {
            this.tab.wheel(this.px(x), this.px(y), amount);
        }
    }

    @Override
    public void key(int code, boolean down) {
        if (this.closed) {
            return;
        }
        if (down) {
            this.typing.down(code);
        } else {
            this.typing.up(code);
        }
    }

    @Override
    public void type(char character) {
        if (!this.closed && character != '\u0000' && character != '\uffff') {
            this.typing.character(character);
        }
    }

    @Override
    public void focus(boolean focused) {
        if (this.closed) {
            return;
        }
        if (!focused) {
            this.releaseHeld();
            this.typing.releaseAll();
        }
        this.tab.focus(focused);
    }

    @Override
    public WebEngine.Certificate certificate() {
        return this.certificate;
    }

    @Override
    public int cookies() {
        long now = System.currentTimeMillis();
        if (!this.closed && now - this.cookiesAt >= 2000L) {
            CookieCount next;
            this.cookiesAt = now;
            CookieCount previous = this.counting;
            if (previous != null && !previous.visited) {
                this.cookies = 0;
            }
            this.counting = next = new CookieCount();
            CefCookieManager manager = CefCookieManager.getGlobalManager();
            if (manager != null && !manager.visitUrlCookies(this.url, true, (CefCookieVisitor)next)) {
                this.cookies = 0;
            }
        }
        return this.cookies;
    }

    @Override
    public void clearSiteData() {
        CefCookieManager manager = CefCookieManager.getGlobalManager();
        if (manager != null && manager.deleteCookies(this.url, "")) {
            this.cookies = 0;
            this.cookiesAt = 0L;
        }
    }

    @Override
    public String askedPermission() {
        return this.popup == null ? null : POPUPS;
    }

    @Override
    public String popupTarget() {
        return this.popup;
    }

    @Override
    public boolean relays(String permission) {
        return POPUPS.equals(permission);
    }

    @Override
    public void answer(String permission, boolean allow) {
        if (!POPUPS.equals(permission)) {
            return;
        }
        String pending = this.popup;
        this.popup = null;
        String string = this.popupsAllowedHost = allow ? Web.host(this.url) : null;
        if (allow && pending != null && !this.closed) {
            this.cef.loadURL(pending);
        }
    }

    @Override
    public void close() {
        if (this.closed) {
            return;
        }
        this.releaseHeld();
        this.typing.releaseAll();
        this.closed = true;
        this.engine.forget(this);
        this.tab.close();
    }

    private int px(float value) {
        return Math.round(value * this.scale);
    }

    private final class CookieCount
    implements CefCookieVisitor {
        volatile boolean visited;

        private CookieCount() {
        }

        public boolean visit(CefCookie cookie, int count, int total, BoolRef delete) {
            this.visited = true;
            if (McefPage.this.counting == this) {
                McefPage.this.cookies = total;
            }
            return false;
        }
    }
}

