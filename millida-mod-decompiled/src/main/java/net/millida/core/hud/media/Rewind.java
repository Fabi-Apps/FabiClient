/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.prefs.Preferences;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.media.LauncherMedia;
import net.millida.core.i18n.Lang;
import net.millida.core.json.JsonValue;
import net.millida.core.rewind.ClipFolder;
import net.millida.core.rewind.ClipRecorder;
import net.millida.core.rewind.MontageInbox;
import net.millida.core.rewind.Mov;
import net.millida.core.rewind.replay.Replays;

public final class Rewind {
    public static final int MAX_CLIPS = 24;
    static final long PENDING_MILLIS = 4000L;
    static final long LIST_MILLIS = 3000L;
    private static volatile Control control;
    private static volatile State launcher;
    private static volatile Files files;
    private static volatile Boolean wanted;
    private static volatile long wantedAt;
    private static boolean comboHeld;
    private static boolean saveHeld;
    private static volatile List<Clip> local;
    private static volatile long listedAt;
    private static volatile boolean savingNow;
    private static final AtomicBoolean listing;
    private static final ExecutorService LISTER;
    private static volatile File lastFilmed;
    private static final Preferences PREFS;
    private static volatile boolean autoRecord;
    private static boolean wasInWorld;
    public static final String COMBO = "F9";
    public static final String SAVE_COMBO = "F10";
    static final int GLFW_F9 = 298;
    static final int GLFW_F10 = 299;
    static final int GLFW_F7 = 296;
    static final int GLFW_F8 = 297;
    static final int LWJGL_F7 = 65;
    static final int LWJGL_F8 = 66;
    public static final String PAUSE_COMBO = "F7";
    public static final String MARK_COMBO = "F8";
    private static boolean pauseHeld;
    private static boolean markHeld;
    static final int LWJGL_F9 = 67;
    static final int LWJGL_F10 = 68;

    private Rewind() {
    }

    static void link(Control value) {
        control = value;
    }

    static void unlink(Control value) {
        if (control == value) {
            control = null;
            launcher = null;
            wanted = null;
        }
    }

    public static void files(Files value) {
        files = value;
    }

    public static Mode mode() {
        State known = launcher;
        if (control != null && known != null && known.supported) {
            return Mode.LAUNCHER;
        }
        return ClipRecorder.available() ? Mode.GAME : Mode.NONE;
    }

    public static boolean linked() {
        return control != null;
    }

    public static State state() {
        Mode mode = Rewind.mode();
        if (mode == Mode.NONE) {
            return null;
        }
        Rewind.refreshClips(false);
        if (mode == Mode.LAUNCHER) {
            List<Clip> clips = local.isEmpty() && !ClipFolder.folder().isDirectory() ? Rewind.launcher.clips : local;
            return launcher.withClips(clips);
        }
        ClipRecorder recorder = ClipRecorder.get();
        String problem = recorder.problem();
        return new State(true, recorder.enabled(), recorder.recording(), recorder.seconds(), SAVE_COMBO, problem == null ? null : Lang.tr("rewind.problem.encode", problem), local);
    }

    public static boolean on(long now) {
        if (Rewind.mode() == Mode.GAME) {
            return ClipRecorder.get().enabled();
        }
        Boolean wish = wanted;
        if (wish != null && now - wantedAt < 4000L) {
            return wish;
        }
        State known = launcher;
        return known != null && known.enabled;
    }

    public static boolean toggle() {
        return Rewind.set(!Rewind.on(System.currentTimeMillis()));
    }

    public static boolean set(boolean recording) {
        Mode mode = Rewind.mode();
        if (mode == Mode.GAME) {
            ClipRecorder.get().enabled(recording);
            Rewind.notice(recording ? Lang.tr("rewind.notice.on") : Lang.tr("rewind.notice.off"), recording ? Lang.tr("rewind.notice.on_detail", ClipRecorder.get().seconds()) : "", true);
            return true;
        }
        Control current = control;
        if (mode != Mode.LAUNCHER || current == null) {
            return false;
        }
        wanted = recording;
        wantedAt = System.currentTimeMillis();
        current.rewind(recording ? "start" : "stop");
        return true;
    }

    public static void seconds(int value) {
        if (Rewind.mode() == Mode.GAME) {
            ClipRecorder.get().seconds(value);
        }
    }

