package net.millida.core.hud.visuals;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.AnarchyProfile;

public enum Audience {
   PVP_189("pvp189", "sword", -10566067),
   CRYSTALS("crystals", "gem", -4166657),
   ANARCHY("anarchy", "star", -12470);

   static final List<String> CRYSTAL_SERVERS = Arrays.asList("pvplegacy.net", "mcpvp.club", "leonemc.net", "donutsmp.net", "crystalpvp.cc");
   static final List<String> CLASSIC_SERVERS = Arrays.asList("hypixel.net", "minemen.club", "pvp.land", "vimeworld.com", "cristalix.gg", "mineblaze.net");
   public final String id;
   public final String icon;
   public final int colour;

   private Audience(String id, String icon, int colour) {
      this.id = id;
      this.icon = icon;
      this.colour = colour;
   }

   public static Audience of(String id) {
      for (Audience each : values()) {
         if (each.id.equals(id)) {
            return each;
         }
      }

      return null;
   }

   public static Audience guess(String gameVersion, String server) {
      String version = gameVersion == null ? "" : gameVersion.trim();
      if (!version.startsWith("1.8") && !version.startsWith("1.7")) {
         String host = host(server);
         if (host != null) {
            if (AnarchyProfile.covers(host)) {
               return ANARCHY;
            }

            if (on(host, CRYSTAL_SERVERS)) {
               return CRYSTALS;
            }

            if (on(host, CLASSIC_SERVERS)) {
               return PVP_189;
            }
         }

         return ANARCHY;
      } else {
         return PVP_189;
      }
   }

   public static Audience forServer(String server) {
      String host = host(server);
      if (host == null) {
         return null;
      } else if (AnarchyProfile.covers(host)) {
         return ANARCHY;
      } else if (on(host, CRYSTAL_SERVERS)) {
         return CRYSTALS;
      } else {
         return on(host, CLASSIC_SERVERS) ? PVP_189 : null;
      }
   }

   private static boolean on(String host, List<String> domains) {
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
