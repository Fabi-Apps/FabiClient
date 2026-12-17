/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.cinema.CinemaLook;
import net.millida.core.hud.visual.cinema.Overlays;

@ModuleInfo(id="cinema_mode", name="\u0420\u0435\u0436\u0438\u043c \u00ab\u041a\u0438\u043d\u043e\u00bb", description="\u0428\u0438\u0440\u043e\u043a\u0438\u0435 \u043f\u043e\u043b\u043e\u0441\u044b, \u043f\u043b\u0430\u0432\u043d\u0430\u044f \u043a\u0430\u043c\u0435\u0440\u0430, \u0437\u0435\u0440\u043d\u043e \u043f\u043b\u0451\u043d\u043a\u0438 \u0438 \u043c\u044f\u0433\u043a\u0438\u0439 \u0446\u0432\u0435\u0442", category=HudCategory.CAMERA, group=HudGroup.VISUALS, premium=true, capability="visual.cinema")
public final class CinemaMode
extends Visual {
    static final int BAR_COLOR = -16777216;
    final ChoiceSetting format = this.choice("format", "\u0424\u043e\u0440\u043c\u0430\u0442 \u043a\u0430\u0434\u0440\u0430", "2.39", "2.39", "2.39:1", "2.00", "2:1", "1.85", "1.85:1");
    final IntSetting smooth = this.slider("smooth", "\u041f\u043b\u0430\u0432\u043d\u043e\u0441\u0442\u044c \u043a\u0430\u043c\u0435\u0440\u044b", 0, 10, 1, 5, "");
    final IntSetting grain = this.slider("grain", "\u0417\u0435\u0440\u043d\u043e", 0, 100, 5, 30, "%");
    final ChoiceSetting grade = this.choice("grade", "\u0426\u0432\u0435\u0442", "muted", "none", "\u041a\u0430\u043a \u0432 \u0438\u0433\u0440\u0435", "muted", "\u041f\u0440\u0438\u0433\u043b\u0443\u0448\u0451\u043d\u043d\u044b\u0439", "warm", "\u0422\u0451\u043f\u043b\u044b\u0439", "cold", "\u0425\u043e\u043b\u043e\u0434\u043d\u044b\u0439", "noir", "\u0427\u0451\u0440\u043d\u043e-\u0431\u0435\u043b\u044b\u0439");
    final IntSetting vignette = this.slider("vignette", "\u0412\u0438\u043d\u044c\u0435\u0442\u043a\u0430", 0, 100, 5, 40, "%");
    final BoolSetting hideHud = this.bool("hideHud", "\u041f\u0440\u044f\u0442\u0430\u0442\u044c HUD", true);

    @Override
    public void draw(HudContext context, int width, int height) {
        if (context.preview) {
            return;
        }
        float appear = CinemaLook.appear(context.now);
        CinemaLook.tint(context.canvas, width, height, (String)this.grade.get(), appear);
        Overlays.vignette(context.canvas, width, height, (float)((Integer)this.vignette.get()).intValue() / 100.0f * appear);
        CinemaLook.grain(context.canvas, width, height, (float)((Integer)this.grain.get()).intValue() / 100.0f * appear, context.now);
        int bar = Math.round(CinemaLook.barHeight((String)this.format.get(), width, height, appear));
        if (bar > 0) {
            context.canvas.fill(0, 0, width, bar, -16777216);
            context.canvas.fill(0, height - bar, width, height, -16777216);
        }
    }
}

