package net.millida.core.hud.view;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.imageio.ImageIO;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

final class ModuleClips {
   static final String BASE = "https://cdn.millida.net/mod/visuals/";
   static final String BASE_PROPERTY = "millida.visuals.clips";
   static final String RESOURCES = "/assets/millida/visuals/clips/";
   static final String MANIFEST = "manifest.json";
   static final int MAX_SHEET_BYTES = 3145728;
   static final int MAX_PACK_BYTES = 10485760;
   static final int MAX_STILL_BYTES = 524288;
   static final int MAX_POSTER_BYTES = 262144;
   static final int POSTERS_KEPT = 8;
   static final long CACHE_LIMIT = 157286400L;
   static final int MAX_MANIFEST_BYTES = 262144;
   static final int MAX_SHEET_SIDE = 4096;
   static final int MAX_FRAMES = 48;
   static final int STILL_SIDE = 96;
   static final int STILL_WIDE_W = 192;
   static final int STILL_WIDE_H = 108;
   static final int DEFAULT_COLS = 6;
   static final int DEFAULT_ROWS = 6;
   static final int DEFAULT_FPS = 12;
   static final int CLIPS_KEPT = 3;
   static final int SLOTS_PER_SIZE = 3;
   static final long RETRY_MILLIS = 60000L;
   private static final ModuleClips INSTANCE = new ModuleClips();
   private final Map<String, ModuleClips.Entry> entries = new ConcurrentHashMap<>();
   private final Map<String, ModuleClips.Clip> clips = new LinkedHashMap<>(4, 0.75F, true);
   private final Map<String, int[]> stills = new ConcurrentHashMap<>();
   private final Map<String, int[]> wideStills = new ConcurrentHashMap<>();
   private final Map<String, int[]> cropped = new LinkedHashMap<String, int[]>(16, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(java.util.Map.Entry<String, int[]> eldest) {
         return this.size() > 96;
      }
   };
   private final Map<String, ClipStream.Pack> packs = new LinkedHashMap<>(4, 0.75F, true);
   private final Map<String, ModuleClips.Poster> posters = new LinkedHashMap<String, ModuleClips.Poster>(8, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(java.util.Map.Entry<String, ModuleClips.Poster> eldest) {
         return this.size() > 8;
      }
   };
   private final AtomicBoolean prefetched = new AtomicBoolean();
   private final Map<String, Long> failed = new ConcurrentHashMap<>();
   private final Map<String, Boolean> pending = new ConcurrentHashMap<>();
   private final Map<String, List<ModuleClips.Slot>> slots = new HashMap<>();
   private volatile boolean manifestRead;
   private ExecutorService worker;

   private ModuleClips() {
   }

   static ModuleClips get() {
      return INSTANCE;
   }

   synchronized void reset() {
      this.manifestRead = false;
      this.entries.clear();
      synchronized (this.clips) {
         this.clips.clear();
      }

      this.stills.clear();
      this.wideStills.clear();
      this.failed.clear();
      this.cropped.clear();
      synchronized (this.posters) {
         this.posters.clear();
      }

      this.prefetched.set(false);
      synchronized (this.packs) {
         this.packs.clear();
      }

      ClipStream.get().stopAll();
   }

