package net.millida.core.hud.visual.photo;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.moments.SessionLog;
import net.millida.core.i18n.Lang;
import net.millida.core.platform.ModLogger;

public final class PhotoSession {
   public static final String FILTER = "filter";
   public static final String FRAME = "frame";
   public static final String FORMAT = "format";
   public static final String CAPTION = "caption";
   public static final String STAMP = "stamp";
   public static final String FRONT = "front";
   public static final int KEY_ENTER = 257;
   public static final int KEY_PAD_ENTER = 335;
   public static final int KEY_RIGHT = 262;
   public static final int KEY_LEFT = 263;
   public static final int KEY_DOWN = 264;
   public static final int KEY_UP = 265;
   public static final int KEY_PAGE_UP = 266;
   public static final int KEY_PAGE_DOWN = 267;
   public static final int KEY_HOME = 268;
   public static final int KEY_END = 269;
   public static final String POSE_REPEAT = "poseRepeat";
   static final float DEGREES_PER_UNIT = 0.15F;
   static final float PITCH_LIMIT = 89.0F;
   static final float FRONT_PITCH = 12.0F;
   static final float BACK_PITCH = 20.0F;
   static final long STALE_MS = 1000L;
   static final float FOLLOW_PER_SECOND = 12.0F;
   static final float MAX_FRAME_SECONDS = 0.1F;
   private static final boolean[] HELD = new boolean[8];
   private static final ConcurrentLinkedQueue<Object[]> RESULTS = new ConcurrentLinkedQueue<>();
   private static volatile boolean orbiting;
   private static volatile long tickedAt = Long.MIN_VALUE;
   private static volatile String filter = "none";
   private static float yaw;
   private static float pitch;
   private static float shownYaw;
   private static float shownPitch;
   private static long shownAt = Long.MIN_VALUE;

   private PhotoSession() {
   }

   public static boolean orbiting() {
      return orbiting && fresh() && (HudHooks.active("photo_mode") || HudHooks.active("speclook"));
   }

   private static boolean fresh() {
      long at = tickedAt;
      long now = System.currentTimeMillis();
      return at != Long.MIN_VALUE && now - at <= 1000L && now >= at;
   }

   public static synchronized boolean turn(double yawUnits, double pitchUnits, boolean invertPitch) {
      if (!orbiting()) {
         return false;
      } else {
         yaw += (float)(yawUnits * 0.15F);
         pitch = clamp(pitch + (invertPitch ? -1.0F : 1.0F) * (float)(pitchUnits * 0.15F));
         return true;
      }
   }

   public static synchronized float[] camera() {
      if (!orbiting()) {
         return null;
      } else {
         long nanos = System.nanoTime();
         if (shownAt == Long.MIN_VALUE) {
            shownYaw = yaw;
            shownPitch = pitch;
         } else {
            float seconds = Math.max(0.0F, Math.min(0.1F, (float)(nanos - shownAt) / 1.0E9F));
            float share = 1.0F - (float)Math.exp(-12.0F * seconds);
            shownYaw = shownYaw + wrap(yaw - shownYaw) * share;
            shownPitch = shownPitch + (pitch - shownPitch) * share;
         }

         shownAt = nanos;
         return new float[]{shownYaw, shownPitch};
      }
   }

   static float wrap(float degrees) {
      float value = degrees % 360.0F;
      if (value >= 180.0F) {
         value -= 360.0F;
      }

      if (value < -180.0F) {
         value += 360.0F;
      }

      return value;
   }

   public static float desaturation() {
      return orbiting() ? PhotoLook.desaturation(filter) : 0.0F;
   }

   public static boolean shooting() {
      return Shutter.pending();
   }

   static boolean orbitAllowed(Hud hud) {
      HudModule freelook = hud.registry().get("freelook");
      return freelook != null && hud.available(freelook) && !hud.blockedByServer(freelook);
   }

