package net.millida.core.hud.modules.impl.combat;

import java.util.concurrent.Callable;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.fight.JumpResetJudge;
import net.millida.core.hud.fight.JumpResetWatch;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(
   id = "jump_reset",
   name = "Джамп-ресет",
   description = "Прыгай в момент удара — отбросит слабее: точно, рано или поздно",
   category = HudCategory.PVP,
   group = HudGroup.HUD,
   at = {Anchor.CENTER},
   x = -120,
   y = 40
)
public final class JumpReset extends HudModule {
   static final int GOOD = -10566067;
   static final int NEAR = -16051;
   static final int BAD = -30080;
   static final float BIG = 13.0F;
   static final float SMALL = 6.5F;
   static final int BIG_LINE = 16;
   static final int SMALL_LINE = 9;
   static final int LINE_HEIGHT = 13;
   static final int LINE_WIDTH = 96;
   static final int REACH = 3;
   static final int TRAIL = 4;
   static final int HINTS = 3;
   static final long FLASH_MILLIS = 600L;
   static final long IDLE_MILLIS = 20000L;
   private static final JumpResetJudge.Result[] SAMPLE = new JumpResetJudge.Result[]{
      new JumpResetJudge.Result(2, 2),
      new JumpResetJudge.Result(1, 1),
      new JumpResetJudge.Result(0, 0),
      new JumpResetJudge.Result(0, 0),
      new JumpResetJudge.Result(0, 0)
   };
   final BoolSetting header = this.bool("header", "Заголовок", false);
   private final BoolSetting accuracy = this.bool("stats", "Точность за бой", false);
   private final BoolSetting hideIdle = this.bool("hideIdle", "Прятать вне боя", true);
   private final IntSetting hinted = this.slider("hinted", "Подсказок показано", 0, 3, 1, 0, "");

   public JumpReset() {
      this.hinted.visibleWhen(new Callable<Boolean>() {
         public Boolean call() {
            return Boolean.FALSE;
         }
      });
   }

   static int offset(JumpResetJudge.Result result) {
      int ticks = result.kind == 1 ? -result.ticks : (result.kind == 2 ? result.ticks : 0);
      return Math.max(-3, Math.min(3, ticks));
   }

   static int color(JumpResetJudge.Result result, int muted) {
      if (result == null || result.kind == 3 || result.kind == 4) {
         return muted;
      } else if (result.perfect()) {
         return -10566067;
      } else {
         return result.ticks <= 1 ? -16051 : -30080;
      }
   }

   private static boolean sample(HudContext context) {
      return context.preview && JumpResetWatch.client().hits() == 0;
   }

   private JumpResetJudge.Result[] trail(HudContext context) {
      return sample(context) ? SAMPLE : JumpResetWatch.client().recent(4);
   }

   private int streak(HudContext context) {
      return sample(context) ? 3 : JumpResetWatch.client().streak();
   }

   private boolean hint(HudContext context) {
      if (context.preview) {
         return false;
      } else {
         int shown = this.hinted.get(context);
         int hits = JumpResetWatch.client().hits();
         if (shown < 3 && hits > shown) {
            context.state.set("hinted", Math.min(3, hits));
            context.hud.save();
            shown = Math.min(3, hits);
         }

         return shown < 3;
      }
   }

   static String word(JumpResetJudge.Result last) {
      if (last == null) {
         return Lang.tr("hud.jump_reset.title");
      } else {
         switch (last.kind) {
            case 0:
               return Lang.tr("hud.jump_reset.on_time");
            case 1:
               return Lang.tr("hud.jump_reset.early");
            case 2:
               return Lang.tr("hud.jump_reset.late");
            default:
               return Lang.tr("hud.jump_reset.no_jump");
         }
      }
   }

   private JumpResetJudge.Result last(HudContext context) {
      JumpResetJudge.Result[] shown = this.trail(context);
      return shown.length == 0 ? null : shown[shown.length - 1];
   }

   private String streakLine(HudContext context) {
      return Lang.tr("hud.jump_reset.streak", this.streak(context));
   }

   private String accuracyLine(HudContext context) {
      return Lang.tr("hud.jump_reset.accuracy", sample(context) ? 60 : Math.round(JumpResetWatch.client().accuracy() * 100.0F));
   }

