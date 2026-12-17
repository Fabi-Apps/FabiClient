/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRarity;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.FxShapes;
import net.millida.core.hud.visual.light.DynamicLights;
import net.millida.core.hud.visual.light.LightTint;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class FxGlows {
    public static final int MAX_LIGHTS = 24;
    public static final int MAX_BLOCKS = 24;
    public static final int MAX_THINGS = 48;
    static final int BLOCK_REACH = 7;
    static final int BLOCK_REACH_Y = 4;
    static final int BLOCK_REACH_LOW = 5;
    static final int BLOCK_LIGHT_MIN = 7;
    static final long BLOCK_SCAN_MS = 1000L;
    static final long THING_SCAN_MS = 100L;
    static final int FLOOR_SEARCH = 4;
    static final float POOL_SHARE = 0.38f;
    static final float POOL_LIFT = 0.03f;
    static final double THING_RADIUS = 32.0;
    static final float BEAM_HEIGHT = 2.6f;
    static final long FLASH_MS = 700L;
    static final long FADE_IN_MS = 400L;
    static final int[] RARITY = new int[]{0, -7846, -11141121, -43521};
    public final Lights lights = new Lights();
    public final Beams beams = new Beams();
    public final Crystals crystals = new Crystals();
    private final double[] tintData = new double[120];
    private final int[] tintColor = new int[24];
    private final double[] lightX = new double[24];
    private final double[] lightY = new double[24];
    private final double[] lightZ = new double[24];
    private final double[] lightFloor = new double[24];
    private final float[] lightReach = new float[24];
    private final int[] lightColor = new int[24];
    private int lightCount;
    private final double[] blockX = new double[24];
    private final double[] blockY = new double[24];
    private final double[] blockZ = new double[24];
    private final double[] blockFloor = new double[24];
    private final float[] blockReach = new float[24];
    private final int[] blockColor = new int[24];
    private int blockCount;
    private long scannedAt = -4611686018427387904L;
    private long thingsAt = -4611686018427387904L;
    private final double[] thingData = new double[288];
    private final String[] thingIds = new String[48];
    private final double[] itemX = new double[48];
    private final double[] itemY = new double[48];
    private final double[] itemZ = new double[48];
    private final int[] itemColor = new int[48];
    private final int[] itemTier = new int[48];
    private final int[] itemId = new int[48];
    private final long[] itemBorn = new long[48];
    private int itemCount;
    private final int[] seenId = new int[48];
    private final long[] seenBorn = new long[48];
    private int seenCount;
    private final double[] crystalX = new double[48];
    private final double[] crystalY = new double[48];
    private final double[] crystalZ = new double[48];
    private int crystalCount;

    boolean wanted() {
        return this.lights.on || this.beams.on || this.crystals.on;
    }

    int live() {
        return this.lightCount + this.blockCount + this.itemCount + this.crystalCount;
    }

    void reset() {
        this.lightCount = 0;
        this.blockCount = 0;
        this.itemCount = 0;
        this.seenCount = 0;
        this.crystalCount = 0;
        this.scannedAt = -4611686018427387904L;
        this.thingsAt = -4611686018427387904L;
    }

    void tick(WorldProbe probe, double x, double y, double z, long now, boolean low) {
        if (probe == null) {
            this.reset();
            return;
        }
        if (this.lights.on) {
            this.dynamicLights(probe);
            if (this.lights.blocks) {
                if (now - this.scannedAt >= 1000L || now < this.scannedAt) {
                    this.scannedAt = now;
                    this.blocks(probe, x, y, z, low);
                }
            } else {
                this.blockCount = 0;
            }
        } else {
            this.lightCount = 0;
            this.blockCount = 0;
        }
        if (this.beams.on || this.crystals.on) {
            if (now - this.thingsAt >= 100L || now < this.thingsAt) {
                this.thingsAt = now;
                this.things(probe, x, y, z, now);
            }
        } else {
            this.itemCount = 0;
            this.crystalCount = 0;
            this.seenCount = 0;
        }
    }

    private void dynamicLights(WorldProbe probe) {
        int count = DynamicLights.tints(this.tintData, this.tintColor);
        this.lightCount = 0;
        for (int i = 0; i < count; ++i) {
            int at = i * 5;
            this.lightX[this.lightCount] = this.tintData[at];
            this.lightY[this.lightCount] = this.tintData[at + 2] - 0.4;
            this.lightZ[this.lightCount] = this.tintData[at + 3];
            this.lightFloor[this.lightCount] = FxGlows.floor(probe, this.tintData[at], this.tintData[at + 1] + 0.5, this.tintData[at + 3]);
            this.lightReach[this.lightCount] = (float)(this.tintData[at + 4] / 15.0);
            this.lightColor[this.lightCount] = this.tintColor[i];
            ++this.lightCount;
        }
    }

    private void blocks(WorldProbe probe, double px, double py, double pz, boolean low) {
        this.blockCount = 0;
        int reach = low ? 5 : 7;
        int cx = (int)Math.floor(px);
        int cy = (int)Math.floor(py);
        int cz = (int)Math.floor(pz);
        for (int dy = -4; dy <= 4 && this.blockCount < 24; ++dy) {
            for (int dx = -reach; dx <= reach && this.blockCount < 24; ++dx) {
                for (int dz = -reach; dz <= reach && this.blockCount < 24; ++dz) {
                    int color;
                    int bx = cx + dx;
                    int by = cy + dy;
                    int bz = cz + dz;
                    int level = probe.blockLight(bx, by, bz);
                    if (level < 7 || !FxGlows.source(probe, bx, by, bz, level) || (color = LightTint.of(probe.blockId(bx, by, bz))) == 0) continue;
                    this.blockX[this.blockCount] = (double)bx + 0.5;
                    this.blockY[this.blockCount] = (double)by + 0.5;
                    this.blockZ[this.blockCount] = (double)bz + 0.5;
                    this.blockFloor[this.blockCount] = FxGlows.floor(probe, (double)bx + 0.5, (double)by + 0.5, (double)bz + 0.5);
                    this.blockReach[this.blockCount] = (float)level / 15.0f;
                    this.blockColor[this.blockCount] = color;
                    ++this.blockCount;
                }
            }
        }
    }

    static boolean source(WorldProbe probe, int x, int y, int z, int level) {
        return probe.blockLight(x + 1, y, z) < level && probe.blockLight(x - 1, y, z) < level && probe.blockLight(x, y + 1, z) < level && probe.blockLight(x, y - 1, z) < level && probe.blockLight(x, y, z + 1) < level && probe.blockLight(x, y, z - 1) < level;
    }

    static double floor(WorldProbe probe, double x, double y, double z) {
        int start;
        int bx = (int)Math.floor(x);
        int bz = (int)Math.floor(z);
        for (int by = start = (int)Math.floor(y); by >= start - 4; --by) {
            int kind = probe.kind(bx, by, bz);
            if (kind != 1 && kind != 7 && kind != 5) continue;
            return (double)by + 1.0;
        }
        return Double.NaN;
    }

    private void things(WorldProbe probe, double x, double y, double z, long now) {
        int i;
        int count = probe.things(x, y, z, 32.0, this.thingData, this.thingIds);
        this.itemCount = 0;
        this.crystalCount = 0;
        for (i = 0; i < count; ++i) {
            int tier;
            int at = i * 6;
            int kind = (int)this.thingData[at];
            if (kind == 2) {
                this.crystalX[this.crystalCount] = this.thingData[at + 1];
                this.crystalY[this.crystalCount] = this.thingData[at + 2];
                this.crystalZ[this.crystalCount] = this.thingData[at + 3];
                ++this.crystalCount;
                continue;
            }
            if (kind != 1 || !this.beams.on || (tier = FxRarity.tier((int)this.thingData[at + 4], this.thingIds[i])) < this.beams.minTier) continue;
            int id = (int)this.thingData[at + 5];
            this.itemX[this.itemCount] = this.thingData[at + 1];
            this.itemY[this.itemCount] = this.thingData[at + 2];
            this.itemZ[this.itemCount] = this.thingData[at + 3];
            this.itemTier[this.itemCount] = tier;
            this.itemColor[this.itemCount] = RARITY[Math.min(RARITY.length - 1, tier)];
            this.itemId[this.itemCount] = id;
            this.itemBorn[this.itemCount] = this.born(id, now);
            ++this.itemCount;
        }
        this.seenCount = 0;
        for (i = 0; i < this.itemCount; ++i) {
            this.seenId[this.seenCount] = this.itemId[i];
            this.seenBorn[this.seenCount] = this.itemBorn[i];
            ++this.seenCount;
        }
    }

    private long born(int id, long now) {
        for (int i = 0; i < this.seenCount; ++i) {
            if (this.seenId[i] != id) continue;
            return this.seenBorn[i];
        }
        return now;
    }

    void draw(FxMesh mesh, long now, boolean halos) {
        int i;
        if (this.lights.on) {
            for (i = 0; i < this.lightCount; ++i) {
                this.pool(mesh, this.lightX[i], this.lightY[i], this.lightZ[i], this.lightFloor[i], this.lightReach[i], this.lightColor[i], halos);
            }
            for (i = 0; i < this.blockCount; ++i) {
                this.pool(mesh, this.blockX[i], this.blockY[i], this.blockZ[i], this.blockFloor[i], this.blockReach[i], this.blockColor[i], halos);
            }
        }
        if (this.beams.on) {
            for (i = 0; i < this.itemCount; ++i) {
                this.beam(mesh, i, now, halos);
            }
        }
        if (this.crystals.on) {
            for (i = 0; i < this.crystalCount; ++i) {
                this.crystal(mesh, this.crystalX[i], this.crystalY[i], this.crystalZ[i], i, now, halos);
            }
        }
    }

    private void pool(FxMesh mesh, double x, double y, double z, double floor, float reach, int color, boolean halos) {
        float share = this.lights.strength * reach;
        if (share <= 0.01f) {
            return;
        }
        float r = FxColor.red(color);
        float g = FxColor.green(color);
        float b = FxColor.blue(color);
        if (!Double.isNaN(floor)) {
            float half = (float)(2.9449999630451202 * (double)(0.5f + 0.5f * reach));
            mesh.ground(x, floor + (double)0.03f, z, half, 0.0f, 0, r, g, b, share * 0.32f);
        }
        if (halos) {
            mesh.sprite(x, y, z, 0.9f + 0.6f * reach, 0.0f, 0, r, g, b, share * 0.22f);
        }
    }

    private void beam(FxMesh mesh, int i, long now, boolean halos) {
        int color = this.beams.ownColor ? this.beams.look.pick((float)this.itemTier[i] / 3.0f, now) : this.itemColor[i];
        float r = FxColor.red(color);
        float g = FxColor.green(color);
        float b = FxColor.blue(color);
        long age = now - this.itemBorn[i];
        float appear = FxEase.outCubic(FxEase.clamp((float)age / 400.0f));
        float pulse = 0.85f + 0.15f * (float)Math.sin((double)now / 260.0 + (double)this.itemId[i]);
        float glow = this.beams.look.glow;
        float base = (float)(this.itemY[i] - mesh.originY) + 0.1f;
        float ox = (float)(this.itemX[i] - mesh.originX);
        float oz = (float)(this.itemZ[i] - mesh.originZ);
        float height = 2.6f * (0.6f + 0.2f * (float)this.itemTier[i]) * appear;
        float alpha = pulse * appear;
        FxRibbon.line(mesh, ox, base, oz, ox, base + height, oz, 0.07f, r, g, b, alpha, 0.0f);
        if (halos && glow > 0.0f) {
            FxRibbon.line(mesh, ox, base, oz, ox, base + height, oz, 0.3f, r, g, b, alpha * glow * 0.45f, 0.0f);
        }
        mesh.ground(this.itemX[i], this.itemY[i] + 0.02, this.itemZ[i], 0.45f + 0.05f * (float)this.itemTier[i], (float)now / 900.0f, 1, r, g, b, 0.45f * pulse * appear);
        if (this.beams.flash && age >= 0L && age < 700L && this.itemTier[i] >= 2) {
            float k = (float)age / 700.0f;
            float fade = (1.0f - k) * (1.0f - k);
            mesh.sprite(this.itemX[i], this.itemY[i] + 0.35, this.itemZ[i], 0.4f + 1.6f * FxEase.outCubic(k), 0.0f, 0, r, g, b, fade);
            mesh.ground(this.itemX[i], this.itemY[i] + 0.03, this.itemZ[i], 0.3f + 2.2f * FxEase.outCubic(k), 0.0f, 1, r, g, b, fade * 0.8f);
        }
    }

    private void crystal(FxMesh mesh, double x, double y, double z, int index, long now, boolean halos) {
        FxLook look = this.crystals.look;
        float bob = (float)Math.sin((double)now / 1000.0 * 2.0 + (double)index) * 0.25f;
        double cy = y + 1.2 + (double)bob;
        int color = look.pick(0.5f + 0.5f * (float)Math.sin((double)now / 1400.0 + (double)index), now);
        float r = FxColor.red(color);
        float g = FxColor.green(color);
        float b = FxColor.blue(color);
        if (halos && look.glow > 0.0f) {
            mesh.sprite(x, cy, z, 1.6f + 0.2f * (float)Math.sin((double)now / 300.0), 0.0f, 0, r, g, b, 0.55f * look.glow);
        }
        mesh.sprite(x, cy, z, 0.5f, 0.0f, 0, r, g, b, 0.8f);
        if (this.crystals.frame) {
            float turn = (float)now / 1000.0f * 1.4f + (float)index;
            FxShapes.cube(mesh, x, cy, z, 0.55f, turn, 0.785f, color, 0.85f);
            FxShapes.cube(mesh, x, cy, z, 0.38f, -turn * 1.3f, 0.615f, look.pick(0.0f, now), 0.7f);
        }
        mesh.ground(x, y + 0.02, z, 1.1f, (float)now / 1200.0f, 1, r, g, b, 0.35f);
    }

    public static final class Lights {
        public boolean on;
        public boolean blocks;
        public float strength = 0.6f;
    }

    public static final class Beams {
        public boolean on;
        public boolean flash;
        public int minTier = 2;
        public boolean ownColor;
        public final FxLook look = new FxLook();
    }

    public static final class Crystals {
        public boolean on;
        public boolean frame = true;
        public final FxLook look = new FxLook();
    }
}

