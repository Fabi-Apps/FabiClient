/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package net.millida.mod.ui;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.modules.impl.visuals.DeathMoments;
import net.millida.mod.hud.HudGame;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class HudOverlay {
    private static final ScreenPaint PAINT = new ScreenPaint();

    private HudOverlay() {
    }

    public static void render(class_332 graphics) {
        class_310 client = class_310.method_1551();
        HudGame.frame(client);
        Hud hud = HudHooks.hud();
        if (hud == null || client.field_1724 == null) {
            return;
        }
        hud.render(PAINT.bind(graphics, client.field_1772), client.method_22683().method_4486(), client.method_22683().method_4502(), System.currentTimeMillis());
        PAINT.flush();
    }

    public static void overScreen(class_332 graphics) {
        class_310 client = class_310.method_1551();
        DeathMoments.drawOverScreen(PAINT.bind(graphics, client.field_1772), client.method_22683().method_4486(), client.method_22683().method_4502());
        PAINT.flush();
    }
}

