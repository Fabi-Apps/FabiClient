/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 */
package net.millida.mod.render;

import net.millida.core.animation.AnimationClip;
import net.millida.core.model.GeometryModel;
import net.millida.core.model.MeshBuilder;
import net.millida.core.model.MeshPose;
import net.millida.core.model.PlayerAnchor;
import net.millida.mod.compat.Compat;
import net.minecraft.class_4587;
import net.minecraft.class_4588;

public final class CosmeticModel {
    private final MeshPose pose;

    private CosmeticModel(MeshPose pose) {
        this.pose = pose;
    }

    public static CosmeticModel of(GeometryModel geometry) {
        return CosmeticModel.of(geometry, 0.0f);
    }

    public static CosmeticModel of(GeometryModel geometry, float extraInflate) {
        return new CosmeticModel(new MeshPose(MeshBuilder.build(geometry, extraInflate)));
    }

    public void resetPose() {
        this.pose.reset();
    }

    public void applyAnimation(AnimationClip clip, float seconds) {
        this.pose.animate(clip, seconds);
    }

    public void keepLevel(AnimationClip clip) {
        this.pose.keepLevel(clip);
    }

    public void addRootRotation(float pitchDegrees, float yawDegrees, float rollDegrees) {
        this.pose.addRootRotation(pitchDegrees, yawDegrees, rollDegrees);
    }

    public void anchor(PlayerAnchor anchor, float[] matrix) {
        this.pose.anchor(anchor, matrix);
    }

    public MeshPose pose() {
        return this.pose;
    }

    public void textureFrame(int index, int count) {
        this.pose.textureFrame(index, count);
    }

    public void textureWidthShare(float share) {
        this.pose.textureWidthShare(share);
    }

    public void hide(String boneName) {
        this.pose.hide(boneName);
    }

    public void keepSide(String side) {
        this.pose.keepSide(side);
    }

    public boolean followsPlayer() {
        return this.pose.mesh().hasAnchors();
    }

    public Baked bake() {
        this.pose.bake();
        return new Baked((float[])this.pose.vertices().clone(), this.pose.quadCount());
    }

    public int quadCount() {
        return this.pose.quadCount();
    }

    public static final class Baked {
        private final float[] vertices;
        private final int quads;

        private Baked(float[] vertices, int quads) {
            this.vertices = vertices;
            this.quads = quads;
        }

        public void draw(class_4587.class_4665 matrices, class_4588 consumer, int light, int overlay) {
            Compat.drawMesh(this.vertices, this.quads, matrices, consumer, light, overlay);
        }
    }
}