   boolean draw(HudCanvas canvas, String moduleId, float x, float y, float w, float h, float radius, long now) {
      ModuleClips.Entry entry = this.entries.get(moduleId);
      if (entry != null && (entry.pack != null || entry.poster != null)) {
         if (entry.pack != null) {
            ClipStream.Pack pack;
            synchronized (this.packs) {
               pack = this.packs.get(moduleId);
            }

            if (pack == null) {
               if (entry.poster != null && !this.hasPoster(moduleId)) {
                  this.request(moduleId, 'p');
               }

               this.request(moduleId, 'c');
            } else if (ClipStream.get().draw(canvas, moduleId, pack, x, y, w, h, radius, now)) {
               return true;
            }
         }

         if (this.poster(canvas, moduleId, x, y, w, h, radius)) {
            return true;
         }
      }

      ModuleClips.Clip clip = this.clip(moduleId);
      if (clip != null && !(w <= 0.0F) && !(h <= 0.0F) && clip.frames.length != 0) {
         int index = (int)(Math.max(0L, now) * clip.fps / 1000L % clip.frames.length);
         float aspect = w / h;
         int cw;
         int ch;
         if ((float)clip.width / clip.height > aspect) {
            ch = clip.height;
            cw = Math.max(1, Math.min(clip.width, Math.round(clip.height * aspect)));
         } else {
            cw = clip.width;
            ch = Math.max(1, Math.min(clip.height, Math.round(clip.width / aspect)));
         }

         int cut = Math.max(0, Math.round(radius / w * cw));
         String size = cw + "x" + ch + ":" + cut;
         ModuleClips.Slot slot = this.slot(size, moduleId);
         String frameKey = moduleId + "#" + index;
         if (slot.texture == null || !frameKey.equals(slot.shown)) {
            int[] pixels = crop(clip.frames[index], clip.width, (clip.width - cw) / 2, (clip.height - ch) / 2, cw, ch);
            mask(pixels, cw, ch, cut, Gfx.cutCorners);
            String key = "millida-clip-" + size + "-" + this.slots.get(size).indexOf(slot);
            if (slot.texture == null || !canvas.textureUpdate(slot.texture, key, cw, ch, pixels)) {
               slot.texture = canvas.texture(key, cw, ch, pixels);
            }

            slot.shown = slot.texture == null ? null : frameKey;
         }

         if (slot.texture == null) {
            return false;
         } else {
            int scale = Math.max(1, canvas.guiScale());
            canvas.push();
            canvas.scale(1.0F / scale);
            boolean drawn = canvas.image(slot.texture, Math.round(x * scale), Math.round(y * scale), Math.round(w * scale), Math.round(h * scale), Gfx.fade(-1));
            canvas.pop();
            return drawn;
         }
      } else {
         return false;
      }
   }

   boolean still(HudCanvas canvas, String moduleId, float x, float y, float size, float radius) {
      int[] pixels = this.stills.get(moduleId);
      if (pixels == null) {
         this.request(moduleId, false);
         return false;
      } else {
         String key = "clip.still." + moduleId;
         return Gfx.cutCorners
            ? Gfx.notchedPicture(canvas, key, pixels, 96, 96, x, y, size, radius * 0.5F)
            : Gfx.picture(canvas, key, pixels, 96, 96, x, y, size, radius);
      }
   }

   boolean stillCover(HudCanvas canvas, String moduleId, float x, float y, float w, float h, float radius) {
      int[] wide = this.wideStills.get(moduleId);
      if (wide != null && !(w <= 0.0F) && !(h <= 0.0F)) {
         float aspect = w / h;
         int cw;
         int ch;
         if (1.7777778F > aspect) {
            ch = 108;
            cw = Math.max(1, Math.min(192, Math.round(108.0F * aspect)));
         } else {
            cw = 192;
            ch = Math.max(1, Math.min(108, Math.round(192.0F / aspect)));
         }

         int cut = Math.max(0, Math.round(radius / w * cw));
         String key = "clip.wide." + moduleId + "." + cw + "x" + ch + "." + cut + (Gfx.cutCorners ? "n" : "r");
         int[] pixels = this.cropped.get(key);
         if (pixels == null) {
            pixels = crop(wide, 192, (192 - cw) / 2, (108 - ch) / 2, cw, ch);
            mask(pixels, cw, ch, cut, Gfx.cutCorners);
            this.cropped.put(key, pixels);
         }

         return Gfx.image(canvas, key, pixels, cw, ch, x, y, w, h);
      } else {
         this.request(moduleId, false);
         return false;
      }
   }

