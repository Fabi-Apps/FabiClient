/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="better_f1", name="\u0423\u043c\u043d\u044b\u0439 F1", description="F1 \u0441\u043a\u0440\u044b\u0432\u0430\u0435\u0442 HUD, \u043d\u043e \u043e\u0441\u0442\u0430\u0432\u043b\u044f\u0435\u0442 \u0432\u044b\u0431\u0440\u0430\u043d\u043d\u043e\u0435", category=HudCategory.VISUAL, group=HudGroup.HUD, capability="better_f1")
public final class BetterF1
extends HudModule {
    final BoolSetting hud = this.bool("hud", "\u041c\u043e\u0434\u0443\u043b\u0438 FabiClient", true);
    final BoolSetting chat = this.bool("chat", "\u0427\u0430\u0442", false);
    final BoolSetting crosshair = this.bool("crosshair", "\u041f\u0440\u0438\u0446\u0435\u043b", false);

    public BetterF1() {
        this.chat.visibleWhen(HudHooks.whenProvided("better_f1.parts"));
        this.crosshair.visibleWhen(HudHooks.whenProvided("better_f1.parts"));
    }
}

