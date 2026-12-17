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

@ModuleInfo(id="footprints", name="\u0421\u043b\u0435\u0434\u044b", description="\u041a\u0432\u0430\u0434\u0440\u0430\u0442\u043d\u044b\u0435 \u043e\u0442\u043f\u0435\u0447\u0430\u0442\u043a\u0438 \u043d\u043e\u0433 \u043d\u0430 \u0441\u043d\u0435\u0433\u0443, \u043f\u0435\u0441\u043a\u0435, \u0433\u0440\u044f\u0437\u0438, \u0442\u0440\u0430\u0432\u0435 \u0438 \u043f\u0435\u0441\u043a\u0435 \u0434\u0443\u0448, \u043c\u0435\u0434\u043b\u0435\u043d\u043d\u043e \u0442\u0430\u044e\u0442", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.prints")
public final class Footprints
extends Visual {
    final BoolSetting others = this.bool("others", "\u0421\u043b\u0435\u0434\u044b \u0434\u0440\u0443\u0433\u0438\u0445 \u0438\u0433\u0440\u043e\u043a\u043e\u0432", true);
    final BoolSetting grass = this.bool("grass", "\u041d\u0430 \u0442\u0440\u0430\u0432\u0435, \u0442\u0440\u043e\u043f\u0438\u043d\u043a\u0430\u0445 \u0438 \u0433\u0440\u0430\u0432\u0438\u0438", true);
    final IntSetting life = this.slider("life", "\u0412\u0440\u0435\u043c\u044f \u0436\u0438\u0437\u043d\u0438", 5, 60, 5, 20, " \u0441");
    final IntSetting depth = this.slider("depth", "\u0413\u043b\u0443\u0431\u0438\u043d\u0430", 10, 100, 10, 60, "%");
}

