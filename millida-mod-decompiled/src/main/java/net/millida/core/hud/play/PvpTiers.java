package net.millida.core.hud.play;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.millida.core.http.FallbackTls;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class PvpTiers {
   public static final String MODE = "mode";
   public static final String BEST = "best";
   public static final String RETIRED = "retired";
   public static final String[] MODES = new String[]{"best", "vanilla", "sword", "pot", "nethop", "smp", "axe", "uhc", "mace", "spear"};
   static final String ENDPOINT = "https://api.millida.net/v2/launcher/pvp-tiers?uuids=";
   static final long KEEP_MILLIS = 21600000L;
   static final long RETRY_MILLIS = 60000L;
   static final long ASK_EVERY_MILLIS = 2000L;
   static final int BATCH = 50;
   static final int MAX_ROWS = 4000;
   static final int MAX_BYTES = 262144;
   private static final Map<String, PvpTiers.Known> KNOWN = new LinkedHashMap<String, PvpTiers.Known>(64, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<String, PvpTiers.Known> eldest) {
         return this.size() > 4000;
      }
   };
   private static final Set<String> WANTED = new LinkedHashSet<>();
   private static final ExecutorService ASKER = Executors.newSingleThreadExecutor(new ThreadFactory() {
      @Override
      public Thread newThread(Runnable task) {
         Thread thread = new Thread(task, "millida-pvp-tiers");
         thread.setDaemon(true);
         return thread;
      }
   });
   private static volatile boolean asking;
   private static volatile long askedAt;

   private PvpTiers() {
   }

   public static String suffix(UUID player) {
      if (player != null && HudHooks.active("tier_tags")) {
         ModuleState state = HudHooks.state("tier_tags");
         String mode = state == null ? "best" : state.text("mode");
         boolean retired = state != null && state.bool("retired");
         String key = player.toString().replace("-", "").toLowerCase(Locale.ROOT);
         long now = System.currentTimeMillis();
         PvpTiers.Known known;
         synchronized (KNOWN) {
            known = KNOWN.get(key);
            if (known == null || now - known.at > (known.pending ? 60000L : 21600000L)) {
               WANTED.add(key);
            }
         }

         askLater(now);
         return known == null ? null : tag(known, mode, retired);
      } else {
         return null;
      }
   }

   static String tag(PvpTiers.Known known, String mode, boolean retired) {
      String[] tier = known.modes.get(mode != null && !mode.isEmpty() ? mode : "best");
      return tier != null && !tier[0].isEmpty() && (retired || !"1".equals(tier[2])) ? " " + colour(tier[1], "1".equals(tier[2])) + tier[0] : null;
   }

   static String colour(String tier, boolean retired) {
      if (retired) {
         return "§8";
      } else if ("1".equals(tier)) {
         return "§6";
      } else if ("2".equals(tier)) {
         return "§f";
      } else if ("3".equals(tier)) {
         return "§c";
      } else {
         return "4".equals(tier) ? "§a" : "§7";
      }
   }

   private static void askLater(long now) {
      if (!asking && now - askedAt >= 2000L) {
         final List<String> batch = new ArrayList<>();
         synchronized (KNOWN) {
            for (String key : WANTED) {
               batch.add(key);
               if (batch.size() >= 50) {
                  break;
               }
            }

            WANTED.removeAll(batch);
         }

         if (!batch.isEmpty()) {
            asking = true;
            askedAt = now;
            ASKER.execute(new Runnable() {
               @Override
               public void run() {
                  try {
                     String body = PvpTiers.fetch("https://api.millida.net/v2/launcher/pvp-tiers?uuids=" + PvpTiers.join(batch));
                     PvpTiers.remember(batch, body == null ? null : Json.parse(body), System.currentTimeMillis());
                  } catch (RuntimeException var5) {
                     PvpTiers.remember(batch, null, System.currentTimeMillis());
                  } finally {
                     PvpTiers.asking = false;
                  }
               }
            });
         }
      }
   }

   static void remember(List<String> asked, JsonValue answer, long now) {
      JsonValue tiers = answer == null ? JsonValue.NULL : answer.get("tiers");
      synchronized (KNOWN) {
         for (String key : asked) {
            JsonValue one = tiers.get(key);
            if (!tiers.isNull() && !"pending".equals(one.asString(null)) && tiers.has(key)) {
               Map<String, String[]> modes = new LinkedHashMap<>();
               if (one.isObject()) {
                  JsonValue best = one.get("best");
                  if (best.isObject()) {
                     modes.put("best", entry(best));
                  }

                  JsonValue each = one.get("modes");
                  if (each.isObject()) {
                     for (String mode : each.keys()) {
                        if (each.get(mode).isObject()) {
                           modes.put(mode, entry(each.get(mode)));
                        }
                     }
                  }
               }

               KNOWN.put(key, new PvpTiers.Known(now, false, modes));
            } else {
               KNOWN.put(key, new PvpTiers.Known(now, true, new LinkedHashMap<>()));
            }
         }
      }
   }

   private static String[] entry(JsonValue tier) {
      String label = tier.get("label").asString("");
      if (!label.matches("[HL]T[1-5]")) {
         label = "";
      }

      return new String[]{label, String.valueOf(tier.get("tier").asInt(5)), tier.get("retired").asBoolean(false) ? "1" : "0"};
   }

   static String join(List<String> keys) {
      StringBuilder out = new StringBuilder();

      for (String key : keys) {
         if (out.length() > 0) {
            out.append(',');
         }

         out.append(key);
      }

      return out.toString();
   }

   private static String fetch(String url) {
      HttpURLConnection connection = null;

      Object unreachable;
      try {
         connection = (HttpURLConnection)new URL(url).openConnection();
         FallbackTls.apply(connection);
         connection.setConnectTimeout(5000);
         connection.setReadTimeout(8000);
         connection.setInstanceFollowRedirects(false);
         if (connection.getResponseCode() == 200) {
            InputStream in = connection.getInputStream();

            try {
               ByteArrayOutputStream out = new ByteArrayOutputStream();
               byte[] buffer = new byte[4096];

               int read;
               while ((read = in.read(buffer)) != -1) {
                  if (out.size() + read > 262144) {
                     return null;
                  }

                  out.write(buffer, 0, read);
               }

               return new String(out.toByteArray(), "UTF-8");
            } finally {
               in.close();
            }
         }

         unreachable = null;
      } catch (Exception var16) {
         return null;
      } finally {
         if (connection != null) {
            connection.disconnect();
         }
      }

      return (String)unreachable;
   }

   static PvpTiers.Known known(String key) {
      synchronized (KNOWN) {
         return KNOWN.get(key);
      }
   }

   static void clear() {
      synchronized (KNOWN) {
         KNOWN.clear();
         WANTED.clear();
      }
   }

   static final class Known {
      final long at;
      final boolean pending;
      final Map<String, String[]> modes;

      Known(long at, boolean pending, Map<String, String[]> modes) {
         this.at = at;
         this.pending = pending;
         this.modes = modes;
      }
   }
}
