/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import net.millida.core.hud.visual.fx.kill.KillModel;
import net.millida.core.model.MeshPose;

final class KillProp {
    KillModel model;
    Motion motion;
    long born;
    int lifeMs;
    double x;
    double y;
    double z;
    float heading;
    float size;
    float seed;
    int index;
    boolean additive;
    int body = -1;
    float dx;
    float dy;
    float dz;
    float yaw;
    float pitch;
    float roll;
    float scale;
    float alpha;
    int color;
    boolean hidden;

    KillProp() {
    }

    boolean active() {
        return this.model != null;
    }

    void clear() {
        this.model = null;
        this.motion = null;
    }

    void frame() {
        this.dx = 0.0f;
        this.dy = 0.0f;
        this.dz = 0.0f;
        this.yaw = this.heading;
        this.pitch = 0.0f;
        this.roll = 0.0f;
        this.scale = this.size;
        this.alpha = 1.0f;
        this.color = -1;
        this.hidden = false;
    }

    void turn(String bone, float rx, float ry, float rz, MeshPose pose) {
        pose.turnBone(this.model.bone(bone), rx, ry, rz);
    }

    void animate(String clip, float seconds, MeshPose pose) {
        pose.animate(this.model.clip(clip), seconds);
    }

    static interface Motion {
        public void pose(KillProp var1, float var2, float var3, MeshPose var4);
    }
}

