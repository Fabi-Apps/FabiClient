/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import net.millida.core.animation.AnimationClip;
import net.millida.core.model.GeometryMesh;
import net.millida.core.model.GeometryModel;
import net.millida.core.model.MeshBuilder;
import net.millida.core.model.MeshPose;
import net.millida.core.model.PlayerAnchor;
import net.millida.core.model.VanillaFigure;

public final class EmoteSkeleton {
    private final GeometryMesh mesh;
    private final MeshPose pose;
    private final float[][] rest;
    private AnimationClip posedClip;
    private float posedSeconds = Float.NaN;

    public EmoteSkeleton(GeometryModel geometry) {
        this.mesh = MeshBuilder.build(geometry);
        this.pose = new MeshPose(this.mesh);
        this.pose.bake();
        this.rest = new float[this.mesh.bones().size()][];
        for (int i = 0; i < this.rest.length; ++i) {
            float[] matrix = this.pose.matrixOf(i);
            this.rest[i] = matrix == null ? null : (float[])matrix.clone();
        }
    }

    public boolean usable() {
        for (PlayerAnchor anchor : PlayerAnchor.values()) {
            if (!anchor.follows() || this.mesh.indexOf(anchor.boneName()) < 0) continue;
            return true;
        }
        return false;
    }

    public void poseAt(AnimationClip clip, float seconds) {
        if (clip == this.posedClip && seconds == this.posedSeconds) {
            return;
        }
        this.pose.reset();
        this.pose.animate(clip, seconds);
        this.pose.bake();
        this.posedClip = clip;
        this.posedSeconds = seconds;
    }

    public boolean poseOf(PlayerAnchor anchor, float[] out) {
        int index;
        int n = index = anchor == null ? -1 : this.mesh.indexOf(anchor.boneName());
        if (index < 0) {
            return false;
        }
        float[] now = this.pose.matrixOf(index);
        float[] was = this.rest[index];
        if (now == null || was == null) {
            return false;
        }
        float[] pivot = EmoteSkeleton.gamePivotOf(anchor);
        float offsetX = pivot[0] - was[3];
        float offsetY = pivot[1] - was[7];
        float offsetZ = pivot[2] - was[11];
        float[] back = EmoteSkeleton.rotationOf(was);
        float localX = back[0] * offsetX + back[3] * offsetY + back[6] * offsetZ;
        float localY = back[1] * offsetX + back[4] * offsetY + back[7] * offsetZ;
        float localZ = back[2] * offsetX + back[5] * offsetY + back[8] * offsetZ;
        out[0] = now[3] + now[0] * localX + now[1] * localY + now[2] * localZ - pivot[0];
        out[1] = now[7] + now[4] * localX + now[5] * localY + now[6] * localZ - pivot[1];
        out[2] = now[11] + now[8] * localX + now[9] * localY + now[10] * localZ - pivot[2];
        float[] turn = EmoteSkeleton.rotationOf(now);
        out[3] = (float)Math.atan2(turn[7], turn[8]);
        out[4] = (float)Math.asin(-EmoteSkeleton.clamp(turn[6]));
        out[5] = (float)Math.atan2(turn[3], turn[0]);
        return true;
    }

    private static float[] gamePivotOf(PlayerAnchor anchor) {
        VanillaFigure.Part part = VanillaFigure.of(anchor);
        if (part == null) {
            return new float[]{0.0f, 0.0f, 0.0f};
        }
        return new float[]{part.pivot[0], 24.0f - part.pivot[1], part.pivot[2]};
    }

    static float[] rotationOf(float[] matrix) {
        float[] out = new float[9];
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 3; ++column) {
                out[row * 3 + column] = matrix[row * 4 + column];
            }
        }
        EmoteSkeleton.normalizeRows(out);
        return out;
    }

    static void normalizeRows(float[] matrix) {
        for (int column = 0; column < 3; ++column) {
            for (int earlier = 0; earlier < column; ++earlier) {
                float dot = matrix[column] * matrix[earlier] + matrix[3 + column] * matrix[3 + earlier] + matrix[6 + column] * matrix[6 + earlier];
                int n = column;
                matrix[n] = matrix[n] - dot * matrix[earlier];
                int n2 = 3 + column;
                matrix[n2] = matrix[n2] - dot * matrix[3 + earlier];
                int n3 = 6 + column;
                matrix[n3] = matrix[n3] - dot * matrix[6 + earlier];
            }
            float length = (float)Math.sqrt(matrix[column] * matrix[column] + matrix[3 + column] * matrix[3 + column] + matrix[6 + column] * matrix[6 + column]);
            if (length <= 1.0E-5f) {
                matrix[column] = column == 0 ? 1.0f : 0.0f;
                matrix[3 + column] = column == 1 ? 1.0f : 0.0f;
                matrix[6 + column] = column == 2 ? 1.0f : 0.0f;
                continue;
            }
            int n = column;
            matrix[n] = matrix[n] / length;
            int n4 = 3 + column;
            matrix[n4] = matrix[n4] / length;
            int n5 = 6 + column;
            matrix[n5] = matrix[n5] / length;
        }
    }

    static float clamp(float value) {
        if (value < -1.0f) {
            return -1.0f;
        }
        return value > 1.0f ? 1.0f : value;
    }
}

