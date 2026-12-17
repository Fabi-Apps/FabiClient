/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

final class Triangle
extends MarkerMode {
    static final int ROWS = 5;
    static final float[] A = new float[]{-0.95f, 0.6f};
    static final float[] B = new float[]{0.95f, 0.6f};
    static final float[] C = new float[]{0.0f, -1.05f};
    static final float ACTIVE = 0.35f;
    static final float SWEEP = 2.2f;
    static final float BAND = 0.45f;
    static final float TAIL = 1.3f;
    static final int TILES = 25;
    private final float[][] grid = new float[36][2];
    private final int[] tiles = new int[75];
    private final float[] axes = new float[6];
    private final float[] state = new float[4];
    private int tileCount;

    Triangle() {
        int i;
        for (i = 0; i <= 5; ++i) {
            float ti = (float)i / 5.0f;
            float lx = A[0] + (C[0] - A[0]) * ti;
            float ly = A[1] + (C[1] - A[1]) * ti;
            float rx = B[0] + (C[0] - B[0]) * ti;
            float ry = B[1] + (C[1] - B[1]) * ti;
            int columns = 5 - i;
            for (int j = 0; j <= columns; ++j) {
                float tj = columns == 0 ? 0.0f : (float)j / (float)columns;
                this.grid[Triangle.index((int)i, (int)j)][0] = lx + (rx - lx) * tj;
                this.grid[Triangle.index((int)i, (int)j)][1] = ly + (ry - ly) * tj;
            }
        }
        for (i = 0; i < 5; ++i) {
            int columns = 5 - i;
            for (int j = 0; j < columns; ++j) {
                this.add(Triangle.index(i, j), Triangle.index(i, j + 1), Triangle.index(i + 1, j));
                if (j >= columns - 1) continue;
                this.add(Triangle.index(i, j + 1), Triangle.index(i + 1, j + 1), Triangle.index(i + 1, j));
            }
        }
    }

    private static int index(int row, int column) {
        return row * 6 + column;
    }

    private void add(int a, int b, int c) {
        this.tiles[this.tileCount * 3] = a;
        this.tiles[this.tileCount * 3 + 1] = b;
        this.tiles[this.tileCount * 3 + 2] = c;
        ++this.tileCount;
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        mesh.screenAxes(this.axes);
        double length = Math.sqrt(this.axes[0] * this.axes[0] + this.axes[2] * this.axes[2]);
        double rx = length < 1.0E-4 ? 1.0 : (double)this.axes[0] / length;
        double rz = length < 1.0E-4 ? 0.0 : (double)this.axes[2] / length;
        double fx = -rz;
        double fz = rx;
        double bob = Math.sin(pose.phase * 3.0) * 0.08;
        float pulse = 1.0f + 0.04f * (float)Math.sin(pose.phase * 2.0);
        float scale = (0.42f + 0.16f * pose.grow) * pulse * (0.4f + 0.6f * Math.min(1.0f, pose.appear * 1.3f));
        double cx = pose.x;
        double cy = pose.y + (double)pose.height + 0.85 + bob;
        double cz = pose.z;
        float sweep = (float)Triangle.fraction(pose.phase * 0.35);
        int base = Triangle.tone(look, pose, 0.5f);
        if (pose.halos && look.glow > 0.0f) {
            Triangle.sprite(mesh, cx, cy, cz, scale * 2.1f, 0.0f, 0, FxColor.lerp(base, -1, 0.3f), pose.alpha * look.glow * 0.3f);
        }
        int shimmer = FxColor.lerp(base, -1, 0.85f);
        for (int k = 0; k < this.tileCount && !mesh.full(); ++k) {
            float[] p0 = this.grid[this.tiles[k * 3]];
            float[] p1 = this.grid[this.tiles[k * 3 + 1]];
            float[] p2 = this.grid[this.tiles[k * 3 + 2]];
            float tcx = (p0[0] + p1[0] + p2[0]) / 3.0f;
            float tcy = (p0[1] + p1[1] + p2[1]) / 3.0f;
            this.tile(tcx, sweep, pose.flash);
            float turn = this.state[0];
            float lift = this.state[1];
            float edge = this.state[2];
            float shim = this.state[3];
            int color = Triangle.tone(look, pose, (0.6f - tcy) / 1.65f);
            if (edge > 0.0f) {
                color = FxColor.lerp(color, -1, edge * 0.5f);
            }
            if (shim > 0.0f) {
                color = FxColor.lerp(color, shimmer, Math.min(1.0f, shim * 0.7f));
            }
            float cos = (float)Math.cos(turn);
            float sin = (float)Math.sin(turn);
            double ax = cx + Triangle.world(rx, fx, tcx, p0[0], cos, sin, lift) * (double)scale;
            double az = cz + Triangle.world(rz, fz, tcx, p0[0], cos, sin, lift) * (double)scale;
            double bx = cx + Triangle.world(rx, fx, tcx, p1[0], cos, sin, lift) * (double)scale;
            double bz = cz + Triangle.world(rz, fz, tcx, p1[0], cos, sin, lift) * (double)scale;
            double qx = cx + Triangle.world(rx, fx, tcx, p2[0], cos, sin, lift) * (double)scale;
            double qz = cz + Triangle.world(rz, fz, tcx, p2[0], cos, sin, lift) * (double)scale;
            Triangle.triangle(mesh, ax, cy + (double)(p0[1] * scale), az, bx, cy + (double)(p1[1] * scale), bz, qx, cy + (double)(p2[1] * scale), qz, color, pose.alpha * 0.85f);
            if (!(edge > 0.08f)) continue;
            float a = pose.alpha * (0.3f + 0.7f * edge);
            double ay = cy + (double)(p0[1] * scale);
            double by = cy + (double)(p1[1] * scale);
            double qy = cy + (double)(p2[1] * scale);
            Triangle.stroke(mesh, ribbon, ax, ay, az, bx, by, bz, 0.006f, shimmer, shimmer, a);
            Triangle.stroke(mesh, ribbon, bx, by, bz, qx, qy, qz, 0.006f, shimmer, shimmer, a);
            Triangle.stroke(mesh, ribbon, qx, qy, qz, ax, ay, az, 0.006f, shimmer, shimmer, a);
        }
    }

    private static double world(double right, double forward, float centre, float point, float cos, float sin, float lift) {
        float local = point - centre;
        return right * (double)(centre + local * cos) + forward * (double)(local * sin + lift);
    }

    private void tile(float centre, float sweep, float flash) {
        float place = 1.0f - Math.max(0.0f, Math.min(1.0f, (centre + 0.95f) / 1.9f));
        float t = flash > 0.6f ? (1.0f - flash) * 0.35f / 0.4f : sweep;
        this.state[0] = 0.0f;
        this.state[1] = 0.0f;
        this.state[2] = 0.0f;
        this.state[3] = 0.0f;
        if (t >= 0.35f) {
            return;
        }
        float front = t / 0.35f * 2.2f;
        float w = (front - place) / 0.45f;
        if (w > 0.0f && w < 1.0f) {
            float turn;
            float eased = w * w * (3.0f - 2.0f * w);
            this.state[0] = turn = (float)(Math.PI * 2 * (double)eased);
            this.state[1] = (float)Math.sin(Math.PI * (double)w) * 0.15f;
            this.state[2] = Math.abs((float)Math.sin(turn));
        } else if (w >= 1.0f && w < 2.3f) {
            float tail = (w - 1.0f) / 1.3f;
            this.state[3] = (1.0f - tail) * (0.5f + 0.5f * (float)Math.sin((double)tail * Math.PI * 3.0));
        }
    }
}

