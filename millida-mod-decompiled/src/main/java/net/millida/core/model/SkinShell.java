/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.model.GeometryMesh;
import net.millida.core.model.MeshBone;
import net.millida.core.model.MeshQuad;
import net.millida.core.model.PlayerAnchor;
import net.millida.core.model.VanillaFigure;

public final class SkinShell {
    public static final int HAT = 1;
    public static final int JACKET = 2;
    public static final int RIGHT_SLEEVE = 4;
    public static final int LEFT_SLEEVE = 8;
    public static final int RIGHT_PANTS = 16;
    public static final int LEFT_PANTS = 32;
    public static final int PARTS = 6;
    public static final int MIN_DEPTH = 1;
    public static final int MAX_DEPTH = 4;
    static final int GRID = 64;
    static final int MAX_SIDE = 1024;
    static final int OPAQUE_FROM = 26;
    private static final int X = 0;
    private static final int Y = 1;
    private static final int Z = 2;
    private static final PlayerAnchor[] ANCHORS = new PlayerAnchor[]{PlayerAnchor.HEAD, PlayerAnchor.BODY, PlayerAnchor.RIGHT_ARM, PlayerAnchor.LEFT_ARM, PlayerAnchor.RIGHT_LEG, PlayerAnchor.LEFT_LEG};
    private static final String[] BONES = new String[]{"hat", "jacket", "right_sleeve", "left_sleeve", "right_pants", "left_pants"};
    private static final Face[] FACES = new Face[]{new Face(2, -1, 0, 1, false, false, 1, 1), new Face(2, 1, 0, 1, true, false, 3, 1), new Face(0, -1, 2, 1, true, false, 0, 1), new Face(0, 1, 2, 1, false, false, 2, 1), new Face(1, -1, 0, 2, false, true, 1, 0), new Face(1, 1, 0, 2, false, true, 2, 0)};

    private SkinShell() {
    }

    public static PlayerAnchor anchor(int part) {
        return ANCHORS[part];
    }

    public static String bone(int part) {
        return BONES[part];
    }

    public static float thickness(PlayerAnchor anchor, int depth) {
        int steps = Math.max(1, Math.min(4, depth)) - 1;
        return anchor == PlayerAnchor.HEAD ? 0.5f + 0.15f * (float)steps : 0.25f + 0.08f * (float)steps;
    }

    public static GeometryMesh build(int width, int height, int[] argb, boolean slim, int depth) {
        boolean[] solid = SkinShell.grid(width, height, argb);
        if (solid == null) {
            return null;
        }
        int rows = height * 64 / width;
        ArrayList<MeshBone> bones = new ArrayList<MeshBone>(6);
        for (int part = 0; part < 6; ++part) {
            PlayerAnchor anchor = ANCHORS[part];
            ArrayList<MeshQuad> quads = new ArrayList<MeshQuad>();
            Box box = Box.of(VanillaFigure.of(anchor), slim, SkinShell.thickness(anchor, depth), solid, rows);
            if (box != null) {
                for (Face face : FACES) {
                    box.face(face, quads);
                }
            }
            bones.add(new MeshBone(BONES[part], -1, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, anchor.restX(), anchor.restY(), anchor.restZ(), anchor, quads));
        }
        return new GeometryMesh(bones, 64.0f, rows);
    }

    public static int parts(GeometryMesh mesh) {
        int bits = 0;
        if (mesh == null) {
            return bits;
        }
        List<MeshBone> bones = mesh.bones();
        for (int part = 0; part < 6 && part < bones.size(); ++part) {
            if (bones.get(part).quads().isEmpty()) continue;
            bits |= 1 << part;
        }
        return bits;
    }

    public static boolean fits(int width, int height) {
        if (width <= 0 || width > 1024 || width % 64 != 0) {
            return false;
        }
        return height == width || height * 2 == width;
    }

    static boolean[] grid(int width, int height, int[] argb) {
        if (argb == null || !SkinShell.fits(width, height)) {
            return null;
        }
        if (argb.length < width * height) {
            return null;
        }
        int scale = width / 64;
        int rows = height / scale;
        boolean[] solid = new boolean[4096];
        for (int y = 0; y < rows; ++y) {
            int row = (y * scale + scale / 2) * width;
            for (int x = 0; x < 64; ++x) {
                solid[y * 64 + x] = argb[row + x * scale + scale / 2] >>> 24 >= 26;
            }
        }
        return solid;
    }

