/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.sound.Occlusion;
import net.millida.core.sound.RoomAcoustics;

public final class SoundField {
    public static final String REVERB = "reverb";
    public static final String OCCLUSION = "occlusion";
    public static final String WATER = "water";
    static final int POSTED = 64;
    static final long POSTED_LIFE_MS = 2000L;
    static final long FRESH_MS = 250L;
    static final long REFRESH_MS = 300L;
    static final int HEARD_PER_TICK = 12;
    static final int HEARD_PER_TICK_LOW = 6;
    static final int VOICES_PER_TICK = 3;
    static final int VOICES_PER_TICK_LOW = 2;
    static final int RAYS_PER_TICK = 4;
    static final int RAYS_PER_TICK_LOW = 2;
    static final float WATER_GAIN = 0.85f;
    static final float WATER_HIGHS = 0.12f;
    static final float SEND = 0.8f;
    static final float SMOOTH = 0.2f;
    private static final SoundField CLIENT = new SoundField();
    private final double[] postedX = new double[64];
    private final double[] postedY = new double[64];
    private final double[] postedZ = new double[64];
    private final float[] postedGain = new float[64];
    private final float[] postedHighs = new float[64];
    private final boolean[] postedKnown = new boolean[64];
    private final long[] postedAt = new long[64];
    private final long[] workedAt = new long[64];
    private final boolean[] postedUsed = new boolean[64];
    private int postedNext;
    private final List<Voice> voices = new ArrayList<Voice>();
    private int voiceCursor;
    private volatile boolean on;
    private volatile float mediumGain = 1.0f;
    private volatile float mediumHighs = 1.0f;
    private volatile Echo echo = new Echo(0, 0.0f, 0.15f, 1.0f, 0.0f);
    private WorldProbe probe;
    private RoomAcoustics fan = new RoomAcoustics(24, 28);
    private final RoomAcoustics.Room room = new RoomAcoustics.Room();
    private final Voice[] due = new Voice[3];
    private boolean low;
    private int occlusion;
    private double earX;
    private double earY;
    private double earZ;
    private int heardThisTick;
    private float send;
    private float decay = 0.15f;
    private float bright = 1.0f;
    private float size;

    SoundField() {
    }

    public static SoundField client() {
        return CLIENT;
    }

    public static void frame(WorldProbe probe, boolean inWorld, double x, double y, double z, boolean submerged, long now) {
        ModuleState state;
        ModuleState moduleState = state = HudHooks.active("sound_physics") ? HudHooks.state("sound_physics") : null;
        if (state == null) {
            CLIENT.tick(probe, false, 0, 0, false, false, x, y, z, false, now);
            return;
        }
        CLIENT.tick(probe, inWorld, state.integer(REVERB), state.integer(OCCLUSION), state.bool(WATER), FxScene.lowQuality(), x, y, z, submerged, now);
    }

    public boolean on() {
        return this.on;
    }

    public Echo echo() {
        return this.echo;
    }

    public float gain(Voice voice) {
        return voice.gain * this.mediumGain;
    }

    public float highs(Voice voice) {
        return voice.highs * this.mediumHighs;
    }

    public int signature(Voice voice) {
        return Math.round(this.gain(voice) * 50.0f) * 64 + Math.round(this.highs(voice) * 50.0f);
    }

    public synchronized int voices() {
        return this.voices.size();
    }

    void tick(WorldProbe world, boolean active, int reverb, int occlusionPercent, boolean water, boolean lowQuality, double x, double y, double z, boolean submerged, long now) {
        if (!active || world == null) {
            if (this.on) {
                this.on = false;
                this.forget();
            }
            return;
        }
        this.probe = world;
        this.earX = x;
        this.earY = y;
        this.earZ = z;
        this.occlusion = occlusionPercent;
        this.heardThisTick = 0;
        if (lowQuality != this.low || this.fan == null) {
            this.low = lowQuality;
            this.fan = lowQuality ? new RoomAcoustics(12, 16) : new RoomAcoustics(24, 28);
        }
        this.mediumGain = submerged && water ? 0.85f : 1.0f;
        this.mediumHighs = submerged && water ? 0.12f : 1.0f;
        this.listen(reverb);
        this.on = true;
        this.refresh(now);
    }

