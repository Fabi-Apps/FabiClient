/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_3414
 */
package net.millida.mod.ui;

import java.util.HashMap;
import java.util.Map;
import net.millida.core.hud.visual.loading.LoadingAnimation;
import net.millida.core.hud.visual.loading.LoadingFrame;
import net.millida.core.menu.LogoLayout;
import net.millida.mod.compat.Compat;
import net.millida.mod.ui.OverlayLayers;
import net.millida.mod.ui.ScreenPaint;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3414;

public final class LoadingPaint {
    private static final Map<String, class_3414> SOUNDS = new HashMap<String, class_3414>();
    private static final LoadingAnimation.Speaker SPEAKER = LoadingPaint::play;
    private static final ScreenPaint PAINT = new ScreenPaint();
    private static final Object MOJANG_LOGO = Compat.id("minecraft", "textures/gui/title/mojangstudios.png");

    private LoadingPaint() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void draw(class_332 graphics, LoadingAnimation animation, LoadingFrame frame, int vanillaArgb) {
        class_310 client = class_310.method_1551();
        LogoLayout.window(client.method_22683().method_4489(), client.method_22683().method_4506(), client.method_22683().method_4480());
        OverlayLayers.next(graphics);
        try {
            animation.draw(PAINT.bind(graphics, client.field_1772), frame, graphics.method_51421(), graphics.method_51443(), vanillaArgb, MOJANG_LOGO);
        }
        finally {
            PAINT.flush();
        }
        animation.sound(frame, SPEAKER);
    }

    private static void play(String event, float volume, float pitch) {
        class_3414 sound = SOUNDS.computeIfAbsent(event, id -> class_3414.method_47908((class_2960)Compat.id("minecraft", id)));
        class_310.method_1551().method_1483().method_4873((class_1113)class_1109.method_4757((class_3414)sound, (float)pitch, (float)volume));
    }
}

