package net.millida.core.duo;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.millida.core.animation.EmoteSounds;
import net.millida.core.platform.ModLogger;

public final class DuoHooks {
   public static final String GLUE_CLASS = "net.millida.mod.duo.DuoGlue";
   private static volatile DuoService service;
   private static volatile DuoHooks.Frame frame;
   private static volatile DuoHooks.KeyName acceptKey;
   private static volatile DuoHooks.KeyName declineKey;

   private DuoHooks() {
   }

   public static void load(ModLogger logger) {
      try {
         Class.forName("net.millida.mod.duo.DuoGlue").getMethod("install").invoke(null);
      } catch (ReflectiveOperationException var2) {
         logger.debug("Duo emotes are not available on this game version");
      } catch (LinkageError var3) {
         logger.debug("Duo emotes are not available on this game version");
      }
   }

   public static void install(DuoService value, DuoHooks.Frame onFrame) {
      service = value;
      frame = onFrame;
   }

   public static DuoService service() {
      return service;
   }

   public static boolean available() {
      return service != null;
   }

   public static void acceptKey(DuoHooks.KeyName value) {
      acceptKey = value;
   }

   public static void declineKey(DuoHooks.KeyName value) {
      declineKey = value;
   }

   public static String acceptKeyName() {
      return nameOf(acceptKey, "Y");
   }

   public static String declineKeyName() {
      return nameOf(declineKey, "N");
   }

   private static String nameOf(DuoHooks.KeyName key, String fallback) {
      String name = key == null ? null : key.name();
      return name != null && !name.isEmpty() ? name : fallback;
   }

   public static void tick() {
      EmoteSounds.tick(System.currentTimeMillis());
      DuoService current = service;
      if (current != null) {
         long now = System.currentTimeMillis();
         current.tick(now);
         DuoHooks.Frame onFrame = frame;
         if (onFrame != null) {
            onFrame.frame(now);
         }
      }
   }

   public static void acceptPressed() {
      DuoService current = service;
      if (current != null) {
         current.accept(System.currentTimeMillis());
      }
   }

   public static void declinePressed() {
      DuoService current = service;
      if (current != null) {
         current.decline(System.currentTimeMillis());
      }
   }

   public static DuoService.Start start(DuoEmote emote) {
      DuoService current = service;
      return current != null && emote != null ? current.start(emote, System.currentTimeMillis()) : DuoService.Start.NO_PARTNER;
   }

   public static List<DuoService.Partner> partners() {
      DuoService current = service;
      return (List<DuoService.Partner>)(current == null ? new ArrayList<>() : current.partners());
   }

   public static void invite(DuoEmote emote, UUID target) {
      DuoService current = service;
      if (current != null && emote != null && target != null) {
         current.invite(emote, target, System.currentTimeMillis());
      }
   }

   public static void reset() {
      DuoService current = service;
      if (current != null) {
         current.reset();
      }
   }

   public interface Frame {
      void frame(long var1);
   }

   public interface KeyName {
      String name();
   }
}
