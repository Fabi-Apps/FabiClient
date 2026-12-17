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

@ModuleInfo(id="skin_layers_3d", name="\u041e\u0431\u044a\u0451\u043c\u043d\u044b\u0435 \u0441\u043b\u043e\u0438 \u0441\u043a\u0438\u043d\u0430", description="\u0412\u0442\u043e\u0440\u043e\u0439 \u0441\u043b\u043e\u0439 \u0441\u043a\u0438\u043d\u0430 \u0438\u0433\u0440\u043e\u043a\u043e\u0432 \u0440\u0438\u0441\u0443\u0435\u0442\u0441\u044f \u043e\u0431\u044a\u0451\u043c\u043d\u044b\u043c, \u0430 \u043d\u0435 \u043f\u043b\u043e\u0441\u043a\u0438\u043c", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="skin_layers_3d")
public final class SkinLayers3d
extends Visual {
    final IntSetting depth = this.slider("depth", "\u0413\u043b\u0443\u0431\u0438\u043d\u0430", 1, 4, 1, 1, "");
    final BoolSetting head = this.bool("head", "\u0413\u043e\u043b\u043e\u0432\u0430", true);
    final BoolSetting body = this.bool("body", "\u0422\u0435\u043b\u043e", true);
    final BoolSetting arms = this.bool("arms", "\u0420\u0443\u043a\u0438", true);
    final BoolSetting legs = this.bool("legs", "\u041d\u043e\u0433\u0438", true);
    final IntSetting distance = this.slider("distance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 4, 32, 2, 14, " \u0431\u043b.");
}

