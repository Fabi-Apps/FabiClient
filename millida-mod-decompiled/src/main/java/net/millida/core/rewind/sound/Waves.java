/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.sound;

import java.io.File;
import java.io.RandomAccessFile;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.millida.core.rewind.Mov;
import net.millida.core.rewind.Project;
import net.millida.core.rewind.sound.MusicBank;
import net.millida.core.rewind.sound.SoundBank;

public final class Waves {
    public static final int STEP = 20;
    private static final Map<String, float[]> KNOWN = new HashMap<String, float[]>();
    private static final Set<String> BUSY = new HashSet<String>();
    private static final ExecutorService READER = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-waves");
            thread.setDaemon(true);
            thread.setPriority(1);
            return thread;
        }
    });

    private Waves() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static float[] of(final File file, final String kind) {
        final String key = file.getPath() + "@" + file.length() + "#" + kind;
        Map<String, float[]> map = KNOWN;
        synchronized (map) {
            if (KNOWN.containsKey(key) || BUSY.contains(key)) {
                return KNOWN.get(key);
            }
            BUSY.add(key);
        }
        READER.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                float[] peaks = null;
                try {
                    Mov.Track track;
                    Mov.Info info = Project.info(file);
                    Mov.Track track2 = track = info == null ? null : info.sound(kind);
                    if (track != null) {
                        peaks = Waves.read(file, track);
                    }
                }
                catch (Exception unreadable) {
                    peaks = null;
                }
                Map map = KNOWN;
                synchronized (map) {
                    KNOWN.put(key, peaks);
                    BUSY.remove(key);
                }
            }
        });
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static float[] music(final File song) {
        final String key = song.getPath() + "@" + song.length() + "#music";
        Map<String, float[]> map = KNOWN;
        synchronized (map) {
            if (KNOWN.containsKey(key) || BUSY.contains(key)) {
                return KNOWN.get(key);
            }
            BUSY.add(key);
        }
        READER.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                float[] peaks = null;
                SoundBank.Pcm pcm = MusicBank.get(song);
                if (pcm != null) {
                    int i;
                    int per = Math.max(1, pcm.rate * 20 / 1000);
                    peaks = new float[(pcm.frames + per - 1) / per];
                    for (i = 0; i < pcm.frames; ++i) {
                        int step = i / per;
                        for (int c = 0; c < pcm.channels; ++c) {
                            float value = (float)Math.abs(pcm.data[i * pcm.channels + c]) / 32768.0f;
                            if (!(value > peaks[step])) continue;
                            peaks[step] = value;
                        }
                    }
                    for (i = 0; i < peaks.length; ++i) {
                        peaks[i] = (float)Math.min(1.0, Math.sqrt(peaks[i]));
                    }
                }
                Map map = KNOWN;
                synchronized (map) {
                    KNOWN.put(key, peaks);
                    BUSY.remove(key);
                }
            }
        });
        return null;
    }

    public static boolean has(File file, String kind) {
        Mov.Info info = Project.info(file);
        return info != null && info.sound(kind) != null;
    }

    static float[] read(File file, Mov.Track track) throws Exception {
        int per = track.rate * 20 / 1000;
        int steps = (int)Math.max(1L, (track.frames + (long)per - 1L) / (long)per);
        float[] out = new float[steps];
        short[] block = new short[per * 50 * track.channels];
        try (RandomAccessFile in = new RandomAccessFile(file, "r");){
            int got;
            for (long at = 0L; at < track.frames; at += (long)got) {
                int step;
                got = Mov.pcm(in, track, at, block, per * 50);
                if (got <= 0) {
                    break;
                }
                for (int i = 0; i < got && (step = (int)((at + (long)i) / (long)per)) < steps; ++i) {
                    for (int c = 0; c < track.channels; ++c) {
                        float value = (float)Math.abs(block[i * track.channels + c]) / 32768.0f;
                        if (!(value > out[step])) continue;
                        out[step] = value;
                    }
                }
            }
        }
        for (int i = 0; i < out.length; ++i) {
            out[i] = (float)Math.min(1.0, Math.sqrt(out[i]));
        }
        return out;
    }
}

