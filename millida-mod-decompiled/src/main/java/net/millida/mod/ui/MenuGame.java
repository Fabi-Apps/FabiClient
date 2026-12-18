/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.minecraft.BanDetails
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_1267
 *  net.minecraft.class_2561
 *  net.minecraft.class_2596
 *  net.minecraft.class_310
 *  net.minecraft.class_320
 *  net.minecraft.class_3417
 *  net.minecraft.class_403
 *  net.minecraft.class_404
 *  net.minecraft.class_412
 *  net.minecraft.class_4189
 *  net.minecraft.class_420
 *  net.minecraft.class_4210
 *  net.minecraft.class_422
 *  net.minecraft.class_426
 *  net.minecraft.class_429
 *  net.minecraft.class_4325
 *  net.minecraft.class_437
 *  net.minecraft.class_440
 *  net.minecraft.class_442
 *  net.minecraft.class_443
 *  net.minecraft.class_446
 *  net.minecraft.class_458
 *  net.minecraft.class_526
 *  net.minecraft.class_5375
 *  net.minecraft.class_639
 *  net.minecraft.class_641
 *  net.minecraft.class_642
 *  net.minecraft.class_642$class_8678
 *  net.minecraft.class_6777
 *  net.minecraft.class_6880
 */
package net.millida.mod.ui;

import com.mojang.authlib.minecraft.BanDetails;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import net.millida.core.hosting.HostingPanel;
import net.millida.core.hud.HudHooks;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuHost;
import net.millida.core.menu.OptRow;
import net.millida.core.menu.ServerRow;
import net.millida.core.platform.LoaderMods;
import net.millida.mod.Millida;
import net.millida.mod.ui.GameOptions;
import net.millida.mod.ui.HostingScreens;
import net.millida.mod.ui.HudScreen;
import net.millida.mod.ui.MenuScreen;
import net.millida.mod.ui.MenuV23;
import net.millida.mod.ui.OnlineWarning;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_1267;
import net.minecraft.class_2561;
import net.minecraft.class_2596;
import net.minecraft.class_310;
import net.minecraft.class_320;
import net.minecraft.class_3417;
import net.minecraft.class_403;
import net.minecraft.class_404;
import net.minecraft.class_412;
import net.minecraft.class_4189;
import net.minecraft.class_420;
import net.minecraft.class_4210;
import net.minecraft.class_422;
import net.minecraft.class_426;
import net.minecraft.class_429;
import net.minecraft.class_4325;
import net.minecraft.class_437;
import net.minecraft.class_440;
import net.minecraft.class_442;
import net.minecraft.class_443;
import net.minecraft.class_446;
import net.minecraft.class_458;
import net.minecraft.class_526;
import net.minecraft.class_5375;
import net.minecraft.class_639;
import net.minecraft.class_641;
import net.minecraft.class_642;
import net.minecraft.class_6777;
import net.minecraft.class_6880;

