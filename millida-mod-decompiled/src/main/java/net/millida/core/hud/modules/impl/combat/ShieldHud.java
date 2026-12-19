package net.millida.core.hud.modules.impl.combat;

import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.fight.ShieldWatch;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(
   id = "shield_hud",
   name = "Щит",
   description = "Поднят ли ваш щит и сколько ждать после топора",
   category = HudCategory.PVP,
   group = HudGroup.HUD,
   capability = "item_cooldowns",
   at = {Anchor.CENTER},
   x = 40,
   y = 70
)
public final class ShieldHud extends HudModule {
   static final String SHIELD = "shield";
   static final String BLOCK = "BLOCK";
   static final String STACK = "minecraft:shield";
   static final int UP = -10566067;
   static final int DOWN = -41378;
   final BoolSetting header = this.bool("header", "Заголовок", false);
   private final BoolSetting target = this.bool("target", "Щит цели", true);
   private final BoolSetting hideEmpty = this.bool("hideEmpty", "Скрывать без щита", true);

   @Subscribe
   void tick(TickEvent event) {
      HudSnapshot.Target shown = event.game.target;
      if (shown != null && shown.id >= 0 && shown.visible) {
         ShieldWatch.client().observe(shown.id, "BLOCK".equals(shown.useKind), event.now);
      }

      ShieldWatch.client().forget(event.now);
   }

   static HudSnapshot.Cooldown cooldown(HudSnapshot game) {
      for (HudSnapshot.Cooldown cooldown : game.cooldowns) {
         if ("shield".equals(cooldown.id)) {
            return cooldown;
         }
      }

      return null;
   }

   static boolean holding(HudSnapshot game) {
      return game.offHand != null && "shield".equals(game.offHand.id) || game.mainHand != null && "shield".equals(game.mainHand.id);
   }

   private boolean ownRow(HudContext context) {
      return context.preview || holding(context.game) || cooldown(context.game) != null || !this.hideEmpty.get(context);
   }

   private HudSnapshot.Target targetShown(HudContext context) {
      if (this.target.get(context) && (!context.preview || context.game.inWorld)) {
         HudSnapshot.Target shown = context.game.target;
         if (shown != null && shown.visible && shown.player && shown.id >= 0) {
            boolean raised = "BLOCK".equals(shown.useKind);
            int state = ShieldWatch.client().state(shown.id, context.now);
            return !raised && state == 0 ? null : shown;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private boolean previewTarget(HudContext context) {
      return context.preview && !context.game.inWorld && this.target.get(context);
   }

   private String ownValue(HudContext context) {
      if (context.preview && !context.game.inWorld) {
         return Plates.seconds(2400L);
      } else {
         HudSnapshot.Cooldown cooldown = cooldown(context.game);
         if (cooldown != null) {
            long left = context.hud.feed().remaining(cooldown, context.now);
            return left >= 0L ? Plates.seconds(left) : Math.round(cooldown.fraction * 100.0F) + "%";
         } else {
            return "BLOCK".equals(context.game.useKind) ? Lang.tr("hud.shield.up") : Lang.tr("hud.shield.ready");
         }
      }
   }

   private int ownColor(HudContext context) {
      if ((!context.preview || context.game.inWorld) && cooldown(context.game) == null) {
         return "BLOCK".equals(context.game.useKind) ? -10566067 : Plates.muted(context);
      } else {
         return -41378;
      }
   }

   private String targetValue(HudContext context, HudSnapshot.Target shown) {
      if (shown == null) {
         return Lang.tr("hud.shield.up");
      } else {
         return ShieldWatch.client().state(shown.id, context.now) == 2
            ? "~" + Plates.seconds(ShieldWatch.client().remaining(shown.id, context.now))
            : Lang.tr("hud.shield.up");
      }
   }

   private int targetColor(HudContext context, HudSnapshot.Target shown) {
      return shown != null && ShieldWatch.client().state(shown.id, context.now) == 2 ? -41378 : -10566067;
   }

   private String targetName(HudContext context, HudSnapshot.Target shown) {
      return shown == null ? "Notch" : shown.name;
   }

   @Override
   public boolean visible(HudContext context) {
      return this.ownRow(context) || this.targetShown(context) != null;
   }

   @Override
   public int[] measure(HudContext context) {
      int names = 0;
      int values = context.width(Lang.tr("hud.seconds_short", "0,0"));
      int rows = 0;
      if (this.ownRow(context)) {
         names = context.width(Lang.tr("hud.shield.own"));
         values = Math.max(values, context.width(this.ownValue(context)));
         rows++;
      }

      HudSnapshot.Target shown = this.targetShown(context);
      if (shown != null || this.previewTarget(context)) {
         names = Math.max(names, context.width(this.targetName(context, shown)));
         values = Math.max(values, context.width(this.targetValue(context, shown)));
         rows++;
      }

      int content = 13 + names + 8 + values;
      return new int[]{Plates.width(context, Lang.tr("hud.shield.title"), content), Plates.top(context) + Math.max(1, rows) * 12 + 5 - 2};
   }

   @Override
   public void draw(HudContext context, int width, int height) {
      Plates.plate(context, width, height, 57692, Lang.tr("hud.shield.title"));
      Object shield = context.canvas.itemStack("minecraft:shield");
      int y = Plates.top(context);
      if (this.ownRow(context)) {
         Plates.item(context, shield, "S", 5, y + 1, 9);
         context.text(Lang.tr("hud.shield.own"), 18, Plates.textY(y), Plates.muted(context));
         Plates.right(context, this.ownValue(context), width, y, this.ownColor(context));
         y += 12;
      }

      HudSnapshot.Target shown = this.targetShown(context);
      if (shown != null || this.previewTarget(context)) {
         Plates.item(context, shield, "S", 5, y + 1, 9);
         context.text(this.targetName(context, shown), 18, Plates.textY(y), Plates.muted(context));
         Plates.right(context, this.targetValue(context, shown), width, y, this.targetColor(context, shown));
      }
   }
}
