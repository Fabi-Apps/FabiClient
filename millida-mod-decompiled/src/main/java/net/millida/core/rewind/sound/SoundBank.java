/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind.sound;

import java.io.IOException;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class SoundBank {
    static final long BUDGET_VALUES = 0x2800000L;
    private static volatile Decoder decoder;
    private static final Map<String, Pcm> CACHE;
    private static final Set<String> BROKEN;
    private static long held;

    private SoundBank() {
    }

    public static void decoder(Decoder value) {
        decoder = value;
    }

    public static boolean ready() {
        return decoder != null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Pcm get(String sound) {
        Pcm made;
        Decoder known = decoder;
        if (known == null || sound == null) {
            return null;
        }
        Map<String, Pcm> map = CACHE;
        synchronized (map) {
            Pcm cached = CACHE.get(sound);
            if (cached != null || BROKEN.contains(sound)) {
                return cached;
            }
        }
        try {
            made = known.decode(sound);
        }
        catch (IOException | RuntimeException unreadable) {
            made = null;
        }
        Map<String, Pcm> map2 = CACHE;
        synchronized (map2) {
            if (made == null) {
                BROKEN.add(sound);
                return null;
            }
            CACHE.put(sound, made);
            held += (long)made.data.length;
            Iterator<Map.Entry<String, Pcm>> oldest = CACHE.entrySet().iterator();
            while (held > 0x2800000L && oldest.hasNext()) {
                Map.Entry<String, Pcm> entry = oldest.next();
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
    public static void forget() {
        Map<String, Pcm> map = CACHE;
        synchronized (map) {
            CACHE.clear();
            BROKEN.clear();
            held = 0L;
        }
    }

    static {
        CACHE = new LinkedHashMap<String, Pcm>(64, 0.75f, true);
        BROKEN = new HashSet<String>();
    }

    public static interface Decoder {
        public Pcm decode(String var1) throws IOException;
    }

    public static final class Pcm {
        public final short[] data;
        public final int rate;
        public final int channels;
        public final int frames;

        public Pcm(short[] data, int rate, int channels) {
            this.data = data;
            this.rate = Math.max(1, rate);
            this.channels = Math.max(1, Math.min(2, channels));
            this.frames = data.length / this.channels;
        }

        public long millis() {
            return (long)this.frames * 1000L / (long)this.rate;
        }
    }
}

