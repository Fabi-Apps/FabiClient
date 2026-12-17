/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package net.millida.mod.ui;

import net.millida.mod.ui.HudOverlay;
import net.millida.mod.ui.ScreenPaint;
import net.millida.mod.ui.VoiceOverlay;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class VoiceHud {
    private static final ScreenPaint PAINT = new ScreenPaint();

    private VoiceHud() {
    }

    public static void render(class_332 graphics) {
        HudOverlay.render(graphics);
        class_310 client = class_310.method_1551();
        if (client.field_1690.field_1842 || client.field_1724 == null) {
            return;
        }
        VoiceOverlay.draw(PAINT.bind(graphics, client.field_1772), client.method_22683().method_4486(), client.method_22683().method_4502());
        PAINT.flush();
    }
}

