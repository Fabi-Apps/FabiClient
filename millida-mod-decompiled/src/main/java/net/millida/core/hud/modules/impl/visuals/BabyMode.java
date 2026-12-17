/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="baby_mode", name="\u041c\u0430\u043b\u044b\u0448", description="\u0422\u0435\u043b\u043e \u043a\u0430\u043a \u0443 \u043c\u0430\u043b\u0435\u043d\u044c\u043a\u043e\u0433\u043e \u0437\u043e\u043c\u0431\u0438: \u0431\u043e\u043b\u044c\u0448\u0430\u044f \u0433\u043e\u043b\u043e\u0432\u0430 \u0438 \u043a\u043e\u0440\u043e\u0442\u043a\u043e\u0435 \u0442\u0443\u043b\u043e\u0432\u0438\u0449\u0435, \u0445\u0438\u0442\u0431\u043e\u043a\u0441 \u043f\u0440\u0435\u0436\u043d\u0438\u0439", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.baby")
public final class BabyMode
extends Visual {
    final BoolSetting self = this.bool("self", "\u0412\u044b", true);
    final BoolSetting others = this.bool("others", "\u0414\u0440\u0443\u0433\u0438\u0435 \u0438\u0433\u0440\u043e\u043a\u0438", false);
}

