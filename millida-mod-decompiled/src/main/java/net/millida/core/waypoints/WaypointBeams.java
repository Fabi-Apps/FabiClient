/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.waypoints;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.millida.core.hud.visual.Glow;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointCamera;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointService;

public final class WaypointBeams {
    public static final int STRIDE = 9;
    public static final int FULL_BRIGHT = 0xF000F0;
    public static final int TEXTURE_SIZE = 4;
    static final double HEIGHT = 256.0;
    static final int SEGMENTS = 8;
    static final float GLOW_HALF = 0.5f;
    static final float GLOW_ALPHA = 0.22f;
    static final float CORE_HALF = 0.08f;
    static final float CORE_ALPHA = 0.9f;
    static final float CORE_WHITE = 0.35f;
    static final float PIXEL_HALF = 0.1875f;
    static final float PIXEL_ALPHA = 0.85f;
    static final float INSIDE = 0.12f;
    static final float WIDTH_PER_DISTANCE = 0.45f;
    static final float NEAR_PLANE = 0.06f;
    static final double REACH_BELOW = 64.0;
    static final double PULSE_PERIOD_SECONDS = 2.5;
    static final float PULSE_DEPTH = 0.08f;
    static final int QUADS_PER_MARK = 36;
    static final float UV = 0.5f;
    private static final int QUAD_FLOATS = 36;
    private static final int[] TEXTURE = new int[16];
    private float[] vertices = new float[0];
    private float[] translucent = new float[0];
    private int quads;
    private float viewX;
    private float viewY;
    private float viewZ;

    public static int[] texturePixels() {
        return (int[])TEXTURE.clone();
    }

    public int collect(double cameraX, double cameraY, double cameraZ, float yaw, float pitch) {
        return this.collect(cameraX, cameraY, cameraZ, new WaypointCamera(cameraX, cameraY, cameraZ, yaw, pitch));
    }

    public int collect(double originX, double originY, double originZ, WaypointCamera camera) {
        WaypointHooks.supportBeams();
        WaypointHooks.frame(camera);
        WaypointService service = WaypointHooks.service();
        if (service == null) {
            this.quads = 0;
            return 0;
        }
        List<Waypoint> marks = service.beamMarks(originX, originY, originZ);
        List<Waypoint> layer = WaypointHooks.layerMarks();
        if (!layer.isEmpty()) {
            ArrayList<Waypoint> both = new ArrayList<Waypoint>(marks.size() + layer.size());
            both.addAll(marks);
            both.addAll(layer);
            marks = both;
        }
        return this.build(marks, originX, originY, originZ, camera, WaypointHooks.pixelBeams(), System.currentTimeMillis());
    }

    int build(List<Waypoint> marks, double originX, double originY, double originZ, WaypointCamera camera, boolean pixel, long millis) {
        this.quads = 0;
        if (marks.isEmpty()) {
            return 0;
        }
        this.ensure(marks.size() * 36);
        this.viewX = (float)(camera.x - originX);
        this.viewY = (float)(camera.y - originY);
        this.viewZ = (float)(camera.z - originZ);
        double seconds = (double)(millis % 3600000L) / 1000.0;
        float pulse = 1.0f - 0.04f * (1.0f + (float)Math.sin(seconds * 2.0 * Math.PI / 2.5));
        for (Waypoint mark : marks) {
            float x = (float)(mark.centerX() - originX);
            float z = (float)(mark.centerZ() - originZ);
            float ground = (float)(mark.y - originY);
            float bottom = Math.min(ground, this.viewY - 64.0f);
            if (ground <= this.viewY) {
                bottom = ground;
            }
            float level = Math.max(ground, this.viewY);
            float distance = (float)Math.hypot(x - this.viewX, z - this.viewZ);
            float red = (float)(mark.color >> 16 & 0xFF) / 255.0f;
            float green = (float)(mark.color >> 8 & 0xFF) / 255.0f;
            float blue = (float)(mark.color & 0xFF) / 255.0f;
            if (pixel) {
                this.column(x, bottom, level, z, red, green, blue, 0.85f);
                continue;
            }
            if (!(distance >= 0.12f)) continue;
            float reach = distance * 0.45f;
            this.band(x, bottom, level, z, distance, Math.min(0.5f, reach), red, green, blue, 0.22f * pulse);
            this.band(x, bottom, level, z, distance, Math.min(0.08f, reach), WaypointBeams.mix(red), WaypointBeams.mix(green), WaypointBeams.mix(blue), 0.9f * pulse);
        }
        return this.quads;
    }

    public int quads() {
        return this.quads;
    }

    public float[] vertices() {
        return this.vertices;
    }

    public float[] translucentVertices() {
        if (this.translucent.length < this.vertices.length) {
            this.translucent = new float[this.vertices.length];
        }
        Glow.translucent(this.vertices, this.quads, this.translucent);
        return this.translucent;
    }

    static float level(int step) {
        return (float)(256.0 * (double)step * (double)step / 64.0);
    }

    static float fade(float height) {
        float left = 1.0f - height / 256.0f;
        return left * left;
    }

    private static float mix(float channel) {
        return channel + (1.0f - channel) * 0.35f;
    }

