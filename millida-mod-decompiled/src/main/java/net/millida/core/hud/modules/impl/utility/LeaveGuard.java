/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;

@ModuleInfo(id="leave_guard", name="\u0417\u0430\u0449\u0438\u0442\u0430 \u043e\u0442 \u0441\u043b\u0443\u0447\u0430\u0439\u043d\u043e\u0433\u043e \u0432\u044b\u0445\u043e\u0434\u0430", description="\u041a\u043d\u043e\u043f\u043a\u0430 \u0432\u044b\u0445\u043e\u0434\u0430 \u0432 \u043c\u0435\u043d\u044e \u043f\u0430\u0443\u0437\u044b \u0441\u0440\u0430\u0431\u0430\u0442\u044b\u0432\u0430\u0435\u0442 \u0442\u043e\u043b\u044c\u043a\u043e \u0441\u043e \u0432\u0442\u043e\u0440\u043e\u0433\u043e \u043d\u0430\u0436\u0430\u0442\u0438\u044f", category=HudCategory.INFO, group=HudGroup.UTILITIES, capability="leave_guard")
public final class LeaveGuard
extends HudModule {
    public static final long CONFIRM_MILLIS = 3000L;
}

