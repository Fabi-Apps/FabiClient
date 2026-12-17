/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.Arrays;
import java.util.List;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.BonePose;
import net.millida.core.model.GeometryMesh;
import net.millida.core.model.MeshBone;
import net.millida.core.model.MeshQuad;
import net.millida.core.model.PlayerAnchor;

public final class MeshPose {
    public static final int VERTEX_STRIDE = 8;
    public static final int QUAD_STRIDE = 32;
    public static final float PIXEL = 0.0625f;
    private static final float HANG_X = 0.0f;
    private static final float HANG_Y = 2.0f;
    private static final float HANG_Z = 2.0f;
    private final GeometryMesh mesh;
    private final float[] rotation;
    private final float[] offset;
    private final float[] scale;
    private final float[] world = new float[3];
    private int frame;
    private int frames = 1;
    private float widthShare = 1.0f;
    private final float[][] matrices;
    private final float[][] anchors;
    private final float[][] carriers;
    private final PlayerAnchor[] carrierParts;
    private final boolean[] hidden;
    private final boolean[] gimbal;
    private final float[] vertices;
    private final BonePose scratch = new BonePose();

    public MeshPose(GeometryMesh mesh) {
        this.mesh = mesh;
        int bones = mesh.bones().size();
        this.rotation = new float[bones * 3];
        this.offset = new float[bones * 3];
        this.scale = new float[bones * 3];
        this.matrices = new float[bones][12];
        this.anchors = new float[bones][];
        this.carriers = new float[bones][];
        this.carrierParts = new PlayerAnchor[bones];
        this.hidden = new boolean[bones];
        this.gimbal = new boolean[bones];
        this.vertices = new float[mesh.quadCount() * 32];
        this.reset();
    }

    public GeometryMesh mesh() {
        return this.mesh;
    }

    public float[] matrixOf(int boneIndex) {
        return boneIndex < 0 || boneIndex >= this.matrices.length ? null : this.matrices[boneIndex];
    }

    public int quadCount() {
        return this.mesh.quadCount();
    }

    public float[] vertices() {
        return this.vertices;
    }

    public void reset() {
        Arrays.fill(this.rotation, 0.0f);
        Arrays.fill(this.offset, 0.0f);
        Arrays.fill(this.scale, 1.0f);
        Arrays.fill(this.world, 0.0f);
        Arrays.fill((Object[])this.anchors, null);
        Arrays.fill(this.hidden, false);
        Arrays.fill(this.gimbal, false);
        this.frame = 0;
        this.frames = 1;
        this.widthShare = 1.0f;
    }

    public void textureFrame(int index, int count) {
        this.frames = count <= 1 ? 1 : count;
        this.frame = this.frames <= 1 ? 0 : (index % this.frames + this.frames) % this.frames;
    }

    public void textureWidthShare(float share) {
        this.widthShare = share > 0.0f && share <= 1.0f ? share : 1.0f;
    }

    public void anchor(PlayerAnchor anchor, float[] matrix) {
        if (anchor == null) {
            return;
        }
        List<MeshBone> bones = this.mesh.bones();
        for (int i = 0; i < bones.size(); ++i) {
            if (bones.get(i).anchor() != anchor) continue;
            this.anchors[i] = matrix;
        }
    }

    public void hide(String boneName) {
        List<MeshBone> bones = this.mesh.bones();
        for (int i = 0; i < bones.size(); ++i) {
            if (!bones.get(i).name().equalsIgnoreCase(boneName)) continue;
            this.hidden[i] = true;
        }
    }

    public void keepSide(String side) {
        if (side == null) {
            return;
        }
        List<MeshBone> bones = this.mesh.bones();
        for (int i = 0; i < bones.size(); ++i) {
            String own = bones.get(i).side();
            if (own == null || own.equals(side)) continue;
            this.hidden[i] = true;
        }
    }

    public boolean anyHidden() {
        for (boolean value : this.hidden) {
            if (!value) continue;
            return true;
        }
        return false;
    }

    public void keepLevel(AnimationClip clip) {
        if (clip == null) {
            return;
        }
        List<MeshBone> bones = this.mesh.bones();
        for (int i = 0; i < bones.size(); ++i) {
            if (!clip.worldRotation(bones.get(i).name())) continue;
            this.gimbal[i] = true;
        }
    }

