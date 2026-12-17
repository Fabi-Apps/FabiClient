/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import java.util.Random;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class Ambience {
    public static final String WIND = "wind";
    public static final String BIRDS = "birds";
    public static final String CRICKETS = "crickets";
    public static final String DRIPS = "drips";
    static final String WIND_SOUND = "minecraft:item.elytra.flying";
    static final String BIRD_SOUND = "minecraft:entity.parrot.ambient";
    static final String CRICKET_SOUND = "minecraft:block.firefly_bush.idle";
    static final String DRIP_SOUND = "minecraft:block.pointed_dripstone.drip_water";
    static final long DAY_START = 0L;
    static final long DAY_END = 12000L;
    static final long NIGHT_START = 13000L;
    static final long NIGHT_END = 23000L;
    static final int HIGH = 110;
    static final int CAVE_TOP = 48;
    static final int OPEN_SKY = 12;
    static final long BASE_WIND = 11000L;
    static final long BASE_BIRDS = 9000L;
    static final long BASE_CRICKETS = 6000L;
    static final long BASE_DRIPS = 4500L;
    private static final String[] WINDY = new String[]{"peaks", "windswept", "hills", "ocean", "beach", "badlands", "savanna", "plains", "meadow", "desert", "snowy", "frozen", "ice", "stony_shore", "grove", "jagged"};
    private static final String[] GREEN = new String[]{"forest", "plains", "meadow", "jungle", "taiga", "birch", "cherry", "savanna", "swamp", "grove", "flower", "orchard", "garden"};
    private static final String[] DRY = new String[]{"desert", "badlands", "ocean", "ice", "frozen", "peaks", "deep_dark", "nether", "end"};
    private final Random random;
    private final Call call = new Call();
    private long nextWind = Long.MIN_VALUE;
    private long nextBirds = Long.MIN_VALUE;
    private long nextCrickets = Long.MIN_VALUE;
    private long nextDrips = Long.MIN_VALUE;

    public Ambience(Random random) {
        this.random = random;
    }

    public void reset() {
        this.nextWind = Long.MIN_VALUE;
        this.nextBirds = Long.MIN_VALUE;
        this.nextCrickets = Long.MIN_VALUE;
        this.nextDrips = Long.MIN_VALUE;
    }

    public Call next(WorldProbe probe, Look look, double px, double py, double pz, long dayTime, boolean raining, boolean inFluid, long now) {
        boolean night;
        if (probe == null || inFluid || look.volume <= 0.0f) {
            return null;
        }
        int x = (int)Math.floor(px);
        int y = (int)Math.floor(py);
        int z = (int)Math.floor(pz);
        int top = probe.top(x, z);
        boolean open = top != -2147483647 && y + 2 >= top && probe.skyLight(x, y + 1, z) >= 12;
        boolean cave = !open && y < 48 && probe.skyLight(x, y + 1, z) <= 3 && top != -2147483647 && top > y + 5;
        String biome = probe.biome(x, y, z);
        boolean day = dayTime < 0L || dayTime % 24000L >= 0L && dayTime % 24000L < 12000L;
        boolean bl = night = dayTime >= 0L && dayTime % 24000L >= 13000L && dayTime % 24000L < 23000L;
        if (look.wind && open && (py >= 110.0 || Ambience.contains(biome, WINDY)) && this.due(0, now)) {
            return this.place(WIND, WIND_SOUND, 0.1f + (raining ? 0.05f : 0.0f) + (py >= 110.0 ? 0.05f : 0.0f), 0.55f + this.random.nextFloat() * 0.25f, look, now, px, py, pz, 8.0, 16.0, 3.0);
        }
        if (look.birds && open && day && !raining && Ambience.contains(biome, GREEN) && this.due(1, now)) {
            return this.place(BIRDS, BIRD_SOUND, 0.28f, 1.55f + this.random.nextFloat() * 0.4f, look, now, px, py, pz, 7.0, 15.0, 5.0);
        }
        if (look.crickets && open && night && !raining && !Ambience.contains(biome, DRY) && this.due(2, now)) {
            return this.place(CRICKETS, CRICKET_SOUND, 0.3f, 0.95f + this.random.nextFloat() * 0.2f, look, now, px, py, pz, 4.0, 9.0, 0.0);
        }
        if (look.drips && cave && this.due(3, now)) {
            return this.place(DRIPS, DRIP_SOUND, 0.45f, 0.85f + this.random.nextFloat() * 0.4f, look, now, px, py, pz, 3.0, 9.0, 1.0);
        }
        return null;
    }

    private boolean due(int voice, long now) {
        long at = voice == 0 ? this.nextWind : (voice == 1 ? this.nextBirds : (voice == 2 ? this.nextCrickets : this.nextDrips));
        return at == Long.MIN_VALUE || now >= at;
    }

    private void schedule(int voice, long now, float rate) {
        long base = voice == 0 ? 11000L : (voice == 1 ? 9000L : (voice == 2 ? 6000L : 4500L));
        long wait = (long)((float)base * (0.3f + this.random.nextFloat() * 1.4f) / Math.max(0.25f, rate));
        long at = now + wait;
        if (voice == 0) {
            this.nextWind = at;
        } else if (voice == 1) {
            this.nextBirds = at;
        } else if (voice == 2) {
            this.nextCrickets = at;
        } else {
            this.nextDrips = at;
        }
    }

    private Call place(String voice, String id, float loudness, float pitch, Look look, long now, double px, double py, double pz, double near, double far, double lift) {
        int index = WIND.equals(voice) ? 0 : (BIRDS.equals(voice) ? 1 : (CRICKETS.equals(voice) ? 2 : 3));
        this.schedule(index, now, look.rate);
        return this.fill(voice, id, loudness, pitch, look, px, py, pz, near, far, lift);
    }

    private Call fill(String voice, String id, float loudness, float pitch, Look look, double px, double py, double pz, double near, double far, double lift) {
        double angle = this.random.nextDouble() * Math.PI * 2.0;
        double reach = near + this.random.nextDouble() * (far - near);
        this.call.voice = voice;
        this.call.id = id;
        this.call.x = px + Math.cos(angle) * reach;
        this.call.z = pz + Math.sin(angle) * reach;
        this.call.y = py + 1.0 + this.random.nextDouble() * lift;
        this.call.volume = Math.min(1.0f, loudness * look.volume * 2.0f);
        this.call.pitch = pitch;
        return this.call;
    }

    static boolean contains(String biome, String[] parts) {
        if (biome == null || biome.isEmpty()) {
            return false;
        }
        for (String part : parts) {
            if (!biome.contains(part)) continue;
            return true;
        }
        return false;
    }

    public static final class Call {
        public String id = "";
        public double x;
        public double y;
        public double z;
        public float volume;
        public float pitch = 1.0f;
        public String voice = "";
    }

    public static final class Look {
        public boolean wind = true;
        public boolean birds = true;
        public boolean crickets = true;
        public boolean drips = true;
        public float volume = 0.4f;
        public float rate = 1.0f;
    }
}

