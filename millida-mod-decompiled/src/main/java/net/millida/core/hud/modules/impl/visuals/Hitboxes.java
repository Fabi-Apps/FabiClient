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

@ModuleInfo(id="hitboxes", name="\u0425\u0438\u0442\u0431\u043e\u043a\u0441\u044b", description="\u0420\u0430\u043c\u043a\u0438 \u0445\u0438\u0442\u0431\u043e\u043a\u0441\u043e\u0432 \u0441\u0443\u0449\u043d\u043e\u0441\u0442\u0435\u0439 \u0441\u0432\u043e\u0435\u0433\u043e \u0446\u0432\u0435\u0442\u0430", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.marks")
public final class Hitboxes
extends Visual {
    final BoolSetting players = this.bool("players", "\u0418\u0433\u0440\u043e\u043a\u0438", true);
    final BoolSetting mobs = this.bool("mobs", "\u041c\u043e\u0431\u044b", true);
    final BoolSetting items = this.bool("items", "\u041f\u0440\u0435\u0434\u043c\u0435\u0442\u044b", false);
    final BoolSetting projectiles = this.bool("projectiles", "\u0421\u043d\u0430\u0440\u044f\u0434\u044b", false);
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -1);
    final IntSetting width = this.slider("width", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430", 1, 5, 1, 2, "px");
}

