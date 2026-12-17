/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="fireflies", name="\u0421\u0432\u0435\u0442\u043b\u044f\u0447\u043a\u0438", description="\u0421\u0432\u0435\u0442\u043b\u044f\u0447\u043a\u0438 \u043d\u0430\u0434 \u0442\u0440\u0430\u0432\u043e\u0439, \u0446\u0432\u0435\u0442\u0430\u043c\u0438 \u0438 \u043b\u0438\u0441\u0442\u0432\u043e\u0439 \u043f\u043e \u043d\u043e\u0447\u0430\u043c", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.world")
public final class Fireflies
extends Visual {
    final IntSetting density = this.slider("density", "\u041f\u043b\u043e\u0442\u043d\u043e\u0441\u0442\u044c", 10, 300, 10, 100, "%");
    final BoolSetting nightOnly = this.bool("nightOnly", "\u0422\u043e\u043b\u044c\u043a\u043e \u043d\u043e\u0447\u044c\u044e", true);
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -1507478);
}

