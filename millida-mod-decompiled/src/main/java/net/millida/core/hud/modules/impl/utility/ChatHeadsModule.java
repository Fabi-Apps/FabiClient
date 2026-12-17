/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;

@ModuleInfo(id="chat_heads", name="\u0413\u043e\u043b\u043e\u0432\u044b \u0432 \u0447\u0430\u0442\u0435", description="\u0413\u043e\u043b\u043e\u0432\u0430 \u0438\u0433\u0440\u043e\u043a\u0430 \u0441\u043e \u0441\u043a\u0438\u043d\u043e\u043c \u043f\u0435\u0440\u0435\u0434 \u0435\u0433\u043e \u0441\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u044f\u043c\u0438 \u0438 \u0432 \u0441\u043f\u0438\u0441\u043a\u0435 \u0438\u0433\u0440\u043e\u043a\u043e\u0432", category=HudCategory.CHAT, group=HudGroup.UTILITIES, capability="chat_heads")
public final class ChatHeadsModule
extends HudModule {
    final ChoiceSetting position = this.choice("position", "\u0412 \u0447\u0430\u0442\u0435", "message", "message", "\u041f\u0435\u0440\u0435\u0434 \u0441\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u0435\u043c", "name", "\u041f\u0435\u0440\u0435\u0434 \u043d\u0438\u043a\u043e\u043c", "none", "\u041d\u0435 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c");
    final BoolSetting tab = this.bool("tab", "\u0413\u043e\u043b\u043e\u0432\u044b \u0432 \u0441\u043f\u0438\u0441\u043a\u0435 \u0438\u0433\u0440\u043e\u043a\u043e\u0432", true);
}

