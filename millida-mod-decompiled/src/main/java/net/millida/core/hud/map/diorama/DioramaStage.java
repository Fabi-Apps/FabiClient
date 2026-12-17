/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

import net.millida.core.hud.visual.scene.BlockScene;

public interface DioramaStage {
    public static final int READY = 0;
    public static final int BUILDING = 1;
    public static final int FAILED = 2;

    public int prepare(BlockScene var1);

    public Object render(View var1);

    public void release();

    public static final class View {
        public float targetX;
        public float targetY;
        public float targetZ;
        public float forwardX;
        public float forwardY;
        public float forwardZ;
        public float half;
        public float seconds;
        public int pixels;
        public boolean redraw;
    }
}

