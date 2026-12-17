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

@ModuleInfo(id="command_safe", name="\u0417\u0430\u0449\u0438\u0442\u0430 \u043a\u043e\u043c\u0430\u043d\u0434", description="\u041e\u043f\u0430\u0441\u043d\u0430\u044f \u043a\u043e\u043c\u0430\u043d\u0434\u0430 \u0443\u0445\u043e\u0434\u0438\u0442 \u0442\u043e\u043b\u044c\u043a\u043e \u0441\u043e \u0432\u0442\u043e\u0440\u043e\u0439 \u043e\u0442\u043f\u0440\u0430\u0432\u043a\u0438 \u043f\u043e\u0434\u0440\u044f\u0434", category=HudCategory.CHAT, group=HudGroup.UTILITIES, capability="command_safe")
public final class CommandSafe
extends HudModule {
    final BoolSetting clear = this.bool("clear", "\u041e\u0447\u0438\u0441\u0442\u043a\u0430 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044f (/clear)", true);
    final BoolSetting kill = this.bool("kill", "\u0421\u0430\u043c\u043e\u0443\u0431\u0438\u0439\u0441\u0442\u0432\u043e \u0438 \u0443\u0431\u0438\u0439\u0441\u0442\u0432\u043e (/kill)", true);
    final BoolSetting admin = this.bool("admin", "\u0410\u0434\u043c\u0438\u043d-\u043a\u043e\u043c\u0430\u043d\u0434\u044b (/ban, /op, /stop, /reload)", true);
    final BoolSetting worldEdit = this.bool("worldEdit", "WorldEdit (//set, //del)", false);
    final IntSetting window = this.slider("window", "\u0412\u0440\u0435\u043c\u044f \u043d\u0430 \u043f\u043e\u0434\u0442\u0432\u0435\u0440\u0436\u0434\u0435\u043d\u0438\u0435", 2, 15, 1, 5, " \u0441");
}

