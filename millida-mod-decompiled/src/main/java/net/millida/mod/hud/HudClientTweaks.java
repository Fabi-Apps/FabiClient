/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_310
 *  net.minecraft.class_339
 */
package net.millida.mod.hud;

import net.millida.core.hud.play.GuiZoom;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudResize;
import net.minecraft.class_1041;
import net.minecraft.class_310;
import net.minecraft.class_339;

public final class HudClientTweaks {
    private HudClientTweaks() {
    }

    public static void stepGuiScale(class_310 client, int step) {
        class_1041 window = client.method_22683();
        int largest = window.method_4476(0, client.method_1573());
        int current = (Integer)client.field_1690.method_42474().method_41753();
        int next = GuiZoom.next(current, (int)Math.round((double)window.method_4495()), largest, step);
        if (next != current) {
            client.field_1690.method_42474().method_41748((Integer)((Object)next));
            client.field_1690.method_1640();
            HudResize.gui(client);
        }
    }

    public static String label(class_339 widget) {
        return widget.method_25369().getString();
    }

    public static void label(class_339 widget, String text) {
        widget.method_25355(Compat.text(text));
    }
}

