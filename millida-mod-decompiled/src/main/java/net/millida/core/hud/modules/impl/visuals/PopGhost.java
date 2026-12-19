package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(
   id = "pop_ghost",
   name = "Призрак тотема",
   description = "На месте попа тотема остаётся прозрачная копия игрока и тает за секунду",
   category = HudCategory.VISUAL,
   group = HudGroup.VISUALS,
   capability = "visual.pop_ghost"
)
public final class PopGhost extends Visual {
   final ColorSetting color = this.tint("color", "Цвет", -10566401);
   final IntSetting opacity = this.slider("opacity", "Видимость", 10, 90, 5, 50, "%");
   final IntSetting duration = this.slider("duration", "Длительность", 400, 2000, 100, 1000, " мс");
   final BoolSetting disperse = this.bool("disperse", "Разлёт", false);
   final BoolSetting self = this.bool("self", "И свой", false);
}
