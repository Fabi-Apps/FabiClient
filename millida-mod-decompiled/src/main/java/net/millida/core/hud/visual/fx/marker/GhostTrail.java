/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

final class GhostTrail
extends MarkerMode {
    static final int STREAMS = 3;
    static final int MOST = 64;
    static final long SAMPLE_MS = 12L;
    static final double ORBIT = 0.67;
    static final double TURN = 3.3;
    static final double JUMP = 4.0;
    static final float SIZE = 0.34f;
    private final double[] px = new double[192];
    private final double[] py = new double[192];
    private final double[] pz = new double[192];
    private int head;
    private int filled;
    private long sampled = Long.MIN_VALUE;
    private double lastX;
    private double lastZ;

    GhostTrail() {
    }

    static int length(int points) {
        return Math.max(16, Math.min(64, points * 2 + 8));
    }

    @Override
    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose) {
        int length;
        if (pose.appear <= 0.0f || Math.abs(pose.x - this.lastX) + Math.abs(pose.z - this.lastZ) > 4.0) {
            this.filled = 0;
        }
        this.lastX = pose.x;
        this.lastZ = pose.z;
        if (this.filled == 0 || pose.now - this.sampled >= 12L) {
            this.sample(pose);
            this.sampled = pose.now;
        }
        if ((length = Math.min(this.filled, GhostTrail.length(look.count))) < 2) {
            return;
        }
        float size = 0.34f * pose.grow;
        for (int s = 0; s < 3 && !mesh.full(); ++s) {
            for (int i = length - 1; i >= 0 && !mesh.full(); --i) {
                int at = s * 64 + Math.floorMod(this.head - 1 - i, 64);
                float progress = 1.0f - (float)i / (float)(length - 1);
                int color = FxColor.lerp(GhostTrail.tone(look, pose, progress), -1, 0.2f);
                GhostTrail.sprite(mesh, this.px[at], this.py[at], this.pz[at], size * Math.max(0.15f, progress), 0.0f, 0, color, pose.alpha * progress * 0.75f);
            }
        }
    }

    private void sample(MarkerPose pose) {
        double angle = pose.phase * 3.3;
        double radius = 0.67 * (double)pose.radius / (double)Math.max(0.45f, pose.width * 0.85f) * 0.9;
        double s = Math.sin(angle) * radius;
        double c = Math.cos(angle) * radius;
        double y = pose.middle();
        this.put(0, pose.x + s, y + c, pose.z - c);
        this.put(1, pose.x - s, y + s, pose.z - c);
        this.put(2, pose.x - s, y - s, pose.z + c);
        this.head = (this.head + 1) % 64;
        this.filled = Math.min(64, this.filled + 1);
    }

    private void put(int stream, double x, double y, double z) {
        int at = stream * 64 + this.head;
        this.px[at] = x;
        this.py[at] = y;
        this.pz[at] = z;
    }
}

