/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;

public final class FxPath {
    public static final int MAX_POINTS = 512;
    static final long STALE_MS = 150L;
    static final double SKIP_NEAR = 0.7;
    static final double FADE_IN = 1.2;
    static final double MIN_SPACING = 0.22;
    static final float END_FADE = 0.8f;
    static final float WIDTH_PER_SIZE = 0.024f;
    static final float HALO_WIDTH = 4.5f;
    static final float HALO_ALPHA = 0.55f;
    static final float CORE_WIDTH = 0.4f;
    static final float CORE_ALPHA = 0.9f;
    static final float CORE_HEAT = 0.55f;
    static final float FLOW_HEAT = 0.4f;
    static final double FLOW_WAVE = 1.6;
    static final double FLOW_SPEED = 0.006;
    static final double BEAD_SPACING = 1.8;
    static final double BEAD_SPEED = 0.0045;
    static final float BEAD_SIZE = 0.07f;
    static final float BEAD_GLOW = 2.6f;
    static final int MAX_BEADS = 40;
    static final float SURFACE_LIFT = 0.03f;
    static final float RING_RADIUS = 0.5f;
    static final float PULSE_GROW = 0.55f;
    static final long PULSE_MS = 1100L;
    static final long SPIN_MS = 6000L;
    static final double FACE_EPSILON = 0.002;
    private final double[] points = new double[1536];
    private int count;
    private boolean hit;
    private double hitX;
    private double hitY;
    private double hitZ;
    private String mode = "solid";
    private int first;
    private int second;
    private float size = 2.0f;
    private float glow = 0.5f;
    private boolean landing;
    private long shownAt = Long.MIN_VALUE;
    private Feed feed;

    public void feed(Feed source) {
        this.feed = source;
    }

    void refresh(double cameraX, double cameraY, double cameraZ, float yaw, float pitch, long wall) {
        if (this.feed != null) {
            this.feed.refresh(this, cameraX, cameraY, cameraZ, yaw, pitch, wall);
        }
    }

    public void show(double[] path, int pointCount, boolean hitSomething, double x, double y, double z, String colorMode, int firstColor, int secondColor, int thickness, float glowShare, boolean landingMark, long wall) {
        int n = Math.max(0, Math.min(pointCount, Math.min(512, path.length / 3)));
        System.arraycopy(path, 0, this.points, 0, n * 3);
        this.count = n;
        this.hit = hitSomething;
        this.hitX = x;
        this.hitY = y;
        this.hitZ = z;
        this.mode = colorMode == null ? "solid" : colorMode;
        this.first = firstColor;
        this.second = secondColor;
        this.size = Math.max(1, thickness);
        this.glow = Math.max(0.0f, Math.min(1.0f, glowShare));
        this.landing = landingMark;
        this.shownAt = wall;
    }

    public boolean showing(long wall) {
        return this.count >= 2 && this.shownAt != Long.MIN_VALUE && wall >= this.shownAt && wall - this.shownAt <= 150L;
    }

    void draw(FxMesh mesh, FxRibbon ribbon, long wall, boolean halos) {
        if (!this.showing(wall)) {
            return;
        }
        double total = 0.0;
        for (int i = 1; i < this.count; ++i) {
            total += this.distance(i - 1, i);
        }
        if (total <= 0.7) {
            return;
        }
        double spacing = Math.max(0.22, (total - 0.7) / (double)(ribbon.capacity() - 2));
        float half = this.size * 0.024f;
        if (halos && this.glow > 0.0f) {
            this.lay(mesh, ribbon, total, spacing, half, 0.0f, wall);
            ribbon.flush(mesh, 4.5f, this.glow * 0.55f, false);
        }
        this.lay(mesh, ribbon, total, spacing, half, 0.0f, wall);
        ribbon.flush(mesh, 1.0f, 1.0f, false);
        this.lay(mesh, ribbon, total, spacing, half, 0.55f, wall);
        ribbon.flush(mesh, 0.4f, 0.9f, false);
        this.beads(mesh, total, half, wall, halos);
        if (this.landing && this.hit) {
            this.mark(mesh, wall, halos);
        }
    }

    private void lay(FxMesh mesh, FxRibbon ribbon, double total, double spacing, float half, float heat, long wall) {
        ribbon.begin();
        double along = 0.0;
        double next = 0.7;
        for (int i = 1; i < this.count && !ribbon.full(); ++i) {
            double segment = this.distance(i - 1, i);
            while (next <= along + segment && !ribbon.full()) {
                double t = segment <= 0.0 ? 0.0 : (next - along) / segment;
                this.add(mesh, ribbon, i, t, next, total, half, heat, wall);
                next += spacing;
            }
            along += segment;
        }
        if (!ribbon.full()) {
            this.add(mesh, ribbon, this.count - 1, 1.0, total, total, half, heat, wall);
        }
    }

