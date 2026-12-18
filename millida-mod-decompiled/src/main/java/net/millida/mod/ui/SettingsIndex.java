/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_2588
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  net.minecraft.class_339
 *  net.minecraft.class_3419
 *  net.minecraft.class_353
 *  net.minecraft.class_404
 *  net.minecraft.class_4069
 *  net.minecraft.class_4189
 *  net.minecraft.class_4288
 *  net.minecraft.class_437
 *  net.minecraft.class_440
 *  net.minecraft.class_443
 *  net.minecraft.class_446
 *  net.minecraft.class_458
 *  net.minecraft.class_4667
 *  net.minecraft.class_6777
 *  net.minecraft.class_7172
 *  net.minecraft.class_9246
 */
package net.millida.mod.ui;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import net.millida.core.menu.OptionSearch;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_339;
import net.minecraft.class_3419;
import net.minecraft.class_353;
import net.minecraft.class_404;
import net.minecraft.class_4069;
import net.minecraft.class_4189;
import net.minecraft.class_4288;
import net.minecraft.class_437;
import net.minecraft.class_440;
import net.minecraft.class_443;
import net.minecraft.class_446;
import net.minecraft.class_458;
import net.minecraft.class_4667;
import net.minecraft.class_6777;
import net.minecraft.class_7172;
import net.minecraft.class_9246;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;

final class SettingsIndex {
    static volatile boolean building;
    private static Field listField;
    private static Field captionField;
    private final List<Item> items = new ArrayList<Item>();

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    SettingsIndex(class_310 game) {
        class_315 options = game.field_1690;
        List<class_7172<?>> all = SettingsIndex.candidates(options);
        ArrayList<class_4667> screens = new ArrayList<class_4667>();
        class_437 none = null;
        screens.add((class_4667)new class_446(none, game, options));
        screens.add((class_4667)new class_443(none, options));
        screens.add((class_4667)new class_458(none, options));
        screens.add((class_4667)new class_4288(none, options));
        screens.add((class_4667)new class_404(none, options));
        screens.add((class_4667)new class_4189(none, options));
        screens.add((class_4667)new class_9246(none, options));
        screens.add((class_4667)new class_440(none, options));
        screens.add((class_4667)new class_6777(none, options));
        building = true;
        try {
            this.collect(game, all, screens);
        }
        finally {
            building = false;
        }
        String keys = class_2561.method_43471((String)"controls.keybinds.title").getString();
        int order = 0;
        for (class_304 key : options.field_1839) {
            this.items.add(new Item(keys, null, key, order++));
        }
    }

    private void collect(class_310 game, List<class_7172<?>> all, List<class_4667> screens) {
        IdentityHashMap seen = new IdentityHashMap();
        int width = Math.max(320, game.method_22683().method_4486());
        int height = Math.max(240, game.method_22683().method_4502());
        for (int s = 0; s < screens.size(); ++s) {
            class_353 list;
            class_4667 screen = screens.get(s);
            try {
                screen.method_25423(width, height);
                list = SettingsIndex.listOf(screen);
            }
            catch (LinkageError | RuntimeException failed) {
                continue;
            }
            if (list == null) continue;
            String section = screen.method_25440().getString();
            ArrayList<Item> found = new ArrayList<Item>();
            for (class_7172<?> option : all) {
                class_339 widget;
                if (seen.containsKey(option) || (widget = list.method_31046(option)) == null) continue;
                seen.put(option, Boolean.TRUE);
                found.add(new Item(section, option, null, s * 100000 + SettingsIndex.place(list, widget)));
            }
            Collections.sort(found, (a, b) -> Integer.compare(a.order, b.order));
            this.items.addAll(found);
        }
    }

    List<Item> search(class_315 options, String query) {
        ArrayList<Item> out = new ArrayList<Item>();
        for (Item item : this.items) {
            String key;
            Object caption;
            if (item.key != null) {
                caption = class_2561.method_43471((String)item.key.method_1431()).getString() + ": " + item.key.method_16007().getString();
                key = item.key.method_1431();
            } else {
                try {
                    caption = item.option.method_57701(options).method_25369().getString();
                }
                catch (RuntimeException failed) {
                    continue;
                }
                key = SettingsIndex.keyOf(item.option);
            }
            if (!OptionSearch.matches(query, (String)caption, key)) continue;
            out.add(item);
        }
        return out;
    }

    private static List<class_7172<?>> candidates(class_315 options) {
        ArrayList out = new ArrayList();
        for (Method method : class_315.class.getMethods()) {
            if (method.getParameterCount() != 0 || method.getReturnType() != class_7172.class) continue;
            try {
                Object value = method.invoke((Object)options, new Object[0]);
                if (value == null) continue;
                out.add((class_7172)value);
            }
            catch (ReflectiveOperationException | RuntimeException exception) {
                // empty catch block
            }
        }
        for (Object methodIter : class_3419.values()) {
            class_3419 method = (class_3419)methodIter;
            try {
                out.add(options.method_45578((class_3419)method));
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
        }
        return out;
    }

    private static int place(class_353 list, class_339 widget) {
        int row = 0;
        for (Object entry : list.method_25396()) {
            int column;
            if (entry instanceof class_4069 && (column = ((class_4069)entry).method_25396().indexOf(widget)) >= 0) {
                return row * 10 + column;
            }
            ++row;
        }
        return 99999;
    }

    static class_353 listOf(class_4667 screen) {
        try {
            if (listField == null) {
                for (Field field : class_4667.class.getDeclaredFields()) {
                    if (field.getType() != class_353.class) continue;
                    field.setAccessible(true);
                    listField = field;
                }
            }
            return listField == null ? null : (class_353)listField.get(screen);
        }
        catch (ReflectiveOperationException | RuntimeException failed) {
            return null;
        }
    }

    static String keyOf(class_7172<?> option) {
        try {
            Object caption;
            if (captionField == null) {
                for (Field field : class_7172.class.getDeclaredFields()) {
                    if (field.getType() != class_2561.class) continue;
                    field.setAccessible(true);
                    captionField = field;
                    break;
                }
            }
            Object object = caption = captionField == null ? null : captionField.get(option);
            if (caption instanceof class_2561 && ((class_2561)caption).method_10851() instanceof class_2588) {
                return ((class_2588)((class_2561)caption).method_10851()).method_11022();
            }
        }
        catch (ReflectiveOperationException | RuntimeException exception) {
            // empty catch block
        }
        return "";
    }

    static final class Item {
        final String section;
        final class_7172<?> option;
        final class_304 key;
        final int order;

        Item(String section, class_7172<?> option, class_304 key, int order) {
            this.section = section;
            this.option = option;
            this.key = key;
            this.order = order;
        }
    }
}

