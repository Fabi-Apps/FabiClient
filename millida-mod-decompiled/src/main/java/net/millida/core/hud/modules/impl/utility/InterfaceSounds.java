/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="ui_sounds", name="\u0417\u0432\u0443\u043a\u0438 \u0438\u043d\u0442\u0435\u0440\u0444\u0435\u0439\u0441\u0430", description="\u0422\u0438\u0445\u0438\u0435 \u0449\u0435\u043b\u0447\u043a\u0438 \u043c\u0435\u043d\u044e, \u0443\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u044f \u0438 \u0433\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0439 \u0447\u0430\u0442; \u0433\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c \u043f\u043e\u0432\u0435\u0440\u0445 \u043e\u0431\u0449\u0435\u0439 \u0433\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u0438 \u0438\u0433\u0440\u044b", category=HudCategory.INFO, group=HudGroup.UTILITIES, enabled=true)
public final class InterfaceSounds
extends HudModule {
    final BoolSetting menu = this.bool("menu", "\u041c\u0435\u043d\u044e", true);
    final BoolSetting notices = this.bool("notices", "\u0423\u0432\u0435\u0434\u043e\u043c\u043b\u0435\u043d\u0438\u044f", true);
    final BoolSetting voice = this.bool("voice", "\u0413\u043e\u043b\u043e\u0441\u043e\u0432\u043e\u0439 \u0447\u0430\u0442", true);
    final IntSetting volume = this.slider("volume", "\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c", 0, 100, 5, 60, "%");
}

