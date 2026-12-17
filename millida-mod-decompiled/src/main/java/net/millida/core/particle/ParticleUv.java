/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.particle;

import net.millida.core.particle.Molang;

public final class ParticleUv {
    private final float textureWidth;
    private final float textureHeight;
    private final Molang.Expr baseU;
    private final Molang.Expr baseV;
    private final float sizeU;
    private final float sizeV;
    private final float stepU;
    private final float stepV;
    private final float framesPerSecond;
    private final float maxFrame;
    private final boolean stretchToLifetime;

    public ParticleUv(float textureWidth, float textureHeight, Molang.Expr baseU, Molang.Expr baseV, float sizeU, float sizeV, float stepU, float stepV, float framesPerSecond, float maxFrame, boolean stretchToLifetime) {
        this.textureWidth = textureWidth <= 0.0f ? 64.0f : textureWidth;
        this.textureHeight = textureHeight <= 0.0f ? 64.0f : textureHeight;
        this.baseU = baseU;
        this.baseV = baseV;
        this.sizeU = sizeU;
        this.sizeV = sizeV;
        this.stepU = stepU;
        this.stepV = stepV;
        this.framesPerSecond = framesPerSecond;
        this.maxFrame = maxFrame;
        this.stretchToLifetime = stretchToLifetime;
    }

    public void window(Molang.Vars vars, float age, float lifetime, float[] out) {
        float frames = Math.max(1.0f, this.maxFrame);
        float frame = this.stretchToLifetime && lifetime > 0.0f ? age / lifetime * frames : age * this.framesPerSecond;
        int index = (int)Math.floor(frame);
        if (index < 0) {
            index = 0;
        }
        if ((float)index > frames - 1.0f) {
            index = (int)(frames - 1.0f);
        }
        float u = (this.baseU == null ? 0.0f : this.baseU.eval(vars)) + this.stepU * (float)index;
        float v = (this.baseV == null ? 0.0f : this.baseV.eval(vars)) + this.stepV * (float)index;
        out[0] = u / this.textureWidth;
        out[1] = v / this.textureHeight;
        out[2] = (u + this.sizeU) / this.textureWidth;
        out[3] = (v + this.sizeV) / this.textureHeight;
    }
}