    public static boolean save() {
        Mode mode = Rewind.mode();
        if (mode == Mode.LAUNCHER) {
            State known = launcher;
            Control current = control;
            if (current == null || known == null || !known.recording) {
                return false;
            }
            current.rewind("save");
            return true;
        }
        if (mode != Mode.GAME || !ClipRecorder.get().recording()) {
            return false;
        }
        savingNow = true;
        String server = HudHooks.sources() == null ? null : HudHooks.sources().serverAddress();
        return ClipRecorder.get().save(server == null ? "Minecraft" : server, new ClipRecorder.Saved(){

            @Override
            public void saved(File file, String problem) {
                savingNow = false;
                if (file != null) {
                    Rewind.notice(Lang.tr("rewind.notice.saved"), Lang.tr("rewind.notice.saved_detail", Math.round((double)ClipRecorder.get().kept() / 1000.0)), true);
                } else {
                    Rewind.notice(Lang.tr("rewind.notice.not_saved"), "empty".equals(problem) ? Lang.tr("rewind.notice.empty") : problem, false);
                }
                Rewind.refreshClips(true);
            }
        });
    }

    public static boolean saving() {
        return savingNow;
    }

    public static void filmed(File file) {
        lastFilmed = file;
        MontageInbox.filmed(file);
        Rewind.refreshClips(true);
    }

    public static File lastFilmed() {
        return lastFilmed;
    }

    public static boolean folder() {
        Files opener = files;
        File dir = ClipFolder.folder();
        if (opener != null && (dir.isDirectory() || dir.mkdirs())) {
            opener.open(dir);
            return true;
        }
        Control current = control;
        if (current == null) {
            return false;
        }
        current.rewind("folder");
        return true;
    }

    public static boolean openFile(File file) {
        Files opener = files;
        if (opener != null && file != null && file.isFile()) {
            opener.open(file);
            return true;
        }
        return false;
    }

    public static boolean open(Clip clip) {
        Files opener = files;
        if (opener != null && clip.file != null && clip.file.isFile()) {
            opener.open(clip.file);
            return true;
        }
        Control current = control;
        if (current == null || clip.name == null || clip.name.isEmpty()) {
            return false;
        }
        current.reveal(clip.name);
        return true;
    }

    private static void notice(String title, String detail, boolean positive) {
        if (HudHooks.hud() != null) {
            HudHooks.hud().feed().post(57633, title, detail, positive);
        }
    }

