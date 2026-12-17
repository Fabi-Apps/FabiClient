/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.Palette;

@ModuleInfo(id="body_glow", name="\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435 \u0442\u0435\u043b\u0430", description="\u041c\u044f\u0433\u043a\u0438\u0439 \u043a\u043e\u043d\u0442\u0443\u0440 \u0432\u043e\u043a\u0440\u0443\u0433 \u0432\u0430\u0441 \u043e\u0442 \u0442\u0440\u0435\u0442\u044c\u0435\u0433\u043e \u043b\u0438\u0446\u0430", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.glow")
public final class BodyGlow
extends Visual {
    final ChoiceSetting mode = this.choice("mode", "\u041e\u043a\u0440\u0430\u0441\u043a\u0430", "solid", Palette.modes());
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -10566401);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033);
    final IntSetting thickness = this.slider("thickness", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430", 1, 8, 1, 3, "");
    final IntSetting softness = this.slider("softness", "\u041c\u044f\u0433\u043a\u043e\u0441\u0442\u044c", 1, 10, 1, 5, "");
    final IntSetting intensity = this.slider("intensity", "\u042f\u0440\u043a\u043e\u0441\u0442\u044c", 10, 200, 10, 100, "%");
    final BoolSetting friends = this.bool("friends", "\u0414\u0440\u0443\u0437\u044c\u044f \u0442\u043e\u0436\u0435 \u0441\u0432\u0435\u0442\u044f\u0442\u0441\u044f", false);
}

