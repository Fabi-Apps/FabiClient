/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="auto_reconnect", name="\u0410\u0432\u0442\u043e-\u043f\u0435\u0440\u0435\u043f\u043e\u0434\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u0435", description="\u0421\u043d\u043e\u0432\u0430 \u0437\u0430\u0445\u043e\u0434\u0438\u0442 \u043d\u0430 \u0441\u0435\u0440\u0432\u0435\u0440, \u0435\u0441\u043b\u0438 \u0441\u043e\u0435\u0434\u0438\u043d\u0435\u043d\u0438\u0435 \u043e\u0431\u043e\u0440\u0432\u0430\u043b\u043e\u0441\u044c", category=HudCategory.INFO, group=HudGroup.UTILITIES, capability="auto_reconnect")
public final class AutoReconnect
extends HudModule {
    final IntSetting delay = this.slider("delay", "\u0417\u0430\u0434\u0435\u0440\u0436\u043a\u0430", 3, 60, 1, 5, " \u0441");
    final IntSetting attempts = this.slider("attempts", "\u041f\u043e\u043f\u044b\u0442\u043e\u043a \u043f\u043e\u0434\u0440\u044f\u0434", 1, 10, 1, 3, "");
}

