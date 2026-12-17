/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="chat", name="\u0412\u0440\u0435\u043c\u044f \u0432 \u0447\u0430\u0442\u0435", description="\u0412\u0440\u0435\u043c\u044f \u043f\u0440\u0438\u0445\u043e\u0434\u0430 \u043f\u0435\u0440\u0435\u0434 \u043a\u0430\u0436\u0434\u044b\u043c \u0441\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u0435\u043c", category=HudCategory.CHAT, group=HudGroup.UTILITIES, capability="chat")
public final class ChatTimestamps
extends HudModule {
    final BoolSetting timestamps = this.bool("timestamps", "\u0412\u0440\u0435\u043c\u044f \u0441\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u0439", true);
    final BoolSetting seconds = this.bool("seconds", "\u0421 \u0441\u0435\u043a\u0443\u043d\u0434\u0430\u043c\u0438", false);
}

