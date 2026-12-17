/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_338
 */
package net.millida.mod.ui;

import net.millida.core.hud.view.ChatTabsView;
import net.millida.core.hud.view.HudInline;
import net.millida.mod.hud.HudChatInput;
import net.millida.mod.hud.HudChatTabs;
import net.millida.mod.hud.HudMotion;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_338;

public final class HudChatEdit {
    private static final ScreenPaint PAINT = new ScreenPaint();

    private HudChatEdit() {
    }

    public static void render(class_332 graphics, int mouseX, int mouseY) {
        HudInline inline = HudInline.get();
        if (inline == null) {
            return;
        }
        class_310 client = class_310.method_1551();
        ScreenPaint canvas = PAINT.bind(graphics, client.field_1772);
        inline.render(canvas, client.method_22683().method_4486(), client.method_22683().method_4502(), mouseX, mouseY, HudChatInput.leftDown(), System.currentTimeMillis());
        HudChatEdit.tabs(client, canvas, mouseX, mouseY);
        PAINT.flush();
    }

    private static void tabs(class_310 client, ScreenPaint canvas, int mouseX, int mouseY) {
        double scale = (Double)client.field_1690.method_42554().method_41753();
        float top = ChatTabsView.linesTop((float)client.method_22683().method_4502() - 40.0f, (float)((double)class_338.method_1818((double)((Double)client.field_1690.method_41803().method_41753())) * scale), HudMotion.chatLine(), HudChatTabs.shownLines());
        float width = (float)((double)class_338.method_1806((double)((Double)client.field_1690.method_42556().method_41753())) * scale) + 8.0f;
        HudChatTabs.render(canvas, top, width, mouseX, mouseY);
    }
}

