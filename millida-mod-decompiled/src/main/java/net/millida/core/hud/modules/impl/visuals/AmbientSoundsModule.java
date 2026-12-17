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

@ModuleInfo(id="ambient_sounds", name="\u0417\u0432\u0443\u043a\u0438 \u043f\u0440\u0438\u0440\u043e\u0434\u044b", description="\u0422\u0438\u0445\u0438\u0435 \u0432\u0435\u0442\u0435\u0440, \u043f\u0442\u0438\u0446\u044b, \u0441\u0432\u0435\u0440\u0447\u043a\u0438 \u043d\u043e\u0447\u044c\u044e \u0438 \u043a\u0430\u043f\u043b\u0438 \u0432 \u043f\u0435\u0449\u0435\u0440\u0430\u0445; \u043f\u043e \u0431\u0438\u043e\u043c\u0443, \u0432\u0440\u0435\u043c\u0435\u043d\u0438 \u0438 \u0432\u044b\u0441\u043e\u0442\u0435, \u0437\u0432\u0443\u043a\u0438 \u0441\u0430\u043c\u043e\u0439 \u0438\u0433\u0440\u044b", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.ambient_sounds")
public final class AmbientSoundsModule
extends Visual {
    final IntSetting volume = this.slider("volume", "\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c", 5, 100, 5, 40, "%");
    final IntSetting rate = this.slider("rate", "\u041a\u0430\u043a \u0447\u0430\u0441\u0442\u043e", 50, 200, 10, 100, "%");
    final BoolSetting wind = this.bool("wind", "\u0412\u0435\u0442\u0435\u0440", true);
    final BoolSetting birds = this.bool("birds", "\u041f\u0442\u0438\u0446\u044b \u0434\u043d\u0451\u043c", true);
    final BoolSetting crickets = this.bool("crickets", "\u0421\u0432\u0435\u0440\u0447\u043a\u0438 \u043d\u043e\u0447\u044c\u044e", true);
    final BoolSetting drips = this.bool("drips", "\u041a\u0430\u043f\u043b\u0438 \u0432 \u043f\u0435\u0449\u0435\u0440\u0430\u0445", true);
}

