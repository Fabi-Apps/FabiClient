/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

public final class BonePose {
    public float rotationX;
    public float rotationY;
    public float rotationZ;
    public float positionX;
    public float positionY;
    public float positionZ;
    public float scaleX = 1.0f;
    public float scaleY = 1.0f;
    public float scaleZ = 1.0f;

    public void reset() {
        this.rotationZ = 0.0f;
        this.rotationY = 0.0f;
        this.rotationX = 0.0f;
        this.positionZ = 0.0f;
        this.positionY = 0.0f;
        this.positionX = 0.0f;
        this.scaleZ = 1.0f;
        this.scaleY = 1.0f;
        this.scaleX = 1.0f;
    }

    public void addRotation(float x, float y, float z) {
        this.rotationX += x;
        this.rotationY += y;
        this.rotationZ += z;
    }

    public void addPosition(float x, float y, float z) {
        this.positionX += x;
        this.positionY += y;
        this.positionZ += z;
    }

    public void multiplyScale(float x, float y, float z) {
        this.scaleX *= x;
        this.scaleY *= y;
        this.scaleZ *= z;
    }

    public boolean isIdentity() {
        return this.rotationX == 0.0f && this.rotationY == 0.0f && this.rotationZ == 0.0f && this.positionX == 0.0f && this.positionY == 0.0f && this.positionZ == 0.0f && this.scaleX == 1.0f && this.scaleY == 1.0f && this.scaleZ == 1.0f;
    }
}

