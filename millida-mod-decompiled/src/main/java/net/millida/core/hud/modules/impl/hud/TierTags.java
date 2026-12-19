package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;

@ModuleInfo(
   id = "tier_tags",
   name = "Тир у ника",
   description = "PvP-тир игрока из MCTiers в табе и над головой",
   category = HudCategory.PVP,
   group = HudGroup.HUD,
   capability = "tier_tags"
)
public final class TierTags extends HudModule {
   final ChoiceSetting mode = this.choice(
      "mode",
      "Режим",
      "best",
      new String[]{
         "best",
         "Лучший",
         "vanilla",
         "Vanilla",
         "sword",
         "Sword",
         "pot",
         "Pot",
         "nethop",
         "NethPot",
         "smp",
         "SMP",
         "axe",
         "Axe",
         "uhc",
         "UHC",
         "mace",
         "Mace",
         "spear",
         "Spear"
      }
   );
   final BoolSetting retired = this.bool("retired", "Тиры, из которых игрок ушёл", false);
}