   private boolean showAccuracy(HudContext context) {
      return this.accuracy.get(context) && (sample(context) || JumpResetWatch.client().hits() > 0);
   }

   @Override
   public boolean visible(HudContext context) {
      if (!context.preview && this.hideIdle.get(context)) {
         long at = JumpResetWatch.client().lastAt();
         return at != Long.MIN_VALUE && context.now - at <= 20000L;
      } else {
         return true;
      }
   }

   @Override
   public int[] measure(HudContext context) {
      float content = Math.max(
         96.0F, Plates.labelWidth(context, word(this.last(context)), 13.0F, true) + 6.0F + Plates.labelWidth(context, this.streakLine(context), 6.5F, false)
      );
      int height = 29;
      if (this.showAccuracy(context)) {
         content = Math.max(content, Plates.labelWidth(context, this.accuracyLine(context), 6.5F, false));
         height += 9;
      }

      if (this.hint(context)) {
         content = Math.max(content, Plates.labelWidth(context, Lang.tr("hud.jump_reset.hint"), 6.5F, false));
         height += 9;
      }

      return new int[]{Plates.width(context, Lang.tr("hud.jump_reset.title"), (int)Math.ceil(content)), Plates.top(context) + height + 5 - 2};
   }

   @Override
   public void draw(HudContext context, int width, int height) {
      Plates.plate(context, width, height, 57780, Lang.tr("hud.jump_reset.title"));
      int muted = Plates.muted(context);
      int y = Plates.top(context);
      JumpResetJudge.Result[] shown = this.trail(context);
      JumpResetJudge.Result last = shown.length == 0 ? null : shown[shown.length - 1];
      boolean hits = shown.length > 0;
      context.theme.label(context.canvas, word(last), 5.0F, y, 13.0F, true, hits ? color(last, muted) : muted);
      if (hits) {
         String streak = this.streakLine(context);
         context.theme.label(context.canvas, streak, width - 5 - Plates.labelWidth(context, streak, 6.5F, false), y + 5.85F, 6.5F, false, muted);
      }

      y += 16;
      this.line(context, 5, y, width - 10, shown, last, muted);
      y += 13;
      if (this.showAccuracy(context)) {
         context.theme.label(context.canvas, this.accuracyLine(context), 5.0F, y, 6.5F, false, muted);
         y += 9;
      }

      if (this.hint(context)) {
         context.theme.label(context.canvas, Lang.tr("hud.jump_reset.hint"), 5.0F, y, 6.5F, false, muted);
      }
   }

   private void line(HudContext context, int left, int top, int width, JumpResetJudge.Result[] shown, JumpResetJudge.Result last, int muted) {
      int middle = top + 4;
      int centre = left + width / 2;
      float step = (width / 2.0F - 4.0F) / 3.0F;
      context.canvas.fill(left, middle, left + width, middle + 1, Plates.alpha(muted, 0.4F));
      long since = context.now - JumpResetWatch.client().lastAt();
      boolean flash = last != null && last.perfect() && (sample(context) || since >= 0L && since < 600L);
      int hitColor = flash ? -10566067 : context.style.textColor;
      context.canvas.fill(centre - 1, middle - 4, centre + 1, middle + 5, hitColor);
      if (flash) {
         context.canvas.fill(centre - 3, middle - 2, centre + 3, middle + 3, Plates.alpha(-10566067, 0.45F));
      }

      for (int i = 0; i < shown.length; i++) {
         JumpResetJudge.Result result = shown[i];
         if (result.kind != 3 && result.kind != 4 && !result.perfect()) {
            int x = Math.round(centre + offset(result) * step);
            boolean newest = i == shown.length - 1;
            int size = newest ? 2 : 1;
            context.canvas
               .fill(x - size, middle - size, x + size + 1, middle + size + 1, Plates.alpha(color(result, muted), newest ? 1.0F : 0.35F + 0.15F * i));
         }
      }

      float words = 5.5F;
      context.theme.label(context.canvas, Lang.tr("hud.jump_reset.early_end"), left, middle + 2, words, false, muted);
      String late = Lang.tr("hud.jump_reset.late_end");
      context.theme.label(context.canvas, late, left + width - Plates.labelWidth(context, late, words, false), middle + 2, words, false, muted);
   }
}
