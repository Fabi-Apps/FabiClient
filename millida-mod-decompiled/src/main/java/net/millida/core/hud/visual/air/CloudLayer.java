/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.air;

import net.millida.core.hud.visual.air.AirAtlas;
import net.millida.core.hud.visual.air.AirMesh;
import net.millida.core.hud.visual.air.SunPath;

public final class CloudLayer {
    public static final int MAX_PUFFS = 720;
    public static final float SCALE = 0.015625f;
    static final float CELL = 320.0f;
    static final float[] RADIUS = new float[]{0.0f, 520.0f, 720.0f, 960.0f};
    static final int[] PUFFS = new int[]{0, 8, 14, 22};
    static final int BUCKETS = 24;
    static final float BLOCKS_PER_SECOND_PER_STEP = 0.6f;
    static final long MAX_STEP_MS = 250L;
    static final float CLEAR_BELOW = 6.0f;
    static final float FADE_BELOW = 30.0f;
    static final float GOLDEN_ANGLE = 2.39996f;
    static final float DRIFT_RATE = 0.011f;
    static final float SWELL_RATE = 0.013f;
    static final float LIFE_RATE = 0.004f;
    static final int NIGHT_LIT = 5134188;
    static final int SUNSET = 16753274;
    static final int RAIN_LIT = 10133672;
    static final float UNDERSIDE = 0.86f;
    static final float SKY_AMBIENT = 0.3f;
    static final float HORIZON_SKY = 0.55f;
    private final float[] puffX = new float[720];
    private final float[] puffY = new float[720];
    private final float[] puffZ = new float[720];
    private final float[] puffSize = new float[720];
    private final float[] puffAlpha = new float[720];
    private final float[] puffLight = new float[720];
    private final float[] puffRim = new float[720];
    private final float[] puffHaze = new float[720];
    private final int[] puffBucket = new int[720];
    private final float[] sun = new float[3];
    private final float[] lit = new float[3];
    private final float[] under = new float[3];
    private final float[] haze = new float[3];
    private final float[] top = new float[3];
    private final float[] bottom = new float[3];
    private double drift;
    private double clock;
    private long driftAt = Long.MIN_VALUE;
    private int formations;

    public void reset() {
        this.drift = 0.0;
        this.driftAt = Long.MIN_VALUE;
    }

    double drift() {
        return this.drift;
    }

    int formations() {
        return this.formations;
    }

    void clock(double seconds) {
        this.clock = seconds;
    }

    public void advance(long wall, int wind) {
        if (this.driftAt == Long.MIN_VALUE || wall < this.driftAt) {
            this.driftAt = wall;
            return;
        }
        long step = Math.min(250L, wall - this.driftAt);
        this.driftAt = wall;
        double seconds = (double)step / 1000.0;
        this.drift += seconds * (double)wind * (double)0.6f;
        this.clock += seconds;
    }

    static float coverage(float amount, float rain) {
        return Math.min(0.9f, 0.1f + 0.7f * amount + 0.2f * rain);
    }

