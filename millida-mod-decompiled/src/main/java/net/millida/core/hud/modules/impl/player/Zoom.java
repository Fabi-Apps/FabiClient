/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.player;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="zoom", name="\u041f\u0440\u0438\u0431\u043b\u0438\u0436\u0435\u043d\u0438\u0435", description="\u041f\u0440\u0438\u0431\u043b\u0438\u0436\u0435\u043d\u0438\u0435 \u043d\u0430 \u043a\u043b\u0430\u0432\u0438\u0448\u0443, \u043a\u043e\u043b\u0435\u0441\u043e\u043c \u0433\u043b\u0443\u0431\u0436\u0435", category=HudCategory.CAMERA, group=HudGroup.UTILITIES, enabled=true)
public final class Zoom
extends HudModule {
    public static final String CINEMATIC = "cinematic";
    public static final String CINEMATIC_SPEED = "cinematicSpeed";
    public static final String CINEMA = "cinema";
    public static final String CINEMA_SIZE = "cinemaSize";
    public static final String CINEMA_HUD = "cinemaHud";
    public static final int BAR_COLOR = -16777216;
    final IntSetting divisor = this.slider("divisor", "\u041a\u0440\u0430\u0442\u043d\u043e\u0441\u0442\u044c", 2, 10, 1, 4, "x");
    final BoolSetting smooth = this.bool("smooth", "\u041f\u043b\u0430\u0432\u043d\u043e", true);
    final BoolSetting scroll = this.bool("scroll", "\u041a\u043e\u043b\u0435\u0441\u043e\u043c \u0433\u043b\u0443\u0431\u0436\u0435", true);
    final BoolSetting cinematic = this.bool("cinematic", "\u041f\u043b\u0430\u0432\u043d\u0430\u044f \u043c\u044b\u0448\u044c \u0432 \u043f\u0440\u0438\u0431\u043b\u0438\u0436\u0435\u043d\u0438\u0438", false);
    final IntSetting cinematicSpeed = this.slider("cinematicSpeed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c \u043f\u043b\u0430\u0432\u043d\u043e\u0439 \u043c\u044b\u0448\u0438", 1, 10, 1, 5, "");
    final BoolSetting cinema = this.bool("cinema", "\u041a\u0438\u043d\u043e\u0440\u0430\u043c\u043a\u0438", false);
    final IntSetting cinemaSize = this.slider("cinemaSize", "\u0412\u044b\u0441\u043e\u0442\u0430 \u0440\u0430\u043c\u043e\u043a", 4, 20, 2, 10, "%");
    final BoolSetting cinemaHud = this.bool("cinemaHud", "\u0411\u0435\u0437 HUD \u0432 \u043a\u0438\u043d\u043e\u0440\u0430\u043c\u043a\u0430\u0445", false);

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        int bar = Zoom.barHeight(context.state, screenHeight, net.millida.core.zoom.Zoom.client().progress());
        if (bar <= 0) {
            return;
        }
        context.canvas.fill(0, 0, screenWidth, bar, -16777216);
        context.canvas.fill(0, screenHeight - bar, screenWidth, screenHeight, -16777216);
    }

    public static int barHeight(ModuleState state, int screenHeight, float progress) {
        if (state == null || !state.bool(CINEMA) || progress <= 0.0f) {
            return 0;
        }
        float p = Math.min(1.0f, progress);
        float eased = 1.0f - (1.0f - p) * (1.0f - p) * (1.0f - p);
        return Math.round((float)(screenHeight * state.integer(CINEMA_SIZE)) / 100.0f * eased);
    }

    public static boolean hidesHud(ModuleState state, float progress) {
        return state != null && state.bool(CINEMA) && state.bool(CINEMA_HUD) && progress > 0.5f;
    }
}

