/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.ColorSetting;

@ModuleInfo(id="hit_color", name="\u0426\u0432\u0435\u0442 \u0443\u0434\u0430\u0440\u0430", description="\u0426\u0432\u0435\u0442 \u0432\u0441\u043f\u044b\u0448\u043a\u0438 \u043d\u0430 \u0437\u0430\u0434\u0435\u0442\u043e\u043c \u0441\u0443\u0449\u0435\u0441\u0442\u0432\u0435", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="hit_color")
public final class HitColor
extends HudModule {
    final ColorSetting color = this.color("color", "\u0426\u0432\u0435\u0442", 1291780096, 1281279565, 1281279231, 1291834462, 1287097599);
}