    public static void refreshClips(boolean now) {
        long at = System.currentTimeMillis();
        if (!now && at - listedAt < 3000L) {
            return;
        }
        if (!listing.compareAndSet(false, true)) {
            return;
        }
        listedAt = at;
        LISTER.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                try {
                    ArrayList<Clip> out = new ArrayList<Clip>();
                    for (ClipFolder.Entry entry : ClipFolder.list(24)) {
                        Mov.Info info = Mov.read(entry.file);
                        out.add(new Clip(entry.name(), entry.modified / 1000L, info == null ? 0L : info.durationMillis, entry.size, entry.file, info != null && info.playable()));
                    }
                    local = Collections.unmodifiableList(out);
                }
                catch (RuntimeException unreadable) {
                    local = Collections.emptyList();
                }
                finally {
                    listing.set(false);
                }
            }
        });
    }

    static void accept(JsonValue message) {
        ArrayList<Clip> clips = new ArrayList<Clip>();
        JsonValue list = message.get("clips");
        if (list.isArray()) {
            for (JsonValue raw : list.items()) {
                String name = LauncherMedia.clip(raw.get("name").asString(""));
                if (name.isEmpty()) continue;
                clips.add(new Clip(name, (long)raw.get("createdAt").asDouble(0.0), Math.max(0L, (long)raw.get("durationMs").asDouble(0.0)), Math.max(0L, (long)raw.get("sizeBytes").asDouble(0.0)), null, false));
                if (clips.size() != 24) continue;
                break;
            }
        }
        String problem = LauncherMedia.clip(message.get("problem").asString(""));
        String hotkey = LauncherMedia.clip(message.get("hotkey").asString(""));
        State next = new State(message.get("supported").asBoolean(false), message.get("enabled").asBoolean(false), message.get("recording").asBoolean(false), Math.max(0, message.get("seconds").asInt(0)), hotkey.isEmpty() ? SAVE_COMBO : hotkey, problem.isEmpty() ? null : problem, Collections.unmodifiableList(clips));
        Boolean wish = wanted;
        if (wish != null && wish == next.enabled) {
            wanted = null;
        }
        launcher = next;
        Rewind.refreshClips(true);
    }

    public static boolean full(boolean on) {
        ClipRecorder recorder = ClipRecorder.get();
        if (on) {
            String server = HudHooks.sources() == null ? null : HudHooks.sources().serverAddress();
            if (!recorder.startFull(server == null ? "Minecraft" : server)) {
                return false;
            }
            Rewind.notice(Lang.tr("rewind.notice.rec_on"), Lang.tr("rewind.notice.rec_on_detail", COMBO), true);
            return true;
        }
        if (!recorder.fullRecording()) {
            return false;
        }
        recorder.stopFull(new ClipRecorder.Saved(){

            @Override
            public void saved(File file, String problem) {
                if (file != null) {
                    Rewind.notice(Lang.tr("rewind.notice.rec_saved"), file.getName().replaceAll("(?i)\\.mov$", ""), true);
                } else {
                    Rewind.notice(Lang.tr("rewind.notice.not_saved"), "empty".equals(problem) ? Lang.tr("rewind.notice.empty") : problem, false);
                }
                Rewind.refreshClips(true);
            }
        });
        return true;
    }

    public static String clock(long millis) {
        long seconds = millis / 1000L;
        return seconds / 60L + ":" + (seconds % 60L < 10L ? "0" : "") + seconds % 60L;
    }

    public static void pause(boolean paused) {
        ClipRecorder.get().pauseFull(paused);
        Rewind.notice(paused ? Lang.tr("rewind.notice.paused") : Lang.tr("rewind.notice.resumed"), "", true);
    }

    public static void marker() {
        if (ClipRecorder.get().marker()) {
            Rewind.notice(Lang.tr("rewind.notice.marker"), Rewind.clock(ClipRecorder.get().fullMillis()), true);
        }
    }

    private static Replays.Recorder replays() {
        Replays.Recorder replays = Replays.recorder();
        return replays != null && Replays.supported() ? replays : null;
    }

    public static boolean recordingNow() {
        Replays.Recorder replays = Rewind.replays();
        return replays != null ? replays.fullOn() : ClipRecorder.get().fullRecording();
    }

    public static boolean recordingPaused() {
        Replays.Recorder replays = Rewind.replays();
        return replays != null ? replays.fullPaused() : ClipRecorder.get().fullPaused();
    }

    public static long recordingMillis() {
        Replays.Recorder replays = Rewind.replays();
        return replays != null ? replays.fullMillis() : ClipRecorder.get().fullMillis();
    }

    public static boolean canRecord() {
        Replays.Recorder replays = Rewind.replays();
        return replays != null ? replays.inWorld() : Rewind.mode() == Mode.GAME;
    }

    public static void recordToggle() {
        Replays.Recorder replays = Rewind.replays();
        if (replays != null) {
            if (replays.inWorld()) {
                replays.full(!replays.fullOn());
            }
        } else if (Rewind.mode() == Mode.GAME) {
            Rewind.full(!ClipRecorder.get().fullRecording());
        }
    }

    public static void recordPause() {
        Replays.Recorder replays = Rewind.replays();
        if (replays != null) {
            if (replays.fullOn()) {
                replays.pause(!replays.fullPaused());
            }
        } else if (ClipRecorder.get().fullRecording()) {
            Rewind.pause(!ClipRecorder.get().fullPaused());
        }
    }

    public static void recordMark() {
        Replays.Recorder replays = Rewind.replays();
        if (replays != null) {
            replays.marker();
        } else if (ClipRecorder.get().fullRecording()) {
            Rewind.marker();
        }
    }

    public static int momentSeconds() {
        Replays.Recorder replays = Rewind.replays();
        if (replays != null) {
            return Replays.enabled() && replays.inWorld() ? Replays.seconds() : 0;
        }
        return Rewind.mode() == Mode.GAME && ClipRecorder.get().enabled() ? ClipRecorder.get().seconds() : 0;
    }

    public static void saveMoment() {
        Replays.Recorder replays = Rewind.replays();
        if (replays != null) {
            if (replays.inWorld()) {
                replays.save(Replays.seconds());
            }
        } else if (Rewind.mode() == Mode.GAME) {
            Rewind.save();
        }
    }

    private static Preferences preferences() {
        try {
            return Preferences.userRoot().node("net/millida/rewind");
        }
        catch (Error | RuntimeException unavailable) {
            return null;
        }
    }

    public static boolean autoRecord() {
        return autoRecord;
    }

    public static void autoRecord(boolean on) {
        autoRecord = on;
        if (PREFS != null) {
            try {
                PREFS.putBoolean("autoRecord", on);
                PREFS.flush();
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
    }

    private static void autoStart() {
        boolean inWorld;
        Replays.Recorder replays = Rewind.replays();
        boolean bl = inWorld = replays != null && replays.inWorld();
        if (inWorld && !wasInWorld && autoRecord && !replays.fullOn()) {
            replays.full(true);
        }
        wasInWorld = inWorld;
    }

    public static void pollKeys(Hud.KeyInput keys, String space, boolean blocked) {
        boolean save;
        boolean mark;
        boolean pause;
        boolean toggle;
        Rewind.autoStart();
        if (keys == null) {
            return;
        }
        boolean glfw = "glfw".equals(space);
        Replays.Recorder replays = Replays.recorder();
        if (replays != null && Replays.supported()) {
            Rewind.pollReplayKeys(keys, glfw, !blocked, replays);
            return;
        }
        boolean bl = !blocked && keys.down(glfw ? 298 : 67) ? true : (toggle = false);
        if (toggle && !comboHeld) {
            if (Rewind.mode() == Mode.GAME) {
                Rewind.full(!ClipRecorder.get().fullRecording());
            } else {
                Rewind.toggle();
            }
        }
        comboHeld = toggle;
        boolean bl2 = !blocked && keys.down(glfw ? 296 : 65) ? true : (pause = false);
        if (pause && !pauseHeld && ClipRecorder.get().fullRecording()) {
            Rewind.pause(!ClipRecorder.get().fullPaused());
        }
        pauseHeld = pause;
        boolean bl3 = !blocked && keys.down(glfw ? 297 : 66) ? true : (mark = false);
        if (mark && !markHeld && ClipRecorder.get().fullRecording()) {
            Rewind.marker();
        }
        markHeld = mark;
        boolean bl4 = !blocked && keys.down(glfw ? 299 : 68) ? true : (save = false);
        if (save && !saveHeld && Rewind.mode() == Mode.GAME) {
            Rewind.save();
        }
        saveHeld = save;
    }

    private static void pollReplayKeys(Hud.KeyInput keys, boolean glfw, boolean free, Replays.Recorder replays) {
        boolean mark;
        boolean pause;
        boolean toggle;
        boolean save;
        boolean bl = free && keys.down(glfw ? 299 : 68) ? true : (save = false);
        if (save && !saveHeld && replays.inWorld()) {
            replays.save(Replays.seconds());
        }
        saveHeld = save;
        boolean bl2 = free && keys.down(glfw ? 298 : 67) ? true : (toggle = false);
        if (toggle && !comboHeld && replays.inWorld()) {
            replays.full(!replays.fullOn());
        }
        comboHeld = toggle;
        boolean bl3 = free && keys.down(glfw ? 296 : 65) ? true : (pause = false);
        if (pause && !pauseHeld && replays.fullOn()) {
            replays.pause(!replays.fullPaused());
        }
        pauseHeld = pause;
        boolean bl4 = free && keys.down(glfw ? 297 : 66) ? true : (mark = false);
        if (mark && !markHeld) {
            replays.marker();
        }
        markHeld = mark;
    }

    static void reset() {
        control = null;
        launcher = null;
        wanted = null;
        comboHeld = false;
        saveHeld = false;
    }

    static {
        local = Collections.emptyList();
        listing = new AtomicBoolean();
        LISTER = Executors.newSingleThreadExecutor(new ThreadFactory(){

            @Override
            public Thread newThread(Runnable task) {
                Thread thread = new Thread(task, "millida-rewind-list");
                thread.setDaemon(true);
                return thread;
            }
        });
        PREFS = Rewind.preferences();
        autoRecord = PREFS != null && PREFS.getBoolean("autoRecord", false);
    }

    public static interface Control {
        public void rewind(String var1);

        public void reveal(String var1);
    }

    public static final class State {
        public final boolean supported;
        public final boolean enabled;
        public final boolean recording;
        public final int seconds;
        public final String hotkey;
        public final String problem;
        public final List<Clip> clips;

        State(boolean supported, boolean enabled, boolean recording, int seconds, String hotkey, String problem, List<Clip> clips) {
            this.supported = supported;
            this.enabled = enabled;
            this.recording = recording;
            this.seconds = seconds;
            this.hotkey = hotkey;
            this.problem = problem;
            this.clips = clips;
        }

        State withClips(List<Clip> list) {
            return new State(this.supported, this.enabled, this.recording, this.seconds, this.hotkey, this.problem, list);
        }
    }

    public static interface Files {
        public void open(File var1);
    }

    public static enum Mode {
        LAUNCHER,
        GAME,
        NONE;

    }

    public static final class Clip {
        public final String name;
        public final long createdAt;
        public final long durationMillis;
        public final long sizeBytes;
        public final File file;
        public final boolean playable;

        Clip(String name, long createdAt, long durationMillis, long sizeBytes, File file, boolean playable) {
            this.name = name;
            this.createdAt = createdAt;
            this.durationMillis = durationMillis;
            this.sizeBytes = sizeBytes;
            this.file = file;
            this.playable = playable;
        }
    }
}