   boolean poster(HudCanvas canvas, String moduleId, float x, float y, float w, float h, float radius) {
      ModuleClips.Poster poster;
      synchronized (this.posters) {
         poster = this.posters.get(moduleId);
      }

      if (poster != null && !(w <= 0.0F) && !(h <= 0.0F)) {
         float aspect = w / h;
         int cw;
         int ch;
         if ((float)poster.width / poster.height > aspect) {
            ch = poster.height;
            cw = Math.max(1, Math.min(poster.width, Math.round(poster.height * aspect)));
         } else {
            cw = poster.width;
            ch = Math.max(1, Math.min(poster.height, Math.round(poster.width / aspect)));
         }

         int cut = Math.max(0, Math.round(radius / w * cw));
         String key = "clip.poster." + moduleId + "." + cw + "x" + ch + "." + cut + (Gfx.cutCorners ? "n" : "r");
         int[] pixels = this.cropped.get(key);
         if (pixels == null) {
            pixels = crop(poster.pixels, poster.width, (poster.width - cw) / 2, (poster.height - ch) / 2, cw, ch);
            mask(pixels, cw, ch, cut, Gfx.cutCorners);
            this.cropped.put(key, pixels);
         }

         return Gfx.image(canvas, key, pixels, cw, ch, x, y, w, h);
      } else {
         ModuleClips.Entry entry = this.entries.get(moduleId);
         if (entry != null && entry.poster != null) {
            this.request(moduleId, 'p');
         }

         return false;
      }
   }

   private boolean hasPoster(String moduleId) {
      synchronized (this.posters) {
         return this.posters.containsKey(moduleId);
      }
   }

