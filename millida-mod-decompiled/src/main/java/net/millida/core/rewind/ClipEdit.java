/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind;

import java.awt.image.BufferedImage;
import java.awt.image.RenderedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Locale;
import javax.imageio.ImageIO;
import net.millida.core.rewind.ClipFolder;
import net.millida.core.rewind.Markers;
import net.millida.core.rewind.Mov;
import net.millida.core.rewind.sound.SoundCut;

public final class ClipEdit {
    public static final float[] SPEEDS = new float[]{0.5f, 1.0f, 2.0f};

    private ClipEdit() {
    }

    public static File cut(File source, int from, int to, float speed) throws IOException {
        float pace = speed <= 0.0f ? 1.0f : speed;
        return ClipEdit.cutInto(source, ClipEdit.beside(source, ClipEdit.base(source) + " " + ClipEdit.suffix(pace), ".mov"), from, to, speed);
    }

    public static File cutInto(File source, File target, int from, int to, float speed) throws IOException {
        Mov.Info info = Mov.read(source);
        if (info == null || !info.playable()) {
            throw new IOException("not a clip of the game");
        }
        int first = Math.max(0, Math.min(from, to));
        int last = Math.min(info.frames() - 1, Math.max(from, to));
        if (last < first) {
            throw new IOException("empty piece");
        }
        float pace = speed <= 0.0f ? 1.0f : speed;
        long fromMs = 0L;
        for (int i = 0; i < first; ++i) {
            fromMs += (long)info.frameMillis(i);
        }
        long lengthMs = 0L;
        for (int i = first; i <= last; ++i) {
            lengthMs += (long)info.frameMillis(i);
        }
        Mov.Writer writer = new Mov.Writer(target, info.width, info.height);
        try {
            for (int i = first; i <= last; ++i) {
                byte[] jpeg = Mov.frame(source, info, i);
                if (jpeg == null) continue;
                writer.add(jpeg, Math.max(1, Math.round((float)info.frameMillis(i) / pace)));
            }
            if (writer.frames() == 0) {
                throw new IOException("no frames");
            }
            for (Mov.Track track : info.sounds) {
                writer.sound(new Mov.Sound(track.kind, track.rate, track.channels, new SoundCut(source, track, fromMs * (long)track.rate / 1000L, lengthMs * (long)track.rate / 1000L, pace)));
            }
            return writer.finish();
        }
        catch (IOException | RuntimeException failed) {
            writer.abandon();
            throw failed;
        }
    }

    public static File still(File source, int index) throws IOException {
        BufferedImage image;
        Mov.Info info = Mov.read(source);
        byte[] jpeg = Mov.frame(source, info, index);
        BufferedImage bufferedImage = image = jpeg == null ? null : ImageIO.read(new ByteArrayInputStream(jpeg));
        if (image == null) {
            throw new IOException("no frame");
        }
        long at = 0L;
        for (int i = 0; i < index; ++i) {
            at += (long)info.frameMillis(i);
        }
        long seconds = at / 1000L;
        String clock = seconds / 60L + "-" + (seconds % 60L < 10L ? "0" : "") + seconds % 60L;
        File target = ClipEdit.beside(source, ClipEdit.base(source) + " \u043a\u0430\u0434\u0440 " + clock, ".png");
        if (!ImageIO.write((RenderedImage)image, "png", target)) {
            throw new IOException("png");
        }
        return target;
    }

    public static File rename(File clip, String name) throws IOException {
        String clean = ClipFolder.clean(name);
        String ending = ClipEdit.ending(clip);
        File target = new File(clip.getParentFile(), clean + ending);
        if (target.getName().equalsIgnoreCase(clip.getName())) {
            if (target.getName().equals(clip.getName())) {
                return clip;
            }
            File step = new File(clip.getParentFile(), clip.getName() + ".rename");
            if (!clip.renameTo(step) || !step.renameTo(target)) {
                throw new IOException("rename");
            }
            return target;
        }
        if (target.exists()) {
            throw new IOException("taken");
        }
        if (!clip.renameTo(target)) {
            throw new IOException("rename");
        }
        Markers.moved(clip, target);
        return target;
    }

    public static boolean delete(File clip) {
        File bin;
        Markers.deleted(clip);
        String home = System.getProperty("user.home");
        if (System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("mac") && home != null && (bin = new File(home, ".Trash")).isDirectory()) {
            File target = new File(bin, clip.getName());
            if (target.exists()) {
                target = new File(bin, System.currentTimeMillis() + " " + clip.getName());
            }
            if (clip.renameTo(target)) {
                return true;
            }
        }
        return clip.delete();
    }

    static String base(File file) {
        return file.getName().replaceAll("(?i)\\.(mov|mp4)$", "").replaceAll(" \u043e\u0442\u0440\u0435\u0437\u043e\u043a( \\S+)?( \\(\\d+\\))?$", "");
    }

    private static String suffix(float speed) {
        if (speed == 1.0f) {
            return "\u043e\u0442\u0440\u0435\u0437\u043e\u043a";
        }
        String text = speed == (float)Math.round(speed) ? String.valueOf(Math.round(speed)) : String.valueOf(speed).replace('.', ',');
        return "\u043e\u0442\u0440\u0435\u0437\u043e\u043a x" + text;
    }

    private static String ending(File file) {
        String name = file.getName();
        int dot = name.lastIndexOf(46);
        return dot > 0 ? name.substring(dot) : "";
    }

    private static File beside(File source, String name, String ending) {
        File dir = source.getAbsoluteFile().getParentFile();
        File candidate = new File(dir, name + ending);
        for (int i = 2; candidate.exists() && i < 1000; ++i) {
            candidate = new File(dir, name + " (" + i + ")" + ending);
        }
        return candidate;
    }
}

