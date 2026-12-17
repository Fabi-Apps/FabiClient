/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2583
 *  net.minecraft.class_5224
 *  net.minecraft.class_5251
 *  net.minecraft.class_5481
 */
package net.millida.mod.ui;

import net.millida.core.hud.modules.impl.hud.ChatGradient;
import net.minecraft.class_2583;
import net.minecraft.class_5224;
import net.minecraft.class_5251;
import net.minecraft.class_5481;

public final class HudChatGradient {
    private HudChatGradient() {
    }

    public static class_5481 wrap(class_5481 line) {
        final ChatGradient.Style style = ChatGradient.style();
        if (line == null || style == ChatGradient.Style.OFF) {
            return line;
        }
        final long now = System.currentTimeMillis();
        return sink -> line.accept(new class_5224(){
            private int index;

            public boolean accept(int position, class_2583 charStyle, int codePoint) {
                class_5251 color = charStyle.method_10973();
                int rgb = ChatGradient.recolor(style, color == null ? -1 : color.method_27716(), this.index++, now);
                return sink.accept(position, rgb < 0 ? charStyle : charStyle.method_27703(class_5251.method_27717((int)rgb)), codePoint);
            }
        });
    }
}