    private static Face toward(int axis, int sign) {
        for (Face face : FACES) {
            if (face.normal != axis || face.sign != sign) continue;
            return face;
        }
        throw new IllegalStateException("a box has a side along every axis");
    }

    private static final class Face {
        final int normal;
        final int sign;
        final int a;
        final int b;
        final boolean flipA;
        final boolean flipB;
        final int column;
        final int row;

        Face(int normal, int sign, int a, int b, boolean flipA, boolean flipB, int column, int row) {
            this.normal = normal;
            this.sign = sign;
            this.a = a;
            this.b = b;
            this.flipA = flipA;
            this.flipB = flipB;
            this.column = column;
            this.row = row;
        }
    }

    private static final class Box {
        final int[] cells = new int[3];
        final float[] low = new float[3];
        final float out;
        final int u;
        final int v;
        final boolean[] solid;
        final int rows;

        private Box(float out, int u, int v, boolean[] solid, int rows) {
            this.out = out;
            this.u = u;
            this.v = v;
            this.solid = solid;
            this.rows = rows;
        }

        static Box of(VanillaFigure.Part part, boolean slim, float out, boolean[] solid, int rows) {
            Box box = new Box(out, (int)part.outerUv[0], (int)part.outerUv[1], solid, rows);
            box.cells[0] = (int)VanillaFigure.width(part, slim);
            box.cells[1] = (int)part.size[1];
            box.cells[2] = (int)part.size[2];
            box.low[0] = VanillaFigure.originX(part, slim) - part.pivot[0];
            box.low[1] = part.pivot[1] - part.origin[1] - part.size[1];
            box.low[2] = part.origin[2] - part.pivot[2];
            return box.v + box.cells[2] + box.cells[1] > rows ? null : box;
        }

        void face(Face face, List<MeshQuad> quads) {
            int i;
            int na = this.cells[face.a];
            int nb = this.cells[face.b];
            float inner = face.sign > 0 ? this.low[face.normal] + (float)this.cells[face.normal] : this.low[face.normal];
            float outer = inner + (float)face.sign * this.out;
            for (int j = 0; j < nb; ++j) {
                i = 0;
                while (i < na) {
                    if (!this.solid(face, i, j)) {
                        ++i;
                        continue;
                    }
                    int from = i;
                    while (i < na && this.solid(face, i, j)) {
                        ++i;
                    }
                    this.top(face, quads, from, i, j, outer);
                }
            }
            for (int side = -1; side <= 1; side += 2) {
                int from;
                for (i = 0; i < na; ++i) {
                    int j = 0;
                    while (j < nb) {
                        if (!this.open(face, i, j, side, 0)) {
                            ++j;
                            continue;
                        }
                        from = j;
                        while (j < nb && this.open(face, i, j, side, 0)) {
                            ++j;
                        }
                        this.wallAcrossA(face, quads, i, side, from, j, inner, outer);
                    }
                }
                for (int j = 0; j < nb; ++j) {
                    int i2 = 0;
                    while (i2 < na) {
                        if (!this.open(face, i2, j, 0, side)) {
                            ++i2;
                            continue;
                        }
                        from = i2;
                        while (i2 < na && this.open(face, i2, j, 0, side)) {
                            ++i2;
                        }
                        this.wallAcrossB(face, quads, j, side, from, i2, inner, outer);
                    }
                }
            }
        }

        private void top(Face face, List<MeshQuad> quads, int from, int to, int j, float outer) {
            float a0 = this.along(face.a, from);
            float a1 = this.along(face.a, to);
            float b0 = this.along(face.b, j);
            float b1 = this.along(face.b, j + 1);
            float u0 = this.u(face, from);
            float u1 = this.u(face, to);
            float v0 = this.v(face, j);
            float v1 = this.v(face, j + 1);
            this.emit(quads, face, new float[]{a0, a1, a1, a0}, new float[]{b0, b0, b1, b1}, new float[]{outer, outer, outer, outer}, new float[]{u0, u1, u1, u0}, new float[]{v0, v0, v1, v1}, face.normal, face.sign);
        }

        private void wallAcrossA(Face face, List<MeshQuad> quads, int i, int side, int from, int to, float inner, float outer) {
            float edge = this.along(face.a, side > 0 ? (float)(i + 1) : (float)i);
            float b0 = this.along(face.b, from);
            float b1 = this.along(face.b, to);
            float texel = this.u(face, (float)i + 0.5f);
            float v0 = this.v(face, from);
            float v1 = this.v(face, to);
            this.emit(quads, face, new float[]{edge, edge, edge, edge}, new float[]{b0, b1, b1, b0}, new float[]{inner, inner, outer, outer}, new float[]{texel, texel, texel, texel}, new float[]{v0, v1, v1, v0}, face.a, side);
        }

