/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.nio.file.Path;
import net.millida.core.MillidaCore;
import net.millida.core.MillidaSettings;
import net.millida.core.http.HttpTransport;
import net.millida.core.menu.MenuApi;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuFeeds;
import net.millida.core.menu.MenuHost;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.MenuPrefs;
import net.millida.core.menu.RoomInvites;

public final class MenuMain {
    private static Mod mod;
    private static MenuPrefs prefs;
    private static MenuApp app;
    private static boolean held;

    private MenuMain() {
    }

    public static synchronized void mod(Mod value) {
        mod = value;
    }

    public static synchronized void hold(boolean value) {
        held = value;
    }

    public static synchronized MenuPrefs prefs() {
        if (prefs == null) {
            prefs = MenuPrefs.shared();
            Mod running = mod;
            prefs.load(running != null && running.started() ? running.configFile() : null);
        }
        return prefs;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean replacesTitle(boolean inWorld) {
        Class<MenuMain> clazz = MenuMain.class;
        synchronized (MenuMain.class) {
            Mod running = mod;
            boolean hold = held;
            // ** MonitorExit[var3_1] (shouldn't be in output)
            boolean started = running != null && running.started();
            return MenuMain.decide(inWorld, hold, started, started && MenuMain.prefs().millidaMenu()) && MenuLang.ready();
        }
    }

    static boolean decide(boolean inWorld, boolean hold, boolean started, boolean millidaMenu) {
        return !inWorld && !hold && started && millidaMenu;
    }

    public static synchronized MenuApp app(MenuHost host) {
        if (app == null) {
            MenuFeeds feeds = new MenuFeeds(MenuMain.api());
            app = new MenuApp(host, feeds, MenuMain.prefs());
            RoomInvites.bind(feeds, host);
        }
        return app;
    }

    public static synchronized MenuApp built() {
        return app;
    }

    private static MenuApi api() {
        return new MenuApi(){

            @Override
            public HttpTransport.Reply get(String path) {
                Mod running = mod;
                return running.core().transport().getTextSignedReply(running.settings().apiRoot() + path);
            }

            @Override
            public HttpTransport.Reply post(String path, String body) {
                Mod running = mod;
                return running.core().transport().postJsonReply(running.settings().apiRoot() + path, body, true);
            }

            @Override
            public HttpTransport.Reply delete(String path) {
                Mod running = mod;
                return running.core().transport().sendJsonReply("DELETE", running.settings().apiRoot() + path, null, null);
            }

            @Override
            public void adopt(String accessToken) {
                Mod running = mod;
                if (running != null && running.started() && accessToken != null && !accessToken.isEmpty()) {
                    running.settings().token(accessToken);
                }
            }

            @Override
            public boolean signedIn() {
                Mod running = mod;
                return running != null && running.started() && running.settings().hasToken();
            }
        };
    }

    static synchronized void resetForTest() {
        mod = null;
        prefs = null;
        app = null;
        held = false;
    }

    public static interface Mod {
        public boolean started();

        public MillidaCore core();

        public MillidaSettings settings();

        public Path configFile();
    }
}