    public void animate(AnimationClip clip, float seconds) {
        if (clip == null) {
            return;
        }
        List<MeshBone> bones = this.mesh.bones();
        for (int i = 0; i < bones.size(); ++i) {
            if (clip.worldRotation(bones.get(i).name())) {
                this.gimbal[i] = true;
            }
            this.scratch.reset();
            clip.pose(bones.get(i).name(), seconds, this.scratch, 1.0f);
            if (this.scratch.isIdentity()) continue;
            int n = i * 3;
            this.rotation[n] = this.rotation[n] + (float)Math.toRadians(-this.scratch.rotationX);
            int n2 = i * 3 + 1;
            this.rotation[n2] = this.rotation[n2] + (float)Math.toRadians(this.scratch.rotationY);
            int n3 = i * 3 + 2;
            this.rotation[n3] = this.rotation[n3] + (float)Math.toRadians(-this.scratch.rotationZ);
            int n4 = i * 3;
            this.offset[n4] = this.offset[n4] + this.scratch.positionX;
            int n5 = i * 3 + 1;
            this.offset[n5] = this.offset[n5] - this.scratch.positionY;
            int n6 = i * 3 + 2;
            this.offset[n6] = this.offset[n6] + this.scratch.positionZ;
            int n7 = i * 3;
            this.scale[n7] = this.scale[n7] * this.scratch.scaleX;
            int n8 = i * 3 + 1;
            this.scale[n8] = this.scale[n8] * this.scratch.scaleY;
            int n9 = i * 3 + 2;
            this.scale[n9] = this.scale[n9] * this.scratch.scaleZ;
        }
    }

    public int boneCount() {
        return this.mesh.bones().size();
    }

    public MeshBone bone(int index) {
        return this.mesh.bones().get(index);
    }

    public void turnBone(int index, float radiansX, float radiansY, float radiansZ) {
        if (index < 0 || index >= this.hidden.length) {
            return;
        }
        int n = index * 3;
        this.rotation[n] = this.rotation[n] + radiansX;
        int n2 = index * 3 + 1;
        this.rotation[n2] = this.rotation[n2] + radiansY;
        int n3 = index * 3 + 2;
        this.rotation[n3] = this.rotation[n3] + radiansZ;
    }

    public void shiftBone(int index, float x, float y, float z) {
        if (index < 0 || index >= this.hidden.length) {
            return;
        }
        int n = index * 3;
        this.offset[n] = this.offset[n] + x;
        int n2 = index * 3 + 1;
        this.offset[n2] = this.offset[n2] + y;
        int n3 = index * 3 + 2;
        this.offset[n3] = this.offset[n3] + z;
    }

    public void scaleBone(int index, float x, float y, float z) {
        if (index < 0 || index >= this.hidden.length) {
            return;
        }
        int n = index * 3;
        this.scale[n] = this.scale[n] * x;
        int n2 = index * 3 + 1;
        this.scale[n2] = this.scale[n2] * y;
        int n3 = index * 3 + 2;
        this.scale[n3] = this.scale[n3] * z;
    }

    public void clearMotion() {
        Arrays.fill(this.rotation, 0.0f);
        Arrays.fill(this.offset, 0.0f);
        Arrays.fill(this.scale, 1.0f);
    }

    public void addRootRotation(float pitchDegrees, float yawDegrees, float rollDegrees) {
        this.world[0] = this.world[0] + (float)Math.toRadians(pitchDegrees);
        this.world[1] = this.world[1] + (float)Math.toRadians(yawDegrees);
        this.world[2] = this.world[2] + (float)Math.toRadians(rollDegrees);
    }

