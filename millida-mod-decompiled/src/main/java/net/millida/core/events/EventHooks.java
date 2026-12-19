package net.millida.core.events;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import net.millida.core.hud.ModFlags;
import net.millida.core.platform.Resources;

public final class EventHooks {
   public static final String BUNDLE = "/assets/millida/events/server-events.json";
   public static final String OVERRIDE_FILE = "millida-events.json";
   public static final String REMOTE_FILE = "millida-events.remote.json";
   static final Charset UTF8 = Charset.forName("UTF-8");
   private static final EventBoard BOARD = new EventBoard();
   private static volatile EventData data;
   private static volatile String server;
   private static volatile boolean handmade;
   private static volatile Path remoteFile;

   private EventHooks() {
   }

   public static void start(Path configDir, Executor io, EventHooks.Source remote) {
      EventData own = configDir == null ? null : read(configDir.resolve("millida-events.json"));
      handmade = own != null;
      remoteFile = configDir == null ? null : configDir.resolve("millida-events.remote.json");
      EventData cached = remoteFile != null && !handmade ? read(remoteFile) : null;
      ModFlags.load(text(own != null ? configDir.resolve("millida-events.json") : remoteFile));
      data = own != null ? own : (cached != null ? cached : bundled());
      if (remote != null && io != null && !handmade) {
         io.execute(new Runnable() {
            @Override
            public void run() {
               String body = remote.fetch();
               if (body != null && !EventHooks.handmade) {
                  ModFlags.load(body);
               }

               EventData fresh = EventData.parse(body);
               if (fresh != null && !EventHooks.handmade) {
                  EventHooks.data = fresh;
                  EventHooks.keep(body);
               }
            }
         });
      }
   }

   private static void keep(String body) {
      Path file = remoteFile;
      if (file != null) {
         try {
            Files.write(file, body.getBytes(UTF8));
         } catch (RuntimeException | IOException var3) {
         }
      }
   }

   static String text(Path file) {
      try {
         return file != null && Files.isRegularFile(file) && Files.size(file) <= 131072L ? new String(Files.readAllBytes(file), UTF8) : null;
      } catch (RuntimeException | IOException var2) {
         return null;
      }
   }

   static EventData read(Path file) {
      try {
         return Files.isRegularFile(file) && Files.size(file) <= 131072L ? EventData.parse(new String(Files.readAllBytes(file), UTF8)) : null;
      } catch (RuntimeException | IOException var2) {
         return null;
      }
   }

   public static EventData bundled() {
      InputStream in = Resources.open("/assets/millida/events/server-events.json");
      if (in == null) {
         return EventData.empty();
      } else {
         EventData buffer;
         try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] bufferx = new byte[8192];

            int n;
            while ((n = in.read(bufferx)) > 0) {
               out.write(bufferx, 0, n);
            }

            EventData parsed = EventData.parse(new String(out.toByteArray(), UTF8));
            return parsed == null ? EventData.empty() : parsed;
         } catch (IOException var15) {
            buffer = EventData.empty();
         } finally {
            try {
               in.close();
            } catch (IOException var14) {
            }
         }

         return buffer;
      }
   }

   public static EventData data() {
      EventData current = data;
      if (current == null) {
         current = bundled();
         data = current;
      }

      return current;
   }

   public static void use(EventData value) {
      data = value;
   }

   public static EventBoard board() {
      return BOARD;
   }

   public static String server() {
      return server;
   }

   public static void server(String address) {
      String before = server;
      if (before == null ? address != null : !before.equals(address)) {
         server = address;
         BOARD.clear();
      }
   }

   public static void leftServer() {
      server = null;
      BOARD.clear();
   }

   public static void chat(String line, long now) {
      String address = server;
      EventData current = data();
      if (address != null && line != null) {
         EventAnnouncement found = EventParser.parse(line, current, address);
         if (found != null) {
            BOARD.accept(found, now, !current.displayOnly(address));
         }
      }
   }

   public static List<EventBoard.Entry> entries(long now) {
      String address = server;
      return address != null && data().known(address) ? BOARD.entries(data(), address, now) : Collections.emptyList();
   }

   public interface Source {
      String fetch();
   }
}
