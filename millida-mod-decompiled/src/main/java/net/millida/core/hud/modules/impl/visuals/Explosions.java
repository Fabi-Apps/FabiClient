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
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.blast.BlastEffects;
import net.millida.core.hud.visual.cinema.Overlays;

@ModuleInfo(id="explosions", name="\u0412\u0437\u0440\u044b\u0432\u044b", description="\u0423\u0434\u0430\u0440\u043d\u0430\u044f \u0432\u043e\u043b\u043d\u0430, \u043e\u0431\u043b\u043e\u043c\u043a\u0438 \u0431\u043b\u043e\u043a\u043e\u0432, \u0432\u0441\u043f\u044b\u0448\u043a\u0430 \u0438 \u043b\u0451\u0433\u043a\u0430\u044f \u0442\u0440\u044f\u0441\u043a\u0430 \u043f\u0440\u0438 \u0432\u0437\u0440\u044b\u0432\u0435", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.blast")
public final class Explosions
extends Visual {
    final BoolSetting ring = this.bool("ring", "\u0423\u0434\u0430\u0440\u043d\u0430\u044f \u0432\u043e\u043b\u043d\u0430", true);
    final BoolSetting debris = this.bool("debris", "\u041e\u0431\u043b\u043e\u043c\u043a\u0438", true);
    final IntSetting amount = this.slider("amount", "\u041e\u0431\u043b\u043e\u043c\u043a\u043e\u0432", 1, 10, 1, 5, "");
    final BoolSetting flash = this.bool("flash", "\u0412\u0441\u043f\u044b\u0448\u043a\u0430", true);
    final IntSetting shake = this.slider("shake", "\u0422\u0440\u044f\u0441\u043a\u0430 \u043a\u0430\u043c\u0435\u0440\u044b", 0, 100, 10, 30, "%");

    @Override
    public void draw(HudContext context, int width, int height) {
        if (context.preview) {
            return;
        }
        Overlays.fill(context.canvas, width, height, 16774358, BlastEffects.flash(context.now));
    }
}

