/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import java.util.List;
import java.util.UUID;

public final class VoiceAim {
    static final double MAX_DISTANCE = 32.0;
    static final double MAX_MISS = 1.2;
    static final double BODY_CENTRE = 0.9;

    private VoiceAim() {
    }

    public static UUID pick(double eyeX, double eyeY, double eyeZ, float yaw, float pitch, List<Candidate> players) {
        double pitchRad = Math.toRadians(pitch);
        double yawRad = Math.toRadians(yaw);
        double lookX = -Math.sin(yawRad) * Math.cos(pitchRad);
        double lookY = -Math.sin(pitchRad);
        double lookZ = Math.cos(yawRad) * Math.cos(pitchRad);
        UUID best = null;
        double bestMiss = 1.2;
        for (Candidate player : players) {
            double offZ;
            double offY;
            double offX;
            double miss;
            double dz;
            double dy;
            double dx;
            double along;
            if (player == null || player.id == null || (along = (dx = player.x - eyeX) * lookX + (dy = player.y + 0.9 - eyeY) * lookY + (dz = player.z - eyeZ) * lookZ) <= 0.0 || along > 32.0 || !((miss = Math.sqrt((offX = dx - lookX * along) * offX + (offY = dy - lookY * along) * offY + (offZ = dz - lookZ * along) * offZ)) < bestMiss)) continue;
            bestMiss = miss;
            best = player.id;
        }
        return best;
    }

    public static final class Candidate {
        final UUID id;
        final double x;
        final double y;
        final double z;

        public Candidate(UUID id, double x, double y, double z) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}

