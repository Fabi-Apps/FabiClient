/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.ChoiceSetting;

@ModuleInfo(id="aspect_ratio", name="\u0421\u043e\u043e\u0442\u043d\u043e\u0448\u0435\u043d\u0438\u0435 \u0441\u0442\u043e\u0440\u043e\u043d", description="\u0420\u0430\u0441\u0442\u044f\u043d\u0443\u0442\u0430\u044f \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0430, \u043a\u0430\u043a \u043d\u0430 4:3", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.aspect")
public final class AspectRatio
extends Visual {
    final ChoiceSetting ratio = this.choice("ratio", "\u0424\u043e\u0440\u043c\u0430\u0442", "4:3", "4:3", "4:3", "5:4", "5:4", "3:2", "3:2", "16:10", "16:10", "1:1", "1:1");
}

