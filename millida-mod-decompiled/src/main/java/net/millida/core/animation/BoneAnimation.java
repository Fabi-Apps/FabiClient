/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import net.millida.core.animation.AnimationChannel;

public final class BoneAnimation {
    private final String bone;
    private final AnimationChannel rotation;
    private final AnimationChannel position;
    private final AnimationChannel scale;
    private final boolean worldRotation;

    public BoneAnimation(String bone, AnimationChannel rotation, AnimationChannel position, AnimationChannel scale) {
        this(bone, rotation, position, scale, false);
    }

    public BoneAnimation(String bone, AnimationChannel rotation, AnimationChannel position, AnimationChannel scale, boolean worldRotation) {
        this.bone = bone;
        this.rotation = rotation;
        this.position = position;
        this.scale = scale;
        this.worldRotation = worldRotation;
    }

    public static BoneAnimation empty(String bone) {
        return new BoneAnimation(bone, AnimationChannel.constant(0.0f, 0.0f, 0.0f), AnimationChannel.constant(0.0f, 0.0f, 0.0f), AnimationChannel.constant(1.0f, 1.0f, 1.0f));
    }

    public String bone() {
        return this.bone;
    }

    public AnimationChannel rotation() {
        return this.rotation;
    }

    public AnimationChannel position() {
        return this.position;
    }

    public AnimationChannel scale() {
        return this.scale;
    }

    public boolean worldRotation() {
        return this.worldRotation;
    }
}

