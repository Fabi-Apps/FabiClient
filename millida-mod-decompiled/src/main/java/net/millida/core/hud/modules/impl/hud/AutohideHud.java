/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="autohide_hud", name="\u0410\u0432\u0442\u043e\u0441\u043a\u0440\u044b\u0442\u0438\u0435 HUD", description="\u041c\u043e\u0434\u0443\u043b\u0438 FabiClient \u043f\u0440\u044f\u0447\u0443\u0442\u0441\u044f, \u043f\u043e\u043a\u0430 \u0432\u044b \u0446\u0435\u043b\u0438\u0442\u0435\u0441\u044c \u0432 \u0437\u0443\u043c\u0435, \u043e\u0441\u043c\u0430\u0442\u0440\u0438\u0432\u0430\u0435\u0442\u0435\u0441\u044c \u0438\u043b\u0438 \u0441\u043c\u043e\u0442\u0440\u0438\u0442\u0435 \u0441\u043e \u0441\u0442\u043e\u0440\u043e\u043d\u044b", category=HudCategory.INFO, group=HudGroup.HUD)
public final class AutohideHud
extends HudModule {
    final BoolSetting zoom = this.bool("zoom", "\u0412\u043e \u0432\u0440\u0435\u043c\u044f \u043f\u0440\u0438\u0431\u043b\u0438\u0436\u0435\u043d\u0438\u044f", true);
    final BoolSetting freelook = this.bool("freelook", "\u0412 \u0441\u0432\u043e\u0431\u043e\u0434\u043d\u043e\u043c \u043e\u0431\u0437\u043e\u0440\u0435", true);
    final BoolSetting thirdPerson = this.bool("thirdPerson", "\u0412 \u0432\u0438\u0434\u0435 \u043e\u0442 \u0442\u0440\u0435\u0442\u044c\u0435\u0433\u043e \u043b\u0438\u0446\u0430", false);
    final BoolSetting sneaking = this.bool("sneaking", "\u041f\u043e\u043a\u0430 \u043a\u0440\u0430\u0434\u0451\u0442\u0435\u0441\u044c", false);
}

