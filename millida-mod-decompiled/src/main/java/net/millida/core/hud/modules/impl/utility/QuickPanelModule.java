package net.millida.core.hud.modules.impl.utility;

import java.util.concurrent.Callable;
import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.hud.view.PhraseWheel;

@ModuleInfo(
   id = "quick_panel",
   name = "Быстрая панель",
   description = "Держи клавишу — избранные модули кругом, отпусти на нужном",
   category = HudCategory.INFO,
   group = HudGroup.UTILITIES,
   enabled = true
)
public final class QuickPanelModule extends HudModule {
   final KeySetting key = this.key("key", "Панель, держать", KeyBinding.of("glfw", 66));

   public QuickPanelModule() {
      this.key.visibleWhen(new Callable<Boolean>() {
         public Boolean call() {
            return PhraseWheel.available();
         }
      });
   }

   @Override
   public void keyPressed(String optionId) {
      if ("key".equals(optionId)) {
         PhraseWheel.shared().pressQuick(System.currentTimeMillis());
      }
   }

   @Override
   public void keyUp(String optionId) {
      if ("key".equals(optionId)) {
         PhraseWheel.shared().release();
      }
   }

   @Subscribe
   void tick(TickEvent event) {
      PhraseWheel.shared().tick(event.game.inWorld && !event.game.screenOpen, event.now);
   }
}
