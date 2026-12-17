/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.class_310
 *  net.minecraft.class_437
 *  net.minecraft.class_446
 */
package net.millida.mod.ui;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_310;
import net.minecraft.class_437;
import net.minecraft.class_446;

final class SodiumScreen {
    private static final String CLASS = "net.caffeinemc.mods.sodium.client.gui.VideoSettingsScreen";

    private SodiumScreen() {
    }

    static boolean present() {
        return FabricLoader.getInstance().isModLoaded("sodium");
    }

    static void open(class_437 from) {
        class_310 game = class_310.method_1551();
        if (SodiumScreen.present()) {
            try {
                Object screen = Class.forName(CLASS).getMethod("createScreen", class_437.class).invoke(null, from);
                if (screen instanceof class_437) {
                    game.method_1507((class_437)screen);
                    return;
                }
            }
            catch (Exception | LinkageError throwable) {
                // empty catch block
            }
        }
        game.method_1507((class_437)new class_446(from, game, game.field_1690));
    }
}

