/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="low_fire", name="\u041d\u0438\u0437\u043a\u0438\u0439 \u043e\u0433\u043e\u043d\u044c", description="\u041e\u0433\u043e\u043d\u044c \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435 \u043d\u0438\u0436\u0435 \u0438 \u043d\u0435 \u0437\u0430\u043a\u0440\u044b\u0432\u0430\u0435\u0442 \u0431\u043e\u0439", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="low_fire")
public final class LowFire
extends HudModule {
    final IntSetting height = this.slider("height", "\u041e\u043f\u0443\u0441\u0442\u0438\u0442\u044c \u043d\u0430", 0, 100, 10, 50, "%");
}

