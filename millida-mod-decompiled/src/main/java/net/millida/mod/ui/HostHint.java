/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1074
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_4185
 *  net.minecraft.class_436
 *  net.minecraft.class_437
 *  net.minecraft.class_500
 *  net.minecraft.class_5348
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.millida.core.ui.HostInvite;
import net.millida.mod.ui.GuiBlit;
import net.minecraft.class_1074;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_4185;
import net.minecraft.class_436;
import net.minecraft.class_437;
import net.minecraft.class_500;
import net.minecraft.class_5348;

public final class HostHint {
    private static class_437 emptyScreen;
    private static int[] emptyAt;
    private static final Map<class_339, Boolean> OURS;

    private HostHint() {
    }

    public static boolean add(class_437 screen, Iterable<?> listeners, Consumer<class_339> add) {
        emptyScreen = null;
        class_339 placed = HostHint.ours(listeners);
        if (placed != null) {
            placed.field_22764 = false;
            add = widget -> {
                placed.method_46421(widget.method_46426());
                placed.method_46419(widget.method_46427());
                placed.method_25358(widget.method_25368());
                placed.field_22764 = true;
            };
            listeners = HostHint.without(listeners, placed);
        }
        if (screen instanceof class_436) {
            List<int[]> taken = HostHint.rects(listeners);
            int[] at = HostHint.header(screen, "millida.host.lan", taken);
            if (at == null) {
                at = HostInvite.lanButton(screen.field_22789, screen.field_22790, taken);
            }
            if (at != null) {
                add.accept((class_339)HostHint.button("millida.host.lan", "https://millida.net/hosting/new?utm_source=millida-mod&utm_medium=lan", at[0], at[1], at[2]));
            }
            return false;
        }
        if (!(screen instanceof class_500) || ((class_500)screen).method_2529().method_2984() > 0) {
            return false;
        }
        int[] top = HostHint.header(screen, "millida.host.create", HostHint.rects(listeners));
        if (top != null) {
            add.accept((class_339)HostHint.button("millida.host.create", "https://millida.net/hosting/new?utm_source=millida-mod&utm_medium=multiplayer", top[0], top[1], top[2]));
            return false;
        }
        int[] at = HostInvite.emptyList(screen.field_22789, screen.field_22790);
        if (at == null) {
            return false;
        }
        add.accept((class_339)HostHint.button("millida.host.create", "https://millida.net/hosting/new?utm_source=millida-mod&utm_medium=multiplayer", at[2], at[3], at[4]));
        emptyScreen = screen;
        emptyAt = at;
        return true;
    }

    public static void draw(class_437 screen, class_332 graphics) {
        int[] at = emptyAt;
        if (screen != emptyScreen || at == null) {
            return;
        }
        class_327 font = class_310.method_1551().field_1772;
        String text = class_1074.method_4662((String)"millida.host.empty", (Object[])new Object[0]);
        graphics.method_51433(font, text, at[0] - font.method_1727(text) / 2, at[1], -6250336, true);
    }

    private static int[] header(class_437 screen, String key, List<int[]> taken) {
        class_327 font = class_310.method_1551().field_1772;
        return HostInvite.headerButton(screen.field_22789, font.method_27525((class_5348)screen.method_25440()), font.method_27525((class_5348)class_2561.method_43471((String)key)), taken);
    }

    private static class_339 ours(Iterable<?> listeners) {
        for (Object listener : listeners) {
            if (!(listener instanceof class_339) || !OURS.containsKey(listener)) continue;
            return (class_339)listener;
        }
        return null;
    }

    private static List<Object> without(Iterable<?> listeners, Object skipped) {
        ArrayList<Object> rest = new ArrayList<Object>();
        for (Object listener : listeners) {
            if (listener == skipped) continue;
            rest.add(listener);
        }
        return rest;
    }

    private static List<int[]> rects(Iterable<?> listeners) {
        ArrayList<int[]> taken = new ArrayList<int[]>();
        for (Object listener : listeners) {
            if (!(listener instanceof class_339) || !((class_339)listener).field_22764) continue;
            class_339 widget = (class_339)listener;
            taken.add(new int[]{widget.method_46426(), widget.method_46427(), widget.method_25368(), widget.method_25364()});
        }
        return taken;
    }

    private static class_4185 button(String key, String url, int x, int y, int width) {
        class_4185 made = class_4185.method_46430((class_2561)class_2561.method_43471((String)key), pressed -> GuiBlit.open(url)).method_46434(x, y, width, 20).method_46431();
        OURS.put((class_339)made, Boolean.TRUE);
        return made;
    }

    static {
        OURS = new WeakHashMap<class_339, Boolean>();
    }
}

