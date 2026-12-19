/*
 * Decompiled with CFR 0.152.
 */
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
import net.millida.core.hud.visual.photo.PhotoCamera;
import net.millida.core.hud.visual.photo.PhotoDevelop;
import net.millida.core.hud.visual.photo.PhotoFolder;
import net.millida.core.hud.visual.photo.PhotoLook;
import net.millida.core.hud.visual.photo.PhotoPoses;
import net.millida.core.hud.visual.photo.Shutter;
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
    static final float DEGREES_PER_UNIT = 0.15f;
    static final float PITCH_LIMIT = 89.0f;
    static final float FRONT_PITCH = 12.0f;
    static final float BACK_PITCH = 20.0f;
    static final long STALE_MS = 1000L;
    static final float FOLLOW_PER_SECOND = 12.0f;
    static final float MAX_FRAME_SECONDS = 0.1f;
    private static final boolean[] HELD = new boolean[8];
    private static final ConcurrentLinkedQueue<Object[]> RESULTS = new ConcurrentLinkedQueue();
    private static volatile boolean orbiting;
    private static volatile long tickedAt;
    private static volatile String filter;
    private static float yaw;
    private static float pitch;
    private static float shownYaw;
    private static float shownPitch;
    private static long shownAt;

    private PhotoSession() {
    }

    public static boolean orbiting() {
        return orbiting && PhotoSession.fresh() && HudHooks.active("photo_mode");
    }

    private static boolean fresh() {
        long at = tickedAt;
        long now = System.currentTimeMillis();
        return at != Long.MIN_VALUE && now - at <= 1000L && now >= at;
    }

    public static synchronized boolean turn(double yawUnits, double pitchUnits, boolean invertPitch) {
        if (!PhotoSession.orbiting()) {
            return false;
        }
        yaw += (float)(yawUnits * (double)0.15f);
        pitch = PhotoSession.clamp(pitch + (invertPitch ? -1.0f : 1.0f) * (float)(pitchUnits * (double)0.15f));
        return true;
    }

    public static synchronized float[] camera() {
        if (!PhotoSession.orbiting()) {
            return null;
        }
        long nanos = System.nanoTime();
        if (shownAt == Long.MIN_VALUE) {
            shownYaw = yaw;
            shownPitch = pitch;
        } else {
            float seconds = Math.max(0.0f, Math.min(0.1f, (float)(nanos - shownAt) / 1.0E9f));
            float share = 1.0f - (float)Math.exp(-12.0f * seconds);
            shownYaw += PhotoSession.wrap(yaw - shownYaw) * share;
            shownPitch += (pitch - shownPitch) * share;
        }
        shownAt = nanos;
        return new float[]{shownYaw, shownPitch};
    }

    static float wrap(float degrees) {
        float value = degrees % 360.0f;
        if (value >= 180.0f) {
            value -= 360.0f;
        }
        if (value < -180.0f) {
            value += 360.0f;
        }
        return value;
    }

    public static float desaturation() {
        return PhotoSession.orbiting() ? PhotoLook.desaturation(filter) : 0.0f;
    }

    public static boolean shooting() {
        return Shutter.pending();
    }

    static boolean orbitAllowed(Hud hud) {
        HudModule freelook = hud.registry().get("freelook");
        return freelook != null && hud.available(freelook) && !hud.blockedByServer(freelook);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void tick(Hud hud, ModuleState state, HudSnapshot game, long now) {
        boolean dead;
        boolean live = orbiting && PhotoSession.fresh();
        tickedAt = System.currentTimeMillis();
        filter = state.text(FILTER);
        PhotoSession.drain(hud);
        Shutter.cancelStale(now);
        boolean bl = dead = game.health > -0.5f && game.health <= 0.0f;
        if (!game.inWorld || dead) {
            PhotoSession.leave(hud, state);
            return;
        }
        boolean allowed = PhotoSession.orbitAllowed(hud);
        PhotoCamera.solo(game.server == null);
        if (!live) {
            PhotoCamera.reset();
        }
        Class<PhotoSession> clazz = PhotoSession.class;
        synchronized (PhotoSession.class) {
            if (!live && allowed) {
                boolean front = state.bool(FRONT);
                yaw = game.yaw + (front ? 180.0f : 0.0f);
                pitch = front ? 12.0f : 20.0f;
                shownYaw = game.yaw;
                shownPitch = game.pitch;
                shownAt = System.nanoTime();
            }
            orbiting = allowed;
            // ** MonitorExit[var8_7] (shouldn't be in output)
            PhotoSession.keys(hud, state, game, now);
            PhotoFolder.poll(hud, game, now, true);
            PhotoPoses.repeat(now, (long)state.integer(POSE_REPEAT) * 1000L);
            return;
        }
    }

    public static void idle() {
        if (orbiting && !PhotoSession.orbiting()) {
            PhotoSession.stopped();
        }
    }

    public static void stopped() {
        orbiting = false;
        PhotoCamera.reset();
        PhotoPoses.clear();
        tickedAt = Long.MIN_VALUE;
        for (int i = 0; i < HELD.length; ++i) {
            PhotoSession.HELD[i] = false;
        }
    }

    private static void leave(Hud hud, ModuleState state) {
        PhotoSession.stopped();
        if (state.enabled()) {
            state.enabled(false);
            hud.save();
        }
    }

    private static void keys(Hud hud, ModuleState state, HudSnapshot game, long now) {
        boolean free = !game.screenOpen;
        if (PhotoSession.pressed(0, free && (hud.glfwDown(257) || hud.glfwDown(335)))) {
            PhotoSession.shoot(hud, state, game, now);
        }
        if (PhotoSession.pressed(1, free && hud.glfwDown(262))) {
            PhotoSession.cycle(hud, state, FILTER, PhotoLook.FILTERS, 1);
        }
        if (PhotoSession.pressed(2, free && hud.glfwDown(263))) {
            PhotoSession.cycle(hud, state, FILTER, PhotoLook.FILTERS, -1);
        }
        if (PhotoSession.pressed(3, free && (hud.glfwDown(265) || hud.glfwDown(264)))) {
            PhotoSession.cycle(hud, state, FRAME, PhotoLook.FRAMES, hud.glfwDown(265) ? -1 : 1);
        }
        if (PhotoSession.pressed(4, free && hud.glfwDown(268))) {
            PhotoSession.camera(hud);
        }
        if (PhotoSession.pressed(5, free && hud.glfwDown(267))) {
            PhotoSession.pose(hud, 1, now);
        }
        if (PhotoSession.pressed(6, free && hud.glfwDown(266))) {
            PhotoSession.pose(hud, -1, now);
        }
        if (PhotoSession.pressed(7, free && hud.glfwDown(269))) {
            PhotoPoses.clear();
        }
    }

    private static void camera(Hud hud) {
        String mode = PhotoCamera.cycle();
        if (mode == null) {
            hud.feed().post(57534, Lang.or("module.photo_mode.camera_orbit", "\u041e\u0431\u043b\u0451\u0442 \u0432\u043e\u043a\u0440\u0443\u0433 \u0438\u0433\u0440\u043e\u043a\u0430"), Lang.or("module.photo_mode.camera_solo", "\u0421\u0432\u043e\u0431\u043e\u0434\u043d\u0430\u044f \u0438 \u0438\u0437\u043e\u043c\u0435\u0442\u0440\u0438\u0447\u0435\u0441\u043a\u0430\u044f \u043a\u0430\u043c\u0435\u0440\u0430 - \u0442\u043e\u043b\u044c\u043a\u043e \u0432 \u043e\u0434\u0438\u043d\u043e\u0447\u043d\u043e\u0439 \u0438\u0433\u0440\u0435"), false);
            return;
        }
        String title = "free".equals(mode) ? Lang.or("module.photo_mode.camera_free", "\u0421\u0432\u043e\u0431\u043e\u0434\u043d\u0430\u044f \u043a\u0430\u043c\u0435\u0440\u0430") : ("iso".equals(mode) ? Lang.or("module.photo_mode.camera_iso", "\u0418\u0437\u043e\u043c\u0435\u0442\u0440\u0438\u044f") : Lang.or("module.photo_mode.camera_orbit", "\u041e\u0431\u043b\u0451\u0442 \u0432\u043e\u043a\u0440\u0443\u0433 \u0438\u0433\u0440\u043e\u043a\u0430"));
        String detail = "free".equals(mode) ? Lang.or("module.photo_mode.camera_free_hint", "WASD, \u043f\u0440\u043e\u0431\u0435\u043b \u0438 Shift - \u043f\u043e\u043b\u0451\u0442, Ctrl - \u0431\u044b\u0441\u0442\u0440\u0435\u0435") : Lang.or("module.photo_mode.camera_hint", "\u041c\u044b\u0448\u044c \u043f\u043e\u0432\u043e\u0440\u0430\u0447\u0438\u0432\u0430\u0435\u0442 \u043a\u0430\u043c\u0435\u0440\u0443");
        hud.feed().post(57534, title, detail, true);
    }

    private static void pose(Hud hud, int direction, long now) {
        if (!PhotoPoses.ready()) {
            return;
        }
        CosmeticItem item = PhotoPoses.step(direction, now);
        if (item == null) {
            hud.feed().post(57815, Lang.or("module.photo_mode.no_poses", "\u041d\u0435\u0442 \u044d\u043c\u043e\u0446\u0438\u0439 \u0434\u043b\u044f \u043f\u043e\u0437\u044b"), Lang.or("module.photo_mode.no_poses_hint", "\u042d\u043c\u043e\u0446\u0438\u0438 \u0438\u0437 \u0433\u0430\u0440\u0434\u0435\u0440\u043e\u0431\u0430 \u0441\u0442\u0430\u043d\u043e\u0432\u044f\u0442\u0441\u044f \u043f\u043e\u0437\u0430\u043c\u0438"), false);
            return;
        }
        hud.feed().post(57815, Lang.or("module.photo_mode.pose", "\u041f\u043e\u0437\u0430"), item.name(), true);
    }

    private static boolean pressed(int slot, boolean down) {
        boolean was = HELD[slot];
        PhotoSession.HELD[slot] = down;
        return down && !was;
    }

    private static void cycle(Hud hud, ModuleState state, String option, String[] list, int step) {
        state.set(option, PhotoLook.next(list, state.text(option), step));
        hud.save();
    }

    static void shoot(Hud hud, ModuleState state, HudSnapshot game, long now) {
        if (!Shutter.ready()) {
            hud.feed().post(57633, Lang.or("module.photo_mode.no_shutter", "\u0421\u043d\u0438\u043c\u043e\u043a \u043d\u0435\u0434\u043e\u0441\u0442\u0443\u043f\u0435\u043d"), Lang.or("module.photo_mode.no_shutter_hint", "\u041d\u0430\u0436\u043c\u0438\u0442\u0435 F2, \u0447\u0442\u043e\u0431\u044b \u0441\u043e\u0445\u0440\u0430\u043d\u0438\u0442\u044c \u043a\u0430\u0434\u0440 \u0438\u0433\u0440\u043e\u0439"), false);
            return;
        }
        final PhotoDevelop.Job job = new PhotoDevelop.Job();
        job.raw = PhotoFolder.raw();
        job.filter = state.text(FILTER);
        job.frame = state.text(FRAME);
        job.format = state.text(FORMAT);
        job.caption = PhotoSession.clean(state.text(CAPTION));
        String string = job.stamp = state.bool(STAMP) ? PhotoSession.stamp(game.server, now) : "";
        if (job.raw == null) {
            PhotoSession.fail(PhotoFolder.folder().toString());
            return;
        }
        Shutter.request(job.raw, new Shutter.Taken(){

            @Override
            public void taken(boolean ok, String error, int width, int height) {
                if (!ok) {
                    PhotoSession.fail(error);
                    return;
                }
                PhotoDevelop.submit(job, new PhotoDevelop.Done(){

                    @Override
                    public void done(File photo, String problem) {
                        if (photo == null) {
                            PhotoSession.fail(problem);
                        } else {
                            RESULTS.add(new Object[]{photo, null});
                        }
                    }
                });
            }
        }, now);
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
                hud.feed().post(57722, Lang.or("module.photo_mode.saved_open", "\u0421\u043d\u0438\u043c\u043e\u043a \u0441\u043e\u0445\u0440\u0430\u043d\u0451\u043d \u00b7 {0}: \u043e\u0442\u043a\u0440\u044b\u0442\u044c \u043f\u0430\u043f\u043a\u0443").replace("{0}", "O"), photo.getAbsolutePath(), true);
                continue;
            }
            ModLogger logger = HudHooks.logger();
            if (logger != null) {
                logger.warn("FabiClient photo mode: the picture was not saved: " + result[1]);
            }
            hud.feed().post(57633, Lang.or("module.photo_mode.failed", "\u0421\u043d\u0438\u043c\u043e\u043a \u043d\u0435 \u0441\u043e\u0445\u0440\u0430\u043d\u0438\u043b\u0441\u044f"), Lang.or("module.photo_mode.failed_hint", "\u041f\u0440\u043e\u0432\u0435\u0440\u044c\u0442\u0435 \u043c\u0435\u0441\u0442\u043e \u043d\u0430 \u0434\u0438\u0441\u043a\u0435 \u0438 \u043f\u043e\u043f\u0440\u043e\u0431\u0443\u0439\u0442\u0435 \u0435\u0449\u0451 \u0440\u0430\u0437"), false);
        }
    }

    static String stamp(String server, long now) {
        String date = new SimpleDateFormat("dd.MM.yyyy", Locale.ROOT).format(new Date(now));
        return server == null || server.trim().isEmpty() ? date : date + " \u00b7 " + server.trim();
    }

    static String clean(String caption) {
        if (caption == null) {
            return "";
        }
        StringBuilder out = new StringBuilder(caption.length());
        for (int i = 0; i < caption.length(); ++i) {
            char c = caption.charAt(i);
            if (Character.isISOControl(c)) continue;
            out.append(c);
        }
        return out.toString().trim();
    }

    static float clamp(float value) {
        return Math.max(-89.0f, Math.min(89.0f, value));
    }

    static {
        tickedAt = Long.MIN_VALUE;
        filter = "none";
        shownAt = Long.MIN_VALUE;
    }
}