   void prefetch(List<String> ids) {
      if (ids != null && !ids.isEmpty() && base() != null && this.prefetched.compareAndSet(false, true)) {
         Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
               try {
                  ModuleClips.this.readManifests();

                  for (String id : ids) {
                     ModuleClips.Entry entry = ModuleClips.this.entries.get(id);
                     if (entry != null && entry.remote) {
                        ModuleClips.this.fetch(entry.poster, entry.posterSha, true, 262144);
                        ModuleClips.this.fetch(entry.pack, entry.packSha, true, 10485760);
                     }
                  }
               } catch (RuntimeException var4) {
               }
            }
         }, "millida-visuals-prefetch");
         thread.setDaemon(true);
         thread.setPriority(1);
         thread.start();
      }
   }

   boolean known(String moduleId) {
      return this.entries.containsKey(moduleId);
   }

   private ModuleClips.Clip clip(String moduleId) {
      synchronized (this.clips) {
         ModuleClips.Clip clip = this.clips.get(moduleId);
         if (clip != null) {
            return clip;
         }
      }

      this.request(moduleId, true);
      return null;
   }

   private ModuleClips.Slot slot(String size, String owner) {
      List<ModuleClips.Slot> list = this.slots.get(size);
      if (list == null) {
         list = new ArrayList<>();
         this.slots.put(size, list);
      }

      long now = System.nanoTime();
      ModuleClips.Slot oldest = null;

      for (ModuleClips.Slot slot : list) {
         if (owner.equals(slot.owner)) {
            slot.used = now;
            return slot;
         }

         if (oldest == null || slot.used < oldest.used) {
            oldest = slot;
         }
      }

      ModuleClips.Slot slot = list.size() >= 3 && oldest != null ? oldest : new ModuleClips.Slot();
      if (slot != oldest) {
         list.add(slot);
      }

      slot.owner = owner;
      slot.shown = null;
      slot.used = now;
      return slot;
   }

   private void request(String moduleId, boolean clip) {
      this.request(moduleId, (char)(clip ? 'c' : 's'));
   }

   private void request(String moduleId, char kind) {
      if (moduleId != null) {
         final String key = kind + ":" + moduleId;
         Long when = this.failed.get(key);
         if (when == null || System.currentTimeMillis() - when >= 60000L) {
            if (this.pending.putIfAbsent(key, Boolean.TRUE) == null) {
               this.worker()
                  .execute(
                     new Runnable() {
                        @Override
                        public void run() {
                           try {
                              ModuleClips.this.readManifests();
                              boolean done = kind == 'c'
                                 ? ModuleClips.this.loadClip(moduleId)
                                 : (kind == 'p' ? ModuleClips.this.loadPoster(moduleId) : ModuleClips.this.loadStill(moduleId));
                              if (done) {
                                 ModuleClips.this.failed.remove(key);
                              } else {
                                 ModuleClips.this.failed.put(key, System.currentTimeMillis());
                              }
                           } catch (RuntimeException var5) {
                              ModuleClips.this.failed.put(key, System.currentTimeMillis());
                           } finally {
                              ModuleClips.this.pending.remove(key);
                           }
                        }
                     }
                  );
            }
         }
      }
   }

   private synchronized ExecutorService worker() {
      if (this.worker == null) {
         this.worker = Executors.newSingleThreadExecutor(new ThreadFactory() {
            @Override
            public Thread newThread(Runnable task) {
               Thread thread = new Thread(task, "millida-visuals-clips");
               thread.setDaemon(true);
               thread.setPriority(1);
               return thread;
            }
         });
      }

      return this.worker;
   }

   private static String base() {
      String custom = System.getProperty("millida.visuals.clips");
      if (custom == null || custom.trim().isEmpty()) {
         return "https://cdn.millida.net/mod/visuals/";
      } else if ("off".equalsIgnoreCase(custom.trim())) {
         return null;
      } else {
         return custom.endsWith("/") ? custom : custom + "/";
      }
   }

   private static File cacheDir() {
      HudHooks.Sources sources = HudHooks.sources();
      File data = sources == null ? null : sources.dataDir();
      return data == null ? null : new File(data, "visuals" + File.separator + "clips");
   }

   private void readManifests() {
      if (!this.manifestRead) {
         this.manifestRead = true;
         byte[] own = resource("manifest.json", 262144);
         if (own != null) {
            this.parse(own, false);
         }

         String base = base();
         File cache = cacheDir();
         if (cache != null) {
            File saved = new File(cache, "manifest.json");
            byte[] fresh = base == null ? null : download(base + "manifest.json", 262144);
            if (fresh != null && this.parse(fresh, true)) {
               write(saved, fresh);
            } else if (saved.isFile()) {
               byte[] old = readFile(saved, 262144);
               if (old != null) {
                  this.parse(old, true);
               }
            }
         }
      }
   }

   boolean parse(byte[] json, boolean remote) {
      JsonValue root;
      try {
         root = Json.parse(new String(json, "UTF-8"));
      } catch (Exception var17) {
         return false;
      }

      JsonValue list = root == null ? null : root.get("clips");
      if (list != null && list.isObject()) {
         for (String id : list.keys()) {
            JsonValue item = list.get(id);
            String sheet = safeName(item.get("sheet").asString(null));
            String still = safeName(item.get("still").asString(null));
            String pack = safeName(item.get("pack").asString(null));
            String poster = safeName(item.get("poster").asString(null));
            if (id.equals(safeName(id)) && (sheet != null || still != null || pack != null || poster != null)) {
               int cols = clamp(item.get("cols").asInt(6), 1, 16);
               int rows = clamp(item.get("rows").asInt(6), 1, 16);
               int frames = clamp(item.get("frames").asInt(cols * rows), 1, Math.min(48, cols * rows));
               int fps = clamp(item.get("fps").asInt(12), 1, 30);
               ModuleClips.Entry entry = new ModuleClips.Entry(
                  sheet, still, item.get("sheetSha").asString(null), item.get("stillSha").asString(null), frames, fps, cols, rows, remote
               );
               entry.pack = pack;
               entry.packSha = item.get("packSha").asString(null);
               entry.poster = poster;
               entry.posterSha = item.get("posterSha").asString(null);
               this.entries.put(id, entry);
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static String safeName(String name) {
      if (name != null && !name.isEmpty() && name.length() <= 96) {
         for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            boolean fine = c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c >= '0' && c <= '9' || c == '_' || c == '-' || c == '.';
            if (!fine) {
               return null;
            }
         }

         return name.startsWith(".") ? null : name;
      } else {
         return null;
      }
   }

   private static int clamp(int value, int min, int max) {
      return Math.max(min, Math.min(max, value));
   }

   private byte[] fetch(String name, String sha, boolean remote, int limit) {
      if (name == null) {
         return null;
      } else {
         byte[] own = resource(name, limit);
         if (own != null) {
            return own;
         } else {
            File cache = cacheDir();
            if (cache != null) {
               File saved = new File(cache, name);
               if (saved.isFile()) {
                  byte[] bytes = readFile(saved, limit);
                  if (bytes != null && matches(bytes, sha)) {
                     saved.setLastModified(System.currentTimeMillis());
                     return bytes;
                  }
               }
            }

            String base = base();
            if (remote && base != null && cache != null) {
               byte[] fresh = download(base + name, limit);
               if (fresh != null && matches(fresh, sha)) {
                  write(new File(cache, name), fresh);
                  return fresh;
               } else {
                  return null;
               }
            } else {
               return null;
            }
         }
      }
   }

   private boolean loadClip(String moduleId) {
      ModuleClips.Entry entry = this.entries.get(moduleId);
      if (entry != null && entry.pack != null) {
         ClipStream.Pack pack = ClipStream.read(this.fetch(entry.pack, entry.packSha, entry.remote, 10485760));
         if (pack != null) {
            synchronized (this.packs) {
               this.packs.put(moduleId, pack);
               Iterator<String> oldest = this.packs.keySet().iterator();

               while (this.packs.size() > 3 && oldest.hasNext()) {
                  oldest.next();
                  oldest.remove();
               }

               return true;
            }
         }
      }

      if (entry == null) {
         entry = new ModuleClips.Entry(moduleId + ".frames.jpg", moduleId + ".jpg", null, null, 36, 12, 6, 6, false);
      }

      byte[] bytes = this.fetch(entry.sheet, entry.sheetSha, entry.remote, 3145728);
      BufferedImage sheet = decode(bytes);
      if (sheet == null) {
         return false;
      } else {
         ModuleClips.Clip clip = split(sheet, entry.cols, entry.rows, entry.frames, entry.fps);
         if (clip == null) {
            return false;
         } else {
            synchronized (this.clips) {
               this.clips.put(moduleId, clip);
               Iterator<String> oldest = this.clips.keySet().iterator();

               while (this.clips.size() > 3 && oldest.hasNext()) {
                  oldest.next();
                  oldest.remove();
               }

               return true;
            }
         }
      }
   }

   private boolean loadPoster(String moduleId) {
      ModuleClips.Entry entry = this.entries.get(moduleId);
      if (entry != null && entry.poster != null) {
         BufferedImage image = decode(this.fetch(entry.poster, entry.posterSha, entry.remote, 262144));
         if (image == null) {
            return false;
         } else {
            int w = image.getWidth();
            int h = image.getHeight();
            int[] pixels = new int[w * h];
            image.getRGB(0, 0, w, h, pixels, 0, w);
            synchronized (this.posters) {
               this.posters.put(moduleId, new ModuleClips.Poster(w, h, pixels));
               return true;
            }
         }
      } else {
         return false;
      }
   }

   private boolean loadStill(String moduleId) {
      ModuleClips.Entry entry = this.entries.get(moduleId);
      String name = entry == null ? moduleId + ".jpg" : entry.still;
      byte[] bytes = this.fetch(name, entry == null ? null : entry.stillSha, entry != null && entry.remote, 524288);
      BufferedImage image = decode(bytes);
      if (image == null) {
         return false;
      } else {
         this.wideStills.put(moduleId, cover(image, 192, 108));
         this.stills.put(moduleId, square(image, 96));
         return true;
      }
   }

   static ModuleClips.Clip split(BufferedImage sheet, int cols, int rows, int frames, int fps) {
      int fw = sheet.getWidth() / cols;
      int fh = sheet.getHeight() / rows;
      if (fw >= 8 && fh >= 8) {
         int count = Math.min(frames, cols * rows);
         int[][] out = new int[count][];

         for (int i = 0; i < count; i++) {
            int[] argb = new int[fw * fh];
            sheet.getRGB(i % cols * fw, i / cols * fh, fw, fh, argb, 0, fw);

            for (int p = 0; p < argb.length; p++) {
               argb[p] |= -16777216;
            }

            out[i] = argb;
         }

         return new ModuleClips.Clip(fw, fh, fps, out);
      } else {
         return null;
      }
   }

   static int[] square(BufferedImage image, int side) {
      int w = image.getWidth();
      int h = image.getHeight();
      int s = Math.min(w, h);
      int[] src = new int[s * s];
      image.getRGB((w - s) / 2, (h - s) / 2, s, s, src, 0, s);
      int[] out = new int[side * side];

      for (int y = 0; y < side; y++) {
         int y0 = y * s / side;
         int y1 = Math.max(y0 + 1, (y + 1) * s / side);

         for (int x = 0; x < side; x++) {
            int x0 = x * s / side;
            int x1 = Math.max(x0 + 1, (x + 1) * s / side);
            long r = 0L;
            long g = 0L;
            long b = 0L;
            int n = 0;

            for (int yy = y0; yy < y1; yy++) {
               for (int xx = x0; xx < x1; xx++) {
                  int p = src[yy * s + xx];
                  r += p >> 16 & 0xFF;
                  g += p >> 8 & 0xFF;
                  b += p & 0xFF;
                  n++;
               }
            }

            out[y * side + x] = 0xFF000000 | (int)(r / n) << 16 | (int)(g / n) << 8 | (int)(b / n);
         }
      }

      return out;
   }

   static int[] cover(BufferedImage image, int w, int h) {
      float scale = Math.max((float)w / image.getWidth(), (float)h / image.getHeight());
      int sw = Math.max(1, Math.round(w / scale));
      int sh = Math.max(1, Math.round(h / scale));
      BufferedImage cut = image.getSubimage(
         Math.max(0, (image.getWidth() - sw) / 2), Math.max(0, (image.getHeight() - sh) / 2), Math.min(sw, image.getWidth()), Math.min(sh, image.getHeight())
      );
      BufferedImage out = new BufferedImage(w, h, 2);
      Graphics2D g = out.createGraphics();
      g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      g.drawImage(cut, 0, 0, w, h, null);
      g.dispose();
      int[] argb = new int[w * h];
      out.getRGB(0, 0, w, h, argb, 0, w);
      return argb;
   }

   static int[] crop(int[] src, int srcWidth, int x, int y, int w, int h) {
      return crop(src, srcWidth, x, y, w, h, null);
   }

   static int[] crop(int[] src, int srcWidth, int x, int y, int w, int h, int[] into) {
      int[] out = into != null && into.length == w * h ? into : new int[w * h];

      for (int row = 0; row < h; row++) {
         System.arraycopy(src, (y + row) * srcWidth + x, out, row * w, w);
      }

      return out;
   }

   static void mask(int[] argb, int w, int h, int cut, boolean notch) {
      if (cut > 0) {
         int r = Math.min(cut, Math.min(w, h) / 2);

         for (int y = 0; y < r; y++) {
            for (int x = 0; x < r; x++) {
               float alpha;
               if (notch) {
                  alpha = 0.0F;
               } else {
                  float dx = r - x - 0.5F;
                  float dy = r - y - 0.5F;
                  float d = (float)Math.sqrt(dx * dx + dy * dy) - r;
                  alpha = Math.max(0.0F, Math.min(1.0F, 0.5F - d));
                  if (alpha >= 1.0F) {
                     continue;
                  }
               }

               fade(argb, w, x, y, alpha);
               fade(argb, w, w - 1 - x, y, alpha);
               fade(argb, w, x, h - 1 - y, alpha);
               fade(argb, w, w - 1 - x, h - 1 - y, alpha);
            }
         }
      }
   }

   private static void fade(int[] argb, int w, int x, int y, float alpha) {
      int i = y * w + x;
      int a = Math.round((argb[i] >>> 24 & 0xFF) * alpha);
      argb[i] = a << 24 | argb[i] & 16777215;
   }

   private static BufferedImage decode(byte[] bytes) {
      if (bytes == null) {
         return null;
      } else {
         try {
            BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
            return image != null && image.getWidth() <= 4096 && image.getHeight() <= 4096 ? image : null;
         } catch (RuntimeException | IOException var2) {
            return null;
         }
      }
   }

   private static boolean matches(byte[] bytes, String sha) {
      if (sha != null && !sha.isEmpty()) {
         try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(bytes);
            StringBuilder hex = new StringBuilder();

            for (byte b : digest) {
               hex.append(Character.forDigit(b >> 4 & 15, 16)).append(Character.forDigit(b & 15, 16));
            }

            return hex.toString().equalsIgnoreCase(sha.trim());
         } catch (Exception var8) {
            return false;
         }
      } else {
         return true;
      }
   }

   private static byte[] resource(String name, int limit) {
      InputStream in = ModuleClips.class.getResourceAsStream("/assets/millida/visuals/clips/" + name);
      if (in == null) {
         return null;
      } else {
         Object var4;
         try {
            return readAll(in, limit);
         } catch (IOException var8) {
            var4 = null;
         } finally {
            close(in);
         }

         return (byte[])var4;
      }
   }

   private static byte[] readFile(File file, int limit) {
      if (file.length() > limit) {
         return null;
      } else {
         InputStream in = null;

         Object var4;
         try {
            in = new FileInputStream(file);
            return readAll(in, limit);
         } catch (IOException var8) {
            var4 = null;
         } finally {
            close(in);
         }

         return (byte[])var4;
      }
   }

   private static byte[] download(String address, int limit) {
      HttpURLConnection link = null;
      InputStream in = null;

      byte[] offline;
      try {
         link = (HttpURLConnection)new URL(address).openConnection();
         link.setConnectTimeout(6000);
         link.setReadTimeout(12000);
         link.setInstanceFollowRedirects(false);
         link.setRequestProperty("User-Agent", "MillidaMod/visuals");
         if (link.getResponseCode() != 200 || link.getContentLengthLong() > limit) {
            return null;
         }

         in = link.getInputStream();
         offline = readAll(in, limit);
      } catch (RuntimeException | IOException var9) {
         return null;
      } finally {
         close(in);
         if (link != null) {
            link.disconnect();
         }
      }

      return offline;
   }

   private static byte[] readAll(InputStream in, int limit) throws IOException {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      byte[] buffer = new byte[16384];
      int total = 0;

      int read;
      while ((read = in.read(buffer)) != -1) {
         total += read;
         if (total > limit) {
            return null;
         }

         out.write(buffer, 0, read);
      }

      return out.toByteArray();
   }

   private static void write(File file, byte[] bytes) {
      File dir = file.getParentFile();
      if (dir == null || dir.isDirectory() || dir.mkdirs()) {
         File part = new File(file.getPath() + "." + Thread.currentThread().getId() + ".part");
         OutputStream out = null;

         try {
            out = new FileOutputStream(part);
            out.write(bytes);
            out.close();
            out = null;
            if (!file.exists() || file.delete()) {
               if (!part.renameTo(file)) {
                  part.delete();
               } else if (dir != null) {
                  prune(dir, 157286400L, file);
                  return;
               }

               return;
            }
         } catch (IOException var9) {
            part.delete();
            return;
         } finally {
            close(out);
         }
      }
   }

   static void prune(File dir, long limit, File keep) {
      File[] files = dir.listFiles();
      if (files != null) {
         long total = 0L;
         List<File> found = new ArrayList<>();

         for (File each : files) {
            if (each.isFile()) {
               total += each.length();
               found.add(each);
            }
         }

         if (total > limit) {
            Collections.sort(found, new Comparator<File>() {
               public int compare(File a, File b) {
                  return Long.compare(a.lastModified(), b.lastModified());
               }
            });

            for (File eachx : found) {
               if (total <= limit) {
                  break;
               }

               if (!eachx.equals(keep) && !"manifest.json".equals(eachx.getName())) {
                  long length = eachx.length();
                  if (eachx.delete()) {
                     total -= length;
                  }
               }
            }
         }
      }
   }

   private static void close(Closeable closeable) {
      if (closeable != null) {
         try {
            closeable.close();
         } catch (IOException var2) {
         }
      }
   }

   static final class Clip {
      final int width;
      final int height;
      final int fps;
      final int[][] frames;

      Clip(int width, int height, int fps, int[][] frames) {
         this.width = width;
         this.height = height;
         this.fps = fps;
         this.frames = frames;
      }
   }

   static final class Entry {
      final String sheet;
      final String still;
      final String sheetSha;
      final String stillSha;
      final int frames;
      final int fps;
      final int cols;
      final int rows;
      final boolean remote;
      String pack;
      String packSha;
      String poster;
      String posterSha;

      Entry(String sheet, String still, String sheetSha, String stillSha, int frames, int fps, int cols, int rows, boolean remote) {
         this.sheet = sheet;
         this.still = still;
         this.sheetSha = sheetSha;
         this.stillSha = stillSha;
         this.frames = frames;
         this.fps = fps;
         this.cols = cols;
         this.rows = rows;
         this.remote = remote;
      }
   }

   static final class Poster {
      final int width;
      final int height;
      final int[] pixels;

      Poster(int width, int height, int[] pixels) {
         this.width = width;
         this.height = height;
         this.pixels = pixels;
      }
   }

   private static final class Slot {
      Object texture;
      String owner;
      String shown;
      long used;

      private Slot() {
      }
   }
}
