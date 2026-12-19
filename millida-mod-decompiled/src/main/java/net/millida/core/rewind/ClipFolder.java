/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class ClipFolder {
    public static final String NAME = "FabiClient Clips";

    private ClipFolder() {
    }

    public static File folder() {
        String xdg;
        String forced = System.getProperty("millida.clips");
        if (forced != null && !forced.trim().isEmpty()) {
            return new File(forced.trim());
        }
        String home = System.getProperty("user.home", ".");
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        File videos = os.contains("mac") ? new File(home, "Movies") : (os.contains("win") ? new File(home, "Videos") : ((xdg = System.getenv("XDG_VIDEOS_DIR")) != null && !xdg.trim().isEmpty() ? new File(xdg.trim()) : new File(home, "Videos")));
        return new File(videos, NAME);
    }

    public static List<Entry> list(int max) {
        File[] files = ClipFolder.folder().listFiles();
        if (files == null) {
            return new ArrayList<Entry>();
        }
        ArrayList<Entry> out = new ArrayList<Entry>();
        for (File file : files) {
            String name = file.getName().toLowerCase(Locale.ROOT);
            if (!file.isFile() || !name.endsWith(".mov") && !name.endsWith(".mp4")) continue;
            out.add(new Entry(file));
        }
        Entry[] sorted = out.toArray(new Entry[0]);
        Arrays.sort(sorted, new Comparator<Entry>(){

            @Override
            public int compare(Entry a, Entry b) {
                return Long.compare(b.modified, a.modified);
            }
        });
        out.clear();
        for (int i = 0; i < sorted.length && i < max; ++i) {
            out.add(sorted[i]);
        }
        return out;
    }

    public static File fresh(String label) {
        File dir = ClipFolder.folder();
        String stamp = new SimpleDateFormat("yyyy-MM-dd HH-mm-ss", Locale.ROOT).format(new Date());
        String base = ClipFolder.clean(label) + " " + stamp;
        File candidate = new File(dir, base + ".mov");
        for (int i = 2; candidate.exists() && i < 100; ++i) {
            candidate = new File(dir, base + " (" + i + ").mov");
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

    public static final class Entry {
        public final File file;
        public final long modified;
        public final long size;

        Entry(File file) {
            this.file = file;
            this.modified = file.lastModified();
            this.size = file.length();
        }

        public String name() {
            return this.file.getName();
        }

        public boolean ours() {
            return this.file.getName().toLowerCase(Locale.ROOT).endsWith(".mov");
        }
    }
}