    public int build(AirMesh mesh, double cameraX, double cameraY, double cameraZ, float yaw, float pitch, Look look, int quality) {
        mesh.begin();
        this.formations = 0;
        if (quality <= 0) {
            return 0;
        }
        float below = look.base - (float)cameraY;
        float heightFade = SunPath.smooth(6.0f, 30.0f, below);
        if (heightFade <= 0.0f) {
            return 0;
        }
        int level = Math.min(3, quality);
        float radius = RADIUS[level];
        int perFormation = PUFFS[level];
        float coverage = CloudLayer.coverage(look.amount, look.rain);
        double shifted = cameraX - this.drift;
        int minX = (int)Math.floor((shifted - (double)radius) / 320.0);
        int maxX = (int)Math.floor((shifted + (double)radius) / 320.0);
        int minZ = (int)Math.floor((cameraZ - (double)radius) / 320.0);
        int maxZ = (int)Math.floor((cameraZ + (double)radius) / 320.0);
        SunPath.sun(look.dayTime < 0L ? 6000L : look.dayTime, this.sun);
        float sunLength = (float)Math.sqrt(this.sun[0] * this.sun[0] + this.sun[2] * this.sun[2]);
        float sunX = sunLength > 1.0E-4f ? this.sun[0] / sunLength : 0.0f;
        float sunZ = sunLength > 1.0E-4f ? this.sun[2] / sunLength : 0.0f;
        float time = (float)this.clock;
        int puffs = 0;
        for (int cx = minX; cx <= maxX && puffs < 720; ++cx) {
            for (int cz = minZ; cz <= maxZ && puffs < 720; ++cz) {
                if (AirAtlas.hash(cx, cz) >= coverage) continue;
                float phase = AirAtlas.hash(cx + 211, cz - 73) * 6.2832f;
                float life = 0.5f + 0.5f * (float)Math.sin(time * 0.004f + phase);
                float grow = 0.7f + 0.3f * life;
                float spanX = (70.0f + AirAtlas.hash(cx + 5, cz + 9) * 80.0f) * grow;
                float spanZ = (50.0f + AirAtlas.hash(cx + 17, cz + 3) * 60.0f) * grow;
                float thick = (18.0f + AirAtlas.hash(cx - 41, cz + 23) * 26.0f) * grow;
                float centerX = (float)((double)((float)cx * 320.0f) + this.drift - cameraX) + (AirAtlas.hash(cx + 91, cz) - 0.5f) * 320.0f * 0.4f;
                float centerZ = (float)((double)((float)cz * 320.0f) - cameraZ) + (AirAtlas.hash(cx, cz + 57) - 0.5f) * 320.0f * 0.4f;
                float formationAlpha = 0.8f + 0.2f * SunPath.smooth(0.1f, 0.6f, life);
                int count = perFormation - (int)(AirAtlas.hash(cx + 3, cz + 7) * (float)(perFormation / 3 + 1));
                ++this.formations;
                for (int p = 0; p < count && puffs < 720; ++p) {
                    float spread = (float)Math.sqrt(((float)p + 0.5f) / (float)count);
                    float angle = (float)p * 2.39996f + phase;
                    float wander = (float)Math.sin(time * 0.011f + (float)p * 1.7f + phase) * 6.0f;
                    float ox = (float)Math.cos(angle) * spread * spanX + wander;
                    float oz = (float)Math.sin(angle) * spread * spanZ + wander * 0.5f;
                    float dome = 1.0f - spread * spread;
                    float oy = thick * dome * (0.6f + 0.4f * AirAtlas.hash(cx + p * 13, cz - p * 7));
                    float swell = 0.88f + 0.12f * (float)Math.sin(time * 0.013f + (float)p * 2.3f + phase);
                    float size = (26.0f + AirAtlas.hash(cx - p, cz + p * 11) * 28.0f) * (0.75f + 0.45f * (1.0f - spread)) * swell * grow;
                    float x = centerX + ox;
                    float z = centerZ + oz;
                    float y = below + size * 0.35f + oy;
                    float horizontal = (float)Math.sqrt(x * x + z * z);
                    float edge = 1.0f - SunPath.smooth(radius * 0.5f, radius, horizontal);
                    if (edge <= 0.0f) continue;
                    float distance = (float)Math.sqrt(x * x + y * y + z * z);
                    float facing = horizontal <= 0.001f ? 0.0f : (x * sunX + z * sunZ) / horizontal;
                    this.puffX[puffs] = x;
                    this.puffY[puffs] = y;
                    this.puffZ[puffs] = z;
                    this.puffSize[puffs] = size;
                    this.puffAlpha[puffs] = 0.95f * edge * heightFade * formationAlpha * (0.8f + 0.2f * (1.0f - spread)) * look.opacity;
                    this.puffLight[puffs] = thick <= 0.0f ? 1.0f : Math.min(1.0f, oy / thick + 0.15f);
                    this.puffRim[puffs] = Math.max(0.0f, facing) * (0.35f + 0.65f * spread);
                    this.puffHaze[puffs] = SunPath.smooth(radius * 0.3f, radius, horizontal) * 0.55f;
                    this.puffBucket[puffs] = Math.min(23, (int)(distance / (radius * 1.3f) * 24.0f));
                    ++puffs;
                }
            }
        }
        this.emit(mesh, puffs, yaw, pitch, look);
        return mesh.quads();
    }

    float shade(double worldX, double worldZ, float coverage) {
        int homeX = (int)Math.floor((worldX - this.drift) / 320.0);
        int homeZ = (int)Math.floor(worldZ / 320.0);
        float time = (float)this.clock;
        float best = 0.0f;
        for (int cx = homeX - 1; cx <= homeX + 1; ++cx) {
            for (int cz = homeZ - 1; cz <= homeZ + 1; ++cz) {
                if (AirAtlas.hash(cx, cz) >= coverage) continue;
                float phase = AirAtlas.hash(cx + 211, cz - 73) * 6.2832f;
                float life = 0.5f + 0.5f * (float)Math.sin(time * 0.004f + phase);
                float grow = 0.7f + 0.3f * life;
                float spanX = (70.0f + AirAtlas.hash(cx + 5, cz + 9) * 80.0f) * grow;
                float spanZ = (50.0f + AirAtlas.hash(cx + 17, cz + 3) * 60.0f) * grow;
                double centerX = (double)((float)cx * 320.0f) + this.drift + (double)((AirAtlas.hash(cx + 91, cz) - 0.5f) * 320.0f * 0.4f);
                double centerZ = (float)cz * 320.0f + (AirAtlas.hash(cx, cz + 57) - 0.5f) * 320.0f * 0.4f;
                double dx = (worldX - centerX) / (double)spanX;
                double dz = (worldZ - centerZ) / (double)spanZ;
                float reach = (float)(dx * dx + dz * dz);
                best = Math.max(best, 1.0f - SunPath.smooth(0.3f, 1.05f, reach));
            }
        }
        return best;
    }

