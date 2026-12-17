/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import net.millida.core.model.PlayerAnchor;
import net.millida.core.model.VanillaFigure;

public final class TotemMesh {
    public static final int VERTEX = 8;
    public static final int QUAD = 32;
    static final int OPAQUE_FROM = 26;
    static final float PIXEL = 0.0625f;
    static final float FLAT_BACK = 0.46875f;
    static final float FLAT_FRONT = 0.53125f;
    static final float FIGURE_SPAN = 36.0f;
    static final float FIGURE_HEIGHT = 32.0f;
    static final float ARMS_UP = 125.0f;
    static final float OLD_LAYOUT_ROWS = 32.0f;
    private static final float GRID = 64.0f;
    private static final float HAT_OUT = 0.5f;
    private static final float LAYER_OUT = 0.25f;
    private final float[] vertices;
    private int used;

    private TotemMesh(int quads) {
        this.vertices = new float[quads * 32];
    }

    public static Shape flat(int[] sprite) {
        return TotemMesh.flat(sprite, 16, 16);
    }

    public static Shape flat(int[] sprite, int width, int height) {
        if (sprite == null || width <= 0 || height <= 0 || sprite.length < width * height) {
            return null;
        }
        float pixelX = 1.0f / (float)width;
        float pixelY = 1.0f / (float)height;
        TotemMesh mesh = new TotemMesh(2 + width * height * 4);
        mesh.quad(0.0f, 0.0f, 0.53125f, 1.0f, 0.0f, 0.53125f, 1.0f, 1.0f, 0.53125f, 0.0f, 1.0f, 0.53125f, 0.0f, 1.0f, 1.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f);
        mesh.quad(1.0f, 0.0f, 0.46875f, 0.0f, 0.0f, 0.46875f, 0.0f, 1.0f, 0.46875f, 1.0f, 1.0f, 0.46875f, 1.0f, 1.0f, 0.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, -1.0f);
        for (int row = 0; row < height; ++row) {
            for (int column = 0; column < width; ++column) {
                if (!TotemMesh.drawn(sprite, width, height, column, row)) continue;
                float left = (float)column * pixelX;
                float right = left + pixelX;
                float top = 1.0f - (float)row * pixelY;
                float bottom = top - pixelY;
                float u = ((float)column + 0.5f) * pixelX;
                float v = ((float)row + 0.5f) * pixelY;
                if (!TotemMesh.drawn(sprite, width, height, column - 1, row)) {
                    mesh.wall(left, bottom, 0.46875f, left, bottom, 0.53125f, left, top, 0.53125f, left, top, 0.46875f, u, v, -1.0f, 0.0f);
                }
                if (!TotemMesh.drawn(sprite, width, height, column + 1, row)) {
                    mesh.wall(right, bottom, 0.53125f, right, bottom, 0.46875f, right, top, 0.46875f, right, top, 0.53125f, u, v, 1.0f, 0.0f);
                }
                if (!TotemMesh.drawn(sprite, width, height, column, row - 1)) {
                    mesh.wall(left, top, 0.53125f, right, top, 0.53125f, right, top, 0.46875f, left, top, 0.46875f, u, v, 0.0f, 1.0f);
                }
                if (TotemMesh.drawn(sprite, width, height, column, row + 1)) continue;
                mesh.wall(left, bottom, 0.46875f, right, bottom, 0.46875f, right, bottom, 0.53125f, left, bottom, 0.53125f, u, v, 0.0f, -1.0f);
            }
        }
        return mesh.shape();
    }

    public static Shape figure(boolean slim, int rows) {
        boolean old = (float)rows <= 32.0f;
        VanillaFigure.Part[] parts = VanillaFigure.parts();
        TotemMesh mesh = new TotemMesh(parts.length * 12);
        for (VanillaFigure.Part part : parts) {
            float turn;
            boolean arm;
            boolean leftLimb = part.anchor == PlayerAnchor.LEFT_ARM || part.anchor == PlayerAnchor.LEFT_LEG;
            boolean bl = arm = part.anchor == PlayerAnchor.LEFT_ARM || part.anchor == PlayerAnchor.RIGHT_ARM;
            float f = !arm ? 0.0f : (turn = part.anchor == PlayerAnchor.RIGHT_ARM ? -125.0f : 125.0f);
            VanillaFigure.Part painted = !old || !leftLimb ? part : VanillaFigure.of(arm ? PlayerAnchor.RIGHT_ARM : PlayerAnchor.RIGHT_LEG);
            boolean mirrored = painted != part;
            mesh.box(part, slim, 0.0f, painted.uv, mirrored, turn, rows);
            if (old && part.anchor != PlayerAnchor.HEAD) continue;
            mesh.box(part, slim, part.anchor == PlayerAnchor.HEAD ? 0.5f : 0.25f, painted.outerUv, mirrored, turn, rows);
        }
        return mesh.shape();
    }

    private static boolean drawn(int[] sprite, int width, int height, int column, int row) {
        return column >= 0 && row >= 0 && column < width && row < height && sprite[row * width + column] >>> 24 >= 26;
    }

    private Shape shape() {
        return new Shape(this.vertices, this.used / 32);
    }

