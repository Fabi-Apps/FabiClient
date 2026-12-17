/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.air;

import net.millida.core.hud.visual.air.AirMesh;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class PrintTrail {
    public static final int CAPACITY = 256;
    static final int MAX_BODIES = 16;
    static final int SELF = Integer.MIN_VALUE;
    static final double OTHERS_RADIUS = 24.0;
    static final double DRAW_DISTANCE = 40.0;
    static final double TELEPORT = 2.0;
    static final double GROUNDED_DY = 0.001;
    static final float LENGTH = 0.28f;
    static final float WIDTH = 0.28f;
    static final float SPREAD = 0.125f;
    static final float LIFT = 0.012f;
    static final long FADE_IN_MS = 150L;
    static final float FADE_OUT_SHARE = 0.35f;
    static final int MAX_PER_TICK = 2;
    public static final int NONE = 0;
    public static final int SNOW = 1;
    public static final int SAND = 2;
    public static final int RED_SAND = 3;
    public static final int MUD = 4;
    public static final int SOUL = 5;
    public static final int GRASS = 6;
    public static final int PATH = 7;
    public static final int GRAVEL = 8;
    static final int[] COLOR = new int[]{0, 9215413, 10256213, 9325094, 3023385, 0x1E1611, 3428383, 5127208, 0x3C3C3C};
    static final float[] ALPHA = new float[]{0.0f, 0.55f, 0.45f, 0.45f, 0.5f, 0.5f, 0.34f, 0.28f, 0.2f};
    private final double[] scratch = new double[64];
    private final int[] bodyId = new int[16];
    private final boolean[] bodyUsed = new boolean[16];
    private final boolean[] bodySeen = new boolean[16];
    private final double[] bodyX = new double[16];
    private final double[] bodyY = new double[16];
    private final double[] bodyZ = new double[16];
    private final double[] bodyWalked = new double[16];
    private final boolean[] bodyRight = new boolean[16];
    private final double[] printX = new double[256];
    private final double[] printY = new double[256];
    private final double[] printZ = new double[256];
    private final float[] printForwardX = new float[256];
    private final float[] printForwardZ = new float[256];
    private final boolean[] printRight = new boolean[256];
    private final int[] printMaterial = new int[256];
    private final float[] printSky = new float[256];
    private final float[] printBlock = new float[256];
    private final long[] printBorn = new long[256];
    private int head;
    private int count;

    public void clear() {
        this.head = 0;
        this.count = 0;
        for (int i = 0; i < 16; ++i) {
            this.bodyUsed[i] = false;
        }
    }

    public int count() {
        return this.count;
    }

    public void tick(WorldProbe probe, double selfX, double selfY, double selfZ, Look look, boolean placing, long now) {
        int i;
        int bodies;
        if (probe == null) {
            return;
        }
        int n = bodies = look.others ? probe.players(selfX, selfY, selfZ, 24.0, this.scratch) : 0;
        if (bodies <= 0) {
            this.scratch[0] = -2.147483648E9;
            this.scratch[1] = selfX;
            this.scratch[2] = selfY;
            this.scratch[3] = selfZ;
            bodies = 1;
        }
        for (i = 0; i < 16; ++i) {
            this.bodySeen[i] = false;
        }
        for (i = 0; i < bodies; ++i) {
            int at = i * 4;
            this.step(probe, (int)this.scratch[at], this.scratch[at + 1], this.scratch[at + 2], this.scratch[at + 3], look, placing, now);
        }
        for (i = 0; i < 16; ++i) {
            if (this.bodySeen[i]) continue;
            this.bodyUsed[i] = false;
        }
        this.expire(look.lifeMs, now);
    }

    private void step(WorldProbe probe, int id, double x, double y, double z, Look look, boolean placing, long now) {
        int slot = this.slot(id);
        if (slot < 0) {
            return;
        }
        this.bodySeen[slot] = true;
        if (!this.bodyUsed[slot]) {
            this.bodyUsed[slot] = true;
            this.bodyId[slot] = id;
            this.place(slot, x, y, z);
            this.bodyWalked[slot] = 0.0;
            return;
        }
        double dx = x - this.bodyX[slot];
        double dy = y - this.bodyY[slot];
        double dz = z - this.bodyZ[slot];
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length > 2.0) {
            this.place(slot, x, y, z);
            this.bodyWalked[slot] = 0.0;
            return;
        }
        if (Math.abs(dy) > 0.001 || length < 1.0E-4) {
            this.place(slot, x, y, z);
            return;
        }
        double stride = PrintTrail.stride(length);
        double walked = this.bodyWalked[slot] + length;
        for (int placed = 0; walked >= stride && placed < 2; ++placed) {
            int material;
            double along = 1.0 - (walked -= stride) / length;
            along = along < 0.0 ? 0.0 : (along > 1.0 ? 1.0 : along);
            double px = this.bodyX[slot] + dx * along;
            double pz = this.bodyZ[slot] + dz * along;
            boolean bl = this.bodyRight[slot] = !this.bodyRight[slot];
            if (!placing || (material = PrintTrail.material(probe, px, y, pz, look.grass)) == 0) continue;
            this.add(probe, px, y, pz, (float)(dx / length), (float)(dz / length), this.bodyRight[slot], material, now);
        }
        this.bodyWalked[slot] = Math.min(walked, stride);
        this.place(slot, x, y, z);
    }

    static double stride(double perTick) {
        return Math.max(0.55, Math.min(0.9, 0.5 + perTick));
    }

    private void place(int slot, double x, double y, double z) {
        this.bodyX[slot] = x;
        this.bodyY[slot] = y;
        this.bodyZ[slot] = z;
    }

    private int slot(int id) {
        int free = -1;
        for (int i = 0; i < 16; ++i) {
            if (this.bodyUsed[i] && this.bodyId[i] == id) {
                return i;
            }
            if (this.bodyUsed[i] || free >= 0) continue;
            free = i;
        }
        return free;
    }

    public static int material(WorldProbe probe, double x, double y, double z, boolean grass) {
        int bz;
        int by;
        int bx = PrintTrail.floor(x);
        String sound = probe.stepSound(bx, by = PrintTrail.floor(y - 0.01), bz = PrintTrail.floor(z));
        if (sound == null || sound.isEmpty()) {
            return 0;
        }
        if (sound.contains("block.snow.") || sound.contains("block.powder_snow.")) {
            return 1;
        }
        if (sound.contains("block.sand.") || sound.contains("block.suspicious_sand.")) {
            String biome = probe.biome(bx, by + 1, bz);
            return biome != null && biome.contains("badlands") ? 3 : 2;
        }
        if (sound.contains("block.mud.")) {
            return 4;
        }
        if (sound.contains("block.soul_sand.") || sound.contains("block.soul_soil.")) {
            return 5;
        }
        if (grass && sound.contains("block.grass.")) {
            int kind = probe.kind(bx, by, bz);
            return kind == 7 ? 6 : (kind == 1 ? 7 : 0);
        }
        if (grass && sound.contains("block.gravel.")) {
            return 8;
        }
        return 0;
    }

    private void add(WorldProbe probe, double x, double y, double z, float forwardX, float forwardZ, boolean right, int material, long now) {
        int at = this.head;
        this.head = (this.head + 1) % 256;
        this.count = Math.min(256, this.count + 1);
        int bx = PrintTrail.floor(x);
        int by = PrintTrail.floor(y + 0.1);
        int bz = PrintTrail.floor(z);
        this.printX[at] = x;
        this.printY[at] = y;
        this.printZ[at] = z;
        this.printForwardX[at] = forwardX;
        this.printForwardZ[at] = forwardZ;
        this.printRight[at] = right;
        this.printMaterial[at] = material;
        this.printSky[at] = (float)probe.skyLight(bx, by, bz) / 15.0f;
        this.printBlock[at] = (float)probe.blockLight(bx, by, bz) / 15.0f;
        this.printBorn[at] = now;
    }

    private void expire(long lifeMs, long now) {
        while (this.count > 0) {
            int oldest = (this.head - this.count + 256) % 256;
            if (now - this.printBorn[oldest] < lifeMs && now >= this.printBorn[oldest]) {
                return;
            }
            --this.count;
        }
    }

    public int build(AirMesh mesh, double cameraX, double cameraY, double cameraZ, Look look, float daylight, float share, long now) {
        mesh.begin();
        int shown = Math.min(this.count, Math.round(256.0f * share));
        double far = 1600.0;
        for (int i = 0; i < shown && !mesh.full(); ++i) {
            float alpha;
            int at = (this.head - 1 - i + 512) % 256;
            double dx = this.printX[at] - cameraX;
            double dz = this.printZ[at] - cameraZ;
            if (dx * dx + dz * dz > far || (alpha = ALPHA[this.printMaterial[at]] * look.depth * PrintTrail.fade(now - this.printBorn[at], look.lifeMs)) <= 0.004f) continue;
            float light = Math.max(this.printBlock[at], this.printSky[at] * daylight);
            float shade = 0.22f + 0.78f * light;
            int color = COLOR[this.printMaterial[at]];
            PrintTrail.quad(mesh, (float)dx, (float)(this.printY[at] - cameraY) + 0.012f, (float)dz, this.printForwardX[at], this.printForwardZ[at], this.printRight[at], (float)(color >> 16 & 0xFF) / 255.0f * shade, (float)(color >> 8 & 0xFF) / 255.0f * shade, (float)(color & 0xFF) / 255.0f * shade, Math.min(1.0f, alpha));
        }
        return mesh.quads();
    }

    static float fade(long age, long life) {
        if (age < 0L || age >= life) {
            return 0.0f;
        }
        float in = Math.min(1.0f, (float)age / 150.0f);
        float left = (float)(life - age) / ((float)life * 0.35f);
        return in * Math.min(1.0f, left);
    }

    static void quad(AirMesh mesh, float x, float y, float z, float forwardX, float forwardZ, boolean right, float r, float g, float b, float a) {
        float rightX = -forwardZ;
        float rightZ = forwardX;
        float side = right ? 1.0f : -1.0f;
        float cx = x + rightX * 0.125f * side;
        float cz = z + rightZ * 0.125f * side;
        float hl = 0.14f;
        float hw = 0.14f;
        float innerU = right ? 0.4921875f : 0.0078125f;
        float outerU = right ? 0.0078125f : 0.4921875f;
        mesh.corner(0, cx - forwardX * hl - rightX * hw, y, cz - forwardZ * hl - rightZ * hw, innerU, 0.984375f, r, g, b, a);
        mesh.corner(1, cx - forwardX * hl + rightX * hw, y, cz - forwardZ * hl + rightZ * hw, outerU, 0.984375f, r, g, b, a);
        mesh.corner(2, cx + forwardX * hl + rightX * hw, y, cz + forwardZ * hl + rightZ * hw, outerU, 0.015625f, r, g, b, a);
        mesh.corner(3, cx + forwardX * hl - rightX * hw, y, cz + forwardZ * hl - rightZ * hw, innerU, 0.015625f, r, g, b, a);
        mesh.close();
    }

    private static int floor(double value) {
        int truncated = (int)value;
        return value < (double)truncated ? truncated - 1 : truncated;
    }

    public static final class Look {
        public boolean others = true;
        public boolean grass = true;
        public long lifeMs = 20000L;
        public float depth = 0.6f;
    }
}

