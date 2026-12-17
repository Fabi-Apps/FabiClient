/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.light;

public final class LightField {
    public static final double REACH = 7.75;
    static final int BLOCK_MASK = 65535;
    static final int STEPS = 16;
    static final int BRIGHTEST = 240;
    private final double[] x;
    private final double[] y;
    private final double[] z;
    private final double[] luminance;
    private final int count;
    private final double minX;
    private final double minY;
    private final double minZ;
    private final double maxX;
    private final double maxY;
    private final double maxZ;

    LightField(double[] x, double[] y, double[] z, double[] luminance, int count) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.luminance = luminance;
        this.count = count;
        double lowX = Double.POSITIVE_INFINITY;
        double lowY = Double.POSITIVE_INFINITY;
        double lowZ = Double.POSITIVE_INFINITY;
        double highX = Double.NEGATIVE_INFINITY;
        double highY = Double.NEGATIVE_INFINITY;
        double highZ = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < count; ++i) {
            lowX = Math.min(lowX, x[i] - 7.75);
            lowY = Math.min(lowY, y[i] - 7.75);
            lowZ = Math.min(lowZ, z[i] - 7.75);
            highX = Math.max(highX, x[i] + 7.75);
            highY = Math.max(highY, y[i] + 7.75);
            highZ = Math.max(highZ, z[i] + 7.75);
        }
        this.minX = lowX;
        this.minY = lowY;
        this.minZ = lowZ;
        this.maxX = highX;
        this.maxY = highY;
        this.maxZ = highZ;
    }

    public int count() {
        return this.count;
    }

    static double falloff(double luminance, double distance) {
        return distance >= 7.75 ? 0.0 : luminance * (1.0 - distance / 7.75);
    }

    public double at(double px, double py, double pz) {
        if (px < this.minX || px > this.maxX || py < this.minY || py > this.maxY || pz < this.minZ || pz > this.maxZ) {
            return 0.0;
        }
        double best = 0.0;
        for (int i = 0; i < this.count; ++i) {
            double dx = px - this.x[i];
            double dy = py - this.y[i];
            double dz = pz - this.z[i];
            double square = dx * dx + dy * dy + dz * dz;
            if (!(square < 60.0625)) continue;
            best = Math.max(best, LightField.falloff(this.luminance[i], Math.sqrt(square)));
        }
        return best;
    }

    public int blend(int packed, int blockX, int blockY, int blockZ) {
        return LightField.pack(packed, this.at((double)blockX + 0.5, (double)blockY + 0.5, (double)blockZ + 0.5));
    }

    static int pack(int packed, double light) {
        int dynamic = Math.min(240, (int)(light * 16.0));
        return dynamic > (packed & 0xFFFF) ? packed & 0xFFFF0000 | dynamic : packed;
    }

    public int level(int vanilla, int blockX, int blockY, int blockZ) {
        int dynamic = (int)Math.round(this.at((double)blockX + 0.5, (double)blockY + 0.5, (double)blockZ + 0.5));
        return Math.max(vanilla, Math.min(15, dynamic));
    }
}

