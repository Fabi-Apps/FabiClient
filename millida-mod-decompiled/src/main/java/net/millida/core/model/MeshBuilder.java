/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.millida.core.model.CubeFace;
import net.millida.core.model.GeometryBone;
import net.millida.core.model.GeometryCube;
import net.millida.core.model.GeometryMesh;
import net.millida.core.model.GeometryModel;
import net.millida.core.model.MeshBone;
import net.millida.core.model.MeshQuad;
import net.millida.core.model.PlayerAnchor;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class MeshBuilder {
    public static final float BODY_HEIGHT = 24.0f;
    private static final float[] SKIN_LAYERS = new float[]{0.25f, 0.5f};
    static final float SKIN_LAYER_CLEARANCE = 0.01f;

    private MeshBuilder() {
    }

    public static GeometryMesh build(GeometryModel geometry) {
        return MeshBuilder.build(geometry, 0.0f);
    }

    public static GeometryMesh build(GeometryModel geometry, float extraInflate) {
        if (geometry == null) {
            return new GeometryMesh(new ArrayList<MeshBone>());
        }
        float textureWidth = geometry.textureWidth() <= 0 ? 64.0f : (float)geometry.textureWidth();
        float textureHeight = geometry.textureHeight() <= 0 ? 64.0f : (float)geometry.textureHeight();
        ArrayList<MeshBone> bones = new ArrayList<MeshBone>();
        HashMap<String, Integer> indexByName = new HashMap<String, Integer>();
        HashMap<String, float[]> pivotByName = new HashMap<String, float[]>();
        for (GeometryBone bone : MeshBuilder.ordered(geometry)) {
            float[] fArray;
            Integer parentIndex = bone.parent() == null ? null : (Integer)indexByName.get(bone.parent());
            float[] pivot = new float[]{bone.pivotX(), MeshBuilder.flipY(bone.pivotY()), bone.pivotZ()};
            if (parentIndex == null) {
                float[] fArray2 = new float[3];
                fArray2[0] = 0.0f;
                fArray2[1] = 0.0f;
                fArray = fArray2;
                fArray2[2] = 0.0f;
            } else {
                fArray = (float[])pivotByName.get(bone.parent());
            }
            float[] parentPivot = fArray;
            ArrayList<MeshQuad> quads = new ArrayList<MeshQuad>();
            if (!MeshBuilder.boundingBox(bone.name())) {
                for (GeometryCube cube : bone.cubes()) {
                    MeshBuilder.addCube(quads, cube, bone, pivot, textureWidth, textureHeight, extraInflate);
                }
            }
            bones.add(new MeshBone(bone.name(), parentIndex == null ? -1 : parentIndex, pivot[0] - parentPivot[0], pivot[1] - parentPivot[1], pivot[2] - parentPivot[2], MeshBuilder.radians(-bone.rotationX()), MeshBuilder.radians(bone.rotationY()), MeshBuilder.radians(-bone.rotationZ()), pivot[0], pivot[1], pivot[2], MeshBuilder.anchorOf(bone, geometry), bone.side(), quads));
            indexByName.put(bone.name(), bones.size() - 1);
            pivotByName.put(bone.name(), pivot);
        }
        return new GeometryMesh(bones, textureWidth, textureHeight);
    }

    static PlayerAnchor anchorOf(GeometryBone bone, GeometryModel geometry) {
        String parent = bone.parent();
        if (parent != null && !parent.equalsIgnoreCase("root")) {
            if (PlayerAnchor.of(bone.name()) == PlayerAnchor.CAPE && MeshBuilder.throughEmptyGroups(bone, geometry)) {
                return PlayerAnchor.CAPE;
            }
            return null;
        }
        if (parent == null && PlayerAnchor.of(bone.name()) != PlayerAnchor.ROOT) {
            return geometry.hasBone("root") ? null : PlayerAnchor.of(bone.name());
        }
        return PlayerAnchor.of(bone.name());
    }

    static boolean throughEmptyGroups(GeometryBone bone, GeometryModel geometry) {
        String name = bone.parent();
        for (int depth = 0; depth < 16 && name != null && !name.equalsIgnoreCase("root"); ++depth) {
            GeometryBone parent = geometry.bone(name);
            if (parent == null || !parent.cubes().isEmpty()) {
                return false;
            }
            name = parent.parent();
        }
        return true;
    }

    static List<GeometryBone> ordered(GeometryModel geometry) {
        ArrayList<GeometryBone> pending = new ArrayList<GeometryBone>(geometry.bones());
        ArrayList<GeometryBone> out = new ArrayList<GeometryBone>(pending.size());
        HashMap<String, Boolean> placed = new HashMap<String, Boolean>();
        boolean progress = true;
        while (!pending.isEmpty() && progress) {
            progress = false;
            for (int i = 0; i < pending.size(); ++i) {
                GeometryBone bone = (GeometryBone)pending.get(i);
                String parent = bone.parent();
                if (parent != null && !placed.containsKey(parent) && geometry.hasBone(parent)) continue;
                out.add(bone);
                placed.put(bone.name(), Boolean.TRUE);
                pending.remove(i);
                progress = true;
                --i;
            }
        }
        out.addAll(pending);
        return out;
    }

    static void addCube(List<MeshQuad> quads, GeometryCube cube, GeometryBone bone, float[] bonePivot, float textureWidth, float textureHeight) {
        MeshBuilder.addCube(quads, cube, bone, bonePivot, textureWidth, textureHeight, 0.0f);
    }

    /*
     * WARNING - void declaration
     */
    static void addCube(List<MeshQuad> quads, GeometryCube cube, GeometryBone bone, float[] bonePivot, float textureWidth, float textureHeight, float extraInflate) {
        int var17_19 = 0;
        boolean mirror;
        float inflate = MeshBuilder.cubeInflate(cube.inflate(), extraInflate);
        float x0 = cube.originX() - inflate;
        float y0 = cube.originY() - inflate;
        float z0 = cube.originZ() - inflate;
        float x1 = cube.originX() + cube.sizeX() + inflate;
        float y1 = cube.originY() + cube.sizeY() + inflate;
        float z1 = cube.originZ() + cube.sizeZ() + inflate;
        boolean bl = mirror = cube.mirror() && !cube.hasFaceUv();
        if (mirror) {
            float swap = x0;
            x0 = x1;
            x1 = swap;
        }
        float[][] corners = new float[8][];
        int index = 0;
        boolean bl2 = false;
        while (var17_19 < 2) {
            for (int yi = 0; yi < 2; ++yi) {
                for (int zi = 0; zi < 2; ++zi) {
                    corners[index] = new float[]{var17_19 == 0 ? x0 : x1, yi == 0 ? y0 : y1, zi == 0 ? z0 : z1};
                    ++index;
                }
            }
            ++var17_19;
        }
        if (cube.rotated()) {
            float[] fArray = new float[]{cube.pivotX(), cube.pivotY(), cube.pivotZ()};
            float[][] fArrayArray = corners;
            int n = fArrayArray.length;
            for (int i = 0; i < n; ++i) {
                float[] corner = fArrayArray[i];
                MeshBuilder.rotate(corner, fArray, cube.rotationX(), cube.rotationY(), cube.rotationZ());
            }
        }
        for (float[] corner : corners) {
            corner[0] = corner[0] - bonePivot[0];
            corner[1] = MeshBuilder.flipY(corner[1]) - bonePivot[1];
            corner[2] = corner[2] - bonePivot[2];
        }
        for (CubeFace face : CubeFace.values()) {
            float[] uv = MeshBuilder.faceUv(cube, face, textureWidth, textureHeight);
            if (uv == null) continue;
            quads.add(MeshBuilder.quad(corners, face, uv, mirror));
        }
    }

    static float[] faceUv(GeometryCube cube, CubeFace face, float textureWidth, float textureHeight) {
        float[] rect = cube.face(face);
        float rotation = 0.0f;
        if (rect == null) {
            if (cube.hasFaceUv()) {
                return null;
            }
            rect = MeshBuilder.boxUv(cube, face);
        } else {
            float f = rotation = rect.length > 4 ? rect[4] : 0.0f;
        }
        if (MeshBuilder.outside(rect, textureWidth, textureHeight)) {
            return null;
        }
        return new float[]{rect[0] / textureWidth, rect[1] / textureHeight, rect[2] / textureWidth, rect[3] / textureHeight, rotation};
    }

    static boolean outside(float[] rect, float textureWidth, float textureHeight) {
        float edge = 1.0E-4f;
        float lowU = Math.min(rect[0], rect[2]) / textureWidth;
        float highU = Math.max(rect[0], rect[2]) / textureWidth;
        float lowV = Math.min(rect[1], rect[3]) / textureHeight;
        float highV = Math.max(rect[1], rect[3]) / textureHeight;
        return highU <= edge || lowU >= 1.0f - edge || highV <= edge || lowV >= 1.0f - edge;
    }

    static float cubeInflate(float own, float extra) {
        float total = own + extra;
        for (float layer : SKIN_LAYERS) {
            if (!(Math.abs(total - layer) < 0.005f)) continue;
            return total + 0.01f;
        }
        return total;
    }

    static float[] boxUv(GeometryCube cube, CubeFace face) {
        float u = cube.textureU();
        float v = cube.textureV();
        float sx = Math.abs(cube.sizeX());
        float sy = Math.abs(cube.sizeY());
        float sz = Math.abs(cube.sizeZ());
        switch (face) {
            case UP: {
                return new float[]{u + sz, v, u + sz + sx, v + sz};
            }
            case DOWN: {
                return new float[]{u + sz + sx, v + sz, u + sz + sx + sx, v};
            }
            case WEST: {
                return new float[]{u, v + sz, u + sz, v + sz + sy};
            }
            case NORTH: {
                return new float[]{u + sz, v + sz, u + sz + sx, v + sz + sy};
            }
            case EAST: {
                return new float[]{u + sz + sx, v + sz, u + sz + sx + sz, v + sz + sy};
            }
        }
        return new float[]{u + sz + sx + sz, v + sz, u + sz + sx + sz + sx, v + sz + sy};
    }

    static MeshQuad quad(float[][] corners, CubeFace face, float[] uv, boolean mirror) {
        int[] order = MeshBuilder.winding(face);
        float u1 = uv[0];
        float v1 = uv[1];
        float u2 = uv[2];
        float v2 = uv[3];
        float[][] texture = MeshBuilder.rotateUv(new float[][]{{u2, v1}, {u1, v1}, {u1, v2}, {u2, v2}}, uv.length > 4 ? uv[4] : 0.0f);
        float[] data = new float[20];
        for (int i = 0; i < 4; ++i) {
            int from = mirror ? 3 - i : i;
            float[] corner = corners[order[from]];
            float[] point = texture[from];
            int at = i * 5;
            data[at] = corner[0];
            data[at + 1] = corner[1];
            data[at + 2] = corner[2];
            data[at + 3] = point[0];
            data[at + 4] = point[1];
        }
        float normalX = mirror ? -face.normalX() : face.normalX();
        return new MeshQuad(data, normalX, -face.normalY(), face.normalZ());
    }

    static float[][] rotateUv(float[][] points, float degrees) {
        int steps = (int)Math.round((double)degrees / 90.0) & 3;
        if (steps == 0) {
            return points;
        }
        float[][] out = new float[points.length][];
        for (int i = 0; i < points.length; ++i) {
            out[i] = points[(i + steps) % points.length];
        }
        return out;
    }

    static int[] winding(CubeFace face) {
        switch (face) {
            case NORTH: {
                return new int[]{6, 2, 0, 4};
            }
            case SOUTH: {
                return new int[]{3, 7, 5, 1};
            }
            case EAST: {
                return new int[]{7, 6, 4, 5};
            }
            case WEST: {
                return new int[]{2, 3, 1, 0};
            }
            case UP: {
                return new int[]{7, 3, 2, 6};
            }
        }
        return new int[]{4, 0, 1, 5};
    }

    static void rotate(float[] point, float[] pivot, float degreesX, float degreesY, float degreesZ) {
        float x = point[0] - pivot[0];
        float y = point[1] - pivot[1];
        float z = point[2] - pivot[2];
        float rx = MeshBuilder.radians(degreesX);
        float ry = MeshBuilder.radians(degreesY);
        float rz = MeshBuilder.radians(degreesZ);
        float cos = (float)Math.cos(rx);
        float sin = (float)Math.sin(rx);
        float ny = y * cos - z * sin;
        float nz = y * sin + z * cos;
        y = ny;
        z = nz;
        cos = (float)Math.cos(ry);
        sin = (float)Math.sin(ry);
        float nx = x * cos + z * sin;
        nz = -x * sin + z * cos;
        x = nx;
        z = nz;
        cos = (float)Math.cos(rz);
        sin = (float)Math.sin(rz);
        nx = x * cos - y * sin;
        ny = x * sin + y * cos;
        x = nx;
        y = ny;
        point[0] = x + pivot[0];
        point[1] = y + pivot[1];
        point[2] = z + pivot[2];
    }

    static boolean boundingBox(String name) {
        return name != null && name.startsWith("bbox_");
    }

    static float flipY(float value) {
        return 24.0f - value;
    }

    static float radians(float degrees) {
        return (float)Math.toRadians(degrees);
    }
}

