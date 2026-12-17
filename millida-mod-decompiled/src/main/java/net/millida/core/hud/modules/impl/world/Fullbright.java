/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.world;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="fullbright", name="\u042f\u0440\u043a\u043e\u0441\u0442\u044c", description="\u0421\u0432\u0435\u0442\u043b\u0435\u0435 \u0432 \u0442\u0435\u043c\u043d\u043e\u0442\u0435: \u0442\u043e\u043b\u044c\u043a\u043e \u0433\u0430\u043c\u043c\u0430, \u0431\u0435\u0437 \u044d\u0444\u0444\u0435\u043a\u0442\u0430 \u0437\u0440\u0435\u043d\u0438\u044f", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="fullbright")
public final class Fullbright
extends HudModule {
    final IntSetting level = this.slider("level", "\u042f\u0440\u043a\u043e\u0441\u0442\u044c", 100, 1500, 100, 1000, "%");
}

