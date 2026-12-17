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
import net.millida.core.sound.EffectSounds;

@ModuleInfo(id="crit_ring", name="\u041a\u0440\u0438\u0442 \u0438 \u0449\u0438\u0442", description="\u041a\u043e\u043b\u044c\u0446\u043e \u043d\u0430 \u043a\u0440\u0438\u0442\u0438\u0447\u0435\u0441\u043a\u043e\u043c \u0443\u0434\u0430\u0440\u0435; \u0432\u0441\u043f\u044b\u0448\u043a\u0430 \u0438 \u0437\u0432\u0443\u043a, \u043a\u043e\u0433\u0434\u0430 \u0442\u043e\u043f\u043e\u0440 \u0432\u044b\u0431\u0438\u0432\u0430\u0435\u0442 \u043f\u043e\u0434\u043d\u044f\u0442\u044b\u0439 \u0449\u0438\u0442", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.combat")
public final class CritRing
extends Visual {
    final BoolSetting ring = this.bool("ring", "\u041a\u043e\u043b\u044c\u0446\u043e \u043a\u0440\u0438\u0442\u0430", true);
    final ChoiceSetting colorMode = this.colorMode("solid");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -11170);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -38050);
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 1, 10, 1, 5, "");
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 70, "%");
    final ChoiceSetting critSound = this.choice("critSound", "\u0417\u0432\u0443\u043a \u043a\u0440\u0438\u0442\u0430", "none", EffectSounds.hitChoices());
    final BoolSetting shield = this.bool("shield", "\u041f\u0440\u043e\u0431\u0438\u0442\u0438\u0435 \u0449\u0438\u0442\u0430", true);
    final ChoiceSetting shieldSound = this.choice("shieldSound", "\u0417\u0432\u0443\u043a \u043f\u0440\u043e\u0431\u0438\u0442\u0438\u044f", "punch", EffectSounds.hitChoices());
    final IntSetting volume = this.slider("volume", "\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c", 5, 100, 5, 60, "%");
}

