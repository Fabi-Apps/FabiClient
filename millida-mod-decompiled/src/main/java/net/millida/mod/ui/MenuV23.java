/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  net.minecraft.class_4749
 *  net.minecraft.class_500
 */
package net.millida.mod.ui;

import net.millida.core.http.HttpTransport;
import net.millida.core.hud.visual.scene.SceneBackdrop;
import net.millida.core.menu.LogoLayout;
import net.millida.core.menu.MenuApi;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuFeeds;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.MenuPrefs;
import net.millida.core.menu.RoomInvites;
import net.millida.core.menu.SignIn;
import net.millida.mod.Millida;
import net.millida.mod.ui.MenuGame;
import net.millida.mod.ui.MenuScreen;
import net.millida.mod.ui.MenuStyleDraw;
import net.millida.mod.ui.MenuWardrobe;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_4749;
import net.minecraft.class_500;

public final class MenuV23 {
    private static MenuApp app;
    private static MenuPrefs prefs;
    private static boolean held;
    private static int forcedRatio;
    private static boolean vanillaSettings;
    private static boolean installed;

    public static void pixelRatio(int value) {
        forcedRatio = value;
        LogoLayout.ratio(value);
    }

    static int pixelRatio() {
        return forcedRatio;
    }

    private MenuV23() {
    }

    public static void hold(boolean value) {
        held = value;
    }

    public static synchronized MenuPrefs prefs() {
        if (prefs == null) {
            prefs = MenuPrefs.shared();
            prefs.load(Millida.started() && Millida.platform() != null ? Millida.platform().configFile() : null);
        }
        return prefs;
    }

    public static synchronized MenuApp app() {
        if (app == null) {
            MenuApi api = new MenuApi(){

                @Override
                public HttpTransport.Reply get(String path) {
                    return Millida.core().transport().getTextSignedReply(Millida.settings().apiRoot() + path);
                }

                @Override
                public HttpTransport.Reply post(String path, String body) {
                    return Millida.core().transport().postJsonReply(Millida.settings().apiRoot() + path, body, true);
                }

                @Override
                public HttpTransport.Reply delete(String path) {
                    return Millida.core().transport().sendJsonReply("DELETE", Millida.settings().apiRoot() + path, null, null);
                }

                @Override
                public void adopt(String accessToken) {
                    if (Millida.started() && accessToken != null && !accessToken.isEmpty()) {
                        Millida.settings().token(accessToken);
                    }
                }

                @Override
                public boolean signedIn() {
                    return Millida.started() && Millida.settings().hasToken();
                }
            };
            MenuFeeds feeds = new MenuFeeds(api);
            MenuGame game = new MenuGame();
            app = new MenuApp(game, feeds, MenuV23.prefs());
            RoomInvites.bind(feeds, game);
            app.wardrobeSource(new MenuWardrobe());
        }
        return app;
    }

    private static boolean ownsMultiplayer(class_437 screen) {
        return screen.getClass() == class_500.class || screen.getClass() == class_4749.class;
    }

    public static void vanillaSettings(boolean value) {
        vanillaSettings = value;
    }

    static boolean vanillaSettings() {
        return vanillaSettings;
    }

    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        SceneBackdrop.turning(false);
        SignIn.opener(after -> class_310.method_1551().execute(() -> {
            MenuV23.app().signIn(after);
            class_310.method_1551().method_1507((class_437)new MenuScreen(MenuV23.app()));
        }));
        MenuStyleDraw.accounts(parent -> {
            MenuV23.app().openAccounts(() -> class_310.method_1551().method_1507(parent));
            class_310.method_1551().method_1507((class_437)new MenuScreen(MenuV23.app()));
        });
    }

    public static class_437 replace(class_437 next) {
        class_310 client = class_310.method_1551();
        if (next == null || client.field_1687 != null || held || !Millida.started() || !MenuV23.prefs().millidaMenu() || !MenuLang.ready()) {
            return null;
        }
        if (MenuV23.ownsMultiplayer(next)) {
            MenuV23.app().open(MenuApp.Page.NET);
            return new MenuScreen(MenuV23.app());
        }
        if (next.getClass() == class_442.class) {
            return new MenuScreen(MenuV23.app());
        }
        return null;
    }

    public static void tick(class_310 client) {
        SceneBackdrop.turning(false);
        class_437 next = MenuV23.replace(client.field_1755);
        if (next != null) {
            client.method_1507(next);
        }
    }

    public static class_4185 backToMillida(class_437 screen) {
        if (screen.getClass() != class_442.class || !Millida.started() || MenuV23.prefs().millidaMenu()) {
            return null;
        }
        return class_4185.method_46430((class_2561)class_2561.method_43470((String)MenuLang.text("menu23.set.menu.millida")), self -> {
            MenuV23.prefs().millidaMenu(true);
            class_310.method_1551().method_1507((class_437)new MenuScreen(MenuV23.app()));
        }).method_46434(6, 6, 130, 20).method_46431();
    }
}

