/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import java.util.Map;
import net.millida.core.animation.AnimationClip;
import net.millida.core.model.MeshPose;

public final class KillModel {
    public final String name;
    public final int width;
    public final int height;
    public final int[] pixels;
    final MeshPose pose;
    final Map<String, AnimationClip> clips;

    KillModel(String name, MeshPose pose, Map<String, AnimationClip> clips, int width, int height, int[] pixels) {
        this.name = name;
        this.pose = pose;
        this.clips = clips;
        this.width = width;
        this.height = height;
        this.pixels = pixels;
    }

    AnimationClip clip(String clipName) {
        return clipName == null ? null : this.clips.get(clipName);
    }

    int bone(String boneName) {
        for (int i = 0; i < this.pose.boneCount(); ++i) {
            if (!this.pose.bone(i).name().equals(boneName)) continue;
            return i;
        }
        return -1;
    }
}

