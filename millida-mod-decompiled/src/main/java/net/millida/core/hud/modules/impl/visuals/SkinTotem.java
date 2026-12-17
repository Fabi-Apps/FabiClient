/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.ChoiceSetting;

@ModuleInfo(id="skin_totem", name="\u0422\u043e\u0442\u0435\u043c \u0441\u043e \u0441\u043a\u0438\u043d\u043e\u043c", description="\u0422\u043e\u0442\u0435\u043c \u0431\u0435\u0441\u0441\u043c\u0435\u0440\u0442\u0438\u044f \u0432\u044b\u0433\u043b\u044f\u0434\u0438\u0442 \u043a\u0430\u043a \u0442\u0432\u043e\u0439 \u0441\u043a\u0438\u043d", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.skin_totem")
public final class SkinTotem
extends Visual {
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434", "flat", "flat", "2D", "solid", "3D");
}

