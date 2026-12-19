package net.millida.core.events;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import net.millida.core.hud.AnarchyProfile;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class EventData {
   public static final String ANY = "*";
   static final List<String> DISPLAY_ONLY = Collections.singletonList("funtime.su");
   static final int MAX_BYTES = 131072;
   static final int MAX_RULES = 200;
   static final int MAX_SCHEDULES = 64;
   static final int MAX_PATTERN = 600;
   static final int MAX_LINE = 400;
   public final int version;
   public final List<EventData.Server> servers;
   public final List<Pattern> ignore;
   public final List<Pattern> coords;
   public final List<Pattern> times;
   public final List<EventRule> rules;
   public final List<EventSchedule> schedules;

   private EventData(
      int version,
      List<EventData.Server> servers,
      List<Pattern> ignore,
      List<Pattern> coords,
      List<Pattern> times,
      List<EventRule> rules,
      List<EventSchedule> schedules
   ) {
      this.version = version;
      this.servers = Collections.unmodifiableList(servers);
      this.ignore = Collections.unmodifiableList(ignore);
      this.coords = Collections.unmodifiableList(coords);
      this.times = Collections.unmodifiableList(times);
      this.rules = Collections.unmodifiableList(rules);
      this.schedules = Collections.unmodifiableList(schedules);
   }

   public static EventData empty() {
      return new EventData(0, new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>());
   }

   public static EventData parse(String json) {
      if (json != null && json.length() <= 131072) {
         JsonValue root;
         try {
            root = Json.parse(json);
         } catch (RuntimeException var11) {
            return null;
         }

         if (root != null && root.isObject() && root.get("rules").isArray()) {
            List<EventData.Server> servers = new ArrayList<>();

            for (JsonValue each : root.get("servers").items()) {
               List<String> domains = strings(each.get("domains"));
               String id = each.get("id").asString("");
               if (!id.isEmpty() && !domains.isEmpty()) {
                  servers.add(
                     new EventData.Server(id, domains, "display".equalsIgnoreCase(each.get("mode").asString("")), each.get("markApproved").asBoolean(false))
                  );
               }
            }

            List<Pattern> ignore = patterns(root.get("ignore"));
            List<Pattern> coords = patterns(root.get("coords"));
            List<Pattern> times = patterns(root.get("times"));
            List<EventRule> rules = new ArrayList<>();

            for (JsonValue eachx : root.get("rules").items()) {
               EventRule rule = rule(eachx);
               if (rule != null && rules.size() < 200) {
                  rules.add(rule);
               }
            }

            List<EventSchedule> schedules = new ArrayList<>();

            for (JsonValue eachxx : root.get("schedules").items()) {
               EventSchedule schedule = schedule(eachxx);
               if (schedule != null && schedules.size() < 64) {
                  schedules.add(schedule);
               }
            }

            return new EventData(root.get("version").asInt(1), servers, ignore, coords, times, rules, schedules);
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static EventRule rule(JsonValue each) {
      String id = each.get("id").asString("");
      EventRule.Kind kind = EventRule.Kind.of(each.get("kind").asString(""));
      Pattern pattern = pattern(each.get("regex").asString(""));
      List<String> servers = domains(each.get("server"));
      return !id.isEmpty() && kind != null && pattern != null && !servers.isEmpty()
         ? new EventRule(
            id,
            each.get("name").asString(id),
            servers,
            kind,
            pattern,
            each.get("coords").asBoolean(false) || each.get("requireCoords").asBoolean(false),
            each.get("time").asBoolean(false),
            each.get("requireCoords").asBoolean(false)
         )
         : null;
   }

   private static EventSchedule schedule(JsonValue each) {
      String id = each.get("id").asString("");
      List<String> servers = domains(each.get("server"));
      String type = each.get("type").asString("");
      if (!id.isEmpty() && !servers.isEmpty()) {
         String name = each.get("name").asString(id);
         String text = each.get("text").asString("");
         if ("hint".equalsIgnoreCase(type)) {
            return new EventSchedule(id, name, servers, EventSchedule.Type.HINT, null, null, 0, null, text);
         } else if (!"weekly".equalsIgnoreCase(type)) {
            return null;
         } else {
            try {
               DayOfWeek day = DayOfWeek.valueOf(each.get("day").asString("").toUpperCase(Locale.ROOT));
               LocalTime start = LocalTime.parse(each.get("start").asString(""));
               int minutes = each.get("minutes").asInt(0);
               ZoneId zone = ZoneId.of(each.get("zone").asString(""));
               return minutes >= 1 && minutes <= 1440 ? new EventSchedule(id, name, servers, EventSchedule.Type.WEEKLY, day, start, minutes, zone, text) : null;
            } catch (RuntimeException var10) {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private static List<String> domains(JsonValue value) {
      List<String> out = strings(value);
      List<String> lower = new ArrayList<>();

      for (String each : out) {
         lower.add(each.toLowerCase(Locale.ROOT));
      }

      return lower;
   }

   private static List<String> strings(JsonValue value) {
      List<String> out = new ArrayList<>();
      if (value.isString()) {
         out.add(value.asString(""));
      } else if (value.isArray()) {
         for (JsonValue each : value.items()) {
            String text = each.asString("");
            if (!text.isEmpty() && out.size() < 32) {
               out.add(text);
            }
         }
      }

      return out;
   }

   private static List<Pattern> patterns(JsonValue value) {
      List<Pattern> out = new ArrayList<>();

      for (String each : strings(value)) {
         Pattern pattern = pattern(each);
         if (pattern != null) {
            out.add(pattern);
         }
      }

      return out;
   }

   private static Pattern pattern(String regex) {
      if (regex != null && !regex.isEmpty() && regex.length() <= 600) {
         try {
            return Pattern.compile(regex, 66);
         } catch (PatternSyntaxException var2) {
            return null;
         }
      } else {
         return null;
      }
   }

   public EventData.Server server(String address) {
      String host = host(address);
      if (host == null) {
         return null;
      } else {
         for (EventData.Server each : this.servers) {
            if (matches(host, each.domains)) {
               return each;
            }
         }

         return null;
      }
   }

   public boolean displayOnly(String address) {
      String host = host(address);
      if (host == null) {
         return false;
      } else if (matches(host, DISPLAY_ONLY)) {
         return true;
      } else {
         EventData.Server server = this.server(address);
         return server != null && server.displayOnly;
      }
   }

   public boolean markApproved(String address) {
      EventData.Server server = this.server(address);
      return server != null && server.markApproved;
   }

   public boolean known(String address) {
      return AnarchyProfile.covers(address) || this.server(address) != null;
   }

   List<EventRule> rulesFor(String address) {
      String host = host(address);
      List<EventRule> out = new ArrayList<>();
      if (host == null) {
         return out;
      } else {
         boolean anarchy = AnarchyProfile.covers(address);

         for (EventRule each : this.rules) {
            if (each.everywhere() ? anarchy : matches(host, each.servers)) {
               out.add(each);
            }
         }

         return out;
      }
   }

   List<EventSchedule> schedulesFor(String address) {
      String host = host(address);
      List<EventSchedule> out = new ArrayList<>();
      if (host == null) {
         return out;
      } else {
         for (EventSchedule each : this.schedules) {
            if (matches(host, each.servers)) {
               out.add(each);
            }
         }

         return out;
      }
   }

   static boolean matches(String host, List<String> domains) {
      for (String domain : domains) {
         if (host.equals(domain) || host.endsWith("." + domain)) {
            return true;
         }
      }

      return false;
   }

   static String host(String address) {
      if (address == null) {
         return null;
      } else {
         String host = address.trim().toLowerCase(Locale.ROOT);
         if (host.startsWith("[")) {
            return null;
         } else {
            int port = host.indexOf(58);
            if (port >= 0) {
               host = host.substring(0, port);
            }

            while (host.endsWith(".")) {
               host = host.substring(0, host.length() - 1);
            }

            return host.isEmpty() ? null : host;
         }
      }
   }

   public static final class Server {
      public final String id;
      public final List<String> domains;
      public final boolean displayOnly;
      public final boolean markApproved;

      Server(String id, List<String> domains, boolean displayOnly, boolean markApproved) {
         this.id = id;
         this.domains = Collections.unmodifiableList(domains);
         this.displayOnly = displayOnly;
         this.markApproved = markApproved;
      }
   }
}
