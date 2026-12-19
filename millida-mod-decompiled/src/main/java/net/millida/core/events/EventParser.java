package net.millida.core.events;

import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class EventParser {
   static final long BUDGET_NANOS = 5000000L;
   private static final Pattern COLOR_CODES = Pattern.compile("§.");
   private static final Pattern QUOTED = Pattern.compile("[«\"“]\\s*([^»\"”]{2,32}?)\\s*[»\"”]");
   private static final int COORD_LIMIT = 30000000;

   private EventParser() {
   }

   public static EventAnnouncement parse(String line, EventData data, String address) {
      if (line != null && data != null && data.known(address)) {
         String text = COLOR_CODES.matcher(line).replaceAll("").trim();
         if (!text.isEmpty() && text.length() <= 400) {
            try {
               for (Pattern ignored : data.ignore) {
                  if (ignored.matcher(new DeadlineText(text, 5000000L)).find()) {
                     return null;
                  }
               }

               for (EventRule rule : data.rulesFor(address)) {
                  Matcher matcher = rule.pattern.matcher(new DeadlineText(text, 5000000L));
                  if (matcher.find()) {
                     EventAnnouncement found = build(rule, matcher, text, data);
                     if (found != null) {
                        return found;
                     }
                  }
               }

               return null;
            } catch (DeadlineText.Timeout var8) {
               return null;
            } catch (RuntimeException var9) {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static EventAnnouncement build(EventRule rule, Matcher matcher, String text, EventData data) {
      Integer x = number(matcher, "x");
      Integer y = number(matcher, "y");
      Integer z = number(matcher, "z");
      if ((x == null || z == null) && rule.coords) {
         Matcher found = firstOf(data.coords, text.substring(matcher.start()));
         if (found != null) {
            x = number(found, "x");
            y = number(found, "y");
            z = number(found, "z");
         }
      }

      boolean hasCoords = x != null && z != null && within(x) && within(z) && (y == null || within(y));
      if (rule.requireCoords && !hasCoords) {
         return null;
      } else {
         long delay = delay(matcher);
         if (delay == -1L && rule.time) {
            Matcher found = firstOf(data.times, text.substring(matcher.start()));
            if (found != null) {
               delay = delay(found);
            }
         }

         if (rule.kind == EventRule.Kind.SOON && delay == -1L && !hasCoords) {
            return null;
         } else {
            String name = group(matcher, "name");
            if (name == null) {
               Matcher quoted = QUOTED.matcher(text.substring(matcher.start()));
               name = quoted.find() ? quoted.group(1) : null;
            }

            name = name == null ? "" : name.replaceAll("^[\\s\"'«»“”:\\-]+|[\\s\"'«»“”:,.!\\-]+$", "");
            if (name.length() < 2 || name.length() > 32) {
               name = rule.name;
            }

            name = name.substring(0, 1).toUpperCase(Locale.ROOT) + name.substring(1);
            return new EventAnnouncement(
               rule, name, hasCoords, hasCoords ? x : 0, hasCoords && y != null, hasCoords && y != null ? y : 0, hasCoords ? z : 0, delay, text
            );
         }
      }
   }

   private static Matcher firstOf(List<Pattern> patterns, String text) {
      for (Pattern pattern : patterns) {
         Matcher matcher = pattern.matcher(new DeadlineText(text, 5000000L));
         if (matcher.find()) {
            return matcher;
         }
      }

      return null;
   }

   private static boolean within(int value) {
      return value > -30000000 && value < 30000000;
   }

   private static long delay(Matcher matcher) {
      Integer minutes = number(matcher, "minutes");
      Integer seconds = number(matcher, "seconds");
      if (minutes == null && seconds == null) {
         return -1L;
      } else {
         long total = (minutes == null ? 0L : minutes.intValue() * 60L) + (seconds == null ? 0L : seconds.intValue());
         return total > 86400L ? -1L : total;
      }
   }

   private static String group(Matcher matcher, String name) {
      try {
         return matcher.group(name);
      } catch (IllegalArgumentException var3) {
         return null;
      }
   }

   private static Integer number(Matcher matcher, String name) {
      String value = group(matcher, name);
      if (value != null && !value.isEmpty() && value.length() <= 9) {
         try {
            return Integer.valueOf(value.replace((char)8722, (char)45));
         } catch (NumberFormatException var4) {
            return null;
         }
      } else {
         return null;
      }
   }
}
