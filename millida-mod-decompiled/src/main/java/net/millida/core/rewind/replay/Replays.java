/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.replay;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.prefs.Preferences;
import net.millida.core.rewind.ClipFolder;
import net.millida.core.rewind.replay.ReplayFile;

public final class Replays {
    public static final int[] LENGTHS = new int[]{15, 30, 60};
    public static final int MAX_FILES = 60;
    static final boolean ON_BY_DEFAULT = false;
    private static volatile Recorder recorder;
    private static volatile Viewer viewer;
    private static volatile File lastSaved;
    private static volatile long lastSavedAt;
    private static final Preferences PREFS;
    private static volatile boolean enabled;
    private static volatile int seconds;

    private Replays() {
    }

    private static Preferences preferences() {
        try {
            return Preferences.userRoot().node("net/millida/rewind");
        }
        catch (Error | RuntimeException unavailable) {
            return null;
        }
    }

    public static void recorder(Recorder value) {
        recorder = value;
    }

    public static Recorder recorder() {
        return recorder;
    }

    public static void viewer(Viewer value) {
        viewer = value;
    }

    public static Viewer viewer() {
        return viewer;
    }

    public static void saved(File file) {
        lastSaved = file;
        lastSavedAt = System.currentTimeMillis();
    }

    public static File lastSaved() {
        return lastSaved;
    }

    public static long lastSavedAt() {
        return lastSavedAt;
    }

    public static boolean supported() {
        return recorder != null && viewer != null;
    }

    public static boolean enabled() {
        return enabled;
    }

    public static void enabled(boolean value) {
        enabled = value;
        Replays.store();
    }

    public static int seconds() {
        return seconds;
    }

    public static void seconds(int value) {
        seconds = Replays.nearest(value);
        Replays.store();
    }

    static int nearest(int value) {
        int best = LENGTHS[0];
        for (int each : LENGTHS) {
            if (Math.abs(each - value) >= Math.abs(best - value)) continue;
            best = each;
        }
        return best;
    }

    private static void store() {
        if (PREFS == null) {
            return;
        }
        try {
            PREFS.putBoolean("replay", enabled);
            PREFS.putInt("replaySeconds", seconds);
            PREFS.flush();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    public static File videoOf(File replay) {
        String name = replay.getName();
        String base = name.endsWith(".mrp") ? name.substring(0, name.length() - ".mrp".length()) : name;
        return new File(replay.getParentFile(), base + ".mov");
    }

    public static File replayOf(File video) {
        String name = video.getName();
        int dot = name.lastIndexOf(46);
        File twin = new File(video.getParentFile(), (dot > 0 ? name.substring(0, dot) : name) + ".mrp");
        return twin.isFile() ? twin : null;
    }

    public static List<File> files() {
        File[] all = ClipFolder.folder().listFiles();
        ArrayList<File> out = new ArrayList<File>();
        if (all == null) {
            return out;
        }
        for (File file : all) {
            if (!file.isFile() || !ReplayFile.is(file)) continue;
            out.add(file);
        }
        File[] sorted = out.toArray(new File[0]);
        Arrays.sort(sorted, new Comparator<File>(){

            @Override
            public int compare(File a, File b) {
                return Long.compare(b.lastModified(), a.lastModified());
            }
        });
        out.clear();
        for (int i = 0; i < sorted.length && i < 60; ++i) {
            out.add(sorted[i]);
        }
        return out;
    }

    public static File fresh(String label) {
        File dir = ClipFolder.folder();
        String stamp = new SimpleDateFormat("yyyy-MM-dd HH-mm-ss", Locale.ROOT).format(new Date());
        String base = Replays.clean(label) + " " + stamp;
        File candidate = new File(dir, base + ".mrp");
        for (int i = 2; candidate.exists() && i < 100; ++i) {
            candidate = new File(dir, base + " (" + i + ")" + ".mrp");
        }
        return candidate;
    }

    static String clean(String label) {
        StringBuilder out = new StringBuilder();
        String raw = label == null ? "" : label;
        for (int i = 0; i < raw.length() && out.length() < 40; ++i) {
            int c = raw.charAt(i);
            out.append((char)(Character.isLetterOrDigit((char)c) || c == 32 || c == 45 || c == 95 || c == 46 ? c : 32));
        }
        String text = out.toString().trim().replaceAll(" +", " ");
        while (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1).trim();
        }
        return text.isEmpty() ? "Minecraft" : text;
    }

    public static String title(File file) {
        String name = file.getName();
        return name.toLowerCase(Locale.ROOT).endsWith(".mrp") ? name.substring(0, name.length() - ".mrp".length()) : name;
    }

    static {
        PREFS = Replays.preferences();
        enabled = PREFS == null ? false : PREFS.getBoolean("replay", false);
        seconds = Replays.nearest(PREFS == null ? 60 : PREFS.getInt("replaySeconds", 60));
    }

    public static interface Recorder {
        public boolean inWorld();

        public boolean save(int var1);

        public boolean full(boolean var1);

        public boolean fullOn();

        public long fullMillis();

        public boolean fullPaused();

        public void pause(boolean var1);

        public boolean marker();

        public long kept();
    }

    public static interface Viewer {
        public boolean open(File var1);

        public boolean active();

        public boolean film(File var1);
    }
}

