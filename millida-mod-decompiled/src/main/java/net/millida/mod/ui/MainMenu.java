/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_339
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import net.millida.mod.ui.MenuV23;
import net.minecraft.class_310;
import net.minecraft.class_339;
import net.minecraft.class_437;

public final class MainMenu {
    private MainMenu() {
    }

    public static void install() {
        MenuV23.install();
    }

    public static class_437 replace(class_437 next) {
        MainMenu.install();
        return MenuV23.replace(next);
    }

    public static class_339 back(class_437 screen) {
        return MenuV23.backToMillida(screen);
    }

    public static void opened(class_437 screen) {
        class_310 client = class_310.method_1551();
        if (screen == null || screen != client.field_1755) {
            return;
        }
        class_437 next = MainMenu.replace(screen);
        if (next != null) {
            client.method_1507(next);
        }
    }

    public static void shown(class_437 screen) {
        MainMenu.opened(screen);
    }

    public static void tick() {
        MainMenu.install();
        MenuV23.tick(class_310.method_1551());
    }
}

