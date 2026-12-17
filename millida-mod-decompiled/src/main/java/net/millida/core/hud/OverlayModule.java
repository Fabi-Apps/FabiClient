/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudLayout;
import net.millida.core.hud.HudModule;

public abstract class OverlayModule
extends HudModule {
    protected abstract int[] footprint(HudContext var1);

    protected abstract int[] origin(int var1, int var2);

    protected abstract String sample();

    @Override
    public final int[] measure(HudContext context) {
        return this.footprint(context);
    }

    @Override
    public final void draw(HudContext context, int width, int height) {
        if (!context.preview && !context.pointed()) {
            return;
        }
        context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
        String text = this.sample();
        context.text(text, (width - context.width(text)) / 2, (height - 9) / 2);
    }

    public static float[] transform(String moduleId, int screenWidth, int screenHeight) {
        Hud hud = HudHooks.hud();
        if (hud == null || !hud.active(moduleId) || !hud.shown()) {
            return null;
        }
        HudModule module = hud.registry().get(moduleId);
        HudLayout.Box box = hud.box(moduleId);
        if (!(module instanceof OverlayModule) || box == null) {
            return null;
        }
        float scale = hud.state(moduleId).scale();
        int[] origin = ((OverlayModule)module).origin(screenWidth, screenHeight);
        return new float[]{(float)box.x - (float)origin[0] * scale, (float)box.y - (float)origin[1] * scale, scale};
    }
}