final class MenuGame
implements MenuHost {
    private static final boolean MOD_MENU = LoaderMods.loaded("modmenu");

    MenuGame() {
    }

    private static class_310 client() {
        return class_310.method_1551();
    }

    @Override
    public String nick() {
        return MenuGame.client().method_1548().method_1676();
    }

    @Override
    public boolean licensed() {
        class_320 user = MenuGame.client().method_1548();
        UUID offline = UUID.nameUUIDFromBytes(("OfflinePlayer:" + user.method_1676()).getBytes(StandardCharsets.UTF_8));
        return user.method_44717() != null && !offline.equals(user.method_44717());
    }

    @Override
    public String uuid() {
        UUID id = MenuGame.client().method_1548().method_44717();
        return id == null ? "" : id.toString();
    }

    @Override
    public String gameVersion() {
        return Millida.started() ? Millida.platform().gameVersion() : "1.21.11";
    }

    @Override
    public boolean vanillaSettings() {
        return MenuV23.vanillaSettings();
    }

    @Override
    public void openVanilla(final String section) {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                class_437 parent = game.field_1755;
                game.method_1507((class_437)(switch (section) {
                    case "video" -> new class_446(parent, game, game.field_1690);
                    case "sound" -> new class_443(parent, game.field_1690);
                    case "controls" -> new class_458(parent, game.field_1690);
                    case "language" -> new class_426(parent, game.field_1690, game.method_1526());
                    case "chat" -> new class_404(parent, game.field_1690);
                    case "access" -> new class_4189(parent, game.field_1690);
                    case "skin" -> new class_440(parent, game.field_1690);
                    case "online" -> new class_6777(parent, game.field_1690);
                    case "packs" -> new class_5375(game.method_1520(), repository -> {
                        game.field_1690.method_49598(repository);
                        game.method_1507(parent);
                    }, game.method_1479(), (class_2561)class_2561.method_43471((String)"resourcePack.title"));
                    default -> new class_429(parent, game.field_1690);
                }));
            }
        });
    }

    @Override
    public Set<String> mods() {
        return LoaderMods.ids();
    }

    @Override
    public HostingPanel hostingPanel() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.hosting();
    }

    @Override
    public void openMillida() {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                game.method_1507((class_437)HudScreen.over(game.field_1755));
            }
        });
    }

    @Override
    public void openHosting() {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                if (HostingScreens.available()) {
                    HostingScreens.open(game.field_1755);
                } else {
                    MenuGame.this.openLink("https://millida.net/hosting");
                }
            }
        });
    }

    @Override
    public List<OptRow> options() {
        return GameOptions.rows(MenuGame.client());
    }

    @Override
    public void copy(String text) {
        MenuGame.client().field_1774.method_1455(text);
    }

    @Override
    public int fov() {
        return (Integer)MenuGame.client().field_1690.method_41808().method_41753();
    }

    @Override
    public void fov(int degrees) {
        class_310 game = MenuGame.client();
        if ((Integer)game.field_1690.method_41808().method_41753() != degrees) {
            game.field_1690.method_41808().method_41748((Integer)((Object)degrees));
            game.field_1690.method_1640();
        }
    }

    @Override
    public int difficulty() {
        class_310 game = MenuGame.client();
        return game.field_1687 == null || game.method_1562() == null ? -1 : game.field_1687.method_8407().method_5461();
    }

    @Override
    public void difficulty(int level) {
        class_310 game = MenuGame.client();
        if (game.field_1687 != null && game.method_1562() != null && game.field_1687.method_8407().method_5461() != level) {
            game.method_1562().method_52787((class_2596)new class_4210(class_1267.method_5462((int)level)));
        }
    }

    @Override
    public void openSingleplayer() {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                game.method_1507((class_437)new class_526(game.field_1755));
            }
        });
    }

    @Override
    public void openRealms() {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                game.method_1507((class_437)new class_4325(game.field_1755));
            }
        });
    }

    @Override
    public void openWardrobe() {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                if (Millida.started()) {
                    if (game.field_1755 instanceof MenuScreen && MenuV23.app().hasWardrobe()) {
                        MenuV23.app().open(MenuApp.Page.WARDROBE);
                        return;
                    }
                    game.method_1507((class_437)HudScreen.cosmetics());
                }
            }
        });
    }

    @Override
    public void openFriends() {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                if (Millida.started()) {
                    game.method_1507((class_437)HudScreen.friends());
                }
            }
        });
    }

    @Override
    public void openLink(String url) {
        if (url == null || (!url.startsWith("https://") || url.indexOf(32) >= 0) && !url.matches("millida://[A-Za-z0-9._:/?=&%-]{1,512}")) {
            return;
        }
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        try {
            if (os.contains("mac")) {
                new ProcessBuilder("open", url).start();
            } else if (os.contains("win")) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            } else {
                new ProcessBuilder("xdg-open", url).start();
            }
        }
        catch (IOException failed) {
            MenuGame.warn("Link " + url + " could not be opened: " + String.valueOf(failed));
        }
    }

    private static void warn(String message) {
        if (Millida.started()) {
            Millida.platform().logger().warn(message);
        }
    }

    @Override
    public boolean hasMods() {
        return true;
    }

    @Override
    public void openMods() {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                class_437 mods = MenuGame.modsScreen(game.field_1755);
                if (mods != null) {
                    game.method_1507(mods);
                }
            }
        });
    }

    private static class_437 modsScreen(class_437 parent) {
        if (!MOD_MENU) {
            return Millida.started() ? HudScreen.mods(parent) : null;
        }
        try {
            return (class_437)Class.forName("com.terraformersmc.modmenu.api.ModMenuApi").getMethod("createModsScreen", class_437.class).invoke(null, parent);
        }
        catch (ClassCastException | LinkageError | ReflectiveOperationException viaApi) {
            try {
                return (class_437)Class.forName("com.terraformersmc.modmenu.gui.ModsScreen").getConstructor(class_437.class).newInstance(parent);
            }
            catch (ClassCastException | LinkageError | ReflectiveOperationException viaScreen) {
                return Millida.started() ? HudScreen.mods(parent) : null;
            }
        }
    }

    @Override
    public void showVanillaTitle() {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                game.method_1507((class_437)new class_442());
            }
        });
    }

    @Override
    public void quit() {
        MenuGame.client().method_1592();
    }

    @Override
    public void click() {
        MenuGame.client().method_1483().method_4873((class_1113)class_1109.method_47978((class_6880)class_3417.field_15015, (float)1.0f));
    }

    @Override
    public int friendsOnline() {
        try {
            return Millida.started() ? Millida.core().friends().onlineCount() : -1;
        }
        catch (RuntimeException unavailable) {
            return -1;
        }
    }

    @Override
    public List<ServerRow> savedServers() {
        class_641 list = new class_641(MenuGame.client());
        list.method_2981();
        ArrayList<ServerRow> rows = new ArrayList<ServerRow>();
        for (int i = 0; i < list.method_2984(); ++i) {
            class_642 data = list.method_2982(i);
            if (data == null || data.method_52811()) continue;
            rows.add(new ServerRow(ServerRow.Source.SAVED, data.field_3752, data.field_3761, i));
        }
        return rows;
    }

    @Override
    public void connect(final ServerRow row) {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                if (game.field_1687 != null) {
                    game.field_1687.method_8525((class_2561)class_2561.method_43471((String)"multiplayer.status.quitting"));
                    game.method_76795((class_437)new class_442(), false);
                }
                final class_437 parent = game.field_1755;
                MenuGame.online(game, parent, new Runnable(){

                    @Override
                    public void run() {
                        MenuGame.join(game, parent, new class_642(row.name, row.address, class_642.class_8678.field_45611));
                    }
                });
            }
        });
    }

    private static void online(final class_310 game, final class_437 parent, Runnable then) {
        class_2561 refused = MenuGame.onlineRefused(game);
        if (refused != null) {
            game.method_1507((class_437)new class_403(new Runnable(){

                @Override
                public void run() {
                    game.method_1507(parent);
                }
            }, (class_2561)class_2561.method_43471((String)"menu.multiplayer"), refused));
            return;
        }
        if (game.field_1690.field_21840) {
            then.run();
            return;
        }
        game.method_1507((class_437)new OnlineWarning(parent, then));
    }

    private static class_2561 onlineRefused(class_310 game) {
        if (game.method_29043()) {
            return null;
        }
        if (game.method_53518()) {
            return class_2561.method_43471((String)"title.multiplayer.disabled.banned.name");
        }
        BanDetails ban = game.method_44647();
        if (ban != null) {
            return ban.expires() != null ? class_2561.method_43471((String)"title.multiplayer.disabled.banned.temporary") : class_2561.method_43471((String)"title.multiplayer.disabled.banned.permanent");
        }
        return class_2561.method_43471((String)"title.multiplayer.disabled");
    }

    private static void join(class_310 game, class_437 parent, class_642 data) {
        class_412.method_36877((class_437)parent, (class_310)game, (class_639)class_639.method_2950((String)data.field_3761), (class_642)data, (boolean)false, null);
    }

    @Override
    public void addServer() {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                class_437 parent = game.field_1755;
                class_642 data = new class_642("", "", class_642.class_8678.field_45611);
                game.method_1507((class_437)new class_422(parent, (class_2561)class_2561.method_43471((String)"manageServer.title"), confirmed -> {
                    if (confirmed) {
                        class_641 list = new class_641(game);
                        list.method_2981();
                        list.method_2988(data, false);
                        list.method_2987();
                    }
                    game.method_1507(parent);
                }, data));
            }
        });
    }

    @Override
    public void editServer(final ServerRow row) {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                class_437 parent = game.field_1755;
                class_641 list = new class_641(game);
                list.method_2981();
                class_642 saved = list.method_2982(row.savedIndex);
                if (saved == null) {
                    return;
                }
                class_642 edited = new class_642(saved.field_3752, saved.field_3761, saved.method_55616());
                edited.method_2996(saved);
                game.method_1507((class_437)new class_422(parent, (class_2561)class_2561.method_43471((String)"selectServer.edit"), confirmed -> {
                    if (confirmed) {
                        saved.field_3752 = edited.field_3752;
                        saved.field_3761 = edited.field_3761;
                        saved.method_2996(edited);
                        list.method_2987();
                    }
                    game.method_1507(parent);
                }, edited));
            }
        });
    }

    @Override
    public void removeServer(ServerRow row) {
        class_641 list = new class_641(MenuGame.client());
        list.method_2981();
        class_642 data = list.method_2982(row.savedIndex);
        if (data != null) {
            list.method_2983(data);
            list.method_2987();
        }
    }

    @Override
    public void directJoin() {
        final class_310 game = MenuGame.client();
        game.execute(new Runnable(){

            @Override
            public void run() {
                final class_437 parent = game.field_1755;
                MenuGame.online(game, parent, new Runnable(){

                    @Override
                    public void run() {
                        MenuGame.askAddress(game, parent);
                    }
                });
            }
        });
    }

    private static void askAddress(class_310 game, class_437 parent) {
        class_642 data = new class_642("", "", class_642.class_8678.field_45611);
        game.method_1507((class_437)new class_420(parent, confirmed -> {
            if (confirmed) {
                class_641 list = new class_641(game);
                list.method_2981();
                class_642 found = list.method_44295(data.field_3761);
                if (found == null) {
                    list.method_2988(data, true);
                    list.method_2987();
                    found = data;
                }
                MenuGame.join(game, parent, found);
            } else {
                game.method_1507(parent);
            }
        }, data));
    }
}