    private void listen(int reverb) {
        float wanted = 0.0f;
        if (reverb > 0) {
            this.fan.cast(this.probe, this.earX, this.earY, this.earZ, this.low ? 2 : 4);
            this.fan.measure(this.room);
            wanted = Math.min(1.0f, this.room.amount * 0.8f * (float)reverb / 100.0f);
            this.decay += (this.room.decay - this.decay) * 0.2f;
            this.bright += (this.room.bright - this.bright) * 0.2f;
            this.size += (this.room.size - this.size) * 0.2f;
        }
        this.send += (wanted - this.send) * 0.2f;
        if (this.send < 0.005f) {
            this.send = 0.0f;
        }
        Echo current = this.echo;
        if (Math.abs(current.send - this.send) > 0.02f || this.send == 0.0f && current.send != 0.0f || Math.abs(current.decay - this.decay) > 0.08f || Math.abs(current.highs - this.bright) > 0.04f) {
            this.echo = new Echo(current.serial + 1, this.send, this.decay, this.bright, this.size);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void heard(double x, double y, double z, long now) {
        if (!this.on || this.probe == null) {
            return;
        }
        SoundField soundField = this;
        synchronized (soundField) {
            int slot = this.find(x, y, z, now);
            if (slot >= 0 && this.postedKnown[slot] && now - this.workedAt[slot] < 250L && now >= this.workedAt[slot]) {
                this.postedAt[slot] = now;
                return;
            }
        }
        boolean worked = this.heardThisTick < (this.low ? 6 : 12);
        float muffle = 0.0f;
        if (worked) {
            ++this.heardThisTick;
            muffle = this.muffle(x, y, z);
        }
        SoundField soundField2 = this;
        synchronized (soundField2) {
            int slot = this.find(x, y, z, now);
            if (slot < 0) {
                slot = this.postedNext;
                this.postedNext = (this.postedNext + 1) % 64;
            }
            this.postedUsed[slot] = true;
            this.postedX[slot] = x;
            this.postedY[slot] = y;
            this.postedZ[slot] = z;
            this.postedAt[slot] = now;
            this.postedKnown[slot] = worked;
            if (worked) {
                this.workedAt[slot] = now;
                this.postedGain[slot] = Occlusion.gain(muffle);
                this.postedHighs[slot] = Occlusion.highs(muffle);
            }
        }
    }

    public synchronized Voice place(Voice voice, double x, double y, double z, long now) {
        int slot = this.find(x, y, z, now);
        if (slot < 0) {
            if (voice != null) {
                voice.x = x;
                voice.y = y;
                voice.z = z;
            }
            return voice;
        }
        Voice kept = voice;
        if (kept == null) {
            if (!this.on) {
                return null;
            }
            kept = new Voice();
            this.voices.add(kept);
        }
        kept.x = x;
        kept.y = y;
        kept.z = z;
        if (this.postedKnown[slot] && (!kept.known || this.workedAt[slot] >= kept.stamp)) {
            kept.gain = this.postedGain[slot];
            kept.highs = this.postedHighs[slot];
            kept.stamp = this.workedAt[slot];
            kept.known = true;
        }
        return kept;
    }

    public synchronized void close(Voice voice) {
        if (voice != null) {
            voice.closed = true;
            this.voices.remove(voice);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void refresh(long now) {
        int limit = this.low ? 2 : 3;
        int count = 0;
        SoundField soundField = this;
        synchronized (soundField) {
            int total = this.voices.size();
            for (int pass = 0; pass < 2 && count < limit; ++pass) {
                for (int i = 0; i < total && count < limit; ++i) {
                    boolean wanted;
                    Voice voice = this.voices.get((this.voiceCursor + i) % total);
                    boolean bl = pass == 0 ? !voice.known : (wanted = voice.known && (now - voice.stamp >= 300L || now < voice.stamp));
                    if (!wanted || this.taken(voice, count)) continue;
                    this.due[count++] = voice;
                }
            }
            if (total > 0) {
                this.voiceCursor = (this.voiceCursor + limit) % total;
            }
        }
        for (int i = 0; i < count; ++i) {
            Voice voice = this.due[i];
            this.due[i] = null;
            float muffle = this.muffle(voice.x, voice.y, voice.z);
            voice.gain = Occlusion.gain(muffle);
            voice.highs = Occlusion.highs(muffle);
            voice.stamp = now;
            voice.known = true;
        }
    }

    private boolean taken(Voice voice, int count) {
        for (int i = 0; i < count; ++i) {
            if (this.due[i] != voice) continue;
            return true;
        }
        return false;
    }

    private float muffle(double x, double y, double z) {
        if (this.occlusion <= 0) {
            return 0.0f;
        }
        float weight = Occlusion.between(this.probe, this.earX, this.earY, this.earZ, x, y, z, this.low ? 12 : 24);
        return Occlusion.muffle(weight, this.occlusion);
    }

    private int find(double x, double y, double z, long now) {
        for (int i = 0; i < 64; ++i) {
            if (!this.postedUsed[i] || this.postedX[i] != x || this.postedY[i] != y || this.postedZ[i] != z || now - this.postedAt[i] >= 2000L || now < this.postedAt[i]) continue;
            return i;
        }
        return -1;
    }

    private synchronized void forget() {
        for (int i = 0; i < 64; ++i) {
            this.postedUsed[i] = false;
        }
        this.send = 0.0f;
        this.echo = new Echo(this.echo.serial + 1, 0.0f, 0.15f, 1.0f, 0.0f);
        this.probe = null;
    }

    public static final class Echo {
        public final int serial;
        public final float send;
        public final float decay;
        public final float highs;
        public final float decayHighsRatio;
        public final float reflectionsDelay;
        public final float lateDelay;

        Echo(int serial, float send, float decay, float highs, float size) {
            this.serial = serial;
            this.send = send;
            this.decay = decay;
            this.highs = highs;
            this.decayHighsRatio = 0.3f + 0.6f * highs;
            this.reflectionsDelay = Math.min(0.3f, size * 0.006f);
            this.lateDelay = Math.min(0.1f, size * 0.004f);
        }
    }

    public static final class Voice {
        volatile double x;
        volatile double y;
        volatile double z;
        volatile float gain = 1.0f;
        volatile float highs = 1.0f;
        volatile boolean known;
        volatile long stamp;
        volatile boolean closed;
        public int applied = -1;

        Voice() {
        }
    }
}

