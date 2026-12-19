package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(
   id = "shield_status",
   name = "Цвет щитов",
   description = "Поднятый щит зелёный, сбитый топором красный: свой и у соперника",
   category = HudCategory.VISUAL,
   group = HudGroup.VISUALS,
   capability = "visual.shield_tint"
)
public final class ShieldStatus extends Visual {
   final BoolSetting own = this.bool("own", "Свой щит", true);
   final BoolSetting others = this.bool("others", "Щиты других", true);
   final ColorSetting ready = this.tint("ready", "Поднят", -10566067);
   final ColorSetting broken = this.tint("broken", "Сбит", -41378);
   final BoolSetting smooth = this.bool("smooth", "Плавная смена цвета", true);
   final IntSetting strength = this.slider("strength", "Насыщенность", 20, 100, 10, 60, "%");
}
