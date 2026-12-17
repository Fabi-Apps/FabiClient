/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="cave_dust", name="\u041f\u044b\u043b\u044c \u0432 \u043f\u0435\u0449\u0435\u0440\u0430\u0445", description="\u041f\u044b\u043b\u0438\u043d\u043a\u0438 \u0432 \u0442\u0451\u043c\u043d\u044b\u0445 \u043f\u0435\u0449\u0435\u0440\u0430\u0445: \u0447\u0435\u043c \u0433\u043b\u0443\u0431\u0436\u0435, \u0442\u0435\u043c \u0431\u043e\u043b\u044c\u0448\u0435", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.world")
public final class CaveDust
extends Visual {
    final IntSetting density = this.slider("density", "\u041f\u043b\u043e\u0442\u043d\u043e\u0441\u0442\u044c", 10, 300, 10, 100, "%");
    final BoolSetting embers = this.bool("embers", "\u0418\u0441\u043a\u0440\u044b \u0443 \u043b\u0430\u0432\u044b", true);
}

