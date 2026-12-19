package net.millida.core.hud.visuals;

import java.util.Locale;
import java.util.regex.Pattern;

public final class LocalIntents {
   public static final String UNDO = "#undo";
   static final int MAX_LENGTH = 40;
   private static final Pattern UNDO_WORDS = word("верн[иуё]|отмен|как было|откат|undo|revert");
   private static final Pattern FPS = word("фпс|fps|лаг|тормоз|слаб\\w* (пк|комп|ноут)|ускор|быстрее|оптимиз");
   private static final Pattern STREAM = word("стрим|stream|ютуб|youtube|запис");
   private static final Pattern CLEAN = word("чист|clean|без лишн");
   private static final Pattern CLASSIC = word("1\\.8|189|1\\.7|хайпикс|hypixel|классик|бедварс|bedwars|minemen");
   private static final Pattern CRYSTAL = word("кристал|crystal|якор|anchor|cpvp");
   private static final Pattern FUNTIME = word("анарх|фантайм|funtime|фт(?![\\p{L}])|холи|holy|really|рилли|визуал");

   private LocalIntents() {
   }

   public static String match(String words) {
      if (words == null) {
         return null;
      } else {
         String text = words.trim().toLowerCase(Locale.ROOT).replace('ё', 'е');
         if (text.isEmpty() || text.length() > 40 || text.indexOf(63) >= 0) {
            return null;
         } else if (UNDO_WORDS.matcher(text).find()) {
            return "#undo";
         } else if (FPS.matcher(text).find()) {
            return "fps";
         } else if (STREAM.matcher(text).find()) {
            return "stream";
         } else if (CLEAN.matcher(text).find()) {
            return "clean";
         } else if (CRYSTAL.matcher(text).find()) {
            return "crystal_pvp";
         } else if (CLASSIC.matcher(text).find()) {
            return "classic";
         } else {
            return FUNTIME.matcher(text).find() ? "funtime_pvp" : null;
         }
      }
   }

   private static Pattern word(String alternatives) {
      return Pattern.compile("(?<![\\p{L}\\d])(?:" + alternatives + ")", 66);
   }
}
