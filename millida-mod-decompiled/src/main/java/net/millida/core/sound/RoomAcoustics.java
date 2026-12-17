/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.sound.Occlusion;
import net.millida.core.sound.SoundMaterial;

public final class RoomAcoustics {
    public static final int RAYS = 24;
    public static final int RAYS_LOW = 12;
    public static final int REACH = 28;
    public static final int REACH_LOW = 16;
    static final float OPEN_SHARE = 0.45f;
    static final float MIN_DECAY = 0.15f;
    static final float MAX_DECAY = 4.0f;
    static final float DECAY_SCALE = 0.032f;
    static final float MIN_ABSORB = 0.05f;
    static final float FULL_SIZE = 2.5f;
    static final float SMALL_ROOM = 0.35f;
    private final int rays;
    private final int reach;
    private final float[] directions;
    private final float[] distance;
    private final int[] material;
    private int cursor;

    public RoomAcoustics(int rays, int reach) {
        this.rays = rays;
        this.reach = reach;
        this.directions = RoomAcoustics.sphere(rays);
        this.distance = new float[rays];
        this.material = new int[rays];
        for (int i = 0; i < rays; ++i) {
            this.distance[i] = reach;
        }
    }

    public int rays() {
        return this.rays;
    }

    public void cast(WorldProbe probe, double x, double y, double z, int count) {
        for (int i = 0; i < count && i < this.rays; ++i) {
            int ray = this.cursor;
            this.cursor = (this.cursor + 1) % this.rays;
            this.castOne(probe, x, y, z, ray);
        }
    }

    public void measure(Room out) {
        RoomAcoustics.measure(this.distance, this.material, this.rays, this.reach, out);
    }

    private void castOne(WorldProbe probe, double x, double y, double z, int ray) {
        float dx = this.directions[ray * 3];
        float dy = this.directions[ray * 3 + 1];
        float dz = this.directions[ray * 3 + 2];
        int lastX = Occlusion.floor(x);
        int lastY = Occlusion.floor(y);
        int lastZ = Occlusion.floor(z);
        for (int step = 1; step <= this.reach; ++step) {
            int cx = Occlusion.floor(x + (double)(dx * (float)step));
            int cy = Occlusion.floor(y + (double)(dy * (float)step));
            int cz = Occlusion.floor(z + (double)(dz * (float)step));
            if (cx == lastX && cy == lastY && cz == lastZ) continue;
            lastX = cx;
            lastY = cy;
            lastZ = cz;
            int found = SoundMaterial.at(probe, cx, cy, cz);
            if (found == 0 || found == 12) continue;
            this.distance[ray] = step;
            this.material[ray] = found;
            return;
        }
        this.distance[ray] = this.reach;
        this.material[ray] = lastY < probe.top(lastX, lastZ) ? 1 : 0;
    }

    static void measure(float[] distance, int[] material, int rays, int reach, Room out) {
        int hits = 0;
        float reachSum = 0.0f;
        float lost = 0.0f;
        float reflect = 0.0f;
        float bright = 0.0f;
        for (int i = 0; i < rays; ++i) {
            if (material[i] == 0) {
                lost += 1.0f;
                continue;
            }
            ++hits;
            reachSum += distance[i];
            lost += 1.0f - SoundMaterial.reflect(material[i]);
            reflect += SoundMaterial.reflect(material[i]);
            bright += SoundMaterial.bright(material[i]);
        }
        if (hits == 0 || rays == 0) {
            out.amount = 0.0f;
            out.decay = 0.15f;
            out.bright = 1.0f;
            out.size = reach;
            return;
        }
        float size = reachSum / (float)hits;
        float enclosed = (float)hits / (float)rays;
        float absorb = Math.max(0.05f, lost / (float)rays);
        float closed = RoomAcoustics.clamp((enclosed - 0.45f) / 0.55f);
        float roomy = Math.max(0.35f, Math.min(1.0f, size / 2.5f));
        out.amount = RoomAcoustics.clamp(closed * (reflect / (float)hits) * roomy);
        out.decay = Math.max(0.15f, Math.min(4.0f, 0.032f * size / absorb));
        out.bright = RoomAcoustics.clamp(bright / (float)hits);
        out.size = size;
    }

    static float[] sphere(int count) {
        float[] out = new float[count * 3];
        double golden = Math.PI * (3.0 - Math.sqrt(5.0));
        for (int i = 0; i < count; ++i) {
            double height = 1.0 - ((double)i + 0.5) * 2.0 / (double)count;
            double ring = Math.sqrt(1.0 - height * height);
            double turn = golden * (double)i;
            out[i * 3] = (float)(Math.cos(turn) * ring);
            out[i * 3 + 1] = (float)height;
            out[i * 3 + 2] = (float)(Math.sin(turn) * ring);
        }
        return out;
    }

    private static float clamp(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }

    public static final class Room {
        public float amount;
        public float decay;
        public float bright = 1.0f;
        public float size;
    }
}

