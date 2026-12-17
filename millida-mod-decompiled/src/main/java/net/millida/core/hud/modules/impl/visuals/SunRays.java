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

@ModuleInfo(id="sun_rays", name="\u041b\u0443\u0447\u0438 \u0441\u043e\u043b\u043d\u0446\u0430", description="\u041b\u0443\u0447\u0438 \u0441\u043a\u0432\u043e\u0437\u044c \u043b\u0438\u0441\u0442\u0432\u0443 \u0438 \u043e\u0431\u043b\u0430\u043a\u0430 \u043e\u0442 \u0441\u043e\u043b\u043d\u0446\u0430 \u0438 \u043b\u0443\u043d\u044b, \u043c\u044f\u0433\u043a\u0438\u0439 \u043e\u0440\u0435\u043e\u043b \u0443 \u0441\u043e\u043b\u043d\u0446\u0430. \u0421 \u0448\u0435\u0439\u0434\u0435\u0440\u043f\u0430\u043a\u043e\u043c \u0432\u044b\u043a\u043b\u044e\u0447\u0430\u044e\u0442\u0441\u044f", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.sun_rays")
public final class SunRays
extends Visual {
    final IntSetting strength = this.slider("strength", "\u0421\u0438\u043b\u0430 \u043b\u0443\u0447\u0435\u0439", 10, 100, 10, 50, "%");
    final BoolSetting halo = this.bool("halo", "\u041e\u0440\u0435\u043e\u043b \u0441\u043e\u043b\u043d\u0446\u0430", true);
    final BoolSetting moon = this.bool("moon", "\u041b\u0443\u0447\u0438 \u043b\u0443\u043d\u044b", true);
}

