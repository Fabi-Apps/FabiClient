/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scan;

import java.util.Arrays;
import net.millida.core.hud.visual.Palette;
import net.millida.core.hud.visual.scan.SonarLook;
import net.millida.core.hud.visual.scan.SurfaceProbe;
import net.millida.core.hud.visual.sky.SkyMesh;

public final class SonarWave {
    public static final int QUADS = 8192;
    public static final int MAX_RADIUS = 64;
    static final int SIDE = 129;
    static final int UNKNOWN = Integer.MIN_VALUE;
    static final float SCAN_UP_SHARE = 0.4f;
    static final float MIN_BAND = 1.0f;
    static final float LIFT = 0.012f;
    static final float FILL = 0.22f;
    static final float SOLID = 0.6f;
    static final double MAX_STEP = 0.25;
    static final float JUMP_SPEED = 3.5f;
    static final float CALM_SPEED = 0.6f;
    static final double CALM_TIME = 0.2;
    private final SkyMesh mesh = new SkyMesh(8192);
    private final int[] heights = new int[16641];
    private boolean active;
    private int originX;
    private int originY;
    private int originZ;
    private double startedAt;
    private float reach;
    private float pace;
    private float band;
    private int scanUp;
    private int scanDown;
    private double seconds;
    private double lastTrigger = Double.NEGATIVE_INFINITY;
    private double calmFor;
    private double lastY;
    private boolean placed;
    private long lastWall;
    private volatile boolean pending;

    public float[] vertices() {
        return this.mesh.vertices();
    }

    public int quads() {
        return this.mesh.quads();
    }

    public boolean active() {
        return this.active;
    }

    public void reset() {
        this.active = false;
        this.placed = false;
        this.lastWall = 0L;
        this.calmFor = 0.0;
        this.pending = false;
        this.mesh.begin();
    }

    public void start(double x, double y, double z, SonarLook look) {
        this.originX = (int)Math.floor(x);
        this.originY = (int)Math.floor(y);
        this.originZ = (int)Math.floor(z);
        this.reach = Math.max(4.0f, Math.min(64.0f, look.radius));
        this.pace = Math.max(1.0f, look.speed);
        this.band = Math.max(1.0f, look.band);
        this.scanDown = Math.max(1, look.height);
        this.scanUp = SonarWave.scanUp(this.scanDown);
        this.startedAt = this.seconds;
        this.lastTrigger = this.seconds;
        this.active = true;
        Arrays.fill(this.heights, Integer.MIN_VALUE);
    }

    public void pulse() {
        this.pending = true;
    }

    public float front() {
        return this.active ? (float)((this.seconds - this.startedAt) * (double)this.pace) : 0.0f;
    }

    static int scanUp(int down) {
        return Math.max(1, Math.round((float)down * 0.4f));
    }

    static float cellSize(float size) {
        return Math.max(0.1f, Math.min(1.5f, size));
    }

    static boolean jumped(float rise, double calm) {
        return rise > 3.5f && calm >= 0.2;
    }

    public int build(SonarLook look, double cameraX, double cameraY, double cameraZ, double playerX, double playerY, double playerZ, long wall, SurfaceProbe probe) {
        double step = this.lastWall == 0L ? 0.0 : Math.max(0.0, Math.min(0.25, (double)(wall - this.lastWall) / 1000.0));
        this.lastWall = wall;
        this.seconds += step;
        float rise = step > 0.0 && this.placed ? (float)((playerY - this.lastY) / step) : 0.0f;
        boolean jump = look.onJump && SonarWave.jumped(rise, this.calmFor);
        this.calmFor = Math.abs(rise) < 0.6f ? this.calmFor + step : 0.0;
        this.lastY = playerY;
        this.placed = true;
        boolean timer = look.interval > 0.0f && this.seconds - this.lastTrigger >= (double)look.interval;
        boolean pulsed = this.pending;
        this.pending = false;
        if (pulsed || !this.active && (jump || timer)) {
            this.start(playerX, playerY, playerZ, look);
        }
        this.mesh.begin();
        if (!this.active) {
            return 0;
        }
        float front = this.front();
        if (front - this.band > this.reach) {
            this.active = false;
            return 0;
        }
        int outer = Math.min(64, (int)Math.ceil(front) + 1);
        float inner = Math.max(0.0f, front - this.band);
        float side = SonarWave.cellSize(look.size);
        for (int dz = -outer; dz <= outer && !this.mesh.full(); ++dz) {
            for (int dx = -outer; dx <= outer && !this.mesh.full(); ++dx) {
                float glow;
                int top;
                float distance = (float)Math.sqrt((double)dx * (double)dx + (double)dz * (double)dz);
                if (distance > front || distance < inner || distance > this.reach || (top = this.height(dx, dz, probe)) == -2147483647 || (glow = SonarWave.intensity(SonarWave.glow(front, distance, this.reach, this.band, look.fade), look.power, look.strength)) <= 0.01f) continue;
                this.cell(look, side, dx, dz, top, distance / this.reach, glow, cameraX, cameraY, cameraZ);
            }
        }
        return this.mesh.quads();
    }

    static float intensity(float glow, float power, float strength) {
        return Math.min(1.0f, glow * power) * strength;
    }

    static float glow(float front, float distance, float reach, float band, float fade) {
        float behind = front - distance;
        if (behind < 0.0f || behind > band || distance > reach) {
            return 0.0f;
        }
        float edge = 1.0f - behind / band;
        float far = 1.0f - distance / reach;
        return (float)Math.pow(edge, fade) * (float)Math.sqrt(Math.max(0.0f, far));
    }

    private int height(int dx, int dz, SurfaceProbe probe) {
        int at = (dz + 64) * 129 + dx + 64;
        int known = this.heights[at];
        if (known == Integer.MIN_VALUE) {
            this.heights[at] = known = probe.surface(this.originX + dx, this.originZ + dz, this.originY + this.scanUp, this.originY - this.scanDown);
        }
        return known;
    }

    private void cell(SonarLook look, float side, int dx, int dz, int top, float along, float glow, double cameraX, double cameraY, double cameraZ) {
        int color = Palette.lerp(look.color, look.color2, along);
        float r = (float)(color >> 16 & 0xFF) / 255.0f;
        float g = (float)(color >> 8 & 0xFF) / 255.0f;
        float b = (float)(color & 0xFF) / 255.0f;
        float inset = (1.0f - side) * 0.5f;
        float x0 = (float)((double)((float)(this.originX + dx) + inset) - cameraX);
        float z0 = (float)((double)((float)(this.originZ + dz) + inset) - cameraZ);
        float y = (float)((double)((float)(top + 1) + 0.012f) - cameraY);
        if (look.style != 2) {
            this.quad(x0, y, z0, side, 0.0078125f, 0.015625f, 0.4921875f, 0.984375f, r * glow, g * glow, b * glow);
        }
        if (look.style != 1) {
            float fill = glow * SonarWave.fill(look.style);
            this.quad(x0, y, z0, side, 0.75f, 0.5f, 0.75f, 0.5f, r * fill, g * fill, b * fill);
        }
    }

    static float fill(int style) {
        return style == 2 ? 0.6f : 0.22f;
    }

    private void quad(float x0, float y, float z0, float side, float u0, float v0, float u1, float v1, float r, float g, float b) {
        this.mesh.corner(x0, y, z0, u0, v0, r, g, b);
        this.mesh.corner(x0 + side, y, z0, u1, v0, r, g, b);
        this.mesh.corner(x0 + side, y, z0 + side, u1, v1, r, g, b);
        this.mesh.corner(x0, y, z0 + side, u0, v1, r, g, b);
    }
}

