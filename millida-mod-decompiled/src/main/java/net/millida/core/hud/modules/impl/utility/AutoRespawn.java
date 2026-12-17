/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="auto_respawn", name="\u0410\u0432\u0442\u043e-\u0432\u043e\u0437\u0440\u043e\u0436\u0434\u0435\u043d\u0438\u0435", description="\u041d\u0430\u0436\u0438\u043c\u0430\u0435\u0442 \u00ab\u0412\u043e\u0437\u0440\u043e\u0434\u0438\u0442\u044c\u0441\u044f\u00bb \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435 \u0441\u043c\u0435\u0440\u0442\u0438; \u0432 \u0445\u0430\u0440\u0434\u043a\u043e\u0440\u0435 \u043d\u0435 \u0441\u0440\u0430\u0431\u0430\u0442\u044b\u0432\u0430\u0435\u0442", category=HudCategory.INFO, group=HudGroup.UTILITIES, capability="auto_respawn")
public final class AutoRespawn
extends HudModule {
    final IntSetting delay = this.slider("delay", "\u0417\u0430\u0434\u0435\u0440\u0436\u043a\u0430", 0, 5, 1, 1, " \u0441");
}