   public static void tick(Hud hud, ModuleState state, HudSnapshot game, long now) {
      boolean live = orbiting && fresh();
      tickedAt = System.currentTimeMillis();
      filter = state.text("filter");
      drain(hud);
      Shutter.cancelStale(now);
      boolean dead = game.health > -0.5F && game.health <= 0.0F;
      if (game.inWorld && !dead) {
         boolean allowed = orbitAllowed(hud);
         PhotoCamera.solo(game.server == null);
         if (!live) {
            PhotoCamera.reset();
         }

         synchronized (PhotoSession.class) {
            if (!live && allowed) {
               boolean front = state.bool("front");
               yaw = game.yaw + (front ? 180.0F : 0.0F);
               pitch = front ? 12.0F : 20.0F;
               shownYaw = game.yaw;
               shownPitch = game.pitch;
               shownAt = System.nanoTime();
            }

            orbiting = allowed;
         }

         keys(hud, state, game, now);
         PhotoFolder.poll(hud, game, now, true);
         PhotoPoses.repeat(now, state.integer("poseRepeat") * 1000L);
      } else {
         leave(hud, state);
      }
   }

   public static boolean tickFree(Hud hud, ModuleState state, HudSnapshot game, long now) {
      boolean live = orbiting && fresh();
      tickedAt = System.currentTimeMillis();
      filter = "none";
      boolean dead = game.health > -0.5F && game.health <= 0.0F;
      if (game.inWorld && !dead && game.server == null) {
         PhotoCamera.solo(true);
         if (!live) {
            PhotoCamera.reset();
            PhotoCamera.free();
         }

         synchronized (PhotoSession.class) {
            if (!live) {
               yaw = game.yaw;
               pitch = game.pitch;
               shownYaw = game.yaw;
               shownPitch = game.pitch;
               shownAt = System.nanoTime();
            }

            orbiting = true;
            return true;
         }
      } else {
         leave(hud, state);
         return false;
      }
   }

   public static void idle() {
      if (orbiting && !orbiting()) {
         stopped();
      }
   }

   public static void stopped() {
      orbiting = false;
      PhotoCamera.reset();
      PhotoPoses.clear();
      tickedAt = Long.MIN_VALUE;

      for (int i = 0; i < HELD.length; i++) {
         HELD[i] = false;
      }
   }

   private static void leave(Hud hud, ModuleState state) {
      stopped();
      if (state.enabled()) {
         state.enabled(false);
         hud.save();
      }
   }

   private static void keys(Hud hud, ModuleState state, HudSnapshot game, long now) {
      boolean free = !game.screenOpen;
      if (pressed(0, free && (hud.glfwDown(257) || hud.glfwDown(335)))) {
         shoot(hud, state, game, now);
      }

      if (pressed(1, free && hud.glfwDown(262))) {
         cycle(hud, state, "filter", PhotoLook.FILTERS, 1);
      }

      if (pressed(2, free && hud.glfwDown(263))) {
         cycle(hud, state, "filter", PhotoLook.FILTERS, -1);
      }

      if (pressed(3, free && (hud.glfwDown(265) || hud.glfwDown(264)))) {
         cycle(hud, state, "frame", PhotoLook.FRAMES, hud.glfwDown(265) ? -1 : 1);
      }

      if (pressed(4, free && hud.glfwDown(268))) {
         camera(hud);
      }

      if (pressed(5, free && hud.glfwDown(267))) {
         pose(hud, 1, now);
      }

      if (pressed(6, free && hud.glfwDown(266))) {
         pose(hud, -1, now);
      }

      if (pressed(7, free && hud.glfwDown(269))) {
         PhotoPoses.clear();
      }
   }

   private static void camera(Hud hud) {
      String mode = PhotoCamera.cycle();
      if (mode == null) {
         hud.feed()
            .post(
               57534,
               Lang.or("module.photo_mode.camera_orbit", "Облёт вокруг игрока"),
               Lang.or("module.photo_mode.camera_solo", "Свободная и изометрическая камера - только в одиночной игре"),
               false
            );
      } else {
         String title = "free".equals(mode)
            ? Lang.or("module.photo_mode.camera_free", "Свободная камера")
            : ("iso".equals(mode) ? Lang.or("module.photo_mode.camera_iso", "Изометрия") : Lang.or("module.photo_mode.camera_orbit", "Облёт вокруг игрока"));
         String detail = "free".equals(mode)
            ? Lang.or("module.photo_mode.camera_free_hint", "WASD, пробел и Shift - полёт, Ctrl - быстрее")
            : Lang.or("module.photo_mode.camera_hint", "Мышь поворачивает камеру");
         hud.feed().post(57534, title, detail, true);
      }
   }

