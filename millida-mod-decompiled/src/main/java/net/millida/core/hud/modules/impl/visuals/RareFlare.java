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
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="rare_flare", name="\u0412\u0441\u043f\u044b\u0448\u043a\u0430 \u0440\u0435\u0434\u043a\u043e\u0439 \u043d\u0430\u0445\u043e\u0434\u043a\u0438", description="\u0417\u0432\u0435\u0437\u0434\u0430 \u0438 \u043a\u043e\u043b\u044c\u0446\u043e \u0446\u0432\u0435\u0442\u0430 \u0440\u0435\u0434\u043a\u043e\u0441\u0442\u0438, \u043a\u043e\u0433\u0434\u0430 \u0432 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c \u043f\u043e\u043f\u0430\u0434\u0430\u0435\u0442 \u0440\u0435\u0434\u043a\u0438\u0439 \u043f\u0440\u0435\u0434\u043c\u0435\u0442 \u0438\u043b\u0438 \u0431\u0440\u043e\u043d\u044f", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.particles")
public final class RareFlare
extends Visual {
    static final String UNCOMMON = "uncommon";
    static final String RARE = "rare";
    static final String EPIC = "epic";
    final ChoiceSetting from = this.choice("from", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u0441", "rare", "uncommon", "\u041d\u0435\u043e\u0431\u044b\u0447\u043d\u044b\u0445", "rare", "\u0420\u0435\u0434\u043a\u0438\u0445", "epic", "\u042d\u043f\u0438\u0447\u0435\u0441\u043a\u0438\u0445");
    final BoolSetting armour = this.bool("armour", "\u041b\u044e\u0431\u0430\u044f \u0431\u0440\u043e\u043d\u044f \u0441\u0447\u0438\u0442\u0430\u0435\u0442\u0441\u044f \u043d\u0430\u0445\u043e\u0434\u043a\u043e\u0439", false);
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 1, 10, 1, 5, "");
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 70, "%");
    final ChoiceSetting sound = this.choice("sound", "\u0417\u0432\u0443\u043a", "chime", "none", "\u0411\u0435\u0437 \u0437\u0432\u0443\u043a\u0430", "chime", "\u041f\u0435\u0440\u0435\u0437\u0432\u043e\u043d", "bell", "\u041a\u043e\u043b\u043e\u043a\u043e\u043b");
    final IntSetting volume = this.slider("volume", "\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c", 5, 100, 5, 50, "%");
    final BoolSetting firstPerson = this.bool("firstPerson", "\u0412\u0438\u0434\u043d\u043e \u043e\u0442 \u043f\u0435\u0440\u0432\u043e\u0433\u043e \u043b\u0438\u0446\u0430", true);
}

