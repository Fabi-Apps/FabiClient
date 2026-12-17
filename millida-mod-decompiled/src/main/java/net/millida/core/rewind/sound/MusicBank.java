/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.sound;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;
import net.millida.core.rewind.ClipFolder;
import net.millida.core.rewind.sound.SoundBank;

public final class MusicBank {
    public static final String FOLDER = "\u041c\u0443\u0437\u044b\u043a\u0430";
    static final String[] KINDS = new String[]{".wav", ".aif", ".aiff", ".au", ".ogg"};
    static final long MAX_MILLIS = 600000L;
    static final long BUDGET_VALUES = 0x6000000L;
    private static final Map<String, SoundBank.Pcm> CACHE = new LinkedHashMap<String, SoundBank.Pcm>(8, 0.75f, true);
    private static final Set<String> BROKEN = new HashSet<String>();
    private static final Set<String> BUSY = new HashSet<String>();
    private static final Map<String, Long> LENGTHS = new HashMap<String, Long>();
    private static long held;
    private static final ExecutorService READER;

    private MusicBank() {
    }

    public static File folder() {
        File dir = new File(ClipFolder.folder(), FOLDER);
        if (!dir.isDirectory()) {
            dir.mkdirs();
        }
        return dir;
    }

    public static boolean playable(File file) {
        String name = file.getName().toLowerCase(Locale.ROOT);
        for (String kind : KINDS) {
            if (!name.endsWith(kind)) continue;
            return true;
        }
        return false;
    }

    public static List<File> list() {
        Object[] all = MusicBank.folder().listFiles();
        ArrayList<File> out = new ArrayList<File>();
        if (all != null) {
            Arrays.sort(all);
            for (Object file : all) {
                if (!((File)file).isFile() || !MusicBank.playable((File)file)) continue;
                out.add((File)file);
            }
        }
        return out;
    }

    private static String key(File file) {
        return file.getPath() + "@" + file.length();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static SoundBank.Pcm get(File file) {
        SoundBank.Pcm made;
        String key = MusicBank.key(file);
        Map<String, SoundBank.Pcm> map = CACHE;
        synchronized (map) {
            SoundBank.Pcm known = CACHE.get(key);
            if (known != null || BROKEN.contains(key)) {
                return known;
            }
        }
        try {
            made = file.getName().toLowerCase(Locale.ROOT).endsWith(".ogg") ? SoundBank.get("file:" + file.getPath()) : MusicBank.decode(file);
        }
        catch (IOException | OutOfMemoryError | RuntimeException unreadable) {
            made = null;
        }
        if (made != null && made.millis() > 600000L) {
            made = null;
        }
        Map<String, SoundBank.Pcm> map2 = CACHE;
        synchronized (map2) {
            if (made == null) {
                BROKEN.add(key);
                return null;
            }
            LENGTHS.put(key, made.millis());
            SoundBank.Pcm before = CACHE.put(key, made);
            if (before != null) {
                held -= (long)before.data.length;
            }
            held += (long)made.data.length;
            Iterator<Map.Entry<String, SoundBank.Pcm>> oldest = CACHE.entrySet().iterator();
            while (held > 0x6000000L && oldest.hasNext()) {
                Map.Entry<String, SoundBank.Pcm> entry = oldest.next();
                if (entry.getValue() == made) continue;
                held -= (long)entry.getValue().data.length;
                oldest.remove();
            }
        }
        return made;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static long knownMillis(File file) {
        String key = MusicBank.key(file);
        Map<String, SoundBank.Pcm> map = CACHE;
        synchronized (map) {
            Long known = LENGTHS.get(key);
            if (known != null) {
                return known;
            }
            return BROKEN.contains(key) ? -1L : 0L;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void load(final File file) {
        final String key = MusicBank.key(file);
        Map<String, SoundBank.Pcm> map = CACHE;
        synchronized (map) {
            if (LENGTHS.containsKey(key) || BROKEN.contains(key) || !BUSY.add(key)) {
                return;
            }
        }
        READER.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                try {
                    MusicBank.get(file);
                }
                finally {
                    Map map = CACHE;
                    synchronized (map) {
                        BUSY.remove(key);
                    }
                }
            }
        });
    }

    /*
     * Enabled aggressive exception aggregation
     */
    static SoundBank.Pcm decode(File file) throws IOException {
        try (AudioInputStream raw = AudioSystem.getAudioInputStream(file);){
            SoundBank.Pcm pcm;
            block20: {
                long announced;
                AudioFormat source = raw.getFormat();
                int channels = Math.max(1, Math.min(2, source.getChannels()));
                long limit = (long)(source.getSampleRate() * (float)channels) * 600L;
                long l = announced = raw.getFrameLength() == -1L ? -1L : raw.getFrameLength() * (long)channels;
                if (announced > limit) {
                    throw new IOException("song too long");
                }
                AudioFormat wanted = new AudioFormat(source.getSampleRate(), 16, channels, true, false);
                AudioInputStream pcm2 = AudioSystem.getAudioInputStream(wanted, raw);
                try {
                    int read;
                    short[] data = new short[(int)(announced > 0L ? announced : Math.min(limit, 0x100000L))];
                    int filled = 0;
                    int low = -1;
                    byte[] buffer = new byte[65536];
                    while ((read = pcm2.read(buffer)) > 0) {
                        for (int i = 0; i < read; ++i) {
                            if (low < 0) {
                                low = buffer[i] & 0xFF;
                                continue;
                            }
                            if (filled == data.length) {
                                if ((long)filled >= limit) {
                                    throw new IOException("song too long");
                                }
                                data = Arrays.copyOf(data, (int)Math.min(limit, Math.max(1024L, (long)filled * 2L)));
                            }
                            data[filled++] = (short)(low | buffer[i] << 8);
                            low = -1;
                        }
                    }
                    pcm = new SoundBank.Pcm(filled == data.length ? data : Arrays.copyOf(data, filled), Math.round(source.getSampleRate()), channels);
                    if (pcm2 == null) break block20;
                }
                catch (Throwable throwable) {
                    if (pcm2 != null) {
                        try {
                            pcm2.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                pcm2.close();
            }
            return pcm;
        }
        catch (UnsupportedAudioFileException unknown) {
            throw new IOException(unknown.getMessage());
        }
    }

    static {
        READER = Executors.newSingleThreadExecutor(new ThreadFactory(){

            @Override
            public Thread newThread(Runnable task) {
                Thread thread = new Thread(task, "millida-music");
                thread.setDaemon(true);
                thread.setPriority(1);
                return thread;
            }
        });
    }
}

