/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents
 *  net.fabricmc.fabric.api.client.screen.v1.Screens
 *  net.minecraft.class_2561
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_339
 *  net.minecraft.class_342
 *  net.minecraft.class_364
 *  net.minecraft.class_3928
 *  net.minecraft.class_408
 *  net.minecraft.class_4185
 *  net.minecraft.class_4185$class_4241
 *  net.minecraft.class_429
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  net.minecraft.class_443
 *  net.minecraft.class_446
 *  net.minecraft.class_465
 *  net.minecraft.class_4667
 *  net.minecraft.class_473
 *  net.minecraft.class_525
 *  net.minecraft.class_5250
 *  net.minecraft.class_526
 *  net.minecraft.class_5348
 *  net.minecraft.class_5375
 *  net.minecraft.class_6599
 *  net.minecraft.class_7743
 *  net.minecraft.class_7842
 *  net.minecraft.class_7919
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.millida.core.hud.HudHooks;
import net.millida.core.i18n.Lang;
import net.millida.core.menu.MenuLang;
import net.millida.core.music.MusicPlayer;
import net.millida.mod.Millida;
import net.millida.mod.ui.ButtonIcons;
import net.millida.mod.ui.FirstRun;
import net.millida.mod.ui.GraphicsAuto;
import net.millida.mod.ui.HudScreen;
import net.millida.mod.ui.MenuScreen;
import net.millida.mod.ui.MenuStyleDraw;
import net.millida.mod.ui.MillidaOptionsScreen;
import net.millida.mod.ui.SearchBox;
import net.millida.mod.ui.SettingsIndex;
import net.millida.mod.ui.SettingsSearchScreen;
import net.millida.mod.ui.SetupScreen;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_339;
import net.minecraft.class_342;
import net.minecraft.class_364;
import net.minecraft.class_3928;
import net.minecraft.class_408;
import net.minecraft.class_4185;
import net.minecraft.class_429;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_443;
import net.minecraft.class_446;
import net.minecraft.class_465;
import net.minecraft.class_4667;
import net.minecraft.class_473;
import net.minecraft.class_525;
import net.minecraft.class_5250;
import net.minecraft.class_526;
import net.minecraft.class_5348;
import net.minecraft.class_5375;
import net.minecraft.class_6599;
import net.minecraft.class_7743;
import net.minecraft.class_7842;
import net.minecraft.class_7919;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;

public final class VanillaSettings {
    public static final boolean ENABLED = true;
    static final int ICON = 20;
    static final int GAP = 4;
    static final int EDGE = 8;
    static final int WIDE = 170;
    static final int TITLE_HALF = 60;
    private static final int FIELD_MAX = 240;
    private static final int SEARCH_GAP = 8;
    private static final Map<Object, Boolean> OURS = new WeakHashMap<Object, Boolean>();
    private static final Map<Object, Boolean> WIDES = new WeakHashMap<Object, Boolean>();
    private static final Map<class_437, SearchBox> fields = new WeakHashMap<class_437, SearchBox>();
    private static final Map<class_437, int[]> spans = new WeakHashMap<class_437, int[]>();

