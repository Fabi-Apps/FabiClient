/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3414
 *  net.minecraft.class_5195
 *  net.minecraft.class_6880
 */
package net.millida.mod.ui;

import net.millida.core.menu.MenuPrefs;
import net.millida.mod.Millida;
import net.millida.mod.compat.Compat;
import net.millida.mod.ui.MenuV23;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3414;
import net.minecraft.class_5195;
import net.minecraft.class_6880;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class MenuMusic {
    private static class_5195 track;

    private MenuMusic() {
    }

    private static boolean ours(class_310 game) {
        return game.field_1687 == null && Millida.started() && MenuV23.prefs().millidaMenu();
    }

    private static class_5195 track() {
        if (track == null) {
            class_3414 event = class_3414.method_47908((class_2960)Compat.id("millida", "music.menu"));
            track = new class_5195(class_6880.method_40223(event), 20, 600, true);
        }
        return track;
    }

    public static class_5195 situational(class_310 game, class_5195 keep) {
        if (!MenuMusic.ours(game)) {
            return keep;
        }
        return MenuV23.prefs().menuMusic() ? MenuMusic.track() : null;
    }

    public static float volume(class_310 game) {
        if (!MenuMusic.ours(game)) {
            return Float.NaN;
        }
        MenuPrefs prefs = MenuV23.prefs();
        return prefs.menuMusic() ? (float)prefs.menuMusicVolume() / 100.0f : 0.0f;
    }
}

