package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.visual.photo.PhotoSession;
import net.millida.core.i18n.Lang;

@ModuleInfo(
   id = "speclook",
   name = "Свободная камера",
   description = "Камера летает отдельно от игрока, только в одиночной игре",
   category = HudCategory.CAMERA,
   group = HudGroup.VISUALS,
   capability = "freelook",
   glfwKey = 296
)
public final class Speclook extends HudModule {
   static final long HINT_MILLIS = 4000L;
   static final int HINT_BACK = -1610612736;
   private long startedAt = Long.MIN_VALUE;

   @Subscribe
   void tick(TickEvent event) {
      Hud hud = HudHooks.hud();
      ModuleState state = hud == null ? null : hud.state(this.id());
      if (state != null && !HudHooks.active("photo_mode")) {
         boolean wasOn = PhotoSession.orbiting();
         if (!PhotoSession.tickFree(hud, state, event.game, event.now)) {
            this.startedAt = Long.MIN_VALUE;
            if (event.game.inWorld && event.game.server != null) {
               hud.feed().post(57534, ModuleText.name(this), Lang.tr("hud.speclook.solo"), false);
            }
         } else {
            if (!wasOn) {
               this.startedAt = event.now;
            }
         }
      }
   }

   @Override
   public void draw(HudContext context, int width, int height) {
      if (!context.preview && this.startedAt != Long.MIN_VALUE && context.now - this.startedAt <= 4000L) {
         String text = Lang.tr("hud.speclook.hint");
         int w = context.width(text) + 12;
         int x = (width - w) / 2;
         int y = height - 60;
         context.canvas.fill(x, y, x + w, y + 14, -1610612736);
         context.text(text, x + 6, y + 3, -1);
      }
   }
}