    private void wall(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float u, float v, float nx, float ny) {
        this.quad(ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz, u, v, u, v, u, v, u, v, nx, ny, 0.0f);
    }

    private void quad(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float au, float av, float bu, float bv, float cu, float cv, float du, float dv, float nx, float ny, float nz) {
        this.vertex(ax, ay, az, au, av, nx, ny, nz);
        this.vertex(bx, by, bz, bu, bv, nx, ny, nz);
        this.vertex(cx, cy, cz, cu, cv, nx, ny, nz);
        this.vertex(dx, dy, dz, du, dv, nx, ny, nz);
    }

    private void vertex(float x, float y, float z, float u, float v, float nx, float ny, float nz) {
        this.vertices[this.used++] = x;
        this.vertices[this.used++] = y;
        this.vertices[this.used++] = z;
        this.vertices[this.used++] = u;
        this.vertices[this.used++] = v;
        this.vertices[this.used++] = nx;
        this.vertices[this.used++] = ny;
        this.vertices[this.used++] = nz;
    }

    private void box(VanillaFigure.Part part, boolean slim, float out, float[] uv, boolean mirrored, float turn, int rows) {
        float w = VanillaFigure.width(part, slim);
        float h = part.size[1];
        float d = part.size[2];
        float x0 = VanillaFigure.originX(part, slim);
        float y0 = part.origin[1];
        float z0 = part.origin[2];
        float[] low = new float[]{x0 - out, y0 - out, z0 - out};
        float[] high = new float[]{x0 + w + out, y0 + h + out, z0 + d + out};
        float u = uv[0];
        float v = uv[1];
        Turn pose = new Turn(part.pivot[0], part.pivot[1], turn);
        this.face(pose, mirrored, rows, low[0], high[1], low[2], high[0], high[1], low[2], high[0], low[1], low[2], low[0], low[1], low[2], u + d, v + d, w, h, 0.0f, 0.0f, -1.0f);
        this.face(pose, mirrored, rows, high[0], high[1], high[2], low[0], high[1], high[2], low[0], low[1], high[2], high[0], low[1], high[2], u + d + w + d, v + d, w, h, 0.0f, 0.0f, 1.0f);
        this.face(pose, mirrored, rows, low[0], high[1], high[2], low[0], high[1], low[2], low[0], low[1], low[2], low[0], low[1], high[2], u, v + d, d, h, -1.0f, 0.0f, 0.0f);
        this.face(pose, mirrored, rows, high[0], high[1], low[2], high[0], high[1], high[2], high[0], low[1], high[2], high[0], low[1], low[2], u + d + w, v + d, d, h, 1.0f, 0.0f, 0.0f);
        this.face(pose, mirrored, rows, low[0], high[1], high[2], high[0], high[1], high[2], high[0], high[1], low[2], low[0], high[1], low[2], u + d, v, w, d, 0.0f, 1.0f, 0.0f);
        this.face(pose, mirrored, rows, low[0], low[1], low[2], high[0], low[1], low[2], high[0], low[1], high[2], low[0], low[1], high[2], u + d + w, v, w, d, 0.0f, -1.0f, 0.0f);
    }

    private void face(Turn pose, boolean mirrored, int rows, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float u, float v, float w, float h, float nx, float ny, float nz) {
        float left = (mirrored ? u + w : u) / 64.0f;
        float right = (mirrored ? u : u + w) / 64.0f;
        float top = v / (float)rows;
        float bottom = (v + h) / (float)rows;
        float[] normal = pose.direction(nx, ny);
        this.place(pose, ax, ay, az, left, top, normal, nz);
        this.place(pose, bx, by, bz, right, top, normal, nz);
        this.place(pose, cx, cy, cz, right, bottom, normal, nz);
        this.place(pose, dx, dy, dz, left, bottom, normal, nz);
    }

    private void place(Turn pose, float x, float y, float z, float u, float v, float[] normal, float nz) {
        float[] at = pose.point(x, y);
        float scale = 0.027777778f;
        this.vertex(0.5f - at[0] * scale, (at[1] + 2.0f) * scale, 0.5f - z * scale, u, v, -normal[0], normal[1], -nz);
    }

    public static final class Shape {
        public final float[] vertices;
        public final int quads;

        Shape(float[] vertices, int quads) {
            this.vertices = vertices;
            this.quads = quads;
        }
    }

    private static final class Turn {
        private final float pivotX;
        private final float pivotY;
        private final float cos;
        private final float sin;

        Turn(float pivotX, float pivotY, float degrees) {
            this.pivotX = pivotX;
            this.pivotY = pivotY;
            double radians = Math.toRadians(degrees);
            this.cos = (float)Math.cos(radians);
            this.sin = (float)Math.sin(radians);
        }

        float[] point(float x, float y) {
            float dx = x - this.pivotX;
            float dy = y - this.pivotY;
            return new float[]{this.pivotX + dx * this.cos - dy * this.sin, this.pivotY + dx * this.sin + dy * this.cos};
        }

        float[] direction(float x, float y) {
            return new float[]{x * this.cos - y * this.sin, x * this.sin + y * this.cos};
        }
    }
}

