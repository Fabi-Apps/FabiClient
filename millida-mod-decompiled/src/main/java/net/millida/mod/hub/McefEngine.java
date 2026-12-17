/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.cef.browser.CefBrowser
 *  org.cef.browser.CefFrame
 *  org.cef.callback.CefCallback
 *  org.cef.callback.CefContextMenuParams
 *  org.cef.callback.CefContextMenuParams$MediaType
 *  org.cef.callback.CefDragData
 *  org.cef.callback.CefMenuModel
 *  org.cef.handler.CefContextMenuHandler
 *  org.cef.handler.CefContextMenuHandlerAdapter
 *  org.cef.handler.CefDisplayHandler
 *  org.cef.handler.CefDisplayHandlerAdapter
 *  org.cef.handler.CefLifeSpanHandler
 *  org.cef.handler.CefLifeSpanHandlerAdapter
 *  org.cef.handler.CefLoadHandler
 *  org.cef.handler.CefLoadHandler$ErrorCode
 *  org.cef.handler.CefLoadHandlerAdapter
 *  org.cef.handler.CefRequestHandler
 *  org.cef.handler.CefRequestHandlerAdapter
 *  org.cef.handler.CefResourceRequestHandler
 *  org.cef.handler.CefResourceRequestHandlerAdapter
 *  org.cef.misc.BoolRef
 *  org.cef.network.CefRequest
 *  org.cef.network.CefRequest$ResourceType
 *  org.cef.network.CefRequest$TransitionType
 */
package net.millida.mod.hub;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.millida.core.web.Web;
import net.millida.core.web.WebEngine;
import net.millida.core.web.WebHandoff;
import net.millida.mod.hub.BrowserFaults;
import net.millida.mod.hub.McefDrags;
import net.millida.mod.hub.McefDriver;
import net.millida.mod.hub.McefPage;
import net.millida.mod.hub.McefTab;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.callback.CefCallback;
import org.cef.callback.CefContextMenuParams;
import org.cef.callback.CefDragData;
import org.cef.callback.CefMenuModel;
import org.cef.handler.CefContextMenuHandler;
import org.cef.handler.CefContextMenuHandlerAdapter;
import org.cef.handler.CefDisplayHandler;
import org.cef.handler.CefDisplayHandlerAdapter;
import org.cef.handler.CefLifeSpanHandler;
import org.cef.handler.CefLifeSpanHandlerAdapter;
import org.cef.handler.CefLoadHandler;
import org.cef.handler.CefLoadHandlerAdapter;
import org.cef.handler.CefRequestHandler;
import org.cef.handler.CefRequestHandlerAdapter;
import org.cef.handler.CefResourceRequestHandler;
import org.cef.handler.CefResourceRequestHandlerAdapter;
import org.cef.misc.BoolRef;
import org.cef.network.CefRequest;

