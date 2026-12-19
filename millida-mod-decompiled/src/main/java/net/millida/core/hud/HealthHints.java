package net.millida.core.hud;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class HealthHints {
   static final float MAX = 2048.0F;
   private static final Pattern FORMAT = Pattern.compile("§.");
   private static final Pattern NUMBER = Pattern.compile("(\\d{1,4}(?:[.,]\\d{1,2})?)");
   private static final Pattern HEART_AFTER = Pattern.compile("(\\d{1,4}(?:[.,]\\d{1,2})?)\\s*(?:[❤♥❣❥❤♥]|hp\\b|хп\\b)", 66);
   private static final Pattern HEART_BEFORE = Pattern.compile("(?:[❤♥❣❥❤♥]|hp\\b|хп\\b)\\s*:?\\s*(\\d{1,4}(?:[.,]\\d{1,2})?)", 66);
   private static final Pattern HEALTH_WORD = Pattern.compile(
      "(\\d{1,4}(?:[.,]\\d{1,2})?)\\s*(?:здоровь|health|hearts?(?!\\p{L})|жизн|сердц|сердеч|сердец)", 66
   );
   private static final Pattern FRACTION = Pattern.compile("(\\d{1,4}(?:[.,]\\d{1,2})?)\\s*/\\s*(\\d{1,4}(?:[.,]\\d{1,2})?)");

   private HealthHints() {
   }

   public static float parse(String text, boolean bareNumber) {
      if (text != null && !text.isEmpty()) {
         String plain = FORMAT.matcher(text).replaceAll("").trim();
         Matcher m = HEART_AFTER.matcher(plain);
         if (m.find()) {
            return sane(m.group(1));
         } else {
            m = HEART_BEFORE.matcher(plain);
            if (m.find()) {
               return sane(m.group(1));
            } else {
               m = FRACTION.matcher(plain);
               if (m.find()) {
                  return sane(m.group(1));
               } else {
                  if (bareNumber) {
                     m = NUMBER.matcher(plain);
                     if (m.matches()) {
                        return sane(m.group(1));
                     }
                  }

                  return -1.0F;
               }
            }
         }
      } else {
         return -1.0F;
      }
   }

   public static String belowName(int score, String title, boolean hearts) {
      if (hearts) {
         return score + " ❤";
      } else {
         String plain = title == null ? "" : FORMAT.matcher(title).replaceAll("").trim();
         return plain.isEmpty() ? String.valueOf(score) : score + " " + plain;
      }
   }

   public static float pick(String belowName, List<String> texts) {
      float score = parseBelowName(belowName);
      if (score >= 0.0F) {
         return score;
      } else {
         if (texts != null) {
            for (String text : texts) {
               float found = parse(text, false);
               if (found >= 0.0F) {
                  return found;
               }
            }
         }

         return -1.0F;
      }
   }

   static float parseBelowName(String text) {
      float found = parse(text, true);
      if (!(found >= 0.0F) && text != null) {
         Matcher m = HEALTH_WORD.matcher(FORMAT.matcher(text).replaceAll("").trim());
         return m.find() ? sane(m.group(1)) : -1.0F;
      } else {
         return found;
      }
   }

   private static float sane(String number) {
      try {
         float value = Float.parseFloat(number.replace(',', '.'));
         return !(value < 0.0F) && !(value > 2048.0F) ? value : -1.0F;
      } catch (NumberFormatException var2) {
         return -1.0F;
      }
   }
}
