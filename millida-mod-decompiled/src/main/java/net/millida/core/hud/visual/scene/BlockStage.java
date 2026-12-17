/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.ScenePose;

public interface BlockStage {
    public static final int READY = 0;
    public static final int BUILDING = 1;
    public static final int FAILED = 2;
    public static final int LOADING = -15396822;

    public int prepare(BlockScene var1);

    public boolean render(BlockScene var1, BlockView var2);

    public static final class BlockView {
        public final float x;
        public final float y;
        public final float z;
        public final float yaw;
        public final float pitch;
        public final float fov;
        public final float seconds;
        public final float scale;
        public final float fade;
        public final boolean fresh;
        public final int windowWidth;
        public final int windowHeight;

        BlockView(ScenePose pose, float seconds, float scale, float fade, boolean fresh, int windowWidth, int windowHeight) {
            this.x = pose.x;
            this.y = pose.y;
            this.z = pose.z;
            this.yaw = pose.yaw;
            this.pitch = pose.pitch;
            this.fov = pose.fov;
            this.seconds = seconds;
            this.scale = scale;
            this.fade = fade;
            this.fresh = fresh;
            this.windowWidth = windowWidth;
            this.windowHeight = windowHeight;
        }
    }
}

