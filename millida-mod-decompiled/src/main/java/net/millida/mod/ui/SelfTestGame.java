/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  net.minecraft.class_318
 *  net.minecraft.class_437
 *  net.minecraft.class_5498
 */
package net.millida.mod.ui;

import java.io.File;
import net.millida.core.selftest.SelfTestDriver;
import net.millida.core.selftest.VisualDriver;
import net.millida.mod.ui.VisualGame;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_318;
import net.minecraft.class_437;
import net.minecraft.class_5498;

public final class SelfTestGame {
    private SelfTestGame() {
    }

    public static class_437 screen(class_310 mc) {
        return mc.field_1755;
    }

    public static void setScreen(class_310 mc, class_437 screen) {
        mc.method_1507(screen);
    }

    public static boolean loading(class_310 mc) {
        return mc.method_18506() != null;
    }

    public static void hideHud(class_310 mc, boolean hidden) {
        mc.field_1690.field_1842 = hidden;
    }

    public static void camera(class_310 mc, int mode) {
        mc.field_1690.method_31043(mode == 1 ? class_5498.field_26665 : (mode == 2 ? class_5498.field_26666 : class_5498.field_26664));
    }

    public static void openWorld(class_310 mc, String name) {
        mc.method_41735().method_57784(name, () -> mc.method_1507(null));
    }

    public static void shot(class_310 mc, File file, SelfTestDriver.Shot done) {
        class_318.method_1663((class_276)mc.method_1522(), image -> {
            try {
                image.method_4325(file);
                done.done(true, null, image.method_4307(), image.method_4323());
            }
            catch (Exception e) {
                done.done(false, e.toString(), 0, 0);
            }
            finally {
                image.close();
            }
        });
    }

    public static VisualDriver visuals() {
        return new VisualGame();
    }
}

