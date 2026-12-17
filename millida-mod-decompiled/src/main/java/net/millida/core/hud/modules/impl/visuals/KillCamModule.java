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

@ModuleInfo(id="killcam", name="\u041a\u0438\u043b\u043b\u043a\u0430\u043c", description="\u0421\u0430\u043c \u0441\u043e\u0445\u0440\u0430\u043d\u044f\u0435\u0442 \u043a\u043b\u0438\u043f \u0432\u043e\u043a\u0440\u0443\u0433 \u0432\u0430\u0448\u0435\u0433\u043e \u0443\u0431\u0438\u0439\u0441\u0442\u0432\u0430 \u0438\u043b\u0438 \u0441\u043c\u0435\u0440\u0442\u0438 \u0438\u0437 \u0437\u0430\u043f\u0438\u0441\u0438 \u043f\u043e\u0432\u0442\u043e\u0440\u0430; \u0437\u0430\u043f\u0438\u0441\u044c \u043f\u043e\u0432\u0442\u043e\u0440\u0430 \u0434\u043e\u043b\u0436\u043d\u0430 \u0431\u044b\u0442\u044c \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u0430", category=HudCategory.CAMERA, group=HudGroup.VISUALS, capability="visual.killcam")
public final class KillCamModule
extends Visual {
    final IntSetting before = this.slider("before", "\u0421\u0435\u043a\u0443\u043d\u0434 \u0434\u043e", 3, 10, 1, 5, " \u0441");
    final IntSetting after = this.slider("after", "\u0421\u0435\u043a\u0443\u043d\u0434 \u043f\u043e\u0441\u043b\u0435", 3, 10, 1, 5, " \u0441");
    final BoolSetting kills = this.bool("kills", "\u041c\u043e\u0438 \u0443\u0431\u0438\u0439\u0441\u0442\u0432\u0430", true);
    final BoolSetting playersOnly = this.bool("playersOnly", "\u0422\u043e\u043b\u044c\u043a\u043e \u0438\u0433\u0440\u043e\u043a\u0438", true);
    final BoolSetting deaths = this.bool("deaths", "\u041c\u043e\u044f \u0441\u043c\u0435\u0440\u0442\u044c", true);
}

