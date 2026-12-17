/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.cef.handler.CefContextMenuHandler
 *  org.cef.handler.CefDisplayHandler
 *  org.cef.handler.CefLifeSpanHandler
 *  org.cef.handler.CefLoadHandler
 *  org.cef.handler.CefRequestHandler
 */
package net.millida.mod.hub;

import net.millida.core.web.WebCursor;
import net.millida.mod.hub.McefTab;
import org.cef.handler.CefContextMenuHandler;
import org.cef.handler.CefDisplayHandler;
import org.cef.handler.CefLifeSpanHandler;
import org.cef.handler.CefLoadHandler;
import org.cef.handler.CefRequestHandler;

interface McefDriver {
    public void begin();

    public boolean ready();

    public boolean failed();

    public float progress();

    public long downloadBytes();

    public McefTab open(String var1, int var2, int var3, Handlers var4);

    public WebCursor cursor(int var1);

    public static final class Handlers {
        final CefDisplayHandler display;
        final CefContextMenuHandler menu;
        final CefLoadHandler load;
        final CefRequestHandler request;
        final CefLifeSpanHandler life;

        Handlers(CefDisplayHandler display, CefContextMenuHandler menu, CefLoadHandler load, CefRequestHandler request, CefLifeSpanHandler life) {
            this.display = display;
            this.menu = menu;
            this.load = load;
            this.request = request;
            this.life = life;
        }
    }
}

