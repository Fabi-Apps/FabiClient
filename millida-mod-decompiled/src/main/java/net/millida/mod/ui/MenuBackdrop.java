/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_2588
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_339
 *  net.minecraft.class_437
 *  net.minecraft.class_442
 *  net.minecraft.class_500
 *  net.minecraft.class_525
 *  net.minecraft.class_526
 *  net.minecraft.class_7417
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import net.millida.core.hud.visual.scene.ButtonCascade;
import net.millida.core.hud.visual.scene.SceneBackdrop;
import net.millida.core.hud.visual.scene.SceneShot;
import net.millida.mod.ui.MenuWorld;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_1041;
import net.minecraft.class_2588;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_339;
import net.minecraft.class_437;
import net.minecraft.class_442;
import net.minecraft.class_500;
import net.minecraft.class_525;
import net.minecraft.class_526;
import net.minecraft.class_7417;

public final class MenuBackdrop {
    private static final ScreenPaint PAINT = new ScreenPaint();
    private static boolean titleDrawn;

    private MenuBackdrop() {
    }

    public static boolean draw(class_332 graphics, class_437 screen) {
        return screen != null && MenuBackdrop.draw(graphics, screen, MenuBackdrop.shot(screen));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean draw(class_332 graphics, class_437 screen, SceneShot shot) {
        boolean drawn;
        class_310 client = class_310.method_1551();
        if (client.field_1687 != null || screen == null) {
            return false;
        }
        class_1041 window = client.method_22683();
        int windowWidth = window.method_4480();
        int windowHeight = window.method_4507();
        float mouseX = windowWidth > 0 ? (float)(client.field_1729.method_1603() / (double)windowWidth * 2.0 - 1.0) : 0.0f;
        float mouseY = windowHeight > 0 ? (float)(client.field_1729.method_1604() / (double)windowHeight * 2.0 - 1.0) : 0.0f;
        try {
            drawn = SceneBackdrop.shared().draw(MenuWorld.stage(), PAINT.bind(graphics, client.field_1772), screen.field_22789, screen.field_22790, windowWidth, windowHeight, shot, mouseX, mouseY);
        }
        finally {
            PAINT.flush();
        }
        if (screen instanceof class_442) {
            MenuBackdrop.buttons(screen, drawn);
        }
        return drawn;
    }

    public static void beforeTitlePanorama(class_332 graphics, class_437 screen) {
        titleDrawn = MenuBackdrop.draw(graphics, screen);
    }

    public static boolean skipPanorama() {
        boolean skip = titleDrawn;
        titleDrawn = false;
        return skip;
    }

    private static SceneShot shot(class_437 screen) {
        if (screen instanceof class_442) {
            return SceneShot.TITLE;
        }
        if (screen instanceof class_526 || screen instanceof class_525) {
            return SceneShot.WORLDS;
        }
        if (screen instanceof class_500) {
            return SceneShot.SERVERS;
        }
        class_7417 contents = screen.method_25440().method_10851();
        return SceneShot.byTitleKey(contents instanceof class_2588 ? ((class_2588)contents).method_11022() : null);
    }

    private static void buttons(class_437 screen, boolean drawn) {
        ArrayList<class_339> widgets = new ArrayList<class_339>();
        for (Object child : screen.method_25396()) {
            if (!(child instanceof class_339) || !((class_339)child).field_22764) continue;
            widgets.add((class_339)child);
        }
        SceneBackdrop scene = SceneBackdrop.shared();
        if (!drawn) {
            if (scene.releaseButtons(screen)) {
                for (class_339 widget : widgets) {
                    widget.method_25350(1.0f);
                }
            }
            return;
        }
        if (!scene.cascading(screen, widgets.size())) {
            return;
        }
        int[] xs = new int[widgets.size()];
        int[] ys = new int[widgets.size()];
        for (int i = 0; i < xs.length; ++i) {
            xs[i] = ((class_339)widgets.get(i)).method_46426();
            ys[i] = ((class_339)widgets.get(i)).method_46427();
        }
        int[] ranks = ButtonCascade.ranks(xs, ys);
        for (int i = 0; i < ranks.length; ++i) {
            ((class_339)widgets.get(i)).method_25350(scene.buttonAlpha(ranks[i]));
        }
    }
}

