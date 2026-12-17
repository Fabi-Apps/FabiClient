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

@ModuleInfo(id="menu_blur", name="\u0420\u0430\u0437\u043c\u044b\u0442\u0438\u0435 \u043c\u0435\u043d\u044e", description="\u0420\u0430\u0437\u043c\u044b\u0442\u044b\u0439 \u0444\u043e\u043d \u0437\u0430 \u044d\u043a\u0440\u0430\u043d\u0430\u043c\u0438 \u0438 \u043c\u0435\u043d\u044e", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="menu_blur")
public final class MenuBlur
extends HudModule {
    final IntSetting strength = this.slider("strength", "\u0421\u0438\u043b\u0430", 10, 100, 10, 50, "%");
    final BoolSetting inventory = this.bool("inventory", "\u0412 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0435", true);
}

