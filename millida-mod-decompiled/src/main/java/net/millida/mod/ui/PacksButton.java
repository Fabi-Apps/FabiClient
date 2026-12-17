/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.screen.v1.Screens
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_2588
 *  net.minecraft.class_310
 *  net.minecraft.class_4185
 *  net.minecraft.class_437
 *  net.minecraft.class_5375
 *  net.minecraft.class_7417
 */
package net.millida.mod.ui;

import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.millida.core.i18n.Lang;
import net.millida.core.packs.PackPrefs;
import net.millida.mod.ui.PacksScreen;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_310;
import net.minecraft.class_4185;
import net.minecraft.class_437;
import net.minecraft.class_5375;
import net.minecraft.class_7417;

final class PacksButton {
    private static final int WIDTH = 96;
    private static final int HEIGHT = 20;

    private PacksButton() {
    }

    static void add(class_437 screen) {
        if (!(screen instanceof class_5375 && PacksButton.resourcePacks(screen) && PacksScreen.wraps((class_5375)screen))) {
            return;
        }
        if (PackPrefs.classic()) {
            Screens.getButtons((class_437)screen).add(class_4185.method_46430((class_2561)class_2561.method_43470((String)Lang.tr("packs.back_to_millida")).method_27692(class_124.field_1060), self -> {
                PackPrefs.classic(false);
                class_310.method_1551().method_1507((class_437)new PacksScreen((class_5375)screen, false));
            }).method_46434(6, 6, 96, 20).method_46431());
            return;
        }
        class_310.method_1551().method_1507((class_437)new PacksScreen((class_5375)screen, false));
    }

    private static boolean resourcePacks(class_437 screen) {
        class_2588 translatable;
        class_7417 class_74172 = screen.method_25440().method_10851();
        return !(class_74172 instanceof class_2588) || !(translatable = (class_2588)class_74172).method_11022().startsWith("dataPack");
    }
}