    public void bake() {
        List<MeshBone> bones = this.mesh.bones();
        int at = 0;
        for (int i = 0; i < bones.size(); ++i) {
            float[] matrix;
            float[] local;
            MeshBone bone = bones.get(i);
            float[] anchorMatrix = this.anchors[i];
            float[] fArray = local = anchorMatrix == null ? this.local(bone, i) : this.anchorLocal(bone, i);
            float[] parent = anchorMatrix != null ? anchorMatrix : (bone.parent() < 0 ? this.hanging() : this.matrices[bone.parent()]);
            float[] fArray2 = matrix = parent == null ? local : MeshPose.multiply(parent, local);
            if (anchorMatrix != null) {
                this.carriers[i] = anchorMatrix;
                this.carrierParts[i] = bone.anchor();
            } else {
                this.carriers[i] = bone.parent() < 0 ? null : this.carriers[bone.parent()];
                PlayerAnchor playerAnchor = this.carrierParts[i] = bone.parent() < 0 ? null : this.carrierParts[bone.parent()];
            }
            if (this.gimbal[i]) {
                MeshPose.keepLevel(matrix, local, parent, this.carriers[i], this.carrierParts[i]);
            }
            this.matrices[i] = matrix;
            if (bone.parent() >= 0 && this.hidden[bone.parent()]) {
                this.hidden[i] = true;
            }
            if (this.hidden[i]) {
                for (int quad = 0; quad < bone.quads().size(); ++quad) {
                    Arrays.fill(this.vertices, at, at + 32, 0.0f);
                    at += 32;
                }
                continue;
            }
            for (MeshQuad quad : bone.quads()) {
                for (int vertex = 0; vertex < 4; ++vertex) {
                    float x = quad.x(vertex);
                    float y = quad.y(vertex);
                    float z = quad.z(vertex);
                    this.vertices[at] = (matrix[0] * x + matrix[1] * y + matrix[2] * z + matrix[3]) * 0.0625f;
                    this.vertices[at + 1] = (matrix[4] * x + matrix[5] * y + matrix[6] * z + matrix[7]) * 0.0625f;
                    this.vertices[at + 2] = (matrix[8] * x + matrix[9] * y + matrix[10] * z + matrix[11]) * 0.0625f;
                    this.vertices[at + 3] = this.widthShare >= 1.0f ? quad.u(vertex) : quad.u(vertex) * this.widthShare;
                    this.vertices[at + 4] = this.frames <= 1 ? quad.v(vertex) : (quad.v(vertex) + (float)this.frame) / (float)this.frames;
                    this.vertices[at + 5] = matrix[0] * quad.normalX() + matrix[1] * quad.normalY() + matrix[2] * quad.normalZ();
                    this.vertices[at + 6] = matrix[4] * quad.normalX() + matrix[5] * quad.normalY() + matrix[6] * quad.normalZ();
                    this.vertices[at + 7] = matrix[8] * quad.normalX() + matrix[9] * quad.normalY() + matrix[10] * quad.normalZ();
                    MeshPose.normalize(this.vertices, at + 5);
                    at += 8;
                }
            }
        }
    }

    private float[] local(MeshBone bone, int index) {
        float[] out = this.turned(bone, index);
        float scaleX = this.scale[index * 3];
        float scaleY = this.scale[index * 3 + 1];
        float scaleZ = this.scale[index * 3 + 2];
        out[0] = out[0] * scaleX;
        out[4] = out[4] * scaleX;
        out[8] = out[8] * scaleX;
        out[1] = out[1] * scaleY;
        out[5] = out[5] * scaleY;
        out[9] = out[9] * scaleY;
        out[2] = out[2] * scaleZ;
        out[6] = out[6] * scaleZ;
        out[10] = out[10] * scaleZ;
        out[3] = bone.offsetX() + this.offset[index * 3];
        out[7] = bone.offsetY() + this.offset[index * 3 + 1];
        out[11] = bone.offsetZ() + this.offset[index * 3 + 2];
        return out;
    }

    private float[] anchorLocal(MeshBone bone, int index) {
        float[] out = this.turned(bone, index);
        PlayerAnchor anchor = bone.anchor();
        out[3] = bone.absoluteX() - anchor.restX() + this.offset[index * 3];
        out[7] = bone.absoluteY() - anchor.restY() + this.offset[index * 3 + 1];
        out[11] = bone.absoluteZ() - anchor.restZ() + this.offset[index * 3 + 2];
        return out;
    }

    private float[] turned(MeshBone bone, int index) {
        float turnX = this.rotation[index * 3];
        float turnY = this.rotation[index * 3 + 1];
        float turnZ = this.rotation[index * 3 + 2];
        float[] rest = MeshPose.rotationMatrix(bone.rotationX(), bone.rotationY(), bone.rotationZ());
        if (turnX == 0.0f && turnY == 0.0f && turnZ == 0.0f) {
            return rest;
        }
        return MeshPose.multiply(rest, MeshPose.rotationMatrix(turnX, turnY, turnZ));
    }

