/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="no_fluid_overlay", name="\u0411\u0435\u0437 \u0436\u0438\u0434\u043a\u043e\u0441\u0442\u0435\u0439 \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435", description="\u0411\u0435\u0437 \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0438 \u0432\u043e\u0434\u044b \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435; \u0434\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0432\u0438\u0434\u0438\u043c\u043e\u0441\u0442\u0438 \u0432 \u0432\u043e\u0434\u0435 \u0438 \u043b\u0430\u0432\u0435 \u043a\u0430\u043a \u043e\u0431\u044b\u0447\u043d\u043e", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.fluid")
public final class NoFluidOverlay
extends Visual {
    final BoolSetting water = this.bool("water", "\u0411\u0435\u0437 \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0438 \u043f\u043e\u0434 \u0432\u043e\u0434\u043e\u0439", true);
}