    private void band(float x, float bottom, float level, float z, float distance, float half, float red, float green, float blue, float alpha) {
        float sideX = -(z - this.viewZ) / distance * half;
        float sideZ = (x - this.viewX) / distance * half;
        this.strip(x, z, sideX, sideZ, bottom, alpha, level, alpha, red, green, blue);
        for (int step = 0; step < 8; ++step) {
            float low = WaypointBeams.level(step);
            float high = WaypointBeams.level(step + 1);
            this.strip(x, z, sideX, sideZ, level + low, alpha * WaypointBeams.fade(low), level + high, alpha * WaypointBeams.fade(high), red, green, blue);
        }
    }

    private void strip(float x, float z, float sideX, float sideZ, float low, float lowAlpha, float high, float highAlpha, float red, float green, float blue) {
        this.quad(x - sideX, low, z - sideZ, 0.0f, x, low, z, lowAlpha, x, high, z, highAlpha, x - sideX, high, z - sideZ, 0.0f, red, green, blue);
        this.quad(x, low, z, lowAlpha, x + sideX, low, z + sideZ, 0.0f, x + sideX, high, z + sideZ, 0.0f, x, high, z, highAlpha, red, green, blue);
    }

    private void column(float x, float bottom, float level, float z, float red, float green, float blue, float alpha) {
        float west = x - 0.1875f;
        float east = x + 0.1875f;
        float north = z - 0.1875f;
        float south = z + 0.1875f;
        boolean eastSide = this.viewX > east + 0.06f;
        boolean westSide = this.viewX < west - 0.06f;
        boolean southSide = this.viewZ > south + 0.06f;
        boolean northSide = this.viewZ < north - 0.06f;
        for (int step = -1; step < 8; ++step) {
            float a;
            float low = step < 0 ? bottom : level + WaypointBeams.level(step);
            float high = level + WaypointBeams.level(step + 1);
            float f = a = step < 0 ? alpha : alpha * WaypointBeams.fade(WaypointBeams.level(step));
            if (eastSide) {
                this.flat(east, low, north, east, high, south, a, red, green, blue);
            } else if (westSide) {
                this.flat(west, low, north, west, high, south, a, red, green, blue);
            }
            if (southSide) {
                this.flat(west, low, south, east, high, south, a, red, green, blue);
                continue;
            }
            if (!northSide) continue;
            this.flat(west, low, north, east, high, north, a, red, green, blue);
        }
    }

    private void flat(float x1, float low, float z1, float x2, float high, float z2, float alpha, float red, float green, float blue) {
        this.quad(x1, low, z1, alpha, x2, low, z2, alpha, x2, high, z2, alpha, x1, high, z1, alpha, red, green, blue);
    }

    private void quad(float x0, float y0, float z0, float a0, float x1, float y1, float z1, float a1, float x2, float y2, float z2, float a2, float x3, float y3, float z3, float a3, float red, float green, float blue) {
        int at = this.quads * 36;
        at = this.vertex(at, x0, y0, z0, red, green, blue, a0);
        at = this.vertex(at, x1, y1, z1, red, green, blue, a1);
        at = this.vertex(at, x2, y2, z2, red, green, blue, a2);
        this.vertex(at, x3, y3, z3, red, green, blue, a3);
        this.faceViewer(this.quads * 36);
        ++this.quads;
    }

    private void faceViewer(int at) {
        float e1y = this.vertices[at + 18 + 1] - this.vertices[at + 1];
        float e2z = this.vertices[at + 27 + 2] - this.vertices[at + 9 + 2];
        float e1z = this.vertices[at + 18 + 2] - this.vertices[at + 2];
        float e2y = this.vertices[at + 27 + 1] - this.vertices[at + 9 + 1];
        float nx = e1y * e2z - e1z * e2y;
        float toX = this.vertices[at] - this.viewX;
        float e2x = this.vertices[at + 27] - this.vertices[at + 9];
        float e1x = this.vertices[at + 18] - this.vertices[at];
        float ny = e1z * e2x - e1x * e2z;
        float toY = this.vertices[at + 1] - this.viewY;
        float nz = e1x * e2y - e1y * e2x;
        float toZ = this.vertices[at + 2] - this.viewZ;
        if (nx * toX + ny * toY + nz * toZ > 0.0f) {
            int first = at + 9;
            int third = at + 27;
            for (int i = 0; i < 9; ++i) {
                float keep = this.vertices[first + i];
                this.vertices[first + i] = this.vertices[third + i];
                this.vertices[third + i] = keep;
            }
        }
    }

    private int vertex(int at, float x, float y, float z, float red, float green, float blue, float alpha) {
        this.vertices[at] = x;
        this.vertices[at + 1] = y;
        this.vertices[at + 2] = z;
        this.vertices[at + 3] = 0.5f;
        this.vertices[at + 4] = 0.5f;
        this.vertices[at + 5] = red * alpha;
        this.vertices[at + 6] = green * alpha;
        this.vertices[at + 7] = blue * alpha;
        this.vertices[at + 8] = alpha;
        return at + 9;
    }

    private void ensure(int needed) {
        if (this.vertices.length < needed * 36) {
            this.vertices = new float[needed * 36];
        }
    }

    static {
        Arrays.fill(TEXTURE, -1);
    }
}

