/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.blocks;

import net.millida.core.hud.visual.blocks.BlockAnimations;
import net.millida.core.hud.visual.blocks.BlockMatrix;

public final class BlockSway {
    static final float STIFFNESS = 26.0f;
    static final float DAMPING = 3.2f;
    static final float LIMIT = 28.0f;
    static final float WIND_DEGREES = 4.0f;
    static final float RAIN_FACTOR = 2.2f;
    static final float PUSH_DEGREES = 140.0f;
    static final float REACH = 0.85f;
    static final float MAX_STEP = 0.05f;
    private final int x;
    private final int z;
    private final int bottom;
    private final int top;
    private final boolean hangs;
    private final float phase;
    private float angleX;
    private float angleZ;
    private float speedX;
    private float speedZ;
    boolean seen;

    public BlockSway(int x, int bottom, int z, int top, boolean hangs) {
        this.x = x;
        this.z = z;
        this.bottom = Math.min(bottom, top);
        this.top = Math.max(bottom, top);
        this.hangs = hangs;
        this.phase = (float)(((long)x * 73856093L ^ (long)z * 19349663L ^ (long)bottom * 83492791L) & 0xFFFFL) / 65535.0f * ((float)Math.PI * 2);
    }

    public int x() {
        return this.x;
    }

    public int z() {
        return this.z;
    }

    public int bottom() {
        return this.bottom;
    }

    public int top() {
        return this.top;
    }

    public boolean hangs() {
        return this.hangs;
    }

    public long key() {
        return BlockAnimations.key(this.x, this.bottom, this.z);
    }

    public float pivotY() {
        return this.hangs ? (float)this.top + 1.0f : (float)this.bottom;
    }

    public float angleX() {
        return this.angleX;
    }

    public float angleZ() {
        return this.angleZ;
    }

    static float wind(float seconds, float phase, float strength, boolean raining) {
        float gust = (float)(Math.sin((double)seconds * 1.3 + (double)phase) * 0.6 + Math.sin((double)seconds * 2.9 + (double)phase * 1.7) * 0.4);
        return gust * 4.0f * strength * (raining ? 2.2f : 1.0f);
    }

    public void step(float dt, float seconds, float strength, boolean raining, double playerX, double playerY, double playerZ, double moveX, double moveZ, double playerHeight) {
        float delta = Math.max(0.0f, Math.min(0.05f, dt));
        if (delta <= 0.0f) {
            return;
        }
        float scale = this.hangs ? 1.0f : 0.35f;
        float targetX = BlockSway.wind(seconds, this.phase, strength, raining) * scale;
        float targetZ = BlockSway.wind(seconds * 0.8f, this.phase + 2.1f, strength, raining) * scale;
        if (this.touches(playerX, playerY, playerZ, playerHeight)) {
            float push = 140.0f * strength * (this.hangs ? scale : -scale);
            this.speedX -= (float)(moveZ * (double)push);
            this.speedZ += (float)(moveX * (double)push);
        }
        this.speedX += ((targetX - this.angleX) * 26.0f - this.speedX * 3.2f) * delta;
        this.speedZ += ((targetZ - this.angleZ) * 26.0f - this.speedZ * 3.2f) * delta;
        this.angleX = BlockSway.clamp(this.angleX + this.speedX * delta);
        this.angleZ = BlockSway.clamp(this.angleZ + this.speedZ * delta);
    }

    boolean touches(double playerX, double playerY, double playerZ, double playerHeight) {
        double dx = playerX - ((double)this.x + 0.5);
        double dz = playerZ - ((double)this.z + 0.5);
        if (dx * dx + dz * dz > (double)0.7225f) {
            return false;
        }
        return playerY < (double)(this.top + 1) && playerY + playerHeight > (double)this.bottom;
    }

    public float[] pose(int memberY, float[] out) {
        float pivot = this.pivotY() - (float)memberY;
        float[] tiltX = BlockMatrix.axisRotation(new float[16], 0, 0.5f, pivot, 0.5f, this.angleX);
        float[] tiltZ = BlockMatrix.axisRotation(new float[16], 2, 0.5f, pivot, 0.5f, this.angleZ);
        return BlockMatrix.multiply(out, tiltX, tiltZ);
    }

    private static float clamp(float angle) {
        return Math.max(-28.0f, Math.min(28.0f, angle));
    }
}

