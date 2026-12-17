/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="live_inventory", name="\u0416\u0438\u0432\u043e\u0439 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c", description="\u041f\u0440\u0435\u0434\u043c\u0435\u0442\u044b \u043f\u0435\u0440\u0435\u043b\u0435\u0442\u0430\u044e\u0442 \u043c\u0435\u0436\u0434\u0443 \u0441\u043b\u043e\u0442\u0430\u043c\u0438, \u043f\u0440\u0438\u043f\u043e\u0434\u043d\u0438\u043c\u0430\u044e\u0442\u0441\u044f \u043f\u043e\u0434 \u043a\u0443\u0440\u0441\u043e\u0440\u043e\u043c \u0438 \u043f\u0440\u0443\u0436\u0438\u043d\u044f\u0442, \u043a\u043e\u0433\u0434\u0430 \u043c\u0435\u043d\u044f\u0435\u0442\u0441\u044f \u043a\u043e\u043b\u0438\u0447\u0435\u0441\u0442\u0432\u043e", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="live_inventory")
public final class LiveInventory
extends HudModule {
    final IntSetting speed = this.slider("speed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c", 1, 10, 1, 5, "");
    final BoolSetting hover = this.bool("hover", "\u041f\u043e\u0434\u044a\u0451\u043c \u043f\u043e\u0434 \u043a\u0443\u0440\u0441\u043e\u0440\u043e\u043c", true);
    final BoolSetting onlyMine = this.bool("onlyMine", "\u0422\u043e\u043b\u044c\u043a\u043e \u043c\u043e\u0439 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c", false);
}

