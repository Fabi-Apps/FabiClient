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

@ModuleInfo(id="falling_leaves", name="\u041f\u0430\u0434\u0430\u044e\u0449\u0438\u0435 \u043b\u0438\u0441\u0442\u044c\u044f", description="\u041b\u0438\u0441\u0442\u044c\u044f \u0441\u043b\u0435\u0442\u0430\u044e\u0442 \u0441 \u0434\u0435\u0440\u0435\u0432\u044c\u0435\u0432, \u043b\u043e\u0436\u0430\u0442\u0441\u044f \u043d\u0430 \u0437\u0435\u043c\u043b\u044e \u0438 \u043f\u043b\u0430\u0432\u0430\u044e\u0442 \u043f\u043e \u0432\u043e\u0434\u0435", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.world")
public final class FallingLeaves
extends Visual {
    final IntSetting density = this.slider("density", "\u041f\u043b\u043e\u0442\u043d\u043e\u0441\u0442\u044c", 10, 300, 10, 100, "%");
    final IntSetting wind = this.slider("wind", "\u0412\u0435\u0442\u0435\u0440", 0, 100, 10, 50, "%");
    final BoolSetting biomeColor = this.bool("biomeColor", "\u0426\u0432\u0435\u0442 \u043f\u043e \u0431\u0438\u043e\u043c\u0443", true);
}

