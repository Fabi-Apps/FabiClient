package net.millida.core.hud.view;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import javax.imageio.ImageIO;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;

final class ClipStream {
   static final int MAX_FRAMES = 600;
   static final long IDLE_MILLIS = 600L;
   static final int KEPT = 2;
   static final int MAX_SHOWN_FPS = 30;
   private static final ClipStream INSTANCE = new ClipStream();
   private final Map<String, ClipStream.Player> players = new LinkedHashMap<>(4, 0.75F, true);

   static ClipStream.Pack read(byte[] bytes) {
      if (bytes != null && bytes.length > 16 && bytes[0] == 0 && bytes[1] == 0 && bytes[2] == 1 && (bytes[3] & 255) == 179) {
         Mpeg1 probe = Mpeg1.open(bytes);
         return probe != null && !(probe.fps() < 1.0) && !(probe.fps() > 120.0)
            ? new ClipStream.Pack(bytes, (int)Math.round(probe.fps()), probe.width(), probe.height(), null, null, true)
            : null;
      } else if (bytes != null && bytes.length >= 13 && bytes[0] == 77 && bytes[1] == 74 && bytes[2] == 80 && bytes[3] == 75 && bytes[4] == 1) {
         int fps = u16(bytes, 5);
         int width = u16(bytes, 7);
         int height = u16(bytes, 9);
         int count = u16(bytes, 11);
         if (fps >= 1 && fps <= 120 && width >= 1 && height >= 1 && width <= 2048 && height <= 2048 && count >= 1 && count <= 600) {
            int at = 13;
            if (at + count * 4 > bytes.length) {
               return null;
            } else {
               int[] lengths = new int[count];

               for (int i = 0; i < count; i++) {
                  lengths[i] = (int)u32(bytes, at);
                  at += 4;
               }

               int[] offsets = new int[count];

               for (int i = 0; i < count; i++) {
                  offsets[i] = at;
                  at += lengths[i];
                  if (lengths[i] <= 0 || at > bytes.length) {
                     return null;
                  }
               }

               return new ClipStream.Pack(bytes, fps, width, height, offsets, lengths);
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private static int u16(byte[] b, int at) {
      return (b[at] & 0xFF) << 8 | b[at + 1] & 0xFF;
   }

   private static long u32(byte[] b, int at) {
      return (long)(b[at] & 255) << 24 | (b[at + 1] & 255) << 16 | (b[at + 2] & 255) << 8 | b[at + 3] & 255;
   }

   static int[] decode(ClipStream.Pack pack, int index) {
      try {
         BufferedImage image = ImageIO.read(new ByteArrayInputStream(pack.bytes, pack.offsets[index], pack.lengths[index]));
         if (image == null) {
            return null;
         } else {
            int w = image.getWidth();
            int h = image.getHeight();
            int[] out = new int[w * h];
            image.getRGB(0, 0, w, h, out, 0, w);
            return out;
         }
      } catch (Exception var6) {
         return null;
      }
   }

   static ClipStream get() {
      return INSTANCE;
   }

   boolean draw(HudCanvas canvas, String id, ClipStream.Pack pack, float x, float y, float w, float h, float radius, long now) {
      ClipStream.Player player;
      synchronized (this.players) {
         player = this.players.get(id);
         if (player == null || player.pack != pack || !player.running()) {
            if (player != null) {
               player.stop();
            }

            player = new ClipStream.Player(id, pack);
            this.players.put(id, player);
            Thread thread = new Thread(player, "millida-clip-" + id);
            thread.setDaemon(true);
            thread.setPriority(4);
            thread.start();
            Iterator<Entry<String, ClipStream.Player>> oldest = this.players.entrySet().iterator();

            while (this.players.size() > 2 && oldest.hasNext()) {
               oldest.next().getValue().stop();
               oldest.remove();
            }
         }
      }

      player.drawnAt = System.currentTimeMillis();
      int[] frame = player.frame;
      if (frame != null && !(w <= 0.0F) && !(h <= 0.0F)) {
         float aspect = w / h;
         int ch;
         int cw;
         if ((float)pack.width / pack.height > aspect) {
            ch = pack.height;
            cw = Math.max(1, Math.min(pack.width, Math.round(pack.height * aspect)));
         } else {
            cw = pack.width;
            ch = Math.max(1, Math.min(pack.height, Math.round(pack.width / aspect)));
         }

         int cut = Math.max(0, Math.round(radius / w * cw));
         String key = "millida-stream-" + id + "-" + cw + "x" + ch;
         if (player.shown != player.index || player.texture == null) {
            int[] pixels = ModuleClips.crop(frame, pack.width, (pack.width - cw) / 2, (pack.height - ch) / 2, cw, ch, player.scratch);
            player.scratch = pixels;
            ModuleClips.mask(pixels, cw, ch, cut, Gfx.cutCorners);
            if (player.texture == null || !canvas.textureUpdate(player.texture, key, cw, ch, pixels)) {
               player.texture = canvas.texture(key, cw, ch, pixels);
            }

            player.shown = player.index;
         }

         if (player.texture == null) {
            return false;
         } else {
            int scale = Math.max(1, canvas.guiScale());
            canvas.push();
            canvas.scale(1.0F / scale);
            boolean drawn = canvas.image(
               player.texture, Math.round(x * scale), Math.round(y * scale), Math.round(w * scale), Math.round(h * scale), Gfx.fade(-1)
            );
            canvas.pop();
            return drawn;
         }
      } else {
         return false;
      }
   }

   void stopAll() {
      synchronized (this.players) {
         for (ClipStream.Player player : this.players.values()) {
            player.stop();
         }

         this.players.clear();
      }
   }

   static final class Pack {
      final byte[] bytes;
      final int fps;
      final int width;
      final int height;
      final int[] offsets;
      final int[] lengths;
      final boolean video;

      Pack(byte[] bytes, int fps, int width, int height, int[] offsets, int[] lengths) {
         this(bytes, fps, width, height, offsets, lengths, false);
      }

      Pack(byte[] bytes, int fps, int width, int height, int[] offsets, int[] lengths, boolean video) {
         this.bytes = bytes;
         this.fps = fps;
         this.width = width;
         this.height = height;
         this.offsets = offsets;
         this.lengths = lengths;
         this.video = video;
      }

      int frames() {
         return this.offsets == null ? 0 : this.offsets.length;
      }
   }

   static final class Player implements Runnable {
      final String id;
      final ClipStream.Pack pack;
      final long origin;
      volatile long drawnAt;
      volatile int[] frame;
      volatile int index = -1;
      int shown = -1;
      Object texture;
      int[] scratch;
      private volatile boolean stopped;

      Player(String id, ClipStream.Pack pack) {
         this.id = id;
         this.pack = pack;
         this.origin = System.currentTimeMillis();
         this.drawnAt = this.origin;
      }

      int due(long now) {
         long elapsed = Math.max(0L, now - this.origin);
         int shownRate = Math.min(this.pack.fps, 30);
         long shown = elapsed * shownRate / 1000L;
         return (int)(shown * this.pack.fps / shownRate % this.pack.frames());
      }

      @Override
      public void run() {
         if (this.pack.video) {
            this.runVideo();
         } else {
            try {
               while (!this.stopped && System.currentTimeMillis() - this.drawnAt < 600L) {
                  long now = System.currentTimeMillis();
                  int want = this.due(now);
                  if (want != this.index) {
                     int[] pixels = ClipStream.decode(this.pack, want);
                     if (pixels != null) {
                        this.frame = pixels;
                        this.index = want;
                     }
                  }

                  long next = this.origin + (long)Math.ceil(((now - this.origin) * this.pack.fps / 1000.0 + 1.0) * 1000.0 / this.pack.fps);
                  long sleep = Math.max(1L, next - System.currentTimeMillis());
                  Thread.sleep(Math.min(sleep, 20L));
               }
            } catch (InterruptedException var11) {
               Thread.currentThread().interrupt();
            } finally {
               this.stopped = true;
            }
         }
      }

      private void runVideo() {
         Mpeg1 video = Mpeg1.open(this.pack.bytes);

         try {
            if (video != null) {
               int[][] buffers = new int[3][this.pack.width * this.pack.height];
               int which = 0;
               long decoded = 0L;
               int shownRate = Math.min(this.pack.fps, 30);

               while (!this.stopped && System.currentTimeMillis() - this.drawnAt < 600L) {
                  long now = System.currentTimeMillis();
                  long shown = Math.max(0L, now - this.origin) * shownRate / 1000L;
                  long want = shown * this.pack.fps / shownRate;

                  while (decoded <= want && !this.stopped) {
                     int[] out = decoded == want ? buffers[which] : null;
                     if (!video.next(out)) {
                        video.restart();
                        if (!video.next(out)) {
                           return;
                        }
                     }

                     decoded++;
                     if (out != null) {
                        this.frame = out;
                        this.index = (int)(want & 2147483647L);
                        which = (which + 1) % buffers.length;
                     }
                  }

                  long next = this.origin + (long)Math.ceil((shown + 1L) * 1000.0 / shownRate);
                  Thread.sleep(Math.max(1L, Math.min(40L, next - System.currentTimeMillis())));
               }
            }
         } catch (InterruptedException var18) {
            Thread.currentThread().interrupt();
         } finally {
            this.stopped = true;
         }
      }

      boolean running() {
         return !this.stopped;
      }

      void stop() {
         this.stopped = true;
      }
   }
}
