/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 */
package net.millida.mod.ui;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.modules.impl.hud.ScoreboardLook;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;

public final class HudSidebarPaint {
    private static final ScreenPaint PAINT = new ScreenPaint();

    private HudSidebarPaint() {
    }

    public static boolean start(class_332 graphics) {
        if (HudHooks.active("scoreboard")) {
            return false;
        }
        float[] move = ScoreboardLook.transform(graphics.method_51421(), graphics.method_51443());
        if (move != null) {
            graphics.method_51448().pushMatrix();
            graphics.method_51448().translate(move[0], move[1]);
            graphics.method_51448().scale(move[2], move[2]);
        }
        ScoreboardLook.begin(PAINT.bind(graphics, class_310.method_1551().field_1772));
        PAINT.flush();
        return move != null;
    }

    public static void finish(class_332 graphics, boolean moved) {
        ScoreboardLook.end();
        if (moved) {
            graphics.method_51448().popMatrix();
        }
    }

    public static class_2561 score(class_2561 score) {
        int mode = ScoreboardLook.numbers();
        if (mode == 0 || score == null) {
            return score;
        }
        return mode == 2 ? class_2561.method_43473() : class_2561.method_43470((String)score.getString());
    }
}