    private static void keepLevel(float[] matrix, float[] local, float[] parent, float[] carrier, PlayerAnchor part) {
        float[] facing = parent == null ? null : MeshPose.yawOf(parent);
        float[] turn = facing == null ? local : MeshPose.multiply(facing, local);
        for (int row = 0; row < 3; ++row) {
            int at = row * 4;
            matrix[at] = turn[at];
            matrix[at + 1] = turn[at + 1];
            matrix[at + 2] = turn[at + 2];
        }
        if (carrier == null || part == null || part.centerY() == 0.0f) {
            return;
        }
        float middleX = carrier[1] * part.centerY() + carrier[3];
        float middleY = carrier[5] * part.centerY() + carrier[7];
        float middleZ = carrier[9] * part.centerY() + carrier[11];
        float awayX = matrix[3] - middleX;
        float awayY = matrix[7] - middleY;
        float awayZ = matrix[11] - middleZ;
        float ownX = carrier[0] * awayX + carrier[4] * awayY + carrier[8] * awayZ;
        float ownY = carrier[1] * awayX + carrier[5] * awayY + carrier[9] * awayZ;
        float ownZ = carrier[2] * awayX + carrier[6] * awayY + carrier[10] * awayZ;
        float[] level = MeshPose.yawOf(carrier);
        if (level == null) {
            level = MeshPose.rotationMatrix(0.0f, 0.0f, 0.0f);
        }
        matrix[3] = middleX + level[0] * ownX + level[1] * ownY + level[2] * ownZ;
        matrix[7] = middleY + level[4] * ownX + level[5] * ownY + level[6] * ownZ;
        matrix[11] = middleZ + level[8] * ownX + level[9] * ownY + level[10] * ownZ;
    }

    static float[] yawOf(float[] matrix) {
        float cos = matrix[0];
        float sin = -matrix[8];
        float length = (float)Math.sqrt(cos * cos + sin * sin);
        if (length < 0.001f && (length = (float)Math.sqrt((cos = matrix[10]) * cos + (sin = matrix[2]) * sin)) < 0.001f) {
            return null;
        }
        float[] out = new float[12];
        out[0] = cos /= length;
        out[2] = sin /= length;
        out[5] = 1.0f;
        out[8] = -sin;
        out[10] = cos;
        return out;
    }

    public static float[] rotationMatrix(float rx, float ry, float rz) {
        float cx = (float)Math.cos(rx);
        float sx = (float)Math.sin(rx);
        float cy = (float)Math.cos(ry);
        float sy = (float)Math.sin(ry);
        float cz = (float)Math.cos(rz);
        float sz = (float)Math.sin(rz);
        float[] out = new float[12];
        out[0] = cz * cy;
        out[1] = cz * sy * sx - sz * cx;
        out[2] = cz * sy * cx + sz * sx;
        out[4] = sz * cy;
        out[5] = sz * sy * sx + cz * cx;
        out[6] = sz * sy * cx - cz * sx;
        out[8] = -sy;
        out[9] = cy * sx;
        out[10] = cy * cx;
        return out;
    }

    private float[] hanging() {
        if (this.world[0] == 0.0f && this.world[1] == 0.0f && this.world[2] == 0.0f) {
            return null;
        }
        float[] out = MeshPose.rotationMatrix(this.world[0], this.world[1], this.world[2]);
        out[3] = 0.0f - (out[0] * 0.0f + out[1] * 2.0f + out[2] * 2.0f);
        out[7] = 2.0f - (out[4] * 0.0f + out[5] * 2.0f + out[6] * 2.0f);
        out[11] = 2.0f - (out[8] * 0.0f + out[9] * 2.0f + out[10] * 2.0f);
        return out;
    }

    static float[] multiply(float[] parent, float[] child) {
        float[] out = new float[12];
        for (int row = 0; row < 3; ++row) {
            int p = row * 4;
            for (int column = 0; column < 3; ++column) {
                out[p + column] = parent[p] * child[column] + parent[p + 1] * child[4 + column] + parent[p + 2] * child[8 + column];
            }
            out[p + 3] = parent[p] * child[3] + parent[p + 1] * child[7] + parent[p + 2] * child[11] + parent[p + 3];
        }
        return out;
    }

    static void normalize(float[] data, int at) {
        float x = data[at];
        float y = data[at + 1];
        float z = data[at + 2];
        float length = (float)Math.sqrt(x * x + y * y + z * z);
        if (length <= 1.0E-5f) {
            data[at] = 0.0f;
            data[at + 1] = 1.0f;
            data[at + 2] = 0.0f;
            return;
        }
        data[at] = x / length;
        data[at + 1] = y / length;
        data[at + 2] = z / length;
    }
}

