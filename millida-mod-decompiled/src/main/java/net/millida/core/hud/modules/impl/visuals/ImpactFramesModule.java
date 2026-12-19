package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.cinema.Overlays;
import net.millida.core.hud.visual.impact.ImpactFrames;

@ModuleInfo(
   id = "impact_frames",
   name = "Кадры удара",
   description = "Вспышка кадра на крит булавой и копьём, слом щита, поп и убийство. Осторожно: вспышки опасны при светочувствительной эпилепсии",
   category = HudCategory.CAMERA,
   group = HudGroup.VISUALS,
   capability = "visual.cinema"
)
public final class ImpactFramesModule extends Visual {
   final ChoiceSetting look = this.choice("look", "Вид", "negative", new String[]{"negative", "Негатив", "flash", "Вспышка", "lines", "Линии"});
   final ColorSetting color = this.tint("color", "Цвет вспышки", -1);
   final IntSetting strength = this.slider("strength", "Яркость", 10, 100, 10, 60, "%");
   final IntSetting duration = this.slider("duration", "Длительность", 80, 250, 10, 140, " мс");
   final IntSetting punch = this.slider("punch", "Толчок камеры", 0, 100, 10, 40, "%");
   final BoolSetting crits = this.bool("crits", "Крит булавой и копьём", true);
   final BoolSetting shields = this.bool("shields", "Слом щита", true);
   final BoolSetting pops = this.bool("pops", "Поп тотема рядом", true);
   final BoolSetting kills = this.bool("kills", "Убийство игрока", true);

   @Override
   public void draw(HudContext context, int width, int height) {
      if (!context.preview) {
         ImpactFrames frames = ImpactFrames.client();
         String shown = this.look.get(context);
         float dark = frames.dark(context.now, shown);
         if (dark > 0.0F) {
            Overlays.fill(context.canvas, width, height, 0, dark);
         }

         float bright = frames.bright(context.now, shown);
         if (bright > 0.0F) {
            Overlays.fill(context.canvas, width, height, this.color.get(context) & 16777215, bright);
         }

         float lines = frames.lines(context.now, shown);
         if (lines > 0.0F) {
            Overlays.speedLines(context.canvas, width, height, lines, context.now);
         }
      }
   }
}
