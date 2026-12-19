package net.millida.core.events;

import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

public final class EventRule {
   public final String id;
   public final String name;
   public final List<String> servers;
   public final EventRule.Kind kind;
   public final Pattern pattern;
   public final boolean coords;
   public final boolean time;
   public final boolean requireCoords;

   EventRule(String id, String name, List<String> servers, EventRule.Kind kind, Pattern pattern, boolean coords, boolean time, boolean requireCoords) {
      this.id = id;
      this.name = name;
      this.servers = Collections.unmodifiableList(servers);
      this.kind = kind;
      this.pattern = pattern;
      this.coords = coords;
      this.time = time;
      this.requireCoords = requireCoords;
   }

   boolean everywhere() {
      return this.servers.contains("*");
   }

   public static enum Kind {
      SOON,
      START,
      END;

      static EventRule.Kind of(String name) {
         if ("soon".equalsIgnoreCase(name)) {
            return SOON;
         } else if ("start".equalsIgnoreCase(name)) {
            return START;
         } else {
            return "end".equalsIgnoreCase(name) ? END : null;
         }
      }
   }
}
