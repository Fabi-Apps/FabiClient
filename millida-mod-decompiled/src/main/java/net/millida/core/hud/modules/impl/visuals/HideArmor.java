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

@ModuleInfo(id="hide_armor", name="\u0421\u043a\u0440\u044b\u0442\u044c \u0431\u0440\u043e\u043d\u044e", description="\u0411\u0440\u043e\u043d\u044f \u043d\u0435 \u0437\u0430\u043a\u0440\u044b\u0432\u0430\u0435\u0442 \u0441\u043a\u0438\u043d \u0438 \u043a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0443: \u0441\u0432\u043e\u044f, \u0447\u0443\u0436\u0430\u044f \u0438\u043b\u0438 \u0442\u043e\u043b\u044c\u043a\u043e \u0448\u043b\u0435\u043c", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="")
public final class HideArmor
extends Visual {
    final ChoiceSetting own = this.choice("own", "\u0421\u0432\u043e\u044f \u0431\u0440\u043e\u043d\u044f", "all", "off", "\u0412\u0438\u0434\u043d\u0430", "head", "\u0411\u0435\u0437 \u0448\u043b\u0435\u043c\u0430", "all", "\u0421\u043a\u0440\u044b\u0442\u0430");
    final ChoiceSetting others = this.choice("others", "\u0427\u0443\u0436\u0430\u044f \u0431\u0440\u043e\u043d\u044f", "off", "off", "\u0412\u0438\u0434\u043d\u0430", "head", "\u0411\u0435\u0437 \u0448\u043b\u0435\u043c\u0430", "all", "\u0421\u043a\u0440\u044b\u0442\u0430");
    final BoolSetting inFight = this.bool("inFight", "\u0411\u0440\u043e\u043d\u044f \u0441\u043e\u043f\u0435\u0440\u043d\u0438\u043a\u0430 \u0432 \u0431\u043e\u044e \u0432\u0438\u0434\u043d\u0430", true);
}

