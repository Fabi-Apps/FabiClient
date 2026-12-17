/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="tooltip_frame", name="\u0420\u0430\u043c\u043a\u0430 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430", description="\u041f\u043e\u0434\u0441\u043a\u0430\u0437\u043a\u0430 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430 \u0432 \u0440\u0430\u043c\u043a\u0435 \u0446\u0432\u0435\u0442\u0430 \u0435\u0433\u043e \u0440\u0435\u0434\u043a\u043e\u0441\u0442\u0438 \u0441 \u043c\u044f\u0433\u043a\u0438\u043c \u0441\u0432\u0435\u0447\u0435\u043d\u0438\u0435\u043c", category=HudCategory.INFO, group=HudGroup.HUD, capability="visual.tooltip_frame")
public final class TooltipFrameModule
extends HudModule {
    final ChoiceSetting from = this.choice("from", "\u0420\u0430\u043c\u043a\u0430 \u0441", "uncommon", "common", "\u0412\u0441\u0435", "uncommon", "\u041d\u0435\u043e\u0431\u044b\u0447\u043d\u044b\u0445", "rare", "\u0420\u0435\u0434\u043a\u0438\u0445", "epic", "\u042d\u043f\u0438\u0447\u0435\u0441\u043a\u0438\u0445");
    final IntSetting width = this.slider("width", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430", 1, 3, 1, 1, " px");
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 50, "%");
    final IntSetting opacity = this.slider("opacity", "\u042f\u0440\u043a\u043e\u0441\u0442\u044c", 30, 100, 10, 90, "%");
    final BoolSetting pulse = this.bool("pulse", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435 \u0434\u044b\u0448\u0438\u0442", true);
}

