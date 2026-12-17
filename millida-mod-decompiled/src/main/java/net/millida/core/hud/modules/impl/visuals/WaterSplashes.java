/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="water_splashes", name="\u0411\u0440\u044b\u0437\u0433\u0438 \u0432\u043e\u0434\u044b", description="\u0412\u0441\u043f\u043b\u0435\u0441\u043a\u0438 \u0438 \u043a\u0440\u0443\u0433\u0438 \u043d\u0430 \u0432\u043e\u0434\u0435, \u0440\u044f\u0431\u044c \u043e\u0442 \u0434\u043e\u0436\u0434\u044f \u0438 \u0431\u0440\u044b\u0437\u0433\u0438 \u0432\u043e\u0434\u043e\u043f\u0430\u0434\u043e\u0432", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.world")
public final class WaterSplashes
extends Visual {
    final IntSetting amount = this.slider("amount", "\u041a\u043e\u043b\u0438\u0447\u0435\u0441\u0442\u0432\u043e", 10, 200, 10, 100, "%");
    final BoolSetting ripples = this.bool("ripples", "\u0420\u044f\u0431\u044c \u043e\u0442 \u0434\u043e\u0436\u0434\u044f", true);
    final BoolSetting waterfalls = this.bool("waterfalls", "\u0411\u0440\u044b\u0437\u0433\u0438 \u0432\u043e\u0434\u043e\u043f\u0430\u0434\u043e\u0432", true);
}

