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

@ModuleInfo(id="slot_sweep", name="\u041f\u0440\u043e\u0442\u044f\u0436\u043a\u0430 \u043f\u043e \u0441\u043b\u043e\u0442\u0430\u043c", description="\u041f\u0440\u0430\u0432\u0430\u044f \u043a\u043d\u043e\u043f\u043a\u0430 \u0441 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u043c \u0432 \u0440\u0443\u043a\u0435 \u0440\u0430\u0441\u043a\u043b\u0430\u0434\u044b\u0432\u0430\u0435\u0442 \u043f\u043e \u043e\u0434\u043d\u043e\u043c\u0443, Shift \u0438 \u043b\u0435\u0432\u0430\u044f \u043f\u0435\u0440\u0435\u043a\u043b\u0430\u0434\u044b\u0432\u0430\u044e\u0442, \u043a\u043e\u043b\u0435\u0441\u043e \u043d\u0430\u0434 \u0441\u043b\u043e\u0442\u043e\u043c \u043f\u0435\u0440\u0435\u043d\u043e\u0441\u0438\u0442 \u043f\u043e \u0448\u0442\u0443\u043a\u0435", category=HudCategory.INFO, group=HudGroup.UTILITIES, capability="visual.inventory_tools")
public final class SlotSweepModule
extends HudModule {
    final BoolSetting spread = this.bool("spread", "\u0420\u0430\u0441\u043a\u043b\u0430\u0434\u044b\u0432\u0430\u0442\u044c \u043f\u043e \u043e\u0434\u043d\u043e\u043c\u0443 (\u041f\u041a\u041c)", true);
    final BoolSetting move = this.bool("move", "\u041f\u0435\u0440\u0435\u043a\u043b\u0430\u0434\u044b\u0432\u0430\u0442\u044c (Shift + \u041b\u041a\u041c)", true);
    final BoolSetting wheel = this.bool("wheel", "\u041a\u043e\u043b\u0435\u0441\u043e \u043f\u0435\u0440\u0435\u043d\u043e\u0441\u0438\u0442 \u043f\u043e \u043e\u0434\u043d\u043e\u043c\u0443", true);
    final IntSetting pause = this.slider("pause", "\u041f\u0430\u0443\u0437\u0430 \u043c\u0435\u0436\u0434\u0443 \u043a\u043b\u0438\u043a\u0430\u043c\u0438", 80, 400, 20, 100, " \u043c\u0441");
}

