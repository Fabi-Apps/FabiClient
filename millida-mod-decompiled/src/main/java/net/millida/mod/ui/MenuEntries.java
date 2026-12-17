/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_2588
 *  net.minecraft.class_310
 *  net.minecraft.class_339
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_5375
 *  net.minecraft.class_7417
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.millida.core.i18n.Lang;
import net.millida.core.menu.MenuLang;
import net.millida.core.packs.PackPrefs;
import net.millida.mod.Millida;
import net.millida.mod.ui.HudScreen;
import net.millida.mod.ui.PacksScreen;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_310;
import net.minecraft.class_339;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5375;
import net.minecraft.class_7417;

public final class MenuEntries {
    private static final int EDGE = 6;
    private static final int TOP = 6;
    private static final int HEIGHT = 20;
    private static final int MIN_WIDTH = 40;
    private static final int MAX_WIDTH = 150;
    private static final int PACKS_WIDTH = 96;

    private MenuEntries() {
    }

    public static void add(class_437 screen, Iterable<?> listeners, Consumer<class_339> add) {
        MenuEntries.options(screen, listeners, add);
        MenuEntries.packs(screen, add);
    }

    public static void options(class_437 screen, Iterable<?> listeners, Consumer<class_339> add) {
        String mods;
        int right;
        if (!Millida.started() || !"options.title".equals(MenuEntries.key(screen.method_25440()))) {
            return;
        }
        class_310 client = class_310.method_1551();
        List<int[]> taken = MenuEntries.rects(listeners);
        int titleHalf = client.field_1772.method_1727(screen.method_25440().getString()) / 2 + 6;
        taken.add(new int[]{screen.field_22789 / 2 - titleHalf, 0, titleHalf * 2, 26});
        int room = screen.field_22789 / 2 - titleHalf - 6 - 4;
        String settings = MenuLang.text("menu23.vs.millida.fn");
        int left = MenuEntries.width(client, settings, room);
        if (left > 0 && MenuEntries.free(taken, 6, left)) {
            add.accept((class_339)class_4185.method_46430((class_2561)class_2561.method_43470((String)settings), self -> client.method_1507((class_437)HudScreen.settings(screen))).method_46434(6, 6, left, 20).method_46431());
        }
        if ((right = MenuEntries.width(client, mods = Lang.tr("menu.page.mods"), room)) > 0 && MenuEntries.free(taken, screen.field_22789 - 6 - right, right)) {
            add.accept((class_339)class_4185.method_46430((class_2561)class_2561.method_43470((String)mods), self -> client.method_1507((class_437)HudScreen.mods(screen))).method_46434(screen.field_22789 - 6 - right, 6, right, 20).method_46431());
        }
    }

    public static void packs(class_437 screen, Consumer<class_339> add) {
        if (!(Millida.started() && screen instanceof class_5375 && MenuEntries.resourcePacks(screen) && PacksScreen.wraps((class_5375)screen))) {
            return;
        }
        class_5375 vanilla = (class_5375)screen;
        if (PackPrefs.classic()) {
            add.accept((class_339)class_4185.method_46430((class_2561)class_2561.method_43470((String)Lang.tr("packs.back_to_millida")).method_27692(class_124.field_1060), self -> {
                PackPrefs.classic(false);
                class_310.method_1551().method_1507((class_437)new PacksScreen(vanilla, false));
            }).method_46434(6, 6, 96, 20).method_46431());
            return;
        }
        class_310.method_1551().method_1507((class_437)new PacksScreen(vanilla, false));
    }

    private static boolean resourcePacks(class_437 screen) {
        return !MenuEntries.key(screen.method_25440()).startsWith("dataPack");
    }

    private static String key(class_2561 text) {
        class_7417 contents = text.method_10851();
        return contents instanceof class_2588 ? ((class_2588)contents).method_11022() : "";
    }

    private static int width(class_310 client, String label, int room) {
        int wanted = Math.min(150, client.field_1772.method_1727(label) + 16);
        int fitted = Math.min(wanted, room);
        return fitted < 40 ? 0 : fitted;
    }

    private static boolean free(List<int[]> taken, int x, int width) {
        for (int[] rect : taken) {
            if (x >= rect[0] + rect[2] || rect[0] >= x + width || 6 >= rect[1] + rect[3] || rect[1] >= 26) continue;
            return false;
        }
        return true;
    }

    private static List<int[]> rects(Iterable<?> listeners) {
        ArrayList<int[]> rects = new ArrayList<int[]>();
        for (Object listener : listeners) {
            if (!(listener instanceof class_339) || !((class_339)listener).field_22764) continue;
            class_339 widget = (class_339)listener;
            rects.add(new int[]{widget.method_46426(), widget.method_46427(), widget.method_25368(), widget.method_25364()});
        }
        return rects;
    }
}

