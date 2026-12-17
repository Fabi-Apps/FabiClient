/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.particle;

public final class EmitterSpace {
    private final float[] matrix = new float[12];
    private final float[] right = new float[3];
    private final float[] up = new float[3];
    private final float[] back = new float[3];
    private double cameraX;
    private double cameraY;
    private double cameraZ;
    private boolean poseFollowsCamera;
    private float poseScale = 1.0f;
    private boolean screen;
    static final float SCREEN_SCALE = 24.0f;

    public void set(float[] modelToPose, double cameraX, double cameraY, double cameraZ, float cameraYawDegrees, float cameraPitchDegrees, boolean poseFollowsCamera) {
        System.arraycopy(modelToPose, 0, this.matrix, 0, 12);
        float scale = (float)Math.sqrt(modelToPose[0] * modelToPose[0] + modelToPose[4] * modelToPose[4] + modelToPose[8] * modelToPose[8]);
        this.screen = scale > 24.0f;
        float f = this.poseScale = this.screen ? scale : 1.0f;
        if (this.screen) {
            cameraX = 0.0;
            cameraY = 0.0;
            cameraZ = 0.0;
            cameraYawDegrees = 0.0f;
            cameraPitchDegrees = 0.0f;
            poseFollowsCamera = true;
        }
        this.cameraX = cameraX;
        this.cameraY = cameraY;
        this.cameraZ = cameraZ;
        this.poseFollowsCamera = poseFollowsCamera;
        float sinYaw = (float)Math.sin(Math.toRadians(cameraYawDegrees));
        float cosYaw = (float)Math.cos(Math.toRadians(cameraYawDegrees));
        float sinPitch = (float)Math.sin(Math.toRadians(cameraPitchDegrees));
        float cosPitch = (float)Math.cos(Math.toRadians(cameraPitchDegrees));
        this.right[0] = -cosYaw;
        this.right[1] = 0.0f;
        this.right[2] = -sinYaw;
        this.up[0] = -sinYaw * sinPitch;
        this.up[1] = cosPitch;
        this.up[2] = cosYaw * sinPitch;
        this.back[0] = sinYaw * cosPitch;
        this.back[1] = sinPitch;
        this.back[2] = -cosYaw * cosPitch;
    }

    public void setBase(float[] modelToBase, double originX, double originY, double originZ, float[] right, float[] up) {
        System.arraycopy(modelToBase, 0, this.matrix, 0, 12);
        this.screen = false;
        this.poseScale = 1.0f;
        this.poseFollowsCamera = false;
        this.cameraX = originX;
        this.cameraY = originY;
        this.cameraZ = originZ;
        System.arraycopy(right, 0, this.right, 0, 3);
        System.arraycopy(up, 0, this.up, 0, 3);
    }

    public boolean screen() {
        return this.screen;
    }

    public double cameraX() {
        return this.cameraX;
    }

    public double cameraY() {
        return this.cameraY;
    }

    public double cameraZ() {
        return this.cameraZ;
    }

    public void toWorld(float x, float y, float z, double[] out) {
        float atX = this.matrix[0] * x + this.matrix[1] * y + this.matrix[2] * z + this.matrix[3];
        float atY = this.matrix[4] * x + this.matrix[5] * y + this.matrix[6] * z + this.matrix[7];
        float atZ = this.matrix[8] * x + this.matrix[9] * y + this.matrix[10] * z + this.matrix[11];
        if (!this.poseFollowsCamera) {
            out[0] = this.cameraX + (double)atX;
            out[1] = this.cameraY + (double)atY;
            out[2] = this.cameraZ + (double)atZ;
            return;
        }
        if (this.screen) {
            out[0] = atX / this.poseScale;
            out[1] = -atY / this.poseScale;
            out[2] = atZ / this.poseScale;
            return;
        }
        out[0] = this.cameraX + (double)(this.right[0] * atX) + (double)(this.up[0] * atY) + (double)(this.back[0] * atZ);
        out[1] = this.cameraY + (double)(this.right[1] * atX) + (double)(this.up[1] * atY) + (double)(this.back[1] * atZ);
        out[2] = this.cameraZ + (double)(this.right[2] * atX) + (double)(this.up[2] * atY) + (double)(this.back[2] * atZ);
    }

    public void toPose(double worldX, double worldY, double worldZ, float[] out) {
        float atX = (float)(worldX - this.cameraX);
        float atY = (float)(worldY - this.cameraY);
        float atZ = (float)(worldZ - this.cameraZ);
        if (!this.poseFollowsCamera) {
            out[0] = atX;
            out[1] = atY;
            out[2] = atZ;
            return;
        }
        if (this.screen) {
            out[0] = atX * this.poseScale;
            out[1] = atY * this.poseScale;
            out[2] = atZ * this.poseScale;
            return;
        }
        out[0] = this.right[0] * atX + this.right[1] * atY + this.right[2] * atZ;
        out[1] = this.up[0] * atX + this.up[1] * atY + this.up[2] * atZ;
        out[2] = this.back[0] * atX + this.back[1] * atY + this.back[2] * atZ;
    }

    public float rightX() {
        return this.poseFollowsCamera ? this.poseScale : this.right[0];
    }

    public float rightY() {
        return this.poseFollowsCamera ? 0.0f : this.right[1];
    }

    public float rightZ() {
        return this.poseFollowsCamera ? 0.0f : this.right[2];
    }

    public float upX() {
        return this.poseFollowsCamera ? 0.0f : this.up[0];
    }

    public float upY() {
        return this.poseFollowsCamera ? this.poseScale : this.up[1];
    }

    public float upZ() {
        return this.poseFollowsCamera ? 0.0f : this.up[2];
    }
}