    private void add(FxMesh mesh, FxRibbon ribbon, int i, double t, double along, double total, float half, float heat, long wall) {
        int a = (i - 1) * 3;
        int b = i * 3;
        double x = this.points[a] + (this.points[b] - this.points[a]) * t;
        double y = this.points[a + 1] + (this.points[b + 1] - this.points[a + 1]) * t;
        double z = this.points[a + 2] + (this.points[b + 2] - this.points[a + 2]) * t;
        float share = (float)(along / total);
        float fadeIn = (float)Math.min(1.0, (along - 0.7) / 1.2);
        float fadeOut = 1.0f - 0.8f * share * share;
        int color = FxColor.pick(this.mode, this.first, this.second, share, wall);
        if (heat > 0.0f) {
            float flow = 0.5f + 0.5f * (float)Math.sin((along - (double)wall * 0.006) * 1.6);
            color = FxColor.hot(color, Math.min(1.0f, heat + 0.4f * flow * flow));
        }
        float alpha = Math.max(0.0f, fadeIn) * fadeOut;
        ribbon.add(mesh, x, y, z, half * (1.0f - 0.35f * share), color, alpha);
    }

    private void beads(FxMesh mesh, double total, float half, long wall, boolean halos) {
        double shift = (double)wall * 0.0045 % 1.8;
        double along = 0.0;
        double next = 0.7 + shift;
        int drawn = 0;
        for (int i = 1; i < this.count && drawn < 40; ++i) {
            double segment = this.distance(i - 1, i);
            while (next <= along + segment && drawn < 40) {
                double t = segment <= 0.0 ? 0.0 : (next - along) / segment;
                int a = (i - 1) * 3;
                int b = i * 3;
                double x = this.points[a] + (this.points[b] - this.points[a]) * t;
                double y = this.points[a + 1] + (this.points[b + 1] - this.points[a + 1]) * t;
                double z = this.points[a + 2] + (this.points[b + 2] - this.points[a + 2]) * t;
                float share = (float)(next / total);
                float fadeIn = (float)Math.min(1.0, (next - 0.7) / 1.2);
                float alpha = Math.max(0.0f, fadeIn) * (1.0f - 0.8f * share * share);
                int color = FxColor.hot(FxColor.pick(this.mode, this.first, this.second, share, wall), 0.5f);
                float r = FxColor.red(color);
                float g = FxColor.green(color);
                float bl = FxColor.blue(color);
                float radius = 0.07f + half;
                if (halos && this.glow > 0.0f) {
                    mesh.sprite(x, y, z, radius * 2.6f, 0.0f, 0, r, g, bl, 0.5f * this.glow * alpha);
                }
                mesh.sprite(x, y, z, radius, 0.0f, 0, 1.0f, 1.0f, 1.0f, 0.9f * alpha);
                ++drawn;
                next += 1.8;
            }
            along += segment;
        }
    }

    private void mark(FxMesh mesh, long wall, boolean halos) {
        int color = FxColor.pick(this.mode, this.first, this.second, 1.0f, wall);
        float r = FxColor.red(color);
        float g = FxColor.green(color);
        float b = FxColor.blue(color);
        float pulse = (float)(wall % 1100L) / 1100.0f;
        float spin = (float)(wall % 6000L) / 6000.0f * ((float)Math.PI * 2);
        if (this.onTop()) {
            double y = this.hitY + (double)0.03f;
            if (halos && this.glow > 0.0f) {
                mesh.ground(this.hitX, y, this.hitZ, 0.8f, 0.0f, 0, r, g, b, 0.45f * this.glow);
            }
            mesh.ground(this.hitX, y, this.hitZ, 0.5f, spin, 1, r, g, b, 0.9f);
            mesh.ground(this.hitX, y, this.hitZ, 0.5f * (1.0f + 0.55f * pulse), 0.0f, 1, r, g, b, 0.7f * (1.0f - pulse));
            mesh.ground(this.hitX, y, this.hitZ, 0.175f, 0.0f, 0, 1.0f, 1.0f, 1.0f, 0.8f);
            return;
        }
        if (halos && this.glow > 0.0f) {
            mesh.sprite(this.hitX, this.hitY, this.hitZ, 0.8f, 0.0f, 0, r, g, b, 0.45f * this.glow);
        }
        mesh.sprite(this.hitX, this.hitY, this.hitZ, 0.5f, spin, 1, r, g, b, 0.9f);
        mesh.sprite(this.hitX, this.hitY, this.hitZ, 0.5f * (1.0f + 0.55f * pulse), 0.0f, 1, r, g, b, 0.7f * (1.0f - pulse));
        mesh.sprite(this.hitX, this.hitY, this.hitZ, 0.175f, 0.0f, 0, 1.0f, 1.0f, 1.0f, 0.8f);
    }

    private boolean onTop() {
        if (this.count < 2) {
            return true;
        }
        double fall = this.points[(this.count - 1) * 3 + 1] - this.points[(this.count - 2) * 3 + 1];
        return fall < 0.0 && Math.abs(this.hitY - Math.rint(this.hitY)) <= 0.002;
    }

    private double distance(int a, int b) {
        double dx = this.points[b * 3] - this.points[a * 3];
        double dy = this.points[b * 3 + 1] - this.points[a * 3 + 1];
        double dz = this.points[b * 3 + 2] - this.points[a * 3 + 2];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public static interface Feed {
        public void refresh(FxPath var1, double var2, double var4, double var6, float var8, float var9, long var10);
    }
}