   private static void pose(Hud hud, int direction, long now) {
      if (PhotoPoses.ready()) {
         CosmeticItem item = PhotoPoses.step(direction, now);
         if (item == null) {
            hud.feed()
               .post(
                  57815,
                  Lang.or("module.photo_mode.no_poses", "Нет эмоций для позы"),
                  Lang.or("module.photo_mode.no_poses_hint", "Эмоции из гардероба становятся позами"),
                  false
               );
         } else {
            hud.feed().post(57815, Lang.or("module.photo_mode.pose", "Поза"), item.name(), true);
         }
      }
   }

   private static boolean pressed(int slot, boolean down) {
      boolean was = HELD[slot];
      HELD[slot] = down;
      return down && !was;
   }

   private static void cycle(Hud hud, ModuleState state, String option, String[] list, int step) {
      state.set(option, PhotoLook.next(list, state.text(option), step));
      hud.save();
   }

   static void shoot(Hud hud, ModuleState state, HudSnapshot game, long now) {
      if (!Shutter.ready()) {
         hud.feed()
            .post(
               57633,
               Lang.or("module.photo_mode.no_shutter", "Снимок недоступен"),
               Lang.or("module.photo_mode.no_shutter_hint", "Нажмите F2, чтобы сохранить кадр игрой"),
               false
            );
      } else {
         final PhotoDevelop.Job job = new PhotoDevelop.Job();
         job.raw = PhotoFolder.raw();
         job.filter = state.text("filter");
         job.frame = state.text("frame");
         job.format = state.text("format");
         job.caption = clean(state.text("caption"));
         job.stamp = state.bool("stamp") ? stamp(game.server, now) : "";
         if (job.raw == null) {
            fail(PhotoFolder.folder().toString());
         } else {
            Shutter.request(job.raw, new Shutter.Taken() {
               @Override
               public void taken(boolean ok, String error, int width, int height) {
                  if (!ok) {
                     PhotoSession.fail(error);
                  } else {
                     PhotoDevelop.submit(job, new PhotoDevelop.Done() {
                        @Override
                        public void done(File photo, String problem) {
                           if (photo == null) {
                              PhotoSession.fail(problem);
                           } else {
                              PhotoSession.RESULTS.add(new Object[]{photo, null});
                           }
                        }
                     });
                  }
               }
            }, now);
         }
      }
   }

   private static void fail(String problem) {
      RESULTS.add(new Object[]{null, problem == null ? "" : problem});
   }

   private static void drain(Hud hud) {
      Object[] result;
      while ((result = RESULTS.poll()) != null) {
         File photo = (File)result[0];
         if (photo != null) {
            SessionLog.client().photo(photo);
            PhotoFolder.offer(System.currentTimeMillis());
            hud.feed()
               .post(57722, Lang.or("module.photo_mode.saved_open", "Снимок сохранён · {0}: открыть папку").replace("{0}", "O"), photo.getAbsolutePath(), true);
         } else {
            ModLogger logger = HudHooks.logger();
            if (logger != null) {
               logger.warn("Millida photo mode: the picture was not saved: " + result[1]);
            }

            hud.feed()
               .post(
                  57633,
                  Lang.or("module.photo_mode.failed", "Снимок не сохранился"),
                  Lang.or("module.photo_mode.failed_hint", "Проверьте место на диске и попробуйте ещё раз"),
                  false
               );
         }
      }
   }

   static String stamp(String server, long now) {
      String date = new SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).format(new Date(now));
      return server != null && !server.trim().isEmpty() ? date + " · " + server.trim() : date;
   }

   static String clean(String caption) {
      if (caption == null) {
         return "";
      } else {
         StringBuilder out = new StringBuilder(caption.length());

         for (int i = 0; i < caption.length(); i++) {
            char c = caption.charAt(i);
            if (!Character.isISOControl(c)) {
               out.append(c);
            }
         }

         return out.toString().trim();
      }
   }

   static float clamp(float value) {
      return Math.max(-89.0F, Math.min(89.0F, value));
   }
}
