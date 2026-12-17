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

@ModuleInfo(id="jump_circles", name="\u041a\u0440\u0443\u0433\u0438 \u043f\u0440\u044b\u0436\u043a\u0430", description="\u041a\u043e\u043b\u044c\u0446\u043e \u0440\u0430\u0441\u0445\u043e\u0434\u0438\u0442\u0441\u044f \u043f\u043e \u0437\u0435\u043c\u043b\u0435, \u0433\u0434\u0435 \u0432\u044b \u043f\u0440\u044b\u0433\u043d\u0443\u043b\u0438 \u0438\u043b\u0438 \u043f\u0440\u0438\u0437\u0435\u043c\u043b\u0438\u043b\u0438\u0441\u044c", category=HudCategory.VISUAL, group=HudGroup.VISUALS, premium=true, capability="visual.particles")
public final class JumpCircles
extends Visual {
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434", "ring", "ring", "\u041a\u043e\u043b\u044c\u0446\u043e", "double", "\u0414\u0432\u043e\u0439\u043d\u043e\u0435 \u043a\u043e\u043b\u044c\u0446\u043e", "wave", "\u0412\u043e\u043b\u043d\u0430", "stars", "\u0417\u0432\u0451\u0437\u0434\u044b", "discharge", "\u0420\u0430\u0437\u0440\u044f\u0434", "blocks", "\u0411\u043b\u043e\u043a\u0438", "tiles", "\u0412\u043e\u043b\u043d\u0430 \u043f\u043e \u0431\u043b\u043e\u043a\u0430\u043c", "filings", "\u041c\u0430\u0433\u043d\u0438\u0442\u043d\u044b\u0435 \u043e\u043f\u0438\u043b\u043a\u0438", "runes", "\u0420\u0443\u043d\u044b", "star", "\u0417\u0432\u0435\u0437\u0434\u0430", "hex", "\u0413\u0435\u043a\u0441\u0430\u0433\u043e\u043d", "petals", "\u041b\u0435\u043f\u0435\u0441\u0442\u043a\u0438", "spiral", "\u0421\u043f\u0438\u0440\u0430\u043b\u044c");
    final ChoiceSetting colorMode = this.colorMode("gradient");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -10566401);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033);
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 1, 10, 1, 5, "");
    final IntSetting points = this.slider("points", "\u0418\u0441\u043a\u0440 \u043d\u0430 \u043a\u043e\u043b\u044c\u0446\u0435", 12, 64, 4, 32, "");
    final IntSetting life = this.slider("life", "\u0414\u043b\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 1, 10, 1, 4, "");
    final BoolSetting onJump = this.bool("onJump", "\u041f\u0440\u0438 \u043f\u0440\u044b\u0436\u043a\u0435", true);
    final BoolSetting onLand = this.bool("onLand", "\u041f\u0440\u0438 \u043f\u0440\u0438\u0437\u0435\u043c\u043b\u0435\u043d\u0438\u0438", false);
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 60, "%");
}

