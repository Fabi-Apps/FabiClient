package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(
   id = "potion_slots",
   name = "Зелья на хотбаре",
   description = "Уровень и время зелья прямо на слоте хотбара",
   category = HudCategory.PVP,
   group = HudGroup.HUD,
   capability = "potion_slots"
)
public final class PotionSlots extends HudModule {
   static final int HOTBAR_HALF = 91;
   static final int SLOT_STEP = 20;
   static final int ITEM_INSET = 3;
   static final int ITEM = 16;
   static final int FROM_BOTTOM = 19;
   private static final int SHADOW = -16777216;
   private final BoolSetting level = this.bool("level", "Уровень", true);
   private final BoolSetting time = this.bool("time", "Время действия", true);
   private final IntSetting size = this.slider("size", "Размер", 50, 100, 10, 60, "%");

   @Override
   public int[] measure(HudContext context) {
      return new int[]{0, 0};
   }

   @Override
   public void draw(HudContext context, int width, int height) {
      HudSnapshot game = context.game;
      if (game != null && game.inWorld) {
         float scale = Math.max(0.3F, this.size.get(context).intValue() / 100.0F);
         int left = width / 2 - 91 + 3;
         int top = height - 19;

         for (int slot = 0; slot < game.hotbar.length; slot++) {
            HudSnapshot.Item item = game.hotbar[slot];
            HudSnapshot.Effect effect = item == null ? null : strongest(item);
            if (effect != null) {
               int x = left + slot * 20;
               String upper = this.time.get(context) ? duration(effect.duration) : null;
               String lower = this.level.get(context) ? roman(effect.amplifier + 1) : null;
               if (upper != null) {
                  label(context, upper, x, top, scale, false);
               }

               if (lower != null) {
                  label(context, lower, x, top, scale, true);
               }
            }
         }
      }
   }

   static HudSnapshot.Effect strongest(HudSnapshot.Item item) {
      HudSnapshot.Effect best = null;

      for (HudSnapshot.Effect effect : item.effects) {
         if (best == null || effect.duration > best.duration) {
            best = effect;
         }
      }

      return best;
   }

   static String duration(int ticks) {
      if (ticks <= 0) {
         return null;
      } else {
         int seconds = ticks / 20;
         if (seconds < 60) {
            return seconds + "с";
         } else {
            return seconds >= 600 ? seconds / 60 + "м" : seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
         }
      }
   }

   static String roman(int level) {
      String[] numerals = new String[]{"", "", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
      if (level < 2) {
         return null;
      } else {
         return level < numerals.length ? numerals[level] : String.valueOf(level);
      }
   }

   private static void label(HudContext context, String text, int x, int top, float scale, boolean bottom) {
      float textHeight = 8.0F * scale;
      float y = bottom ? top + 16 - textHeight + 1.0F : top - 1;
      context.canvas.push();
      context.canvas.translate(x - 1, y);
      context.canvas.scale(scale);
      context.canvas.text(text, 1, 1, -16777216);
      context.canvas.text(text, 0, 0, bottom ? -11170 : -1);
      context.canvas.pop();
   }
}