final class McefEngine
implements WebEngine,
McefDrags.Target {
    private static final CefResourceRequestHandler HUB_MARK = new CefResourceRequestHandlerAdapter(){

        public boolean onBeforeResourceLoad(CefBrowser browser, CefFrame frame, CefRequest request) {
            String marked = WebHandoff.markUserAgent(request.getURL(), request.getHeaderByName("User-Agent"));
            if (marked != null) {
                request.setHeaderByName("User-Agent", marked, true);
            }
            return false;
        }
    };
    static final int ACTIVE_FPS = 60;
    static final int PAUSED_FPS = 1;
    private static final long PAUSE_AFTER_MILLIS = 500L;
    private static final String FAIL_ENGINE = "hub.web.fail_engine";
    static final String BLANK = "about:blank";
    private static final int INITIAL_WIDTH = 1024;
    private static final int INITIAL_HEIGHT = 640;
    private final McefDriver driver;
    private final McefDriver.Handlers handlers = this.handlers();
    private final List<McefPage> pages = new CopyOnWriteArrayList<McefPage>();
    private final Map<CefBrowser, McefPage> byBrowser = new ConcurrentHashMap<CefBrowser, McefPage>();
    private volatile boolean warm;
    private McefPage spare;
    private int viewWidth = 1024;
    private int viewHeight = 640;

    private McefEngine(McefDriver driver) {
        this.driver = driver;
    }

    static McefEngine start(McefDriver driver) {
        BrowserFaults.install();
        McefEngine engine = new McefEngine(driver);
        Web.use(engine);
        McefDrags.use(engine);
        return engine;
    }

    @Override
    public WebEngine.Stage stage() {
        if (this.driver.failed()) {
            return WebEngine.Stage.RESTART;
        }
        if (this.driver.ready()) {
            return WebEngine.Stage.READY;
        }
        this.driver.begin();
        return WebEngine.Stage.INSTALLING;
    }

    @Override
    public float progress() {
        return this.driver.progress();
    }

    @Override
    public long downloadBytes() {
        return this.driver.downloadBytes();
    }

    @Override
    public String failure() {
        return this.driver.failed() ? FAIL_ENGINE : null;
    }

    @Override
    public void install() {
        this.driver.begin();
    }

    @Override
    public void warm() {
        this.warm = true;
        this.driver.begin();
        this.prepareSpare();
    }

    @Override
    public void cool() {
        this.warm = false;
        McefPage idle = this.spare;
        this.spare = null;
        if (idle != null) {
            idle.close();
        }
    }

    @Override
    public WebEngine.Page open(String url) {
        McefPage page = this.spare;
        if (page != null) {
            this.spare = null;
            page.load(url);
            this.pages.add(page);
            return page;
        }
        page = this.create(WebHandoff.hides(url) ? BLANK : url);
        if (page != null) {
            if (WebHandoff.hides(url)) {
                page.load(url);
            }
            this.pages.add(page);
        }
        return page;
    }

    private McefPage create(String url) {
        if (!this.driver.ready()) {
            return null;
        }
        McefTab tab = this.driver.open(url, this.viewWidth, this.viewHeight, this.handlers);
        if (tab == null) {
            return null;
        }
        McefPage page = new McefPage(this, tab, url, this.viewWidth, this.viewHeight);
        this.byBrowser.put(page.cef(), page);
        return page;
    }

    private void prepareSpare() {
        if (!(this.warm && this.spare == null && this.driver.ready() && this.pages.isEmpty())) {
            return;
        }
        McefPage page = this.create(BLANK);
        if (page != null) {
            page.pause(true);
            this.spare = page;
        }
    }

    void viewport(int width, int height) {
        this.viewWidth = width;
        this.viewHeight = height;
    }

    void forget(McefPage page) {
        this.pages.remove(page);
        this.byBrowser.remove(page.cef());
        if (this.spare == page) {
            this.spare = null;
        }
    }

    void tick() {
        this.prepareSpare();
        long now = System.currentTimeMillis();
        for (McefPage page : this.pages) {
            page.poll();
            if (page.paused || now - page.drawnAt <= 500L) continue;
            page.pause(true);
        }
    }

    private McefPage find(CefBrowser browser) {
        return browser == null ? null : this.byBrowser.get(browser);
    }

    private McefDriver.Handlers handlers() {
        CefDisplayHandlerAdapter display = new CefDisplayHandlerAdapter(){

            public void onTitleChange(CefBrowser browser, String title) {
                McefPage page = McefEngine.this.find(browser);
                if (page != null) {
                    page.titled(title);
                }
            }

            public void onAddressChange(CefBrowser browser, CefFrame frame, String url) {
                McefPage page = McefEngine.this.find(browser);
                if (page != null && frame != null && frame.isMain()) {
                    page.navigated(url);
                }
            }

            public boolean onCursorChange(CefBrowser browser, int cursor) {
                McefPage page = McefEngine.this.find(browser);
                if (page != null) {
                    page.cursorChanged(McefEngine.this.driver.cursor(cursor));
                }
                return false;
            }
        };
        CefContextMenuHandlerAdapter menu = new CefContextMenuHandlerAdapter(){

            public void onBeforeContextMenu(CefBrowser browser, CefFrame frame, CefContextMenuParams params, CefMenuModel model) {
                McefPage page = McefEngine.this.find(browser);
                if (page == null || params == null) {
                    return;
                }
                if (model != null) {
                    model.clear();
                }
                page.contextMenu(params.getXCoord(), params.getYCoord(), params.getTypeFlags(), params.getLinkUrl(), params.getSourceUrl(), params.getMediaType() == CefContextMenuParams.MediaType.CM_MEDIATYPE_IMAGE, params.getEditStateFlags(), params.getSelectionText());
            }
        };
        CefLoadHandlerAdapter load = new CefLoadHandlerAdapter(){

            public void onLoadStart(CefBrowser browser, CefFrame frame, CefRequest.TransitionType transition) {
                McefPage page = McefEngine.this.find(browser);
                if (page != null && frame != null && frame.isMain()) {
                    page.mainFrameStarted();
                }
            }
        };
        CefRequestHandlerAdapter request = new CefRequestHandlerAdapter(){

            public CefResourceRequestHandler getResourceRequestHandler(CefBrowser browser, CefFrame frame, CefRequest request, boolean isNavigation, boolean isDownload, String requestInitiator, BoolRef disableDefaultHandling) {
                McefPage page = McefEngine.this.find(browser);
                if (page == null) {
                    return null;
                }
                if (isNavigation && request != null && request.getResourceType() == CefRequest.ResourceType.RT_MAIN_FRAME) {
                    return page.handoffNavigation(request.getURL(), requestInitiator) ? HUB_MARK : null;
                }
                boolean spent = frame != null && frame.isMain() && request != null && !isNavigation && page.handoffDocument() && WebHandoff.spends(request.getURL());
                return spent ? HUB_MARK : null;
            }

            public boolean onCertificateError(CefBrowser browser, CefLoadHandler.ErrorCode error, String requestUrl, CefCallback callback) {
                McefPage page = McefEngine.this.find(browser);
                if (page != null) {
                    page.certificateRejected(requestUrl, error == null ? "" : error.name());
                }
                return false;
            }
        };
        CefLifeSpanHandlerAdapter life = new CefLifeSpanHandlerAdapter(){

            public boolean onBeforePopup(CefBrowser browser, CefFrame frame, String targetUrl, String targetName) {
                McefPage page = McefEngine.this.find(browser);
                if (page == null) {
                    return false;
                }
                if (frame != null && !frame.isMain()) {
                    return true;
                }
                page.popupWanted(targetUrl);
                return true;
            }

            public boolean doClose(CefBrowser browser) {
                return browser.doClose();
            }
        };
        return new McefDriver.Handlers((CefDisplayHandler)display, (CefContextMenuHandler)menu, (CefLoadHandler)load, (CefRequestHandler)request, (CefLifeSpanHandler)life);
    }

    @Override
    public boolean started(CefBrowser browser, CefDragData data, int allowed) {
        McefPage page = this.find(browser);
        return page != null && page.dragStarted(data, allowed);
    }

    @Override
    public void operation(CefBrowser browser, int operation) {
        McefPage page = this.find(browser);
        if (page != null) {
            page.dragOperation(operation);
        }
    }
}

