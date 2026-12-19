package net.millida.core.hud.modules.impl.combat;

import java.util.Locale;
import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.fight.CrystalRate;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(
   id = "crystal_rate",
   name = "Кристаллы в секунду",
   description = "Сколько кристаллов Энда ставят и взрывают вокруг вас за секунду",
   category = HudCategory.PVP,
   group = HudGroup.HUD,
   capability = "crystal.scan",
   at = {Anchor.TOP_LEFT},
   x = 2,
   y = 120
)
public final class CrystalRateModule extends HudModule {
   public static final String BOTH = "both";
   public static final String PLACED = "placed";
   public static final String BROKEN = "broken";
   static final String TITLE = "hud.crystal_rate.title";
   static final String CRYSTAL = "minecraft:end_crystal";
   final BoolSetting header = this.bool("header", "Заголовок", false);
   private final IntSetting radius = this.slider("radius", "Радиус", 4, 16, 1, 8, " бл.");
   private final IntSetting window = this.slider("window", "Считать за", 1, 5, 1, 1, " с");
   private final ChoiceSetting show = this.choice("show", "Показывать", "both", new String[]{"both", "Оба числа", "placed", "Поставлено", "broken", "Взорвано"});

   @Subscribe
   void tick(TickEvent event) {
      CrystalRate.client().radius(this.radius.get().intValue());
      if (!event.game.inWorld) {
         CrystalRate.client().reset();
      }
   }

   float placed(HudContext context) {
      return context.preview && !context.game.inWorld ? 4.0F : CrystalRate.client().placedPerSecond(context.now, this.window.get(context).intValue() * 1000L);
   }

   float broken(HudContext context) {
      return context.preview && !context.game.inWorld ? 3.5F : CrystalRate.client().brokenPerSecond(context.now, this.window.get(context).intValue() * 1000L);
   }

   static String rate(float perSecond) {
      float tenths = Math.round(perSecond * 10.0F) / 10.0F;
      String text = tenths == Math.round(tenths) ? String.valueOf(Math.round(tenths)) : String.format(Locale.ROOT, "%.1f", tenths).replace('.', ',');
      return Lang.tr("hud.crystal_rate.per_second", text);
   }

   private String line(HudContext context) {
      String which = this.show.get(context);
      if ("placed".equals(which)) {
         return Lang.tr("hud.crystal_rate.placed", rate(this.placed(context)));
      } else {
         return "broken".equals(which)
            ? Lang.tr("hud.crystal_rate.broken", rate(this.broken(context)))
            : Lang.tr("hud.crystal_rate.placed", rate(this.placed(context))) + "  " + Lang.tr("hud.crystal_rate.broken", rate(this.broken(context)));
      }
   }

   @Override
   public int[] measure(HudContext context) {
      int content = 13 + context.width(this.line(context));
      return new int[]{Plates.width(context, Lang.tr("hud.crystal_rate.title"), content), Plates.top(context) + 12 + 5 - 2};
   }

   @Override
   public void draw(HudContext context, int width, int height) {
      Plates.plate(context, width, height, 57780, Lang.tr("hud.crystal_rate.title"));
      int y = Plates.top(context);
      Plates.item(context, context.canvas.itemStack("minecraft:end_crystal"), "C", 5, y + 1, 9);
      context.text(this.line(context), 18, Plates.textY(y));
   }
}
