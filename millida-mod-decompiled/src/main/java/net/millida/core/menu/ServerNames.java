package net.millida.core.menu;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

final class ServerNames {
   private static final Map<Integer, String> SIGNS = new HashMap<>();

   private ServerNames() {
   }

   private static void sign(String to, int... from) {
      for (int each : from) {
         SIGNS.put(each, to);
      }
   }

   static String clean(String name) {
      if (name != null && !name.isEmpty()) {
         StringBuilder out = new StringBuilder(name.length());
         int i = 0;

         while (i < name.length()) {
            int cp = name.codePointAt(i);
            i += Character.charCount(cp);
            String sign = SIGNS.get(cp);
            if (sign != null) {
               out.append(sign);
            } else if (!dropped(cp)) {
               out.appendCodePoint(cp);
            }
         }

         return out.toString().replaceAll("\\s+", " ").trim();
      } else {
         return "";
      }
   }

   static boolean dropped(int cp) {
      if (Character.isISOControl(cp)) {
         return true;
      } else if (cp >= 65024 && cp <= 65039) {
         return true;
      } else if ((cp < 8203 || cp > 8207) && (cp < 8232 || cp > 8238) && (cp < 8288 || cp > 8303)) {
         if (cp == 8419 || cp == 65279 || cp == 65532 || cp == 65533) {
            return true;
         } else {
            return cp >= 917504 && cp <= 917631 ? true : Character.isSupplementaryCodePoint(cp);
         }
      } else {
         return true;
      }
   }

   static String letter(String name) {
      String clean = clean(name);
      int i = 0;

      while (i < clean.length()) {
         int cp = clean.codePointAt(i);
         if (Character.isLetterOrDigit(cp)) {
            return new String(Character.toChars(cp)).toUpperCase(Locale.ROOT);
         }

         i += Character.charCount(cp);
      }

      return "?";
   }

   static {
      sign("⚑", 127988, 128681, 127987, 127937);
      sign("⚔", 128481, 129338, 128298);
      sign("★", 127775, 11088, 127776);
      sign("✦", 10024, 128171);
      sign("❤", 128150, 128151, 128155, 128154, 128153, 128156, 128420, 129293, 129505);
      sign("◆", 128142, 128311, 128310, 128313, 128312);
      sign("■", 129001, 128997, 128998, 128999, 129000, 129002, 129003, 11035, 11036);
      sign("●", 128994, 128308, 128309, 128992, 128993, 128995, 128996, 9899, 9898);
      sign("✔", 9989);
      sign("✖", 10060, 10062);
      sign("♫", 127925, 127926, 127911, 127897);
      sign("☀", 127774);
      sign("❄", 9731, 9924);
      sign("☠", 128128);
      sign("☎", 128222, 128241, 128242);
   }
}
