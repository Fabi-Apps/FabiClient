package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(
   id = "liquid_glass",
   name = "Жидкое стекло",
   description = "Размытое стекло под плашками HUD",
   category = HudCategory.VISUAL,
   group = HudGroup.VISUALS,
   capability = "visual.glass",
   enabled = true
)
public final class LiquidGlass extends Visual {
   final IntSetting blur = this.slider("blur", "Размытие", 2, 24, 1, 10, "");
   final IntSetting tint = this.slider("tint", "Плотность плашки", 0, 90, 5, 70, "%");
   final BoolSetting refraction = this.bool("refraction", "Преломление у края", true);
   final BoolSetting highlight = this.bool("highlight", "Блик по краю", true);
}
