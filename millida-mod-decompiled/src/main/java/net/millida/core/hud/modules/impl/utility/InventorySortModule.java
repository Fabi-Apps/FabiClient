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
import net.millida.core.hud.setting.KeySetting;

@ModuleInfo(id="inventory_sort", name="\u0421\u043e\u0440\u0442\u0438\u0440\u043e\u0432\u043a\u0430 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044f", description="\u041a\u043d\u043e\u043f\u043a\u0430 \u0438 \u043a\u043b\u0430\u0432\u0438\u0448\u0430 \u043d\u0430\u0434 \u0441\u0443\u043d\u0434\u0443\u043a\u043e\u043c \u0438 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0451\u043c: \u0441\u0442\u043e\u043f\u043a\u0438 \u0441\u043b\u0438\u0432\u0430\u044e\u0442\u0441\u044f, \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b \u043f\u043e \u0433\u0440\u0443\u043f\u043f\u0430\u043c \u0438 \u043d\u0430\u0437\u0432\u0430\u043d\u0438\u044e. \u041a\u043b\u0438\u043a\u0438 \u0438\u0434\u0443\u0442 \u043f\u043e \u043e\u0434\u043d\u043e\u043c\u0443, \u043a\u0430\u043a \u0443 \u0447\u0435\u043b\u043e\u0432\u0435\u043a\u0430", category=HudCategory.INFO, group=HudGroup.UTILITIES, capability="visual.inventory_tools")
public final class InventorySortModule
extends HudModule {
    final KeySetting key = this.key("key", "\u041a\u043b\u0430\u0432\u0438\u0448\u0430 \u0441\u043e\u0440\u0442\u0438\u0440\u043e\u0432\u043a\u0438 (\u043f\u043e \u0443\u043c\u043e\u043b\u0447\u0430\u043d\u0438\u044e R)");
    final BoolSetting button = this.bool("button", "\u041a\u043d\u043e\u043f\u043a\u0430 \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435", true);
    final IntSetting pause = this.slider("pause", "\u041f\u0430\u0443\u0437\u0430 \u043c\u0435\u0436\u0434\u0443 \u043a\u043b\u0438\u043a\u0430\u043c\u0438", 80, 400, 20, 100, " \u043c\u0441");
}

