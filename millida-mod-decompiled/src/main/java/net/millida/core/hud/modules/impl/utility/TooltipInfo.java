/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="tooltip_info", name="\u041f\u043e\u0434\u0441\u043a\u0430\u0437\u043a\u0438 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432", description="\u041f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c \u0438 \u0441\u044b\u0442\u043d\u043e\u0441\u0442\u044c \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430 \u0432 \u0435\u0433\u043e \u043f\u043e\u0434\u0441\u043a\u0430\u0437\u043a\u0435", category=HudCategory.INFO, group=HudGroup.UTILITIES, capability="tooltip_info")
public final class TooltipInfo
extends HudModule {
    final BoolSetting durability = this.bool("durability", "\u041f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c", true);
    final BoolSetting food = this.bool("food", "\u0421\u044b\u0442\u043d\u043e\u0441\u0442\u044c \u0435\u0434\u044b", true);
}

