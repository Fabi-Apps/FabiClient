package net.millida.core.hud.modules.impl.chat;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.play.GameEnd;
import net.millida.core.hud.play.QuickPhrases;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.hud.setting.TextSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(
   id = "gg_key",
   name = "GG по клавише",
   description = "После игры подсказка и «gg» в чат одним нажатием",
   category = HudCategory.CHAT,
   group = HudGroup.UTILITIES,
   capability = "autotext"
)
public final class GgKey extends HudModule {
   public static final String SEND = "send";
   public static final String PHRASE = "phrase";
   static final long COOLDOWN_MILLIS = 10000L;
   final KeySetting send = this.key("send", "Клавиша", KeyBinding.of("glfw", 74));
   final TextSetting phrase = this.text("phrase", "Фраза", 32);
   final IntSetting window = this.slider("window", "Сколько ждать нажатия", 3, 15, 1, 8, " с");
   final BoolSetting hint = this.bool("hint", "Подсказка на экране", true);
   private static volatile long armedAt;
   private static volatile long sentAt;

   public static void chat(String line, long now) {
      if (HudHooks.active("gg_key") && GameEnd.ended(line)) {
         if (now - armedAt >= 10000L && now - sentAt >= 10000L) {
            armedAt = now;
         }
      }
   }

   static boolean armed(long now, long windowMillis) {
      return armedAt > 0L && now - armedAt <= windowMillis && sentAt < armedAt;
   }

   static void reset() {
      armedAt = 0L;
      sentAt = 0L;
   }

   @Override
   public void keyPressed(String optionId) {
      long now = System.currentTimeMillis();
      if ("send".equals(optionId) && armed(now, this.window.value() * 1000L)) {
         String words = this.phrase.get() != null && !this.phrase.get().trim().isEmpty() ? this.phrase.get().trim() : "gg";
         if (QuickPhrases.client().press(words, now, 1000L)) {
            sentAt = now;
         }
      }
   }

   @Override
   public void draw(HudContext context, int screenWidth, int screenHeight) {
      if (!context.preview && this.hint.get(context) && armed(context.now, this.window.get(context).intValue() * 1000L)) {
         String key = context.hud.keyName(this.send.get(context));
         String words = this.phrase.get(context) != null && !this.phrase.get(context).trim().isEmpty() ? this.phrase.get(context).trim() : "gg";
         String text = Lang.tr("hud.gg_key.hint", key == null ? "J" : key, words);
         int width = context.width(text) + 12;
         int x = (screenWidth - width) / 2;
         int y = screenHeight / 4;
         context.canvas.fill(x, y, x + width, y + 14, -1610612736);
         context.text(text, x + 6, y + 3, -1);
      }
   }
}
