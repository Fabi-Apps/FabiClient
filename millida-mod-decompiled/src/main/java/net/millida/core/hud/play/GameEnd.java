package net.millida.core.hud.play;

import java.util.Locale;
import java.util.regex.Pattern;

public final class GameEnd {
   private static final Pattern FORMAT = Pattern.compile("§.");
   private static final String[] MARKS = new String[]{
      "1st killer",
      "reward summary",
      "winner:",
      "winners:",
      "winner!",
      "winners!",
      "winner -",
      "winners -",
      "victory!",
      "#1 victory",
      "won the game",
      "game over",
      "победила команда",
      "победил игрок",
      "победитель:",
      "победители:",
      "игра окончена",
      "игра завершена",
      "конец игры",
      "вы победили",
      "вы выиграли"
   };

   private GameEnd() {
   }

   public static boolean ended(String line) {
      if (line == null) {
         return false;
      } else {
         String plain = FORMAT.matcher(line).replaceAll("").trim().toLowerCase(Locale.ROOT);
         if (!plain.isEmpty() && plain.length() <= 160 && !plain.startsWith("<") && !plain.contains(": gg")) {
            for (String mark : MARKS) {
               if (plain.contains(mark)) {
                  return true;
               }
            }

            return false;
         } else {
            return false;
         }
      }
   }
}
