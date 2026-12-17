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

@ModuleInfo(id="aura", name="\u0410\u0443\u0440\u0430", description="\u0421\u0432\u0435\u0442\u044f\u0449\u0438\u0435\u0441\u044f \u043e\u0433\u043e\u043d\u044c\u043a\u0438 \u043a\u0440\u0443\u0436\u0430\u0442 \u0432\u043e\u043a\u0440\u0443\u0433 \u0432\u0430\u0441: \u0441\u043f\u0438\u0440\u0430\u043b\u044c, \u043a\u043e\u043b\u044c\u0446\u0430 \u0438\u043b\u0438 \u043e\u0440\u0431\u0438\u0442\u044b", category=HudCategory.VISUAL, group=HudGroup.VISUALS, cosmetic=true, capability="visual.particles")
public final class Aura
extends Visual {
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434", "spiral", "spiral", "\u0421\u043f\u0438\u0440\u0430\u043b\u044c", "rings", "\u041a\u043e\u043b\u044c\u0446\u0430", "orbit", "\u041e\u0440\u0431\u0438\u0442\u044b", "tentacles", "\u0429\u0443\u043f\u0430\u043b\u044c\u0446\u0430", "wings", "\u041a\u0440\u044b\u043b\u044c\u044f", "tornado", "\u0412\u0438\u0445\u0440\u044c", "hearts", "\u0421\u0435\u0440\u0434\u0446\u0430", "halo", "\u041d\u0438\u043c\u0431", "hat", "\u0428\u043b\u044f\u043f\u0430", "ghostHat", "\u041f\u0440\u0438\u0437\u0440\u0430\u0447\u043d\u0430\u044f \u0448\u043b\u044f\u043f\u0430", "star", "\u0417\u0432\u0435\u0437\u0434\u0430", "spirits", "\u0414\u0443\u0445\u0438").plus("spirits");
    final ChoiceSetting colorMode = this.colorMode("gradient");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -10566401);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033);
    final IntSetting count = this.slider("count", "\u0427\u0438\u0441\u043b\u043e \u043e\u0433\u043e\u043d\u044c\u043a\u043e\u0432", 2, 24, 2, 12, "");
    final IntSetting speed = this.slider("speed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c", 1, 10, 1, 5, "");
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 1, 10, 1, 5, "");
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 60, "%");
    final BoolSetting firstPerson = this.bool("firstPerson", "\u0412\u0438\u0434\u043d\u043e \u043e\u0442 \u043f\u0435\u0440\u0432\u043e\u0433\u043e \u043b\u0438\u0446\u0430", false);
}

