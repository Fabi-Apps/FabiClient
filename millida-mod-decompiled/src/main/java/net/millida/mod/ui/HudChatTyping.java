/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  net.minecraft.class_342
 */
package net.millida.mod.ui;

import net.millida.core.hud.modules.impl.hud.ChatTyping;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_342;

public final class HudChatTyping {
    private static final ScreenPaint PAINT = new ScreenPaint();

    private HudChatTyping() {
    }

    public static void render(class_332 graphics, class_342 input) {
        if (input == null || ChatTyping.style() == ChatTyping.Style.OFF) {
            return;
        }
        class_327 font = class_310.method_1551().field_1772;
        String value = input.method_1882();
        int cursor = Math.max(0, Math.min(value.length(), input.method_1881()));
        float caretX = Math.min(input.method_46426() + font.method_1727(value.substring(0, cursor)), input.method_46426() + input.method_25368());
        ChatTyping.draw(PAINT.bind(graphics, font), value, caretX, (float)input.method_46427() + 4.0f, System.currentTimeMillis());
        PAINT.flush();
    }
}

