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

@ModuleInfo(id="pickup_burst", name="\u0412\u0441\u043f\u044b\u0448\u043a\u0430 \u043f\u043e\u0434\u0431\u043e\u0440\u0430", description="\u041a\u043e\u0433\u0434\u0430 \u0432\u044b \u043f\u043e\u0434\u0431\u0438\u0440\u0430\u0435\u0442\u0435 \u043f\u0440\u0435\u0434\u043c\u0435\u0442, \u0432\u043e\u043a\u0440\u0443\u0433 \u0432\u0441\u043f\u044b\u0445\u0438\u0432\u0430\u0435\u0442 \u044d\u043d\u0435\u0440\u0433\u0438\u044f, \u0438\u0441\u043a\u0440\u044b \u0438\u043b\u0438 \u043a\u043e\u043b\u044c\u0446\u043e", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.particles")
public final class PickupBurst
extends Visual {
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434", "energy", "energy", "\u042d\u043d\u0435\u0440\u0433\u0438\u044f", "sparkle", "\u0418\u0441\u043a\u0440\u044b", "ring", "\u041a\u043e\u043b\u044c\u0446\u043e");
    final ChoiceSetting colorMode = this.colorMode("gradient");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -10566067);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -10566401);
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 1, 10, 1, 5, "");
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 60, "%");
    final BoolSetting firstPerson = this.bool("firstPerson", "\u0412\u0438\u0434\u043d\u043e \u043e\u0442 \u043f\u0435\u0440\u0432\u043e\u0433\u043e \u043b\u0438\u0446\u0430", true);
}

