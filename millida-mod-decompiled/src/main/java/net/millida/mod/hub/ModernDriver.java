/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.dimaskama.mcef.api.MCEFApi
 *  net.dimaskama.mcef.api.MCEFApi$Initialization
 *  net.dimaskama.mcef.api.MCEFApi$Initialization$Stage
 *  net.dimaskama.mcef.api.MCEFBrowser
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  org.cef.CefClient
 */
package net.millida.mod.hub;

import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import net.dimaskama.mcef.api.MCEFApi;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.millida.core.web.WebBundle;
import net.millida.core.web.WebCursor;
import net.millida.core.web.WebIsolation;
import net.millida.mod.hub.McefDriver;
import net.millida.mod.hub.McefEngine;
import net.millida.mod.hub.McefTab;
import net.millida.mod.hub.ModernTab;
import org.cef.CefClient;

final class ModernDriver
implements McefDriver {
    private volatile MCEFApi api;
    private volatile boolean started;
    private volatile boolean failed;
    private boolean hooked;

    private ModernDriver() {
    }

    static void start() {
        McefEngine engine = McefEngine.start(new ModernDriver());
        ClientTickEvents.END_CLIENT_TICK.register(client -> engine.tick());
    }

    private static Path natives() {
        return FabricLoader.getInstance().getConfigDir().resolve("mcef-modern").resolve("jcef");
    }

    private static boolean nativesPresent() {
        return Files.isRegularFile(ModernDriver.natives().resolve("install.lock"), new LinkOption[0]);
    }

    @Override
    public synchronized void begin() {
        if (this.started) {
            return;
        }
        this.started = true;
        MCEFApi.getInstanceFuture().whenComplete((ready, error) -> {
            if (error != null || ready == null) {
                System.err.println("FabiClient: in-game browser did not start, a restart may help: " + String.valueOf(error));
                this.failed = true;
                return;
            }
            if (!WebIsolation.enforced()) {
                System.err.println("FabiClient: in-game browser stays off, the engine would start without the same-origin policy");
                this.failed = true;
                return;
            }
            this.api = ready;
        });
    }

    @Override
    public boolean ready() {
        return this.api != null;
    }

    @Override
    public boolean failed() {
        return this.failed;
    }

    @Override
    public float progress() {
        if (!this.started || this.api != null) {
            return -1.0f;
        }
        MCEFApi.Initialization init = MCEFApi.initialize();
        return init.getStage() == MCEFApi.Initialization.Stage.DOWNLOADING ? Math.max(0.0f, init.getPercentage()) : -1.0f;
    }

    @Override
    public long downloadBytes() {
        return ModernDriver.nativesPresent() ? 0L : WebBundle.nativesBytes();
    }

    @Override
    public McefTab open(String url, int width, int height, McefDriver.Handlers handlers) {
        MCEFBrowser browser = this.api.createBrowser(url, false);
        this.hook(browser.getCefBrowser().getClient(), handlers);
        return new ModernTab(browser);
    }

    private void hook(CefClient client, McefDriver.Handlers handlers) {
        if (this.hooked || client == null) {
            return;
        }
        this.hooked = true;
        client.addDisplayHandler(handlers.display);
        client.addContextMenuHandler(handlers.menu);
        client.addLoadHandler(handlers.load);
        client.addRequestHandler(handlers.request);
        client.addLifeSpanHandler(handlers.life);
    }

    @Override
    public WebCursor cursor(int raw) {
        return WebCursor.awt(raw);
    }
}

