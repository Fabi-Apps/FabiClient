package net.millida.core.events;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.i18n.Lang;

public final class EventBoard {
   public static final long UNKNOWN = -1L;
   static final long MAX_ENTRIES = 8L;
   static final long KEEP_MILLIS = 1800000L;
   static final long LATE_MILLIS = 120000L;
   static final long HORIZON_MILLIS = 86400000L;
   private final Map<String, EventBoard.Entry> heard = new LinkedHashMap<>();

   public static List<EventBoard.Entry> demo(long now) {
      List<EventBoard.Entry> out = new ArrayList<>();
      out.add(
         new EventBoard.Entry(
            "demo|a", Lang.tr("hud.events.demo.cargo"), EventBoard.State.ACTIVE, -1L, now + 240000L + 20000L, true, 1240, true, 72, -388, "", false, 0L
         )
      );
      out.add(
         new EventBoard.Entry("demo|b", Lang.tr("hud.events.demo.end"), EventBoard.State.UPCOMING, now + 2280000L, -1L, false, 0, false, 0, 0, "", true, 0L)
      );
      out.add(
         new EventBoard.Entry(
            "demo|c", Lang.tr("hud.events.demo.vote"), EventBoard.State.HINT, -1L, -1L, false, 0, false, 0, 0, Lang.tr("hud.events.demo.every"), true, 0L
         )
      );
      return out;
   }

   public synchronized void accept(EventAnnouncement a, long now, boolean timers) {
      if (a != null) {
         String key = key(a);
         EventBoard.Entry before = this.heard.get(key);
         if (a.kind() == EventRule.Kind.END) {
            if (before != null) {
               this.heard.remove(key);
            } else {
               this.dropLastActive();
            }
         } else {
            boolean coords = a.hasCoords || before != null && before.hasCoords;
            int x = a.hasCoords ? a.x : (before != null ? before.x : 0);
            int y = a.hasCoords ? a.y : (before != null ? before.y : 0);
            int z = a.hasCoords ? a.z : (before != null ? before.z : 0);
            boolean hasY = a.hasCoords ? a.hasY : before != null && before.hasY;
            long delay = timers && a.delaySeconds != -1L ? now + a.delaySeconds * 1000L : -1L;
            EventBoard.Entry next;
            if (a.kind() == EventRule.Kind.SOON) {
               next = new EventBoard.Entry(key, a.name, EventBoard.State.UPCOMING, delay, -1L, coords, x, hasY, y, z, a.line, false, now);
            } else {
               next = new EventBoard.Entry(key, a.name, EventBoard.State.ACTIVE, -1L, delay, coords, x, hasY, y, z, a.line, false, now);
            }

            this.heard.remove(key);
            this.heard.put(key, next);

            while (this.heard.size() > 8L) {
               this.heard.remove(this.heard.keySet().iterator().next());
            }
         }
      }
   }

   private void dropLastActive() {
      String last = null;

      for (Map.Entry<String, EventBoard.Entry> each : this.heard.entrySet()) {
         if (each.getValue().state == EventBoard.State.ACTIVE) {
            last = each.getKey();
         }
      }

      if (last != null) {
         this.heard.remove(last);
      }
   }

   private static String key(EventAnnouncement a) {
      return a.name.toLowerCase(Locale.ROOT);
   }

   public synchronized void clear() {
      this.heard.clear();
   }

   public synchronized List<EventBoard.Entry> entries(EventData data, String address, long now) {
      boolean timers = data != null && !data.displayOnly(address);
      List<EventBoard.Entry> out = new ArrayList<>();
      Iterator<EventBoard.Entry> it = this.heard.values().iterator();

      while (it.hasNext()) {
         EventBoard.Entry each = it.next();
         if (over(each, now)) {
            it.remove();
         } else {
            out.add(each);
         }
      }

      if (timers) {
         for (EventSchedule schedule : data.schedulesFor(address)) {
            EventBoard.Entry entry = calendar(schedule, now);
            if (entry != null && !covered(out, schedule)) {
               out.add(entry);
            }
         }
      }

      Collections.sort(out, new Comparator<EventBoard.Entry>() {
         public int compare(EventBoard.Entry a, EventBoard.Entry b) {
            return Long.compare(EventBoard.order(a, now), EventBoard.order(b, now));
         }
      });
      return out;
   }

   private static long order(EventBoard.Entry entry, long now) {
      if (entry.state == EventBoard.State.HINT) {
         return Long.MAX_VALUE;
      } else if (entry.state == EventBoard.State.ACTIVE) {
         return Long.MIN_VALUE + entry.seen;
      } else {
         return entry.startsAt == -1L ? 9223372036854775806L : entry.startsAt - now;
      }
   }

   private static boolean covered(List<EventBoard.Entry> heard, EventSchedule schedule) {
      String name = schedule.name.toLowerCase(Locale.ROOT);

      for (EventBoard.Entry each : heard) {
         if (each.name.toLowerCase(Locale.ROOT).equals(name)) {
            return true;
         }
      }

      return false;
   }

   private static boolean over(EventBoard.Entry entry, long now) {
      if (entry.state == EventBoard.State.UPCOMING && entry.startsAt != -1L) {
         return now > entry.startsAt + 120000L;
      } else {
         return entry.state == EventBoard.State.ACTIVE && entry.endsAt != -1L ? now > entry.endsAt : now > entry.seen + 1800000L;
      }
   }

   private static EventBoard.Entry calendar(EventSchedule schedule, long now) {
      if (schedule.type == EventSchedule.Type.HINT) {
         return new EventBoard.Entry("calendar|" + schedule.id, schedule.name, EventBoard.State.HINT, -1L, -1L, false, 0, false, 0, 0, schedule.text, true, 0L);
      } else {
         long begins = schedule.startAtOrAfter(now);
         long ends = begins + schedule.lengthMillis();
         if (now >= begins) {
            return new EventBoard.Entry(
               "calendar|" + schedule.id, schedule.name, EventBoard.State.ACTIVE, begins, ends, false, 0, false, 0, 0, schedule.text, true, 0L
            );
         } else {
            return begins - now > 86400000L
               ? null
               : new EventBoard.Entry(
                  "calendar|" + schedule.id, schedule.name, EventBoard.State.UPCOMING, begins, ends, false, 0, false, 0, 0, schedule.text, true, 0L
               );
         }
      }
   }

   public static final class Entry {
      public final String id;
      public final String name;
      public final EventBoard.State state;
      public final long startsAt;
      public final long endsAt;
      public final boolean hasCoords;
      public final int x;
      public final boolean hasY;
      public final int y;
      public final int z;
      public final String text;
      public final boolean fromCalendar;
      final long seen;

      Entry(
         String id,
         String name,
         EventBoard.State state,
         long startsAt,
         long endsAt,
         boolean hasCoords,
         int x,
         boolean hasY,
         int y,
         int z,
         String text,
         boolean fromCalendar,
         long seen
      ) {
         this.id = id;
         this.name = name;
         this.state = state;
         this.startsAt = startsAt;
         this.endsAt = endsAt;
         this.hasCoords = hasCoords;
         this.x = x;
         this.hasY = hasY;
         this.y = y;
         this.z = z;
         this.text = text;
         this.fromCalendar = fromCalendar;
         this.seen = seen;
      }

      public long remaining(long now) {
         long at = this.state == EventBoard.State.UPCOMING ? this.startsAt : (this.state == EventBoard.State.ACTIVE ? this.endsAt : -1L);
         return at == -1L ? -1L : Math.max(0L, at - now);
      }
   }

   public static enum State {
      UPCOMING,
      ACTIVE,
      HINT;
   }
}
