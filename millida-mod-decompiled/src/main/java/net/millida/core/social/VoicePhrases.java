package net.millida.core.social;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.millida.core.duo.DuoHooks;
import net.millida.core.duo.DuoService;
import net.millida.core.hud.HudHooks;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.PhraseSounds;

public final class VoicePhrases {
   public static final String HEAR = "wheelHear";
   public static final String VOLUME = "wheelVolume";
   public static final double HEARD_BLOCKS = 24.0;
   static final long SENDER_GAP_MILLIS = 1500L;
   static final int MAX_SENDERS = 64;
   public static final String[] IDS = new String[]{"no", "careful", "thanks", "follow", "hello", "yes"};
   static final String[] RU = new String[]{"Нет!", "Осторожно!", "Спасибо!", "За мной!", "Привет!", "Да!"};
   static final String[] EN = new String[]{"No!", "Watch out!", "Thanks!", "Follow me!", "Hello!", "Yes!"};
   private static final Map<String, Long> SPOKE = new HashMap<>();

   private VoicePhrases() {
   }

   public static String text(int index) {
      return Lang.or("phrase." + IDS[index], RU[index]);
   }

   public static int of(String line) {
      if (line == null) {
         return -1;
      } else {
         String said = line.trim();

         for (int i = 0; i < IDS.length; i++) {
            if (said.equalsIgnoreCase(RU[i]) || said.equalsIgnoreCase(EN[i])) {
               return i;
            }
         }

         return -1;
      }
   }

   static boolean heard(String name, String line, long now) {
      int phrase = of(line);
      if (phrase >= 0 && HudHooks.active("autotext") && HudHooks.bool("autotext", "wheelHear")) {
         DuoService service = DuoHooks.service();
         DuoService.World world = service == null ? null : service.world();
         UUID self = world == null ? null : world.self();
         double[] here = self == null ? null : world.locate(self);
         if (here != null && !name.equalsIgnoreCase(world.name(self))) {
            for (UUID player : world.around(24.0)) {
               double[] at = player != null && !player.equals(self) && name.equalsIgnoreCase(world.name(player)) ? world.locate(player) : null;
               if (at != null) {
                  if (allow(name, now)) {
                     PhraseSounds.play(phrase, volume() * fade(distance(here, at)), now);
                  }
                  break;
               }
            }

            return true;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public static void own(int phrase, long now) {
      // ChatBubbles (social) eliminado del fork: la burbuja sobre la cabeza
      // era parte del chat social; queda solo el sonido local de la frase.
      PhraseSounds.play(phrase, volume(), now);
   }

   static float volume() {
      return Math.max(0, Math.min(100, HudHooks.integer("autotext", "wheelVolume", 80))) / 100.0F;
   }

   static float fade(double distance) {
      return (float)Math.max(0.0, Math.min(1.0, 1.0 - distance / 24.0));
   }

   private static double distance(double[] a, double[] b) {
      double dx = a[0] - b[0];
      double dy = a[1] - b[1];
      double dz = a[2] - b[2];
      return Math.sqrt(dx * dx + dy * dy + dz * dz);
   }

   static synchronized boolean allow(String name, long now) {
      String key = name.toLowerCase(Locale.ROOT);
      Long last = SPOKE.get(key);
      if (last != null && now - last < 1500L && now >= last) {
         return false;
      } else {
         if (SPOKE.size() >= 64) {
            SPOKE.clear();
         }

         SPOKE.put(key, now);
         return true;
      }
   }
}
