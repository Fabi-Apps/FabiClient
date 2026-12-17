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

@ModuleInfo(id="trails", name="\u0421\u043b\u0435\u0434\u044b", description="\u0421\u0432\u0435\u0442\u044f\u0449\u0438\u0439\u0441\u044f \u0441\u043b\u0435\u0434 \u043f\u043e \u043f\u0443\u0442\u0438, \u0433\u0434\u0435 \u0432\u044b \u043f\u0440\u043e\u0448\u043b\u0438", category=HudCategory.VISUAL, group=HudGroup.VISUALS, premium=true, capability="visual.particles")
public final class Trails
extends Visual {
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434", "ribbon", "ribbon", "\u041b\u0435\u043d\u0442\u0430", "solid", "\u0421\u043f\u043b\u043e\u0448\u043d\u0430\u044f", "line", "\u041b\u0438\u043d\u0438\u044f", "orbs", "\u0411\u0443\u0441\u0438\u043d\u044b", "stars", "\u0417\u0432\u0451\u0437\u0434\u044b", "dash", "\u0420\u044b\u0432\u043e\u043a", "plasma", "\u041f\u043b\u0430\u0437\u043c\u0430", "aurora", "\u0410\u0432\u0440\u043e\u0440\u0430", "crystals", "\u041a\u0440\u0438\u0441\u0442\u0430\u043b\u043b\u044b", "silk", "\u041b\u0435\u043d\u0442\u0430 \u0441 \u0444\u0438\u0437\u0438\u043a\u043e\u0439", "cubes", "\u041a\u0443\u0431\u044b").plus("cubes");
    final ChoiceSetting colorMode = this.colorMode("solid");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -10566067);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033);
    final IntSetting length = this.slider("length", "\u0414\u043b\u0438\u043d\u0430", 1, 10, 1, 2, "");
    final IntSetting width = this.slider("width", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430", 1, 10, 1, 4, "");
    final IntSetting opacity = this.slider("opacity", "\u042f\u0440\u043a\u043e\u0441\u0442\u044c", 10, 100, 10, 100, "%");
    final IntSetting density = this.slider("density", "\u041f\u043b\u043e\u0442\u043d\u043e\u0441\u0442\u044c", 1, 10, 1, 5, "");
    final ChoiceSetting height = this.choice("height", "\u0412\u044b\u0441\u043e\u0442\u0430", "full", "full", "\u0412\u043e \u0432\u0435\u0441\u044c \u0440\u043e\u0441\u0442", "feet", "\u0423 \u043d\u043e\u0433");
    final BoolSetting sparks = this.bool("sparks", "\u0418\u0441\u043a\u0440\u044b", false);
    final BoolSetting firstPerson = this.bool("firstPerson", "\u0412\u0438\u0434\u043d\u043e \u043e\u0442 \u043f\u0435\u0440\u0432\u043e\u0433\u043e \u043b\u0438\u0446\u0430", true);
    final BoolSetting projectiles = this.bool("projectiles", "\u0417\u0430 \u0441\u0432\u043e\u0438\u043c\u0438 \u0441\u043d\u0430\u0440\u044f\u0434\u0430\u043c\u0438", false);
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 60, "%");
}

