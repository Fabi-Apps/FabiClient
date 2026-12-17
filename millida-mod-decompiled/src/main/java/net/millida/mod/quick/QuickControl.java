/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.minecraft.class_1076
 *  net.minecraft.class_1077
 *  net.minecraft.class_310
 *  net.minecraft.class_3283
 *  net.minecraft.class_3288
 *  net.minecraft.class_426
 *  net.minecraft.class_437
 */
package net.millida.mod.quick;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.millida.core.quick.Quick;
import net.millida.mod.ui.QuickScreen;
import net.minecraft.class_1076;
import net.minecraft.class_1077;
import net.minecraft.class_310;
import net.minecraft.class_3283;
import net.minecraft.class_3288;
import net.minecraft.class_426;
import net.minecraft.class_437;

public final class QuickControl
implements Quick.Control {
    public static void install() {
        Quick.control(new QuickControl());
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof class_426) {
                client.method_1507((class_437)QuickScreen.languages(QuickControl.lastScreen(screen)));
            }
        });
    }

    static class_437 lastScreen(class_437 screen) {
        for (Class<?> type = screen.getClass(); type != null; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!class_437.class.isAssignableFrom(field.getType()) || Modifier.isStatic(field.getModifiers())) continue;
                try {
                    field.setAccessible(true);
                    Object value = field.get(screen);
                    if (value == screen) continue;
                    return (class_437)value;
                }
                catch (ReflectiveOperationException | RuntimeException hidden) {
                    return null;
                }
            }
        }
        return null;
    }

    @Override
    public List<String[]> languages() {
        ArrayList<String[]> out = new ArrayList<String[]>();
        for (Map.Entry entry : class_310.method_1551().method_1526().method_4665().entrySet()) {
            out.add(new String[]{(String)entry.getKey(), ((class_1077)entry.getValue()).comp_1199(), ((class_1077)entry.getValue()).comp_1198()});
        }
        return out;
    }

    @Override
    public String language() {
        return class_310.method_1551().method_1526().method_4669();
    }

    @Override
    public boolean language(String code) {
        class_310 minecraft = class_310.method_1551();
        class_1076 languages = minecraft.method_1526();
        if (languages.method_4668(code) == null) {
            return false;
        }
        languages.method_4667(code);
        minecraft.field_1690.field_1883 = code;
        QuickControl.reloadLanguage(minecraft);
        minecraft.field_1690.method_1640();
        return true;
    }

    public static void reloadLanguage(class_310 minecraft) {
        minecraft.method_1526().method_14491(minecraft.method_1478());
        if (minecraft.method_1562() != null) {
            try {
                minecraft.method_1562().method_60347().method_60348();
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
        }
        if (minecraft.field_1755 != null) {
            minecraft.field_1755.method_25410(minecraft.method_22683().method_4486(), minecraft.method_22683().method_4502());
        }
    }

    @Override
    public void openLanguages() {
        class_310 minecraft = class_310.method_1551();
        minecraft.method_1507((class_437)QuickScreen.languages(minecraft.field_1755));
    }

    @Override
    public void openPackSets() {
        class_310 minecraft = class_310.method_1551();
        minecraft.method_1507((class_437)QuickScreen.packSets(minecraft.field_1755));
    }

    @Override
    public List<String> packs() {
        ArrayList<String> out = new ArrayList<String>();
        for (class_3288 pack : class_310.method_1551().method_1520().method_14444()) {
            if (pack.method_14464() || pack.method_14465()) continue;
            out.add(pack.method_14463());
        }
        Collections.reverse(out);
        return out;
    }

    @Override
    public String packTitle(String id) {
        class_3288 pack = class_310.method_1551().method_1520().method_14449(id);
        return pack == null ? id : pack.method_14457().getString().replaceAll("\u00a7.", "");
    }

    @Override
    public boolean packs(List<String> topFirst) {
        class_310 minecraft = class_310.method_1551();
        class_3283 repository = minecraft.method_1520();
        repository.method_14445();
        ArrayList<String> ids = new ArrayList<String>();
        for (class_3288 pack : repository.method_14444()) {
            if (!pack.method_14464() && !pack.method_14465()) continue;
            ids.add(pack.method_14463());
        }
        for (int i = topFirst.size() - 1; i >= 0; --i) {
            String id = topFirst.get(i);
            if (!repository.method_29207(id) || ids.contains(id)) continue;
            ids.add(id);
        }
        repository.method_14447(ids);
        minecraft.field_1690.method_49598(repository);
        return true;
    }
}

