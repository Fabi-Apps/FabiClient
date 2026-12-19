/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.visual.menu.MenuSnowMode;

@ModuleInfo(id="menu_style", name="\u041c\u0435\u043d\u044e FabiClient", description="\u041b\u043e\u0433\u043e\u0442\u0438\u043f, \u043a\u0430\u0440\u0442\u043e\u0447\u043a\u0430 \u0430\u043a\u043a\u0430\u0443\u043d\u0442\u0430 \u0438 \u0441\u043d\u0435\u0433 \u0432 \u0433\u043b\u0430\u0432\u043d\u043e\u043c \u043c\u0435\u043d\u044e, \u043f\u0430\u0443\u0437\u0435 \u0438 \u0437\u0430\u0433\u0440\u0443\u0437\u043a\u0435 \u043c\u0438\u0440\u0430", category=HudCategory.VISUAL, group=HudGroup.VISUALS, enabled=true)
public final class MenuStyleModule
extends HudModule {
    final BoolSetting classic = this.bool("classic", "\u041a\u043b\u0430\u0441\u0441\u0438\u0447\u0435\u0441\u043a\u043e\u0435 \u043c\u0435\u043d\u044e", false);
    final BoolSetting card = this.bool("card", "\u041a\u0430\u0440\u0442\u043e\u0447\u043a\u0430 \u0430\u043a\u043a\u0430\u0443\u043d\u0442\u0430", true);
    final ModeSetting<MenuSnowMode> snow = this.mode("snow", "\u0421\u043d\u0435\u0433", MenuSnowMode.class, MenuSnowMode.DECEMBER);
}

