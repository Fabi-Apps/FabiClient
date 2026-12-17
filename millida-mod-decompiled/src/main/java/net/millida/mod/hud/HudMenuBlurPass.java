/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package net.millida.mod.hud;

import net.millida.mod.hud.HudMenuBlur;
import net.minecraft.class_310;

public final class HudMenuBlurPass {
    private HudMenuBlurPass() {
    }

    public static void frame() {
        class_310 client = class_310.method_1551();
        if (client.field_1687 == null || !HudMenuBlur.blursItself(client)) {
            return;
        }
        client.field_1773.method_57796();
    }
}

