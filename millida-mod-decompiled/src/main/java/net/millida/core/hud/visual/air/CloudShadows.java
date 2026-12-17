/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.air;

import net.millida.core.hud.visual.air.AirMesh;
import net.millida.core.hud.visual.air.CloudLayer;
import net.millida.core.hud.visual.air.SunPath;
import net.millida.core.hud.visual.scan.WorldProbe;

public final class CloudShadows {
    public static final int CELLS = 32;
    public static final int MAX_QUADS = 1024;
    static final int STEP = 2;
    static final long SAMPLE_MS = 500L;
    static final float LIFT = 0.14f;
    static final float DARK = 0.35f;
    static final float SHADE_R = 0.06f;
    static final float SHADE_G = 0.08f;
    static final float SHADE_B = 0.12f;
    static final float SUN_LOW = 0.15f;
    static final float MAX_SLANT = 2.5f;
    static final float U = 0.75f;
    static final float V = 0.5f;
    private final int[] top = new int[1024];
    private final float[] corner = new float[1089];
    private final float[] sun = new float[3];
    private int originX;
    private int originZ;
    private boolean sampled;
    private long sampledAt = -4611686018427387904L;

    public void clear() {
        this.sampled = false;
        this.sampledAt = -4611686018427387904L;
    }

    public void sample(WorldProbe probe, double x, double z, long now) {
        boolean moved;
        if (probe == null) {
            this.clear();
            return;
        }
        int wantX = CloudShadows.snap(x) - 32;
        int wantZ = CloudShadows.snap(z) - 32;
        boolean bl = moved = !this.sampled || wantX != this.originX || wantZ != this.originZ;
        if (!moved && now - this.sampledAt < 500L && now >= this.sampledAt) {
            return;
        }
        this.sampledAt = now;
        this.originX = wantX;
        this.originZ = wantZ;
        for (int j = 0; j < 32; ++j) {
            for (int i = 0; i < 32; ++i) {
                this.top[j * 32 + i] = probe.top(this.originX + i * 2 + 1, this.originZ + j * 2 + 1);
            }
        }
        this.sampled = true;
    }

    public int build(AirMesh mesh, CloudLayer clouds, double cameraX, double cameraY, double cameraZ, Look look) {
        int ground;
        if (!this.sampled || look.strength <= 0.0f) {
            return 0;
        }
        SunPath.sun(look.dayTime < 0L ? 6000L : look.dayTime, this.sun);
        float height = this.sun[1];
        if (height <= 0.075f) {
            return 0;
        }
        float light = SunPath.smooth(0.075f, 0.3f, height) * (1.0f - 0.7f * CloudShadows.clamp(look.rain));
        float slant = Math.max(-2.5f, Math.min(2.5f, this.sun[0] / height));
        float coverage = CloudLayer.coverage(look.amount, look.rain);
        int start = mesh.quads();
        for (int j = 0; j <= 32; ++j) {
            for (int i = 0; i <= 32; ++i) {
                int column = Math.min(31, j) * 32 + Math.min(31, i);
                ground = this.top[column];
                float lift = ground == -2147483647 ? 0.0f : Math.max(0.0f, look.base - (float)ground);
                double wx = (float)(this.originX + i * 2) + lift * slant;
                double wz = this.originZ + j * 2;
                this.corner[j * 33 + i] = clouds.shade(wx, wz, coverage);
            }
        }
        float radius = 32.0f;
        for (int j = 0; j < 32 && !mesh.full(); ++j) {
            for (int i = 0; i < 32 && !mesh.full(); ++i) {
                float a3;
                float a2;
                float a1;
                float a0;
                ground = this.top[j * 32 + i];
                if (ground == -2147483647 || (float)ground > look.base || (a0 = this.corner[j * 33 + i]) + (a1 = this.corner[j * 33 + i + 1]) + (a2 = this.corner[(j + 1) * 33 + i + 1]) + (a3 = this.corner[(j + 1) * 33 + i]) < 0.02f) continue;
                float x0 = (float)((double)(this.originX + i * 2) - cameraX);
                float z0 = (float)((double)(this.originZ + j * 2) - cameraZ);
                float x1 = x0 + 2.0f;
                float z1 = z0 + 2.0f;
                float y = (float)((double)ground - cameraY) + 0.14f;
                float scale = 0.35f * look.strength * light;
                mesh.corner(0, x0, y, z0, 0.75f, 0.5f, 0.06f, 0.08f, 0.12f, a0 * scale * CloudShadows.edge(x0, z0, radius));
                mesh.corner(3, x1, y, z0, 0.75f, 0.5f, 0.06f, 0.08f, 0.12f, a1 * scale * CloudShadows.edge(x1, z0, radius));
                mesh.corner(2, x1, y, z1, 0.75f, 0.5f, 0.06f, 0.08f, 0.12f, a2 * scale * CloudShadows.edge(x1, z1, radius));
                mesh.corner(1, x0, y, z1, 0.75f, 0.5f, 0.06f, 0.08f, 0.12f, a3 * scale * CloudShadows.edge(x0, z1, radius));
                mesh.close();
            }
        }
        return mesh.quads() - start;
    }

    static float edge(float x, float z, float radius) {
        float distance = (float)Math.sqrt(x * x + z * z);
        return 1.0f - SunPath.smooth(radius * 0.6f, radius, distance);
    }

    static int snap(double value) {
        return (int)Math.floor(value / 2.0) * 2;
    }

    private static float clamp(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }

    public static final class Look {
        public float strength = 0.6f;
        public float base = 192.0f;
        public float amount = 0.5f;
        public float rain;
        public long dayTime = -1L;
    }
}