    private VanillaSettings() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> MusicPlayer.world(client.field_1687 != null));
        MenuStyleDraw.styled = screen -> screen instanceof class_429 || screen instanceof class_4667 || screen instanceof class_5375 || screen instanceof class_525 || screen instanceof class_526;
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (Millida.started() && (screen instanceof MenuScreen || screen instanceof class_442)) {
                ScreenEvents.afterTick((class_437)screen).register(self -> FirstRun.check(client, self));
            }
        });
        HudHooks.menuLook(() -> {
            class_310 game = class_310.method_1551();
            VanillaSettings.openSettings(game, game.field_1755);
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!Millida.started() || screen instanceof HudScreen || !VanillaSettings.opensOver(screen)) {
                return;
            }
            ScreenKeyboardEvents.allowKeyPress((class_437)screen).register((self, key) -> {
                boolean typing;
                class_304 mapping = VanillaSettings.menuMapping(client);
                boolean bl = typing = self.method_25399() instanceof class_342 && key.comp_4795() >= 32 && key.comp_4795() <= 162;
                if (mapping == null || mapping.method_1415() || !mapping.method_1417(key) || typing || !HudHooks.started()) {
                    return true;
                }
                client.method_1507((class_437)HudScreen.over(self));
                return false;
            });
        });
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!Millida.started() || !(screen instanceof class_429) && !(screen instanceof class_4667) || SettingsIndex.building) {
                return;
            }
            List buttons = Screens.getButtons((class_437)screen);
            buttons.removeIf(OURS::containsKey);
            ArrayList<class_4185> header = new ArrayList<class_4185>();
            if (screen instanceof SettingsSearchScreen) {
                header.add(VanillaSettings.icon(client, "x", "gui.back", self -> screen.method_25419()));
            } else if (screen instanceof class_429) {
                SearchBox box = VanillaSettings.searchField(client, screen, "");
                box.method_1863(text -> {
                    if (!text.isEmpty()) {
                        client.method_1507((class_437)new SettingsSearchScreen(screen, client.field_1690, (String)text));
                    }
                });
                for (Object widgetIter : (buttons)) {
                    class_339 widget = (class_339)widgetIter;
                    if (!(widget instanceof class_7842) || widget.method_46427() >= 26) continue;
                    widget.field_22764 = false;
                }
                OURS.put((Object)box, Boolean.TRUE);
                buttons.add(box);
                screen.method_25395((class_364)box);
                ScreenEvents.afterTick((class_437)screen).register(self -> VanillaSettings.placeField(self, box));
                fields.put(screen, box);
            } else {
                if (screen instanceof class_443) {
                    header.add(VanillaSettings.icon(client, "music", "menu23.radio.title", self -> VanillaSettings.openSettings(client, screen, "radio")));
                }
                header.add(VanillaSettings.icon(client, "search", "menu23.vs.search", self -> client.method_1507((class_437)new SettingsSearchScreen(screen, client.field_1690, ""))));
            }
            buttons.addAll(header);
            HashMap<class_339, int[]> grid = new HashMap<class_339, int[]>();
            if (screen instanceof class_429) {
                class_4185 millida = VanillaSettings.gridButton(client, MenuLang.text("menu23.vs.millida.fn"), "millida-mark", self -> VanillaSettings.openSettings(client, screen));
                class_4185 mods = VanillaSettings.gridButton(client, Lang.tr("menu.page.mods"), "tab-mods", self -> client.method_1507((class_437)HudScreen.mods(screen)));
                class_4185 quick = VanillaSettings.gridButton(client, MenuLang.text("menu23.vs.quick"), "bolt", self -> client.method_1507((class_437)HudScreen.over(screen)));
                quick.method_47400(class_7919.method_47407((class_2561)class_2561.method_43470((String)VanillaSettings.quickLabel(client))));
                grid.putAll(VanillaSettings.intoGrid(screen, buttons, millida, mods, quick));
                buttons.add(millida);
                buttons.add(mods);
                buttons.add(quick);
                int left = Integer.MAX_VALUE;
                int right = Integer.MIN_VALUE;
                for (Map.Entry spot : grid.entrySet()) {
                    left = Math.min(left, ((int[])spot.getValue())[0]);
                    right = Math.max(right, ((int[])spot.getValue())[0] + ((class_339)spot.getKey()).method_25368());
                }
                if (left < right) {
                    spans.put(screen, new int[]{left, right});
                    SearchBox box = fields.get(screen);
                    if (box != null) {
                        VanillaSettings.placeField(screen, box);
                    }
                }
            }
            if (screen instanceof class_446) {
                GraphicsAuto.attach(client, (class_446)screen);
            }
            ScreenEvents.afterTick((class_437)screen).register(self -> {
                VanillaSettings.place(self, header);
                VanillaSettings.keep(grid);
                if (self instanceof class_446) {
                    GraphicsAuto.tick(client, (class_446)self);
                }
            });
            VanillaSettings.place(screen, header);
            VanillaSettings.keep(grid);
        });
    }

    public static void showSetup(class_437 parent) {
        class_310.method_1551().method_1507((class_437)new SetupScreen(parent));
    }

    private static class_4185 icon(class_310 client, String icon, String nameKey, class_4185.class_4241 press) {
        String name = nameKey.startsWith("menu23.") ? MenuLang.text(nameKey) : class_2561.method_43471((String)nameKey).getString();
        boolean drawn = MenuStyleDraw.replacesLogo();
        class_5250 words = drawn ? class_2561.method_43473() : class_2561.method_43470((String)VanillaSettings.shortWord(icon, name));
        int width = drawn ? 20 : Math.max(20, client.field_1772.method_27525((class_5348)words) + 10);
        class_4185 button = class_4185.method_46430((class_2561)words, (class_4185.class_4241)press).method_46434(0, 6, width, 20).method_46436(class_7919.method_47407((class_2561)class_2561.method_43470((String)name))).method_46431();
        ButtonIcons.force((class_339)button, icon);
        OURS.put(button, Boolean.TRUE);
        return button;
    }

    private static boolean opensOver(class_437 screen) {
        return !(screen instanceof class_408) && !(screen instanceof class_6599) && !(screen instanceof class_465) && !(screen instanceof class_7743) && !(screen instanceof class_473) && !(screen instanceof class_3928);
    }

    static class_304 menuMapping(class_310 client) {
        for (class_304 mapping : client.field_1690.field_1839) {
            if (!"key.millida.hud".equals(mapping.method_1431())) continue;
            return mapping;
        }
        return null;
    }

    static void openSettings(class_310 client, class_437 from) {
        VanillaSettings.openSettings(client, from, "millida");
    }

    static void openSettings(class_310 client, class_437 from, String section) {
        client.method_1507((class_437)new MillidaOptionsScreen(from, client.field_1690));
    }

    private static String quickLabel(class_310 client) {
        String name = MenuLang.text("menu23.vs.quick");
        class_304 mapping = VanillaSettings.menuMapping(client);
        if (mapping == null || mapping.method_1415()) {
            return name;
        }
        return name + " \u00b7 " + mapping.method_16007().getString();
    }

    private static class_4185 gridButton(class_310 client, String label, String icon, class_4185.class_4241 press) {
        class_4185 button = class_4185.method_46430((class_2561)class_2561.method_43470((String)label), (class_4185.class_4241)press).method_46434(0, 0, 150, 20).method_46431();
        ButtonIcons.force((class_339)button, icon);
        OURS.put(button, Boolean.TRUE);
        return button;
    }

    static Map<class_339, int[]> intoGrid(class_437 screen, List<class_339> widgets, class_4185 ... ours) {
        HashMap<class_339, int[]> spots = new HashMap<class_339, int[]>();
        ArrayList<class_339> own = new ArrayList<class_339>();
        for (class_339 widget : widgets) {
            if (OURS.containsKey(widget) || !widget.field_22764 || widget.method_46427() <= 26 || widget instanceof class_7842) continue;
            own.add(widget);
        }
        if (own.size() < 4) {
            return spots;
        }
        int top = Integer.MAX_VALUE;
        int bottom = Integer.MIN_VALUE;
        for (class_339 widget : own) {
            top = Math.min(top, widget.method_46427());
            bottom = Math.max(bottom, widget.method_46427());
        }
        ArrayList<class_339> cells = new ArrayList<class_339>();
        int topHeight = 20;
        int shift = Math.max(0, 34 - top);
        for (class_339 widget : own) {
            if (widget.method_46427() == top) {
                topHeight = Math.max(topHeight, widget.method_25364());
                spots.put(widget, new int[]{widget.method_46426(), top + shift});
                continue;
            }
            if (widget.method_46427() == bottom) continue;
            cells.add(widget);
        }
        top += shift;
        if (cells.size() < 2) {
            return spots;
        }
        cells.sort((class_339 a, class_339 b) -> a.method_46427() != b.method_46427() ? Integer.compare(a.method_46427(), b.method_46427()) : Integer.compare(a.method_46426(), b.method_46426()));
        int left = Integer.MAX_VALUE;
        int right = Integer.MIN_VALUE;
        for (class_339 cell : cells) {
            left = Math.min(left, cell.method_46426());
            right = Math.max(right, cell.method_46426());
        }
        int pitch = 24;
        for (Object class_3392Iter : cells) {
            class_339 class_3392 = (class_339)class_3392Iter;
            if (class_3392.method_46427() <= ((class_339)cells.get(0)).method_46427()) continue;
            pitch = class_3392.method_46427() - ((class_339)cells.get(0)).method_46427();
            break;
        }
        int width = ((class_339)cells.get(0)).method_25368();
        int n = ((class_339)cells.get(0)).method_25364();
        for (int i = ours.length - 1; i >= 0; --i) {
            ours[i].method_25358(width);
            ours[i].method_53533(n);
            cells.add(0, ours[i]);
        }
        int y0 = top + Math.max(pitch, topHeight + 4);
        int rows = (cells.size() + 1) / 2;
        int room = bottom - 6 - y0;
        if (rows > 0 && (rows - 1) * pitch + n > room) {
            int gap = Math.min(pitch - n, 2);
            int fitted = Math.max(14, Math.min(n, (room - (rows - 1) * gap) / rows));
            for (Object class_3393Iter : cells) {
                class_339 class_3393 = (class_339)class_3393Iter;
                class_3393.method_53533(fitted);
            }
            pitch = fitted + gap;
        }
        for (int i = 0; i < cells.size(); ++i) {
            boolean alone;
            boolean bl = alone = i == cells.size() - 1 && i % 2 == 0;
            int x = alone ? (left + right) / 2 : (i % 2 == 0 ? left : right);
            spots.put((class_339)cells.get(i), new int[]{x, y0 + i / 2 * pitch});
        }
        VanillaSettings.keep(spots);
        return spots;
    }

    private static void keep(Map<class_339, int[]> spots) {
        for (Map.Entry<class_339, int[]> spot : spots.entrySet()) {
            spot.getKey().method_46421(spot.getValue()[0]);
            spot.getKey().method_46419(spot.getValue()[1]);
        }
    }

    private static String shortWord(String icon, String name) {
        if ("x".equals(icon)) {
            return "\u00d7";
        }
        return "m-milli".equals(icon) ? "FabiClient" : name;
    }

    static void place(class_437 screen, List<class_4185> header) {
        int x = screen.field_22789 - 8;
        for (int i = header.size() - 1; i >= 0; --i) {
            class_4185 button = header.get(i);
            if (WIDES.containsKey(button)) {
                int room = screen.field_22789 / 2 - 60 - 8 - 4;
                button.method_25358(Math.max(20, Math.min(170, room)));
                button.method_46421(8);
                button.method_46419(6);
                continue;
            }
            button.method_46421(x -= button.method_25368());
            button.method_46419(6);
            x -= 4;
        }
    }

    static SearchBox searchField(class_310 client, class_437 screen, String text) {
        SearchBox box = new SearchBox(client.field_1772, 20, MenuLang.text("menu23.vs.search.all"), (class_2561)class_2561.method_43470((String)MenuLang.text("menu23.vs.search")));
        box.method_1880(64);
        box.method_1852(text);
        VanillaSettings.placeField(screen, box);
        return box;
    }

    static void placeField(class_437 screen, SearchBox box) {
        int[] span = spans.get(screen);
        if (span != null) {
            box.plate(span[0], 6, span[1] - span[0]);
            return;
        }
        int room = screen.field_22789 - 72;
        int width = Math.max(80, Math.min(310, room));
        box.plate((screen.field_22789 - width) / 2, 6, width);
    }
}

