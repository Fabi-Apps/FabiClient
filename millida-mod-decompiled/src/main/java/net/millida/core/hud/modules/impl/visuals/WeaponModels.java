/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.visual.hand.WeaponSkins;

@ModuleInfo(id="weapon_models", name="\u041c\u043e\u0434\u0435\u043b\u0438 \u043e\u0440\u0443\u0436\u0438\u044f", description="\u041c\u0435\u0447 \u0432 \u0440\u0443\u043a\u0435 \u0432\u044b\u0433\u043b\u044f\u0434\u0438\u0442 \u043a\u0430\u043a \u043a\u0430\u0442\u0430\u043d\u0430, \u043d\u043e\u0436 \u0438\u043b\u0438 \u043d\u0435\u043e\u043d\u043e\u0432\u044b\u0439 \u043a\u043b\u0438\u043d\u043e\u043a; \u0443\u0434\u0430\u0440 \u0438 \u0434\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u043d\u0435 \u043c\u0435\u043d\u044f\u044e\u0442\u0441\u044f", category=HudCategory.VISUAL, group=HudGroup.VISUALS, premium=true, capability="visual.weapon_models")
public final class WeaponModels
extends Visual {
    final ChoiceSetting model = this.choice("model", "\u041c\u043e\u0434\u0435\u043b\u044c \u043c\u0435\u0447\u0430", "weapon_katana", WeaponSkins.models());
    final ChoiceSetting friends = this.choice("friendsModel", "\u0414\u0440\u0443\u0437\u044c\u044f\u043c", "theirs", WeaponSkins.groupModels());
    final ChoiceSetting others = this.choice("othersModel", "\u041e\u0441\u0442\u0430\u043b\u044c\u043d\u044b\u043c", "theirs", WeaponSkins.groupModels());
}