        private void wallAcrossB(Face face, List<MeshQuad> quads, int j, int side, int from, int to, float inner, float outer) {
            float edge = this.along(face.b, side > 0 ? (float)(j + 1) : (float)j);
            float a0 = this.along(face.a, from);
            float a1 = this.along(face.a, to);
            float texel = this.v(face, (float)j + 0.5f);
            float u0 = this.u(face, from);
            float u1 = this.u(face, to);
            this.emit(quads, face, new float[]{a0, a1, a1, a0}, new float[]{edge, edge, edge, edge}, new float[]{inner, inner, outer, outer}, new float[]{u0, u1, u1, u0}, new float[]{texel, texel, texel, texel}, face.b, side);
        }

        private void emit(List<MeshQuad> quads, Face face, float[] a, float[] b, float[] n, float[] us, float[] vs, int axis, int sign) {
            float[][] points = new float[4][3];
            for (int k = 0; k < 4; ++k) {
                points[k][face.a] = a[k];
                points[k][face.b] = b[k];
                points[k][face.normal] = n[k];
            }
            float[] normal = new float[3];
            normal[axis] = sign;
            boolean reversed = Box.turn(points, normal) < 0.0f;
            float[] data = new float[20];
            for (int k = 0; k < 4; ++k) {
                int from = reversed ? 3 - k : k;
                int at = k * 5;
                data[at] = points[from][0];
                data[at + 1] = points[from][1];
                data[at + 2] = points[from][2];
                data[at + 3] = us[from];
                data[at + 4] = vs[from];
            }
            quads.add(new MeshQuad(data, normal[0], normal[1], normal[2]));
        }

        private boolean open(Face face, int i, int j, int stepA, int stepB) {
            return this.solid(face, i, j) && !this.filled(face, i + stepA, j + stepB);
        }

        private boolean filled(Face face, int i, int j) {
            boolean overB;
            boolean overA = i < 0 || i >= this.cells[face.a];
            boolean bl = overB = j < 0 || j >= this.cells[face.b];
            if (!overA && !overB) {
                return this.solid(face, i, j);
            }
            int axis = overA ? face.a : face.b;
            int sign = (overA ? i : j) < 0 ? -1 : 1;
            Face next = SkinShell.toward(axis, sign);
            int[] cell = new int[3];
            cell[face.a] = Math.max(0, Math.min(this.cells[face.a] - 1, i));
            cell[face.b] = Math.max(0, Math.min(this.cells[face.b] - 1, j));
            cell[face.normal] = face.sign > 0 ? this.cells[face.normal] - 1 : 0;
            return this.solid(next, cell[next.a], cell[next.b]);
        }

        private boolean solid(Face face, int i, int j) {
            int px = this.column(face) + (face.flipA ? this.cells[face.a] - 1 - i : i);
            int py = this.row(face) + (face.flipB ? this.cells[face.b] - 1 - j : j);
            return this.solid[py * 64 + px];
        }

        private int column(Face face) {
            switch (face.column) {
                case 0: {
                    return this.u;
                }
                case 1: {
                    return this.u + this.cells[2];
                }
                case 2: {
                    return this.u + this.cells[2] + this.cells[0];
                }
            }
            return this.u + this.cells[2] + this.cells[0] + this.cells[2];
        }

        private int row(Face face) {
            return face.row == 0 ? this.v : this.v + this.cells[2];
        }

        private float along(int axis, float cell) {
            return this.low[axis] - this.out + cell * ((float)this.cells[axis] + 2.0f * this.out) / (float)this.cells[axis];
        }

        private float u(Face face, float a) {
            return ((float)this.column(face) + (face.flipA ? (float)this.cells[face.a] - a : a)) / 64.0f;
        }

        private float v(Face face, float b) {
            return ((float)this.row(face) + (face.flipB ? (float)this.cells[face.b] - b : b)) / (float)this.rows;
        }

        private static float turn(float[][] points, float[] normal) {
            float ax = points[1][0] - points[0][0];
            float ay = points[1][1] - points[0][1];
            float az = points[1][2] - points[0][2];
            float bx = points[2][0] - points[1][0];
            float by = points[2][1] - points[1][1];
            float bz = points[2][2] - points[1][2];
            return (ay * bz - az * by) * normal[0] + (az * bx - ax * bz) * normal[1] + (ax * by - ay * bx) * normal[2];
        }
    }
}