    private void emit(AirMesh mesh, int puffs, float yaw, float pitch, Look look) {
        double yawRad = Math.toRadians(yaw);
        double pitchRad = Math.toRadians(pitch);
        float sy = (float)Math.sin(yawRad);
        float cy = (float)Math.cos(yawRad);
        float sp = (float)Math.sin(pitchRad);
        float cp = (float)Math.cos(pitchRad);
        float forwardX = -sy * cp;
        float forwardY = -sp;
        float forwardZ = cy * cp;
        float rightX = -cy;
        float rightZ = -sy;
        float upX = -rightZ * forwardY;
        float upY = rightZ * forwardX - rightX * forwardZ;
        float upZ = rightX * forwardY;
        float day = SunPath.daylight(look.dayTime);
        float dusk = SunPath.twilight(look.dayTime);
        float rain = Math.max(0.0f, Math.min(1.0f, look.rain));
        float gray = 0.35f + 0.65f * day;
        for (int c = 0; c < 3; ++c) {
            int shift = 16 - c * 8;
            float sky = CloudLayer.channel(look.sky, shift);
            float night = CloudLayer.channel(5134188, shift);
            float wet = CloudLayer.channel(10133672, shift) * gray;
            float topBase = CloudLayer.lerp(night, 1.0f, day);
            float underBase = CloudLayer.lerp(night * 0.8f, CloudLayer.lerp(0.86f, sky, 0.3f), day);
            this.lit[c] = CloudLayer.lerp(topBase, wet, rain * 0.75f);
            this.under[c] = CloudLayer.lerp(underBase, wet * 0.8f, rain * 0.75f);
            this.haze[c] = sky;
        }
        float nightAlpha = 0.7f + 0.3f * day;
        for (int bucket = 23; bucket >= 0; --bucket) {
            for (int i = 0; i < puffs && !mesh.full(); ++i) {
                if (this.puffBucket[i] != bucket) continue;
                float warm = dusk * this.puffRim[i];
                for (int c = 0; c < 3; ++c) {
                    float sunset = CloudLayer.channel(16753274, 16 - c * 8);
                    float upper = CloudLayer.lerp(this.lit[c], this.haze[c], this.puffHaze[i]) * (0.92f + 0.08f * this.puffLight[i]);
                    float lower = CloudLayer.lerp(this.under[c], this.haze[c], this.puffHaze[i]) * (0.88f + 0.12f * this.puffLight[i]);
                    this.top[c] = Math.min(1.0f, CloudLayer.lerp(upper, sunset, warm * 0.8f) + warm * 0.15f);
                    this.bottom[c] = CloudLayer.lerp(lower, sunset * 0.6f, warm * 0.35f);
                }
                float alpha = this.puffAlpha[i] * nightAlpha;
                float s = this.puffSize[i] * 0.015625f;
                float x = this.puffX[i] * 0.015625f;
                float y = this.puffY[i] * 0.015625f;
                float z = this.puffZ[i] * 0.015625f;
                float rx = rightX * s;
                float rz = rightZ * s;
                float ux = upX * s;
                float uy = upY * s;
                float uz = upZ * s;
                mesh.corner(0, x - rx - ux, y - uy, z - rz - uz, 0.5078125f, 0.984375f, this.bottom[0], this.bottom[1], this.bottom[2], alpha);
                mesh.corner(1, x + rx - ux, y - uy, z + rz - uz, 0.9921875f, 0.984375f, this.bottom[0], this.bottom[1], this.bottom[2], alpha);
                mesh.corner(2, x + rx + ux, y + uy, z + rz + uz, 0.9921875f, 0.015625f, this.top[0], this.top[1], this.top[2], alpha);
                mesh.corner(3, x - rx + ux, y + uy, z - rz + uz, 0.5078125f, 0.015625f, this.top[0], this.top[1], this.top[2], alpha);
                mesh.close();
            }
        }
    }

    private static float channel(int rgb, int shift) {
        return (float)(rgb >> shift & 0xFF) / 255.0f;
    }

    private static float lerp(float from, float to, float share) {
        return from + (to - from) * share;
    }

    public static final class Look {
        public float amount = 0.5f;
        public float base = 192.0f;
        public int wind = 3;
        public long dayTime = -1L;
        public float rain;
        public int sky = 7907327;
        public float opacity = 1.0f;
    }
}

