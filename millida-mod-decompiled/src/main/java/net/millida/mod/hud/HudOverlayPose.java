/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 */
package net.millida.mod.hud;

import net.millida.core.hud.OverlayModule;
import net.minecraft.class_332;

public final class HudOverlayPose {
    private HudOverlayPose() {
    }

    public static boolean push(class_332 graphics, String moduleId) {
        float[] move = OverlayModule.transform(moduleId, graphics.method_51421(), graphics.method_51443());
        if (move == null) {
            return false;
        }
        graphics.method_51448().pushMatrix();
        graphics.method_51448().translate(move[0], move[1]);
        graphics.method_51448().scale(move[2], move[2]);
        return true;
    }

    public static void pop(class_332 graphics, boolean pushed) {
        if (pushed) {
            graphics.method_51448().popMatrix();
        }
    }
}

