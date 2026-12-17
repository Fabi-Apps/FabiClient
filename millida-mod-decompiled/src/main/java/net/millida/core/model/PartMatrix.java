/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import net.millida.core.model.MeshPose;

public final class PartMatrix {
    private PartMatrix() {
    }

    public static float[] of(float x, float y, float z, float xRot, float yRot, float zRot) {
        float[] out = MeshPose.rotationMatrix(xRot, yRot, zRot);
        out[3] = x;
        out[7] = y;
        out[11] = z;
        return out;
    }

    public static float[] of(float x, float y, float z, float xRot, float yRot, float zRot, float xScale, float yScale, float zScale) {
        float[] out = PartMatrix.of(x, y, z, xRot, yRot, zRot);
        for (int row = 0; row < 12; row += 4) {
            int n = row;
            out[n] = out[n] * xScale;
            int n2 = row + 1;
            out[n2] = out[n2] * yScale;
            int n3 = row + 2;
            out[n3] = out[n3] * zScale;
        }
        return out;
    }

    public static float[] yaw(float radians) {
        return MeshPose.rotationMatrix(0.0f, radians, 0.0f);
    }

    public static float[] cape(float[] body, float pitchDegrees, float yawDegrees, float rollDegrees) {
        float[] hung = PartMatrix.of(0.0f, 0.0f, 2.0f, (float)Math.toRadians(pitchDegrees), (float)Math.toRadians(yawDegrees), (float)Math.toRadians(rollDegrees));
        return body == null ? hung : MeshPose.multiply(body, hung);
    }
}

