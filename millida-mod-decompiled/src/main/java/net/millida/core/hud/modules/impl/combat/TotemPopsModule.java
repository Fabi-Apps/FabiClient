package net.millida.core.hud.modules.impl.combat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.fight.TotemPops;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(
   id = "totem_pops",
   name = "Попы тотемов",
   description = "Сколько тотемов потратили вы и соперники: число у ника и короткий лог",
   category = HudCategory.PVP,
   group = HudGroup.HUD,
   capability = "entity.events",
   at = {Anchor.TOP_RIGHT},
   x = -4,
   y = 180
)
public final class TotemPopsModule extends HudModule {
   static final String TITLE = "hud.totem_pops.title";
   static final String TOTEM = "minecraft:totem_of_undying";
   final BoolSetting header = this.bool("header", "Заголовок", true);
   private final IntSetting reset = this.slider("reset", "Сброс без попов через", 10, 300, 10, 60, " с");
   private final BoolSetting self = this.bool("self", "Свои тотемы", true);
   private final BoolSetting nametag = this.bool("nametag", "Число у ника", true);
   private final BoolSetting log = this.bool("log", "Лог попов", true);
   private final IntSetting rows = this.slider("rows", "Строк", 1, 8, 1, 4, "");
   private final IntSetting seconds = this.slider("seconds", "Сколько держать", 3, 30, 1, 10, " с");
   private final BoolSetting deaths = this.bool("deaths", "Смерти в логе", true);

   public TotemPopsModule() {
      this.rows.visibleWhen(this.shown());
      this.seconds.visibleWhen(this.shown());
      this.deaths.visibleWhen(this.shown());
   }

   private Callable<Boolean> shown() {
      return new Callable<Boolean>() {
         public Boolean call() {
            return TotemPopsModule.this.log.get();
         }
      };
   }

   @Subscribe
   void tick(TickEvent event) {
      TotemPops.client().configure(this.reset.get().intValue() * 1000L, this.self.get());
   }

   List<TotemPops.Entry> entries(HudContext context) {
      if (context.preview && !context.game.inWorld) {
         List<TotemPops.Entry> sample = new ArrayList<>();
         sample.add(TotemPops.sample("Notch", false, 3, false, context.now - 400L));
         sample.add(TotemPops.sample("Steve", true, 1, false, context.now - 1800L));
         sample.add(TotemPops.sample("Alex", false, 4, true, context.now - 5200L));
         return trim(sample, this.rows.get(context), this.deaths.get(context));
      } else {
         return trim(TotemPops.client().recent(context.now, this.seconds.get(context).intValue() * 1000L, 12), this.rows.get(context), this.deaths.get(context));
      }
   }

   private static List<TotemPops.Entry> trim(List<TotemPops.Entry> all, int rows, boolean deaths) {
      List<TotemPops.Entry> out = new ArrayList<>();

      for (TotemPops.Entry entry : all) {
         if (out.size() >= rows) {
            break;
         }

         if (deaths || !entry.death) {
            out.add(entry);
         }
      }

      return out;
   }

   static String who(TotemPops.Entry entry) {
      return entry.self ? Lang.tr("hud.kill_feed.you") : entry.name;
   }

   static String value(TotemPops.Entry entry) {
      return entry.death ? Lang.tr("hud.totem_pops.died", String.valueOf(entry.count)) : "-" + entry.count;
   }

   @Override
   public boolean visible(HudContext context) {
      return this.log.get(context) && !this.entries(context).isEmpty();
   }

   @Override
   public int[] measure(HudContext context) {
      List<TotemPops.Entry> list = this.entries(context);
      int names = 0;
      int values = context.width("-0");

      for (TotemPops.Entry entry : list) {
         names = Math.max(names, context.width(who(entry)));
         values = Math.max(values, context.width(value(entry)));
      }

      int content = 13 + names + 8 + values;
      return new int[]{Plates.width(context, Lang.tr("hud.totem_pops.title"), content), Plates.top(context) + Math.max(1, list.size()) * 12 + 5 - 2};
   }

   @Override
   public void draw(HudContext context, int width, int height) {
      Plates.plate(context, width, height, 57589, Lang.tr("hud.totem_pops.title"));
      Object totem = context.canvas.itemStack("minecraft:totem_of_undying");
      int y = Plates.top(context);

      for (TotemPops.Entry entry : this.entries(context)) {
         Plates.item(context, totem, "T", 5, y + 1, 9);
         int color = Plates.muted(context);
         context.text(who(entry), 18, Plates.textY(y), color);
         int tone = entry.death ? -38050 : -11170;
         Plates.right(context, value(entry), width, y, tone);
         y += 12;
      }
   }
}
