/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="end_crystals", name="\u041a\u0440\u0438\u0441\u0442\u0430\u043b\u043b\u044b \u042d\u043d\u0434\u0430", description="\u0421\u0432\u043e\u0439 \u0446\u0432\u0435\u0442 \u0438 \u0441\u0432\u0435\u0447\u0435\u043d\u0438\u0435 \u043a\u0440\u0438\u0441\u0442\u0430\u043b\u043b\u043e\u0432 \u042d\u043d\u0434\u0430, \u0432\u043e\u043a\u0440\u0443\u0433 \u043d\u0438\u0445 \u0432\u0440\u0430\u0449\u0430\u0435\u0442\u0441\u044f \u0441\u0432\u0435\u0442\u044f\u0449\u0438\u0439\u0441\u044f \u043a\u0430\u0440\u043a\u0430\u0441", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.world")
public final class EndCrystals
extends Visual {
    final ChoiceSetting colorMode = this.colorMode("gradient");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -4748033);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -37986);
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 70, "%");
    final BoolSetting frame = this.bool("frame", "\u041a\u0430\u0440\u043a\u0430\u0441 \u0432\u043e\u043a\u0440\u0443\u0433", true);
    final BoolSetting simple = this.bool("simple", "\u0423\u043f\u0440\u043e\u0449\u0451\u043d\u043d\u0430\u044f \u043c\u043e\u0434\u0435\u043b\u044c", false);

    public EndCrystals() {
        this.simple.visibleWhen(HudHooks.whenProvided("visual.crystal_model"));
    }
}

