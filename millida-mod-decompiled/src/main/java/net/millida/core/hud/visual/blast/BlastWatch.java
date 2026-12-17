/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blast;

import net.millida.core.hud.visual.blast.Materials;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class BlastWatch {
    public static final int MAX_ACTIVE = 3;
    public static final long ACTIVE_MS = 900L;
    public static final long SHAKE_MS = 700L;
    public static final long FLASH_MS = 260L;
    public static final float DEFAULT_RADIUS = 4.0f;
    public static final double MAX_DISTANCE = 96.0;
    public static final float MAX_SHAKE_DEGREES = 1.6f;
    public static final float MAX_FLASH = 0.45f;
    public static final int PALETTE = 6;
    public static final int SAMPLES = 10;
    public static final int FALLBACK = -8553091;
    public static final int FALLBACK_SOIL = -7640245;
    private static final BlastWatch CLIENT = new BlastWatch();
    private final long[] started = new long[3];
    private final float[] shakeAmount = new float[3];
    private final float[] flashAmount = new float[3];
    private final float[] seed = new float[3];
    private final float[] shake = new float[2];
    private final int[] palette = new int[6];
    private int dropped;

    public BlastWatch() {
        for (int i = 0; i < 3; ++i) {
            this.started[i] = Long.MIN_VALUE;
        }
    }

    public static BlastWatch client() {
        return CLIENT;
    }

    public static float falloff(double distance, float radius) {
        double reach = (double)Math.max(1.0f, radius) * 8.0 + 8.0;
        return (float)Math.max(0.0, Math.min(1.0, 1.0 - distance / reach));
    }

    public int active(long now) {
        int live = 0;
        for (int i = 0; i < 3; ++i) {
            if (this.started[i] == Long.MIN_VALUE || now - this.started[i] >= 900L) continue;
            ++live;
        }
        return live;
    }

    public int dropped() {
        return this.dropped;
    }

    public boolean admit(double distance, float radius, float shakeShare, boolean flash, long now) {
        if (distance > 96.0) {
            return false;
        }
        int free = -1;
        for (int i = 0; i < 3 && free < 0; ++i) {
            if (this.started[i] != Long.MIN_VALUE && now - this.started[i] < 900L) continue;
            free = i;
        }
        if (free < 0) {
            ++this.dropped;
            return false;
        }
        float near = BlastWatch.falloff(distance, radius);
        float size = Math.max(0.5f, Math.min(2.0f, radius / 4.0f));
        this.started[free] = now;
        this.shakeAmount[free] = Math.max(0.0f, Math.min(1.0f, shakeShare)) * near * size;
        this.flashAmount[free] = flash ? near * near : 0.0f;
        this.seed[free] = (float)((double)(now % 997L) * 0.37);
        return true;
    }

    public float[] shake(long now) {
        float yaw = 0.0f;
        float pitch = 0.0f;
        for (int i = 0; i < 3; ++i) {
            long age;
            if (this.started[i] == Long.MIN_VALUE || (age = now - this.started[i]) < 0L || age >= 700L || this.shakeAmount[i] <= 0.0f) continue;
            float k = 1.0f - (float)age / 700.0f;
            float amount = this.shakeAmount[i] * k * k * 1.6f;
            float t = (float)age / 1000.0f + this.seed[i];
            yaw += amount * (float)(Math.sin((double)t * 47.0) * 0.6 + Math.sin((double)t * 29.0 + 1.3) * 0.4);
            pitch += amount * (float)(Math.sin((double)t * 53.0 + 0.7) * 0.6 + Math.sin((double)t * 31.0 + 2.1) * 0.4);
        }
        this.shake[0] = BlastWatch.clampDegrees(yaw);
        this.shake[1] = BlastWatch.clampDegrees(pitch);
        return this.shake;
    }

    public float flash(long now) {
        float most = 0.0f;
        for (int i = 0; i < 3; ++i) {
            long age;
            if (this.started[i] == Long.MIN_VALUE || (age = now - this.started[i]) < 0L || age >= 260L) continue;
            float k = 1.0f - (float)age / 260.0f;
            most = Math.max(most, this.flashAmount[i] * k * k * 0.45f);
        }
        return most;
    }

    private static float clampDegrees(float value) {
        float limit = 4.8f;
        return Math.max(-limit, Math.min(limit, value));
    }

    public int[] palette(WorldProbe probe, double x, double y, double z, float radius) {
        int found = 0;
        if (probe != null) {
            int cy = (int)Math.floor(y);
            float reach = Math.max(1.0f, Math.min(6.0f, radius));
            for (int n = 0; n < 10 && found < 6; ++n) {
                int bz;
                double angle = Math.PI * 2 * (double)n / 10.0;
                double spread = n == 0 ? 0.0 : (double)reach * (0.4 + 0.6 * (double)(n * 7 % 10) / 10.0);
                int bx = (int)Math.floor(x + Math.cos(angle) * spread);
                int color = BlastWatch.ground(probe, bx, cy, bz = (int)Math.floor(z + Math.sin(angle) * spread));
                if (color == 0) continue;
                this.palette[found++] = color;
            }
        }
        if (found == 0) {
            this.palette[found++] = -8553091;
            this.palette[found++] = -7640245;
        }
        int[] out = new int[found];
        System.arraycopy(this.palette, 0, out, 0, found);
        return out;
    }

    static int ground(WorldProbe probe, int x, int y, int z) {
        for (int dy = 1; dy >= -3; --dy) {
            int kind = probe.kind(x, y + dy, z);
            if (kind == 0 || kind == 2 || kind == 3) continue;
            if (kind == 5 || kind == 6) {
                int foliage = probe.foliage(x, y + dy, z);
                return foliage == 0 ? -10576326 : 0xFF000000 | foliage;
            }
            if (kind == 4) {
                return -2072534;
            }
            if (kind == 7) {
                return -9789889;
            }
            return Materials.color(probe.stepSound(x, y + dy, z));
        }
        return 0;
    }

    public void reset() {
        for (int i = 0; i < 3; ++i) {
            this.started[i] = Long.MIN_VALUE;
            this.shakeAmount[i] = 0.0f;
            this.flashAmount[i] = 0.0f;
        }
    }
}

