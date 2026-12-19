package net.millida.mod.ui;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.millida.core.music.MusicText;
import net.millida.mod.ui.MenuV23;
import net.millida.mod.ui.MusicScreen;
import net.minecraft.class_2561;
import net.minecraft.class_4185;
import net.minecraft.class_433;
import net.minecraft.class_437;

public final class MusicHook {
    private MusicHook() {
    }

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof class_433) {
                MusicText.language(MenuV23.prefs().languageId());
                Screens.getButtons((class_437)screen).add(class_4185.method_46430((class_2561)class_2561.method_43470((String)MusicText.t("title")), self -> client.method_1507((class_437)new MusicScreen(screen))).method_46434(6, 6, 90, 20).method_46431());
            }
        });
    }
}
