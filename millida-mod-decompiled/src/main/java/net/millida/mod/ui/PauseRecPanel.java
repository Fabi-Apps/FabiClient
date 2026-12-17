/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenEvents
 *  net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents
 *  net.minecraft.class_310
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 */
package net.millida.mod.ui;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.millida.core.hud.view.RecPanel;
import net.millida.mod.ui.MenuStyleDraw;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_310;
import net.minecraft.class_433;
import net.minecraft.class_437;

public final class PauseRecPanel {
    private PauseRecPanel() {
    }

    public static void install() {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (!(screen instanceof class_433) || !((class_433)screen).method_53558()) {
                return;
            }
            RecPanel panel = new RecPanel();
            ScreenPaint paint = new ScreenPaint();
            ScreenEvents.afterRender((class_437)screen).register((shown, graphics, mouseX, mouseY, partialTick) -> {
                panel.render(paint.bind(graphics, class_310.method_1551().field_1772), shown.field_22789, shown.field_22790, mouseX, mouseY, System.currentTimeMillis(), MenuStyleDraw.cardBottom(shown));
                paint.flush();
            });
            ScreenMouseEvents.allowMouseClick((class_437)screen).register((shown, event) -> event.method_74245() != 0 || !panel.click((int)event.comp_4798(), (int)event.comp_4799()));
        });
    }
}

