package net.millida.core.events;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;
import java.util.List;

public final class EventSchedule {
   public final String id;
   public final String name;
   public final List<String> servers;
   public final EventSchedule.Type type;
   public final DayOfWeek day;
   public final LocalTime start;
   public final int durationMinutes;
   public final ZoneId zone;
   public final String text;

   EventSchedule(
      String id, String name, List<String> servers, EventSchedule.Type type, DayOfWeek day, LocalTime start, int durationMinutes, ZoneId zone, String text
   ) {
      this.id = id;
      this.name = name;
      this.servers = Collections.unmodifiableList(servers);
      this.type = type;
      this.day = day;
      this.start = start;
      this.durationMinutes = durationMinutes;
      this.zone = zone;
      this.text = text;
   }

   public long startAtOrAfter(long now) {
      ZonedDateTime moment = Instant.ofEpochMilli(now).atZone(this.zone);
      ZonedDateTime candidate = moment.with(this.day).toLocalDate().atTime(this.start).atZone(this.zone);
      long length = Duration.ofMinutes(this.durationMinutes).toMillis();

      for (int week = -1; week <= 1; week++) {
         ZonedDateTime run = candidate.plusWeeks(week);
         long begins = run.toInstant().toEpochMilli();
         if (begins + length > now) {
            return begins;
         }
      }

      return candidate.plusWeeks(2L).toInstant().toEpochMilli();
   }

   public long lengthMillis() {
      return Duration.ofMinutes(this.durationMinutes).toMillis();
   }

   public static enum Type {
      WEEKLY,
      HINT;
   }
}
