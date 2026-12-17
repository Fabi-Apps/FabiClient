/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="rarity_slots", name="\u0424\u043e\u043d \u043f\u043e \u0440\u0435\u0434\u043a\u043e\u0441\u0442\u0438", description="\u0421\u043b\u043e\u0442 \u043f\u043e\u0434\u043a\u0440\u0430\u0448\u0438\u0432\u0430\u0435\u0442\u0441\u044f \u0446\u0432\u0435\u0442\u043e\u043c \u0440\u0435\u0434\u043a\u043e\u0441\u0442\u0438 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430: \u0436\u0451\u043b\u0442\u044b\u043c, \u0431\u0438\u0440\u044e\u0437\u043e\u0432\u044b\u043c \u0438\u043b\u0438 \u043f\u0443\u0440\u043f\u0443\u0440\u043d\u044b\u043c", category=HudCategory.INFO, group=HudGroup.HUD, capability="rarity_slots")
public final class RaritySlots
extends HudModule {
    final BoolSetting inventory = this.bool("inventory", "\u0412 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0435 \u0438 \u0441\u0443\u043d\u0434\u0443\u043a\u0430\u0445", true);
    final BoolSetting hotbar = this.bool("hotbar", "\u041d\u0430 \u0445\u043e\u0442\u0431\u0430\u0440\u0435", true);
    final IntSetting strength = this.slider("strength", "\u041d\u0430\u0441\u044b\u0449\u0435\u043d\u043d\u043e\u0441\u0442\u044c", 10, 60, 5, 25, "%");
}

