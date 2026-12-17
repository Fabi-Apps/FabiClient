/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package net.millida.mod.ui;

import net.millida.core.hud.visual.anim.GameMotion;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class ScreenFxOverlay {
    private static final ScreenPaint PAINT = new ScreenPaint();

    private ScreenFxOverlay() {
    }

    public static void render(class_332 graphics, Object screen) {
        class_310 client = class_310.method_1551();
        GameMotion.screenOverlay(screen, PAINT.bind(graphics, client.field_1772), client.method_22683().method_4486(), client.method_22683().method_4502());
        PAINT.flush();
    }
}

