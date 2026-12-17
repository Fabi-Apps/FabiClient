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
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.cinema.Overlays;
import net.millida.core.hud.visual.impact.HitStop;

@ModuleInfo(id="hit_stop", name="\u0417\u0430\u043c\u0438\u0440\u0430\u043d\u0438\u0435 \u043a\u0430\u0434\u0440\u0430", description="\u041a\u043e\u0440\u043e\u0442\u043a\u0438\u0439 \u0442\u043e\u043b\u0447\u043e\u043a \u043a\u0430\u043c\u0435\u0440\u044b \u0438 \u0432\u0441\u043f\u044b\u0448\u043a\u0430, \u043a\u043e\u0433\u0434\u0430 \u0432\u044b \u043f\u043e\u0431\u0435\u0436\u0434\u0430\u0435\u0442\u0435 \u0438\u0433\u0440\u043e\u043a\u0430", category=HudCategory.CAMERA, group=HudGroup.VISUALS, capability="visual.cinema")
public final class HitStopModule
extends Visual {
    final IntSetting duration = this.slider("duration", "\u0414\u043b\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 100, 300, 20, 180, " \u043c\u0441");
    final IntSetting strength = this.slider("strength", "\u0421\u0438\u043b\u0430 \u0442\u043e\u043b\u0447\u043a\u0430", 10, 100, 10, 60, "%");
    final IntSetting flash = this.slider("flash", "\u0412\u0441\u043f\u044b\u0448\u043a\u0430", 0, 100, 10, 30, "%");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442 \u0432\u0441\u043f\u044b\u0448\u043a\u0438", -1);
    final BoolSetting playersOnly = this.bool("playersOnly", "\u0422\u043e\u043b\u044c\u043a\u043e \u0438\u0433\u0440\u043e\u043a\u0438", true);

    @Override
    public void draw(HudContext context, int width, int height) {
        if (context.preview) {
            return;
        }
        float alpha = HitStop.client().flash(context.now);
        if (alpha > 0.0f) {
            Overlays.fill(context.canvas, width, height, (Integer)this.color.get(context) & 0xFFFFFF, alpha);
        }
    }
}

