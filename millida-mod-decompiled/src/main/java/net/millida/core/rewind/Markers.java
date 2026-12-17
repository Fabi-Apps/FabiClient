/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Markers {
    private Markers() {
    }

    static File of(File clip) {
        return new File(clip.getPath() + ".markers");
    }

    public static void write(File clip, List<Long> millis) {
        if (clip == null || millis == null || millis.isEmpty()) {
            return;
        }
        StringBuilder out = new StringBuilder();
        for (Long each : millis) {
            out.append(each).append('\n');
        }
        try {
            Files.write(Markers.of(clip).toPath(), out.toString().getBytes(StandardCharsets.UTF_8), new OpenOption[0]);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    public static List<Long> read(File clip) {
        File file;
        File file2 = file = clip == null ? null : Markers.of(clip);
        if (file == null || !file.isFile()) {
            return Collections.emptyList();
        }
        ArrayList<Long> out = new ArrayList<Long>();
        try {
            for (String line : new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).split("\n")) {
                String clean = line.trim();
                if (clean.isEmpty()) continue;
                out.add(Long.parseLong(clean));
            }
        }
        catch (Exception unreadable) {
            return Collections.emptyList();
        }
        Collections.sort(out);
        return out;
    }

    static void moved(File from, File to) {
        File old = Markers.of(from);
        if (old.isFile()) {
            old.renameTo(Markers.of(to));
        }
    }

    static void deleted(File clip) {
        File old = Markers.of(clip);
        if (old.isFile()) {
            old.delete();
        }
    }
}

